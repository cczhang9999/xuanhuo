<template>
  <!-- IDC网络对接需求流程 -->
  <div class="drawer-body">

    <div class="button-header">
      <el-row :gutter="10">
         <el-col :span="12">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
      </el-button>
         </el-col>
         <el-col :span="12">
           <div class="button-header-right">
              <el-button type="primary" size="small" icon="el-icon-download" v-if="form.platform.value" @click="handleDownloadTemplate">下载模板</el-button>

              <!-- 只能 jsjameson: 5091 与 korver: 92 进行操作 with haaland 2023-09-27 -->
              <!-- <div class="upload-button" v-if="uploadRole"> -->
              <template v-if="userId === '92' || userId === '5091'">
                <div class="upload-button">
                  <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                    :http-request="uploadFile2" :multiple="false" :limit="1" :show-file-list="false" ref="upload2"
                    :on-change="handleUploadChang2">
                    <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon2" :disabled="uploadLoading2">
                      {{uploadText2}}
                    </el-button>
                  </el-upload>
                </div>
              </template>
              <!-- </div> -->
              
              <!-- <span v-if="form.platform.value == '出网加白申请' || form.platform.value == '进网加白申请' || form.platform.value == '内网网段打通' || form.platform.value == '出口映射申请'">
                <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="handleAddGroup">添加配置项</el-button>
              </span> -->
           </div>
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
              <td class="td td-width"><span class="tag">*</span>流程标题</td>
              <td colspan="3">
                <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                </el-input>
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
              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td colspan="3">
                <el-select v-model="form.project.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.project.name">
                  <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>
            <tr class="tr">
              <td class="td td-width"><span class="tag">*</span>{{form.platform.name}}</td>
              <td colspan="3">
                <el-select v-model="form.platform.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.platform.name" @change="handlePlatform">
                  <el-option v-for="item in platformOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr  v-if="form.platform.value=='NAT申请'">
              <td class="td">{{form.gcp.name}}</td>
              <td>
                <el-switch v-model="form.gcp.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.remark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.remark.name" v-model="form.remark.value">
                </el-input>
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
                  <el-upload accept=".xls,.xlsx" class="upload-demo" drag :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                    :http-request="uploadFile" multiple :limit="10" ref="upload" :on-change="handleUploadChang"
                    :on-remove="handleUploadRemove">
                    <div slot="trigger" style="width: 100%; height: 100%;display: flex;flex-flow:column;align-items: center;justify-content: center;">
                      <i class="el-icon-upload"></i>
                      <el-button type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading"
                        >{{uploadText}}
                      </el-button>
                    </div>
                    <div class="trigger-tag">
                      <el-alert title="请注意：文件名称不要使用英文逗号。" type="warning" show-icon :closable="false"></el-alert>
                      <el-alert title="上传附件为【类型】下载的表格。" type="warning" show-icon :closable="false"></el-alert>
                      <el-alert title="ZF项目上传附件为【类型】下载的表格切图，同时请在备注里面添加对表格的文字说明。" type="warning" show-icon :closable="false"></el-alert>
                    </div>
                  </el-upload>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="alert-box">
          <div class="alert-title"><i class="el-icon-info"></i> 温馨提示：</div>
          <div class="alert-text"><i class="el-icon-star-off"></i> 常规互访需求工单，最晚于19:30前，审批完成，21点前处理完成，未审批完成的工单，延后到次日处理完成；</div>
          <div class="alert-text"><i class="el-icon-star-off"></i> 非常规需求（例如多方协调需求），运维与需求方沟通协商完成时间。</div>
        </div>
        
        </el-col>

        <!-- <el-col :span="12">
        <div class="table-main-right" v-if="group.length > 0">
        <div class="parent">
          <table class="table child tr-bg relative" v-for="(group, index) of group" :key="index">
            <tbody>
              <tr v-for="(info, key) of group" :key="key">
                <td class="td td-width"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                <td>

                  <el-select v-if="info.id == 'engine_room'" v-model="info.value" class="select-width" size="small"
                    :placeholder="'请选择' + info.name">
                    <el-option v-for="item in engineOptions" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>

                  <el-select v-else-if="info.id == 'lineType'" v-model="info.value" class="select-width" size="small"
                    :placeholder="'请选择' + info.name">
                    <el-option v-for="item in lineTypeOptions" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>

                  <el-select v-else-if="info.id == 'protocol'" v-model="info.value" class="select-width" size="small"
                    :placeholder="'请选择' + info.name" @change="handleProtocol(index, info.value)">
                    <el-option v-for="item in protocolOption" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>

                  <el-switch v-else-if="info.id == 'sourceIntranet'" v-model="info.value" active-text="是" inactive-text="否"></el-switch>

                  <el-switch v-else-if="info.id == 'natStrategy'" v-model="info.value" active-text="是" inactive-text="否"></el-switch>

                  <el-switch v-else-if="info.id == 'mutualVisits'" v-model="info.value" active-text="是" inactive-text="否"></el-switch>

                  <el-switch v-else-if="info.id == 'doubleLine'" v-model="info.value" active-text="是" inactive-text="否"></el-switch>
                  
                  <el-switch v-else-if="info.id == 'permanent'" v-model="info.value" active-text="是" inactive-text="否" @change="handlePermanentMapping(index, info.value)"></el-switch>

                  <el-date-picker v-else-if="info.id == 'applicationTime'" type="datetime" class="select-width" v-model="info.value"
                    :picker-options="expireTimeOption" size="small" align="right" :clearable="false" :editable="false" :placeholder="'请选择' + info.name"
                    @change="handleDate(index, info.value)">
                  </el-date-picker>

                  <el-date-picker v-else-if="info.id == 'closeTime'" type="datetime" class="select-width" v-model="info.value" :disabled="info.disabled"
                    :picker-options="expireTimeOption" size="small" align="right" :clearable="false" :editable="false" :placeholder="'请选择' + info.name"
                    @change="handleMappingDate(index, info.value)">
                  </el-date-picker>

                  <el-select v-else-if="info.id == 'applicationDate'" v-model="info.value" class="select-width" size="small"
                    :placeholder="'请选择' + info.name" @change="handleDateFormat(index, info.value)">
                    <el-option v-for="item in timeGroup" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>

                  <el-input v-else-if="info.id == 'purposePort'" :disabled="info.disabled" :placeholder="'请输入' + info.name" v-model="info.value" type="textarea" :autosize="{ minRows: 2 }"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')">
                  </el-input>

                  <el-input v-else :placeholder="'请输入' + info.name" v-model="info.value" type="textarea" :autosize="{ minRows: 2 }"
                    size="small" suffix-icon="el-icon-edit">
                  </el-input>

                </td>
              </tr>
              <el-tooltip effect="dark" content="删除此项" placement="top">
                <div v-if="index > 0" class="delete-icon" @click="handleDeleItem(index)">
                  <i class="el-icon-circle-close"></i>
                </div>
              </el-tooltip>
            </tbody>
          </table>
        </div>
        </div>
        </el-col> -->
      </el-row>
      </div>
    
  </div>
