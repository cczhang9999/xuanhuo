<template>
  <main class="content-main">

    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input class="filter-item" placeholder="请输入审批编号" size="small" clearable
            suffix-icon="el-icon-search" v-model="search" v-on:input="onsearch">
            <template slot="prepend">审批编号</template>
          </el-input>
        </el-col>
        <el-col :span="8"></el-col>
        <el-col :span="8"></el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="executionId" label="流程编号" width="100">
        <template slot-scope="scope">
          <el-tooltip effect="dark" :content="scope.row.executionId" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.executionId.slice(-6)}}</el-button>
					</el-tooltip>
        </template>
      </el-table-column>
      <el-table-column align="left" prop="processApply.title" label="流程标题" width="">
      </el-table-column>
      <el-table-column align="center" prop="type" label="申请类型" width="150">
      </el-table-column>
      <el-table-column align="center" prop="processApply.userName" label="申请人" width="120">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.processApply.userName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="name" label="审批节点" width="150">
      </el-table-column>
      <el-table-column align="center" prop="createTime" label="创建时间" width="180">
      </el-table-column>
      <el-table-column align="center" label="操作" width="100">
        <template slot-scope="scope">
          <!-- <el-button type="text" @click="openDetail(scope.row)" size="mini" icon="el-icon-info">详情</el-button> -->
          <el-button type="primary" @click="openApproval(scope.row)" size="mini" icon="el-icon-finished">审批</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- <el-drawer title="审批详情" :visible.sync="detailsDrawer" size="50%">
      <approval :data="detailData"></approval>
    </el-drawer> -->

    <!-- <el-drawer ref="drawer" title="审批详情" v-if="approvalDrawer" :visible.sync="approvalDrawer" size="50%">
      <review :datas="approvalData" @refresh="getData"></review>
    </el-drawer> -->

  </main>
</template>

<script>
import review from "../Approval/review";
import approval from "../Approval/approval";
import style from "@/styles/variables.scss";
export default {
  components: { approval, review },
  data() {
    return {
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
      page: 1,
      dialogVisible: false,
      undertakeData: []
    }
  },

  computed: {},
  watch: {},

  created() {
    this.user_id = JSON.parse(sessionStorage.getItem('user')).user.id
    this.getData()
  },

  methods: {
    /** 获取指派给我的任务和我能申领的任务 */
    getData(page) {
      let self = this
      self
        .$get(self.baseURL + self.site.delegateTask, { executionId: this.search })
        .then(res => {
          if (res.code == 0) {
            res.object.map(e => {
              e.createTime = this.$moment(new Date(e.createTime)).format(
                'YYYY-MM-DD HH:mm:ss'
              )
            })
            res.object.forEach(e => {
              e.processApply.detail = JSON.parse(e.processApply.detail)[0]

            })
            this.tableData = res.object
          }
          this.loading = false
        })
    },

    /** 搜索 */
    onsearch() {
      this.page = 1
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
      let approve = { scope: row, type: 'delegate' };
      sessionStorage.setItem('approve', JSON.stringify(approve))
      this.$router.push({
        name: "processApprove",
        // params: { scope: row, type: 'delegate'},
      });
    }
  }
}
</script>
<style scoped></style>