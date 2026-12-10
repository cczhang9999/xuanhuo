<!--  -->
<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">

            <el-col :span="6">
              <el-input v-model="form.operModul" placeholder="请输入操作模块" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="getData">
                <template slot="prepend">操作模块</template>
              </el-input>
            </el-col>

            <el-col :span="6">
              <el-input v-model="form.operUri" placeholder="请输入访问URL地址" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="getData">
                <template slot="prepend">访问URL</template>
              </el-input>
            </el-col>
            <el-col :span="6">
              <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入操作人"
                v-model="form.operUserName" v-on:input="getData" clearable>
                <template slot="prepend">操作人</template>
              </el-input>
            </el-col>
            <el-col :span="6">
              <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange"
                @change="onChangeDate" range-separator="至" start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss"
                end-placeholder="结束日期">
              </el-date-picker>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">

          <el-table-column prop="operModul" label="操作模块" align="center"></el-table-column>

          <el-table-column prop="operType" label="操作类型" align="center"></el-table-column>

          <el-table-column prop="operUri" label="访问URL" align="center"></el-table-column>

          <el-table-column prop="operMethod" label="请求方法" align="center"></el-table-column>

          <el-table-column prop="excRequParam" label="请求参数" align="center">
            <template slot-scope="scope">
              <el-popover placement="top-start" width="500" trigger="hover" :content="scope.row.excRequParam">
                <div class="code-text" slot="reference">{{ scope.row.excRequParam }}</div>
              </el-popover>
            </template>
          </el-table-column>

          <el-table-column prop="excName" label="异常名称" align="center"></el-table-column>
          <el-table-column prop="excMessage" label="异常信息" align="center">
            <template slot-scope="scope">

              <el-tooltip effect="dark" :content="scope.row.excMessage" placement="top">
                <div style="height:80px;text-overflow:ellipsis;overflow: hidden;">{{ scope.row.excMessage }}</div>
              </el-tooltip>

            </template>
          </el-table-column>
          <el-table-column prop="operUserName" label="操作人" align="center">
            <template slot-scope="scope">
              <el-tag size="small" type="info">{{ scope.row.operUserName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="operIp" label="请求IP" align="center"></el-table-column>

          <el-table-column prop="operCreateTime" label="操作时间" align="center" width="160"></el-table-column>
        </el-table>

        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper" :total=total>
            </el-pagination>
          </div>
        </footer>
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/dxceptionLog"></iframe>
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
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/dxceptionLog`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      form: {
        operModul: '',
        operUri: '',
        operUserName: '',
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
    getData() {
      let self = this;
      self.loading = true;
      self
        .$get(self.baseURL + self.site.excePageList, self.form)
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

.code-text {
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.content-main {
  overflow: auto;
}
</style>