</template>

<script>
import { parseTime } from '@/utils/validate';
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
      expectTimeRadio: 1,
      specifiedExpectTime: '',
      
      uploadText2: '模板导入',
      uploadIcon2: 'el-icon-upload2',
      uploadLoading2: false,

      platformOptions: [
        // {
        //   value: '出网加白申请',
        //   label: '出网加白申请'
        // }, {
        //   value: '进网加白申请',
        //   label: '进网加白申请'
        // }, {
        //   value: '内网网段打通',
        //   label: '内网网段打通'
        // }, {
        //   value: '访问公网申请',
        //   label: '访问公网申请'
        // }, {
        //   value: '端口映射申请',
        //   label: '端口映射申请'
        // }, {
        //   value: '出口映射申请',
        //   label: '出口映射申请'
        // }
        {
          value: 'NAT申请',
          label: 'NAT申请'
        }, {
          // value: '机房访问加白',
          // label: '机房访问加白'
          // change 2024-05-16
          value: '公网访问IDC服务器加白工单',
          label: '公网访问IDC服务器加白工单'
        }, {
          // value: '项目互访',
          // label: '项目互访'
          // change 2024-05-16
          value: 'IDC内网互访工单',
          label: 'IDC内网互访工单'
        }, { // change 2022-09-03
          // value: '临时或永久上网申请',
          // label: '临时或永久上网申请'
          // change 2024-05-16
          value: 'IDC服务器临时或永久上网申请工单',
          label: 'IDC服务器临时或永久上网申请工单'
        }, {
          value: 'WAF GCP需求',
          label: 'WAF GCP需求'
        }, {
          value: '线路切换',
          label: '线路切换'
        }, { // change 2022-09-03
          // value: '域名及公网加白',
          // label: '域名及公网加白'
          // change 2024-05-16
          value: 'IDC服务器访问公网域名及公网IP加白工单',
          label: 'IDC服务器访问公网域名及公网IP加白工单'
        }, {
          value: 'NAT线路删除申请表',
          label: 'NAT线路删除申请表'
        }, {
          value: '断网申请',
          label: '断网申请'
        },
      ],

      projectOptions: [
        // {
        // //   value: '子平台', // del 业务需求 2022-01-05
        // //   label: '子平台'
        // // }, {
        //   value: '小院',
        //   label: '小院'
        // }, {
        //   value: 'SKG',
        //   label: 'SKG'
        // }, {
        // //   value: 'Y0', // del with 117 2021-12-03 
        // //   label: 'Y0'
        // // }, {
        // //   value: 'Y1',
        // //   label: 'Y1'
        // // }, {
        // //   value: 'Y2',
        // //   label: 'Y2'
        // // }, {
        // //   value: 'Y3',
        // //   label: 'Y3'
        // // }, {
        //   value: 'Y5',
        //   label: 'Y5'
        // }, {
        // //   value: 'YB', // del with 117 2021-12-03 
        // //   label: 'YB'
        // // }, {
        //   value: 'ZF',
        //   label: 'ZF'
        // }
      ],

      // engineOptions: [
      //   {
      //     value: 'Y8',
      //     label: 'Y8'
      //   }, {
      //     value: '台湾机房',
      //     label: '台湾机房'
      //   }, {
      //     value: '日本机房',
      //     label: '日本机房'
      //   }
      // ],

      // protocolOption: [
      //   {
      //     value: 'ALL',
      //     label: 'ALL'
      //   }, {
      //     value: 'TCP',
      //     label: 'TCP'
      //   }, {
      //     value: 'UDP',
      //     label: 'UDP'
      //   }
      // ],

      // lineTypeOptions: [
      //   {
      //     value: '互联网',
      //     label: '互联网'
      //   }, {
      //     value: '外联专线',
      //     label: '外联专线'
      //   }
      // ],

      // timeGroup: [
      //   {
      //     value: '1小时',
      //     label: '1小时'
      //   },{
      //     value: '2小时',
      //     label: '2小时'
      //   },{
      //     value: '3小时',
      //     label: '3小时'
      //   },{
      //     value: '6小时',
      //     label: '6小时'
      //   },{
      //     value: '1天',
      //     label: '1天'
      //   },{
      //     value: '1周',
      //     label: '1周'
      //   },{
      //     value: '1月',
      //     label: '1月'
      //   }
      // ],

      title: '',
      disabled: false,
      form: {
        project: { id: 'project', name: '项目', value: '' },
        platform: { id: 'platform', name: '类型', value: '' },
        // closeTime: { id: 'closeTime', name: '关闭时间', value: '' },
        upload: { id: 'upload', name: '附件上传', value: '', files: [] },
        gcp: { id: 'isGCP', name: '是否GCP专线', value: false },
        remark: { id: 'remark', name: '备注', value: '' },
        // contents: { id: 'contents', name: '加白信息', children: [] },
      },

      // item_IP: [
      //   { id: 'engine_room', name: '机房', value: '', tag: true },
      //   { id: 'protocol', name: '协议', value: '', tag: true },
      //   { id: 'intranetIP', name: '源内网IP', value: '', tag: true },
      //   { id: 'networkIP', name: '加白IP/域名', value: '', tag: true },
      //   { id: 'purposePort', name: '目标端口', value: '', tag: true, disabled: false },
      //   { id: 'sourceIntranet', name: '源内网IP是否上网', value: true },
      //   { id: 'natStrategy', name: '永久NAT策略', value: true },
      //   { id: 'explanation', name: '访问业务类型说明', value: '' },
      //   { id: 'remark', name: '备注', value: '' }
      // ],

      // item_JW: [
      //   { id: 'engine_room', name: '机房', value: '', tag: true },
      //   { id: 'protocol', name: '协议', value: '', tag: true },
      //   { id: 'lineType', name: '线路类型', value: '', tag: true },
      //   { id: 'networkIP', name: '源公网IP/源云主机IP', value: '', tag: true },
      //   { id: 'accessIP', name: '被访问IP', value: '', tag: true },
      //   { id: 'purposePort', name: '目标端口', value: '', tag: true, disabled: false },
      //   { id: 'whitelist', name: '白名单组', value: '', tag: true },
      //   { id: 'explanation', name: '访问业务类型说明', value: '' },
      //   { id: 'remark', name: '备注', value: '' }
      // ],

      // item_NW: [
      //   { id: 'engine_room', name: '机房', value: '', tag: true  },
      //   { id: 'protocol', name: '协议', value: '', tag: true },
      //   { id: 'intranetIP', name: '源地址', value: '', tag: true },
      //   { id: 'sourcePort', name: '源端口', value: '' },
      //   { id: 'targetIP', name: '目标地址', value: '', tag: true },
      //   { id: 'purposePort', name: '目标端口', value: '', tag: true, disabled: false },
      //   { id: 'mutualVisits', name: '是否同一项目互访', value: true },
      //   { id: 'explanation', name: '访问业务类型说明', value: '' },
      //   { id: 'remark', name: '备注', value: '' }
      // ],
      
      // item_KT: [
      //   { id: 'engine_room', name: '机房', value: '', tag: true },
      //   { id: 'openIP', name: '申请开通IP', value: '', tag: true },
      //   { id: 'applicationTime', name: '申请时间', value: '', tag: true },
      //   { id: 'applicationDate', name: '申请时长', value: '', tag: true },
      //   { id: 'remark', name: '备注', value: '' }
      // ],

      // item_DK: [
      //   { id: 'engine_room', name: '机房', value: '', tag: true },
      //   { id: 'protocol', name: '协议', value: '', tag: true },
      //   { id: 'innerIP', name: '源IP', value: '', tag: true },
      //   { id: 'innerPort', name: '源端口', value: '', tag: true },
      //   { id: 'purposePort', name: '目标端口', value: '', tag: true },
      //   { id: 'whiteList', name: '白名单组', value: '', tag: true },
      //   { id: 'doubleLine', name: '是否多线路', value: false },
      //   { id: 'permanent', name: '是否永久映射', value: false },
      //   { id: 'closeTime', name: '取消映射时间', value: '', tag: true, disabled: false },
      //   { id: 'remark', name: '备注', value: '' }
      // ],

      // item_CK: [
      //   { id: 'innerIP', name: '源IP', value: '', tag: true },
      //   { id: 'doubleLine', name: '是否多线路', value: false },
      //   { id: 'remark', name: '备注', value: '' }
      // ],

      group: [],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      }
    }
  },
  created() {
    let userData = JSON.parse(sessionStorage.getItem('user'));
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }

    /** 模板上传权限 */
    userData.buttons.forEach(elem => {
      if (elem.code == 'templateUpdate_btn') {
        this.uploadRole = true;
      }
    });
  },
  mounted(){
    this.initConfData();
    this.initExpectTimeFromCommon();
  }, // mounted

  methods: {
    /**
     * 得到配置相关数据
     * 2022-05-18
     */
    initConfData() {
      this.$getConfCode('serviceWhiteningProcess', this, 'projectOptions');
    }, // initConfData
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
    
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        if (item && item.id === 'expectDate' && item.value) {
          that.commonExpectDate = item.value;
        }
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
            if (that.form[key].children && item.children) {
              that.group = item.children;
            }
          }
        }
      });
    },

    /** 下载模板 */
    handleDownloadTemplate() {
      let self = this;
      let api_type = '';
      switch (self.form.platform.value) {
        case 'NAT申请':
          api_type = '1'
          break;
        // case '机房访问加白':
        case '公网访问IDC服务器加白工单': // change 2024-05-16
          api_type = '2'
          break;
        // case '项目互访':
        case 'IDC内网互访工单': // change 2024-05-16
          api_type = '3'
          break;
        // case '临时或永久上网申请':
        case 'IDC服务器临时或永久上网申请工单': // change 2024-05-16
          api_type = '4'
          break;
        case 'WAF GCP需求':
          api_type = '5'
          break;
        case '线路切换':
          api_type = '6'
          break;
        // case '域名及公网加白':
        case 'IDC服务器访问公网域名及公网IP加白工单': // change 2024-05-16
          api_type = '7'
          break;
        case 'NAT线路删除申请表':
          api_type = '8'
          break;
        case '断网申请':
          api_type = '9'
          break;
        default:
          break;
      }
      
      self.$getdown(self.baseURL + self.site.ImportDownIdc + '/' + api_type).then((res) => {
        self.downloadCode(res, "application/vnd.ms-excel", self.form.platform.value);
      });
    },

    /** 解析下载文件 */
    downloadCode(res, type, name) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      elink.download = name + '.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    },

    /** 获取账号名称 */
    // getUserName() {
    //   let userData = JSON.parse(sessionStorage.getItem('user'));
    //   return userData.user.name;
    // },

    /** 格式化时间 */
    // handleDate(index, value) {
    //   this.group[index][2].value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    // },

    /** 格式化失效时间 */
    // handleDateFormat(index, value) {
    //   console.log(this.group[index][2].value)
    //   let date = new Date(this.group[index][2].value);
    //   console.log(date)
    //   switch (value) {
    //     case '1小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 60));
    //       break;
    //     case '2小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 120));
    //       break;
    //     case '3小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 180));
    //       break;
    //     case '6小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 360));
    //       break;
    //     case '1天':
    //       date = date.setDate(date.getDate() + 1);
    //       date = new Date(date);
    //       break;
    //     case '1周':
    //       date = date.setDate(date.getDate() + 7);
    //       date = new Date(date);
    //       break;
    //     case '1月':
    //       date = date.setDate(date.getDate() + 30);
    //       date = new Date(date);
    //       break;
    //     default:
    //       break;
    //   }
    //   this.group[index][3].value = parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    //   this.form.closeTime.value = parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    // },

    /** 类型变更 */
    handlePlatform () {
      // this.group = [];
      // this.form.closeTime.value = "";

      // if (this.form.platform.value == "内网网段打通") {
      //   this.form.mutualVisits = { id: 'mutualVisits', name: '是否同一项目互访', value: true };
      // } else {
      //   delete this.form.mutualVisits
      // }

      // if (this.form.platform.value == "端口映射申请") {
      //   this.form.permanent = { id: 'permanent', name: '永久映射', value: false };
      // } else {
      //   delete this.form.permanent
      // }

      // switch (this.form.platform.value) {
      //   case '出网加白申请':
      //     this.group.push(this.item_IP);
      //     break;
      //   case '进网加白申请':
      //     this.group.push(this.item_JW);
      //     break;
      //   case '内网网段打通':
      //     this.group.push(this.item_NW);
      //     break;
      //   case '访问公网申请':
      //     this.group.push(this.item_KT);
      //     break;
      //   case '端口映射申请':
      //     this.group.push(this.item_DK);
      //     break;
      //   case '出口映射申请':
      //     this.group.push(this.item_CK);
      //     break;
      //   default:
      //     break;
      // }
    },

    /** 选择协议后变更目标端口 */
    // handleProtocol(index, value) {
    //   if (value == 'ALL') {
    //     this.group[index].forEach(item => {
    //       if (item.id == 'purposePort') {
    //         item.value = 'any';
    //         item.disabled = true;
    //       }
    //     });
    //   } else {
    //     this.group[index].forEach(item => {
    //       if (item.id == 'purposePort') {
    //         item.value = '';
    //         item.disabled = false;
    //       }
    //     });
    //   }
    // },

    /** 是否永久映射 */
    // handlePermanentMapping(index, value) {
    //   if (value) {
    //     this.group[index][8].tag = false;
    //     this.group[index][8].value = '';
    //     this.form.closeTime.value = '';
    //     this.form.permanent.value = true;
    //     this.group[index][8].disabled = true;
    //   } else {
    //     this.group[index][8].tag = true;
    //     this.group[index][8].disabled = false;
    //     this.form.permanent.value = false;
    //   }
    // },

    /** 临时映射时间 */
    // handleMappingDate(index, value) {
    //   this.group[index][8].value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    //   this.form.closeTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    // },

    /** 添加配置项 */
    // handleAddGroup() {
    //   if (!this.form.platform.value) {
    //     this.$message.warning('请选择' + this.form.platform.name);
    //     return
    //   }

    //   let item = []

    //   if (this.form.platform.value == '出网加白申请') {
    //     item = [
    //       { id: 'engine_room', name: '机房', value: '', tag: true },
    //       { id: 'protocol', name: '协议', value: '', tag: true },
    //       { id: 'intranetIP', name: '源内网IP', value: '', tag: true },
    //       { id: 'networkIP', name: '加白IP/域名', value: '', tag: true },
    //       { id: 'purposePort', name: '目标端口', value: '', tag: true, disabled: false },
    //       { id: 'sourceIntranet', name: '源内网IP是否上网', value: true },
    //       { id: 'natStrategy', name: '永久NAT策略', value: true },
    //       { id: 'explanation', name: '访问业务类型说明', value: '' },
    //       { id: 'remark', name: '备注', value: '' }
    //     ]
    //   }

    //   if (this.form.platform.value == '进网加白申请') {
    //     item = [
    //       { id: 'engine_room', name: '机房', value: '', tag: true },
    //       { id: 'protocol', name: '协议', value: '', tag: true },
    //       { id: 'lineType', name: '线路类型', value: '', tag: true },
    //       { id: 'networkIP', name: '源公网IP/源云主机IP', value: '', tag: true },
    //       { id: 'accessIP', name: '被访问IP', value: '', tag: true },
    //       { id: 'purposePort', name: '目标端口', value: '', tag: true, disabled: false },
    //       { id: 'whitelist', name: '白名单组', value: '', tag: true },
    //       { id: 'explanation', name: '访问业务类型说明', value: '' },
    //       { id: 'remark', name: '备注', value: '' }
    //     ]
    //   }

    //   if (this.form.platform.value == '内网网段打通') {
    //     item = [
    //       { id: 'engine_room', name: '机房', value: '', tag: true  },
    //       { id: 'protocol', name: '协议', value: '', tag: true },
    //       { id: 'intranetIP', name: '源地址', value: '' },
    //       { id: 'sourcePort', name: '源端口', value: '' },
    //       { id: 'targetIP', name: '目标地址', value: '', tag: true },
    //       { id: 'purposePort', name: '目标端口', value: '', tag: true, disabled: false },
    //       { id: 'mutualVisits', name: '是否同一项目互访', value: true },
    //       { id: 'explanation', name: '访问业务类型说明', value: '' },
    //       { id: 'remark', name: '备注', value: '' }
    //     ]
    //   }

    //   if (this.form.platform.value == '出口映射申请') {
    //     item = [
    //       { id: 'innerIP', name: '源IP', value: '', tag: true },
    //       { id: 'doubleLine', name: '是否多线路', value: false },
    //       { id: 'remark', name: '备注', value: '' }
    //     ]
    //   }

    //   this.group.push(item);
    // },

    /**删除配置项 */
    // handleDeleItem(index) {
    //   if (index != 0) {
    //     this.group.splice(index, 1);
    //   }
    // },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      // that.form.contents.children = that.group;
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

      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }

      if (!that.form.platform.value) {
        that.$message.warning('请选择' + that.form.platform.name);
        return;
      }

      if (that.form.upload.files.length <= 0) {
        that.$message.warning('请上传附件');
        return;
      }
      if (that.expectTimeRadio === 2 && !that.specifiedExpectTime) {
        that.$message.warning('请选择指定时间');
        return;
      }
      that.commonExpectDate = that.expectTimeRadio === 1
        ? EXPECT_BY_PROCESS
        : that.specifiedExpectTime;

      // let valve = true;
      // that.group.map(function (item, index) {
      //   for (let i = 0; i < item.length; i++) {
      //     if (item[i].tag && item[i].value == '') {
      //       setTimeout(() => {
      //         that.$message.warning('第' + (index + 1) + '列' + item[i].name + '为空');
      //       }, 500);
      //       valve = false;
      //       return;
      //     }
      //   }
      // })

      // if (!valve) return;
      
      // if (that.form.platform.value == '内网网段打通') {
      //   let flag_Arr = [];
      //   that.group.forEach(item => {
      //     item.forEach(obj => {
      //       if (obj.id == 'mutualVisits') {
      //         flag_Arr.push(obj.value)
      //       }
      //     });
      //   });

      //   let flag = true;
      //   let result = flag_Arr.every(item => item === flag);
      //   if (result) {
      //     that.form.mutualVisits.value = true;
      //   } else {
      //     that.form.mutualVisits.value = false;
      //   }
      // }

      // that.form.contents.children = that.group;

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
       if(value=='gcp'){
          if(that.form.platform.value!="NAT申请"){
            // break; // err 
            continue; // change 2022-09-08
          }
       }
        contValue.push(that.form[value]);
      }

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        keyWord: that.form.project.value, // 2022-05-18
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

    /** 上传附件 */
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
      fileRun=fileList.every(file=>(file.name.includes('.xls')||file.name.includes('.xlsx')))
      if (!fileRun) {
        this.$message.warning('请注意：只能上传excel形式文件，文件名称不要使用英文逗号，请在上传列表中删除，修改名称后重新上传。');
        return;
      }

      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      // multiUpload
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
    },

    /** 批量导入 */
    handleUpload2() {
      let self = this;
      self.uploadLoading2 = true;
      self.uploadText2 = '导入中...';
      self.uploadIcon2 = 'el-icon-loading';
      self.fileData2 = new FormData();
      self.$refs.upload2.submit();
      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }

      // 导入类型的API
      let api_type = '';
      switch (self.form.platform.value) {
        case 'NAT申请':
          api_type = '1'
          break;
        case '机房访问加白':
          api_type = '2'
          break;
        case '项目互访':
          api_type = '3'
          break;
        case '临时或永久上网申请':
          api_type = '4'
          break;
        case 'WAF GCP需求':
          api_type = '5'
          break;
        case '线路切换':
          api_type = '6'
          break;
        case '域名及公网加白':
          api_type = '7'
          break;
        case 'NAT线路删除申请表':
          api_type = '8'
          break;
        case '断网申请':
          api_type = '9'
          break;
        default:
          break;
      }

      self.$postUpload(self.baseURL + self.site.ImportUploadIdc + '/' + api_type, self.fileData2, config).then((res) => {
        if (res.code == 0) {
          self.$message.success("导入成功");
          self.uploadText2 = '模板导入';
          self.uploadIcon2 = 'el-icon-upload2';
          self.uploadLoading2 = false;
          // switch (self.form.platform.value) {
          //   case '出网加白申请':
          //     self.processingData_1(res.object);
          //     break;
          //   case '进网加白申请':
          //     self.processingData_2(res.object);
          //     break;
          //   case '内网网段打通':
          //     self.processingData_3(res.object);
          //     break;
          //   case '访问公网申请':
          //     self.processingData_4(res.object);
          //     break;
          //   case '端口映射申请':
          //     self.processingData_5(res.object);
          //     break;
          //   case '出口映射申请':
          //     self.processingData_6(res.object);
          //     break;
          //   default:
          //     break;
          // }
          this.$refs['upload2'].clearFiles();
        } else {
          self.$message.error(res.msg);
        }
      });
    },
    uploadFile2(file) {
      this.fileData2.append('file', file.file);
    },
    handleUploadChang2(file) {
      this.handleUpload2();
    },

    /** 出网加白申请模板解析 */
    // processingData_1(data) {
    //   this.group = [];
    //   data.forEach(item => {
    //     this.group.push(
    //       [
    //         { id: 'engine_room', name: '机房', value: item.engine_room, tag: true },
    //         { id: 'protocol', name: '协议', value: item.protocol, tag: true },
    //         { id: 'intranetIP', name: '源内网IP', value: item.intranetIP, tag: true },
    //         { id: 'networkIP', name: '加白IP/域名', value: item.networkIP, tag: true },
    //         { id: 'purposePort', name: '目标端口', value: item.protocol == 'ALL' ? 'any' : item.purposePort, tag: true, disabled: item.protocol == 'ALL' ? true : false },
    //         { id: 'sourceIntranet', name: '源内网IP是否上网', value: this.AnalyzeSwitchValue(item.sourceIntranet) },
    //         { id: 'natStrategy', name: '永久NAT策略', value: this.AnalyzeSwitchValue(item.natStrategy) },
    //         { id: 'explanation', name: '访问业务类型说明', value: item.explanation },
    //         { id: 'remark', name: '备注', value: item.remark }
    //       ]
    //     )
    //   });
    //   this.$refs['upload2'].clearFiles();
    // },

    /** 进网加白申请模板解析 */
    // processingData_2(data) {
    //   this.group = [];
    //   data.forEach(item => {
    //     this.group.push(
    //       [
    //         { id: 'engine_room', name: '机房', value: item.engine_room, tag: true },
    //         { id: 'protocol', name: '协议', value: item.protocol, tag: true },
    //         { id: 'lineType', name: '线路类型', value: item.lineType, tag: true },
    //         { id: 'networkIP', name: '源公网IP/源云主机IP', value: item.networkIP, tag: true },
    //         { id: 'accessIP', name: '被访问IP', value: item.accessIP, tag: true },
    //         { id: 'purposePort', name: '目标端口',  value: item.protocol == 'ALL' ? 'any' : item.purposePort, tag: true, disabled: item.protocol == 'ALL' ? true : false },
    //         { id: 'whitelist', name: '白名单组', value: item.whitelist, tag: true },
    //         { id: 'explanation', name: '访问业务类型说明', value: item.explanation },
    //         { id: 'remark', name: '备注', value: item.remark }
    //       ]
    //     )
    //   });
    //   this.$refs['upload2'].clearFiles();
    // },

    /** 内网网段打通模板解析 */
    // processingData_3(data) {
    //   this.group = [];
    //   data.forEach(item => {
    //     this.group.push(
    //       [
    //         { id: 'engine_room', name: '机房', value: item.engine_room, tag: true  },
    //         { id: 'protocol', name: '协议', value: item.protocol, tag: true },
    //         { id: 'intranetIP', name: '源地址', value: item.intranetIP },
    //         { id: 'sourcePort', name: '源端口', value: item.sourcePort },
    //         { id: 'targetIP', name: '目标地址', value: item.targetIP, tag: true },
    //         { id: 'purposePort', name: '目标端口',  value: item.protocol == 'ALL' ? 'any' : item.purposePort, tag: true, disabled: item.protocol == 'ALL' ? true : false },
    //         { id: 'mutualVisits', name: '是否同一项目互访', value: this.AnalyzeSwitchValue(item.mutualVisits) },
    //         { id: 'explanation', name: '访问业务类型说明', value: item.explanation },
    //         { id: 'remark', name: '备注', value: item.remark }
    //       ]
    //     )
    //   });
    //   this.$refs['upload2'].clearFiles();
    // },

    /** 解析Switch开关值 */
    // AnalyzeSwitchValue(value) {
    //   let switch_value = null;
    //   if (value) {
    //     if (value == '是') {
    //       switch_value = true;
    //     }
    //     if (value == '否') {
    //       switch_value = false;
    //     }
    //   } else {
    //     switch_value = true;
    //   }
    //   return switch_value;
    // },
    
    /** 访问公网申请模板解析 */
    // processingData_4(data) {

    //   if (data.length > 1) {
    //     this.$refs['upload2'].clearFiles();
    //     setTimeout(() => {
    //       this.$message.warning('提示：访问公网申请每次只能导入一条数据。');
    //     }, 500);
    //     return;
    //   }

    //   this.group = [];
    //   data.forEach(item => {
    //     this.group.push(
    //       [
    //         { id: 'engine_room', name: '机房', value: item.engine_room, tag: true },
    //         { id: 'openIP', name: '申请开通IP', value: item.openIP, tag: true },
    //         { id: 'applicationTime', name: '申请时间', value: item.applicationTime, tag: true },
    //         { id: 'applicationDate', name: '申请时长', value: this.CalculationEndTime(item.applicationTime, item.applicationDate), tag: true },
    //         { id: 'remark', name: '备注', value: item.remark }
    //       ]
    //     )
    //   });
      
    //   this.form.closeTime.value = this.group[0][3].value;
    //   this.$refs['upload2'].clearFiles();
    // },

    /** 端口映射申请模板解析 */
    // processingData_5(data) {
    //   if (data.length > 1) {
    //     this.$refs['upload2'].clearFiles();
    //     setTimeout(() => {
    //       this.$message.warning('提示：端口映射申请每次只能导入一条数据。');
    //     }, 500);
    //     return;
    //   }

    //   this.group = [];
    //   data.forEach(item => {
    //     this.group.push(
    //       [
    //         { id: 'engine_room', name: '机房', value: item.engine_room, tag: true },
    //         { id: 'protocol', name: '协议', value: item.protocol, tag: true },
    //         { id: 'innerIP', name: '源IP', value: item.innerIP, tag: true },
    //         { id: 'innerPort', name: '源端口', value: item.innerPort, tag: true },
    //         { id: 'purposePort', name: '目标端口', value: item.protocol == 'ALL' ? 'any' : item.purposePort, tag: true, disabled: item.protocol == 'ALL' ? true : false },
    //         { id: 'whiteList', name: '白名单组', value: item.whiteList, tag: true },
    //         { id: 'doubleLine', name: '是否多线路', value: this.WhetherMultipleLines(item.doubleLine) },
    //         { id: 'permanent', name: '是否永久映射', value: this.WhetherMultipleLines(item.permanent) },
    //         { id: 'closeTime', name: '取消映射时间', value: item.closeTime, tag: this.WhetherMultipleLines(item.permanent) ? false : true, disabled: this.WhetherMultipleLines(item.permanent) ? true : false },
    //         { id: 'remark', name: '备注', value: item.remark }
    //       ]
    //     )
    //   });
    //   this.form.permanent.value = this.group[0][7].value;
    //   this.form.closeTime.value = this.group[0][8].value;
    //   this.$refs['upload2'].clearFiles();
    // },

    /** 出口映射申请模板解析 */
    // processingData_6(data) {
    //   this.group = [];
    //   data.forEach(item => {
    //     this.group.push(
    //       [
    //         { id: 'innerIP', name: '源IP', value: item.innerIP, tag: true },
    //         { id: 'doubleLine', name: '是否多线路', value: this.WhetherMultipleLines(item.doubleLine) },
    //         { id: 'remark', name: '备注', value: item.remark }
    //       ]
    //     )
    //   });
      
    //   this.$refs['upload2'].clearFiles();
    // },

    /** 是否多线路 */
    // WhetherMultipleLines(value) {
    //   let switch_value = null;
    //   if (value) {
    //     if (value == '是') {
    //       switch_value = true;
    //     }
    //     if (value == '否') {
    //       switch_value = false;
    //     }
    //   } else {
    //     switch_value = false;
    //   }
    //   return switch_value;
    // },

    /** 解析申请时长 */
    // CalculationEndTime(begin_tiem, end_time) {
    //   let date = new Date(begin_tiem);
    //   switch (end_time) {
    //     case '1小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 60));
    //       break;
    //     case '2小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 120));
    //       break;
    //     case '3小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 180));
    //       break;
    //     case '6小时':
    //       date.setTime(date.setMinutes(date.getMinutes() + 360));
    //       break;
    //     case '1天':
    //       date = date.setDate(date.getDate() + 1);
    //       date = new Date(date);
    //       break;
    //     case '1周':
    //       date = date.setDate(date.getDate() + 7);
    //       date = new Date(date);
    //       break;
    //     case '1月':
    //       date = date.setDate(date.getDate() + 30);
    //       date = new Date(date);
    //       break;
    //     default:
    //       break;
    //   }
    //   return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    // },

  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.publish-tip-banner {
  margin: 8px 0 12px;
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
.td-width {
  width: 95px;
}
.alert-box {
  width: 100%;
  padding: 8px 16px;
  margin-top: 10px;
  border-radius: 4px;
  background-color: #f4f4f5;
  color: #909399;
}
</style>