<template>
  <!-- 购买域名/模板管理 -->
  <div>
    <div style="margin: 10px;">
      <el-row type="flex" justify="space-around" align="middle" :gutter="20">
        <el-col :span="8">
          <el-input v-model="temp.ips" placeholder="请输入要搜索的ip集合，多ip间','分割" @keyup.enter.native="changeSearchValue"
                    @clear="changeSearchValue" clearable>
            <label style="width:64px;font-weight:400;" slot="prepend">通过IP搜索模板</label>
            <el-button slot="append" icon="el-icon-search" @click="changeSearchValue"></el-button>
          </el-input>
        </el-col>
        <el-col :span="16">
        </el-col>
      </el-row>
      <div style="display: flex;align-items: center;justify-content: center;margin: 5px 0;">
        <el-button type="primary" icon="el-icon-plus" size="medium" @click="showFormDialog" plain
                   style="width:100%">新增
        </el-button>
      </div>
      <el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor"
                size="medium" @selection-change="changeSelection" style="margin-bottom: 40px;"><!-- 数据表部分 -->
        <el-table-column type="selection" width="55" align="center"></el-table-column>

        <el-table-column prop="id" label="id" align="center" width="55">
        </el-table-column>
        <el-table-column prop="name" label="模板名称" align="center">
        </el-table-column>
        <el-table-column prop="project" label="项目名称" align="center">
        </el-table-column>
        <el-table-column type="expand" width="30">
          <template slot-scope="scope">
            <el-card>
              <span v-for="(item,index) in scope.row.IpList" :key="index">
                       <el-tag :type="index%2==0?'success':''" v-if="item.length>1"
                               style="margin-right: 3px;margin-top: 3px;">{{ item }}
                      </el-tag>
              </span>
            </el-card>
          </template>
        </el-table-column>
        <el-table-column prop="ip_list" label="已关联IP" align="center" width="600">
          <template slot-scope="scope">
            <span v-for="(item,index) in scope.row.IpList.slice(0,10)" :key="index">
                 <el-tag :type="index%2==0?'success':''" v-if="item.length>1"
                         style="margin-right: 3px;margin-top: 3px;">{{ item }}
                </el-tag>
            </span>
            <span v-if="scope.row.IpList.length>=5">.....（{{ scope.row.IpList.length }}个）</span>
          </template>
        </el-table-column>
        <el-table-column prop="backend_address" label="后端地址" align="center">
        </el-table-column>
        <el-table-column prop="url" label="URL地址" align="center">
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" align="center" width="110">
        </el-table-column>
        <el-table-column prop="updated_at" label="更新时间" align="center" width="110">
        </el-table-column>
        <el-table-column prop="" label="操作" align="center" width="260px">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="showFormDialog(false,scope.row)">编辑</el-button>
            <el-button type="primary" size="mini" @click="bindDomainBtn(scope.row)">关联域名</el-button>
            <el-button type="danger" size="mini" slot="reference" @click="deleteTem(scope.row)">删除</el-button>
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
      <!---->
      <template-form ref="templateFormRef" @refresh="refresh" @compreEvent="upCompreEvent"></template-form>
      <el-dialog title="关联域名" class="domain_dialog" width="40%" :visible.sync="show.isBindDomain">
        <el-card v-if="list.bindDomainListDatas.length>0">
          <el-tag
              style="margin: 5px ;"
              v-for="tag in list.bindDomainListDatas"
              :key="tag"
              closable
              @close="closeDomain(tag)"
          >
            {{ tag }}
          </el-tag>
        </el-card>

        <el-empty description="没有关联域名" v-else></el-empty>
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
import templateForm from "./templateForm";

// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块


const pageName = '购买域名/模板管理';
const pagePath = 'buy/template';


export default {
  name: 'templateList',
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  components: {CusSvg, templateForm},
  data() {
    return {
      currentID: 0,
      currentName: "",
      ip1: 127,
      ip2: 0,
      ip3: 0,
      ip4: 1,
      ipRange: 255,
      ips: "",
      pageName: pageName,
      tableBgColor: { // 通用列表样式
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      temp: { // 对应sels的临时内容
        ips: "",
      },

      sels: {
        ips: "",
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
        bindDomainListDatas: [], // 模板数据列表,
      },
      show: {
        isBindDomain: false,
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
    /**
     * 向上的综合事件
     */
    upCompreEvent(name, params) {
      params.pageName = this.pageName
      this.$emit('compreEvent', name, params);
    }, // compreEvent
    // 解绑域名
    closeDomain(item) {
      const params = {
        domains: [item]
      }
      const paramsDesc = {
        domain: item,
        pathId: this.currentName
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'patch_template_cancel_bind_a',
        own: this,
      };
      subReq(reqInfo, params, paramsDesc, this.currentID).then((res, apiInfo) => {
        if (res) {
          this.getBindDomainList()
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
    // 获取关联域名
    bindDomainBtn(row) {
      this.currentID = row.id
      this.currentName = row.name
      this.getBindDomainList()
    },
    getBindDomainList() {
      const params = {}
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_templates_bind_domain_a',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params, this.currentID).then((res, apiInfo) => {
        console.log('res', res)
        if (res.data && Array.isArray(res.data)) {
          that.list.bindDomainListDatas = res.data;
          this.show.isBindDomain = true
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
    refresh() {
      this.getListData()
    },
    //
    showFormDialog(isCreate = true, row = {}) {
      this.$refs.templateFormRef.openDialog(isCreate, row)
    },
    deleteTem(row) {
      this.$confirm("确定要删除么", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        let params = undefined;
        const paramsDesc = {
          pathId: row.name,
        };
        let reqInfo = {
          pageName: this.pageName,
          own: this,
          urlName: "delete_templates_a",
        };
        const that = this;
        subReq(reqInfo, {}, paramsDesc, row.id)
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
      })
    },
    changeSearchValue() {
      if (this.temp.ips) {
        this.sels.ips = this.temp.ips.trim().split(',');
        this.getSearchIP();
        return
      }
      this.getListData();
    },
    getSearchIP() {
      const params = {
        ips: this.sels.ips
      }
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_filter_templates',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        console.log('res', res)
        let bakArr = [];
        if (res.data && Array.isArray(res.data)) {
          bakArr = res.data;
          if (res && res.count) {
            that.pagination.total = res.count;
          } else {
            that.pagination.total = 0;
          }
          bakArr.forEach(b => {
            b.IpList = b.ip_list.split(",")
          })
          that.list.datas = bakArr;
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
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
      const params = {
        limit: this.pagination.size,
        page: this.pagination.page,
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_buy_tem_list',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        console.log('res', res)
        let bakArr = [];
        if (res.data && Array.isArray(res.data)) {
          bakArr = res.data;
          if (res && res.count) {
            that.pagination.total = res.count;
          } else {
            that.pagination.total = 0;
          }
          bakArr.forEach(b => {
            b.IpList = b.ip_list.split(",")
          })
          that.list.datas = bakArr;
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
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
.sub_domain_pagination {
  z-index: 9999;
}
</style>









