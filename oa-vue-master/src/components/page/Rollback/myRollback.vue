<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input class="filter-item" placeholder="请输入应用名" size="small" clearable suffix-icon="el-icon-search"
                v-model="fdata.jobName" v-on:input="onsearch">
                <template slot="prepend">搜索应用名</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input class="filter-item" placeholder="请输入流程编号" size="small" clearable suffix-icon="el-icon-search"
                v-model="fdata.processInstanceId" v-on:input="onsearch">
                <template slot="prepend">搜索流程编号</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input class="filter-item" placeholder="请输入回滚版本号" size="small" clearable suffix-icon="el-icon-search"
                v-model="fdata.version" v-on:input="onsearch">
                <template slot="prepend">搜索回滚版本号</template>
              </el-input>
            </el-col>
          </el-row>
          <el-row :gutter="24" style="margin-top:10px;">
            <el-col :span="8">
              <el-input class="filter-item" placeholder="请输入发布批次" size="small" clearable suffix-icon="el-icon-search"
                v-model="fdata.batch" v-on:input="onsearch">
                <template slot="prepend">搜索发布批次</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-select class="el-col-item" size="small" placeholder="请选择环境" v-model="fdata.env" @change="onsearch">
                <el-option v-for="item in options1" :key="item.value" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-col>
            <el-col :span="8">

            </el-col>
          </el-row>
        </div>


        <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
          <el-table-column align="center" prop="processInstanceId" label="流程编号" width="100">
            <template slot-scope="scope">
              <el-tooltip effect="dark" :content="scope.row.processInstanceId" placement="bottom">
                <el-button class="tag-read" size="small"
                  type="text">{{ scope.row.processInstanceId.slice(-6) }}</el-button>
              </el-tooltip>
              <el-tooltip effect="dark" content="复制编号" placement="top">
                <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy"
                  :data-clipboard-text="scope.row.processInstanceId" @click="copy"></el-button>
              </el-tooltip>
            </template>
          </el-table-column>
          <el-table-column prop="appName" align="center" label="应用名"></el-table-column>
          <el-table-column prop="project" align="center" label="项目"></el-table-column>
          <el-table-column align="center" label="发布环境">
            <template slot-scope="scope">
              {{ scope.row.env === 'UAT' ? '预发环境' : (scope.row.env === 'PRD' ? '生产环境' : (scope.row.env === 'UAT02' ?
                '压测环境' : (scope.row.env === 'PRODGAY' ? '生产灰度' : (scope.row.env === 'UATGAY' ? '预发灰度' : '-'))))}}
            </template>
          </el-table-column>
          <el-table-column prop="groupName" align="center" label="分组"></el-table-column>
          <el-table-column prop="url" align="center" label="URL"></el-table-column>
          <el-table-column prop="version" align="center" label="回滚版本号"></el-table-column>
          <el-table-column prop="userName" align="center" label="操作人"></el-table-column>
          <el-table-column prop="batch" align="center" label="发布批次"></el-table-column>
          <el-table-column align="center" label="应用分类">
            <template slot-scope="scope">
              {{ (scope.row.appType + '') === '1' ? '前端组' : ((scope.row.appType + '') === '2' ? '后端组' : '-') }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" align="center" label="提交时间">
            <template slot-scope="scope">
              {{ scope.row.createTime }}
            </template>
          </el-table-column>
          <el-table-column prop="doneTime" align="center" label="回滚完成时间">
            <template slot-scope="scope">
              {{ scope.row.doneTime }}
            </template>
          </el-table-column>
          <el-table-column align="center" label="回滚状态">
            <template slot-scope="scope">
              <template v-if="scope.row.status + '' === '0'">
                <el-tooltip class="item" effect="dark" content="待处理" placement="top-start">
                  <el-button type="primary" size="mini" :loading="true" circle></el-button>
                </el-tooltip>
              </template>
              <template v-else-if="scope.row.status + '' === '1'">
                <el-tooltip class="item" effect="dark" content="正在回滚" placement="top-start">
                  <el-button type="primary" size="mini" :loading="true" circle></el-button>
                </el-tooltip>
              </template>
              <template v-else-if="scope.row.status + '' === '2'">
                <el-tooltip class="item" effect="dark" content="成功" placement="top-start">
                  <el-button type="success" size="mini" icon="el-icon-check" circle></el-button>
                </el-tooltip>
              </template>
              <template v-else-if="scope.row.status + '' === '3'">
                <el-tooltip class="item" effect="dark" content="失败" placement="top-start">
                  <el-button type="danger" size="mini" icon="el-icon-close" circle></el-button>
                </el-tooltip>
              </template>
            </template>
          </el-table-column>
          <el-table-column align="center" label="重新回滚" width="120">
            <template slot-scope="scope">
              <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->
              <el-button type="primary" size="mini" @click="jumpDirectRelease(scope.row)">
                重新回滚
              </el-button>
            </template>
          </el-table-column>
          <el-table-column align="center" label="操作" width="100">
            <template slot-scope="scope">
              <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->
              <a style="color: #009688;" @click="openApproval(scope.row)">详细日志</a>
            </template>
          </el-table-column>
        </el-table>
        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper"
              :total="total">
            </el-pagination>
          </div>
        </footer>

        <el-dialog title="回滚详情日志" width="calc(100% - 480px)" style="max-height:98vh;" :visible.sync="logdetail.show">
          <component :is="which_to_show" :mode_id="logdetail.id">
          </component>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/myRollback"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>
  </main>
</template>

<script>
import Clipboard from "clipboard";
import style from "@/styles/variables.scss";
import { getSocket } from '@/utils/webSocket'
import { getHost } from '@/utils/host'

export default {
  components: {
    "logDetail": () => import("./log_detail"),
  },
  data() {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/myRollback`,
      activeName: 'a',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      logdetail: {
        show: false
      },
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      total: 0,
      loading: true,
      user_id: '',
      detailsDrawer: false,
      approvalDrawer: false,
      detailData: null,
      approvalData: null,
      drawerTiele: null,
      descriptors: [],
      data: {},
      cont: [],
      nodeName: '',
      Details: [],
      username: '',
      fApi: {},
      rule: [],
      search: '',
      page: { // 分页信息
        current: 1, // int：当前页
        size: 10, // 页数据量
      }, // page
      fdata: { // 提交数据集合
        // 输入部分
        jobName: '', // 应用名
        // userName: '', // 操作人
        env: '', // 发布环境;预发环境-UAT;压测环境-UAT02;生产环境-PRD
        processInstanceId: '', // 流程编号
        version: '', // 回滚版本号
        batch: '', // int：发布批次
        appType: "" //应用类型-前端-后端
      }, // fdata
      total: 0,
      dialogVisible: false,
      options1: [
        {
          value: '',
          label: '全部'
        },
        {
          value: "PRD",
          label: '生产环境'
        },
        {
          value: "UAT",
          label: '预发环境'
        },
        {
          value: "UAT02",
          label: '压测环境'
        }
      ],
      wsSocket: null,
      which_to_show: ''
    }
  },

  computed: {},
  watch: {},

  created() {
    this.user_id = JSON.parse(sessionStorage.getItem('user')).user.id
    this.getData()
    const that = this;
    console.log(that.publish3execWS)
    this.wsSocket = getSocket(that.publish3execWS, {}, (data, ws) => {
      // let info = data.data
      // console.log(`getSocket`, data);
      if (data && data.data) {
        try {
          let obj = JSON.parse(data.data);
          if (obj && obj.bizType === 'JENKINS_ROLLBACK_ADD') {
            // 刷新
            this.page.current = 1
            this.getData()
          }
          if (obj && obj.bizType === 'JENKINS_ROLLBACK' && obj.data) {
            let pld = obj.data;
            let id = pld.id + '';
            that.tableData.forEach((log) => {
              if (log.id + '' === id) {
                // console.log(`has change ... [${JSON.stringify(pld)}] ...`);
                log.status = pld.status;
                log.doneTime = pld.doneTime;
                return true;
              }
            });
          }
        } catch (e) {
          console.log(`err getSocket bak ... `, e);
        }
      }
    });
  },
  beforeDestroy() {
    // 关闭ws
    if (this.wsSocket) {
      this.wsSocket.onclose()
    }
  }, // beforeDestroy
  methods: {
    /** 获取指派给我的任务和我能申领的任务 */
    getData() {
      let self = this
      let params = {
        ...this.fdata,
        ...this.page,
      };
      self
        .$get(self.baseURL + self.site.rollbackMyList, params)
        .then(res => {
          if (res.code == 0) {
            let object = JSON.parse(res.object)
            console.log(object)
            this.tableData = object.data.records
            this.total = object.data.total
          }
          this.loading = false
        })
    },

    /** 搜索 */
    onsearch() {
      this.page.current = 1
      this.getData()
    },

    /** 查看详情 */
    // openDetail(paramid) {
    //   this.detailData = paramid;
    //   this.detailsDrawer = true;
    // },

    /** 打开审批界面 */
    openApproval(row) {
      // this.approvalDrawer = true;
      // this.approvalData = row;
      this.logdetail.id = row.id
      this.which_to_show = 'logDetail'
      this.logdetail.show = true
      //   let surl = window.location.protocol+"//"+window.location.host + '/log_detail?id='+row.id;
      // window.open(surl)
    },

    /** 翻页 */
    handleSizeChange(val) {
      this.page = {
        current: 1,
        size: val
      }
      this.getData()
    },
    handleCurrentChange(val) {
      this.page.current = val, // int：当前页

        this.getData()
    },
    jumpDirectRelease(value) {

      window.open(`/processRollBack?processInstanceId=${value.processInstanceId}&projectName=${value.project}&appName=${value.appName}&category=${value.appType}`);
    },
    copy() {
      let clipboard = new Clipboard(".tag-read");
      clipboard.on("success", (e) => {
        this.$message.success("复制成功");
        clipboard.destroy();
      });

      clipboard.on("error", (e) => {
        this.$message.warning("该浏览器不支持自动复制");
        clipboard.destroy();
      });
    },
  }
}
</script>
<style scoped>
.iframe {
  width: 100%;
  height: 900px;
}
</style>