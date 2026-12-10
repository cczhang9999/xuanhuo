<template>
  <!-- ZF/BIB/DC/BAS需求流程 -->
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
        <div class="trigger-tag">
            <el-alert title="请注意：DBA执行请走'DBA发布流程'" type="warning" show-icon :closable="false"></el-alert>
        </div>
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
              <td colspan="3">
                <el-select multiple v-model="form.category.arr" class="select-width" size="small"
                  :placeholder="'请选择' + form.category.name">
                  <el-option v-for="item in toolsOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <!-- <td class="td"><span class="tag">*</span>{{form.openSQL.name}}</td>
              <td> 2022-11-05 移除
                <! -- <el-input size="small" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.applicant.name" disabled
                  v-model="form.applicant.value">
                </el-input> -- >
                <el-switch v-model="form.openSQL.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td> -->
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" class="select-width" size="small" :placeholder="'请选择' + form.project.name" filterable clearable>
                  <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.department.name}}</td>
              <td>
                <el-select v-model="form.department.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.department.name">
                  <el-option v-for="item in departmentOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
              <td>
                <el-select v-model="form.environment.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.environment.name">
                  <el-option v-for="item in conditionOptions" :key="item.value" :label="item.label" :value="item.value">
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
        //   value: 'KST',
        //   label: 'KST'
        // }, {
        //   value: 'ZF',
        //   label: 'ZF'
        // }, {
        //   value: 'BIB',
        //   label: 'BIB'
        // }, {
        //   value: 'DC',
        //   label: 'DC'
        // }, {
        //   value: 'BAS',
        //   label: 'BAS'
        // }, {
        // //   value: 'Y1', // del with 117 2021-12-03 
        // //   label: 'Y1'
        // // }, {
        // //   value: 'Y2',
        // //   label: 'Y2'
        // // }, {
        // //   value: 'Y3',
        // //   label: 'Y3'
        // // }, {
        // //   value: 'YB',
        // //   label: 'YB'
        // // }, {
        //   value: '公共',
        //   label: '公共'
        // }, {
        //   value: '其他',
        //   label: '其他'
        // }
      ],

      platformOptions: [
        {
          value: '查询类',
          label: '查询类',
          children: [{
            value: '日志文件查询',
            label: '日志文件查询',
          }, {
            value: '配置文件查询',
            label: '配置文件查询',
          }]
        }, {
          value: '部署类',
          label: '部署类',
          children: [{
            value: '应用部署',
            label: '应用部署',
          }, {
            value: '监控部署',
            label: '监控部署',
          }]
        }, {
          value: '资源类',
          label: '资源类',
          children: [{
            value: '服务器上线',
            label: '服务器上线',
          }, {
            value: '服务器下线',
            label: '服务器下线',
          }, {
            value: '服务器申请',
            label: '服务器申请',
          }]
        }, 
        {
          value: '加白类',
          label: '加白类',
          children: [
            {
              value: 'KST-TX',
              label: 'KST-TX'
            }, {
              value: 'Jian-TX',
              label: 'Jian-TX'
            }, {
              value: 'JP-TX',
              label: 'JP-TX'
            }, {
              value: 'TW-QM',
              label: 'TW-QM'
            }, {
              value: 'JP-QM',
              label: 'JP-QM'
            }, {
              value: 'TW-Fastpay',
              label: 'TW-Fastpay'
            }, {
              value: 'JP-Fastpay',
              label: 'JP-Fastpay'
            }, {
              value: 'Risk',
              label: 'Risk'
            }, {
              value: 'TW-Wallet',
              label: 'TW-Wallet'
            }, 
             {
              value: 'Dc-Ebpay',
              label: 'Dc-Ebpay'
            }, 
             {
              value: 'Dc-Yibifu',
              label: 'Dc-Yibifu'
            }, 
          // change 2022-02-09
          //   {
          //   value: 'SKT-TX',
          //   label: 'SKT-TX',
          // },{
          //   value: 'JP-TX',
          //   label: 'JP-TX',
          // },{
          //   value: 'Jian-TX',
          //   label: 'Jian-TX',
          // },{
          //   value: 'Qmv2-TX',
          //   label: 'Qmv2-TX',
          // },{
          //   value: 'Card-TX',
          //   label: 'Card-TX',
          // }
          ]
        }, 
        {
          value: '域名类',
          label: '域名类',
          children: [{
            value: '域名新增',
            label: '域名新增',
          },{
            value: '域名切换',
            label: '域名切换',
          },{
            value: '域名下线',
            label: '域名下线',
          },{
            value: '运维技术支持',
            label: '运维技术支持',
          }]
        },
        {
          value: '账号类',
          label: '账号类',
          children: [{
            value: '邮箱',
            label: '邮箱',
          },{
            value: 'jira',
            label: 'jira',
          },{
            value: 'confluence',
            label: 'confluence',
          },{
            value: 'newoffice',
            label: 'newoffice',
          },{
            value: '堡垒机',
            label: '堡垒机',
          },{
            value: 'Nginx验证码',
            label: 'Nginx验证码',
          },{
            value: 'CMDB',
            label: 'CMDB',
          },{
            value: 'Gitlab',
            label: 'Gitlab',
          },{
            value: '其他',
            label: '其他',
          }]
        },
        // {
        //   value: 'DB类',
        //   label: 'DB类',
        //   children: [{
        //     value: 'SQL执行',
        //     label: 'SQL执行',
        //   },{
        //     value: '账号创建',
        //     label: '账号创建',
        //   },{
        //     value: '账号授权',
        //     label: '账号授权',
        //   },]
        // },
        {
          value: '服务类',
          label: '服务类',
          children: [{
            value: '服务重启',
            label: '服务重启',
          },{
            value: '服务停止',
            label: '服务停止',
          },]
        }
      ],

      projectOptions: [
        {
          value: 'KST-TX',
          label: 'KST-TX'
        }, {
          value: 'Jian-TX',
          label: 'Jian-TX'
        }, {
          value: 'JP-TX',
          label: 'JP-TX'
        }, {
          value: 'TW-QM',
          label: 'TW-QM'
        }, {
          value: 'JP-QM',
          label: 'JP-QM'
        }, {
          value: 'TW-Fastpay',
          label: 'TW-Fastpay'
        }, {
          value: 'JP-Fastpay',
          label: 'JP-Fastpay'
        }, {
          value: 'Risk',
          label: 'Risk'
        }, {
          value: 'TW-Wallet',
          label: 'TW-Wallet'
        }, { // add 2023-09-16
          value: 'TW-Daifu',
          label: 'TW-Daifu'
        }, { // add 2022-04-08
          value: 'BIB',
          label: 'BIB'
        }, { // add 2022-04-08
          value: 'DC',
          label: 'DC'
        }, { // add 2022-04-25
          value: 'BAS',
          label: 'BAS'
        }, { // add 2023-08-03
          value: 'AI',
          label: 'AI'
        }, 
        { // add 2024-05-18
          value: 'JP-Wallet',
          label: 'JP-Wallet'
        }, 
           { // add 2024-05-18
          value: 'JP-HW',
          label: 'JP-HW'
        }, 
           { // add 2024-05-18
          value: 'TW-HW',
          label: 'TW-HW'
        },
        { // add 2024-05-18
          value: 'TW-workorder',
          label: 'TW-workorder'
        },
        
        // change 2022-02-09
        // {
        //   value: 'SKT-TX',
        //   label: 'SKT-TX'
        // }, {
        //   value: 'JP-TX',
        //   label: 'JP-TX'
        // }, {
        //   value: 'Jian-TX',
        //   label: 'Jian-TX'
        // },{
        //   value: 'Qmv1-TX',
        //   label: 'Qmv1-TX'
        // }, {
        //   value: 'Qmv2-TX',
        //   label: 'Qmv2-TX'
        // }, {
        //   value: 'Card-TX',
        //   label: 'Card-TX'
        // }, {
        //   value: 'Financial',
        //   label: 'Financial'
        // }, {
        //   value: 'log_system',
        //   label: 'log_system'
        // }, {
        //   value: 'fastpay',
        //   label: 'fastpay'
        // }
      ],

      departmentOptions: [
        {
          value: '运维部',
          label: '运维部'
        }, {
          value: '研发部',
          label: '研发部'
        }, {
          value: '数据部',
          label: '数据部'
        }, {
          value: '网络部',
          label: '网络部'
        }, {
          value: '安全部',
          label: '安全部'
        }, {
          value: '其他',
          label: '其他'
        }
      ],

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

      title: '',
      disabled: false,

      form: {
        category: { id: 'category', name: '平台', value: '', arr: [] },
        // applicant: {id: 'applicant', name: '申请人', value: this.getUserName() },
        // openSQL: {id: 'openSQL', name: '是否执行SQL', value: false }, // 2022-11-05 移除
        project: {id: 'project', name: '所属项目', value: ''},
        department: {id: 'department', name: '所在部门', value: ''},
        environment: {id: 'environment', name: '部署环境', value: ''},
        demand: { id: 'demand', name: '需求类别', value: '', arr: [] },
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
      this.$getConfCode('payFinanceProcess', this, 'toolsOptions');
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

    /** 获取申请人 */
    getUserName() {
      let userData = JSON.parse(sessionStorage.getItem('user'));
      return userData.user.name;
    },

    /** 选择需求类别 */
    handleChangeOptions(value) {},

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
      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }
      if (!that.form.department.value) {
        that.$message.warning('请选择' + that.form.department.name);
        return;
      }
      if (!that.form.environment.value) {
        that.$message.warning('请选择' + that.form.environment.name);
        return;
      }
      if (that.form.demand.arr.length == 0) {
        that.$message.warning('请选择' + that.form.demand.name);
        return;
      }

      if (!that.form.applContent.value) {
        that.$message.warning('请输入' + that.form.applContent.name);
        return;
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

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        keyWord: that.form.category.value, // 2022-05-19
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