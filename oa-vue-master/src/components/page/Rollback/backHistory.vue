<template>
  <main id="rb_history" class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <el-card class="box-card">
          <el-row>
            <el-input size="small" v-model="fdata.jobName" placeholder="回车搜索应用名" style="margin-top: 12px; width: 200px"
              @keyup.enter.native="inputSearch('jobName')" @clear="inputSearch('jobName')" clearable />
            <el-input size="small" v-model="fdata.userName" placeholder="回车搜索操作人"
              style="margin-top: 12px; margin-left: 24px; width: 200px" @keyup.enter.native="inputSearch('userName')"
              @clear="inputSearch('userName')" clearable />
            <el-select size="small" v-model="fdata.env" placeholder="环境筛选" style="margin-top: 12px; margin-left: 24px"
              @change="selectSearch('env')" clearable>
              <el-option label="生产环境" value="PRD">生产环境</el-option>
              <el-option label="预发环境" value="UAT">预发环境</el-option>
              <el-option label="压测环境" value="UAT02">压测环境</el-option>
            </el-select>
            <el-input size="small" v-model="fdata.processInstanceId" placeholder="回车搜索流程编号"
              style="margin-top: 12px; margin-left: 24px; width: 200px"
              @keyup.enter.native="inputSearch('processInstanceId')" @clear="inputSearch('processInstanceId')"
              clearable />
            <el-input size="small" v-model="fdata.version" placeholder="回车搜索回滚版本号"
              style="margin-top: 12px; margin-left: 24px; width: 200px" @keyup.enter.native="inputSearch('version')"
              @clear="inputSearch('version')" clearable />
            <el-input size="small" v-model="fdata.batch" placeholder="回车搜索发布批次"
              style="margin-top: 12px; margin-left: 24px; width: 200px" @keyup.enter.native="inputSearch('batch')"
              @clear="inputSearch('batch')" clearable />
          </el-row>
          <div style="width: 100%; height: 16px; clear: both"></div>
          <el-row class="demo-flex">
            <div class="demo-title">项目：</div>
            <div class="demo-content" :class="{ limit_height: !items.allProject }">
              <template v-for="(item, ind) in items.projects">
                <span class="subjectItem" @click="optionSearch('projectId', item.id)"
                  :class="{ demoactive: fdata.projectId === item.id + '' }" :key="ind">{{ item.name }}</span>
              </template>
            </div>
            <div class="more_ico" @click="changeShow('allProject')">
              <i v-if="!items.allProject" class="el-icon-arrow-down"></i>
              <i v-else class="el-icon-arrow-up"></i>
            </div>
          </el-row>
          <div style="width: 100%; height: 16px; clear: both"></div>
          <el-row class="demo-flex">
            <div class="demo-title">分组：</div>
            <div class="demo-content" :class="{ limit_height: !items.allGroup }">
              <template v-for="(item, ind) in items.groups">
                <span v-if="item.name.toLowerCase() !== 'all'" class="subjectItem"
                  @click="optionSearch('groupId', item.id)" :class="{ demoactive: fdata.groupId === item.id + '' }"
                  :key="ind">{{ item.name }}</span>
              </template>
            </div>
            <div class="more_ico" @click="changeShow('allGroup')">
              <i v-if="!items.allGroup" class="el-icon-arrow-down"></i>
              <i v-else class="el-icon-arrow-up"></i>
            </div>
          </el-row>
        </el-card>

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
              {{ scope.row.env === "UAT" ? "预发环境" : (scope.row.env === "PRD" ? "生产环境" : (scope.row.env === "UAT02" ?
                "压测环境" : (scope.row.env === "PRODGAY" ? "生产灰度" : (scope.row.env === "UATGAY" ? "预发灰度" : "-"))))}}
            </template>
          </el-table-column>
          <el-table-column prop="groupName" align="center" label="分组"></el-table-column>
          <el-table-column prop="url" align="center" label="URL"></el-table-column>
          <el-table-column prop="version" align="center" label="回滚版本号"></el-table-column>
          <el-table-column prop="userName" align="center" label="操作人"></el-table-column>

          <el-table-column prop="batch" align="center" label="发布批次"></el-table-column>
          <el-table-column align="center" label="应用分类">
            <template slot-scope="scope">
              {{
                scope.row.appType + "" === "1"
                  ? "前端组"
                  : scope.row.appType + "" === "2"
                    ? "后端组"
                    : "-"
              }}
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
          <el-table-column align="center" label="操作" width="100">
            <template slot-scope="scope">
              <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->
              <a style="color: #009688" @click="openApproval(scope.row)">详细日志</a>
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
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/backHistory"></iframe>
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
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/backHistory`,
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
      user_id: "",
      detailsDrawer: false,
      approvalDrawer: false,
      detailData: null,
      approvalData: null,
      drawerTiele: null,
      undertakeData: [],
      descriptors: [],
      data: {},
      cont: [],
      nodeName: "",
      Details: [],
      username: "",
      fApi: {},
      rule: [],
      search: "",
      page: {
        // 分页信息
        current: 1, // int：当前页
        size: 10, // 页数据量
      }, // page
      fdata: {
        // 提交数据集合
        // 输入部分
        jobName: "", // 应用名
        // userName: '', // 操作人
        env: "", // 发布环境;预发环境-UAT;生产环境-PRD;压测环境-UAT02
        processInstanceId: "", // 流程编号
        version: "", // 回滚版本号
        batch: "", // int：发布批次
        appType: "", //应用类型-前端-后端
      }, // fdata
      total: 0,
      dialogVisible: false,
      undertakeData: [],
      items: {
        // 选项相关
        projects: [], // 项目选项
        groups: [], // 分组选项
        allProject: false, // 是否显示全部项目
        allGroup: false, // 是否显示全部分组
      }, // items
      which_to_show: ''
    };
  },

  computed: {},
  watch: {},

  created() {
    this.user_id = JSON.parse(sessionStorage.getItem("user")).user.id;
    this.getProjects();

    const that = this;
    console.log(that.publish3execWS)
    this.wsSocket = getSocket(that.publish3execWS, {}, (data, ws) => {
      // let info = data.data
      console.log(`getSocket`, data);
      if (data && data.data) {
        try {
          let obj = JSON.parse(data.data);
          if (obj && obj.bizType === 'JENKINS_ROLLBACK' && obj.data) {
            let pld = obj.data;
            let id = pld.bizKey + '';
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
    if (this.wsSocket) {
      if (this.wsSocket.close) {
        this.wsSocket.close();
      }
      this.wsSocket = null;
    }
  },
  methods: {
    /**
     * 得到所有项目
     * change 2022-01-18
     */
    getProjects() {
      // console.log(` getProjects ... `);
      // TODO:
      this.$get(this.baseURL + this.site.rollbackhistoryProject).then((res) => {
        console.log(' getProjectAll bak >>> ', res.object);
        let data = JSON.parse(res.object).data;
        this.fdata.projectId = "0";
        if (data && data.length) {
        } else {
          data = [];
          // this.items.groups = [{ id: 0, name: '全部' }];
        }
        this.items.projects = [{ id: 0, name: "全部" }, ...data];
        this.getGroups();
      });
    }, // getProjects
    /**
     * 得到项目下分组
     * change 2022-01-18
     */
    getGroups() {
      // console.log(` getGroups [${this.fdata.projectId}] ... `);
      const params = {
        environment: this.fdata.env,
        projectId: this.fdata.projectId,
      };
      // TODO:
      this.$get(this.baseURL + this.site.rollbackhistoryGroup, params).then(
        (res) => {
          // console.log(` getGroupAll [${JSON.stringify(params)}] bak >>> `, res);
          let data = JSON.parse(res.object).data;
          console.log(JSON.parse(res.object))
          this.fdata.groupId = "0";
          if (data && data.length) {
          } else {
            data = [];
          }
          const groups = [{ id: 0, name: "全部" }, ...data];
          this.items.groups = groups;
          this.getData();
        }
      );
    }, // getGroups
    getData() {
      let self = this;
      let params = {
        ...this.fdata,
        ...this.page,
      };
      self
        .$get(self.baseURL + self.site.rollbackhistoryList, params)
        .then((res) => {
          if (res.code == 0) {
            let object = JSON.parse(res.object);
            console.log(object);
            this.tableData = object.data.records;
            this.total = object.data.total;
          }
          this.loading = false;
        });
    },

    /** 搜索 */
    onsearch() {
      this.page.current = 1;
      this.getData();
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

      // let surl =
      //   window.location.protocol +
      //   "//" +
      //   window.location.host +
      //   "/log_detail?id=" +
      //   row.id;
      // window.open(surl);
      this.logdetail.id = row.id
      this.which_to_show = 'logDetail'
      this.logdetail.show = true
    },

    /** 翻页 */
    handleSizeChange(val) {
      this.page = {
        current: 1,
        size: val,
      };
      this.getData();
    },
    /**
     * 选项类查询
     * add 2021-12-12
     */
    optionSearch(key, itemId) {
      // console.log(` ... optionSearch [${key}] -> [${itemId}]... `);
      this.fdata[key] = itemId + "";
      if (key === "projectId") {
        this.getGroups();
      } else if (key === "groupId") {
        this.getData();
      }
      //  this.getData();
    }, // optionSearch
    handleCurrentChange(val) {
      this.page.current = val // int：当前页
      this.getData();
    },
    changeShow(key) {
      this.items[key] = !this.items[key];
    }, // changeShow
    inputSearch(key) {
      // console.log(` ... inputSearch [${key}] ... `);
      this.page.current = 1
      this.getData();
    }, // inputSearch
    selectSearch() {
      this.page.current = 1
      this.getData();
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
  },
};
</script>
<style scoped>
#rb_history .demo-flex {
  display: flex;
  font-size: 14px;
  color: #606266;
}

#rb_history .demo-flex .demo-title {
  width: 80px;
  margin-top: 6px;
}

#rb_history .demo-flex .demo-content {
  display: flex;
  margin-left: 10px;
  width: calc(100% - 100px);
  height: auto;
  flex-wrap: wrap;
}

#rb_history .demo-flex .limit_height {
  height: 34px;
  overflow: hidden;
}

#rb_history .demo-flex .demo-content span {
  display: inline-block;
  margin: 0 6px 6px 6px;
  cursor: pointer;
  padding: 6px 10px;
  color: #999999;
}

#rb_history .demo-flex .demoactive {
  background-color: #13c2c2;
  color: white !important;
  border-radius: 4px;
}

#rb_history .demo-flex .more_ico {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

#rb_history .demo-flex .more_ico i {
  width: 16px;
  height: 16px;
}

.iframe {
  width: 100%;
  height: 900px;
}
</style>