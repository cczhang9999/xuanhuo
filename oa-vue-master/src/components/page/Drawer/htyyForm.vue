<template>
  <div class="drawer-body">

    <div class="button-header">
      <el-button  size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button  size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-tooltip class="item" effect="dark" content="注：上传的附件无法保存至草稿箱" placement="top">
        <el-button v-if="!detail"  size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
        </el-button>
      </el-tooltip>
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
              <td class="td"><span class="tag">*</span>{{form.projectName.name}}</td>
              <td colspan="3">
                <el-input :placeholder="'请输入' + form.projectName.name" size="small" suffix-icon="el-icon-edit"
                  v-model="form.projectName.value">
                </el-input>
              </td>

              <!-- <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
              <td>
                <el-select multiple v-model="form.category.arr" class="select-width" size="small"
                  :placeholder="'请选择' + form.category.name">
                  <el-option v-for="item in categoryOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td> -->
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
              <td>
                <el-select v-model="form.environment.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.environment.name">
                  <el-option v-for="item in environmentOptions" :key="item.value" :label="item.label"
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
              <td class="td"><span class="tag">*</span>{{form.repository.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.repository.name"
                  v-model="form.repository.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.codeBranch.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.codeBranch.name"
                  v-model="form.codeBranch.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.onlineVersion.name}}</td>
              <td>
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.onlineVersion.name"
                  v-model="form.onlineVersion.value">
                </el-input>
              </td>

              <td class="td">{{form.onlineMD5.name}}</td>
              <td>
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.onlineMD5.name"
                  v-model="form.onlineMD5.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.rollbackVersion.name}}</td>
              <td>
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackVersion.name"
                  v-model="form.rollbackVersion.value">
                </el-input>
              </td>

              <td class="td">{{form.rollbackMD5.name}}</td>
              <td>
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackMD5.name"
                  v-model="form.rollbackMD5.value">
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

            <tr>
              <td class="td"><span class="tag">*</span>{{form.sqlUpdate.name}}</td>
              <td>
                <el-switch v-model="form.sqlUpdate.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
              <td class="td"><span class="tag">*</span>{{form.configUpdate.name}}</td>
              <td>
                <el-switch v-model="form.configUpdate.value"
                  active-text="是" inactive-text="否">
                </el-switch>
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
              <td class="td">{{form.rollbackInstructions.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackInstructions.name"
                  v-model="form.rollbackInstructions.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.releaseProcess.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.releaseProcess.name"
                  v-model="form.releaseProcess.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.mainBusiness.name}}</td>
              <td>
                <el-switch v-model="form.mainBusiness.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
              <td class="td"><span class="tag">*</span>{{form.needTest.name}}</td>
              <td>
                <el-switch v-model="form.needTest.value" active-text="是"
                  inactive-text="否">
                </el-switch>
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
        <table class="table table-width">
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

      environmentOptions: [
        {
          value: '预发环境',
          label: '预发环境'
        }, {
          value: '生产环境',
          label: '生产环境'
        },
      ],
      title: '',
      disabled: false,
      form: {
        projectName: { id: 'projectName', name: '项目名称', value: '' },

        // category: { id: 'category', name: '依赖业务', value: '', arr: [] },

        environment: { id: 'environment', name: '上线环境', value: '' },

        releaseTime: { id: 'releaseTime', name: '上线时间', value: this.defaultTime() },

        repository: { id: 'repository', name: '仓库地址', value: '' },

        codeBranch: { id: 'codeBranch', name: '代码分支', value: '' },

        onlineVersion: { id: 'onlineVersion', name: '上线版本', value: '' },

        onlineMD5: { id: 'onlineMD5', name: 'MD5', value: '' },

        rollbackVersion: { id: 'rollbackVersion', name: '回滚版本', value: '' },

        rollbackMD5: { id: 'rollbackMD5', name: 'MD5', value: '' },

        updateContent: { id: 'updateContent', name: '更新内容', value: '' },

        sqlUpdate: { id: 'sqlUpdate', name: 'SQL更新', value: false },

        configUpdate: { id: 'configUpdate', name: '配置文件更新', value: false },

        affectScope: { id: 'affectScope', name: '影响范围', value: '' },

        rollbackInstructions: { id: 'rollbackInstructions', name: '回滚说明', value: '' },

        releaseProcess: { id: 'releaseProcess', name: '发布流程', value: '' },

        mainBusiness: { id: 'mainBusiness', name: '是否主线业务', value: false },

        needTest: { id: 'needTest', name: '是否需要测试', value: false },

        upload: { id: 'upload', name: 'SQL脚本', value: '' },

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
            if (that.form[key].arr && item.arr) {
              that.form[key].arr = item.arr;
            }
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
      if (!that.form.projectName.value) {
        that.$message.warning('请输入' + that.form.projectName.name);
        return;
      }
    //   that.form.category.value = that.form.category.arr.join("、");
    //   if (!that.form.category.value) {
    //     that.$message.warning('请选择' + that.form.category.name);
    //     return;
    //   }
      if (!that.form.environment.value) {
        that.$message.warning('请选择' + that.form.environment.name);
        return;
      }
      if (!that.form.repository.value) {
        that.$message.warning('请输入' + that.form.repository.name);
        return;
      }
      if (!that.form.codeBranch.value) {
        that.$message.warning('请输入' + that.form.codeBranch.name);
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
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
</style>