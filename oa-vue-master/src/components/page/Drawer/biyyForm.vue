<template>
  <div class="drawer-body">
    <!-- BI应用发布流程 -->
    <div class="button-header">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-tooltip class="item" effect="dark" content="注：上传的附件无法保存至草稿箱" placement="top">
        <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
        </el-button>
      </el-tooltip>
    </div>

    <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{header}}</div>
            <table class="table">
              <tbody>

                <tr>
                  <td class="td td-width"><span class="tag">*</span>流程标题</td>
                  <td colspan="3">
                    <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.environment.value">
                      <el-radio label="生产环境">生产环境</el-radio>
                      <el-radio label="预发环境">预发环境</el-radio>
                      <!-- <el-radio label="压测环境">压测环境</el-radio> -->
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.releaseType.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.releaseType.value">
                      <el-radio label="常规发布">常规发布</el-radio>
                      <el-radio label="紧急发布">紧急发布</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.category.value">
                      <el-radio label="后端组">后端组</el-radio>
                      <el-radio label="前端组">前端组</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">
                    <span class="tag">*</span>{{form.apps.name}}
                  </td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 10 }" :placeholder="'请输入' + form.apps.name"
                      v-model="form.apps.value">
                    </el-input>
                  </td>
                </tr>
              </tbody>

            </table>
          </div>

        </el-col>

        <el-col :span="12">

          <div class="table-main-right margin-bottom">
            <table class="table">
              <tbody>
                <tr class="tr">
                  <td class="td td-width">{{form.rollbackCommitId.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.rollbackCommitId.name" v-model="form.rollbackCommitId.value">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.rollbackStep.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackStep.name"
                      v-model="form.rollbackStep.value">
                    </el-input>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="table-main-right">
            <table class="table">
              <tbody>

                <tr class="tr">
                  <td class="td">{{form.updateContent.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateContent.name"
                      v-model="form.updateContent.value">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.updateReleaseRemark.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.updateReleaseRemark.name" v-model="form.updateReleaseRemark.value">
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{form.updateStep.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateStep.name"
                      v-model="form.updateStep.value">
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{form.affectScope.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.affectScope.name"
                      v-model="form.affectScope.value">
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{form.sourceRemark.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.sourceRemark.name"
                      v-model="form.sourceRemark.value">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.configUpdate.name}}</td>
                  <td>
                    <el-switch v-model="form.configUpdate.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>

                  <td class="td">{{form.supportRollback.name}}</td>
                  <td>
                    <el-switch v-model="form.supportRollback.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>

                </tr>

                <tr class="tr">

                  <td class="td td-width">{{form.estimationRisk.name}}</td>
                  <td>
                    <el-switch v-model="form.estimationRisk.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>

                  <td class="td td-width">{{form.isFirstOnline.name}}</td>
                  <td>
                    <el-switch v-model="form.isFirstOnline.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>
                </tr>

              </tbody>
            </table>
          </div>

          <div class="table-main-item">
            <table class="table">
              <tbody>
                <tr class="tr">
                  <td class="td td-width">{{form.upload.name}}</td>
                  <td class="upload">
                    <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload"
                      :auto-upload="false" :http-request="uploadFile" multiple :limit="10" ref="upload"
                      :on-change="handleUploadChang" :on-remove="handleUploadRemove">
                      <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon"
                        :disabled="uploadLoading">{{uploadText}}
                      </el-button>
                      <div class="trigger-tag">
                        <el-alert title="请注意：文件名称不要使用英文逗号。" type="warning" show-icon :closable="false"></el-alert>
                      </div>
                    </el-upload>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

        </el-col>
      </el-row>
    </div>

  </div>
</template>

<script>
export default {
  props: {
    reboot: Boolean,
    theTitle: String,
    modelKey: String,
    modelId: String,
    draftId: String,
    formKey: String,
    detail: String,
    userId: String,
    header: String
  },
  data() {
    return {
      iTime: null,
      uploadText: '选取文件',
      uploadIcon: 'el-icon-paperclip',
      uploadLoading: false,

      title: '',
      disabled: false,

      form: {
        environment: { id: 'environment', name: '上线环境', value: '生产环境' },

        releaseType: { id: 'releaseType', name: '发布类型', value: '常规发布' },

        category: { id: 'category', name: '应用分类', value: '后端组' },

        apps: { id: 'apps', name: '发布的应用', value: '' },

        rollbackCommitId: { id: 'rollbackCommitId', name: '回滚tag', value: '' },

        rollbackStep: { id: 'rollbackStep', name: '回滚步骤说明', value: '' },

        updateContent: { id: 'updateContent', name: '更新内容', value: '' },

        updateReleaseRemark: { id: 'updateReleaseRemark', name: '更新发布说明', value: '' },

        affectScope: { id: 'affectScope', name: '更新发布影响范围', value: '' },

        updateStep: { id: 'updateStep', name: '更新步骤说明', value: '' },

        configUpdate: { id: 'configUpdate', name: '配置文件更改', value: false },

        supportRollback: { id: 'supportRollback', name: '是否支持回滚', value: false },

        estimationRisk: { id: 'estimationRisk', name: '研发主管是否已评估风险', value: false },

        isFirstOnline: { id: 'isFirstOnline', name: '是否是应用首次上线', value: false },

        upload: { id: 'upload', name: '附件上传', files: [] },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },

    }
  },
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };

    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
  },

  methods: {
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
          }
        }
      });
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }
      let formData = new FormData();
      formData.append('title', that.title);
      formData.append('processDefinitionId', that.modelId);
      formData.append('formKey', that.formKey);
      formData.append('modelKey', that.modelKey);
      formData.append('userId', that.userId);
      formData.append('detail', JSON.stringify(contValue));
      that.$putFormData(that.baseURL + that.site.addDraftProcess, formData).then((res) => {
        if (res.code == 0) {
          that.$message.success('保存草稿成功! 请稍后在草稿箱查看编辑。');
        } else {
          that.$message.warning(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });
    },

    /** 发布 */
    release() {
      let that = this;
      if (!that.title) {
        that.$message.warning('请输入流程标题');
        return;
      }
      if (!that.form.category.value) {
        that.$message.warning('请选择' + that.form.category.name);
        return;
      }
      if (!that.form.environment.value) {
        that.$message.warning('请选择' + that.form.environment.name);
        return;
      }
      if (!that.form.releaseType.value) {
        that.$message.warning('请选择' + that.form.releaseType.name);
        return;
      }
      if (!that.form.apps.value) {
        that.$message.warning('请输入' + that.form.apps.name);
        return;
      }

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        type: that.modelKey,
        userId: that.userId,
        title: that.title,
        draftId: that.draftId
      }).then((res) => {
        if (res.code == 0) {
          that.$message.success(res.msg);
          that.disabled = false;
          that.$emit('jump');
        } else {
          that.disabled = false;
          that.$message.warning(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });

    },

    /** 关闭窗口 */
    close() {
      this.$emit('refresh');
    },

    /** 多文件上传处理 */
    handleUpload() {
      let self = this;
      self.uploadLoading = true;
      self.uploadText = '上传中...';
      self.uploadIcon = 'el-icon-loading';
      self.fileData = new FormData();
      self.$refs.upload.submit();

      let fileRun = true;
      let fileList = self.fileData.getAll('file');
      fileList.forEach(item => {
        if (/.*[,].*/.test(item.name)) {
          fileRun = false;
        }
      });
      if (!fileRun) {
        this.$message.warning('请注意：文件名称不要使用英文逗号，请在上传列表中删除，修改名称后重新上传。');
        return;
      }

      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      self.$postUpload(self.baseURL + self.site.multiUpload, self.fileData, config).then((res) => {
        if (res.code == 0) {
          let data = res.object;
          if (data.length != 0) {
            self.form.upload.files = [];
            for (let i = 0; i < data.length; i++) {
              if (data[i].result) {
                self.$message.error(data[i].result + '，请在上传列表中删除后尝试重新上传或联系管理员。');
              } else {
                self.form.upload.files.push({ value: data[i].fileName, link: data[i].filePath });
                setTimeout(() => {
                  self.$message.success("上传文件成功" + '：' + data[i].fileName);
                }, 500);
              }
            }
            self.uploadText = '选取文件';
            self.uploadIcon = 'el-icon-paperclip';
            self.uploadLoading = false;
          } else {
            self.form.upload.files = [];
            self.$message.info("上传0个文件");
            self.uploadText = '选取文件';
            self.uploadIcon = 'el-icon-paperclip';
            self.uploadLoading = false;
          }
        } else {
          self.$message.error(res.msg);
        }
      });
    },
    uploadFile(file) {
      this.fileData.append('file', file.file);
    },
    handleUploadChang(file) {
      clearTimeout(this.iTime);
      this.iTime = setTimeout(this.handleUpload, 500);
    },
    handleUploadRemove(file, fileList) {
      this.handleUpload();
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.td-width {
  width: 142px;
}
.button-list {
  margin-bottom: 10px;
}

.table-box {
  padding: 10px;
  border: 1px solid #dfe6ec;
  background-color: #eef1f6;
}

.table-box + .table-box {
  margin-top: 20px;
}
.description {
  font-size: 14px;
}
</style>