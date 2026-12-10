<template>
  <main class="content-main">
    <div class="filter-container card-search">
      <el-row :gutter="5">
        <el-col :span="4">
          <el-select v-model="projectName" size="small" placeholder="请选择子系统" clearable @change="onsearch">
            <el-option
                label="域名系统"
                value="域名系统">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-input v-model="interfaceParam" size="small" suffix-icon="el-icon-search" class="filter-item"
                    placeholder="请输入接口地址" clearable v-on:input="onsearch">
            <template slot="prepend">接口地址</template>
          </el-input>
        </el-col>
        <el-col :span="5">
          <el-input v-model="actionCode" size="small" suffix-icon="el-icon-search" class="filter-item"
                    placeholder="请输入功能编码" clearable v-on:input="onsearch">
            <template slot="prepend">功能编码</template>
          </el-input>
        </el-col>
        <el-col :span="5">
          <el-input v-model="operateAction" size="small" suffix-icon="el-icon-search" class="filter-item"
                    placeholder="请输入操作点名称" clearable v-on:input="onsearch">
            <template slot="prepend">操作点名称</template>
          </el-input>
        </el-col>
        <el-col :span="5">
          <el-input v-model="operatePage" size="small" suffix-icon="el-icon-search" class="filter-item"
                    placeholder="请输入所属菜单" clearable v-on:input="onsearch">
            <template slot="prepend">所属菜单</template>
          </el-input>
        </el-col>
      </el-row>
      <el-row :gutter="5" style="margin-top: 10px;">
        <el-col :span="4">
          <el-select v-model="reqMothed" size="small" placeholder="请选择请求方式" clearable @change="onsearch">
            <el-option
                label="GET请求"
                value="GET">
            </el-option>
            <el-option
                label="POST请求"
                value="POST">
            </el-option>
            <el-option
                label="PUT请求"
                value="PUT">
            </el-option>
            <el-option
                label="PATCH请求"
                value="PATCH">
            </el-option>
            <el-option
                label="DELETE请求"
                value="DELETE">
            </el-option>
            <el-option
                label="WS请求"
                value="WS">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-select v-model="isEnable" size="small" placeholder="是否启用" clearable @change="onsearch">
            <el-option
                label="启用"
                value="0">
            </el-option>
            <el-option
                label="不启用"
                value="1">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="14">
          <el-button type="primary" size="small"
                     icon="el-icon-refresh-left"
                     @click="refresh">重置搜索条件
          </el-button>
        </el-col>
      </el-row>
    </div>
    <div style="margin: 5px 0">
      <el-button     type="primary" size="small"
                 icon="el-icon-circle-plus-outline"
                 @click="dialogForm()">新增
      </el-button>
      <el-button type="primary" size="small"
                 icon="el-icon-download"
                 @click="AddTemplateExcelDown">模板下载
      </el-button>
      <el-button type="success" size="small"
                 icon="el-icon-download"
                 @click="exportExcelData">数据导出
      </el-button>
      <el-button type="success" size="small"
                 icon="el-icon-upload2"
                 @click="uploadDataBtn">导入数据
      </el-button>
    </div>
    <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border align="center"
              size="medium">
      <el-table-column type="expand">
        <template slot-scope="props">
          <el-card>
            <el-descriptions title="详情" style="color: black">
              <el-descriptions-item label="描述">{{ props.row.remark }}</el-descriptions-item>
              <el-descriptions-item label="创建人">{{ props.row.creater }}</el-descriptions-item>
              <el-descriptions-item label="修改人">
                <el-tag size="small">{{ props.row.updator }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="所属菜单">{{ props.row.operatePage }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ props.row.createTime }}</el-descriptions-item>
              <el-descriptions-item label="修改时间">{{ props.row.updateTime }}</el-descriptions-item>
            </el-descriptions>
            <el-row>
              <el-col :span="12">
                <span>操作值模板:</span>
                <el-input v-model="props.row.operationDesc" :rows="5" type="textarea" disabled></el-input>
              </el-col>
            </el-row>
          </el-card>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="projectName" sortable label="子系统名称" width="120">
      </el-table-column>
      <el-table-column align="center" prop="operateAction" label="操作点名称">
      </el-table-column>
      <el-table-column align="center" prop="actionCode" label="功能编码" width="">
      </el-table-column>
      <el-table-column align="center" prop="interfaceParam" label="接口地址">
      </el-table-column>
      <el-table-column align="center" prop="reqMothed" label="请求方式" width="110">
      </el-table-column>
      <el-table-column align="center" prop="operatePage" sortable label="所属菜单">
      </el-table-column>
      <el-table-column align="center" show-overflow-tooltip prop="projectCode" label="子系统编码">
      </el-table-column>
      <!--      <el-table-column align="center" show-overflow-tooltip prop="remark" label="描述">-->
      <!--      </el-table-column>-->
      <!--      <el-table-column align="center" show-overflow-tooltip sortable prop="creater" label="创建人" width="100">-->
      <!--      </el-table-column>-->
      <!--      <el-table-column align="center" prop="createTime" label="创建时间" width="100">-->
      <!--      </el-table-column>-->
      <!--      <el-table-column align="center" show-overflow-tooltip prop="updator" label="修改人" width="80">-->
      <!--      </el-table-column>-->
      <el-table-column align="center" prop="updateTime" label="修改时间" width="100">
      </el-table-column>
      <el-table-column align="center" prop="projectCode" label="是否审批" width="150">
        <template slot-scope="scope">
          <div :style="{marginTop: '5px'}">需要审批：
            <el-tag v-if="scope.row.isApproval==1" type="success" size="small">是</el-tag>
            <el-tag v-else type="danger" size="small">否</el-tag>
          </div>
          <div :style="{marginTop: '5px'}">组长审批：
            <el-tag v-if="scope.row.zzApproval==1" type="success" size="small">是</el-tag>
            <el-tag v-else type="danger" size="small">否</el-tag>
          </div>
          <div :style="{marginTop: '5px'}">主管审批：
            <el-tag v-if="scope.row.zgApproval==1" type="success" size="small">是</el-tag>
            <el-tag v-else type="danger" size="small">否</el-tag>
          </div>
          <div :style="{marginTop: '5px'}">总监审批：
            <el-tag v-if="scope.row.zjApproval==1" type="success" size="small">是</el-tag>
            <el-tag v-else type="danger" size="small">否</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="isEnable" label="启用" width="70">
        <template slot-scope="scope">
          <el-switch
              @change="isEnableChange(scope.row)"
              active-value="0"
              inactive-value="1"
              v-model="scope.row.isEnable"
              active-color="#13ce66"
              inactive-color="#ff4949">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column v-if="buttons.editDeploy_btn || buttons.deleteDeploy_btn" label="操作" align="center" width="200">
        <template slot-scope="scope">
          <el-button v-if="buttons.editDeploy_btn" type="primary" icon="el-icon-edit" @click="editForm(scope.row)"
                     size="mini">编辑
          </el-button>
          <el-button v-if="buttons.deleteDeploy_btn" type="primary" icon="el-icon-delete" @click="remove(scope.row)"
                     size="mini">删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
                       :page-sizes="[10, 15, 20, 25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper"
                       :total="total">
        </el-pagination>
      </div>
    </footer>

    <!-- 添加配置 -->
    <el-dialog @close="resetForm('ruleForm')" :title="editBoolean ? '编辑 ' : '添加 '" :visible.sync="dialogFormVisible"
               :close-on-click-modal="false" center width="40%">
      <el-form label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm" size="small">
        <el-row :gutter="10">
          <el-col :span="6">
            <el-form-item label="子系统名称" prop="projectName">
              <el-input v-model="ruleForm.projectName" clearable></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="操作点名称" prop="operateAction">
              <el-input v-model="ruleForm.operateAction" autosize></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="接口地址" prop="interfaceParam">
              <el-input v-model="ruleForm.interfaceParam" autosize></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="请求方式" prop="reqMothed">
              <el-select v-model="ruleForm.reqMothed" placeholder="请选择">
                <el-option
                    label="GET请求"
                    value="GET">
                </el-option>
                <el-option
                    label="POST请求"
                    value="POST">
                </el-option>
                <el-option
                    label="PUT请求"
                    value="PUT">
                </el-option>
                <el-option
                    label="PATCH请求"
                    value="PATCH">
                </el-option>
                <el-option
                    label="DELETE请求"
                    value="DELETE">
                </el-option>
                <el-option
                    label="WS请求"
                    value="WS">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属菜单" prop="operatePage">
              <el-input v-model="ruleForm.operatePage" clearable></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="子系统编码" prop="projectCode">
              <el-input v-model="ruleForm.projectCode" autosize></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="功能编码" prop="actionCode">
              <el-input v-model="ruleForm.actionCode" autosize></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单编码" prop="menuCode">
              <el-input v-model="ruleForm.menuCode" autosize></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="是否需要审批" prop="isApproval">
              <el-select v-model="ruleForm.isApproval" placeholder="请选择">
                <el-option
                    label="需要"
                    value="1">
                </el-option>
                <el-option
                    label="不需要"
                    value="0">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="描述" prop="remark">
              <el-input v-model="ruleForm.remark" :rows="1" type="textarea"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="ruleForm.isApproval==1">
          <el-col :span="4">
            <el-form-item prop="zzApproval">
              <el-checkbox v-model="ruleForm.zzApproval" true-label="1" false-label="0">组长审批</el-checkbox>
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item prop="zgApproval">
              <el-checkbox v-model="ruleForm.zgApproval" true-label="1" false-label="0">主管审批</el-checkbox>
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item prop="zjApproval">
              <el-checkbox v-model="ruleForm.zjApproval" true-label="1" false-label="0">总监审批</el-checkbox>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col>
            <el-form-item label="操作值模板" prop="operationDesc">
              <el-input v-model="ruleForm.operationDesc" type="textarea" :rows="5"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="是否启用" prop="isEnable">
              <el-switch
                  active-value="0"
                  inactive-value="1"
                  v-model="ruleForm.isEnable"
                  active-color="#13ce66"
                  inactive-color="#ff4949">
              </el-switch>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="addMenu('ruleForm')">提 交</el-button>
      </div>
    </el-dialog>
    <el-dialog title="导入文件" width="30%" :visible.sync="isOpenUploadDialog">
      <div style="display:flex;align-items: center;justify-content: center">
        <el-upload
            class="upload-demo"
            drag
            ref="upload"
            :headers="Authorization" action="file/multiUpload" :auto-upload="false"
            :http-request="uploadFile" :multiple="false" :limit="1" :show-file-list="false"
            :on-change="handleUploadChang">
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将excel文件拖到此处，或<em>点击上传</em></div>
        </el-upload>
      </div>
    </el-dialog>
  </main>
