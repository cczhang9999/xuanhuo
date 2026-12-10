<template>
  <main class="content-main">

    <div class="card-search">
      <div class="card-search-flex">
        <div class="card-search-first">
          <div class="card-search-first-all" @click="handleSearchAllType">全部</div>
        </div>
        <div class="card-search-left" :style="styleOption">
          <div class="card-search-type" v-for="(value, name, index) in options" :key="index">
            <div class="card-search-type-name">{{name}}</div>
            <div class="card-search-type-link">
              <div class="card-search-type-item" v-for="(item, i) in value" :key="i">
                <div :class="[currentD==i && currentI==index?'card-search-type-active':'','card-search-type-text']"
                  @click="headleSearchTypeName(item.key, i, index)">{{item.name}}</div>
              </div>
            </div>
          </div>
        </div>
        <div class="card-search-right">
          <div class="card-search-unfold" @click="handleUnfold">{{arrowText}}<i :class="arrowIcon"></i></div>
        </div>
      </div>
    </div>

    <div class="filter-container card-search">
      <!-- 第一行 -->
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input class="filter-item" size="small" placeholder="请输入流程编号" v-model="search" @change="onsearch" clearable><!-- suffix-icon="el-icon-search" v-on:input="onsearch" -->
            <template slot="prepend">流程编号</template>
            <i class="el-icon-search el-input__icon" slot="suffix" @click="onsearch"></i>
          </el-input>
        </el-col>
        <el-col :span="8">
          <el-input class="filter-item" size="small" placeholder="请输入流程名称" v-model="value3" @change="onsearch" clearable><!-- suffix-icon="el-icon-search" v-on:input="onsearch" -->
            <template slot="prepend">流程名称</template>
            <i class="el-icon-search el-input__icon" slot="suffix" @click="onsearch"></i>
          </el-input>
        </el-col>
        <el-col :span="8">
          <el-input class="filter-item" size="small" placeholder="请输入流程内容(若不选时间,默认查询三个月)" v-model="value4" @change="onsearch" clearable><!-- suffix-icon="el-icon-search" v-on:input="onsearch" -->
            <template slot="prepend">流程内容</template>
            <i class="el-icon-search el-input__icon" slot="suffix" @click="onsearch"></i>
          </el-input>
        </el-col>
      </el-row>
      <!-- 针对BW应用发布流程 -->
      <!-- <template v-if="(selection === 'appReleasePublishProcess' || selection === 'imReleasePublishProcess') && !searchOptions.length"> -->
      <template v-if="selection === 'appReleasePublishProcess' && !searchOptions.length">
        <el-row :gutter="24" style="margin-top:10px;">
          <el-col :span="8">
            <el-select class="el-col-item" size="small" v-model="detail_type" multiple clearable
              placeholder="筛选KST、Y5" @change="handeleSearchType">
              <el-option v-for="item in detailOptions" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-col>
        </el-row>
      </template>
      <!-- 针对运维需求工单流程 2021-10-11 -->
      <template v-else-if="(selection === 'yanFaGongDanShenPi' || selection === 'YWgongdanProcessTest') && !searchOptions.length">
        <el-row :gutter="24" style="margin-top:10px;">
          <el-col :span="8">
            <el-select class="el-col-item" size="small" v-model="detail_type" multiple clearable
              placeholder="筛选K站、S站、G站" @change="handeleSearchType">
              <el-option v-for="item in toolsOptions" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-col>
        </el-row>
      </template>
      <template v-else-if="searchOptions.length">
        <el-row :gutter="24" style="margin-top:10px;">
          <el-col :span="8">
            <el-select class="el-col-item" size="small" v-model="detail_type" multiple clearable :placeholder="searchOptPHolder" @change="handeleSearchType">
              <el-option v-for="item in searchOptions" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-col>
        </el-row>
      </template>
    </div>

    <div class="filter-container card-search">
      <el-form>
      
      <!-- 第二行 -->
      <el-row :gutter="24" style="margin-top:10px;">
        <!-- 开始时间 -->
        <el-col :span="9">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.time" border>
            开始时间：
            <el-date-picker size="small" style="width: (100% - 90px)" v-model="selItems.time" type="daterange" range-separator="至" start-placeholder="开始日期" value-format="yyyy-MM-dd" end-placeholder="结束日期">
            </el-date-picker>
          </el-checkbox>
        </el-col>
        <!-- 期望时间（筛选项参数仍为 expectTimeFrom/To） -->
        <el-col :span="9">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.expectTime" border>
            期望时间：
            <el-date-picker size="small" style="width: (100% - 120px)" v-model="selItems.expectTime" type="daterange" range-separator="至" start-placeholder="开始日期" value-format="yyyy-MM-dd" end-placeholder="结束日期">
            </el-date-picker>
          </el-checkbox>
        </el-col>
        <!-- 项目 2023-02-14 -->
        <el-col :span="6">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.keyWord" border>
            项目：
            <el-input class="check-input filter-item" style="width: calc(100% - 76px);" v-model="selItems.keyWord" placeholder="请输入项目名" size="small" clearable></el-input>
          </el-checkbox>
        </el-col>
      </el-row>
      <!-- 第三行 -->
      <el-row :gutter="24" style="margin-top:10px;">
        <!-- 上线环境 2021-10-22 -->
        <el-col :span="8">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.environment" border>
            上线环境：
            <el-select style="width: calc(100% - 90px)" size="small" placeholder="请选择流程状态" v-model="selItems.environment" :value="selItems.environment">
              <el-option label="预发环境" value="预发环境"></el-option>
              <el-option label="生产环境" value="生产环境"></el-option>
            </el-select>
          </el-checkbox>
        </el-col>
        <!-- 发布类型 2021-10-22 -->
        <el-col :span="8">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.releaseType" border>
          发布类型：
            <el-select style="width: calc(100% - 90px)" size="small" placeholder="请选择流程状态" v-model="selItems.releaseType" :value="selItems.releaseType">
              <!-- <el-option label="全部" value=""></el-option> -->
              <el-option label="紧急" value="紧急"></el-option>
              <el-option label="常规" value="常规"></el-option>
            </el-select>
          </el-checkbox>
        </el-col>
        <!-- 操作类型 2021-10-22 -->
        <el-col :span="8">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.operationType" border>
            操作类型：
            <el-select style="width: calc(100% - 90px)" size="small" placeholder="请选择流程状态" v-model="selItems.operationType" :value="selItems.operationType">
              <!-- <el-option label="全部" value=""></el-option> -->
              <el-option label="安全组防火墙" value="安全组防火墙"></el-option>
              <el-option label="扩缩服务节点" value="扩缩服务节点"></el-option>
              <el-option label="配置文件修改" value="配置文件修改"></el-option>
              <el-option label="服务节点迁移" value="服务节点迁移"></el-option>
              <el-option label="其他" value="其他"></el-option>
            </el-select>
          </el-checkbox>
        </el-col>
      </el-row>

      <!-- 第四行 -->
      <el-row :gutter="24" style="margin-top:10px;">
        <!-- 申请人 -->
        <el-col :span="8"><!--  style="width: (100% - 90px) !important;" -->
          <el-checkbox style="height: 48px;" v-model="selItems.checks.userName" border>
            申请人名：
            <div style="display: inline-block; width: calc(100% - 90px); height: 100%;">
              <el-input class="check-input filter-item" v-model="selItems.userName" placeholder="请输入申请人名" size="small" clearable>
                <!-- <template slot="prepend">申请人名：</template> -->
              </el-input>
            </div>
          </el-checkbox>
        </el-col>
        <!-- 流程状态 -->
        <el-col :span="8">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.finished" border>
            流程状态：
            <el-select style="width: calc(100% - 90px)" size="small" placeholder="请选择流程状态" v-model="selItems.finished" :value="selItems.finished">
              <!-- <el-option label="全部" value=""></el-option> -->
              <el-option label="审批中" value="-1"></el-option>
              <el-option label="人工结束" value="0"></el-option>
              <el-option label="自动结束" value="1"></el-option>
              <el-option label="强制结束" value="2"></el-option>
            </el-select>
          </el-checkbox>
        </el-col>
        <!-- 是否超时 2021-10-22 -->
        <el-col :span="8">
          <el-checkbox style="height: 48px;" v-model="selItems.checks.isOverTime" border>
            是否超时：
            <el-select style="width: calc(100% - 90px)" size="small" placeholder="请选择流程状态" v-model="selItems.isOverTime" :value="selItems.isOverTime">
              <!-- <el-option label="全部" value=""></el-option> -->
              <el-option label="已超时" value="1"></el-option>
              <el-option label="正常" value="0"></el-option>
            </el-select>
          </el-checkbox>
        </el-col>
      </el-row>

        <el-row :gutter="24" style="margin-top:10px;">
          <el-col :span="2">&nbsp;</el-col>
          <el-col :span="4">
            <el-button :loading="selItems.findLoad" @click="()=>{this.selFind()}">按勾选条件查询</el-button>
          </el-col>
          <el-col :span="4">
            <el-button :loading="selItems.importLoad" type="primary" @click="()=>{this.importSelFind()}">导出查询结果</el-button>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 数据列表 -->
    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="executionid" label="编号" width="100">
        <template slot-scope="scope">
          <el-tooltip effect="dark" :content="scope.row.executionid" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.executionid.slice(-6)}}</el-button>
					</el-tooltip>
          <el-tooltip effect="dark" content="复制编号" placement="top">
          <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy" :data-clipboard-text="'请审批我的流程，流程编号为：' + scope.row.executionid" @click="copy"></el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column align="left" prop="processTitle" label="流程标题" width="">
      </el-table-column>
      <el-table-column align="center" prop="processDefinitionName" label="申请类型" width="150">
      </el-table-column>

      <el-table-column align="center" label="上线环境" width="100">
        <template slot-scope="scope">
          <div class="project-Cycle" v-if="scope.row.contition">
            <el-tag v-if="scope.row.contition == '压测环境'" size="small" type="info" effect="dark">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '生产灰度'" size="small" type="success">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '预发灰度'" size="small" type="primary">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '生产环境' || scope.row.contition == '生产'" size="small" type="success" effect="dark">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '预发环境' || scope.row.contition == '预发'" size="small" type="primary" effect="dark">{{scope.row.contition}}</el-tag>
            <el-tag v-else size="small" type="info">{{scope.row.contition}}</el-tag>
          </div>
        </template>
      </el-table-column>

      <!-- 操作类型 2021-10-22 -->
      <el-table-column align="center" label="操作类型" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.processApplyEntity.operationType" size="small" effect="dark">{{scope.row.processApplyEntity.operationType}}</el-tag>
        </template>
      </el-table-column>

      <el-table-column align="center" label="发布类型" width="100">
        <template slot-scope="scope">
          <div class="project-Cycle" v-if="scope.row.processApplyEntity.releaseType">
						<el-tag v-if="scope.row.processApplyEntity.releaseType.indexOf('常规') > -1" size="small" type="primary" effect="dark">{{scope.row.processApplyEntity.releaseType}}</el-tag>
						<el-tag v-else-if="scope.row.processApplyEntity.releaseType.indexOf('紧急') > -1" size="small" type="danger" effect="dark">{{scope.row.processApplyEntity.releaseType}}</el-tag>
						<el-tag v-else size="small" effect="dark">{{scope.row.releaseType}}</el-tag>
					</div>
        </template>
      </el-table-column>

      <el-table-column align="center" label="项目" width="100">
        <template slot-scope="scope"><!-- change project_Cycle->keyWords 2023-02-14 -->
          <div class="project-Cycle" v-for="(item, index) in projectLabels(scope.row)" :key="index">
            <el-tag v-if="item" size="small" type="primary">{{item}}</el-tag>
          </div>
          <!-- <div class="project-Cycle" v-for="(item, index) in scope.row.project_Cycle" :key="index">
            <el-tag v-if="item" size="small" type="primary">{{item}}</el-tag>
          </div> -->
        </template>
      </el-table-column>

      <el-table-column align="center" prop="startTime" label="开始时间" width="170">
      </el-table-column>

      <el-table-column align="center" label="紧急度" width="80">
        <template slot-scope="scope">
          <span
            v-if="scope.row.processApplyEntity.urgency"
            :style="{ color: urgencyColor(scope.row.processApplyEntity.urgency), fontWeight: 600 }"
          >{{ scope.row.processApplyEntity.urgency }}</span>
        </template>
      </el-table-column>

      <el-table-column align="center" label="期望时间" width="170">
        <template slot-scope="scope">
          {{ formatDateOnly(scope.row.processApplyEntity.expectDate) }}
        </template>
      </el-table-column>

      <el-table-column align="left" label="预计完成时间" min-width="250">
        <template slot-scope="scope">
          <div v-if="scope.row.nodeExpectTimes && scope.row.nodeExpectTimes.length">
            <div
              v-for="(item, idx) in scope.row.nodeExpectTimes"
              :key="'net_' + idx"
              style="white-space: nowrap; font-size: 12px; line-height: 1.7;"
            >
              <el-tag size="mini" type="info" style="margin-right: 4px;">{{ item.userName }}</el-tag>
              · {{ item.taskName }} · <b>{{ formatDateOnly(item.expectCompleteTime) }}</b>
            </div>
          </div>
          <span v-else style="color:#c0c4cc;">—</span>
        </template>
      </el-table-column>

      <el-table-column align="center" prop="currentTaskName" label="审批节点" width="150">
      </el-table-column>
      <el-table-column align="center" prop="processApplyEntity.userName" label="申请人" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.processApplyEntity.userName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="processApplyEntity.userName" label="状态" width="100">
        <template slot-scope="scope">
          <!-- <el-tag v-if="scope.row.finished" type="info" size="small" effect="dark">已结束</el-tag> -->
          <div v-if="scope.row.finished">
            <el-tag v-if="scope.row.processApplyEntity.endType == '1'" type="info" size="small" effect="dark">自动结束</el-tag>
            <el-tag v-else-if="scope.row.processApplyEntity.endType == '2'" type="info" size="small" effect="dark">强制结束</el-tag>
            <el-tag v-else-if="scope.row.processApplyEntity.endType == '0' && scope.row.endTime" type="info" size="small" effect="dark">人工结束</el-tag>
            <el-tag v-else-if="scope.row.processApplyEntity.endType == '0' && !scope.row.endTime" type="primary" size="small" effect="dark">审批中</el-tag>
          </div>
          <el-tag v-else type="primary" size="small" effect="dark">审批中</el-tag>
        </template>
      </el-table-column>

      <!-- 是否超时 2021-10-22 -->
      <el-table-column align="center" prop="" label="是否超时" width="150">
        <template slot-scope="scope">
          <div class="project-Cycle">
            <el-tag v-if="!scope.row.overTime" size="small" type="primary" effect="dark">正常</el-tag>
            <el-tag v-else size="small" effect="dark">已超时</el-tag>
          </div>
        </template>
      </el-table-column>
      <!-- 评分值 2021-10-22 -->
      <el-table-column align="center" prop="processApplyEntity.processScore" label="评分值" width="150">
      </el-table-column>

      <el-table-column label="流程详情" align="center" width="125" fixed="right">
        <template slot-scope="scope">
          <div class="myProcess">
            <el-button type="primary" @click="openDetails(scope.row)" size="mini" icon="el-icon-info">查看详情</el-button>
            <el-button type="primary" v-if="scope.row.formkey =='appPermissionForm'" @click="handleRestartTheProcess(scope.row)" size="mini"
              icon="el-icon-document-copy">复制流程</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
          layout="total, sizes, prev, pager, next, jumper" :total="total">
        </el-pagination>
      </div>
    </footer>

    <!-- <el-drawer :title="drawerTitle + '：' + openDetailTitle" :visible.sync="drawer" direction="rtl" size="100%">
      <processDrawer :scope="scope" :buttons="buttons" @refresh="onterminate"></processDrawer>
    </el-drawer> -->

  </main>
