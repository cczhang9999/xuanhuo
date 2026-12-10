<!--  -->
<template>
  <main class="content-main">
    <div class="filter-container card-search">
      <el-row :gutter="24">
        <!-- <el-col :span="8">
          <el-select class="el-col-item" size="small" placeholder="请选择平台" v-model="form.project" @change="handleProject">
            <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-col> -->
        <el-col :span="8">
          <el-select class="el-col-item" v-if="form.project" size="small" placeholder="请选择应用类型" v-model="form.category"
            @change="getData" clearable>
            <!-- <el-option v-if="form.project == '亚博'" v-for="item in ybOptions" :key="item.value" :label="item.label"
              :value="item.value">
            </el-option> -->
            <el-option v-for="item in bwOptions" :key="item.value" :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-select class="el-col-item" size="small" placeholder="请选择发布环境" v-model="form.environment" @change="getData"
            clearable>
            <el-option v-for="item in environmentOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange" @change="onChangeDate" range-separator="至"
            start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss" end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
      </el-row>

      <!-- <el-row :gutter="24" style="margin-top:10px;">
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange" @change="onChangeDate" range-separator="至"
            start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss" end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
        <el-col :span="8"></el-col>
        <el-col :span="8"></el-col>
      </el-row> -->
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">

      <el-table-column prop="project" label="平台" align="center"></el-table-column>

      <el-table-column prop="category" label="应用类型" align="center"></el-table-column>

      <el-table-column prop="environment" label="发布环境" align="center" width="80"></el-table-column>

      <!-- <el-table-column v-if="form.project == '亚博'" prop="mainBusiness" label="是否主线业务" align="center" width="105">
        <template scope="scope">
          <el-tag v-if="scope.row.mainBusiness" size="small" type="primary">是</el-tag>
          <el-tag v-if="scope.row.mainBusiness == false" size="small" type="info">否</el-tag>
        </template>
      </el-table-column> -->

      <el-table-column prop="releaseType" label="发布类型" align="center" width="100">
        <template scope="scope">{{ scope.row.releaseType }}</template>
      </el-table-column>

      <el-table-column prop="standardPlatformName" label="标准平台名称" align="center"></el-table-column>

      <el-table-column prop="standardAppName" label="标准应用名称" align="center"></el-table-column>

      <el-table-column prop="userName" label="申请人" align="center" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.userName}}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="applyTime" label="申请时间" align="center" width="160"></el-table-column>

      <el-table-column prop="processInstanceId" label="流程编号" align="center" width="80">
        <template scope="scope">
          <el-tooltip effect="dark" content="查看流程" placement="top">
            <el-link type="success" @click="jump(scope, tableData)">{{
              scope.row.processInstanceId.slice(-6)
            }}</el-link>
          </el-tooltip>
        </template>
      </el-table-column>

      <el-table-column label="状态" prop="status" align="center" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status == 0" type="success" size="small" effect="dark">完成</el-tag>
          <el-tag v-if="scope.row.status == 1" type="primary" size="small" effect="dark">审批中</el-tag>
          <el-tag v-if="scope.row.status == 2" type="warning" size="small" effect="dark">终止</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="remark" label="备注" align="center"></el-table-column>

    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10,15,20,25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper" :total=total>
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
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      form: {
        category: '',
        project: 'BW',
        environment: '',
        startTime: '',
        endTime: '',
        page: 1,
        size: 10
      },
      bwOptions: [
        {
          value: 'CW组',
          label: 'CW组'
        }, {
          value: '代理组',
          label: '代理组'
        }, {
          value: '会员组',
          label: '会员组'
        }, {
          value: '场馆组',
          label: '场馆组'
        }, {
          value: '基础组',
          label: '基础组'
        }, {
          value: '总控组',
          label: '总控组'
        }, {
          value: '前端组',
          label: '前端组'
        }
      ],

      environmentOptions: [
        {
          value: '预发环境',
          label: '预发环境'
        }, {
          value: '生产环境',
          label: '生产环境'
        }
      ],
      loading: true,
      tableData: [],
      total: 0,
      dateValue: [],
    };
  },

  watch: {

  },

  created() {
    this.getData();
  },

  methods: {
    getData() {
      let self = this;
      self.loading = true;
      self
        .$get(self.baseURL + self.site.appReleaseDetails, self.form)
        .then((res) => {
          if (res.code == 0) {
            self.tableData = res.object.content;
            self.total = res.object.totalElements;
            self.loading = false;
          } else {
            self.$message.error(res.msg);
          }
        });
    },

    jump(e) {
      let pId = e.row.processInstanceId.slice(-6);
      this.$router.push({ path: "/processParticipate", query: { id: pId } });
    },

    handleProject() {
      this.form.category = '';
      this.getData();
    },

    // 翻页
    handleCurrentChange(val) {
      this.form.page = val;
      this.getData();
    },
    handleSizeChange(val) {
      this.form.size = val;
      this.getData();
    },

    onChangeDate() {
      if (this.dateValue) {
        this.form.startTime = this.dateValue[0];
        this.form.endTime = this.dateValue[1];
        this.getData();
      }
    },
  }
};
</script>
<style scoped>
</style>