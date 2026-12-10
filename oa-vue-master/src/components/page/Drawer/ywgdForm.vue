<template>
  <!-- 运维需求工单流程 -->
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
                <tr>
                  <td class="td"><span class="tag">*</span>{{form.department.name}}</td>
                  <td>
                    <el-select v-model="form.department.value" class="select-width" size="small" :placeholder="'请选择' + form.department.name" filterable clearable>
                      <el-option v-for="item in departments" :key="item.value" :label="item.label" :value="item.value">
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
                  <td class="td"><span class="tag">*</span>{{form.business.name}}</td>
                  <td colspan="3">
                    <el-select v-model="form.business.value" class="select-width" size="small"
                      :placeholder="'请选择' + form.business.name" filterable clearable>
                      <el-option v-for="item in businessOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </td>
                </tr>

                <tr class="tr">
                  <!-- <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
                  <td>
                    <el-select multiple v-model="form.category.arr" class="select-width" size="small"
                      :placeholder="'请选择' + form.category.name">
                      <el-option v-for="item in toolsOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </td> -->
                  <td class="td"><span class="tag">*</span>{{form.toolsOption.name}}</td>
                  <td>
                    <el-select multiple v-model="form.toolsOption.arr" class="select-width" size="small"
                      :placeholder="'请选择' + form.toolsOption.name">
                      <el-option v-for="item in toolsOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </td>

                  <td class="td"><span class="tag">*</span>{{form.demand.name}}</td>
                  <td>
                    <el-cascader size="small" class="select-width" :props="{ expandTrigger: 'hover' }"
                      v-model="form.demand.arr" :options="platformOptions" @change="handleChangeOptions"></el-cascader>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.releaseTime.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.releaseTime.radioValue" @change="radioChange">
                      <el-radio :label="1">{{form.releaseTime.radioName1}}</el-radio>
                      <el-radio :label="2">
                        {{form.releaseTime.radioName2}}
                        <el-date-picker type="datetime" class="select-width" :disabled="form.releaseTime.radioValue == 1" v-model="form.releaseTime.value"
                          :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.releaseTime.radioName2"
                          align="right" :clearable="false" :editable="false" @change="handleDate(form.releaseTime.value)">
                        </el-date-picker>
                      </el-radio>
                    </el-radio-group>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>紧急度</td>
                  <td colspan="3">
                    <el-radio-group v-model="commonUrgency" size="small">
                      <el-radio label="高">高</el-radio>
                      <el-radio label="中">中</el-radio>
                      <el-radio label="低">低</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <!-- <tr class="tr">
                  <td class="td">{{form.releaseTime.name}}</td>
                  <td colspan="3">
                    <el-date-picker type="datetime" class="select-width" v-model="form.releaseTime.value"
                      :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.releaseTime.name"
                      align="right" :clearable="false" :editable="false" @change="handleDate(form.releaseTime.value)">
                    </el-date-picker>
                  </td>
                </tr> -->

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.applContent.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 10 }" :placeholder="'请输入' + form.applContent.name"
                      v-model="form.applContent.value">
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
                <tr class="tr" v-if="form.ifUploadJT.value">
                  <td class="td title-width"><span v-if="false" class="tag">*</span>{{form.uploadImg.name}}</td>
                  <td class="upload" colspan="3">
                    <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload"
                      :auto-upload="false" :http-request="uploadFileImg" multiple :limit="10" ref="uploadImg"
                      :on-change="handleUploadChangImg" :on-remove="handleUploadRemoveImg">
                      <el-button slot="trigger" type="primary" size="small" :icon="uploadIconImg"
                        :disabled="uploadLoadingImg">{{uploadTextImg}}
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

        <el-col :span="12">
          <div class="table-main-right">
            <table class="table table-width">
              <tbody>
                <tr class="tr">
                  <td class="td title-width"><span v-if="false" class="tag">*</span>{{form.upload.name}}</td>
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
      <el-dialog width="30%" title="温馨提示" :visible.sync="timeVisible" @close="timeVisible=false" center>
        <div class="align-center">
          请合理指定期望完成时间，上线时间以运维处理人员指定的预计时间为准。如果事情重要，可联系运维商定时间。
        </div>
      </el-dialog>
    </div>

  </div>
