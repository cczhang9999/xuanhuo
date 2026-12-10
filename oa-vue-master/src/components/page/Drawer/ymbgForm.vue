<template>
  <div class="drawer-body">

    <div class="button-header">
      <el-button  size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回
      </el-button>
      <el-button  size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-button v-if="!detail"  size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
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
              <td class="td"><span class="tag">*</span>{{form.domainType.name}}</td>
              <td>
                <el-select v-model="form.domainType.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.domainType.name">
                  <el-option v-for="item in domainTypeOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td">{{form.connectWAF.name}}</td>
              <td>
                <el-switch v-model="form.connectWAF.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.project.name" @change="handleSelectProject">
                  <el-option v-for="item in domainAttributionOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td">{{form.projectType.name}}</td>
              <td>
                <el-select v-model="form.projectType.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.projectType.name">
                  <!-- <el-option v-if="form.project.value == '亚博'" v-for="item in projectYBOptions" :key="item.value"
                    :label="item.label" :value="item.value">
                  </el-option> -->
                  <template v-if="form.project.value == 'BW'">
                    <el-option v-for="item in projectBWOptions" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </template>
                  <template v-else-if="form.project.value == 'BFW'">
                    <el-option v-for="item in projectBFOptions" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </template>
                  <template v-else-if="form.project.value == 'CW'">
                    <el-option v-for="item in projectCWOptions" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </template>
                  <template v-else-if="form.project.value == '公共'">
                    <el-option v-for="item in projectGGOptions" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </template>
                </el-select>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.domainKey.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="域名列表内的内容符合FQDN标准、禁止输入中文,一条域名对应一行。"
                  v-model="form.domainKey.value" onkeyup="value=value.replace(/[\u4e00-\u9fa5]/ig,'')">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.domainSettingChange.name}}</td>
              <td>
                <el-select v-model="form.domainSettingChange.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.domainSettingChange.name"
                  @change="handeleSelectOther(form.domainSettingChange)">
                  <el-option v-for="item in domainChangeOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td">其他变更</td>
              <td>
                <el-input size="small" suffix-icon="el-icon-edit" :disabled="form.domainSettingChange.disabled"
                  placeholder="请输入域名配置（其他）变更" v-model="form.domainSettingChange.other">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.targetDomain.name}}</td>
              <td colspan="3">
                <el-input size="small" type="textarea" :autosize="{ minRows: 2 }" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.targetDomain.name"
                  v-model="form.targetDomain.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.CDNFactory.name}}</td>
              <td>
                <el-select multiple v-model="form.CDNFactory.arr" size="small" class="select-width"
                  :placeholder="'请选择' + form.CDNFactory.name">
                  <el-option v-for="item in CDNFactoryOptions" :key="item.name" :label="item.name"
                    :value="item.name">
                  </el-option>
                </el-select>
              </td>

              <td class="td">{{form.originProtocol.name}}</td>
              <td>
                <el-select v-model="form.originProtocol.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.originProtocol.name">
                  <el-option v-for="item in originProtocolOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.originIP.name}}</td>
              <td colspan="3">
                <!-- <el-input size="small" type="textarea" :autosize="{ minRows: 2 }" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.originIP.name"
                  v-model="form.originIP.value">
                </el-input> -->
                <el-cascader
                  style="width:100%;"
                  :placeholder="'请选择' + form.originIP.name"
                  v-model="form.originIP.arr"
                  :options="backSourceAddress"
                  :props="props"
                  @change="handleOriginIPArr"
                  filterable
                  clearable></el-cascader>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.otherOriginIP.name}}</td>
              <td colspan="3">
                <el-input size="small" type="textarea" :autosize="{ minRows: 2 }" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.otherOriginIP.name"
                  v-model="form.otherOriginIP.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.originPort.name}}</td>
              <td colspan="3">
                <el-input size="small" type="textarea" :autosize="{ minRows: 2 }" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.originPort.name"
                  v-model="form.originPort.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.changeReason.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.changeReason.name"
                  v-model="form.changeReason.value">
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
      domainTypeOptions: [
        {
          value: '普通域名',
          label: '普通域名'
        }, {
          value: '备案域名',
          label: '备案域名'
        }
      ],

      domainAttributionOptions: [
        // {
        //   value: 'BW',
        //   label: 'BW'
        // }, {
        //   value: 'BFW',
        //   label: 'BFW'
        // }, 
        {
          value: 'CW',
          label: 'CW'
        }, 
        // {
        //   value: '公共',
        //   label: '公共'
        // }
      ],

      projectBWOptions: [
        {
          value: 'BW-GongYong',
          label: 'BW-GongYong'
        }, {
          value: 'BW-OUB',
          label: 'BW-OUB'
        }, {
          value: 'BW-KOK',
          label: 'BW-KOK'
        }, {
          value: 'BW-AOA',
          label: 'BW-AOA'
        }, {
          value: 'BW-YIB',
          label: 'BW-YIB'
        }, {
          value: 'BW-HUANQ',
          label: 'BW-HUANQ'
        }, {
          value: 'BW-HUOH',
          label: 'BW-HUOH'
        }, {
          value: 'BW-FENGH',
          label: 'BW-FENGH'
        }, {
          value: 'BW-QIUS',
          label: 'BW-QIUS'
        }, {
          value: 'BW-LEY',
          label: 'BW-LEY'
        }, {
          value: 'BW-BOY',
          label: 'BW-BOY'
        }, {
          value: 'BFW',
          label: 'BFW'
        }
      ],

      projectCWOptions: [
        {
          value: 'ZF',
          label: 'ZF'
        }
      ],

      projectGGOptions: [
        {
          value: '公共',
          label: '公共'
        }
      ],

      projectBFOptions: [
        {
          value: 'MIYOU',
          label: 'MIYOU'
        }, {
          value: 'DOUQIU',
          label: 'DOUQIU'
        }, {
          value: 'MIDOU',
          label: 'MIDOU'
        }, {
          value: '其他',
          label: '其他'
        }
      ],

      domainChangeOptions: [
        {
          value: '配置为301跳转域名',
          label: '配置为301跳转域名'
        }, {
          value: '修改CDN回源地址',
          label: '修改CDN回源地址'

        }, {
          value: '接入CDN厂商',
          label: '接入CDN厂商'
        }, {
          value: '其他',
          label: '其他'
        }
      ],

      certificateTypeOptions: [
        {
          value: '单域名',
          label: '单域名'
        }, {
          value: '泛域名',
          label: '泛域名'
        }, {
          value: '多域名',
          label: '多域名'
        }
      ],

      CDNFactoryOptions: [
        // {
        //   value: 'incapsula',
        //   label: 'incapsula'
        // }, {
        //   value: 'vishnuplus',
        //   label: 'vishnuplus'
        // }, {
        //   value: '腾讯云CDN',
        //   label: '腾讯云CDN'
        // }, {
        //   value: '阿里云直播/点播',
        //   label: '阿里云直播/点播'
        // }, {
        //   value: '华为直播/点播',
        //   label: '华为直播/点播'
        // }, {
        //   value: 'SCDN(仅备案域名)',
        //   label: 'SCDN(仅备案域名)'
        // }, {
        //   value: '阿里云DDOS高防(国际)',
        //   label: '阿里云DDOS高防(国际)'
        // }, {
        //   value: '云盾',
        //   label: '云盾'
        // }, {
        //   value: 'best',
        //   label: 'best'
        // }, {
        //   value: '不接入CDN',
        //   label: '不接入CDN'
        // }
      ],

      originProtocolOptions: [
        {
          value: 'HTTP',
          label: 'HTTP'
        }, {
          value: 'HTTPS',
          label: 'HTTPS'
        }
      ],

      title: '',
      disabled: false,
      form: {
        domainType: { id: 'domainType', name: '域名类型', value: '' },

        connectWAF: { id: 'connectWAF', name: '是否接入WAF', value: false },

        project: { id: 'project', name: '域名归属', value: '' },

        projectType: { id: 'projectType', name: '项目', value: '' },

        domainKey: { id: 'domainKey', name: '域名列表', value: '' },

        domainSettingChange: { id: 'domainSettingChange', name: '域名配置变更', value: '', disabled: true, other: '' },

        targetDomain: { id: 'targetDomain', name: '跳转目标域名', value: '' },

        CDNFactory: { id: 'CDNFactory', name: 'CDN厂商', value: '', arr: [] },

        originProtocol: { id: 'originProtocol', name: '回源协议', value: '' },

        originIP: { id: 'originIP', name: '回源地址', value: '', arr:[] },

        otherOriginIP: { id: 'otherOriginIP', name: '其他回源地址', value: '' },

        originPort: { id: 'originPort', name: '回源端口', value: '' },

        changeReason: { id: 'changeReason', name: '域名配置变更原因', value: '' },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      backSourceAddress: [],
      props: { multiple: true },
      addressOptions: [
        {
          value: 'Platform-O',
          label: 'Platform-O',
          children: [{
            value: 'front',
            label: 'front',
            children: [{
              value: 'hk.front.pro.po-inner.com',
              label: 'hk.front.pro.po-inner.com'
            },{
              value: 'jp.front.pro.po-inner.com',
              label: 'jp.front.pro.po-inner.com'
            },{
              value: 'backup.front.pro.po-inner.com',
              label: 'backup.front.pro.po-inner.com'
            },]
          }, {
            value: 'core',
            label: 'core',
            children: [{
              value: 'f5.core.pro.po-inner.com',
              label: 'f5.core.pro.po-inner.com'
            },{
              value: 'isp01.core.pro.po-inner.com',
              label: 'isp01.core.pro.po-inner.com'
            },{
              value: 'isp02.core.pro.po-inner.com',
              label: 'isp02.core.pro.po-inner.com'
            },{
              value: 'isp03.core.pro.po-inner.com',
              label: 'isp03.core.pro.po-inner.com'
            },{
              value: 'isp04.core.pro.po-inner.com',
              label: 'isp04.core.pro.po-inner.com'
            },{
              value: 'isp05.core.pro.po-inner.com',
              label: 'isp05.core.pro.po-inner.com'
            },]
          }, {
            value: 'other',
            label: 'other',
            children: [{
              value: 'f5.other.pro.po-inner.com',
              label: 'f5.other.pro.po-inner.com'
            },{
              value: 'isp01.other.pro.po-inner.com',
              label: 'isp01.other.pro.po-inner.com'
            },{
              value: 'isp02.other.pro.po-inner.com',
              label: 'isp02.other.pro.po-inner.com'
            },{
              value: 'isp03.other.pro.po-inner.com',
              label: 'isp03.other.pro.po-inner.com'
            },{
              value: 'isp04.other.pro.po-inner.com',
              label: 'isp04.other.pro.po-inner.com'
            },{
              value: 'isp05.other.pro.po-inner.com',
              label: 'isp05.other.pro.po-inner.com'
            },]
          }, {
            value: 'callback',
            label: 'callback',
            children: [{
              value: 'f5.callback.pro.po-inner.com',
              label: 'f5.callback.pro.po-inner.com'
            },{
              value: 'isp01.callback.pro.po-inner.com',
              label: 'isp01.callback.pro.po-inner.com'
            },{
              value: 'isp02.callback.pro.po-inner.com',
              label: 'isp02.callback.pro.po-inner.com'
            },{
              value: 'isp03.callback.pro.po-inner.com',
              label: 'isp03.callback.pro.po-inner.com'
            },{
              value: 'isp04.callback.pro.po-inner.com',
              label: 'isp04.callback.pro.po-inner.com'
            },{
              value: 'isp05.callback.pro.po-inner.com',
              label: 'isp05.callback.pro.po-inner.com'
            },]
          },]
        },

        {
          value: 'Platform-A',
          label: 'Platform-A',
          children: [{
            value: 'front',
            label: 'front',
            children: [{
              value: 'hk.front.pro.pa-inner.com',
              label: 'hk.front.pro.pa-inner.com'
            },{
              value: 'jp.front.pro.pa-inner.com',
              label: 'jp.front.pro.pa-inner.com'
            },{
              value: 'backup.front.pro.pa-inner.com',
              label: 'backup.front.pro.pa-inner.com'
            },]
          }, {
            value: 'core',
            label: 'core',
            children: [{
              value: 'f5.core.pro.pa-inner.com',
              label: 'f5.core.pro.pa-inner.com'
            },{
              value: 'isp01.core.pro.pa-inner.com',
              label: 'isp01.core.pro.pa-inner.com'
            },{
              value: 'isp02.core.pro.pa-inner.com',
              label: 'isp02.core.pro.pa-inner.com'
            },{
              value: 'isp03.core.pro.pa-inner.com',
              label: 'isp03.core.pro.pa-inner.com'
            },]
          }, {
            value: 'callback',
            label: 'callback',
            children: [{
              value: 'f5.callback.pro.pa-inner.com',
              label: 'f5.callback.pro.pa-inner.com'
            },{
              value: 'isp01.callback.pro.pa-inner.com',
              label: 'isp01.callback.pro.pa-inner.com'
            },{
              value: 'isp02.callback.pro.pa-inner.com',
              label: 'isp02.callback.pro.pa-inner.com'
            },{
              value: 'isp03.callback.pro.pa-inner.com',
              label: 'isp03.callback.pro.pa-inner.com'
            },]
          }, {
            value: 'other',
            label: 'other',
            children: [{
              value: 'f5.other.pro.pa-inner.com',
              label: 'f5.other.pro.pa-inner.com'
            },{
              value: 'isp01.other.pro.pa-inner.com',
              label: 'isp01.other.pro.pa-inner.com'
            },{
              value: 'isp02.other.pro.pa-inner.com',
              label: 'isp02.other.pro.pa-inner.com'
            },{
              value: 'isp03.other.pro.pa-inner.com',
              label: 'isp03.other.pro.pa-inner.com'
            },]
          },]
        },

        {
          value: 'Platform-B',
          label: 'Platform-B',
          children: [{
            value: 'front',
            label: 'front',
            children: [{
              value: 'hk.front.pro.pb-inner.com',
              label: 'hk.front.pro.pb-inner.com'
            },{
              value: 'jp.front.pro.pb-inner.com',
              label: 'jp.front.pro.pb-inner.com'
            },{
              value: 'backup.front.pro.pb-inner.com',
              label: 'backup.front.pro.pb-inner.com'
            },]
          }, {
            value: 'api',
            label: 'api',
            children: [{
              value: 'f5.api.pro.pb-inner.com',
              label: 'f5.api.pro.pb-inner.com'
            },{
              value: 'isp01.api.pro.pb-inner.com',
              label: 'isp01.api.pro.pb-inner.com'
            },{
              value: 'isp02.api.pro.pb-inner.com',
              label: 'isp02.api.pro.pb-inner.com'
            },]
          }, {
            value: 'callback',
            label: 'callback',
            children: [{
              value: 'f5.callback.pro.pb-inner.com',
              label: 'f5.callback.pro.pb-inner.com'
            },{
              value: 'isp01.callback.pro.pb-inner.com',
              label: 'isp01.callback.pro.pb-inner.com'
            },{
              value: 'isp02.callback.pro.pb-inner.com',
              label: 'isp02.callback.pro.pb-inner.com'
            },]
          }, {
            value: 'other',
            label: 'other',
            children: [{
              value: 'f5.other.pro.pb-inner.com',
              label: 'f5.other.pro.pb-inner.com'
            },{
              value: 'isp01.other.pro.pb-inner.com',
              label: 'isp01.other.pro.pb-inner.com'
            },{
              value: 'isp02.other.pro.pb-inner.com',
              label: 'isp02.other.pro.pb-inner.com'
            },]
          },]
        },

        {
          value: 'Platform-C',
          label: 'Platform-C',
          children: [{
            value: 'front',
            label: 'front',
            children: [{
              value: 'hk.front.pro.pc-inner.com',
              label: 'hk.front.pro.pc-inner.com'
            },{
              value: 'jp.front.pro.pc-inner.com',
              label: 'jp.front.pro.pc-inner.com'
            },{
              value: 'backup.front.pro.pc-inner.com',
              label: 'backup.front.pro.pc-inner.com'
            },]
          }, {
            value: 'api',
            label: 'api',
            children: [{
              value: 'f5.api.pro.pc-inner.com',
              label: 'f5.api.pro.pc-inner.com'
            },{
              value: 'bgp01.api.pro.pc-inner.com',
              label: 'bgp01.api.pro.pc-inner.com'
            },{
              value: 'bgp02.api.pro.pc-inner.com',
              label: 'bgp02.api.pro.pc-inner.com'
            },]
          }, {
            value: 'callback',
            label: 'callback',
            children: [{
              value: 'f5.callback.pro.pc-inner.com',
              label: 'f5.callback.pro.pc-inner.com'
            },{
              value: 'bgp01.callback.pro.pc-inner.com',
              label: 'bgp01.callback.pro.pc-inner.com'
            },{
              value: 'bgp02.callback.pro.pc-inner.com',
              label: 'bgp02.callback.pro.pc-inner.com'
            },]
          }, {
            value: 'other',
            label: 'other',
            children: [{
              value: 'f5.other.pro.pc-inner.com',
              label: 'f5.other.pro.pc-inner.com'
            },{
              value: 'bgp01.other.pro.pc-inner.com',
              label: 'bgp01.other.pro.pc-inner.com'
            },{
              value: 'bgp02.other.pro.pc-inner.com',
              label: 'bgp02.other.pro.pc-inner.com'
            },]
          },]
        },

        {
          value: 'BW',
          label: 'BW',
          children: [{
            value: 'core',
            label: 'core',
            children: [{
              value: 'f5.core.pro.bw-inner.com',
              label: 'f5.core.pro.bw-inner.com'
            },{
              value: 'isp02.core.pro.bw-inner.com',
              label: 'isp02.core.pro.bw-inner.com'
            },{
              value: 'isp03.core.pro.bw-inner.com',
              label: 'isp03.core.pro.bw-inner.com'
            },{
              value: 'isp05.core.pro.bw-inner.com',
              label: 'isp05.core.pro.bw-inner.com'
            },{
              value: 'gcpslb.bwproxy1.com',
              label: 'gcpslb.bwproxy1.com'
            },]
          }, {
            value: 'front-public',
            label: 'front-public',
            children: [{
              value: 'hk.front-public.pro.bw-inner.com',
              label: 'hk.front-public.pro.bw-inner.com'
            },{
              value: 'jp.front-public.pro.bw-inner.com',
              label: 'jp.front-public.pro.bw-inner.com'
            },{
              value: 'backup.front-public.pro.bw-inner.com',
              label: 'backup.front-public.pro.bw-inner.com'
            },]
          }, {
            value: 'otherapp01、02',
            label: 'otherapp01、02',
            children: [{
              value: 'f5.other0102.pro.bw-inner.com',
              label: 'f5.other0102.pro.bw-inner.com'
            },{
              value: 'isp02.other0102.pro.bw-inner.com',
              label: 'isp02.other0102.pro.bw-inner.com'
            },{
              value: 'isp03.other0102.pro.bw-inner.com',
              label: 'isp03.other0102.pro.bw-inner.com'
            },{
              value: 'isp05.other0102.pro.bw-inner.com',
              label: 'isp05.other0102.pro.bw-inner.com'
            },]
          }, {
            value: 'otherapp03、04',
            label: 'otherapp03、04',
            children: [{
              value: 'f5.other0304.pro.bw-inner.com',
              label: 'f5.other0304.pro.bw-inner.com'
            },{
              value: 'isp02.other0304.pro.bw-inner.com',
              label: 'isp02.other0304.pro.bw-inner.com'
            },{
              value: 'isp03.other0304.pro.bw-inner.com',
              label: 'isp03.other0304.pro.bw-inner.com'
            },{
              value: 'isp05.other0304.pro.bw-inner.com',
              label: 'isp05.other0304.pro.bw-inner.com'
            },]
          }, {
            value: 'kfsys',
            label: 'kfsys',
            children: [{
              value: 'f5.kfsys.pro.bw-inner.com',
              label: 'f5.kfsys.pro.bw-inner.com'
            },{
              value: 'isp02.kfsys.pro.bw-inner.com',
              label: 'isp02.kfsys.pro.bw-inner.com'
            },{
              value: 'isp03.kfsys.pro.bw-inner.com',
              label: 'isp03.kfsys.pro.bw-inner.com'
            },{
              value: 'isp05.kfsys.pro.bw-inner.com',
              label: 'isp05.kfsys.pro.bw-inner.com'
            },]
          }, {
            value: 'tmap',
            label: 'tmap',
            children: [{
              value: 'f5.tmap.pro.bw-inner.com',
              label: 'f5.tmap.pro.bw-inner.com'
            },{
              value: 'isp02.tmap.pro.bw-inner.com',
              label: 'isp02.tmap.pro.bw-inner.com'
            },{
              value: 'isp03.tmap.pro.bw-inner.com',
              label: 'isp03.tmap.pro.bw-inner.com'
            },{
              value: 'isp05.tmap.pro.bw-inner.com',
              label: 'isp05.tmap.pro.bw-inner.com'
            },]
          },]
        },

        {
          value: 'pay',
          label: 'pay',
          children: [{
            value: 'cardtx',
            label: 'cardtx',
            children: [{
              value: 'f5.cardtx.pro.pay-inner.com',
              label: 'f5.cardtx.pro.pay-inner.com'
            },{
              value: 'isp01.cardtx.pro.pay-inner.com',
              label: 'isp01.cardtx.pro.pay-inner.com'
            },{
              value: 'isp02.cardtx.pro.pay-inner.com',
              label: 'isp02.cardtx.pro.pay-inner.com'
            },{
              value: 'isp03.cardtx.pro.pay-inner.com',
              label: 'isp03.cardtx.pro.pay-inner.com'
            },]
          }, {
            value: 'jiantx',
            label: 'jiantx',
            children: [{
              value: 'f5.jiantx.pro.pay-inner.com',
              label: 'f5.jiantx.pro.pay-inner.com'
            },{
              value: 'isp01.jiantx.pro.pay-inner.com',
              label: 'isp01.jiantx.pro.pay-inner.com'
            },{
              value: 'isp02.jiantx.pro.pay-inner.com',
              label: 'isp02.jiantx.pro.pay-inner.com'
            },{
              value: 'isp03.jiantx.pro.pay-inner.com',
              label: 'isp03.jiantx.pro.pay-inner.com'
            },{
              value: 'isp04.jiantx.pro.pay-inner.com',
              label: 'isp04.jiantx.pro.pay-inner.com'
            },]
          }, {
            value: 'jptx',
            label: 'jptx',
            children: [{
              value: 'f5.jptx.pro.pay-inner.com',
              label: 'f5.jptx.pro.pay-inner.com'
            },{
              value: 'isp01.jptx.pro.pay-inner.com',
              label: 'isp01.jptx.pro.pay-inner.com'
            },{
              value: 'isp02.jptx.pro.pay-inner.com',
              label: 'isp02.jptx.pro.pay-inner.com'
            },]
          }, {
            value: 'skttx',
            label: 'skttx',
            children: [{
              value: 'f5.skttx.pro.pay-inner.com',
              label: 'f5.skttx.pro.pay-inner.com'
            },{
              value: 'isp01.skttx.pro.pay-inner.com',
              label: 'isp01.skttx.pro.pay-inner.com'
            },{
              value: 'isp02.skttx.pro.pay-inner.com',
              label: 'isp02.skttx.pro.pay-inner.com'
            },{
              value: 'isp03.skttx.pro.pay-inner.com',
              label: 'isp03.skttx.pro.pay-inner.com'
            },]
          }, {
            value: 'qmzfv2',
            label: 'qmzfv2',
            children: [{
              value: 'f5.qmzfv2.pro.pay-inner.com',
              label: 'f5.qmzfv2.pro.pay-inner.com'
            },{
              value: 'isp01.qmzfv2.pro.pay-inner.com',
              label: 'isp01.qmzfv2.pro.pay-inner.com'
            },{
              value: 'isp02.qmzfv2.pro.pay-inner.com',
              label: 'isp02.qmzfv2.pro.pay-inner.com'
            },{
              value: 'isp03.qmzfv2.pro.pay-inner.com',
              label: 'isp03.qmzfv2.pro.pay-inner.com'
            },{
              value: 'isp04.qmzfv2.pro.pay-inner.com',
              label: 'isp04.qmzfv2.pro.pay-inner.com'
            },{
              value: 'isp05.qmzfv2.pro.pay-inner.com',
              label: 'isp05.qmzfv2.pro.pay-inner.com'
            },]
          },{
            value: 'qmzfv1',
            label: 'qmzfv1',
            children: [{
              value: 'f5.qmzfv1.pro.pay-inner.com',
              label: 'f5.qmzfv1.pro.pay-inner.com'
            },{
              value: 'isp01.qmzfv1.pro.pay-inner.com',
              label: 'isp01.qmzfv1.pro.pay-inner.com'
            },{
              value: 'isp02.qmzfv1.pro.pay-inner.com',
              label: 'isp02.qmzfv1.pro.pay-inner.com'
            },{
              value: 'isp03.qmzfv1.pro.pay-inner.com',
              label: 'isp03.qmzfv1.pro.pay-inner.com'
            },]
          },{
            value: 'payuat',
            label: 'payuat',
            children: [{
              value: 'f5.payuat.pro.pay-inner.com',
              label: 'f5.payuat.pro.pay-inner.com'
            },{
              value: 'isp03.payuat.pro.pay-inner.com',
              label: 'isp03.payuat.pro.pay-inner.com'
            },{
              value: 'isp05.payuat.pro.pay-inner.com',
              label: 'isp05.payuat.pro.pay-inner.com'
            },]
          },]
        },
        {
          value: 'bfw',
          label: 'bfw',
          children: [{
            value: 'miyou',
            label: 'miyou',
            children: [{
              value: '119.8.108.27',
              label: '119.8.108.27'
            }]
          }, {
            value: 'md',
            label: 'md',
            children: [{
              value: '159.138.49.235',
              label: '159.138.49.235'
            }]
          }, {
            value: 'papa',
            label: 'papa',
            children: [{
              value: '119.8.123.75',
              label: '119.8.123.75'
            }]
          }, {
            value: 'douqiu',
            label: 'douqiu',
            children: [{
              value: '119.8.62.34',
              label: '119.8.62.34'
            }]
          }, {
            value: 'dj',
            label: 'dj',
            children: [{
              value: '119.8.46.39',
              label: '119.8.46.39'
            }]
          },{
            value: 'wq',
            label: 'wq',
            children: [{
              value: '119.8.117.99',
              label: '119.8.117.99'
            }]
          }]
        },
      ]
    }
  },
  created() {
    this.getDomainProject();
    this.getBackSourceAddress();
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
            if (that.form[key].disabled == true ||
              that.form[key].disabled == false) {
              that.form[key].disabled = item.disabled;
            }
            if (that.form[key].other ||
              that.form[key].other == '') {
              that.form[key].other = item.other;
            }
            that.form[key].value = item.value;
          }
        }
      });
    },

    /** 选择域名归属 */
    handleSelectProject() {
      this.form.projectType.value = '';
    },

    /** 输入其他域名用途 */
    handeleSelectOther(obj) {
      if (obj.value == '其他') {
        obj.disabled = false;
      } else {
        obj.other = '';
        obj.disabled = true;
      }
    },

    /** 获取CDN */
    getDomainProject() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/cdn_vendors/?all=1',
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.CDNFactoryOptions = res_obj.data;
      })
    },

    /** 获取回源地址 */
    getBackSourceAddress() {
      let that = this;
      // that.$get(that.baseURL + that.site.safeAreaList, {
      that.$get(that.baseURL + that.site.basicConfigCode, {
        code: 'domainBackSourceAddress'
      }).then((res) => {
         if(res&&res.code==0){
        let obj = []
        res.object.forEach((elem, number) => {
          obj.push({
            value: elem.baseName,
            label: elem.baseName,
            children: []
          })
          elem.children.forEach((item, index) => {
            obj[number].children.push ({
              value: item.baseName,
              label: item.baseName,
              children: []
            })
            item.children.forEach(child => {
              obj[number].children[index].children.push({
                value: child.baseName,
                label: child.baseName
              })
            });
          });
        })
        this.backSourceAddress = obj;

       }
      })
    },

    /** 多选回源地址 */
    handleOriginIPArr(value) {
      let item_value = [];
      value.forEach(elem => {
        item_value.push(elem[2])
      });
      this.form.originIP.value = item_value.join('\n');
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
      if (!that.form.domainType.value) {
        that.$message.warning('请选择' + that.form.domainType.name);
        return;
      }
      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }
      if (!that.form.domainKey.value) {
        that.$message.warning('域名列表内的内容符合FQDN标准、禁止输入中文,一条域名对应一行。');
        return;
      }

      that.form.CDNFactory.value = that.form.CDNFactory.arr.join("、");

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
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
</style>