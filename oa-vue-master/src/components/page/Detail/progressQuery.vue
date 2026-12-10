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
                <div :class="[currentD==i && currentI==index?'card-search-type-active':'','card-search-type-text']" @click="headleSearchTypeName(item.key, i, index)">{{item.name}}</div>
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
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input v-model="keyWord" placeholder="请输入流程名称" clearable class="filter-item" size="small"
            suffix-icon="el-icon-search">
            <template slot="prepend">流程名称</template>
          </el-input>
        </el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="processInstanceId" label="流程编号" width="100">
        <template scope="scope">
          <el-tooltip effect="dark" content="查看流程" placement="top">
            <el-link type="success" @click="jump(scope, tableData)">{{
              scope.row.processInstanceId.slice(-6)
            }}</el-link>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column align="left" prop="title" label="流程标题">
      </el-table-column>
      <el-table-column align="center" prop="type" label="流程类型" width="150">
      </el-table-column>
      <el-table-column align="center" prop="userName" label="申请人" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.userName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="applyTime" label="申请时间" width="170">
      </el-table-column>
      <el-table-column align="center" label="状态" prop="processStatus" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.processStatus == 0" type="success" size="small" effect="dark">完成</el-tag>
          <el-tag v-if="scope.row.processStatus == 1" type="primary" size="small" effect="dark">审批中</el-tag>
          <el-tag v-if="scope.row.processStatus == 2" type="warning" size="small" effect="dark">终止</el-tag>
          <el-tag v-if="scope.row.processStatus == 3" type="info" size="small" effect="dark">取消</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="limit" layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </footer>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
export default {
  data() {
    return {
      currentI: null,
      currentD: null,
      switch_arrow: false,
      arrowText: '展开',
      arrowIcon: 'el-icon-arrow-down',
      styleOption: {
        maxHeight: '82px',
      },
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      loading: true,
      tableData: [],
      total: 0,
      page: 0,
      limit: 10,
      search: "",
      select: "serverName",
      parameter: {},
      dateValue: [],
      options: [],
      keyWord: "",
      processKey: "",
    };
  },

  //方法集合
  methods: {

    /** 查询全部分类 */
    handleSearchAllType() {
      this.currentI = null;
      this.currentD = null;
      this.processKey = '';
      this.getData();
    },
    /** 展开关闭分类 */
    handleUnfold() {
      if (this.switch_arrow) {
        this.arrowText = '展开'
        this.arrowIcon = 'el-icon-arrow-down'
        this.styleOption = {maxHeight:'82px'}
        this.switch_arrow = false;
      } else {
        this.arrowText = '收起'
        this.arrowIcon = 'el-icon-arrow-up'
        this.styleOption = {height:'auto'}
        this.switch_arrow = true;
      }
    },
    /** 点击分类名称查询 */
    headleSearchTypeName(key, i, index) {
      this.currentI = index;
      this.currentD = i;
      this.processKey = key;
      this.getData();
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

    getData() {
      let self = this;
      self.loading = true;
      self
        .$get(self.baseURL + self.site.progressKey, {
          page: self.page,
          size: self.limit,
          keyWord: self.keyWord,
          processKey: self.processKey,
        })
        .then((res) => {
          if (res.code == 0) {
            self.tableData = res.object.data;
            self.total = res.object.total;
            self.loading = false;
          }
        });
    },

    jump(e) {
      let pId = e.row.processInstanceId.slice(-6);
      this.$router.push({ path: "/processParticipate", query: { id: pId } });
    },
    handleCurrentChange(val) {
      this.page = val - 1;
      this.getData();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getData();
    },
    onChangeDate() {
      if (this.dateValue) {
        this.parameter["startTime"] = this.dateValue[0];
        this.parameter["endTime"] = this.dateValue[1];
        this.getData(this.parameter);
      }
    },
    choose(e) {
      this.processKey = e;
      this.getData();
    },
  },
  watch: {
    keyWord() {
      this.getData();
    },
  },
  created () {
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.user_id = userData.user.id;
  },
  //挂载完成 访问DOM元素
  mounted() {
    this.getData();
    this.keyList();
  },
};
</script>
<style scoped>
@import '../Process/process.scss';
</style>
