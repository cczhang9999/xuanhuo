<template>
  <!-- 购买域名/ip列表 -->
  <div>
    <div style="margin: 10px;">
      <el-row type="flex" justify="space-around" align="middle" :gutter="20">
        <el-col :span="8">
          <el-input v-model="temp.searchIP" placeholder="请输入要搜索的ip集合，多ip间','分割" @keyup.enter.native="changeSearchValue"
                    @clear="changeSearchValue" clearable>
            <label style="width:64px;font-weight:400;" slot="prepend">搜索IP</label>
            <el-button slot="append" icon="el-icon-search" @click="changeSearchValue"></el-button>
          </el-input>
        </el-col>
        <el-col :span="14">
        </el-col>
        <el-col :span="2">
          <div style="display:flex;align-items: end;justify-content: end;">
            <el-button type="primary" size="mini" plain @click="batchDeleteIPList">批量删除</el-button>
          </div>
        </el-col>
      </el-row>
      <div style="display: flex;align-items: center;justify-content: center;margin: 5px 0;">
        <el-button type="primary" icon="el-icon-plus" size="medium" @click="show.isBatchAdd = true" plain
                   style="width:100%">新增
        </el-button>
      </div>
      <el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor"
                size="medium" @selection-change="changeSelection" style="margin-bottom: 40px;"><!-- 数据表部分 -->
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="id" label="id" align="center">
        </el-table-column>
        <el-table-column prop="ip" label="ip名称" align="center">
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" align="center">
        </el-table-column>
        <el-table-column prop="updated_at" label="更新时间" align="center">
        </el-table-column>
        <el-table-column prop="" label="操作" align="center" width="200px">
          <template slot-scope="scope">
            <el-button type="danger" size="mini" slot="reference" @click="deleteIP(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="sub_domain_pagination">
        <el-pagination background @size-change="changePaginationSize" @current-change="changePaginationPage"
                       :page-sizes="pagination.pageSizes" :page-size="pagination.size" :current-page="pagination.page"
                       layout="total, sizes, prev, pager, next, jumper" :total="pagination.total">
        </el-pagination>
      </div>
    </div>
    <!-- 弹层相关 -->
    <template>
      <el-dialog title="添加IP" class="domain_dialog" width="700" :visible.sync="show.isBatchAdd">
        <div>IP段：</div>
        <el-row>
          <el-input-number controls-position="right" :max="255" :min="0" size="mini" v-model="ip1"
                           class="ip_input__number"></el-input-number>
          .
          <el-input-number controls-position="right" :max="255" :min="0" size="mini" v-model="ip2"
                           class="ip_input__number"></el-input-number>
          .
          <el-input-number controls-position="right" :max="255" :min="0" size="mini" v-model="ip3"
                           class="ip_input__number"></el-input-number>
          .
          <el-input-number controls-position="right" :max="255" :min="0" size="mini" v-model="ip4"
                           class="ip_input__number"></el-input-number>
          ~
          <el-input-number controls-position="right" :max="255" :min="1" size="mini" v-model="ipRange"
                           class="ip_input__number"></el-input-number>
        </el-row>
        <div>
          <el-button @click="importIP" type="success" style="width:100%;margin: 10px 0;">导出</el-button>
        </div>
        <div style="margin-top: 10px;">IP地址批量新增：</div>
        <div>
          <el-input type="textarea" clearable v-model="ips" :rows="20"></el-input>
        </div>
        <span slot="footer" class="dialog-footer">
            <el-button type="primary" @click="clearAddInput">清 空</el-button>
            <el-button type="primary" @click="batchAdd">确 定</el-button>

        </span>
      </el-dialog>
    </template>
  </div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";
import {getSocket} from '@/utils/webSocket'
import moment from 'moment';
// svg
import CusSvg from "@/components/Svg";

// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块


const pageName = '购买域名/ip列表';
const pagePath = 'buy/ip_list';


