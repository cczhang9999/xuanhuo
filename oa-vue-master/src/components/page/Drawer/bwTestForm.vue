<template>
  <!-- BW应用发布测试流程 -->
  <div class="drawer-body">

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
              <td class="td"><span class="tag">*</span>流程标题</td>
              <td colspan="3">
                <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.projectCycle.name}}</td>
              <td colspan="3">
                <el-checkbox-group v-model="form.projectCycle.value" @change="handleCycleChange">
                  <!-- 2022-05-18 -->
                  <template v-if="projectOptions.length">
                    <el-checkbox v-for="(po, poInd) in projectOptions" :label="po.label" :key="poInd">{{po.value}}</el-checkbox>
                  </template>
                  <!-- <el-checkbox label="SKG">SKG</el-checkbox> -->
                  <!-- <el-checkbox label="Y0">Y0</el-checkbox> del with 117 2021-12-03 
                  <el-checkbox label="Y1">Y1</el-checkbox>
                  <el-checkbox label="Y2">Y2</el-checkbox>
                  <el-checkbox label="Y3">Y3</el-checkbox> -->
                </el-checkbox-group>
              </td>

              <!-- <td class="td"><span class="tag">*</span>{{form.ifUploadJT.name}}</td>
              <td>
                <el-tooltip effect="dark" placement="top">
                  <div slot="content">上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断</div>
                  <el-switch v-model="form.ifUploadJT.value"
                    active-text="是" inactive-text="否">
                  </el-switch>
                </el-tooltip>
              </td> -->
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
              <td>
                <el-select v-model="form.category.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.category.name">
                  <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
              <td>
                <el-input disabled size="small" v-model="form.environment.value"></el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.releaseType.name}}</td>
              <td>
                <el-select v-model="form.releaseType.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.releaseType.name">
                  <el-option v-for="item in releaseTypeOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.releaseTime.name}}</td>
              <td colspan="3">
                <el-date-picker type="datetime" class="select-width" v-model="form.releaseTime.value"
                  :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.releaseTime.name"
                  align="right" :clearable="false" :editable="false" @change="handleDate(form.releaseTime.value)">
                </el-date-picker>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.standardPlatformName.name}}</td>
              <td>
                <el-input disabled size="small" v-model="form.standardPlatformName.value"></el-input>
              </td>

              <td class="td"><span class="tag">*</span>{{form.sqlUpdate.name}}</td>
              <td>
                <el-switch v-model="form.sqlUpdate.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.standardAppName.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.standardAppName.name"
                  v-model="form.standardAppName.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.onlineCommitId.name}}</td>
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
              <td class="td">{{form.updateSequence.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateSequence.name"
                  v-model="form.updateSequence.value">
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
              <td class="td">{{form.updateReleaseRemark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateReleaseRemark.name"
                  v-model="form.updateReleaseRemark.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.rollbackStep.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackStep.name"
                  v-model="form.rollbackStep.value">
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
              <td class="td td-width">{{form.repository.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.repository.name"
                  v-model="form.repository.value">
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
              <td class="td">{{form.DBAModify.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.DBAModify.name"
                  v-model="form.DBAModify.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.configUpdate.name}}</td>
              <td colspan="3">
                <el-switch v-model="form.configUpdate.value"
                  active-text="是" inactive-text="否">
                </el-switch>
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
              <td class="td">{{form.sourceRemark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.sourceRemark.name"
                  v-model="form.sourceRemark.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.supportRollback.name}}</td>
              <td>
                <el-switch v-model="form.supportRollback.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td td-width">{{form.estimationRisk.name}}</td>
              <td>
                <el-switch v-model="form.estimationRisk.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.assignDBA.name}}</td>
              <td>
                <el-switch v-model="form.assignDBA.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td td-width">{{form.isFirstOnline.name}}</td>
              <td>
                <el-switch v-model="form.isFirstOnline.value"
                  active-text="是" inactive-text="否">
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
              <td class="td title-width">{{form.upload.name}}</td>
              <td class="upload">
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

      // SKT_Switch: false,
      // Y_Switch: false,
      projectOptions: [], // 动态项目列表 2022-05-18

      categoryOptions: [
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
          value: '活动组',
          label: '活动组'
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

      // environmentOptions: [
      //   {
      //     value: '预发环境',
      //     label: '预发环境'
      //   }, {
      //     value: '生产环境',
      //     label: '生产环境'
      //   }
      // ],

      releaseTypeOptions: [
        {
          value: '常规发布',
          label: '常规发布'
        }, {
          value: '紧急发布',
          label: '紧急发布'
        }
      ],

      title: '',
      disabled: false,
      form: {
        projectCycle: { id: 'projectCycle', name: '项目', value: [] },

        category: { id: 'category', name: '应用分类', value: '' },

        environment: { id: 'environment', name: '上线环境', value: 'FAT' },

        releaseType: { id: 'releaseType', name: '发布类型', value: '' },

        releaseTime: { id: 'releaseTime', name: '上线时间', value: this.defaultTime() },

        standardPlatformName: { id: 'standardPlatformName', name: '涉及平台标准名称', value: 'BW' },

        standardAppName: { id: 'standardAppName', name: '涉及应用标准名称', value: '' },

        onlineCommitId: { id: 'onlineCommitId', name: '上线tag', value: '' },

        rollbackCommitId: { id: 'rollbackCommitId', name: '回滚tag', value: '' },

        updateSequence: { id: 'updateSequence', name: '更新顺序', value: '' },

        updateContent: { id: 'updateContent', name: '更新内容', value: '' },

        updateReleaseRemark: { id: 'updateReleaseRemark', name: '更新发布说明', value: '' },

        rollbackStep: { id: 'rollbackStep', name: '回滚步骤说明', value: '' },

        supportRollback: { id: 'supportRollback', name: '是否支持回滚', value: false },

        estimationRisk: { id: 'estimationRisk', name: '研发主管是否已评估风险', value: false },

        sqlUpdate: { id: 'sqlUpdate', name: '是否需要DBA支持', value: false },

        assignDBA: { id: 'assignDBA', name: '是否需要指定DBA操作', value: false },

        isFirstOnline: { id: 'isFirstOnline', name: '是否是应用首次上线', value: false },

        repository: { id: 'repository', name: '仓库地址和分支', value: '' },

        affectScope: { id: 'affectScope', name: '更新发布影响范围', value: '' },

        DBAModify: { id: 'DBAModify', name: 'DB修改', value: '' },

        configUpdate: { id: 'configUpdate', name: '配置文件更改', value: false },

        updateStep: { id: 'updateStep', name: '更新步骤说明', value: '' },

        upload: { id: 'upload', name: '附件上传', files: [] },

        // ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },

      activeNames: ['1', '3', '4'],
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
  mounted(){
    this.initConfData();
  }, // mounted

  methods: {
    /**
     * 得到配置相关数据
     * 2022-05-18
     */
    initConfData() {
      this.$getConfCode('appTestReleasePublishProcess', this, 'projectOptions');
    }, // initConfData
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        // if (item.id == 'projectCycle') {
        //   item.value.forEach(elem => {
        //     if (elem == 'Y1' || elem == 'Y2' || elem == 'Y3') {
        //       this.SKT_Switch = true;
        //     } else if (elem == 'SKT1') {
        //       this.Y_Switch = true;
        //     }
        //   });
        // }
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
          }
        }
      });
    },

    /** 二次确认项目周期 */
    handleCycleChange(value) {
      // this.$confirm('当前选中项目为：' + value.join('、'), '请再次确认', {
      //   type: 'warning',
      //   confirmButtonText: '确认',
      //   cancelButtonText: '重选',
      //   closeOnClickModal: false,
      //   closeOnPressEscape: false,
      //   showClose: false,
      //   center: true
      // }).catch(() => {
      //   this.form.projectCycle.value = [];
      // });
      // if (value.length > 0) {
      //   value.forEach(item => {
      //     if (item == 'Y1' || item == 'Y2' || item == 'Y3') {
      //       this.SKT_Switch = true;
      //     } else if (item == 'SKT1') {
      //       this.Y_Switch = true;
      //     }
      //   });
      // } else {
      //   this.SKT_Switch = false;
      //   this.Y_Switch = false;
      // }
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
      if (that.form.projectCycle.value.length <= 0) {
        that.$message.warning('请选择' + that.form.projectCycle.name);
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
      if (!that.form.standardPlatformName.value) {
        that.$message.warning('请输入' + that.form.standardPlatformName.name);
        return;
      }
      if (!that.form.standardAppName.value) {
        that.$message.warning('请输入' + that.form.standardAppName.name);
        return;
      }
      if (!that.form.onlineCommitId.value) {
        that.$message.warning('请输入' + that.form.onlineCommitId.name);
        return;
      }
      if (!that.form.rollbackStep.value) {
        that.$message.warning('请输入' + that.form.rollbackStep.name);
        return;
      }

      that.form.projectCycle.value = that.form.projectCycle.value.join('、');

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        keyWord: that.form.projectCycle.value,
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
</style>