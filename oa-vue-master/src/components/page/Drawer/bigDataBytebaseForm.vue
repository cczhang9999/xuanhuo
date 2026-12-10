<template>
    <div class="drawer-body">
        <!-- 域名下线流程 -->
      <div class="button-header">
        <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
          @click="release">发 布</el-button>
        <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
        </el-button>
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
                <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
                <td>
                  <el-select v-model="form.project.value" class="select-width" size="small"
                    :placeholder="'请选择' + form.project.name">
                    <el-option v-for="item in projectOpts" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>
                </td>
                <td class="td"><span class="tag">*</span>{{form.ifUploadJT.name}}</td>
                <td>
                  <el-tooltip effect="dark" placement="top">
                    <div slot="content">上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断</div>
                    <el-switch v-model="form.ifUploadJT.value"
                      active-text="是" inactive-text="否">
                    </el-switch>
                  </el-tooltip>
                </td>
              </tr>
              <tr class="tr">
                <td class="td"><span class="tag">*</span>{{form.realProject.name}}</td>
                <td colspan="3">
                  <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.realProject.name+'egg:ebpay'" v-model="form.realProject.value">
                  </el-input>
                </td>
              </tr>
               <!-- <tr class="tr">
                <td class="td"><span class="tag">*</span>{{form.leader.name}}</td>
                <td colspan="3">
                   <el-select  v-model="form.leader.value"  class="select-width" size="small"
                   :placeholder="'请选择' + form.leader.name">
                    <el-option v-for="item in leaderOpts" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>
                </td>
              </tr> -->
              <tr class="tr">
                <td class="td"><span class="tag">*</span>{{form.remotely.name}}</td>
                <td colspan="3">
                   <el-select  v-model="form.remotely.value"  class="select-width" size="small"
                   :placeholder="'请选择' + form.remotely.name">
                    <el-option v-for="item in remotelyOpts" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>
                </td>
              </tr>
              <tr class="tr" >
                <td class="td" ><span class="tag">*</span>{{form.environment.name}}</td>
                <td colspan="3">
                   <el-select  v-model="form.environment.value"  class="select-width" size="small"
                   :placeholder="'请选择' + form.environment.name">
                    <el-option v-for="item in envOpts" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>
                </td>
              </tr>
              <tr class="tr common-start-fields-row">
                <td class="td"><span class="tag">*</span>紧急度</td>
                <td colspan="3">
                  <el-radio-group v-model="commonUrgency" size="small">
                    <el-radio label="高">高</el-radio>
                    <el-radio label="中">中</el-radio>
                    <el-radio label="低">低</el-radio>
                  </el-radio-group>
                </td>
              </tr>
              <tr class="tr common-start-fields-row">
                <td class="td"><span class="tag">*</span>期望时间</td>
                <td colspan="3">
                  <el-radio-group v-model="expectTimeRadio" size="small" @change="onExpectTimeRadioChange">
                    <el-radio :label="1">按流程审批进行</el-radio>
                    <el-radio :label="2">
                      指定时间
                      <el-date-picker
                        type="datetime"
                        class="select-width expect-time-picker"
                        :disabled="expectTimeRadio === 1"
                        v-model="specifiedExpectTime"
                        size="small"
                        value-format="yyyy-MM-dd HH:mm:ss"
                        placeholder="选择指定时间"
                        :clearable="false"
                        :editable="false"
                        :picker-options="expireTimeOption"
                        @change="onSpecifiedExpectTimeChange"
                      />
                    </el-radio>
                  </el-radio-group>
                </td>
              </tr>
              <tr class="tr">
                <td class="td">预期完成时间</td>
                <td colspan="3">
                  <el-date-picker
                    disabled
                    type="date"
                    size="small"
                    placeholder="接单人在「DBA审批」环节填写"
                    class="select-width"
                    :clearable="false"
                    :editable="false"
                  />
                </td>
              </tr>
              <tr class="tr">
                <td class="td"><span class="tag">*</span>{{form.authority.name}}</td>
                <td colspan="3">
                   <el-select multiple   v-model="form.authority.value"  class="select-width" size="small"
                   :placeholder="'请选择' + form.authority.name">
                    <el-option v-for="item in perNeedsOpts" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>
                </td>
              </tr>
               <tr class="tr" v-if="form.authority.value.includes('导出数据申请')">
                <td class="td">{{form.sql.name}}</td>
                <td colspan="3">
                  <el-input type="textarea" :rows="5" placeholder="请输入sql语句" v-model="form.sql.value" size="small" suffix-icon="el-icon-edit">
                  </el-input>
                </td>
              </tr>
                <tr class="tr">
                <td class="td"><span class="tag">*</span>{{form.email.name}}</td>
                <td colspan="3">
                  <el-input type="textarea" :rows="5" :placeholder="form.email.name" v-model="form.email.value" size="small" suffix-icon="el-icon-edit">
                  </el-input>
                </td>
              </tr>
              <tr class="tr">
                <td class="td">{{form.remark.name}}</td>
                <td colspan="3">
                  <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.remark.name" v-model="form.remark.value">
                  </el-input>
                </td>
              </tr>
              <tr class="tr" v-if="form.ifUploadJT.value">
                    <td class="td td-width">{{form.upload.name}}</td>
                    <td class="upload" colspan="3">
                      <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload"
                        :auto-upload="false" :http-request="uploadFile" multiple :limit="10" ref="upload"
                        :on-change="handleUploadChang" :on-remove="handleUploadRemove"
  s                      >
                        <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon"
                          :disabled="uploadLoading">{{uploadText}}
                        </el-button>
                        <div class="trigger-tag">
                          <el-alert title="请注意：图片名称不要使用英文逗号。" type="warning" show-icon :closable="false"></el-alert>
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
  import commonStartFieldsMixin from './commonStartFieldsMixin';
  import { EXPECT_BY_PROCESS, isExpectByProcessValue } from './commonProcessFields';
  export default {
    mixins: [commonStartFieldsMixin],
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
        iTime:null,
        uploadText: '选取图片',
        uploadIcon: 'el-icon-paperclip',
        uploadLoading: false,

        envOpts: [
          {
            value: 'dev',
            label: 'dev'
          }, {
            value: 'test',
            label: 'test'
          },
          {
            value: 'uat',
            label: 'uat'
          },
          {
            value: 'prod',
            label: 'prod'
          }
        ],
        perNeedsOpts:[
          {
            value: '工单提交申请',
            label: '工单提交申请'
          }, {
            value: '查询功能申请',
            label: '查询功能申请'
          }, {
            value: '导出数据申请',
            label: '导出数据申请'
          }
        ],
        remotelyOpts: [{
          value: '是',
          label: '是'
        },{
          value: '否',
          label: '否'
        }],
        leaderOpts:[
          {
            value: 'DC',
            label: 'DC'
          }, {
            value: 'CW',
            label: '财务'
          }, {
            value: 'TX',
            label: '天下'
          }, {
            value: '国际支付',
            label: '国际支付'
          }
        ],
        projectOpts: [
          {
            value: 'DC-风控',
            label: 'DC-风控'
          },
          {
            value: 'DC-易换',
            label: 'DC-易换'
          },
          {
            value: 'DC-大数据',
            label: 'DC-大数据'
          },
          {
            value: 'CW',
            label: 'CW'
          },
          {
            value: 'TX',
            label: 'TX'
          },
           {
            value: 'AI',
            label: 'AI'
          },
           {
            value: 'DV',
            label: 'DV'
          },
          {
            value: 'YBF',
            label: 'YBF'
          },
          {
            value: '冷钱包',
            label: '冷钱包'
          },
          {
            value: '体育',
            label: '体育'
          },
          {
            value: '技术运维',
            label: '技术运维'
          }
        ],
        title: '',
        disabled: false,
        expectTimeRadio: 1,
        specifiedExpectTime: '',
        expireTimeOption: {
          disabledDate(date) {
            return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
          }
        },
        form: {
          project: { id: 'project', name: '项目', value: ''},
          realProject: { id: 'realProject', name: '实例项目', value: ''},
          ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },
          // upload: { id: 'upload', name: '图片上传', value: '' },
          upload: { id: 'upload', type: 'upload', name: '上传图片', files: [] },
          // leader: { id: 'leader', name: '审批组', value: ''},
          remotely: { id: 'remotely', name: '是否远程', value: ''},
          email: { id: 'email', name: '账号信息', value: ''},
          environment: {id:"environment",name:"环境",value:''},
          authority: { id: 'authority', name: '权限需求', value: '' },
          sql: { id: 'sql', name: 'sql语句', value: '' },
          domain: { id: 'domain', name: '域名', value: '' },
          remark: { id: 'remark', name: '备注', value: '' }
        },
        check:[],
      }
    },
    created() {
      /** 从草稿箱进入 */
      if (this.detail) {
        this.handleEditDraft(JSON.parse(this.detail));
      }
    },
    mounted() {
      this.initExpectTimeFromCommon();
    },

    methods: {
      uploadFile(file) {
        this.fileData.append('file', file.file);
      },
      handleUploadRemove(file, fileList) {
        this.handleUpload();
      },
      handleUploadChang(file) {
        clearTimeout(this.iTime);
        this.iTime = setTimeout(this.handleUpload, 500);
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
                  self.$message.warning(data[i].result + '，请在上传列表中删除后尝试重新上传或联系管理员。');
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
      /** 回显草稿箱内容 */
      handleEditDraft(data) {
        let that = this;
        that.title = that.theTitle;
        data.forEach(item => {
          for (let key in that.form) {
            if (that.form[key].id == item.id) {
              that.form[key].value = item.value;
              if (that.form[key].arr && item.arr) {
                that.form[key].arr = item.arr;
              }
            }
          }
          if (item && item.id === 'expectDate' && item.value) {
            that.commonExpectDate = item.value;
          }
        });
      },

      /** 格式化时间 */
      handleDate(value) {
        this.form.closeTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
      },

      /** 是否永久开通 */
      handlePermanent(value) {
        if (value) {
          this.form.closeTime.value = '';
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
        if (!this.title) {
          this.$message.warning('请输入流程标题');
          return;
        }
        if (!this.form.project.value) {
          this.$message.warning('请选择' + this.form.project.name);
          return;
        }
        if (!this.form.realProject.value) {
          this.$message.warning('请选择' + this.form.realProject.name);
          return;
        }

        if (!this.form.remotely.value) {
          this.$message.warning('请选择' + this.form.remotely.name);
          return;
        }

       if (!this.form.environment.value) {
          this.$message.warning('请选择' + this.form.environment.name);
          return;
        }

        if (!this.form.authority.value.length) {
          this.$message.warning('请选择' + this.form.authority.name);
          return;
        }

        if (!this.form.email.value) {
          this.$message.warning('请输入' + this.form.email.name);
          return;
        }
        if (this.expectTimeRadio === 2 && !this.specifiedExpectTime) {
          this.$message.warning('请选择指定时间');
          return;
        }
        this.commonExpectDate = this.expectTimeRadio === 1
          ? EXPECT_BY_PROCESS
          : this.specifiedExpectTime;
        const contValue=[]
         for (let value in this.form) {
            contValue.push(this.form[value]);
          }
           return   this.realRelease();
      }, // release

      /**
       * 真正提交 2024-01-10
       */
      realRelease() {
        let that = this;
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
      }, // realRelease

      /** 关闭窗口 */
      close() {
        this.$emit('refresh');
      },
      initExpectTimeFromCommon() {
        const v = this.commonExpectDate || '';
        if (isExpectByProcessValue(v)) {
          this.expectTimeRadio = 1;
          this.specifiedExpectTime = '';
          this.commonExpectDate = EXPECT_BY_PROCESS;
          return;
        }
        this.expectTimeRadio = 2;
        this.specifiedExpectTime = v.length <= 10 ? `${v} 00:00:00` : v;
      },
      onExpectTimeRadioChange(val) {
        if (val === 1) {
          this.commonExpectDate = EXPECT_BY_PROCESS;
          return;
        }
        if (!this.specifiedExpectTime) {
          this.specifiedExpectTime = parseTime(new Date(), '{y}-{m}-{d} {h}:{i}:{s}');
        }
        this.commonExpectDate = this.specifiedExpectTime;
      },
      onSpecifiedExpectTimeChange(val) {
        this.commonExpectDate = val || '';
      },
    }
  }
  </script>
  
  <style lang="scss" scoped>
  @import "./drawer.scss";
  .messagetext {
    word-wrap: break-word;
    word-break: break-all;
  }
  .expect-time-picker {
    width: 220px;
    margin-left: 8px;
  }
  </style>