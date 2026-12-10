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
              <el-input v-model="userName" placeholder="请输入申请人名，按回车搜索。" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable @keyup.enter.native="onsearch">
                <template slot="prepend">申请人名</template>
              </el-input>
            </el-col>
            <!-- <el-col :span="8">
          <el-select class="el-col-item" size="small" placeholder="请选择申请类型" v-model="appType" @change="onsearch"
            filterable clearable>
            <el-option v-for="item in appTypeList" :key="item.key" :label="item.name" :value="item.key">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="8"></el-col> -->
          </el-row>

          <!-- <div class="refresh">
        <el-button :type="btnType" icon="el-icon-alarm-clock" size="mini" @click="clickAutoRefresh">{{btnText}}
        </el-button>
        <el-input v-model="second" :disabled="disabled" size="small" maxlength="3"
          onkeyup="value=value.replace(/[^\d]/g,'')">
          <template slot="append">秒</template>
        </el-input>
        <el-button :loading="refresh" type="primary" icon="el-icon-refresh" size="mini" @click="refreshTable">刷新
        </el-button>
      </div> -->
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

          <el-table-column align="left" prop="processApply.title" label="流程标题"></el-table-column>

          <el-table-column align="center" prop="type" label="审批事项" width="150"></el-table-column>

          <el-table-column align="center" prop="processApply.userName" label="申请人" width="100">
            <template slot-scope="scope">
              <el-tag size="small" type="info">{{ scope.row.processApply.userName }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column align="center" prop="name" label="审批节点" width="150"></el-table-column>

          <!-- <el-table-column align="center" prop="assignee" label="任务状态" width="140">
        <template slot-scope="scope">
          <el-tooltip v-if="!scope.row.assignee" effect="dark" content="点击锁定当前任务，只允许当前用户审批该任务。" placement="top">
            <el-button :disabled="scope.row.lockDisabled" type="info" size="mini" :icon="scope.row.lockIcon"
              @click="handleLock(scope.row)">
              {{scope.row.lockText}}
            </el-button>
          </el-tooltip>

          <el-button :disabled="scope.row.lockDisabled" v-if="scope.row.assignee == user_id" type="success" size="mini"
            :icon="scope.row.unlockIcon" @click="handleUnlock(scope.row)">{{scope.row.unlockText}}</el-button>

          <el-tooltip v-if="scope.row.assignee != null && scope.row.assignee != '' && scope.row.assignee != user_id"
            effect="dark" content="其他用户正在审批该任务" placement="top">
            <el-tag size="medium" type="warning">任务已锁定</el-tag>
          </el-tooltip>
        </template>
      </el-table-column> -->

          <el-table-column align="center" prop="createTime" label="创建时间" width="170"></el-table-column>

          <el-table-column align="center" label="操作" width="100">
            <template slot-scope="scope">
              <el-button type="primary" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button>

              <!-- <el-button v-if="scope.row.name != '验收' && scope.row.name != '确认'" type="primary"
              @click="ondialogDelegateUser(scope.row)" size="mini" icon="el-icon-user-solid">
              添加审批人
            </el-button> -->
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
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/myWithdraw"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>
  </main>
</template>

<script>
import Clipboard from "clipboard";
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  data() {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/myWithdraw`,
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
      // approvalDrawer: false,
      // agentVisible: false,
      loading: true,
      refresh: false,
      switch: false,
      btnType: 'primary',
      // btnText: '自动',
      // timer: null,
      disabled: false,
      detailData: null,
      approvalData: null,
      // drawerTiele: null,
      undertakeData: [],
      reviewData: null,
      dialogVisible: false,
      lockDisabled: false,
      // rolesStatus: false,
      optionsUse: [],
      taskID: '',
      userID: ''
    };
  },

  created() {
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.user_id = userData.user.id;
    this.keyList();
    /** 进入页面判断链接是否携带参数 */
    let id = this.$route.query.processInstanceId;
    if (id) {
      this.search = id;
      this.onsearch();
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

      // 复原分类搜索激活状态
      if (this.appType) {
        this.handleUnfold();
        this.currentI = Number(localStorage.getItem('currentI'))
        this.currentD = Number(localStorage.getItem('currentD'))
      }

      this.getData(cache_data)

    } else {
      this.getData()
    }

  },

  methods: {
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

      // 缓存分类查询激活状态
      localStorage.setItem('currentI', index)
      localStorage.setItem('currentD', i)

      this.appType = key;
      this.onsearch();
    },
    /** 申请类型列表 */
    keyList() {
      this.$get(this.baseURL + this.site.processList + "/" + this.user_id).then(res => {
        if (res.code == 0) {
          this.appTypeList = res.object;
        }
      })
    },

    /** 获取指派给我的任务和我能申领的任务 */
    getData(cache) {
      let that = this;
      that.loading = true;
      let data = {};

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
        }
      }

      // 缓存查询参数
      localStorage.setItem('search_data', JSON.stringify(data))

      that.$get(that.baseURL + that.site.alreadyApprove_list, data).then((res) => {
        if (res.code == 0) {
          res.object.content.map((e) => { e.createTime = that.$moment(new Date(e.createTime)).format("YYYY-MM-DD HH:mm:ss") });
          res.object.content.forEach((e) => { e.processApply.detail = JSON.parse(e.processApply.detail)[0] });
          that.tableData = res.object.content;
          that.total = res.object.totalElements
        }
        setTimeout(() => {
          that.loading = false;
        }, 250);
      });
    },

    /** 搜索 */
    onsearch() {
      this.page = 1;
      this.getData();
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

    /** 查看详情 */
    openDetail(row) {
      let approve = { scope: row, type: 'withdraw' };
      sessionStorage.setItem('approve', JSON.stringify(approve))
      this.$router.push({
        name: "processApprove",
      });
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

  watch: {},
};
</script>
<style lang="scss" scoped>
@import "../Process/process.scss";

.iframe {
  width: 100%;
  height: 900px;
}
</style>
