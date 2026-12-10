<template>
  <div class="drawer-body">

    <div class="button-header">
      <el-row :gutter="10">
        <el-col :span="12">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-tooltip class="item" effect="dark" content="注：上传的附件无法保存至草稿箱" placement="top">
        <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
        </el-button>
      </el-tooltip>
        </el-col>
      </el-row>
    </div>

        <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{header}}</div>
        <table class="table table-width">
          <tbody>

            <tr>
              <td class="td"><span class="tag">*</span>流程标题</td>
              <td colspan="3">
                <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
              <td>
                <el-select v-model="form.category.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.category.name">
                  <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
              <td>
                <el-select v-model="form.environment.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.environment.name" @change="handleChangeReleaseType">
                  <el-option v-for="item in environmentOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.releaseType.name}}</td>
              <td>
                <el-select v-model="form.releaseType.value" class="select-width" size="small"
                  :placeholder="form.environment.value == '预发环境' ? '无需选择' : '请选择' + form.releaseType.name"
                  :disabled="form.environment.value == '预发环境' ? true : false">
                  <el-option v-for="item in releaseTypeOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.releaseTime.name}}</td>
              <td>
                <el-date-picker type="datetime" class="select-width" v-model="form.releaseTime.value"
                  :picker-options="expireTimeOption" size="small" :placeholder=" form.releaseTime.name" align="right"
                  :clearable="false" :editable="false" @change="handleDate(form.releaseTime.value)">
                </el-date-picker>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.ifUploadJT.name}}</td>
              <td colspan="3">
                <el-tooltip effect="dark" placement="right">
                  <div slot="content">上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断</div>
                  <el-switch v-model="form.ifUploadJT.value"
                    active-text="是" inactive-text="否">
                  </el-switch>
                </el-tooltip>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.standardPlatformName.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.standardPlatformName.name"
                  v-model="form.standardPlatformName.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.standardAppName.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.standardAppName.name"
                  v-model="form.standardAppName.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.updateSequence.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateSequence.name"
                  v-model="form.updateSequence.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.repository.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.repository.name"
                  v-model="form.repository.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.onlineCommitId.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.onlineCommitId.name"
                  v-model="form.onlineCommitId.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.rollbackCommitId.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackCommitId.name"
                  v-model="form.rollbackCommitId.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.updateContent.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateContent.name"
                  v-model="form.updateContent.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.affectScope.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.affectScope.name"
                  v-model="form.affectScope.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.DBAModify.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.DBAModify.name"
                  v-model="form.DBAModify.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.updateReleaseRemark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateReleaseRemark.name"
                  v-model="form.updateReleaseRemark.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.updateStep.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateStep.name"
                  v-model="form.updateStep.value">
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

            <tr class="tr">
              <td class="td">{{form.sourceRemark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.sourceRemark.name"
                  v-model="form.sourceRemark.value">
                </el-input>
              </td>
            </tr>

          </tbody>
        </table>

        </div>
        </el-col>

        <el-col :span="12">
          <div class="table-main-right">

        <table class="table">
          <tbody>
            <tr>
              <td class="td">{{form.supportRollback.name}}</td>
              <td>
                <el-switch v-model="form.supportRollback.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.estimationRisk.name}}</td>
              <td>
                <el-switch v-model="form.estimationRisk.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.sqlUpdate.name}}</td>
              <td>
                <el-switch v-model="form.sqlUpdate.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.assignDBA.name}}</td>
              <td>
                <el-switch v-model="form.assignDBA.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.isFirstOnline.name}}</td>
              <td>
                <el-switch v-model="form.isFirstOnline.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.configUpdate.name}}</td>
              <td>
                <el-switch v-model="form.configUpdate.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>
            <!-- <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.ifUploadJT.name}}</td>
              <td colspan="3">
                <el-tooltip effect="dark" placement="top">
                  <div slot="content">上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断</div>
                  <el-switch v-model="form.ifUploadJT.value"
                    active-text="是" inactive-text="否">
                  </el-switch>
                </el-tooltip>
              </td>
            </tr> -->
          </tbody>
        </table>
          </div>
          <div class="table-main-item">
            <table class="table">
              <tbody>
                <tr class="tr">
              <td class="td title-width">{{form.upload.name}}</td>
              <td class="upload" colspan="3">
                <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                  :http-request="uploadFile" multiple :limit="10" ref="upload" :on-change="handleUploadChang"
                  :on-remove="handleUploadRemove">
                  <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading"
                    >{{uploadText}}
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
import { parseTime } from "@/utils/validate";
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

      categoryOptions: [
        {
          value: '前端',
          label: '前端'
        }, {
          value: '后端',
          label: '后端'
        }, {
          value: 'APP',
          label: 'APP'
        }
      ],
      environmentOptions: [
        {
          value: '预发环境',
          label: '预发环境'
        }, {
          value: '生产环境',
          label: '生产环境'
        },
      ],
      releaseTypeOptions: [
        {
          value: '常规发布',
          label: '常规发布'
        }, {
          value: '紧急发布',
          label: '紧急发布'
        },
      ],
      title: '',
      disabled: false,
      form: {
        category: { id: 'category', name: '应用分类', value: '' },

        environment: { id: 'environment', name: '上线环境', value: '' },

        releaseType: { id: 'releaseType', name: '发布类型', value: '' },

        releaseTime: { id: 'releaseTime', name: '上线时间', value: this.defaultTime() },

        standardPlatformName: { id: 'standardPlatformName', name: '涉及平台标准名称', value: '' },

        standardAppName: { id: 'standardAppName', name: '涉及应用标准名称', value: '' },

        supportRollback: { id: 'supportRollback', name: '是否支持回滚', value: false },

        estimationRisk: { id: 'estimationRisk', name: '研发主管是否已评估风险', value: false },

        sqlUpdate: { id: 'sqlUpdate', name: '是否需要DBA支持', value: false },

        assignDBA: { id: 'assignDBA', name: '是否需要指定DBA操作', value: false },

        isFirstOnline: { id: 'isFirstOnline', name: '是否是应用首次上线', value: false },

        updateSequence: { id: 'updateSequence', name: '更新顺序', value: '' },

        repository: { id: 'repository', name: '仓库地址和分支', value: '' },

        onlineCommitId: { id: 'onlineCommitId', name: '上线tag', value: '' },

        rollbackCommitId: { id: 'rollbackCommitId', name: '回滚tag', value: '' },

        updateContent: { id: 'updateContent', name: '更新内容', value: '' },

        affectScope: { id: 'affectScope', name: '更新发布影响范围', value: '' },

        DBAModify: { id: 'DBAModify', name: 'DB修改', value: '' },

        configUpdate: { id: 'configUpdate', name: '配置文件更改', value: false },

        updateReleaseRemark: { id: 'updateReleaseRemark', name: '更新发布说明', value: '' },

        updateStep: { id: 'updateStep', name: '更新步骤说明', value: '' },

        rollbackStep: { id: 'rollbackStep', name: '回滚步骤说明', value: '' },

        upload: { id: 'upload', type: 'upload', name: 'SQL脚本', value: '' },

        ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      activeNames: ['1', '2', '3'],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        },
        shortcuts: [{
          text: '20分钟后',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.setMinutes(date.getMinutes() + 20));
            picker.$emit('pick', date);
          }
        }, {
          text: '凌晨1点',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
            date.setTime(date.setHours(1, 0, 0, 0));
            picker.$emit('pick', date);
          }
        }, {
          text: '凌晨3点',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
            date.setTime(date.setHours(3, 0, 0, 0));
            picker.$emit('pick', date);
          }
        }]
      }
    }
  },

  computed: {},
  watch: {},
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

    /** 格式化时间 */
    handleDate(value) {
      this.form.releaseTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 默认时间 */
    defaultTime() {
      const date = new Date();
      date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
      date.setTime(date.setHours(1, 0, 0, 0));
      return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 处理发布类型 */
    handleChangeReleaseType(value) {
      if (value == '预发环境') {
        this.form.releaseType.value = "";
      }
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
          that.$message.error(res.msg);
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
      if (that.form.environment.value == '生产环境' && that.form.releaseType.value == "") {
        that.$message.warning('请选择' + that.form.releaseType.name);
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
        // 草稿ID
        draftId: that.draftId
      }).then((res) => {
        if (res.code == 0) {
          that.$message.success(res.msg);
          that.disabled = false;
          that.$emit('jump');
        } else {
          that.disabled = false;
          that.$message.error(res.msg);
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
    },
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
</style>