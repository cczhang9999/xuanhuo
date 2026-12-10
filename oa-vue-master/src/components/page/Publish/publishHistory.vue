<template>
  <main id="rb_history" class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
    <el-card class="box-card">
      <el-row :gutter="24">
        <el-col :span="6">
           <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程编号"
            v-model="temp.processInstanceId" v-on:input="onsearch" clearable>
            <template slot="prepend">流程编号</template>
          </el-input>
        </el-col>
         <el-col :span="6">
           <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入应用名"
             v-model="temp.jobName" v-on:input="onsearch" clearable>
            <template slot="prepend">应用名</template>
          </el-input>
        </el-col>
         <el-col :span="6">
           <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入发布批次"
             v-model="temp.batch" v-on:input="onsearch" clearable>
            <template slot="prepend">发布批次</template>
          </el-input>
        </el-col>
        <el-col :span="6">
           <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入操作人"
             v-model="temp.operator" v-on:input="onsearch" clearable>
            <template slot="prepend">操作人</template>
          </el-input>
        </el-col>
    
        </el-row>
       
        <el-row :gutter="24" style="margin-top: 12px;">
            <el-col :span="24">
              <el-date-picker v-model="temp.dates" type="daterange" size="small" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" align="right" @change="handleFilter" style="width: 350px;margin-right: 24px ">
              </el-date-picker>
  
              <el-dropdown  @command="selectStatus">
                <el-button type="primary" size="small">
                  筛选状态<i class="el-icon-arrow-down el-icon--right"></i>
                </el-button>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="">全部</el-dropdown-item>
                  <el-dropdown-item command="SUCCESS">成功</el-dropdown-item>
                  <el-dropdown-item command="FAILURE">失败</el-dropdown-item>
                  <el-dropdown-item command="ABORTED">终止</el-dropdown-item>
                  <el-dropdown-item command="running">发布中</el-dropdown-item>
                  <el-dropdown-item command="un_publish">未发布</el-dropdown-item>
                  <!-- <el-dropdown-item command="queued">队列中</el-dropdown-item> -->
                </el-dropdown-menu>
              </el-dropdown>
             
              <el-select size="small" v-model="temp.env" placeholder="环境筛选" style=" margin-left: 24px" @change="onsearch" clearable>
                <el-option label="生产环境" value="PRD">生产环境</el-option>
                <el-option label="预发环境" value="UAT">预发环境</el-option>
                <el-option label="压测环境" value="UAT02">压测环境</el-option>
                <el-option label="生产灰度" value="PRODGAY">生产灰度</el-option>
                <el-option label="预发灰度" value="UATGAY">预发灰度</el-option>
              </el-select>
          </el-col>
      </el-row>
      <!-- <el-row>
        <el-date-picker v-model="temp.dates" type="daterange" size="small" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" align="right" @change="handleFilter" style="width: 350px; margin-right: 10px">
        </el-date-picker>

        <el-input size="small" v-model="temp.jobName" placeholder="回车搜索应用名" style="width: 180px; margin-right: 10px" @keyup.enter.native="onsearch" @clear="onsearch" clearable />
       
        <el-input  size="small" v-model="temp.operator" placeholder="回车搜索操作人" style="width: 180px;margin-right:10px" @keyup.enter.native="onsearch" @clear="onsearch" clearable />
        <el-input  size="small" v-model="temp.processInstanceId" placeholder="回车搜索流程编号" style="width: 180px;margin-right:10px" @keyup.enter.native="onsearch" @clear="onsearch" clearable />
        <el-input  size="small" v-model="temp.batch" placeholder="回车搜索发布批次" style="width: 180px;margin-right:10px" @keyup.enter.native="onsearch" @clear="onsearch" clearable />

        <el-dropdown  @command="selectStatus">
          <el-button type="primary" size="small">
            筛选状态<i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>

          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="">全部</el-dropdown-item>
            <el-dropdown-item command="SUCCESS">成功</el-dropdown-item>
            <el-dropdown-item command="FAILURE">失败</el-dropdown-item>
            <el-dropdown-item command="ABORTED">终止</el-dropdown-item>
            <el-dropdown-item command="running">发布中</el-dropdown-item>
            <el-dropdown-item command="un_publish">未发布</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>

        <el-select size="small" v-model="temp.env" placeholder="环境筛选" style="margin-top: 12px; margin-left: 24px" @change="onsearch" clearable>
          <el-option label="生产环境" value="PRD">生产环境</el-option>
          <el-option label="预发环境" value="UAT">预发环境</el-option>
          <el-option label="压测环境" value="UAT02">压测环境</el-option>
        </el-select>
      </el-row> -->

      <el-row class="demo-flex" style="margin-top:10px">
        <div class="demo-title">项目：</div>
        <div class="demo-content" :class="{ limit_height: !items.allProject }">
          <template v-for="(item, ind) in items.projects">
            <span class="subjectItem" @click="optionSearch('projectId', item.id)" :class="{ demoactive: temp.projectId === item.id + '' }" :key="ind">{{ item.name }}</span>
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
            <span v-if="item.name.toLowerCase() !== 'all'" class="subjectItem" @click="optionSearch('groupId', item.id)" :class="{ demoactive: temp.groupId === item.id + '' }" :key="ind">{{ item.name }}</span>
          </template>
        </div>
        <div class="more_ico" @click="changeShow('allGroup')">
          <i v-if="!items.allGroup" class="el-icon-arrow-down"></i>
          <i v-else class="el-icon-arrow-up"></i>
        </div>
      </el-row>
    </el-card>
    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium" :default-sort="{prop: 'startTime', order: 'descending'}" @sort-change="changeSort">
        <el-table-column align="center" prop="processInstanceId" label="流程编号" width="100">
        <template slot-scope="scope">
         <el-tooltip effect="dark" :content="scope.row.processInstanceId" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.processInstanceId.slice(-6)}}</el-button>
					</el-tooltip>
          <el-tooltip effect="dark" content="复制编号" placement="top">
          <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy" :data-clipboard-text="scope.row.processInstanceId" @click="copy"></el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="projectName" align="center" label="项目" width="90px"></el-table-column>
      <el-table-column align="center" label="发布环境" width="100px">
        <template slot-scope="scope">
          {{scope.row.environment === 'UAT' ? '预发环境' : (scope.row.environment === 'PRD' ? '生产环境' : (scope.row.environment === 'UAT02' ? '压测环境' : (scope.row.environment === 'PRODGAY' ? '生产灰度' : (scope.row.environment === 'UATGAY' ? '预发灰度' : '-'))))}}
        </template>
      </el-table-column>
      <el-table-column prop="jobName" align="center" label="应用名"></el-table-column>
      <el-table-column label="分组" align="center" width="100px">
        <template slot-scope="scope">
          <template v-if="scope.row.groupName">
            {{scope.row.groupName}}
          </template>
          <template v-else-if="scope.row.groupVO">
            <template v-for="(group, gind) in scope.row.groupVO">{{group.groupName}}{{(scope.row.groupVO.length - 1) > gind ? ',' : ''}}</template>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="发布节点" align="center" width="240px">
        <template slot-scope="scope">
          <template v-if="!scope.row.cbList">
            ---
          </template>
          <template v-else-if="scope.row.cbList.length < 5">
            <template v-for="(cb, cbInd) in scope.row.cbList">
              <el-tag :key="'cb_' + cbInd" type="info" effect="plain" size="mini">{{cb}}</el-tag>{{cbInd >= (scope.row.cbList.length - 1) ? '' : ' , '}}
            </template>
          </template>
          <template v-else>
            <el-popover placement="right" width="400" trigger="hover">
              <template v-for="(cb, cbInd) in scope.row.cbList">
                <el-tag :key="'cb_' + cbInd" type="info" effect="plain" size="mini">{{cb}}</el-tag>{{cbInd >= (scope.row.cbList.length - 1) ? '' : ' , '}}
              </template>
              <template v-for="(cb, cbInd) in scope.row.cbList" slot="reference">
                <el-tag v-if="cbInd < 4" :key="'cb_' + cbInd" type="info" effect="plain" size="mini">{{cb}}</el-tag>{{cbInd >= 3 ? '' : ' , '}}
              </template>
            </el-popover>
          </template>
        </template>
      </el-table-column>
      <el-table-column prop="operator" align="center" label="操作人" width="100px"></el-table-column>
      <el-table-column prop="batch" align="center" label="发布批次" width="80px"></el-table-column>
      <el-table-column prop="category" align="center" label="应用分类" sortable="custom" width="120px"></el-table-column>
      <el-table-column prop="startTime" align="center" label="发布时间" sortable="custom" width="120px"></el-table-column>
      <el-table-column prop="useTime" label="耗时" align="center" sortable="custom" width="80px">
        <template slot-scope="scope">
          <div style="width:100%;text-align:right;">{{ (scope.row.useTime || scope.row.useTime === 0) ? (scope.row.useTime + '秒') : '执行中' }}</div>
        </template>
      </el-table-column>
      <el-table-column  prop="publishStatus" label="状态" align="center" sortable="custom" width="80px">
        <template slot-scope="scope">
          <div>
            <div v-if="scope.row.publishStatus == 'SUCCESS'">
              <el-tooltip class="item" effect="dark" content="成功" placement="top-start">
                <el-button type="success" size="mini" icon="el-icon-check" circle></el-button>
              </el-tooltip>
            </div>
            <div v-else-if="scope.row.publishStatus == 'ABORTED'">
              <el-tooltip class="item" effect="dark" content="终止" placement="top-start">
                <el-button type="warning" size="mini" icon="el-icon-minus" circle></el-button>
              </el-tooltip>
            </div>
            <div v-else-if="scope.row.publishStatus == 'FAILURE'">
              <el-tooltip class="item" effect="dark" content="失败" placement="top-start">
                <el-button type="danger" size="mini" icon="el-icon-close" circle></el-button>
              </el-tooltip>
            </div>
            <div v-else-if="scope.row.publishStatus == 'queued'">
              <el-tooltip class="item" effect="dark" content="队列中" placement="top-start">
                <el-button type="primary" :loading="true" size="mini" circle></el-button>
              </el-tooltip>
            </div>
            <div v-else-if="scope.row.publishStatus == 'un_publish'">
              <el-tooltip class="item" effect="dark" content="未发布" placement="top-start">
                <el-button type="info" icon="el-icon-warning-outline" size="mini" circle></el-button>
              </el-tooltip>
            </div>
            <div v-else>
              <el-tooltip class="item" effect="dark" content="发布中" placement="top-start">
                <el-button type="primary" :loading="true" size="mini" circle></el-button>
              </el-tooltip>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column align="center" label="操作" width="100">
        <template slot-scope="scope">
          <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->
          <a style="color: #009688;" @click="openApproval(scope.row)">详细日志</a>
          <!-- <a style="color: #fa8c16; margin-left: 10px" v-if="
                scope.row.publishStatus == 'SUCCESS' ||
                scope.row.publishStatus == 'ABORTED' ||
                scope.row.publishStatus == 'FAILURE' ||
                scope.row.publishStatus == 'un_publish'
              " @click="handleUpdate(scope.row)">重新发布</a> -->
        </template>
      </el-table-column>
    </el-table>
    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange" :page-sizes="[10, 15, 20, 25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper" :total="total">
        </el-pagination>
      </div>
    </footer>

   <!-- <el-dialog title="回滚详情日志" width="calc(100% - 480px)" style="max-height:98vh;" :visible.sync="logdetail.show">
      <component  :is="which_to_show"  :mode_id="logdetail.id">
        </component>
    </el-dialog> -->
  </el-tab-pane>
  <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/publishHistory"></iframe>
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
    "logDetail":()=>import("./publish_log_detail"),
  },
  data() {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/publishHistory`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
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
        page: 1, // int：当前页
        limit: 10, // 页数据量
      }, // page
      temp: { // add 2022-01-14
        dates: '', // 开始结束日期
        jobName: '', // 应用名
        operator: '', // 操作人
      },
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
      // options1: [
      //   {
      //     value: '',
      //     label: '全部'
      //   },
      //   {
      //     value: "PRD",
      //     label: '生产环境'
      //   },
      //   {
      //     value: "UAT",
      //     label: '预发环境'
      //   },
      //   {
      //     value: "UAT02",
      //     label: '压测环境'
      //   }
      // ],
      wsSocket: null,
      butsAuth: false,
      items: {
        // 选项相关
        projects: [], // 项目选项
        groups: [], // 分组选项
        allProject: false, // 是否显示全部项目
        allGroup: false, // 是否显示全部分组
      }, // items
      which_to_show:'',
         logdetail:{
        show:false
      },
      sort: { // 2022-01-21
        list: {
          name: 'startTime', // 排序列明
          asc: false, // 是否正序
        },
      },
    }
  },

  computed: {},
  watch: {},

  created() {
 
    // let userData = JSON.parse(sessionStorage.getItem('user'))
    this.user_id =  JSON.parse(sessionStorage.getItem('user')).user.id
    this.getProjects();
    // this.getData()
    const that = this;

    console.log(that.publish3execWS)
    this.wsSocket = getSocket(that.publish3execWS, {}, (data, ws) => {
      // let info = data.data
      // console.log(`getSocket`, data);
      if (data && data.data) {
       try {
          let obj = JSON.parse(data.data);
           if (obj && (obj.bizType === 'JENKINS_PUBLISH' || obj.bizType === 'JENKINS_PUBLISH_STOP')&&obj.data) {
            let pld = obj.data;
            let id = obj.bizKey + '';
              that.tableData.forEach((log) => {
              if (log.id + '' === id) {
                // console.log(`has change ... [${JSON.stringify(pld)}] ...`);
                  log.useTime = pld.useTime;
                  log.publishStatus = pld.buildResult;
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
      if (this.wsSocket.close) {
        this.wsSocket.close();
      }
      this.wsSocket = null;
    }
  }, // beforeDestroy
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
        this.temp.projectId = "0";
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
        environment: this.temp.env,
        projectId: this.temp.projectId,
      };
      // TODO:
      this.$get(this.baseURL + this.site.rollbackhistoryGroup, params).then(
        (res) => {
          // console.log(` getGroupAll [${JSON.stringify(params)}] bak >>> `, res);
          let data = JSON.parse(res.object).data;
          console.log(JSON.parse(res.object))
          this.temp.groupId = "0";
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
    /** 获取指派给我的任务和我能申领的任务 */
    getData() {
      let self = this
      //   let params = {
      // 			...this.fdata,
      // 			...this.page,
      // 		};

      this.loading = true;
      let params = {
        page: {
          pages: this.page.page,
          size: this.page.limit,
          order_by: "-id",
        },
        // current: this.listQuery.page,
        // size: this.listQuery.limit,
      };
      
      if (this.temp.processInstanceId) {
        params.processInstanceId =this.temp.processInstanceId;
      }
       if (this.temp.batch) {
        params.batch =this.temp.batch;
      }
      if ( Number(this.temp.projectId)) {
        params.projectId = Number(this.temp.projectId);
      }
      if (Number(this.temp.groupId)) {
        params.groupId = Number(this.temp.groupId)
      }
      if (this.temp.jobName) {
        params.jobName = this.temp.jobName;
      }
      if (this.temp.operator) {
        params.operator = this.temp.operator;
      }
      if (this.temp.startTime && this.temp.endTime) {
        params.startTime = this.temp.startTime;
        params.endTime = this.temp.endTime;
      }
      if (this.temp.env) {
        params.environment = this.temp.env;
      }
      if (this.temp.status) {
        params.status = this.temp.status;
      }
      console.log(params)
       if (this.sort.list.name) {
        params.page.orders = [{
          column: this.sort.list.name,
          asc: this.sort.list.asc,
        }];
      }
      self
        .$postNoQS(self.baseURL + self.site.publish.publishHisitory, params)
        .then(res => {
          if (res.code == 0) {
            let datas = res.data.records;
            datas.forEach((d) => {
              d.paramObj = JSON.parse(d.buildParam);
              if (d.paramObj['node_list']) {
                let cbList = d.paramObj['node_list'];
                if (typeof (cbList) === 'string') {
                  while (cbList.startsWith('"') || cbList.startsWith("'")) {
                    cbList = cbList.substring(1);
                  }
                  while (cbList.endsWith('"') || cbList.endsWith("'")) {
                    cbList = cbList.substring(0, cbList.length - 1);
                  }
                  cbList = cbList.split(',');
                } else {
                  if (cbList.forEach) {
                    for (let cbInd in cbList) {
                      let d = cbList[cbInd];
                      while (d.startsWith('"') || d.startsWith("'")) {
                        d = d.substring(1);
                      }
                      while (d.endsWith('"') || d.endsWith("'")) {
                        d = d.substring(0, d.length - 1);
                      }
                      cbList[cbInd] = d;
                    }
                  }
                }
                d.cbList = cbList;
              } else if (d.paramObj['hosts']) {
                let cbList = d.paramObj['hosts'];
                if (typeof (cbList) === 'string') {
                  while (cbList.startsWith('"') || cbList.startsWith("'")) {
                    cbList = cbList.substring(1);
                  }
                  while (cbList.endsWith('"') || cbList.endsWith("'")) {
                    cbList = cbList.substring(0, cbList.length - 1);
                  }
                  cbList = cbList.split(',');
                } else {
                  if (cbList.forEach) {
                    for (let cbInd in cbList) {
                      let d = cbList[cbInd];
                      while (d.startsWith('"') || d.startsWith("'")) {
                        d = d.substring(1);
                      }
                      while (d.endsWith('"') || d.endsWith("'")) {
                        d = d.substring(0, d.length - 1);
                      }
                      cbList[cbInd] = d;
                    }
                  }
                }
                d.cbList = cbList;
              }
            });
            this.tableData = res.data.records
            this.total = res.data.total
          }
          this.loading = false
        })
    },

    /** 搜索 */
    onsearch() {
      this.page.page = 1;
      this.getData()
    },
    handleFilter() {
      this.page.page = 1;
      console.log(this.temp.dates);
      if (this.temp.dates && this.temp.dates.length) {
        let range = [];
        this.temp.dates.forEach((element) => {
          range.push(
            this.$moment(new Date(element)).format("YYYY-MM-DD")
          );
        });
        console.log(range);
        this.temp.startTime = range[0] + ' 00:00:00';
        this.temp.endTime = range[1] + ' 23:59:59';
      } else {
        this.temp.startTime = '';
        this.temp.endTime = '';
      }
      this.getData();
    },
    /** 查看详情 */
    // openDetail(paramid) {
    //   this.detailData = paramid;
    //   this.detailsDrawer = true;
    // },

    /** 打开发布详情 */
    openApproval(row) {
      // this.approvalDrawer = true;
      // this.approvalData = row;

      let routerMyCard = this.$router.resolve({
        path: "/publish_log_detail",
        query: { id: row.id },
      });
      window.open(routerMyCard.href, "_blank");
      // let surl = window.location.protocol + "//" + window.location.host + '/log_detail?id=' + row.id;
      // window.open(surl)
    },
    handleUpdate(value) {
      console.log(value);
      this.$router.push({ path: "/processPublish", query: { data: value } });

      // window.open(`/processPublish?processInstanceId=${value.processInstanceId}&project_name=${value.projectName}&category=${value.category}`);
    },
    /** 翻页 */
    handleSizeChange(val) {
      this.page = {
        page: 1,
        limit: val
      }
      this.getData()
    },
    /**
 * 选择状态
 * add 2022-01-14
 */
    selectStatus(command) {
      this.temp.status = command;
      this.handleFilter();
    }, // selectStatus
    handleCurrentChange(val) {
      this.page.page = val, // int：当前页

        this.getData()
    },
    /**
 * 选项类查询
 * add 2021-12-12
 */
    optionSearch(key, itemId) {
      // console.log(` ... optionSearch [${key}] -> [${itemId}]... `);
      this.temp[key] = itemId + "";
      if (key === "projectId") {
        this.getGroups();
      } else if (key === "groupId") {
        this.getData();
      }
      //  this.getData();
    }, // optionSearch
    changeShow(key) {
      this.items[key] = !this.items[key];
    }, // changeShow
        /**
     * 列表规则
     * 2022-01-21
     */
    changeSort(val) {
      console.log(` .. changeSort .. `, val);
      if (val.order) {
        if (val.order === 'ascending') {
          this.sort.list = {
            name: val.prop,
            asc: true,
          }
        } else {
          this.sort.list = {
            name: val.prop,
            asc: false,
          }
        }
      } else {
        this.sort.list = {
          name: '',
          asc: '',
        }
      }
      this.getData();
    }, // changeSort
    /** 复制 */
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

.content-main {
  overflow: auto;
}

.iframe {
  width: 100%;
  height: 900px;
}
</style>