</template>

<script>
import Clipboard from "clipboard";
import { resultAnalysis, projectLabels } from '@/utils/resultReduction'
import style from "@/styles/variables.scss";
// import processDrawer from "./processDrawer";
export default {
  // components: { processDrawer },
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 700
      },

      currentI: null,
      currentD: null,
      switch_arrow: false,
      arrowText: '展开',
      arrowIcon: 'el-icon-arrow-down',
      styleOption: {
        maxHeight: '82px',
      },

      urltest: '',
      buttons: {},
      undertakeData: [],
      tableData: [],
      total: 0,
      dialogTableVisible: false,
      dialogVisible: false,
      alertimg: "",
      modelId: "",
      user_id: "",
      drawer: false,
      drawerTitle: "",
      title: "我参与的正在运行的流程",
      options: [],
      selItems: { // 可被勾选的查询选项集合 2021-10-22
        checks: {}, // 选项
        time: '',
        expectTime: '',
        keyWord: '', // add 2023-02-14
        environment: '',
        releaseType: '',
        operationType: '',
        userName: '',
        finished: '',
        isOverTime: '',
        importLoad: false, // 导出等待初始化
      },
      selection: "",
      // value1: "",
      value3: "",
      value4: "",
      // userName: "",
      modeStyle: "card",
      loading: false,
      terminateVb: false,
      procInstId: "",
      page: 1,
      limit: 10,
      processTitle: "",
      openDetailTitle: "",
      search: "",
      scope: null,
      visiableShow: false,
      reason: "",
      disabled: false,
      loadingBTN: false,
      // dateValue: [],
      detail_type: [],
      options1: [
        {
          value: '',
          label: '全部状态'
        },
        {
          value: 0,
          label: '审批中'
        },
        {
          value: 1,
          label: '已结束'
        }
      ],
      detailOptions: [ // 针对BW应用发布流程
        {
          label: 'KST',
          value: 'KST'
        },
        // {
        //   label: 'Y0', // del with 117 2021-12-03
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
      ],
      toolsOptions: [ // 针对运维需求工单流程 add 2021-10-11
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
        }, {
          value: '公共',
          label: '公共'
        }, {
          value: '其他',
          label: '其他'
        }
      ],
      searchOptions: [], // 通用项目筛选 add 2022-05-17
      searchOptPHolder: '', // 筛选框内容 add 2022-05-17
      mode: 1, // 列表模式：1，原来模式；2，按钮查询 add 2021-10-30
    };
  },

  created() {
    let id = this.$route.query.id;
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.user_id = userData.user.id;
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;
    this.keyList();

    if (id) {
      this.search = id;
      this.onsearch();
    } else if (this.$route.params.cache) {
      // 复原搜索栏参数
      this.restoreOptions();
    } else {
      this.getdata()
    }

  },


  methods: {
    projectLabels,
    urgencyColor(val) {
      if (val === "高") return "#f56c6c";
      if (val === "中") return "#e6a23c";
      return "#909399";
    },
    formatDateOnly(val) {
      if (!val) return "";
      return String(val).trim();
    },
    /**
     * 复原搜索栏参数
     * 2021-10-11
     */
    restoreOptions (noGet) {
        let cache_data = localStorage.getItem('search_data')
        // console.log(`cache_data >> ... [${cache_data}]`);
        cache_data = JSON.parse(cache_data)
        // this.value1 = cache_data.finished
        this.value3 = cache_data.title
        this.value4 = cache_data.text
        // this.userName = cache_data.userName
        this.selection = cache_data.processDefinitionKey;
        this.search = cache_data.processInstanceId
        if (cache_data.detail && cache_data.detail.length) {
          this.detail_type = cache_data.detail.split(",");
        } else {
          this.detail_type = [];
        }
        // cache_data.startTime ? this.dateValue[0] = cache_data.startTime : this.dateValue = []
        // cache_data.endTime ? this.dateValue[1] = cache_data.endTime : this.dateValue = []
        this.page = cache_data.page
        this.limit = cache_data.size;
        this.switch_arrow = cache_data.sarrow;
        this.initUnfold();

        // 复原分类搜索激活状态
        if (this.selection) {
          this.currentI = Number(localStorage.getItem('currentI'))
          this.currentD = Number(localStorage.getItem('currentD'))
        }
        if (!noGet) {
          this.getdata(cache_data);
        }
    },
    /** 查询全部分类 */
    handleSearchAllType() {
      this.currentI = null;
      this.currentD = null;
      this.selection = '';
      this.detail_type = []; // add 2022-09-17 因leiz测试发现的bug
      this.proxyData(); // change 2021-10-30
      this.getSearchOptions();
    }, // handleSearchAllType
    /**
     * 初始化展开收起部分
     * 2021-10-11
     */
    initUnfold() {
      if (this.switch_arrow) {
        this.arrowText = '收起'
        this.arrowIcon = 'el-icon-arrow-up'
        this.styleOption = { height: 'auto' }
      } else {
        this.arrowText = '展开'
        this.arrowIcon = 'el-icon-arrow-down'
        this.styleOption = { maxHeight: '82px' }
      }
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

      this.selection = key;
      this.proxyData(); // change 2021-10-30
      this.getSearchOptions();
    }, // headleSearchTypeName
    /**
     * TODO: 得到相关项目
     * 2022-05-17
     */
    getSearchOptions() {
      const self = this;
      if (!this.selection) {
        self.searchOptions = [];
        return;
      }
      let params = {
        code: this.selection,
      };
      // appReleasePublishProcess
      let url = this.baseURL + this.site.basicConfigCode;
      this.$get(url, params).then((res) => {
        // console.log('getSearchOptions ... ', res);
        if (res && res.code === 0 && res.object) {
          if (Array.isArray(res.object)) {
            let options = [];
            let searchOptPHolder = '';
            res.object.forEach((d)=>{
              options.push({
                label: d.baseName,
                value: d.baseName
              });
              if (searchOptPHolder) {
                searchOptPHolder += '、' + d.baseName;
              } else {
                searchOptPHolder = '筛选' + d.baseName;
              }
            });
            self.searchOptions = options;
            self.searchOptPHolder = searchOptPHolder;
          } else {
            self.searchOptions = [];
          }
        } else {
          self.searchOptions = [];
        }
      }).catch(()=>{
        self.searchOptions = [];
      });
    }, // getSearchOptions

    /** 搜索SKT类型 */
    /**
     * 针对bw应用项目
     */
    handeleSearchType(value) {
      let that = this;
      // that.selection = '';
      that.currentI = null;
      that.currentD = null;
      // if (that.switch_arrow) {
      //   that.arrowText = '展开'
      //   that.arrowIcon = 'el-icon-arrow-down'
      //   that.styleOption = { maxHeight: '82px' }
      //   that.switch_arrow = false;
      // }
      this.onsearch();
    },
    /** 条件帅选列表 */
    keyList() {
      let self = this;
      let options = [];
      self
        .$get(self.baseURL + self.site.processList + "/" + this.user_id)
        .then((res) => {
          if (res.code == 0) {
            self.options = res.object;
          }
        });
    },

    /** 获取我参与的已结束的流程 */
    getdata(cache) {
      let self = this;
      self.loading = true;
      let data = {}

      if (cache) {
        data = cache
      } else {
        let detail = self.detail_type.join(',');
        if (detail.indexOf(',') === 0) {
          detail = detail.substring(1);
        }

        let conds = this.tickCondition();
        if (self.selection) {
          conds.processDefinitionKey = self.selection;
        }

        data = {
          ...conds,
          // finished: self.value1,
          title: self.value3 ? self.value3.trim() : '',
          text: self.value4 ? self.value4.trim() : '',
          // userName: self.userName,
          processInstanceId: self.search ? self.search.trim() : '',
          detail: detail,
          // startTime: self.dateValue ? self.dateValue[0] : '',
          // endTime: self.dateValue ? self.dateValue[1] : '',
          page: self.page,
          size: self.limit
        }
      }
      data.processDefinitionKey = self.selection;

      // console.log(` processDefinitionKey > [${self.selection}]... [${JSON.stringify(data)}]`);
    
      // 缓存查询参数
      let cacheData = {... data};
      cacheData.sarrow = self.switch_arrow;
      localStorage.setItem('search_data', JSON.stringify(cacheData))

      self.$get(self.baseURL + self.site.processlistPage, data).then((res) => {
        self.listBak(res, data);
        self.restoreOptions(true); // add 2021-10-11
        // if (res.code == 0) {
        //   res.object.content.forEach((e) => { e.processApplyEntity.detail = JSON.parse(e.processApplyEntity.detail)[0] });
        //   res.object.content.forEach(item => {
        //     if (item.processApplyEntity.detail.forEach) {
        //       item.processApplyEntity.detail.forEach(elem => {
        //         if (elem.name == '项目' || elem.name === '平台') {
        //           item.project_Cycle = elem.value.split('、');
        //         }
        //         if (elem.name == '上线环境' || elem.name == '发布环境') {
        //           item.contition = elem.value;
        //         }
        //         if (elem.name == '发布类型') {
        //           item.releaseType = elem.value
        //         }
        //       });
        //     } else { // add 2021-10-26
        //     }
        //   });
        //   self.total = res.object.totalElements;
        //   self.tableData = res.object.content;
        //   console.log(self.tableData)
        //   self.loading = false;
        //   self.restoreOptions(true); // add 2021-10-11
        // }
      });
    },

    /**
     * 列表数据返回统一处理
     * add 2021-10-29
     */
    listBak(res, data) {
      let self = this;
      if (res.code == 0) {
        res.object.content.forEach((e) => {
          if (!e.processApplyEntity) {
            return;
          }
          e.processApplyEntity.detail = JSON.parse(e.processApplyEntity.detail)[0];
          if (e.processApplyEntity.keyWord) { // add 2023-03-03
            let kws = e.processApplyEntity.keyWord.split('、');
            e.keyWords = kws;
          }
        });
        res.object.content.forEach(item => {
          if (item.processApplyEntity.detail.forEach) {
            item.processApplyEntity.detail.forEach(elem => {
              item = resultAnalysis(elem, item)
            });
          } else { // add 2021-10-26
          }
        });
        self.total = res.object.totalElements;
        self.tableData = res.object.content;
        // console.log(self.tableData)
      }
      self.loading = false;

    }, // listBak

    /**
     * 得到勾选结果
     * add 2021-10
     */
    selFind() {
      // console.log(' selFind ... ');
      let conds = this.tickCondition();
      // console.log('conds ... ', conds);
      if (!conds || !Object.keys(conds).length) {
        this.onsearch();
        return;
      }
      this.page = 1;
      this.mode = 2;
      this.buttonData();
    }, //selFind
    /**
     * 按钮查找数据
     */
    buttonData(){
      this.getdata();
      // let that = this;
      // let conds = this.tickCondition();
      // if (that.selection) {
      //   conds.processDefinitionKey = that.selection;
      // }
      // conds.page = that.page;
      // conds.size = that.limit ? that.limit : 10;
      // that.$get(that.baseURL + that.site.process.processList, conds).then((res) => {
      //   that.listBak(res, conds);
      // });
    }, // buttonData
    importModel1() { // add 2022-09-14
      let self = this;
      let detail = self.detail_type.join(',');
      if (detail.indexOf(',') === 0) {
        detail = detail.substring(1);
      }
      let conds = this.tickCondition();
      if (!conds.startTime || !conds.endTime) { // add 2022-09-17
        this.$message.warning('需要勾选“开始时间”并选择时间范围后，才可进行导出操作...');
        return;
      }
      self.selItems.importLoad = true;
      if (self.selection) {
        conds.processDefinitionKey = self.selection;
      }
      let data = {
        ...conds,
        // finished: self.value1,
        title: self.value3,
        text: self.value4,
        // userName: self.userName,
        processInstanceId: self.search,
        detail: detail,
        // startTime: self.dateValue ? self.dateValue[0] : '',
        // endTime: self.dateValue ? self.dateValue[1] : '',
        // page: self.page,
        // size: self.limit
      }
      data.processDefinitionKey = self.selection;
      // self.selItems.importLoad = true;
      self.$getdown(self.baseURL + self.site.process.processImport, data).then((res) => {
        console.log(` bak importModel1 ... `, res);
        if (!res) {
          self.$message.warning('未知的数据问题... ');
        } else if (res.code === undefined) {
          // 正确情况 
          self.downloadCode(res, "application/vnd.ms-excel");
          // self.selItems.importLoad = false;
        } else {
          if (res.msg) {
            self.$message.warning(res.msg);
          } else {
            self.$message.warning('未知的后端处理问题... ');
          }
        }
        self.selItems.importLoad = false;
      });
    }, // 
    /**
     * 条件导出数据
     */
    importSelFind() {
      // if (!this.selection) { // add 2022-09-17
      //   this.$message.warning('选定一个流程后，才可进行导出操作...');
      //   return;
      // }
      // console.log(' importSelFind ... ');
      // if (this.mode === 1) {
      this.importModel1();
      //   return;
      // }
      // let conds = this.tickCondition();
      // console.log('conds ... ', conds);
      // if (!conds || !Object.keys(conds).length) {
      //   this.$message.warning('您还未勾选条件，或所勾选条件还没有输入或选择内容 ... ');
      //   return;
      // }
      // let that = this;
      // if (that.selection) {
      //   conds.processDefinitionKey = that.selection;
      // }
      // that.selItems.importLoad = true;
      // that.$getdown(that.baseURL + that.site.process.processImport, conds).then((res) => {
      //   console.log(` bak importSelFind ... `, res);
      //   that.downloadCode(res, "application/vnd.ms-excel");
      //   that.selItems.importLoad = false;
      // });
    },
    downloadCode(res, type) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      let time = this.$moment(new Date()).format("YYYYMMDDHHmmss");
      elink.download = `流程列表_${time}.xlsx`;
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    },
    /**
     * 得到勾选条件
     */
    tickCondition() {
      // console.log(' --- tickCondition --- ');
// 开始时间开始       --- startTime
// 开始时间结束       --- endTime
// 预计完成时间开始   --- expectTimeFrom
// 预计完成时间结束   --- expectTimeTo
// 流程状态          --- finished
// 申请人            --- userName
// 发布类型          --- releaseType
// 操作类型          --- operationType
// 上线环境          --- environment
// 是否超时          --- isOverTime
      let that = this;
      let selItems = this.selItems;
      // console.log('selItems ... ', selItems);
      // let hasopt = false;
      let cont = {};
      for (let key in selItems.checks) {
        if (!selItems.checks[key]) {
          continue;
        }
        if (key === 'time') {
          if (!selItems.time || !selItems.time.length || selItems.time.length !== 2) {
            that.$message.warning('请输入开始时间范围 ... ');
            return;
          }
          cont.startTime = selItems.time[0] + ' 00:00:00';
          cont.endTime = selItems.time[1] + ' 23:59:59';
        } else if (key === 'expectTime') {
          if (!selItems.expectTime || !selItems.expectTime.length || selItems.expectTime.length !== 2) {
            that.$message.warning('请输入期望时间范围 ... ');
            return;
          }
          cont.expectTimeFrom = selItems.expectTime[0] + ' 00:00:00';
          cont.expectTimeTo = selItems.expectTime[1] + ' 23:59:59';
        } else {
          // 通用部分
          if (selItems[key] !== undefined && selItems[key] !== '') {
            cont[key] = selItems[key];
          } else {
            // cont[key] = '';
          }
        }
      }
      return cont;
    }, // tickCondition

    /** 查看详情 */
    openDetails(scope) {
      // this.scope = scope;
      // this.procInstId = scope.processInstanceid;
      // this.openDetailTitle = scope.processTitle;
      // this.drawerTitle = scope.processDefinitionName;
      // this.drawer = true;
      let details = { scope: scope, buttons: this.buttons, type: 'all' };
      // console.log(details)
      sessionStorage.setItem('details', JSON.stringify(details))
      this.$router.push({
        name: "processDrawer",
        // params: { scope: scope, buttons: this.buttons, type: 'all' },
      });
      // change 2021-12-05
      // let surl = window.location.protocol+"//"+window.location.host + '/processDrawer';
      // if (this.$cPort) {
      //   surl += `?&port=${this.$cPort}`;
      // }
      // console.log(` openDetails url [${surl}] ... `);
      // window.open(surl)
    },

    /** 重启&复制流程 */
    handleRestartTheProcess(row) {
      if(row.processDefinitionName==='ip加白审批流程') return  this.$message.warning('ip加白审批流程暂不支持');
      let that = this;
      that.heade = row.processDefinitionName;
      that.title = row.processTitle;
      that.modelId = row.processDefinitionId;
      that.$get(that.baseURL + that.site.processFormData + "/" + row.processDefinitionId, {
        processInstanceId: row.processInstanceid
      }).then((res) => {

        if (res.code != 0) {
          that.$message.warning(res.msg);
          return;
        }
        if (!res.object.formKey) {
          that.$message.warning('不支持非定制流程表单');
          return;
        }
        // that.modeVisible = true;
        that.modelKey = res.object.modelKey;

        // 处理回溯数组对象
        let objArr = [];
        let data = JSON.parse(res.object.formValue);
        data.forEach(elem => {
          elem.forEach(item => {
            // 删除原有上传文件
            for (let key in item) {
              delete item.files;
            }
            objArr.push(item);
          })
        });
        objArr.shift(); // 删除第一个对象"status"
        that.detail = JSON.stringify(objArr);

        let params = {
          header: that.heade,
          title: that.title,
          modelKey: that.modelKey,
          modelId: that.modelId,
          reboot: that.reboot,
          detail: that.detail,
          formKey: res.object.formKey,
          type: 'all'
        };
        sessionStorage.setItem('params', JSON.stringify(params))
        this.$router.push({
          name: "drawer",
          // params: { header: that.heade, 
          //           title: that.title, 
          //           modelKey: that.modelKey, 
          //           modelId: that.modelId, 
          //           reboot: that.reboot, 
          //           detail: that.detail, 
          //           formKey: res.object.formKey, 
          //           type: 'all' },
        });

      })
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.proxyData();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.proxyData();
    },
    /**
     * 获取数据代理
     * add 2021-10-30
     */
    proxyData() {
      if (this.mode === 1) {
        this.getdata();
      } else {
        this.buttonData();
      }
    }, // proxyData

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

    /** 搜索 */
    onsearch() {
      this.page = 1;
      this.mode = 1;
      this.getdata();
    }
  },
  watch: {

  }
};
</script>
<style scoped>
.check-input .el-input-group__prepend {
  padding: 0 !important;
}
</style>
<style lang="scss" scoped>
@import "./process.scss";
</style>
