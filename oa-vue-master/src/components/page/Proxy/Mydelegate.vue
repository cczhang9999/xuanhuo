<template>
  <main class="content-main">

    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程编号"
            v-model="search" v-on:input="onsearch" clearable>
            <template slot="prepend">流程编号</template>
          </el-input>
        </el-col>
        <el-col :span="8">
          <el-select class="el-col-item" size="small" placeholder="请选择申请状态" v-model="value1" @change="onsearch" clearable>
            <el-option v-for="item in options1" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="8"></el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="executionid" label="编号" width="100">
        <template slot-scope="scope">
          <el-tooltip effect="dark" :content="scope.row.executionid" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.executionid.slice(-6)}}</el-button>
					</el-tooltip>
          <el-tooltip effect="dark" content="复制编号" placement="top">
          <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy" :data-clipboard-text="scope.row.executionid" @click="copy"></el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column align="left" prop="processTitle" label="标题" width="">
      </el-table-column>
      <el-table-column align="center" prop="processDefinitionName" label="申请类型" width="150">
      </el-table-column>
      <el-table-column align="center" prop="currentTaskName" label="审批节点" width="150">
      </el-table-column>
      <el-table-column align="center" prop="processApplyEntity.userName" label="申请人" width="120">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.processApplyEntity.userName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="processApplyEntity.userName" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.finished" type="info" size="small" effect="dark">已结束</el-tag>
          <el-tag v-else type="primary" size="small" effect="dark">审批中</el-tag>
        </template>
      </el-table-column>
      <!-- <el-table-column label="流程图" align="center" width="120" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" @click="openImg(scope.row)" size="mini" icon="el-icon-picture-outline">流程图</el-button>
        </template>
      </el-table-column> -->
      <el-table-column label="详情" align="center" width="125" fixed="right">
        <template slot-scope="scope">
          <el-button type="primary" @click="openDetails(scope.row)" size="mini" icon="el-icon-info">流程详情</el-button>
        </template>
      </el-table-column>
      <!-- <el-table-column label="审批人" align="center" width="120" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" v-if="!scope.row.finished" @click="openDlog(scope.row)" size="mini" icon="el-icon-user-solid">审批人</el-button>
        </template>
      </el-table-column> -->
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page" layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </footer>

  </main>
</template>

<script>
import Clipboard from "clipboard";
import style from "@/styles/variables.scss";
// import processDrawer from "../Process/processDrawer";
export default {
  // components: { processDrawer },
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      undertakeData: [],
      tableData: [],
      buttons: {},
      total: 0,
      dialogDelegateUserVisible: false,
      dialogTableVisible: false,
      dialogVisible: false,
      alertimg: "",
      modelId: '',
      user_id: '',
      drawer: false,
      drawerTitle: '',
      bignContent: [],
      sponsorName: '',
      urltest: '',
      title: '我参与的正在运行的流程',
      options: [
        {
          value: '',
          label: '全部'
        },
        {
          value: 1,
          label: '我参与的'
        },
        {
          value: 0,
          label: '我发起的'
        }
      ],
      options1: [
        {
          value: '',
          label: '全部'
        },
        {
          value: 0,
          label: '正在运行的'
        },
        {
          value: 1,
          label: '已结束的'
        }
      ],
      optionsUse: [],
      UseIDvalue: '',
      value1: '',
      modeStyle: 'card',
      loading: false,
      drawerLoading: true,
      terminateVb: false,
      visiableShow: false,
      procInstId: '',
      page: 1,
      limit: 10,
      processTitle: '',
      openDetailTitle: '',
      search: '',
      scope: null,
      finished: '',
      reason: '',
      roles: 'dl',
      disabled: false,
      loadingBTN: false,
      detailId: null,
      detailName: null
    }
  },

  created() {
    // let id = this.$route.query.id
    let userData = JSON.parse(sessionStorage.getItem('user'))
    this.user_id = userData.user.id
    
    if (this.$route.params.cache) {
    
      // 复原搜索栏参数
      let cache_data = localStorage.getItem('search_data')
      cache_data = JSON.parse(cache_data)
      
      this.value1 = cache_data.processDefinitionKey
      this.search = cache_data.processInstanceId
      this.page = cache_data.page
      this.limit = cache_data.size

      this.getdata(cache_data)
    } else {
      this.getdata()
    }

  },

  methods: {
    /** 获取我参与的已结束的流程 */
    getdata(cache) {
      let self = this
      self.loading = true
      let data = {}

      if (cache) {
        data = cache
      } else {
        data = {
          processDefinitionKey: self.value1,
          processInstanceId: self.search,
          page: self.page,
          size: self.limit
        }
      }

      // 缓存查询参数
      localStorage.setItem('search_data', JSON.stringify(data))
      
      self
        .$get(self.baseURL + self.site.delegateList, data)
        .then(res => {
          if (res.code == 0) {
            self.total = res.object.totalElements
            self.tableData = res.object.content
            self.loading = false
          }
        })
    },

    /** 查看详情 */
    openDetails(scope) {
      // this.scope = scope;
      // this.procInstId = scope.processInstanceid;
      // this.openDetailTitle = scope.processTitle;
      // this.drawerTitle = scope.processDefinitionName;
      // this.drawer = true;
      let details = { scope: scope, buttons: this.buttons, type: 'my_delegate' };
      sessionStorage.setItem('details', JSON.stringify(details))
      this.$router.push({
        name: "processDrawer",
        // params: { scope: scope, buttons: this.buttons, type: 'my_delegate' },
      });
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.getdata();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getdata();
    },

    /** 搜索 */
    onsearch() {
      this.page = 1
      this.getdata()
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
  watch: {

  }
}
</script>
<style lang="scss" scoped>

</style>