</template>

<script>
import {setTimeout} from "timers";
import style from "@/styles/variables.scss";
import moment from 'moment';

export default {
  data: function () {
    return {
      fileData:null,
      Authorization: "",
      isEnable: "",
      operateAction: "",
      projectName: "",
      operatePage: "",
      interfaceParam: "",
      reqMothed: "",
      menuCode: "",
      actionCode: "",
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      code: "",
      value: "",
      dialogFormVisible: false,
      editBoolean: false,
      ruleForm: {
        id: "",
        projectId: "",
        remark: "",
        projectName: "",
        operatePage: "",
        operateAction: "",
        actionCode: "",
        isApproval: "0",
        zzApproval: "0",
        zgApproval: "0",
        zjApproval: "0",
        isEnable: "0",
        isDel: "0",
        projectCode: "",
        interfaceParam: "",
        menuCode: "",
        reqMothed: "",
        operationDesc: "",
      },
      rules: {
        remark: [{required: true, message: "请输入备注", trigger: "blur"}],
        projectName: [{required: true, message: "请输入子系统名称", trigger: "blur"}],
        operatePage: [{required: true, message: "请输入所属菜单", trigger: "blur"}],
        operateAction: [{required: true, message: "请输入操作点名称", trigger: "blur"}],
        isApproval: [{required: true, message: "请输入", trigger: "blur"}],
        zzApproval: [{required: true, message: "请输入", trigger: "blur"}],
        zgApproval: [{required: true, message: "请输入", trigger: "blur"}],
        zjApproval: [{required: true, message: "请输入", trigger: "blur"}],
        isEnable: [{required: true, message: "请输入", trigger: "blur"}],
        isDel: [{required: true, message: "请输入", trigger: "blur"}],
        projectCode: [{required: true, message: "请输入子系统编码", trigger: "blur"}],
        interfaceParam: [{required: true, message: "请输入接口地址", trigger: "blur"}],
        reqMothed: [{required: true, message: "请输入请求方式", trigger: "blur"}],
        menuCode: [{required: true, message: "请输入菜单编码", trigger: "blur"}],
        actionCode: [{required: true, message: "请输入操作值", trigger: "blur"}],
        operationDesc: [{required: true, message: "请输入操作值模板", trigger: "blur"}],
      },
      loading: true,
      isOpenUploadDialog: false,
      buttons: [],
    };
  },
  computed: {},
  watch: {},
  methods: {
    uploadFile(file) {
      this.fileData.append('file', file.file);
    },
    handleUploadChang(file) {
      this.handleUpload();
    },
    /** 模板导入 */
    handleUpload() {
      let self = this;
      self.fileData = new FormData();
      self.$refs.upload.submit();
      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      self.$postUpload(self.baseURL + self.site.operateTypeStatic.importExcelData, self.fileData, config).then((res) => {
        if (res.code == 0) {
          self.$message.success("导入成功");
          self.getSaerch();
          self.isOpenUploadDialog = false
          self.$refs['upload'].clearFiles();
        } else {
          self.$message.error(res.msg);
        }
      });
    },
    uploadDataBtn() {
      this.isOpenUploadDialog = true
    },
    exportExcelData() {
      const urlData = {
        projectName: this.projectName,
        operateAction: this.operateAction.trim(),
        actionCode: this.actionCode.trim(),
        operatePage: this.operatePage.trim(),
        interfaceParam: this.interfaceParam.trim(),
        reqMothed: this.reqMothed,
        isEnable: this.isEnable,
      }
      const url = this.baseURL + this.site.operateTypeStatic.exportExcelData;
      const that = this;
      that.$getdown(url,urlData).then((res) => {
        console.log(' reqExecl ...', res);
        let d = new Date();
        let name = '导出数据-子系统管理_' + moment(d).format('YYYYMMDDHHmmssSSS');
        that.downloadExcel(res, name);
      }).catch((err) => {
        that.$message.warning(err);
      });
    },
    /**
     *  解析下载文件
     */
    downloadExcel(res, name) {
      const blob = new Blob([res], {type: "blob"});
      const elink = document.createElement("a");
      elink.download = name + '.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    }, // downloadExcel
    AddTemplateExcelDown() {
      const url = this.baseURL + this.site.operateTypeStatic.addExcelTemplate;
      const that = this;
      that.$getdown(url).then((res) => {
        console.log(' reqExecl ...', res);
        let d = new Date();
        let name = '模板-子系统管理_' + moment(d).format('YYYYMMDDHHmmssSSS');
        that.downloadExcel(res, name);
      }).catch((err) => {
        that.$message.warning(err);
      });
    },
    onsearch() {
      this.page = 1
      this.getSaerch()
    },
    refresh(){
      this.projectName= '' 
      this.operateAction= '' 
      this.actionCode= '' 
      this.operatePage= '' 
      this.interfaceParam= '' 
      this.reqMothed= '' 
      this.isEnable= '' 
      this.getSaerch()
    },

    getSaerch() {
      this.loading = true;
      this.$get(this.baseURL + this.site.operateType, {
        page: this.page,
        size: this.limit,
        projectName: this.projectName,
        operateAction: this.operateAction.trim(),
        actionCode: this.actionCode.trim(),
        operatePage: this.operatePage.trim(),
        interfaceParam: this.interfaceParam.trim(),
        reqMothed: this.reqMothed,
        isEnable: this.isEnable,
      }).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object.content;
          this.total = res.object.totalElements;
          this.loading = false;
        }
      });
    },

    handleSizeChange(val) {
      this.limit = val;
      this.getSaerch();
    },
    handleCurrentChange(val) {
      this.page = val
      this.getSaerch()
    },
    // handleSearch() {},

    /** 新增配置 */
    dialogForm() {
      this.ruleForm = {
        id: "",
        projectId: "",
        remark: "",
        projectName: "",
        operatePage: "",
        operateAction: "",
        actionCode: "",
        isApproval: "0",
        zzApproval: "0",
        zgApproval: "0",
        zjApproval: "0",
        isEnable: "0",
        isDel: "0",
        projectCode: "",
        interfaceParam: "",
        menuCode: "",
        reqMothed: "",
        operationDesc: "",
      };
      this.dialogFormVisible = true;
    },

    /** 编辑配置 */
    editForm(scope) {
      this.ruleForm = {
        id: scope.id,
        projectId: scope.projectId,
        projectName: scope.projectName,
        operatePage: scope.operatePage,
        operateAction: scope.operateAction,
        actionCode: scope.actionCode,
        menuCode: scope.menuCode,
        isApproval: scope.isApproval,
        zzApproval: scope.zzApproval,
        zgApproval: scope.zgApproval,
        zjApproval: scope.zjApproval,
        isEnable: scope.isEnable,
        isDel: scope.isDel,
        projectCode: scope.projectCode,
        interfaceParam: scope.interfaceParam,
        remark: scope.remark,
        reqMothed: scope.reqMothed,
        creater: scope.creater,
        createTime: scope.createTime,
        operationDesc: scope.operationDesc,
      };
      this.dialogFormVisible = true;
      this.editBoolean = true;
    },
    isEnableChange(row) {
      let self = this;
      self.$post(self.baseURL + self.site.operateTypeUpdate, row).then((res) => {
        if (res.code == 0) {
          this.$message.success("修改成功");
          this.getSaerch();
        } else {
          this.$message.error(res.msg);
        }
      });
    },
    /** 删除配置 */
    remove(index) {
      this.$confirm("确定是否要删除" + "[" + index.projectName + "]？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        console.log("this.baseURL + this.site.operateTypeDelete + index.id", this.baseURL + this.site.operateTypeDelete + index.id)
        this.$delete(this.baseURL + this.site.operateTypeDelete, index.id).then(
            (res) => {
              if (res.code == 0) {
                this.$message.success("删除成功");
                this.dialogFormVisible = false;
                this.getSaerch();
              } else {
                this.$message.error(res.msg);
              }
            }
        );
      });
    },

    /** 添加编辑配置 */
    addMenu(formName) {
      if (this.ruleForm.isApproval == 0) {
        this.ruleForm.zzApproval = "0"
        this.ruleForm.zgApproval = "0"
        this.ruleForm.zjApproval = "0"
      }
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          // 判断是编辑 还是添加
          if (this.editBoolean) {
            // 编辑
            self
                .$post(self.baseURL + self.site.operateTypeUpdate, this.ruleForm)
                .then((res) => {
                  if (res.code == 0) {
                    this.$message.success("修改成功");
                    this.dialogFormVisible = false;
                    this.editBoolean = false;
                    this.getSaerch();
                  } else {
                    this.$message.error(res.msg);
                  }
                });
          } else {
            // 添加
            self
                .$put(self.baseURL + self.site.operateTypeAdd, this.ruleForm)
                .then((res) => {
                  if (res.code == 0) {
                    this.$message.success("添加成功");
                    this.dialogFormVisible = false;
                    this.getSaerch();
                  } else {
                    this.$message.error(res.msg);
                  }
                });
          }
        } else {
          return false;
        }
      });
    },
    resetForm(formName) {
      this.dialogFormVisible = false;
      this.$refs[formName].resetFields();
      this.editBoolean = false;
    },
  },

  mounted() {
    this.getSaerch();
    let userData = JSON.parse(sessionStorage.getItem('user'));
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;
  },
};
</script>
<style scoped>
.handle-box {
  margin-bottom: 20px;
}

.handle-select {
  width: 120px;
}

.handle-input {
  width: 300px;
  display: inline-block;
}

.del-dialog-cnt {
  font-size: 16px;
  text-align: center;
}

.table {
  width: 100%;
  font-size: 14px;
}

.red {
  color: #ff0000;
}

.mr10 {
  margin-right: 10px;
}

.el-select {
  width: 100% !important;
}
</style>
