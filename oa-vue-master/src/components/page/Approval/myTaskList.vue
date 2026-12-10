<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="card-search">
          <div class="card-search-flex">
            <div class="card-search-first">
              <div class="card-search-first-all" @click="handleSearchAllType">全部</div>
            </div>
            <div class="card-search-left" :style="styleOption">
              <div class="card-search-type" v-for="(value, name, index) in appTypeList" :key="index">
                <div class="card-search-type-name">{{ name }}</div>
                <div class="card-search-type-link">
                  <div class="card-search-type-item" v-for="(item, i) in value" :key="i">
                    <div :class="[currentD == i && currentI == index ? 'card-search-type-active' : '', 'card-search-type-text']"
                      @click="headleSearchTypeName(item.key, i, index)">{{ item.name }}</div>
                  </div>
                </div>
              </div>
            </div>
            <div class="card-search-right">
              <div class="card-search-unfold" @click="handleUnfold">{{ arrowText }}<i :class="arrowIcon"></i></div>
            </div>
          </div>
        </div>

        <div class="filter-container card-search clearfix">

          <el-row :gutter="24">
            <el-col :span="8">
              <el-input class="filter-item" v-model="search" size="small" clearable placeholder="请输入审批编号"
                suffix-icon="el-icon-search" v-on:input="onsearch">
                <template slot="prepend">审批编号</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程名称"
                v-model="processName" v-on:input="onsearch" clearable>
                <template slot="prepend">流程名称</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input class="filter-item" v-model="content" size="small" clearable
                placeholder="请输入流程内容(若不选时间,默认查询三个月)" suffix-icon="el-icon-search" v-on:input="onsearch">
                <template slot="prepend">流程内容</template>
              </el-input>
            </el-col>
          </el-row>

          <el-row :gutter="24" style="margin-top:10px;">
            <el-col :span="8">
              <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange"
                @change="onsearch" range-separator="至" start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss"
                end-placeholder="结束日期">
              </el-date-picker>
            </el-col>
            <el-col :span="8">
              <el-select class="el-col-item" size="small" v-model="detail_type" multiple clearable
                placeholder="筛选KST、Y0、Y1、Y2、Y3、Y5、K站、S站、G站、HOUTU、ZF、BFW、公共、其他" @change="handeleSearchType">
                <el-option v-for="item in detailOptions" :key="item.value" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-col>
            <el-col :span="8">
              <el-input v-model="userName" placeholder="请输入申请人名，按回车搜索。" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable @keyup.enter.native="onsearch">
                <template slot="prepend">申请人名</template>
              </el-input>
            </el-col>

            <!-- <el-col :span="8">
          <div class="refresh">
            <el-button :type="btnType" icon="el-icon-alarm-clock" size="mini" @click="clickAutoRefresh">{{btnText}}
            </el-button>
            <el-input v-model="second" :disabled="disabled" size="small" maxlength="3"
              onkeyup="value=value.replace(/[^\d]/g,'')">
              <template slot="append">秒</template>
            </el-input>
            <el-button :loading="refresh" type="primary" icon="el-icon-refresh" size="mini" @click="refreshTable">刷新
            </el-button>
          </div>
        </el-col> -->
          </el-row>

          <el-row :gutter="24" style="margin-top:10px;">
            <!-- <el-col :span="8"></el-col>
        <el-col :span="8"></el-col> -->
            <el-col :span="24">
              <div class="refresh">
                <el-button :type="btnType" icon="el-icon-alarm-clock" size="mini" @click="clickAutoRefresh">{{ btnText }}
                </el-button>
                <el-input v-model="second" :disabled="disabled" size="small" maxlength="3"
                  onkeyup="value=value.replace(/[^\d]/g,'')">
                  <template slot="append">秒</template>
                </el-input>
                <el-button :loading="refresh" type="primary" icon="el-icon-refresh" size="mini" @click="refreshTable">刷新
                </el-button>
              </div>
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

          <el-table-column align="left" label="流程标题">
            <template slot-scope="scope">
              <font :style="{ color: scope.row.timeout ? '#ff4d4f' : '' }">{{ scope.row.processApply.title }}</font>
            </template>
          </el-table-column>

          <el-table-column align="center" prop="type" label="申请类型" width="150"></el-table-column>

          <el-table-column align="center" label="上线环境" width="100">
            <template slot-scope="scope">
              <div class="project-Cycle" v-if="scope.row.contition">
                <el-tag v-if="scope.row.contition == '压测环境'" size="small" type="info"
                  effect="dark">{{ scope.row.contition }}</el-tag>
                <el-tag v-else-if="scope.row.contition == '生产灰度'" size="small"
                  type="success">{{ scope.row.contition }}</el-tag>
                <el-tag v-else-if="scope.row.contition == '预发灰度'" size="small"
                  type="primary">{{ scope.row.contition }}</el-tag>
                <el-tag v-else-if="scope.row.contition == '生产环境' || scope.row.contition == '生产'" size="small"
                  type="success" effect="dark">{{ scope.row.contition }}</el-tag>
                <el-tag v-else-if="scope.row.contition == '预发环境' || scope.row.contition == '预发'" size="small"
                  type="primary" effect="dark">{{ scope.row.contition }}</el-tag>
                <el-tag v-else size="small" type="info">{{ scope.row.contition }}</el-tag>
              </div>
            </template>
          </el-table-column>

          <el-table-column align="center" label="项目" width="100">
            <template slot-scope="scope">
              <div class="project-Cycle" v-for="(item, index) in projectLabels(scope.row)" :key="index">
                <!-- change project_Cycle->keyWords 2023-03-04 -->
                <el-tag v-if="item" size="small" type="primary">{{ item }}</el-tag>
              </div>
              <!-- <div class="project-Cycle" v-for="(item, index) in scope.row.project_Cycle" :key="index">
            <el-tag v-if="item" size="small" type="primary">{{item}}</el-tag>
          </div> -->
            </template>
          </el-table-column>

          <el-table-column align="center" prop="processApply.userName" label="申请人" width="100">
            <template slot-scope="scope">
              <el-tag size="small" type="info">{{ scope.row.processApply.userName }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column align="center" prop="name" label="审批节点" width="150"></el-table-column>

          <el-table-column align="center" prop="assignee" label="流程状态" width="150">
            <template slot-scope="scope">
              <el-tooltip v-if="!scope.row.assignee" effect="dark" content="点击锁定当前任务，只允许当前用户审批该任务。" placement="top">
                <el-button :disabled="scope.row.lockDisabled" type="info" size="mini" plain :icon="scope.row.lockIcon"
                  @click="handleLock(scope.row)">
                  {{ scope.row.lockText }}
                </el-button>
              </el-tooltip>

              <el-button :disabled="scope.row.lockDisabled" v-if="scope.row.assignee == user_id" type="primary"
                size="mini" plain :icon="scope.row.unlockIcon"
                @click="handleUnlock(scope.row)">{{ scope.row.unlockText }}</el-button>

              <el-tooltip v-if="scope.row.assignee != null && scope.row.assignee != '' && scope.row.assignee != user_id"
                effect="dark" content="其他用户正在审批该任务" placement="top">
                <el-tag size="" type="warning">任务已锁定</el-tag>
              </el-tooltip>
            </template>
          </el-table-column>

          <el-table-column align="center" prop="createTime" label="创建时间" width="170"></el-table-column>

          <el-table-column align="center" label="操作" width="100">
            <template slot-scope="scope">
              <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->

              <el-button
                :disabled="scope.row.assignee != null && scope.row.assignee != '' && scope.row.assignee != user_id"
                type="primary" @click="openApproval(scope.row)" size="mini" icon="el-icon-finished">审批
              </el-button>

              <!-- <el-button type="text" @click="openDlog(scope.row)" size="mini" icon="el-icon-user-solid">审批人</el-button> -->
            </template>
          </el-table-column>

          <!-- <el-table-column v-if="rolesStatus" label="添加审批人" align="center" width="100" fixed="right">
        <template slot-scope="scope">
          <el-tooltip class="item" effect="dark" content="添加审批人" placement="top">
            <el-button type="primary" @click="ondialogDelegateUser(scope.row)" size="mini">
              <i class="el-icon-user-solid"></i>
            </el-button>
          </el-tooltip>
        </template>
      </el-table-column> -->
        </el-table>

        <!-- <el-dialog center title="审批节点 / 审批人" :visible.sync="dialogVisible" width="30%">
      <table class="row-detail">
        <tbody v-for="item in undertakeData">
          <tr class="row-item">
            <td class="row-item-title">审批节点</td>
            <td class="row-item-info">{{item.content}}</td>
          </tr>
          <tr class="row-item">
            <td class="row-item-title">审批人</td>
            <td class="row-item-info">
              <div class="row-item-tag" v-for="key in item.users" :key="key">
                <el-tag type="info" size="small">{{key}}</el-tag>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </el-dialog> -->

        <!-- <el-dialog center title="添加审批人" width="30%" :visible.sync="agentVisible" center>
      <div class="align-center">
        <table class="row-detail">
          <tbody>
            <tr class="row-item">
              <td class="row-item-title">审批人列表</td>
              <td class="row-item-info">
                <el-select style="width:100%;" size="small" v-model="userID" filterable clearable placeholder="请选择审批人">
                  <el-option v-for="item in optionsUse" :key="item.id" :label="item.name" :value="item.id">
                  </el-option>
                </el-select>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="info" size="small" icon="el-icon-close" @click="agentVisible = false">关 闭
        </el-button>
        <el-button type="primary" size="small" icon="el-icon-check" @click="onDelegateUser">确 定</el-button>
      </div>
    </el-dialog> -->

        <!-- <el-drawer :title="rowType + '：' + processTitle" :visible.sync="detailsDrawer" size="50%">
      <approval :data="detailData"></approval>
    </el-drawer> -->

        <!-- <el-drawer ref="drawer" :title="rowType + '：' + processTitle" v-if="approvalDrawer" :visible.sync="approvalDrawer"
      size="50%">
      <review :datas="approvalData" @refresh="getData"></review>
    </el-drawer> -->

        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
              layout="total, sizes, prev, pager, next, jumper" :total="total">
            </el-pagination>
          </div>
        </footer>
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/myTaskList"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>
  </main>
</template>

<script>
import { getHost } from '@/utils/host'
import Clipboard from "clipboard";
import review from "./review";
import approval from "./approval";
import { resultAnalysis, projectLabels } from '@/utils/resultReduction'
import style from "@/styles/variables.scss";

import { getSocket } from '@/utils/webSocket'

export default {
  components: { approval, review },
  data() {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/myTaskList`,
      activeName: 'a',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },

      currentI: null,
      currentD: null,
      switch_arrow: false,
      arrowText: '展开',
      arrowIcon: 'el-icon-arrow-down',
      styleOption: {
        maxHeight: '82px',
      },

      total: 0,
      page: 1,
      limit: 10,

      second: "",
      search: "",
      content: "",
      userName: "",
      processName: "",
      processTitle: "",
      appType: "",
      tableData: [],
      appTypeList: [],
      dateValue: [],
      detailsDrawer: false,
      approvalDrawer: false,
      agentVisible: false,
      loading: true,
      refresh: false,
      switch: false,
      btnType: 'primary',
      btnText: '自动',
      timer: null,
      disabled: false,
      detailData: null,
      approvalData: null,
      // drawerTiele: null,
      undertakeData: [],
      reviewData: null,
      dialogVisible: false,
      lockDisabled: false,
      // rolesStatus: false,
      // optionsUse: [],
      // taskID: '',
      // userID: ''
      rowType: '',
      detail_type: [],
      detailOptions: [
        {
          label: 'KST',
          value: 'KST'
        },
        // { // del with 117 2021-12-03
        //   label: 'Y0',
        //   value: 'Y0'
        // },
        // {
        //   label: 'Y1',
        //   value: 'Y1'
        // },
        // {
        //   label: 'Y2',
        //   value: 'Y2'
        // },
        // {
        //   label: 'Y3',
        //   value: 'Y3'
        // },
        {
          label: 'Y5',
          value: 'Y5'
        },
        //运维需求发布项目
        {
          value: 'K站',
          label: 'K站'
        }, {
          value: 'S站',
          label: 'S站'
        }, {
          value: 'G站',
          label: 'G站'
        }, {
          value: 'HOUTU',
          label: 'HOUTU'
        }, {
          value: 'ZF',
          label: 'ZF'
        }, {
          value: 'BFW',
          label: 'BFW'
        }, { // add 2024-04-03
          value: 'DPTY',
          label: 'DPTY'
        }, { // add 2024-04-03
          value: 'DPZR',
          label: 'DPZR'
        }, {
          value: '公共',
          label: '公共'
        }, {
          value: '其他',
          label: '其他'
        }
      ]
    };
  },

  created() {
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.user_id = userData.user.id;
    // const that = this;
    // this.wsSocket = getSocket(that.execWS, {}, (data, ws) => {
    //   // let info = data.data
    //   console.log(`getSocket`, data);
    //   if (data && data.data) {
    //     try {
    //       let obj = JSON.parse(data.data);
    //       if (obj && (obj.bizType === 'OA_ACTIVITY_TASK_CLAIM' || obj.bizKey === 'OA_ACTIVITY_TASK_CLAIM') && obj.data) {
    //         let ntd = obj.data;
    //         let id = ntd.id + '';
    //         ntd.processApply.detail = JSON.parse(ntd.processApply.detail)[0];
    //         if (ntd.processApply.detail.forEach) { // 容错 add 2021-10-26
    //           ntd.processApply.detail.forEach(elem => {
    //             ntd = resultAnalysis(elem, ntd)
    //           });
    //         } else { // add 2021-10-26
    //         }
    //         ntd.lockDisabled = false;
    //         ntd.lockText = '锁定任务';
    //         ntd.lockIcon = 'el-icon-unlock';
    //         ntd.unlockText = '解锁任务';
    //         ntd.unlockIcon = 'el-icon-key';
    //         that.tableData.forEach((td, ind)=>{
    //           if (td.id + '' === id) {
    //             that.$set(that.tableData, ind, ntd);
    //             return true;
    //           }
    //         });
    //       }
    //     } catch (e) {
    //       console.log(`err getSocket bak ... `, e);
    //     }
    //   }
    // });

    this.keyList();
    /** 进入页面判断链接是否携带参数 */
    let id = this.$route.query.processInstanceId;
    const that = this;
    if (id) {
      this.search = id;
      setTimeout(() => {
        that.onsearch();
      }, 10);
    } else if (this.$route.params.cache) {
      // 复原搜索栏参数
      let cache_data = localStorage.getItem('search_data')
      cache_data = JSON.parse(cache_data)
      this.page = cache_data.page
      this.limit = cache_data.size
      cache_data.startTime ? this.dateValue[0] = cache_data.startTime : this.dateValue = []
      cache_data.endTime ? this.dateValue[1] = cache_data.endTime : this.dateValue = []
      this.search = cache_data.processInstanceId
      this.content = cache_data.content
      this.userName = cache_data.userName
      this.appType = cache_data.processDefinitionKey
      this.processName = cache_data.title
      this.detail_type = cache_data.detail.split(",")
      // 复原分类搜索激活状态
      if (this.appType) {
        this.handleUnfold();
        this.currentI = Number(localStorage.getItem('currentI'))
        this.currentD = Number(localStorage.getItem('currentD'))
      }
      setTimeout(() => {
        that.getData(cache_data);
      }, 10);
    } else {
      setTimeout(() => {
        that.getData();
      }, 10);
    }

  },

  mounted() {
    const that = this;
    setTimeout(() => {
      that.wsSocket = getSocket(that.execWS, {}, (data, ws) => {
        // let info = data.data
        console.log(`getSocket`, data);
        if (data && data.data) {
          try {
            let obj = JSON.parse(data.data);
            if (obj && (obj.bizType === 'OA_ACTIVITY_TASK_CLAIM' || obj.bizKey === 'OA_ACTIVITY_TASK_CLAIM') && obj.data) {
              let ntd = obj.data;
              let id = ntd.id + '';
              ntd.processApply.detail = JSON.parse(ntd.processApply.detail)[0];
              if (ntd.processApply.keyWord) { // add 2023-03-03
                let kws = ntd.processApply.keyWord.split('、');
                ntd.keyWords = kws;
              }
              if (ntd.processApply.detail.forEach) { // 容错 add 2021-10-26
                ntd.processApply.detail.forEach(elem => {
                  ntd = resultAnalysis(elem, ntd)
                });
              } else { // add 2021-10-26
              }
              ntd.lockDisabled = false;
              ntd.lockText = '锁定任务';
              ntd.lockIcon = 'el-icon-unlock';
              ntd.unlockText = '解锁任务';
              ntd.unlockIcon = 'el-icon-key';
              that.tableData.forEach((td, ind) => {
                if (td.id + '' === id) {
                  that.$set(that.tableData, ind, ntd);
                  return true;
                }
              });
            }
          } catch (e) {
            console.log(`err getSocket bak ... `, e);
          }
        }
      });
    }, 100);
  },

  methods: {
    projectLabels,
    /** 查询全部分类 */
    handleSearchAllType() {
      this.currentI = null;
      this.currentD = null;
      this.appType = '';
      this.onsearch();
    },
    /** 展开关闭分类 */
    handleUnfold() {
      if (this.switch_arrow) {
        this.arrowText = '展开'
        this.arrowIcon = 'el-icon-arrow-down'
        this.styleOption = { maxHeight: '82px' }
        this.switch_arrow = false;
      } else {
        this.arrowText = '收起'
        this.arrowIcon = 'el-icon-arrow-up'
        this.styleOption = { height: 'auto' }
        this.switch_arrow = true;
      }
    },
    /** 点击分类名称查询 */
    headleSearchTypeName(key, i, index) {
      this.currentI = index;
      this.currentD = i;
      this.detail_type = [];
      // 缓存分类查询激活状态
      localStorage.setItem('currentI', index)
      localStorage.setItem('currentD', i)

      this.appType = key;
      this.onsearch();
    },
    /** 申请类型列表 */
    keyList() {
      let self = this;
      let options = [];
      self
        .$get(self.baseURL + self.site.processList + "/" + this.user_id)
        .then((res) => {
          if (res.code == 0) {
            self.appTypeList = res.object;
          }
        });
    },

    /** 获取指派给我的任务和我能申领的任务 */
    getData(cache) {
      let that = this;
      that.loading = true;
      let data = {}

      if (cache) {
        data = cache
      } else {
        data = {
          page: that.page,
          size: that.limit,
          startTime: that.dateValue ? that.dateValue[0] : '',
          endTime: that.dateValue ? that.dateValue[1] : '',
          processInstanceId: that.search,
          content: that.content,
          userName: that.userName,
          processDefinitionKey: that.appType,
          title: that.processName,
          detail: that.detail_type.join(',')
        }
      }

      // 缓存查询参数
      localStorage.setItem('search_data', JSON.stringify(data))

      that.$get(that.baseURL + that.site.taskList, data).then((res) => {
        if (res.code == 0) {
          const now = new Date().getTime();
          res.object.content.map((e) => {
            let ctd = new Date(e.createTime);
            e.createTimeTs = ctd.getTime();
            e.timeout = ((now - e.createTimeTs) > (7 * 24 * 60 * 60 * 1000)) ? true : false;
            e.createTime = that.$moment(new Date(e.createTime)).format("YYYY-MM-DD HH:mm:ss")
          });
          res.object.content.forEach((e) => {
            e.processApply.detail = JSON.parse(e.processApply.detail)[0];
            if (e.processApply.keyWord) { // add 2023-03-04
              let kws = e.processApply.keyWord.split('、');
              e.keyWords = kws;
            }
          });
          res.object.content.forEach(item => {
            if (item.processApply.detail.forEach) { // 容错 add 2021-10-26
              item.processApply.detail.forEach(elem => {
                item = resultAnalysis(elem, item)
              });
            } else { // add 2021-10-26
            }
            item.lockDisabled = false;
            item.lockText = '锁定任务';
            item.lockIcon = 'el-icon-unlock';
            item.unlockText = '解锁任务';
            item.unlockIcon = 'el-icon-key';
          });
          that.tableData = res.object.content;
          that.total = res.object.totalElements;
        }
        setTimeout(() => {
          that.loading = false;
        }, 250);
      });
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.getData();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getData();
    },

    /** 不刷新获取数据 */
    getRefreshData() {
      let that = this;
      that.search = "";
      that.content = "";
      let params = {
        processInstanceId: that.search,
        content: that.content
      };
      that
        .$get(that.baseURL + that.site.taskList, params)
        .then((res) => {
          if (res.code == 0) {
            res.object.content.map((e) => { e.createTime = that.$moment(new Date(e.createTime)).format("YYYY-MM-DD HH:mm:ss"); });
            res.object.content.forEach((e) => { e.processApply.detail = JSON.parse(e.processApply.detail)[0]; });
            res.object.content.forEach(item => {
              if (item.processApply.detail.forEach) { // 容错 add 2021-10-26
                item.processApply.detail.forEach(elem => {
                  item = resultAnalysis(elem, item)
                });
              } else { // add 2021-10-26
              }
              item.lockDisabled = false;
              item.lockText = '锁定任务';
              item.lockIcon = 'el-icon-unlock';
              item.unlockText = '解锁任务';
              item.unlockIcon = 'el-icon-key';
            });
            that.tableData = [];
            that.tableData = res.object.content;
            that.total = res.object.totalElements;
          }
        });
    },

    /** 开启关闭自动刷新 */
    clickAutoRefresh() {
      let that = this;
      if (that.second) {
        if (that.switch) {
          that.switch = false;
          that.disabled = false;
          that.btnType = 'primary';
          that.btnText = '自动';

          clearInterval(that.timer);
          that.timer = null;
        } else {
          that.switch = true;
          that.disabled = true;
          that.btnType = 'warning';
          that.btnText = '停止';

          that.timer = setInterval(() => {
            this.getRefreshData();
          }, Number(that.second) * 1000)
        }
      } else {
        that.$message.warning('请设置自动刷新的秒数');
      }
    },

    /** 搜索SKT类型 */
    handeleSearchType() {
      let that = this;
      that.appType = '';
      that.currentI = null;
      that.currentD = null;
      if (that.switch_arrow) {
        that.arrowText = '展开'
        that.arrowIcon = 'el-icon-arrow-down'
        that.styleOption = { maxHeight: '82px' }
        that.switch_arrow = false;
      }
      this.onsearch();
    },

    /** 刷新获取数据 */
    refreshTable() {
      let that = this;
      // that.search = "";
      // that.content = "";

      that.page = 1;
      that.currentI = null;
      that.currentD = null;
      if (that.switch_arrow) {
        that.arrowText = '展开'
        that.arrowIcon = 'el-icon-arrow-down'
        that.styleOption = { maxHeight: '82px' }
        that.switch_arrow = false;
      }

      that.loading = true;
      that.refresh = true;
      // that.tableData = [];
      let params = {
        // processInstanceId: that.search,
        // content: that.content
        page: that.page,
        size: that.limit,
      };
      that
        .$get(that.baseURL + that.site.taskList, params)
        .then((res) => {
          if (res.code == 0) {
            res.object.content.map((e) => { e.createTime = that.$moment(new Date(e.createTime)).format("YYYY-MM-DD HH:mm:ss"); });
            res.object.content.forEach((e) => {
              e.processApply.detail = JSON.parse(e.processApply.detail)[0];
              if (e.processApply.keyWord) { // add 2023-03-04
                let kws = e.processApply.keyWord.split('、');
                e.keyWords = kws;
              }
            });
            res.object.content.forEach(item => {
              if (item.processApply.detail.forEach) { // 容错 add 2021-10-26
                item.processApply.detail.forEach(elem => {
                  item = resultAnalysis(elem, item)
                });
              } else { // add 2021-10-26
              }
              item.lockDisabled = false;
              item.lockText = '锁定任务';
              item.lockIcon = 'el-icon-unlock';
              item.unlockText = '解锁任务';
              item.unlockIcon = 'el-icon-key';
            });
            that.tableData = res.object.content;
            that.total = res.object.totalElements;
          }
          setTimeout(() => {
            that.loading = false;
            that.refresh = false;
          }, 250);
        });
    },

    /** 搜索 */
    onsearch() {
      this.page = 1;
      this.getData();
    },

    /** 锁定节点 */
    handleLock(row) {
      row.lockDisabled = true,
        row.lockText = '锁定中...';
      row.lockIcon = 'el-icon-loading';
      this.$post(
        this.baseURL + this.site.taskLock + '/' + row.id
      ).then((res) => {
        if (res.code == 0) {
          this.getRefreshData();
          this.$message.success(res.msg);
        } else {
          this.$message.warning(res.msg);
        }
      });
    },

    /** 解锁节点 */
    handleUnlock(row) {
      row.lockDisabled = true;
      row.unlockText = '解锁中...';
      row.unlockIcon = 'el-icon-loading';
      this.$post(
        this.baseURL + this.site.taskUnlock + '/' + row.id
      ).then((res) => {
        if (res.code == 0) {
          this.getRefreshData();
          this.$message.success(res.msg);
        } else {
          row.lockDisabled = false;
          row.unlockText = '解锁任务';
          row.unlockIcon = 'el-icon-key';
          this.$message.warning(res.msg);
        }
      });
    },

    /** 查看详情 */
    openDetail(scope) {
      // this.rowType = paramid.type;
      // this.processTitle = paramid.processApply.title;
      // this.detailData = paramid;
      // this.detailsDrawer = true;
    },

    /** 打开审批界面 */
    openApproval(row) {
      // console.log(row)
      let that = this;
      this.lockProcess(row, () => {
        that.processTitle = row.processApply.title;
        const url = that.baseURL + that.site.taskForm + "/" + row.id; // 保留之前
        // const url = that.baseURL + that.site.taskForm + "/" + row.processInstanceId; // 会提示 任务不存在，或已被审批！
        that.$get(url).then((res) => {
          if (res.code == 0) {
            let approve = { scope: row, type: 'unlock' };
            sessionStorage.setItem('approve', JSON.stringify(approve))
            that.$router.push({
              name: "processApprove",
              // params: { scope: row, type: 'unlock' },
            });
          } else if (res.code == 114) {
            that.$message.warning(res.msg);
          } else {
            that.$message.warning(res.msg);
          }
        })
      });
    },
    /**
     * 锁住流程
     * add 2021-12-20
     */
    lockProcess(row, bakFun) {
      let that = this;
      // console.log(` lockProcess ... `, row);
      const processInstanceid = row.processInstanceId;
      const url = that.baseURL + that.site.process.lockProcess + processInstanceid;
      // console.log(` lockProcess [${url}] ... `);
      this.$get(url).then((res) => {
        // console.log(` lockProcess bak ..`, res);
        if (res.code == 0) {
          bakFun();
        } else {
          that.$message.warning(res.msg);
          that.getData();
        }
      })
    }, // lockProcess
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

  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
  },

};
</script>
<style lang="scss" scoped>
@import "../Process/process.scss";

.detail-type {
  .el-checkbox-group {
    padding: 6px 0;
  }
}

.project-Cycle+.project-Cycle {
  margin-top: 5px;
}

.iframe {
  width: 100%;
  height: 900px;
}
</style>