export default {
  name: 'IpList',
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  components: {CusSvg},
  data() {
    return {
      ip1: 127,
      ip2: 0,
      ip3: 0,
      ip4: 1,
      ipRange: 255,
      ips: "",
      pageName: pageName,
      visiblepopover: false,
      tableBgColor: { // 通用列表样式
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      temp: {
        searchIP: "",
      },
      sels: { // TODO: 选项数据
        task_id: "",
        domains__contains: "",
        from_system: "",
        created_at: "",
        end_time: "",
      },
      formData: {
        selections: [], // 表单勾选列表
      },
      pagination: { // 列表分页
        size: 10,
        page: 1,
        total: 0,
        pageSizes: ['10', '20', '50', '100', '500', '1000'],
      },
      list: { // 页面列表数据
        datas: [], // 主数据列表,
        templateListDatas: [], // 模板数据列表,
      },
      show: {
        isBatchAdd: false, // 批量添加IP
      },
      loading: {
        list: false,
      },
      rules: {
        template_id: [
          {
            required: true,
            message: "请选择模板",
            trigger: ["change", "blur"],
          },
        ],
      }
    };
  },
  created() {
    this.getListData();
  }, // created
  methods: {
    // 清除IP
    clearAddInput() {
      this.ips = ""
    },
    //批量新增
    batchAdd() {
      if (!this.ips || this.ips.length === 0) {
        this.$message.warning(`至少生成一条IP数据，才可进行批量添加...`);
        return;
      }
      const selectList = this.ips.trim().split('\n')
      const ipsList = selectList.join(',') + ','; // 为了python的当前问题处理 2022-03-25
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "batch_ip_add",
      };
      const paramsDesc = {
        ips: selectList.join(','),
      };
      const params = {
        ips: ipsList,
        op: 'add',
      };
      subReq(reqInfo, params,paramsDesc)
          .then((res, apiInfo) => {
            console.log(
                ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
            if (res.code == 0) {
              this.getListData();
            }
          })
          .catch((res) => {
            console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
          });
    },
    // 导出IP
    importIP() {
      let ips = []
      let ipPre = this.ip1 + '.' + this.ip2 + '.' + this.ip3 + '.';
      for (let i = this.ipRange; i >= this.ip4; i--) {
        let tip = ipPre + i;
        if (ips.indexOf(tip) === -1) {
          ips.unshift(tip);
        }
      }
      this.ips = ips.join('\n');
    },
    // 批量删除
    batchDeleteIPList() {
      if (this.formData.selections.length == 0) {
        this.$message.warning(`至少勾选一条数据，才可进行批量删除...`);
        return;
      }
      const selectList = this.formData.selections.map(f => f.ip)
      const ipsList = selectList.join(',') + ','; // 为了python的当前问题处理 2022-03-25
      this.$confirm("确定要批量删除么", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        let reqInfo = {
          pageName: this.pageName,
          own: this,
          urlName: "batch_ip_del",
        };
        const paramsDesc = {
          ips: selectList.join(','),
        };
        const params = {
          ips: ipsList,
          op: 'delete',
        };
        subReq(reqInfo, params,paramsDesc)
            .then((res, apiInfo) => {
              console.log(
                  ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
              if (res.code == 0) {
                this.changeSearchValue();
              }
            })
            .catch((res) => {
              console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
            });
      })
    },
    deleteIP(row) {
      this.$confirm("确定要删除么", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        let params = undefined;
        const paramsDesc = {
          pathId: row.ip,
        };
        let reqInfo = {
          pageName: this.pageName,
          own: this,
          urlName: "delete_candidateIps_a",
        };
        const that = this;
        subReq(reqInfo, {}, paramsDesc,row.id)
            .then((res, apiInfo) => {
              console.log(
                  ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
              if (res.code == 0) {
                this.changeSearchValue();
              }
            })
            .catch((res) => {
              console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
            });
      })
    },
    changeSearchValue() {
      let params = {}
      if (this.temp.searchIP) {
        params = {
          ips: this.temp.searchIP.trim(),
          op: 'search',
        };
        const reqInfo = {
          pageName: this.pageName,
          urlName: 'batch_ip',
          own: this,
        };
        const that = this;
        subReq(reqInfo, params).then((res, apiInfo) => {
          // console.log('res', res)
          let bakArr = [];
          if (res.data && Array.isArray(res.data)) {
            bakArr = res.data;
            if (res && res.count) {
              that.pagination.total = res.count;
            } else {
              that.pagination.total = 0;
            }
            that.list.datas = bakArr;
          } else {
            that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
          }
        }).catch((res) => {
          console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
        });
      }else {
        this.getListData()
      }
    },
    /**
     * 分页变更页数
     */
    changePaginationPage(page) {
      this.pagination.page = page;
      this.getListData();
    }, // changePaginationPage
    /**
     * 分页变更页数据量
     */
    changePaginationSize(size) {
      this.pagination.size = size;
      this.getListData();
    }, // changePaginationSize
    /**
     *   得到域名列表
     */
    getListData() {
      // console.log("this.sels", this.sels)
      console.log("this.temp", this.temp)
      let params = {}
      if (this.temp.searchIP) {
        params = {
          ips: this.temp.searchIP.trim(),
          op: 'search',
        };
      }else {
        params = {
          limit: this.pagination.size,
          page: this.pagination.page,
        };
      }
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_candidateIps',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        // console.log('res', res)
        let bakArr = [];
        if (res.data && Array.isArray(res.data)) {
          bakArr = res.data;
          if (res && res.count) {
            that.pagination.total = res.count;
          } else {
            that.pagination.total = 0;
          }
          that.list.datas = bakArr;
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    }, // getListData
    /**
     * 勾选控制
     */
    changeSelection(val) {
      this.formData.selections = val;
    },
  }, // methods
}
</script>


<style lang="scss" scoped>
.ip_input__number {
  width: 100px;

  .el-input__inner {
    width: 100%;
  }
}
.sub_domain_pagination{
  z-index: 9999;
}
</style>





