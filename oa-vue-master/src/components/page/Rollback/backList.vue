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
              <el-input class="filter-item" v-model="fdata.processInstanceId" size="small" clearable
                placeholder="请输入流程编号" suffix-icon="el-icon-search" v-on:input="onsearch">
                <template slot="prepend">流程编号</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程标题"
                v-model="fdata.title" v-on:input="onsearch" clearable>
                <template slot="prepend">流程标题</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程内容"
                v-model="fdata.text" v-on:input="onsearch" clearable>
                <template slot="prepend">流程内容</template>
              </el-input>
            </el-col>
          </el-row>

        </div>

        <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
          <el-table-column align="center" prop="executionid" label="流程编号" width="100">
            <template slot-scope="scope">
              <el-tooltip effect="dark" :content="scope.row.executionid" placement="bottom">
                <el-button class="tag-read" size="small" type="text">{{ scope.row.executionid.slice(-6) }}</el-button>
              </el-tooltip>
              <el-tooltip effect="dark" content="复制编号" placement="top">
                <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy"
                  :data-clipboard-text="scope.row.executionid" @click="copy"></el-button>
              </el-tooltip>
            </template>
          </el-table-column>
          <el-table-column align="left" prop="processTitle" label="流程标题" width="">
          </el-table-column>
          <el-table-column align="center" prop="processDefinitionName" label="申请类型" width="150">
          </el-table-column>
          <el-table-column align="center" label="上线环境" width="100">
            <template slot-scope="scope">
              <div class="project-Cycle" v-if="scope.row.processApplyEntity.environment">
                <el-tag v-if="scope.row.processApplyEntity.environment == '压测环境'" size="small" type="info"
                  effect="dark">{{ scope.row.processApplyEntity.environment }}</el-tag>
                <el-tag v-else-if="scope.row.processApplyEntity.environment == '生产灰度'" size="small"
                  type="success">{{ scope.row.processApplyEntity.environment }}</el-tag>
                <el-tag v-else-if="scope.row.processApplyEntity.environment == '预发灰度'" size="small"
                  type="primary">{{ scope.row.processApplyEntity.environment }}</el-tag>
                <el-tag
                  v-else-if="scope.row.processApplyEntity.environment == '生产环境' || scope.row.processApplyEntity.environment == '生产'"
                  size="small" type="success" effect="dark">{{ scope.row.processApplyEntity.environment }}</el-tag>
                <el-tag
                  v-else-if="scope.row.processApplyEntity.environment == '预发环境' || scope.row.processApplyEntity.environment == '预发'"
                  size="small" type="primary" effect="dark">{{ scope.row.processApplyEntity.environment }}</el-tag>
                <el-tag v-else size="small" type="info">{{ scope.row.processApplyEntity.environment }}</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column align="center" label="项目" width="100">
            <template slot-scope="scope">
              <div class="project-Cycle">
                <el-tag size="small" type="primary">{{ scope.row.processApplyEntity.projectName }}</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="processApplyEntity.userName" label="申请人" width="120">
            <template slot-scope="scope">
              <el-tag size="small" type="info">{{ scope.row.processApplyEntity.userName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="currentTaskName" label="审批节点" width="150">
          </el-table-column>
          <el-table-column align="center" prop="finished" label="状态" width="100">
            <template slot-scope="scope">
              <!-- <el-tag v-if="scope.row.finished" size="small" type="info" effect="dark">已结束</el-tag> -->
              <div v-if="scope.row.finished">
                <el-tag v-if="scope.row.processApplyEntity.endType == '0'" type="info" size="small"
                  effect="dark">人工结束</el-tag>
                <el-tag v-if="scope.row.processApplyEntity.endType == '1'" type="info" size="small"
                  effect="dark">自动结束</el-tag>
                <el-tag v-if="scope.row.processApplyEntity.endType == '2'" type="info" size="small"
                  effect="dark">强制结束</el-tag>
              </div>
              <el-tag v-else type="" size="small" effect="dark">审批中</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="startTime" label="创建时间" width="180">
          </el-table-column>
          <el-table-column align="center" prop="canRollback" label="是否支持回滚" width="100">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.canRollback" type="" size="small">支持</el-tag>
              <el-tag v-else type="info" size="small" effect="dark">不支持</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" label="操作" width="100">
            <template slot-scope="scope">
              <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->
              <el-button v-if="scope.row.canRollback" type="primary" @click="openApproval(scope.row)" size="mini"
                icon="el-icon-finished">回滚</el-button>
            </template>
          </el-table-column>
        </el-table>
        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="20" layout="total, sizes, prev, pager, next, jumper"
              :total="total">
            </el-pagination>
          </div>
        </footer>
        <!-- <el-drawer title="审批详情" :visible.sync="detailsDrawer" size="50%">
      <approval :data="detailData"></approval>
    </el-drawer> -->

        <!-- <el-drawer ref="drawer" title="审批详情" v-if="approvalDrawer" :visible.sync="approvalDrawer" size="50%">
      <review :datas="approvalData" @refresh="getData"></review>
    </el-drawer> -->
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/backList"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>
  </main>
</template>

<script>
import Clipboard from "clipboard";
import review from "../Approval/review";
import approval from "../Approval/approval";
import { resultAnalysis } from '@/utils/resultReduction'
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  name: "backList",
  components: { approval, review },
  data() {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/backList`,
      activeName: 'a',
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
      undertakeData: [],
      descriptors: [],
      data: {},
      cont: [],
      nodeName: '',
      Details: [],
      username: '',
      fApi: {},
      rule: [],
      search: '',
      // page: 1,
      // pageNumber: 20,
      total: 0,
      dialogVisible: false,
      undertakeData: [],
      buttons: {},
      fdata: { // 提交数据集合

      }, // fdata
      page: { // 分页信息
        pageSize: 1, // int：当前页
        pageNumber: 10, // 页数据量
      }, // page
      appTypeList: [],
      dateValue: [],
      currentI: null,
      currentD: null,
      switch_arrow: false,
      arrowText: '展开',
      arrowIcon: 'el-icon-arrow-down',
      styleOption: {
        maxHeight: '82px',
      },
    }
  },

  computed: {},
  watch: {},

  created() {
    let userData = JSON.parse(sessionStorage.getItem('user'))

    this.user_id = userData.user.id
    this.keyList();
    let buttons = {}
    userData.buttons.forEach(e => {
      buttons[e.code] = true
    })
    this.buttons = buttons
    this.getData()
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

    getData() {
      let self = this
      this.fdata.processDefinitionKey = this.appType
      let params = {
        ...this.fdata,
        ...this.page,
      };
      if (params.processInstanceId) {
        params.processInstanceId = params.processInstanceId.trim();
      }
      if (params.title) {
        params.title = params.title.trim();
      }
      if (params.text) {
        params.text = params.text.trim();
      }
      self.loading = true
      self
        .$get(self.baseURL + self.site.rollbacklist, params)
        .then(res => {
          if (res.code == 0) {
            res.object.content.forEach((e) => {
              e.processApplyEntity.detail = JSON.parse(e.processApplyEntity.detail)[0];
              if (e.processApplyEntity.keyWord) { // add 2023-03-04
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
              let canRollback = false;
              item.processApplyEntity.detail.forEach(elem => {

                if (elem.id === 'application' && elem.children && elem.children.length) {
                  elem.children.forEach(e => {
                    e.forEach(da => {
                      if (da.parameters.canRollback == "支持") {
                        canRollback = true
                      }
                    })
                  })
                }
              });
              item.canRollback = canRollback
            });
            console.log(res.object.content)
            // res.object.content.
            this.tableData = res.object.content
            this.total = res.object.totalElements
          }
          this.loading = false
        })
    },

    /** 搜索 */
    onsearch() {
      this.page.pageSize = 1
      this.getData()
    },
    onsearchtime() {
      this.fdata.startTime = this.dateValue ? this.dateValue[0] : '',
        this.fdata.endTime = this.dateValue ? this.dateValue[1] : '',
        this.page.pageSize = 1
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

      let details = { scope: row, buttons: this.buttons, type: 'backList' };
      console.log(details)
      sessionStorage.setItem('details', JSON.stringify(details))
      this.$router.push({
        name: "processDrawer",
      });
    },

    /** 翻页 */
    handleSizeChange(val) {
      this.page.pageNumber = val

      this.getData()
    },
    handleCurrentChange(val) {
      this.page.pageSize = val;
      this.getData()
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