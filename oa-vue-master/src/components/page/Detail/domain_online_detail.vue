<!--  -->
<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
    <div class="filter-container card-search">
      <el-row :gutter="24">

        <el-col :span="8">
          <el-input v-model="form.domain" placeholder="请输入域名" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="getData">
            <template slot="prepend">域名</template>
          </el-input>
        </el-col>

        <el-col :span="8">
          <el-input v-model="form.project" placeholder="请输入关联项目" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="getData">
            <template slot="prepend">关联项目</template>
          </el-input>
        </el-col>

        <el-col :span="8">
          <el-input v-model="form.tag" placeholder="请输入域名标签" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="getData">
            <template slot="prepend">域名标签</template>
          </el-input>
        </el-col>
      </el-row>

      <el-row :gutter="24" style="margin-top:10px;">
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange" @change="onChangeDate" range-separator="至"
            start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss" end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
        <el-col :span="8">
            <el-button  size="small" type="primary" icon="el-icon-download" :loading="dowLoading" @click="handleDownloadExcel">导 出</el-button>
        </el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">

      <el-table-column prop="domain" label="域名" align="center"></el-table-column>

      <el-table-column prop="domainType" label="域名类型" align="center" width="100"></el-table-column>

      <el-table-column prop="project" label="关联项目" align="center">
          <template slot-scope="scope">
              <el-tag size="small" type="info" style="margin: 0 0 5px 5px;" v-for="(item, index) in scope.row.project.split(',')" :key="index">{{item}}</el-tag>
          </template>
      </el-table-column>

      <!-- <el-table-column prop="tagGroup" label="关联标签分组" align="center">
          <template slot-scope="scope">
              <el-tag size="small" type="info" style="margin: 0 0 5px 5px;" v-for="(item, index) in scope.row.tagGroup.split(',')" :key="index">{{item}}</el-tag>
          </template>
      </el-table-column> -->

      <el-table-column prop="tag" label="标签名称" align="center">
        <template slot-scope="scope">
          <el-tag size="small" type="primary" style="margin: 0 0 5px 5px;" v-for="(item, index) in scope.row.tag.split(',')" :key="index">{{item}}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="userName" label="申请人" align="center" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.userName}}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="onlineTime" label="申请时间" align="center" width="160"></el-table-column>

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

      <!-- <el-table-column prop="remark" label="备注" align="center"></el-table-column> -->

    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10,15,20,25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper" :total=total>
        </el-pagination>
      </div>
    </footer>

  </el-tab-pane>
  <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/domainOnlineDetail"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
</el-tabs>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  data() {
    this.chartSettings = {
      area: true
    }
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/domainOnlineDetail`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      form: {
        project: '',
        domain: '',
        tag: '',
        startTime: '',
        endTime: '',
        page: 1,
        size: 10
      },
      dowLoading: false,
      loading: true,
      tableData: [],
      total: 0,
      dateValue: []
    };
  },

  watch: {

  },

  created() {
    this.getData();
  },

  methods: {
    handleDownloadExcel() {
      let self = this;
      if (!self.dateValue || self.dateValue.length <= 0) {
        self.$message.warning('请选择开始日期与结束日期');
        return;
      }
      self.dowLoading = true;
      self.$getdown(self.baseURL + self.site.domainOnlineExcel, {
          project: self.form.project,
          domain: self.form.domain,
          tag: self.form.tag,
          startTime: self.dateValue[0],
          endTime: self.dateValue[1],
        })
        .then((res) => {
          self.downloadCode(res, "application/vnd.ms-excel");
          self.dowLoading = false;
        });
    },

    /** 解析下载文件 */
    downloadCode(res, type) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      elink.download = '域名下线明细.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    },

    getData() {
      let self = this;
      self.loading = true;
      self
        .$get(self.baseURL + self.site.domainOnlineDetail, self.form)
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

    // 翻页
    handleCurrentChange(val) {
      this.form.page = val;
      this.getData();
    },
    handleSizeChange(val) {
      this.form.size = val;
      this.getData();
    },

    onChangeDate(value) {
      if (this.dateValue) {
        this.form.startTime = this.dateValue[0];
        this.form.endTime = this.dateValue[1];
        this.getData();
      } else {
        this.form.startTime = '';
        this.form.endTime = '';
        this.getData();
      }
    },
  }
};
</script>
<style scoped>
.iframe {
  width: 100%;
  height: 700px;
}
</style>