</template>

<script>
import { parseTime } from "@/utils/validate";
import commonStartFieldsMixin from './commonStartFieldsMixin';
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
      timeVisible: false,
      uploadText: '选取文件',
      uploadIcon: 'el-icon-paperclip',
      iTimeImg:null,
      uploadLoading: false,
      uploadTextImg: '选取文件',
      uploadIconImg: 'el-icon-paperclip',
      uploadLoadingImg: false,
      departments: [
        // {
        //   value: 'KST研发部',
        //   label: 'KST研发部'
        // },  {
        //   value: '系统研发部',
        //   label: '系统研发部'
        // },  {
        //   value: 'KST测试部',
        //   label: 'KST测试部'
        // },  {
        //   value: 'KST大数据',
        //   label: 'KST大数据'
        // },  {
        //   value: 'KST运营中心',
        //   label: 'KST运营中心'
        // },  { // 2023-12-05 haaland
        // //   value: 'KMG研发部',
        // //   label: 'KMG研发部'
        //   value: 'DP研发部', // 2024-01-23
        //   label: 'DP研发部'
        // },  { // 2024-03-05
        //   value: 'DX研发部',
        //   label: 'DX研发部'
        // },  { // 2022-05-13
        //   value: '产品部',
        //   label: '产品部'
        // },  {
        //   value: '支付研发部',
        //   label: '支付研发部'
        // },  {
        //   value: '支付测试部',
        //   label: '支付测试部'
        // },  {
        //   value: 'DC研发部',
        //   label: 'DC研发部'
        // },  { // add 2024-02-06
        //   value: 'IM研发部',
        //   label: 'IM研发部'
        // },  {
        //   value: '资管部',
        //   label: '资管部'
        // },  {
        //   value: '运维部',
        //   label: '运维部'
        // },  {
        //   value: '网络安全部',
        //   label: '网络安全部'
        // },  {
        //   value: '比分研发部',
        //   label: '比分研发部'
        // },  {
        //   value: '比分测试部',
        //   label: '比分测试部'
        // },  {
        //   value: 'QXW研发部',
        //   label: 'QXW研发部'
        // },  { // add 2022-05-13
        //   value: 'BIB研发部',
        //   label: 'BIB研发部'
        // },  {
        //   value: 'QXW测试部',
        //   label: 'QXW测试部'
        // },  {
        //   value: 'KST技术客服',
        //   label: 'KST技术客服'
        // },  {
        //   value: 'QXW技术客服',
        //   label: 'QXW技术客服'
        // },  {
        //   value: '比分技术客服',
        //   label: '比分技术客服'
        // },  { // 2023-08-03
        //   value: 'AI',
        //   label: 'AI'
        // },  {
        //   value: '其他',
        //   label: '其他'
        // }
      ],
      businessOptions: [
        { value: 'YH', label: 'YH' },
        { value: 'EB', label: 'EB' },
        { value: 'YBF', label: 'YBF' },
        { value: '冷钱包', label: '冷钱包' },
        { value: 'TX', label: 'TX' },
        { value: '体育', label: '体育' },
        { value: '财务', label: '财务' },
        { value: '技术运维', label: '技术运维' },
        { value: '其他', label: '其他' }
      ],
      toolsOptions: [
        // {
        //   value: 'K站',
        //   label: 'K站'
        // }, {
        //   value: 'S站',
        //   label: 'S站'
        // }, {
        //   value: 'G站',
        //   label: 'G站'
        // }, {
        //   value: 'HOUTU',
        //   label: 'HOUTU'
        // }, {
        //   value: 'ZF',
        //   label: 'ZF'
        // }, {
        //   value: 'BFW',
        //   label: 'BFW'
        // }, {
        //   value: '公共',
        //   label: '公共'
        // }, {
        //   value: '其他',
        //   label: '其他'
        // }
      ],
      options_type: '',
      platformOptions: [
        {
          value: '查询类',
          label: '查询类',
          children: [{
            value: '日志查询',
            label: '日志查询',
          }, {
            value: '配置文件查询',
            label: '配置文件查询',
          }, {
            value: '其他',
            label: '其他',
          }]
        }, {
          value: '部署类',
          label: '部署类',
          type: 'deploy',
          children: [{
            value: '监控',
            label: '监控',
          }, {
            value: '应用部署',
            label: '应用部署',
          }, {
            value: 'ELK接入',
            label: 'ELK接入',
          }, {
            value: 'Jenkins接入',
            label: 'Jenkins接入',
          }, {
            value: 'Apollo接入',
            label: 'Apollo接入',
          }, {
            value: '其他',
            label: '其他',
          }]
        }, {
          value: '资源类',
          label: '资源类',
          type: 'resources',
          children: [{
            value: '服务器申请和变配',
            label: '服务器申请和变配',
          }, {
            value: '域名申请和接入CDN',
            label: '域名申请和接入CDN',
          }, {
            value: '配置代理域名',
            label: '配置代理域名',
          }, {
            value: '配置战略域名',
            label: '配置战略域名',
          },{
            value: '其他',
            label: '其他',
          }]
        }, {
          value: '加白类',
          label: '加白类',
          children: [{
            value: '邮箱加白',
            label: '邮箱加白',
          }, {
            value: '应用访问加白',
            label: '应用访问加白',
          }, {
            value: '水晶报表加白',
            label: '水晶报表加白',
          }, {
            value: '管理后台加白',
            label: '管理后台加白',
          }, {
            value: '其他',
            label: '其他',
          }]
        }, {
          value: '账号类',
          label: '账号类',
          children: [{
            value: '邮箱',
            label: '邮箱',
          }, {
            value: 'jira',
            label: 'jira',
          }, {
            value: 'confluence',
            label: 'confluence',
          }, {
            value: 'newoffice',
            label: 'newoffice',
          }, {
            value: '堡垒机',
            label: '堡垒机',
          }, {
            value: 'Nginx验证码',
            label: 'Nginx验证码',
          }, {
            value: 'CMDB',
            label: 'CMDB',
          }, {
            value: 'Gitlab',
            label: 'Gitlab',
          }, {
            value: '其他',
            label: '其他',
          }]
        }, {
          value: '故障类',
          label: '故障类',
          children: [{
            value: '生产故障',
            label: '生产故障',
          }, {
            value: '预发故障',
            label: '预发故障',
          }, {
            value: '测试故障',
            label: '测试故障',
          }, {
            value: '其他',
            label: '其他',
          }]
        }, {
          value: '运维协助',
          label: '运维协助',
          children: [{
            value: '故障排查',
            label: '故障排查',
          }, {
            value: '问题分析',
            label: '问题分析',
          }, {
            value: '三方联调',
            label: '三方联调',
          }, {
            value: '专项任务',
            label: '专项任务',
          }, {
            value: '长期任务',
            label: '长期任务',
          }, {
            value: '接入CMDB',
            label: '接入CMDB',
          }, {
            value: '其他',
            label: '其他',
          }]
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
        department: { id: 'department', name: '所在部门', value: ''},
        business: { id: 'business', name: '业务', value: '' },
        toolsOption: { id: 'toolsOption', name: '平台', value: '', arr: [] }, // add 2021-10-10
        // category: { id: 'category', name: '平台', value: '', arr: [] },
        demand: { id: 'demand', name: '需求类别', value: '', arr: [] },
        releaseTime: { id: 'releaseTime', name: '期望完成时间', radioName1: '按流程审批进行', radioName2: '指定时间', value: '', radioValue: 1 },
        applContent: { id: 'applContent', name: '需求内容', value: '' },
        upload: { id: 'upload', name: '附件上传', files: [] },
        uploadImg: { id: 'uploadImg', name: '图片上传', files: [] },
        ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },//是否截图审批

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
      this.$getConfCode('yanFaGongDanShenPi', this, 'toolsOptions');
      this.$getConfCode('yanFaGongDanShenPiDepartment', this, 'departments'); // add 2024-03-20
      // 业务下拉：基础信息未配置时保留前端默认项，避免 $getConfCode 把选项清成空
      this.loadBusinessOptions();
    }, // initConfData
    loadBusinessOptions() {
      const defaults = [
        { value: 'YH', label: 'YH' },
        { value: 'EB', label: 'EB' },
        { value: 'YBF', label: 'YBF' },
        { value: '冷钱包', label: '冷钱包' },
        { value: 'TX', label: 'TX' },
        { value: '体育', label: '体育' },
        { value: '财务', label: '财务' },
        { value: '技术运维', label: '技术运维' },
        { value: '其他', label: '其他' }
      ];
      const url = this.baseURL + this.site.basicConfigCode;
      this.$get(url, { code: 'yanFaGongDanShenPiBusiness' }).then((res) => {
        if (res && res.code === 0 && Array.isArray(res.object) && res.object.length > 0) {
          const options = [];
          res.object.forEach((d) => {
            if (Array.isArray(d.children) && d.children.length > 0) {
              d.children.forEach((c) => {
                options.push({ label: c.baseName, value: c.baseName });
              });
            } else if (d.baseName) {
              options.push({ label: d.baseName, value: d.baseName });
            }
          });
          if (options.length > 0) {
            this.businessOptions = options;
            return;
          }
        }
        this.businessOptions = defaults;
      }).catch(() => {
        this.businessOptions = defaults;
      });
    },
    // 单选change
    radioChange(val) {
      // 不弹窗：只在选中“指定时间”时保证日期有默认值
      this.timeVisible = false;
      if (val == 2) {
        if (!this.form.releaseTime.value || this.form.releaseTime.value === '') {
          const v = this.commonExpectDate;
          if (v && /^\d{4}-\d{2}-\d{2}$/.test(v)) {
            this.form.releaseTime.value = v + ' 00:00:00';
          }
        }
      }
    },
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].radioValue = item.radioValue;
            that.form[key].value = item.value;
            if (that.form[key].arr && item.arr) {
              that.form[key].arr = item.arr;
            }
          }
        }
      });

      // 草稿回显兜底：指定时间但 value 为空则补默认值
      if (
        that.form.releaseTime &&
        that.form.releaseTime.radioValue == 2 &&
        (!that.form.releaseTime.value || that.form.releaseTime.value === '')
      ) {
        const v = that.commonExpectDate;
        if (v && /^\d{4}-\d{2}-\d{2}$/.test(v)) {
          that.form.releaseTime.value = v + ' 00:00:00';
        }
      }
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.releaseTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 选择需求类别 */
    handleChangeOptions(value) {
      if (value[0] == '资源类') {
        this.options_type = false;
      } else {
        this.options_type = true;
      }
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      // 当禁用公用字段注入时，紧急度需要手动写入 detail
      contValue.push({ id: 'urgency', name: '紧急度', value: that.commonUrgency || '中' });
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      // 同步 expectDate(期望时间) = 期望完成时间，保持跨流程一致
      if (
        that.form.releaseTime &&
        that.form.releaseTime.radioValue == 2 &&
        that.form.releaseTime.value
      ) {
        const expectDate = String(that.form.releaseTime.value).trim();
        if (expectDate) {
          contValue.push({
            id: 'expectDate',
            name: '期望时间',
            value: expectDate,
          });
        }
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
      // if (that.form.category.arr.length == 0) {
      //   that.$message.warning('请选择' + that.form.category.name);
      //   return;
      // }
      if (that.form.toolsOption.arr.length == 0) {
        that.$message.warning('请选择' + that.form.toolsOption.name);
        return;
      }
      if (that.form.demand.arr.length == 0) {
        that.$message.warning('请选择' + that.form.demand.name);
        return;
      }
      if (!that.form.department.value) {
        that.$message.warning('请选择' + that.form.department.name);
        return;
      }
      if (!that.form.business.value) {
        that.$message.warning('请选择' + that.form.business.name);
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
      that.form.releaseTime.value = that.form.releaseTime.radioValue == 1 ? that.form.releaseTime.radioName1 : that.form.releaseTime.value
      // that.form.category.value = that.form.category.arr.join("、");
      that.form.toolsOption.value = that.form.toolsOption.arr.join("、");

      that.form.category = { ... that.form.toolsOption }; // 与projectName并存 2022-09-19
      that.form.category.id = 'category';

      that.form.projectName = { ... that.form.toolsOption }; // change 2022-09-17 with xinzhao
      that.form.projectName.id = 'projectName';
      that.form.demand.value = that.form.demand.arr[0] + '/' + that.form.demand.arr[1];

      let keyWord = that.form.projectName.value;

      let contValue = [{ status: "申请详情" }];
      // 当禁用公用字段注入时，紧急度需要手动写入 detail
      contValue.push({
        id: 'urgency',
        name: '紧急度',
        value: that.commonUrgency || '中',
      });
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      // 同步 expectDate(期望时间) = 期望完成时间，保持跨流程一致
      if (
        that.form.releaseTime &&
        that.form.releaseTime.radioValue == 2 &&
        that.form.releaseTime.value
      ) {
        const expectDate = String(that.form.releaseTime.value).trim();
        if (expectDate) {
          contValue.push({
            id: 'expectDate',
            name: '期望时间',
            value: expectDate,
          });
        }
      }

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        keyWord: keyWord,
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
    },

       
    
    
    
    
    
    /** 多文件上传处理 */
    
    
    
    
    handleUploadImg() {
      let self = this;
      self.uploadLoadingImg = true;
      self.uploadTextImg = '上传中...';
      self.uploadIconImg = 'el-icon-loading';
      self.fileDataImg = new FormData();
      self.$refs.uploadImg.submit();

      let fileRun = true;
      let fileList = self.fileDataImg.getAll('file');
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
      self.$postUpload(self.baseURL + self.site.multiUpload, self.fileDataImg, config).then((res) => {
        if (res.code == 0) {
          let data = res.object;
          if (data.length != 0) {
            self.form.uploadImg.files = [];
            for (let i = 0; i < data.length; i++) {
              if (data[i].result) {
                self.$message.error(data[i].result + '，请在上传列表中删除后尝试重新上传或联系管理员。');
              } else {
                self.form.uploadImg.files.push({ value: data[i].fileName, link: data[i].filePath });
                setTimeout(() => {
                  self.$message.success("上传文件成功" + '：' + data[i].fileName);
                }, 500);
              }
            }
            self.uploadTextImg = '选取文件';
            self.uploadIconImg = 'el-icon-paperclip';
            self.uploadLoadingImg = false;
          } else {
            self.form.uploadImg.files = [];
            self.$message.info("上传0个文件");
            self.uploadTextImg = '选取文件';
            self.uploadIconImg = 'el-icon-paperclip';
            self.uploadLoadingImg = false;
          }
        } else {
          self.$message.error(res.msg);
        }
      });
    },
    uploadFileImg(file) {
      this.fileDataImg.append('file', file.file);
    },
    handleUploadChangImg(file) {
      clearTimeout(this.iTimeImg);
      this.iTimeImg = setTimeout(this.handleUploadImg, 500);
    },
    handleUploadRemoveImg(file, fileList) {
      this.handleUploadImg();
    },
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
</style>