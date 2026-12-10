<template>
  <!-- 购买域名/自动购买任务管理 -->
  <div>
    <div class="sub_domain_list">
      <!--      <el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor"-->
      <el-table v-loading="loading.list"
                :data="list.datas.slice((pagination.page - 1) * pagination.size,pagination.page * pagination.size)"
                stripe border :header-cell-style="tableBgColor"
                size="medium" style="margin-bottom: 50px;"><!-- 数据表部分 -->
        <el-table-column prop="task_id" label="任务ID" align="center">
        </el-table-column>
        <el-table-column prop="project" label="项目" align="center">
        </el-table-column>
        <el-table-column prop="template" label="模板名称" align="center">
        </el-table-column>
        <el-table-column prop="domains_count" label="域名数量" align="center">
        </el-table-column>
        <el-table-column prop="name" label="来源途径" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.from_system==1">流程系统</span>
            <span v-else-if="scope.row.from_system==2">域名系统</span>
          </template>
        </el-table-column>
        <el-table-column prop="from_user" label="操作人" align="center"></el-table-column>
        <el-table-column prop="start_at" label="发布时间" align="center" width="200">
        </el-table-column>
        <el-table-column prop="name" label="当前节点" align="center" width="580">
          <el-table-column
              prop="buy_ok_count"
              label="购买域名"
              width="130" align="center">
            <template slot-scope="scope">
              成功{{ scope.row.buy_ok_count || 0 }}条,失败{{ scope.row.buy_fail_count || 0 }}条
            </template>
          </el-table-column>
          <el-table-column
              prop="buy_ok_count"
              label="配置托管商"
              width="130" align="center">
            <template slot-scope="scope">
              成功{{ scope.row.config_hoster_ok_count || 0 }}条,失败{{ scope.row.config_hoster_fail_count || 0 }}条
            </template>
          </el-table-column>
          <el-table-column
              prop="buy_ok_count"
              label="自动配置解析"
              width="130" align="center">
            <template slot-scope="scope">
              成功{{ scope.row.resolve_ok_count || 0 }}条,失败{{ scope.row.resolve_fail_count || 0 }}条
            </template>
          </el-table-column>
          <el-table-column
              prop="buy_ok_count"
              label="添加代理TS"
              width="130" align="center">
            <template slot-scope="scope">
              成功{{ scope.row.config_proxy_ts_ok_count || 0 }}条,失败{{ scope.row.config_proxy_ts_fail_count || 0 }}条
            </template>
          </el-table-column>
        </el-table-column>

        <el-table-column prop="status" label="当前状态" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.status==0"></span>
            <span v-else-if="scope.row.status==1">进行中</span>
            <span v-else-if="scope.row.status==2">完成</span>
            <span v-else-if="scope.row.status==3">失败</span>
          </template>
        </el-table-column>
        <el-table-column prop="" label="操作" align="center" width="200px">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="detailLog(scope.row)">详情日志</el-button>
            <el-button type="danger" size="mini" slot="reference" @click="taskRebootBtn(scope.row)">任务重启</el-button>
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
      <el-dialog title="详情日志" class="domain_dialog" :visible.sync="show.isDetailLog">
        {{ list.detailLogData }}
        <el-empty description="暂没有详情日志" v-if="!list.detailLogData"></el-empty>
        <span slot="footer" class="dialog-footer">
          <div>
            <el-button @click="show.isDetailLog = false">取 消</el-button>
            <el-button type="primary" @click="show.isDetailLog = false">确 定</el-button>
          </div>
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
// 动态图片
import svgs from './../svgs';
import CusSvg from "@/components/Svg";

// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块
// import tempdata from "./../tempdata";

const pageName = '购买域名/自动购买任务管理';
const pagePath = 'buy/task';


export default {
  name: 'BuyTask',
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  components: {CusSvg},
  data() {
    return {
      pageName: pageName,
      visiblepopover: false,
      tableBgColor: { // 通用列表样式
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      temp: { // 对应sels的临时内容
        task_id: "",
        domains__contains: "",
        from_system: "",
        time: "",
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
        detailLogData: "", //
      },
      show: {
        isDetailLog: false, // 批量备注操作
        istaskReboot: false, // 批量备注操作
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
    // 任务重启按钮
    taskRebootBtn(row) {
      this.$confirm("确定要任务重启么", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        let params = undefined;
        let reqInfo = {
          pageName: this.pageName,
          own: this,
          urlName: "get_restart_batch_purchase_task_a",
        };
        const paramsDesc = {
          task_id: row.task_id,   // 直接返回任务ID,暂不做处理.2022-03-31
        };
        const that = this;
        subReq(reqInfo, {}, paramsDesc, row.task_id)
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
      // this.pagination.page = 1 // 重置页数
      this.getListData();
    }, // changePaginationSize
    detailLog(row) {
      this.list.detailLogData = ""
      const params = {
        id: row.task_id
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_batch_purchase_task_log_a',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params, row.task_id).then((res, apiInfo) => {
        // console.log('res', res)
        if (res.code == 0) {
          that.list.detailLogData = res.data
          that.show.isDetailLog = true
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
    /**
     *   得到域名列表
     */
    getListData() {
      // console.log("this.sels", this.sels)
      // console.log("this.temp", this.temp)
      const params = {
        limit: this.pagination.size,
        // page: this.pagination.page,
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_buy_buy_task_list',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        console.log('res', res)
        let bakArr = [];
        if (res.data && Array.isArray(res.data)) {
          bakArr = res.data;
          if (res) {
            that.pagination.total = res.data.length;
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

  }, // methods
}
</script>

<style lang="scss" scoped>
.messagetext {
  word-wrap: break-word;
  word-break: break-all;
}

.sub_domain_pagination {
  z-index: 9999;
}
</style>





