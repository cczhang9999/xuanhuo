<template>
  <!-- BWDBA发布流程 -->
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
            <div class="table-main-header-title">{{ header }}</div>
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
                  <td class="td"><span class="tag">*</span>{{ form.project.name }}</td>
                  <td>
                    <el-select v-model="form.project.value" class="select-width" size="small"
                      :placeholder="`请选择${form.project.name}`" filterable>
                      <el-option v-for="(item,index) in projectGrouList"  :label="item.baseName" :value="item.baseName"
                        :key="index"></el-option>
                    </el-select>
                  </td>

                  <td class="td"><span class="tag">*</span>{{ form.environment.name }}</td>
                  <td>
                    <el-select v-model="form.environment.value" class="select-width" size="small"
                      :placeholder="'请选择' + form.environment.name">
                      <el-option v-for="item in environmentOptions" :key="item.value" :label="item.label"
                        :value="item.value">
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
                      placeholder="接单人在审批环节填写"
                      class="select-width"
                      :clearable="false"
                      :editable="false"
                    />
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{ form.demand.name }}</td>
                  <td>
                    <el-cascader size="small" class="select-width" :props="{ expandTrigger: 'hover' }"
                      v-model="form.demand.arr" :options="platformOptions"></el-cascader>
                  </td>
                  <td class="td"><span class="tag">*</span>{{ form.ifUploadJT.name }}</td>
                  <td>
                    <el-tooltip effect="dark" placement="top">
                      <div slot="content">上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断</div>
                      <el-switch v-model="form.ifUploadJT.value" active-text="是" inactive-text="否">
                      </el-switch>
                    </el-tooltip>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td">{{ form.sourceRemark.name }}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请填写' + form.sourceRemark.name"
                      v-model="form.sourceRemark.value"></el-input>
                    <div style="width:100%;height:6px;"></div>
                    <el-alert title="！！禁止备注中写sql语句！" type="warning" show-icon :closable="false"></el-alert>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>


          <div class="table-main-item">
            <table class="table">
              <tbody>
                <tr class="tr">
                  <td class="td title-width">{{ form.upload.name }}</td>
                  <td class="upload">
                    <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload"
                      :auto-upload="false" :http-request="uploadFile" multiple :limit="10" ref="upload"
                      :on-change="handleUploadChang" :on-remove="handleUploadRemove">
                      <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon"
                        :disabled="uploadLoading">{{ uploadText }}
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
      iTime: null,
      uploadText: '选取文件',
      uploadIcon: 'el-icon-paperclip',
      uploadLoading: false,

      // SKT_Switch: false,
      // Y_Switch: false,
      projectOptions: [
        // { // change 2023-03-02
        //   value: 'S', // KST SKG
        //   label: 'S'
        // }, {
        //   value: 'K', // Y5
        //   label: 'K'
        // },
        {
          value: 'ZF',
          label: 'ZF'
        },
        //    {
        //     value: 'IM',
        //     label: 'IM'
        //   }, { // add 2024-05-07
        //     value: 'DX',
        //     label: 'DX'
        //   }, { // add 2024-03-11
        //     value: 'DPTY', // change 2024-03-15
        //     label: 'DPTY'
        //   }, { // add 2024-03-21
        //     value: 'DPZR',
        //     label: 'DPZR'
        // }
      ],
      oldProjectSels: [], // 项目前次选项内容 add 2023-03-02
      baseProjectGroupOptions: { // add 2023-03-02
        'SK': [{
          value: 'BW',
          label: 'BW'
        },],
        'ZF': [{
          value: 'TX',
          label: 'TX'
        }, {
          value: 'LFW',
          label: 'LFW'
        }, {
          value: 'DC',
          label: 'DC'
        }, {
          value: 'BIB',
          label: 'BIB'
        }, { // add 2023-10-06
          value: 'AI',
          label: 'AI'
        }, { // add 2023-10-06
          value: 'CW',
          label: 'CW'
        }, { // add 2023-10-06
          value: '国际支付',
          label: '国际支付'
        },],
        'IM': [{
          value: 'IM',
          label: 'IM'
        },],
        'DX': [{ // add 2024-05-07
          value: 'DX',
          label: 'DX'
        },],
        'DPTY': [{ // add 2024-03-11
          value: 'DPTY',
          label: 'DPTY'
        },],
        'DPZR': [{ // add 2024-03-21
          value: 'DPZR',
          label: 'DPZR'
        },],
      },
      projectGroupOptions: [], // change 2023-03-02
      // projectGroupOptions: [{ // del 2023-03-02
      //     value: 'BW',
      //     label: 'BW'
      //   },
      //   {
      //     value: 'ZF',
      //     label: 'ZF'
      //   },
      //   { // add 2023-03-01
      //     value: 'DC',
      //     label: 'DC'
      //   },
      //   { // add 2023-03-01
      //     value: 'BIB',
      //     label: 'BIB'
      //   }
      // ],
      environmentOptions: [
        {
          value: '预发环境',
          label: '预发环境'
        }, 
        {
          value: '测试环境',
          label: '测试环境'
        },
        {
          value: '生产环境',
          label: '生产环境'
        },
      ],
      platformOptions: [
        {
          value: '执行类',
          label: '执行类',
          children: [{
            value: 'SQL执行',
            label: 'SQL执行',
          }, {
            value: '账号创建',
            label: '账号创建',
          }, {
            value: '账号授权',
            label: '账号授权',
          }, {
            value: '其他',
            label: '其他',
          }]
        },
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
      defaultProjectNames: [
        'DC-风控', 'DC-易换', 'DC-大数据', 'CW', 'TX', 'AI', 'DV',
        'YBF', '冷钱包', '体育', '技术运维'
      ],
      form: {
        //   projectCycle: { id: 'projectCycle', name: '项目', value: [] },
        project: { id: 'project', name: '项目', value: '' },
        demand: { id: 'demand', name: '需求类别', value: '', arr: [] },
        environment: { id: 'environment', name: '发布环境', value: '' },
        upload: { id: 'upload', type: 'upload', name: 'SQL脚本', files: [] },
        ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },
        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      activeNames: ['1', '2', '3'],
      projectGrouList:[]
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
  mounted() {
    this.getBasicConfigCode();
    this.initExpectTimeFromCommon();
  }, // mounted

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
        if (item && item.id === 'expectDate' && item.value) {
          that.commonExpectDate = item.value;
        }
      });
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
    mergeProjectOptions(children) {
      const names = [];
      const seen = {};
      (children || []).forEach((item) => {
        if (item && item.baseName && !seen[item.baseName]) {
          seen[item.baseName] = true;
          names.push(item);
        }
      });
      this.defaultProjectNames.forEach((name) => {
        if (!seen[name]) {
          seen[name] = true;
          names.push({ baseName: name });
        }
      });
      this.projectGrouList = names;
    },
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
      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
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
      if (that.expectTimeRadio === 2 && !that.specifiedExpectTime) {
        that.$message.warning('请选择指定时间');
        return;
      }
      that.commonExpectDate = that.expectTimeRadio === 1
        ? EXPECT_BY_PROCESS
        : that.specifiedExpectTime;
      // that.form.projectCycle.value = that.form.projectCycle.value.join('、');
      that.form.demand.value = that.form.demand.arr[0] + '/' + that.form.demand.arr[1];
      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        // keyWord: that.form.projectCycle.value,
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
          that.$message.warning(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });
    },
    getBasicConfigCode() {
      this.$get(this.baseURL + this.site.basicConfigCode, {
        code: this.modelKey
      }).then((res) => {
        if (res && res.code == 0 && res.object && res.object[0]) {
         this.mergeProjectOptions(res.object[0].children || [])
        } else {
          this.mergeProjectOptions([])
        }
      }).catch(() => {
        this.mergeProjectOptions([])
      })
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
.publish-tip-banner {
  margin: 8px 0 12px;
}
.push-biz-tag {
  margin-left: 6px;
  vertical-align: middle;
}
.expect-time-picker {
  width: 220px;
  margin-left: 8px;
}
.expect-complete-hint {
  margin-top: 4px;
  color: #909399;
  font-size: 12px;
}
</style>