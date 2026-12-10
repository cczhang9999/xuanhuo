<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input class="filter-item" size="small" clearable placeholder="请输入搜索内容" v-model="search"
            suffix-icon="el-icon-search">
            <el-select v-model="select" slot="prepend" class="select-slot">
              <el-option label="内网ip" value="serverInnerIp"></el-option>
              <el-option label="外网ip" value="serverOuterIp"></el-option>
              <el-option label="服务器名称" value="serverName"></el-option>
              <el-option label="申请人" value="userName"></el-option>
            </el-select>
          </el-input>
        </el-col>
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
      <el-table-column prop="serverName" label="服务器名称" align="center" width="400">
      </el-table-column>
      <el-table-column prop="serverInnerIp" label="内网IP" align="center">
      </el-table-column>
      <el-table-column prop="serverOuterIp" label="外网IP" align="center">
      </el-table-column>
      <el-table-column prop="userName" label="申请人" align="center" width="">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.userName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyTime" label="申请时间" align="center" width="">
      </el-table-column>
      <el-table-column prop="processInstanceId" label="流程编号" align="center">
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
      <el-table-column prop="remark" label="备注" align="center">
      </el-table-column>
    </el-table>
    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page" layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </footer>
  </el-tab-pane>
  <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/offlineDetail"></iframe>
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
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/offlineDetail`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      dowLoading: false,
      loading: true,
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      search: "",
      select: "serverName",
      parameter: {},
      dateValue: [],
    };
  },

  //方法集合
  methods: {
    handleDownloadExcel() {
      let self = this;
      if (!self.dateValue || self.dateValue.length <= 0) {
        self.$message.warning('请选择开始日期与结束日期');
        return;
      }
      self.dowLoading = true;
      self.parameter = {
        startTime: self.dateValue[0] ? self.dateValue[0] : '',
        endTime: self.dateValue[1] ? self.dateValue[1] : '',
      };
      self.parameter[self.select] = self.search;
      self.$getdown(self.baseURL + self.site.dowServiceOffExcel, self.parameter)
        .then((res) => {
          self.downloadCode(res, "application/vnd.ms-excel");
          self.dowLoading = false;
        });
    },

    /** 解析下载文件 */
    downloadCode(res, type) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      elink.download = '服务器下线明细.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    },

    getData(parameter) {
      let self = this;
      this.loading = true;
      self
        .$get(self.baseURL + self.site.serverOfflinePageList, parameter)
        .then((res) => {
          if (res.code == 0) {
            this.tableData = res.object.content;
            this.total = res.object.totalElements;
            this.loading = false;
          }
        });
    },
    jump(e) {
      console.log(e);
      let pId = e.row.processInstanceId.slice(-6);
      this.$router.push({ path: "/processParticipate", query: { id: pId } });
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.parameter = {
        page: this.page,
        size: this.limit,
      };
      this.parameter[this.select] = this.search;
      this.getData(this.parameter);
    },
    handleSizeChange(val) {
      this.limit = val;
      this.parameter = {
        size: this.limit,
      };
      this.getData(this.parameter);
    },

    onChangeDate() {
      if (this.dateValue) {
        this.parameter["startTime"] = this.dateValue[0];
        this.parameter["endTime"] = this.dateValue[1];
      } else {
        this.parameter = {
          page: this.page,
        };
      }
      this.getData(this.parameter);
    },
  },
  watch: {
    search(e) {
      // this.dateValue = null;
      this.parameter = {
        page: 1,
        size: this.limit,
        startTime: this.dateValue[0] ? this.dateValue[0] : '',
        endTime: this.dateValue[1] ? this.dateValue[1] : '',
      };
      if (e != "") {
        this.parameter[this.select] = e.trim();
      }
      this.getData(this.parameter);
    },
    select(e) {
      this.search = "";
    },
  },
  //挂载完成 访问DOM元素
  mounted() {
    this.getData();
  },
};
</script>
<style scoped>
.select-slot {
  width: 120px;
}
.iframe {
  width: 100%;
  height: 700px;
}
</style>
