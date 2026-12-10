<template>
  <!-- DBA组需求工单流程 -->
  <div class="drawer-body">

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
              <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
              <td>
                <el-select multiple v-model="form.category.arr" class="select-width" size="small"
                  :placeholder="'请选择' + form.category.name">
                  <el-option v-for="item in toolsOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.demand.name}}</td>
              <td>
                <el-cascader
                size="small"
                class="select-width"
                :props="{ expandTrigger: 'hover' }"
                v-model="form.demand.arr"
                :options="platformOptions"
                @change="handleChangeOptions"></el-cascader>
              </td>
            </tr>

            <!-- <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
               <td>
                <el-select v-model="form.project.value" class="select-width" size="small" :placeholder="'请选择' + form.project.name" filterable>
                  <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
              <td>
                <el-select v-model="form.environment.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.environment.name">
                  <el-option v-for="item in conditionOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr> -->

            <!-- 期望完成时间 2021-10-18 -->
            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.releaseTime.name}}</td>
              <td colspan="3">
                <el-radio-group v-model="form.releaseTime.radioValue" @change="changeReleaseTimeRadio">
                  <el-radio :label="1">{{form.releaseTime.radioName1}}</el-radio>
                  <el-radio :label="2">{{form.releaseTime.radioName2}}</el-radio>
                  <el-date-picker type="datetime" class="select-width" style="display: inline-block; margin-top: 8px; width: 240px;" :disabled="form.releaseTime.radioValue == 1" v-model="form.releaseTime.value" :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.releaseTime.radioName2" align="right" :clearable="false" :editable="false" @change="handleTime(form.releaseTime.value)">
                  </el-date-picker>
                </el-radio-group>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.applContent.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.applContent.name" v-model="form.applContent.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.sourceRemark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.sourceRemark.name" v-model="form.sourceRemark.value">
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

      toolsOptions: [
        // {
        //   value: 'SKG',
        //   label: 'SKG'
        // }, {
        //   value: 'Y5',
        //   label: 'Y5'
        // }, {
        // //   value: 'YB', // del with 117 2021-12-03 
        // //   label: 'YB'
        // // }, {
        //   value: 'ZF',
        //   label: 'ZF'
        // }, {
        //   value: '公共',
        //   label: '公共'
        // }, {
        //   value: '其他',
        //   label: '其他'
        // }
      ],
      // options_type: null,
      platformOptions: [
        {
          value: '查询类',
          label: '查询类',
          children: [{
            value: 'mysql查询',
            label: 'mysql查询',
          }, {
            value: 'tidb查询',
            label: 'tidb查询',
          }, {
            value: 'es查询',
            label: 'es查询',
          }, {
            value: 'redis查询',
            label: 'redis查询',
          }, {
            value: 'kafka查询',
            label: 'kafka查询',
          }]
        }, {
          value: '部署类',
          label: '部署类',
          children: [{
            value: 'mysql主从',
            label: 'mysql主从',
          }, {
            value: 'mysql mgr',
            label: 'mysql mgr',
          }, {
            value: 'redis单机',
            label: 'redis单机',
          }, {
            value: 'redis cluster',
            label: 'redis cluster',
          }, {
            value: 'kafka cluster',
            label: 'kafka cluster',
          }, {
            value: 'tidb',
            label: 'tidb',
          }, {
            value: '数据同步服务',
            label: '数据同步服务',
          }]
        }, {
          value: '技术咨询类',
          label: '技术咨询类',
          children: [{
            value: 'mysql技术支持',
            label: 'mysql技术支持',
          }, {
            value: 'redis技术支持',
            label: 'redis技术支持',
          }, {
            value: 'es技术支持',
            label: 'es技术支持',
          }, {
            value: 'kafka技术支持',
            label: 'kafka技术支持',
          }, {
            value: 'tidb技术支持',
            label: 'tidb技术支持',
          }, {
            value: '其他技术支持',
            label: '其他技术支持',
          }]
        }, 
        // {
        //   value: '加白类',
        //   label: '加白类',
        //   children: [{
        //     value: '邮箱加白',
        //     label: '邮箱加白',
        //   },{
        //     value: '应用访问加白',
        //     label: '应用访问加白',
        //   },{
        //     value: '水晶报表加白',
        //     label: '水晶报表加白',
        //   },{
        //     value: '管理后台加白',
        //     label: '管理后台加白',
        //   }]
        // }, 
        {
          value: '账号类',
          label: '账号类',
          children: [{
            value: 'mysql账号',
            label: 'mysql账号',
          },{
            value: 'tidb账号',
            label: 'tidb账号',
          },{
            value: 'es账号',
            label: 'es账号',
          },]
        }, 
        // {
        //   value: '执行类',
        //   label: '执行类',
        //   children: [{
        //     value: 'SQL执行',
        //     label: 'SQL执行',
        //   },{
        //     value: '账号创建',
        //     label: '账号创建',
        //   },{
        //     value: '账号授权',
        //     label: '账号授权',
        //   }]
        // }, 
        // {
        //   value: '故障类',
        //   label: '故障类',
        //   children: [{
        //     value: '生产故障',
        //     label: '生产故障',
        //   },{
        //     value: '预发故障',
        //     label: '预发故障',
        //   },{
        //     value: '测试故障',
        //     label: '测试故障',
        //   }]
        // }, 
        // {
        //   value: '运维协助',
        //   label: '运维协助',
        //   children: [{
        //     value: '故障排查',
        //     label: '故障排查',
        //   },{
        //     value: '问题分析',
        //     label: '问题分析',
        //   },{
        //     value: '三方联调',
        //     label: '三方联调',
        //   }]
        // }
      ],
      // projectOptions: [
      //   {
      //     value: 'SKG-TX',
      //     label: 'SKG-TX'
      //   }, {
      //     value: 'Jian-TX',
      //     label: 'Jian-TX'
      //   }, {
      //     value: 'JP-TX',
      //     label: 'JP-TX'
      //   }, {
      //     value: 'TW-QM',
      //     label: 'TW-QM'
      //   }, {
      //     value: 'JP-QM',
      //     label: 'JP-QM'
      //   }, {
      //     value: 'TW-Fastpay',
      //     label: 'TW-Fastpay'
      //   }, {
      //     value: 'JP-Fastpay',
      //     label: 'JP-Fastpay'
      //   }, {
      //     value: 'Risk',
      //     label: 'Risk'
      //   }, {
      //     value: 'TW-Wallet',
      //     label: 'TW-Wallet'
      //   }, { // add 2022-04-08
      //     value: 'BIB',
      //     label: 'BIB'
      //   }, { // add 2022-04-08
      //     value: 'DC',
      //     label: 'DC'
      //   }, { // add 2022-04-25
      //     value: 'BAS',
      //     label: 'BAS'
      //   }, 
      //   // change 2022-02-09
      //   // {
      //   //   value: 'SKT-TX',
      //   //   label: 'SKT-TX'
      //   // }, {
      //   //   value: 'JP-TX',
      //   //   label: 'JP-TX'
      //   // }, {
      //   //   value: 'Jian-TX',
      //   //   label: 'Jian-TX'
      //   // },{
      //   //   value: 'Qmv1-TX',
      //   //   label: 'Qmv1-TX'
      //   // }, {
      //   //   value: 'Qmv2-TX',
      //   //   label: 'Qmv2-TX'
      //   // }, {
      //   //   value: 'Card-TX',
      //   //   label: 'Card-TX'
      //   // }, {
      //   //   value: 'Financial',
      //   //   label: 'Financial'
      //   // }, {
      //   //   value: 'log_system',
      //   //   label: 'log_system'
      //   // }, {
      //   //   value: 'fastpay',
      //   //   label: 'fastpay'
      //   // }
      // ],

      conditionOptions: [
        {
          value: '测试',
          label: '测试'
        }, {
          value: '隔离',
          label: '隔离'
        }, {
          value: '预发',
          label: '预发'
        }, {
          value: '生产',
          label: '生产'
        }
      ],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      },

      title: '',
      disabled: false,

      form: {
        category: { id: 'category', name: '平台', value: '', arr: [] },
        demand: { id: 'demand', name: '需求类别', value: '', arr: [] },
        // project: {id: 'project', name: '所属项目', value: ''},
        //  environment: {id: 'environment', name: '部署环境', value: ''},
        releaseTime: { id: 'releaseTime', name: '期望完成时间', radioName1: '按流程审批进行', radioName2: '指定时间', value: '', radioValue: 1 }, // 期望完成时间 2021-10-18
        applContent: { id: 'applContent', name: '需求内容', value: '' },
        upload: { id: 'upload', name: '附件上传', files: [] },
        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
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
      this.$getConfCode('dbaZhuGongDanShenPi', this, 'toolsOptions');
    }, // initConfData
    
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
      });
    },

    /** 选择需求类别 */
    handleChangeOptions(value) {
      // if (value[0] == '部署类' || value[0] == '资源类') {
      //   this.options_type = false;
      // } else {
      //   this.options_type = true;
      // }
    },

    /**
     * 变更期望完成时间选项
     * add 2021-10-18
     */
    changeReleaseTimeRadio(val) {
      if (val === 2 && !this.form.releaseTime.value) {
          this.$alert('请合理指定期望完成时间，上线时间以DBA确认人指定的预计时间为准。如果事情重要，可联系DBA人员提前商定时间。');
      }
    },
    /**
     * 变更期望完成时间
     * add 2021-10-18
     */
    handleTime(value) {
      this.form.releaseTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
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
      if (that.form.category.arr.length == 0) {
        that.$message.warning('请选择' + that.form.category.name);
        return;
      }
      if (that.form.demand.arr.length == 0) {
        that.$message.warning('请选择' + that.form.demand.name);
        return;
      }
      // if (!that.form.project.value) {
      //   that.$message.warning('请选择' + that.form.project.name);
      //   return;
      // }
      // if (!that.form.environment.value) {
      //   that.$message.warning('请选择' + that.form.environment.name);
      //   return;
      // }
      if (!that.form.applContent.value) {
        that.$message.warning('请输入' + that.form.applContent.name);
        return;
      }
      // add 2021-10-18
      if (that.form.releaseTime.radioValue === 2 && !that.form.releaseTime.value) {
        that.$message.warning('请输入' + that.form.releaseTime.name);
        return;
      }
      if (that.form.releaseTime.radioValue === 1) {
        that.form.releaseTime.value = that.form.releaseTime.radioName1;
      }

      // if (!that.options_type && that.form.upload.files.length == 0) {
      //   that.$message.warning('请上传领导审批确认的附件');
      //   return;
      // }

      that.form.category.value = that.form.category.arr.join("、");
      that.form.demand.value = that.form.demand.arr[0] + '/' + that.form.demand.arr[1];

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      // console.log(' JSON.stringify([contValue]) >> ', JSON.stringify([contValue]));

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        keyWord: that.form.category.value, // add 2022-05-18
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