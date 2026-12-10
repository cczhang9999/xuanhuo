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
              <td class="td"><span class="tag">*</span>{{form.projectCycle.name}}</td>
              <td>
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
                  <!-- <el-checkbox label="Y5">Y5</el-checkbox> -->
                </el-checkbox-group>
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
              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" class="select-width" size="small" :placeholder="projectGroupOptions.length ? `请选择${form.project.name}` : '请先选择项目'">
                  <el-option v-for="item in projectGroupOptions" :label="item.label" :value="item.value" :key="item.value"></el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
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
                <el-radio-group v-model="expectTimeRadio" @change="radioChange">
                  <el-radio :label="1">按流程审批进行</el-radio>
                  <el-radio :label="2">
                    指定时间
                    <el-date-picker type="datetime" class="select-width" :disabled="expectTimeRadio == 1"
                      v-model="specifiedExpectTime" :picker-options="expireTimeOption" size="small"
                      placeholder="选择指定时间" align="right" :clearable="false" :editable="false"
                      value-format="yyyy-MM-dd HH:mm:ss" @change="onSpecifiedExpectTimeChange">
                    </el-date-picker>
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
              <td class="td"><span class="tag">*</span>{{form.demand.name}}</td>
              <td>
                <el-cascader
                size="small"
                class="select-width"
                :props="{ expandTrigger: 'hover' }"
                v-model="form.demand.arr"
                :options="platformOptions"
               ></el-cascader>
              </td>
            </tr>
            <tr class="tr">
              <td class="td">{{form.sourceRemark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请填写'+form.sourceRemark.name" v-model="form.sourceRemark.value"></el-input>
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
        'ZF': [
          { value: 'DC', label: 'EB' },
          { value: 'LFW', label: 'LFW' },
          { value: 'CW', label: 'CW' },
          { value: '国际支付', label: '国际支付' },
          { value: 'TX', label: 'TX' },
          { value: 'YH', label: 'YH' },
          { value: 'YBF', label: 'YBF' },
          { value: 'Upay', label: 'Upay' },
          { value: '冷钱包', label: '冷钱包' },
          { value: '体育', label: '体育' },
          { value: '技术运维', label: '技术运维' },
          { value: 'BIB', label: 'BIB' },
          { value: 'AI', label: 'AI' },
          { value: 'DV', label: 'DV' },
        ],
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
        }, {
          value: '生产环境',
          label: '生产环境'
        },
        {
          value: 'test',
          label: 'test'
        },
        {
          value: 'dev',
          label: 'dev'
        },
      ],
       platformOptions: [
        {
          value: '执行类',
          label: '执行类',
          children: [{
            value: 'SQL执行',
            label: 'SQL执行',
          },{
            value: '账号创建',
            label: '账号创建',
          },{
            value: '账号授权',
            label: '账号授权',
          },{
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
      form: {
        projectCycle: { id: 'projectCycle', name: '项目', value: ['ZF'] },
        project: { id: 'project', name: '项目组', value: '' },
        demand: { id: 'demand', name: '需求类别', value: '', arr: [] },
        environment: { id: 'environment', name: '发布环境', value: '' },
        upload: { id: 'upload', type: 'upload', name: 'SQL脚本', files: [] },
        ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },
        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      activeNames: ['1', '2', '3']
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
    this.initDefaultProject();
    this.initExpectTimeFromCommon();
  }, // mounted

  methods: {
    /**
     * 得到配置相关数据
     * 2022-05-18
     */
    initConfData() {
      // this.$getConfCode('BWDBAPublishProcess', this, 'projectOptions'); // del 2023-03-02
    }, // initConfData
    initDefaultProject() {
      let cycle = this.form.projectCycle.value;
      if (typeof cycle === 'string') {
        cycle = cycle.split('、').filter(Boolean);
        this.form.projectCycle.value = cycle;
      }
      if (!cycle || cycle.length === 0) {
        this.form.projectCycle.value = ['ZF'];
      }
      this.handleCycleChange(this.form.projectCycle.value);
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
    // 单选change
    radioChange(val) {
      if (val == 1) {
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
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        // if (item.id == 'projectCycle') {
        //   item.value = item.value.split("、");
        //   item.value.forEach(elem => {
        //     if (elem == 'Y1' || elem == 'Y2' || elem == 'Y3') {
        //       this.SKT_Switch = true;
        //     } else if (elem == 'SKT1') {
        //       this.Y_Switch = true;
        //     }
        //   });
        // }
        if (item && item.id === 'expectDate' && item.value) {
          that.commonExpectDate = item.value;
        }
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
          }
        }
      });
    },

    /** 二次确认项目周期 */
    handleCycleChange(val) {
      // console.log(` handleCycleChange ... `, val, this.form.projectCycle.value);
      let has1 = false;
      let has2 = false;
      let has3 = false;
      let has4 = false;
      let has5 = false;
      let has6 = false;
      val.forEach((v)=>{
        if (v === 'S' || v === 'K') {
          has1 = true;
        } else if (v === 'ZF') {
          has2 = true;
        } else if (v === 'IM') {
          has3 = true;
        } else if (v === 'DX') { // add 2024-05-07
          has6 = true;
        } else if (v === 'DPTY') { // add 2024-03-11
          has4 = true;
        } else if (v === 'DPZR') { // add 2024-03-21
          has5 = true;
        }
      });
      if (has1 && has2) { // 虽然判定方式有点二，暂时还未想到合适方式 2023-03-10
        // 问题情况
        this.$message({
          type: "warning",
          message: "ZF与S、K不能同时勾选",
          duration: 3500,
        });
        this.form.projectCycle.value = this.oldProjectSels;
        return;
      } else if (has1 && has3) {
        // 问题情况
        this.$message({
          type: "warning",
          message: "IM与S、K不能同时勾选",
          duration: 3500,
        });
        this.form.projectCycle.value = this.oldProjectSels;
        return;
      } else if (has2 && has3) {
        // 问题情况
        this.$message({
          type: "warning",
          message: "IM与ZF不能同时勾选",
          duration: 3500,
        });
        this.form.projectCycle.value = this.oldProjectSels;
        return;
      } else if (has4) { // add 2024-03-11
        if (has1 || has2 || has3 || has5 || has6) {
          // 问题情况
          this.$message({
            type: "warning",
            message: "DPTY与S、K、ZF、IM、DX、DPZR不能同时勾选",
            duration: 3500,
          });
          this.form.projectCycle.value = this.oldProjectSels;
          return;
        } else {
          this.projectGroupOptions = this.baseProjectGroupOptions['DPTY'];
        }
      } else if (has5) { // add 2024-03-11
        if (has1 || has2 || has3 || has4 || has6) {
          // 问题情况
          this.$message({
            type: "warning",
            message: "DPZR与S、K、ZF、IM、DX、DPTY不能同时勾选",
            duration: 3500,
          });
          this.form.projectCycle.value = this.oldProjectSels;
          return;
        } else {
          this.projectGroupOptions = this.baseProjectGroupOptions['DPZR'];
        }
      } else if (has6) { // add 2024-05-07
        if (has1 || has2 || has3 || has4 || has5) {
          // 问题情况
          this.$message({
            type: "warning",
            message: "DX与S、K、ZF、IM、DPTY、DPZR不能同时勾选",
            duration: 3500,
          });
          this.form.projectCycle.value = this.oldProjectSels;
          return;
        } else {
          this.projectGroupOptions = this.baseProjectGroupOptions['DX'];
        }
      } else if (has1) {
        this.projectGroupOptions = this.baseProjectGroupOptions['SK'];
      } else if (has2) {
        this.projectGroupOptions = this.baseProjectGroupOptions['ZF'];
      } else if (has3) {
        this.projectGroupOptions = this.baseProjectGroupOptions['IM'];
      } else {
        this.projectGroupOptions = [];
      }
      if (this.form.project.value) { // 非存在内容清空
        let has = false;
        let that = this;
        this.projectGroupOptions.forEach((pg)=>{
          if (pg.value === that.form.project.value) {
            has = true;
          }
        });
        if (!has) {
          this.form.project.value = '';
        }
      }
      this.oldProjectSels = this.form.projectCycle.value;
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
      const cycleArr = Array.isArray(that.form.projectCycle.value)
        ? that.form.projectCycle.value.slice()
        : String(that.form.projectCycle.value || '').split('、').filter(Boolean);
      if (cycleArr.length <= 0) {
        that.$message.warning('请选择' + that.form.projectCycle.name);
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
      const projectCycleSubmit = cycleArr.join('、');
      that.form.demand.value = that.form.demand.arr[0] + '/' + that.form.demand.arr[1];
      let contValue = [{ status: "申请详情" }];
      for (let key in that.form) {
        if (key === 'projectCycle') {
          contValue.push(Object.assign({}, that.form.projectCycle, { value: projectCycleSubmit }));
        } else {
          contValue.push(that.form[key]);
        }
      }

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        keyWord: projectCycleSubmit,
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
        that.disabled = false;
        const msg = (err && err.msg) || (err && err.message) || err;
        that.$message.error(msg);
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
.expect-complete-hint {
  margin-top: 4px;
  color: #909399;
  font-size: 12px;
}
</style>