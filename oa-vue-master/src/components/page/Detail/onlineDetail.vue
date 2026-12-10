<!--  -->
<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input class="filter-item" placeholder="请输入搜索内容" v-model="search" size="small"
            suffix-icon="el-icon-search" clearable>
            <el-select v-model="select" slot="prepend" class="select-slot" placeholder="请选择">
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

          <div class="button-header">
            <el-button  size="small" type="primary" icon="el-icon-download" :loading="dowLoading" @click="handleDownloadExcel(select)">导 出</el-button>
          </div>

          <div class="button-header">
            <el-button type="primary" size="small" icon="el-icon-download" @click="handleDownloadTemplate">下载模板</el-button>
          </div>

          <div class="button-header" v-if="uploadRole">
            <el-tooltip effect="dark" content="需要非加密文件" placement="top">
              <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                :http-request="uploadFile2" :multiple="false" :limit="1" :show-file-list="false" ref="upload2"
                :on-change="handleUploadChang2">
                <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon2" :disabled="uploadLoading2">
                  {{uploadText2}}
                </el-button>
              </el-upload>
            </el-tooltip>
          </div>

          <div class="button-header">
            <el-tooltip effect="dark" content="需要非加密文件" placement="top">
              <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                :http-request="uploadFile" :multiple="false" :limit="1" :show-file-list="false" ref="upload" 
                :on-change="handleUploadChang">
                <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading"
                  >{{uploadText}}
                </el-button>
              </el-upload>
            </el-tooltip>
          </div>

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
      <el-table-column prop="userName" label="申请人" align="center" width="100">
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
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/onlineDetail"></iframe>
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
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/onlineDetail`,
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
      uploadRole: false,

      iTime: null,
      uploadText: '导 入',
      uploadIcon: 'el-icon-paperclip',
      uploadLoading: false,

      uploadText2: '模板导入',
      uploadIcon2: 'el-icon-upload2',
      uploadLoading2: false,
    };
  },

  //方法集合
  methods: {
    handleDownloadExcel(select) {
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
      self.$getdown(self.baseURL + self.site.dowServiceOnlExcel, self.parameter)
        .then((res) => {
          self.downloadCode(res, "application/vnd.ms-excel");
          self.dowLoading = false;
        });
    },

    /** 解析下载文件 */
    downloadCode(res, type) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      elink.download = '服务器上线明细.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    },

    getData(parameter) {
      let self = this;
      self.loading = true;
      self
        .$get(self.baseURL + self.site.serverOnlinePageList, parameter)
        .then((res) => {
          if (res.code == 0) {
            self.tableData = res.object.content;
            self.total = res.object.totalElements;
            self.loading = false;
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
        this.getData(this.parameter);
      } else {
        this.parameter["startTime"] = '';
        this.parameter["endTime"] = '';
        this.getData(this.parameter);
      }
    },

    /** 下载模板 */
    handleDownloadTemplate() {
      let self = this;
      // self.$getdown(self.baseURL + self.site.server_download_template).then((res) => {
      self.$getdown(self.baseURL + self.site.ImportDownIdc + '/9').then((res) => {
        self.downloadCode(res, "application/vnd.ms-excel", '服务器上线明细模板');
      });
    },

    /** 解析下载文件 */
    downloadCode(res, type, name) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      elink.download = name + '.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    },

    /** 模板导入 */
    handleUpload() {
      let self = this;
      self.uploadLoading = true;
      self.uploadText = '导入中...';
      self.uploadIcon = 'el-icon-loading';
      self.fileData = new FormData();
      self.$refs.upload.submit();
      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      self.$postUpload(self.baseURL + self.site.server_upload_batch_template, self.fileData, config).then((res) => {
        if (res.code == 0) {
            self.$message.success("导入成功");
            self.getData(self.parameter);
            self.uploadText = '导 入';
            self.uploadIcon = 'el-icon-paperclip';
            self.uploadLoading = false;
            self.$refs['upload'].clearFiles();
        } else {
          self.$message.error(res.msg);
        }
      });
    },
    uploadFile(file) {
      this.fileData.append('file', file.file);
    },
    handleUploadChang(file) {
      this.handleUpload();
    },

    /** 模板上传 */
    handleUpload2() {
      let self = this;
      self.uploadLoading2 = true;
      self.uploadText2 = '导入中...';
      self.uploadIcon2 = 'el-icon-loading';
      self.fileData2 = new FormData();
      self.$refs.upload2.submit();
      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      // self.$postUpload(self.baseURL + self.site.server_upload_template + '/', self.fileData2, config).then((res) => {
      self.$postUpload(self.baseURL + self.site.ImportUploadIdc + '/9', self.fileData2, config).then((res) => {
        if (res.code == 0) {
          self.$message.success("导入成功");
          self.uploadText2 = '模板导入';
          self.uploadIcon2 = 'el-icon-upload2';
          self.uploadLoading2 = false;
          this.$refs['upload2'].clearFiles();
        } else {
          self.$message.error(res.msg);
        }
      });
    },
    uploadFile2(file) {
      this.fileData2.append('file', file.file);
    },
    handleUploadChang2(file) {
      this.handleUpload2();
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
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };
    let userData = JSON.parse(sessionStorage.getItem('user'));
    /** 模板上传权限 */
    userData.buttons.forEach(elem => {
      if (elem.code == 'templateUpdate_btn') {
        this.uploadRole = true;
      }
    });
    this.getData();
  },
};
</script>
<style scoped>
.select-slot {
  width: 120px;
}
.button-header {
  display: inline-block;
  margin-right: 10px;
}
.iframe {
  width: 100%;
  height: 700px;
}
</style>
