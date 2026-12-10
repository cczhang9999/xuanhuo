<template>
  <!-- 服务器上线流程 -->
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
          <el-button type="primary" size="small" icon="el-icon-download" @click="handleDownloadTemplate">下载模板</el-button>

          <div class="upload-button">
            <el-tooltip effect="dark" content="批量导入前，请先下载模板，按照模板内的格式填写，再上传该文件。" placement="top">
            <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
              :http-request="uploadFile" :multiple="false" :limit="1" :show-file-list="false" ref="upload"
              :on-change="handleUploadChang">
              <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading">
                {{uploadText}}
              </el-button>
            </el-upload>
            </el-tooltip>
          </div>

            <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" :disabled="btnStatus" @click="handleAddGroup">手动添加</el-button>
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
              <td class="td"><span class="tag">*</span>流程标题</td>
              <td colspan="3">
                <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                </el-input>
              </td>
            </tr>

            <!-- <tr>
              <td class="td"><span class="tag">*</span>{{form.applyTime.name}}</td>
              <td colspan="3">
                <el-date-picker type="datetime" class="select-width" v-model="form.applyTime.value"
                  :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.applyTime.name"
                  align="left" :clearable="false" :editable="false" @change="handleDate(form.applyTime.value)">
                </el-date-picker>
              </td>
            </tr> -->

            <!-- <tr>
              <td class="td">{{form.use.name}}</td>
              <td colspan="3">
                <el-input type="textarea" autosize :placeholder="'请输入' + form.use.name" v-model="form.use.value">
                </el-input>
              </td>
            </tr> -->

            <tr>
              <td class="td"><span class="tag">*</span>{{form.userName.name}}</td>
              <td>
                <el-input size="small" :placeholder="'请输入' + form.userName.name" v-model="form.userName.value" disabled>
                </el-input>
              </td>

              <td class="td"><span class="tag">*</span>{{form.department.name}}</td>
              <td>
                <el-select v-model="form.department.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.department.name">
                  <el-option v-for="item in departmentOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.project.name">
                  <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.ambience.name}}</td>
              <td>
                <el-select v-model="form.ambience.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.ambience.name">
                  <el-option v-for="item in ambienceOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.proxySwitch.name}}</td>
              <td>
                <el-switch v-model="form.proxySwitch.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.demandSide.name}}</td>
              <td>
                <el-input :placeholder="'请输入' + form.demandSide.name" v-model="form.demandSide.value" :disabled="!form.proxySwitch.value" size="small" suffix-icon="el-icon-edit">
                </el-input>
              </td>
            </tr>
            <tr v-if="form.project.value==='ZF'">
              <td class="td"><span class="tag">*</span>{{form.domainTagBelong.name}}</td>
              <td colspan="3">
                <el-select :clearable="true" @clear="clear" v-model="form.domainTagBelong.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.domainTagBelong.name">
                  <el-option v-for="item in domainTagBelongOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>
            <tr>
              <td class="td"><span class="tag">*</span>{{form.business.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="请说明业务用途，如网络VPN、风控、TX-ZF..."
                  v-model="form.business.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.correlationApp.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.correlationApp.name"
                  v-model="form.correlationApp.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.isdirect.name}}</td>
              <td>
                <!-- <el-select v-model="form.appConsumeType.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.appConsumeType.name" disabled>
                  <el-option v-for="item in appConsumeTypeOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select> -->
                <el-switch v-model="form.isdirect.value" active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.isSupplyHealthCheckInterface.name}}</td>
              <td>
                <el-switch v-model="form.isSupplyHealthCheckInterface.value" active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.isApplyDomain.name}}</td>
              <td>
                <el-switch v-model="form.isApplyDomain.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.isNeedCertification.name}}</td>
              <td>
                <el-switch v-model="form.isNeedCertification.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.isSupportClusterDeploy.name}}</td>
              <td>
                <el-switch v-model="form.isSupportClusterDeploy.value"
                  active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.isTheSameConfAtCluster.name}}</td>
              <td>
                <el-switch v-model="form.isTheSameConfAtCluster.value"
                  active-text="是" inactive-text="否">
                </el-switch>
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

        <el-col :span="12">
        <div class="table-main-right" v-if="group.length > 0">
        <!-- 手动添加 -->
        <div v-if="!btnStatus" class="parent">
          <table class="table child tr-bg relative" v-for="(gEle, index) of group" :key="index">
            <tbody>
              <tr v-for="(info, key) of gEle" :key="key">
                <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                <td>

                  <div v-if="info.id == 'disk'">
                    <div v-for="(disk, num) of info.disk" :key="num" class="disk-item flex">
                      <div class="disk-item-input">
                        <el-input placeholder="请输入磁盘大小" size="small" v-model="disk.number"
                          oninput="value=value.replace(/[^\d]/g,'')" class="input-with-select">
                          <el-select v-model="disk.type" slot="prepend" placeholder="请选择" class="input-with-1">
                            <el-option label="HDD" value="HDD"></el-option>
                            <el-option label="SSD" value="SSD"></el-option>
                          </el-select>
                          <el-select v-model="disk.size" slot="append" placeholder="请选择" class="input-with-2">
                            <el-option label="G" value="G"></el-option>
                            <el-option label="T" value="T"></el-option>
                          </el-select>
                        </el-input>
                      </div>
                      <div class="disk-item-button">
                        <el-tooltip effect="dark" content="添加一个硬盘" placement="top">
                          <el-button v-if="disk.add" type="primary" size="mini" icon="el-icon-circle-plus-outline"
                            @click="handleAddDisk(index)" circle>
                          </el-button>
                        </el-tooltip>

                        <el-tooltip effect="dark" content="删除一个硬盘" placement="top">
                          <el-button v-if="disk.delete" type="danger" size="mini" icon="el-icon-delete"
                            @click="handleDeleteDisk(index, num)" circle></el-button>
                        </el-tooltip>
                      </div>
                    </div>
                  </div>

                  <el-tooltip v-else-if="info.id == 'plateform'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                    placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in plateformOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'area'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                    placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'system'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                    placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in systemOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <div v-else-if="info.id == 'CPU'">
                    <el-input :placeholder="info.placeholder" v-model="info.value" size="small"
                      oninput="value=value.replace(/[^\d]/g,'')">
                      <template slot="append">核</template>
                    </el-input>
                  </div>

                  <el-input v-else-if="info.id == 'ram'"
                    :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value"
                    size="small" oninput="value=value.replace(/[^\d]/g,'')">
                    <template slot="append">GB</template>
                  </el-input>

                  <el-input v-else-if="info.id == 'number'"
                    :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value"
                    size="small" oninput="value=value.replace(/[^\d]/g,'')">
                    <template slot="append">台</template>
                  </el-input>

                  <template v-if="info.id == 'useTime'"><!-- add 2024-08-14 -->
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name">
                      <el-option v-for="item in useTimeOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </template>
                  <el-input v-else :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name"
                    v-model="info.value" size="small" suffix-icon="el-icon-edit">
                  </el-input>

                </td>
              </tr>
              <el-tooltip effect="dark" content="删除此项" placement="top">
                <div class="delete-icon" @click="handleDeleItem(index)">
                  <i class="el-icon-circle-close"></i>
                </div>
              </el-tooltip>
            </tbody>
          </table>
        </div>

        <!-- 批量导入 -->
        <div v-if="btnStatus" class="parent">
          <table class="table child tr-bg relative" v-for="(gEle, index) of group" :key="index">
            <tbody>
              <tr v-for="(info, key) of gEle" :key="key">
                <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                <td>

                  <el-tooltip v-if="info.id == 'plateform'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                    placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in plateformOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'area'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                    placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'system'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                    placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in systemOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <div v-else-if="info.id == 'CPU'">
                    <el-input :placeholder="info.placeholder" v-model="info.value" size="small"
                      oninput="value=value.replace(/[^\d]/g,'')">
                      <template slot="append">核</template>
                    </el-input>
                  </div>

                  <el-input v-else-if="info.id == 'ram'"
                    :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value"
                    size="small" oninput="value=value.replace(/[^\d]/g,'')">
                    <template slot="append">GB</template>
                  </el-input>

                  <div v-else-if="info.id == 'disk'">
                    <el-input placeholder="请输入磁盘大小" v-model="info.value" size="small" suffix-icon="el-icon-edit"
                      oninput="value=value.replace(/[^A-Z0-9,/]/g,'')">
                    </el-input>
                  </div>

                  <el-input v-else-if="info.id == 'number'"
                    :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value"
                    size="small" oninput="value=value.replace(/[^\d]/g,'')">
                    <template slot="append">台</template>
                  </el-input>
                  <template v-if="info.id == 'useTime'"><!-- add 2024-08-14 -->
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name">
                      <el-option v-for="item in useTimeOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </template>

                  <el-input v-else :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name"
                    v-model="info.value" size="small" suffix-icon="el-icon-edit">
                  </el-input>

                </td>
              </tr>
              <el-tooltip effect="dark" content="删除此项" placement="top">
                <div class="delete-icon" @click="handleDeleItem(index)">
                  <i class="el-icon-circle-close"></i>
                </div>
              </el-tooltip>
            </tbody>
          </table>
        </div>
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
      uploadText: '批量导入',
      uploadIcon: 'el-icon-upload2',
      uploadLoading: false,
      domainTagBelongOptions: [
        {
          value: 'ZF',
          label: 'ZF'
        }, {
          value: 'DC',
          label: 'DC'
        }, {
          value: 'BIB',
          label: 'BIB'
        }, {
          value: 'CW',
          label: 'CW'
        },
      ],
      projectOptions: [
        // {
        //   value: 'OUB',
        //   label: 'OUB'
        // }, {
        //   value: 'BW',
        //   label: 'BW'
        // }, {
        //   value: 'ZF',
        //   label: 'ZF'
        // }, {
        //   value: 'HOUTU',
        //   label: 'HOUTU'
        // }, {
        //   value: 'MIYOU',
        //   label: 'MIYOU'
        // }, {
        //   value: 'MIDOU',
        //   label: 'MIDOU'
        // }, {
        //   value: 'DOUQIU',
        //   label: 'DOUQIU'
        // }, {
        //   value: 'DJ',
        //   label: 'DJ'
        // }, {
        //   value: 'WANQD',
        //   label: 'WANQD'
        // }, {
        //   value: '中台',
        //   label: '中台'
        // }, {
        //   value: 'PAPA',
        //   label: 'PAPA'
        // }, {
        //   value: 'AICAO',
        //   label: 'AICAO'
        // }, {
        //   value: 'BMH',
        //   label: 'BMH'
        // }
      ],
      ambienceOptions: [
        {
          value: '测试',
          label: '测试'
        }, {
          value: '预发',
          label: '预发'
        }, {
          value: '生产',
          label: '生产'
        }, {
          value: '公共',
          label: '公共'
        }
      ],
      appConsumeTypeOptions: [
        {
          value: 'CPU',
          label: 'CPU'
        }, {
          value: '内存',
          label: '内存'
        }, {
          value: '磁盘IO',
          label: '磁盘IO'
        }, {
          value: '网络带宽',
          label: '网络带宽'
        }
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
        }
      ],
      systemOptions: [
        {
          value: 'CentOS 8.0',
          label: 'CentOS 8.0'
        }, {
          value: 'CentOS 7.8',
          label: 'CentOS 7.8'
        }, {
          value: 'CentOS 7.9',
          label: 'CentOS 7.9'
        },  {
          value: 'CentOS 7.7',
          label: 'CentOS 7.7'
        }, {
          value: 'CentOS 7.6',
          label: 'CentOS 7.6'
        }, {
          value: 'CentOS 7.5',
          label: 'CentOS 7.5'
        }, {
          value: 'CentOS 7.4',
          label: 'CentOS 7.4'
        }, {
          value: 'Windows Server 2019',
          label: 'Windows Server 2019'
        }, {
          value: 'Windows Server 2016',
          label: 'Windows Server 2016'
        }, {
          value: 'Windows Server 2012',
          label: 'Windows Server 2012'
        }, {
          value: 'Ubuntu 18.04',
          label: 'Ubuntu 18.04'
        }, {
          value: 'Ubuntu 16.04',
          label: 'Ubuntu 16.04'
        },
      ],
      title: '',
      disabled: false,
      form: {
        content: { id: 'content', name: '机器配置', value: '', children: [] },

        domainTagBelong: {id:"domainTagBelong",name:"ZF子分组",value:''},

        applyTime: { id: 'applyTime', name: '申请时间', value: '' },

        userName: { id: 'userName', name: '申请人', value: this.getUserName() },

        department: { id: 'department', name: '所在部门', value: '' },

        project: { id: 'project', name: '所属项目', value: '' },

        ambience: { id: 'ambience', name: '部署环境', value: '' },
        
        proxySwitch: {id: 'proxySwitch', name: '代人申请', value: false},

        demandSide: {id: 'demandSide', name: '需求方', value: ''},

        business: { id: 'business', name: '所属业务', value: '' },

        correlationApp: { id: 'correlationApp', name: '关联应用', value: '' },

        // appConsumeType: { id: 'appConsumeType', name: '资源类型', value: '' },

        isdirect: { id: 'isdirect', name: '应用部署', value: false },

        isSupplyHealthCheckInterface: { id: 'isSupplyHealthCheckInterface', name: '检测接口', value: false },

        isApplyDomain: { id: 'isApplyDomain', name: '申请域名', value: false },

        isNeedCertification: { id: 'isNeedCertification', name: '配置证书', value: false },

        isSupportClusterDeploy: { id: 'isSupportClusterDeploy', name: '集群部署', value: false },

        isTheSameConfAtCluster: { id: 'isTheSameConfAtCluster', name: '配置一致', value: false },

        sourceRemark: { id: 'sourceRemark', name: '其他需求', value: '' }
      },
      group: [],
      plateformOptions: [
        {
          value: '台湾机房',
          label: '台湾机房'
        }, {
          value: '日本机房',
          label: '日本机房'
        }, { // add 2024-04-08
          value: '香港机房',
          label: '香港机房'
        }, {
          value: '小院机房',
          label: '小院机房'
        }, {
          value: '阿里云',
          label: '阿里云'
        }, {
          value: '谷歌云',
          label: '谷歌云'
        }, {
          value: '微软云',
          label: '微软云'
        }, {
          value: '华为云',
          label: '华为云'
        }, {
          value: '腾讯云',
          label: '腾讯云'
        }, {
          value: '亚马逊云',
          label: '亚马逊云'
        }, { // add 2023-03-02
          value: '其他',
          label: '其他'
        }
      ],
      useTimeOptions: [{ // add 2024-08-14
          value: '一周',
          label: '一周'
        }, {
          value: '一个月',
          label: '一个月'
        }, {
          value: '三个月',
          label: '三个月'
        }, {
          value: '六个月',
          label: '六个月'
        }, {
          value: '一年',
          label: '一年'
        }, {
          value: '永久',
          label: '永久'
      },],
      areaOptions: [
        {
          value: '香港',
          label: '香港'
        }, {
          value: '台湾',
          label: '台湾'
        }, {
          value: '深圳',
          label: '深圳'
        }, {
          value: '日本',
          label: '日本'
        }, {
          value: '新加坡',
          label: '新加坡'
        }, {
          value: '菲律宾',
          label: '菲律宾'
        },
      ],
      activeNames: ['1', '2'],
      btnStatus: false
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
    clear(){
      this.form.domainTagBelong.value=''
    },
    /**
     * 得到配置相关数据
     * 2022-05-18
     */
    initConfData() {
      this.$getConfCode('serverOnlineProcess', this, 'projectOptions');
    }, // initConfData
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {

        if (item.children && item.children.length != 0) {
          item.children.forEach(function (elem, index) {
            if (elem[4].disk) {
              that.btnStatus = false;
            } else {
              that.btnStatus = true;
            }
          });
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

    /** 获取账号名称 */
    getUserName() {
      let userData = JSON.parse(sessionStorage.getItem('user'));
      return userData.user.name;
    },

    /** 添加配置项 */
    handleAddGroup() {
      this.btnStatus = false;
      let item = [
        { id: 'host', name: '主机名/用途', value: '' },
        { id: 'ipClaim', name: 'IP要求', value: '', placeholder: '请具体说明' },
        { id: 'CPU', name: 'CPU', value: '', placeholder: '请输入核心数', tag: true },
        { id: 'ram', name: '内存', value: '', placeholder: '请输入内存大小', tag: true },
        { id: 'disk', name: '磁盘', value: '', disk: [{ number: '', size: 'G', type: 'HDD', add: true, delete: false }], tag: true },
        { id: 'plateform', name: '平台', value: '阿里云', tag: true },
        { id: 'number', name: '台数', value: '', tag: true },
        { id: 'area', name: '所在地区', value: '香港' },
        { id: 'system', name: '操作系统', value: 'CentOS 7.9' },
        { id: 'load', name: '负载均衡器', value: '', placeholder: '请输入监听端口' },
        { id: 'useTime', name: '使用时间', value: '一个月' }, // add 2024-08-14
        { id: 'other', name: '备注', value: '' }
      ];
      this.group.push(item);
    },

    /**删除配置项 */
    handleDeleItem(index) {
      this.group.splice(index, 1);
      // 恢复手动添加按钮使用
      if (this.group.length == 0) {
        this.btnStatus = false;
      }
    },

    /** 添加硬盘 */
    handleAddDisk(index) {
      let data = { number: '', size: 'G', type: 'HDD', add: false, delete: true };
      this.group[index][4].disk.push(data);
    },

    /** 删除硬盘 */
    handleDeleteDisk(index, num) {
      this.group[index][4].disk.splice(num, 1);
    },

    /** 下载模板 */
    handleDownloadTemplate() {
      import('@/vendor/Export2Excel').then(excel => {
        const tHeader = ['主机名/用途', 'IP要求', 'CPU', '内存', '磁盘', '平台', '台数', '所在地区', '操作系统', '负载均衡器', '使用时间', '备注']
        const data = [
          ['zhuji', '192.1.1.1', '6', '8', '512G/HDD,1T/HDD,512G/SSD', '阿里云', '2', '香港', 'Centos7.6', '8080', '一个月', '']
        ]
        excel.export_json_to_excel({
          header: tHeader,
          data,
          filename: '服务器上线列表',
          autoWidth: true,
          bookType: 'xlsx'
        })
      })
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      that.form.content.children = that.group;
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
      if (!that.form.department.value) {
        that.$message.warning('请选择' + that.form.department.name);
        return;
      }
      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }
      if (!that.form.business.value) {
        that.$message.warning('请说明业务用途，如网络VPN、风控、TX-ZF...');
        return;
      }
      if (!that.form.ambience.value) {
        return that.$message.warning('请选择' + that.form.ambience.name);
      }
      if (that.form.project.value!=='ZF') {
        delete this.form.domainTagBelong
      }else{
        if(!this.form.domainTagBelong.value){
          return that.$message.warning('请选择' + that.form.domainTagBelong.name);
        }
      }

      // 处理机器配置字段
      if (!this.btnStatus) {
        that.group.map(function (item, index) {
          // for (let i = 0; i < item.length; i++) {
          //   item[2].value = item[2].value + '核';
          //   item[3].value = item[3].value + 'GB';
          // }
          item.map(obj => {
            if (obj.id == 'disk') {
              obj.value = [];
              for (let i = 0; i < obj.disk.length; i++) {
                if (obj.disk[i].number != '') {
                  obj.value.push(obj.disk[i].number + obj.disk[i].size + '/' + obj.disk[i].type);
                }
              }
              obj.value = obj.value.join('\n');
            }
          });
        });
      }

      let valve = true;
      if (that.group.length != 0) {
        // that.group.map(function (item, index) {
        for (let index = 0; index < that.group.length; index++) {
          let item = that.group[index];
          // for (let i = 0; i < item.length; i++) {
            // if (item[0].value == '') {
            //   setTimeout(() => {
            //     that.$message.warning('第' + (index + 1) + '列（用途）未填写');
            //   }, 500);
            //   valve = false;
            //   return;
            // }

            if (item[2].value == '') {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（CPU）未填写');
              // }, 500);
              valve = false;
              break;
            } else if (/.*[^\d]+.*/.test(item[2].value)) {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（CPU）只允许输入数字');
              // }, 500);
              valve = false;
              break;
            }

            if (item[3].value == '') {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（内存）未填写');
              // }, 500);
              valve = false;
              break;
            } else if (/.*[^\d]+.*/.test(item[3].value)) {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（内存）只允许输入数字');
              // }, 500);
              valve = false;
              break;
            }

            if (item[4].value == '') {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（磁盘）未填写');
              // }, 500);
              valve = false;
              break;
            }

            if (item[5].value == '') {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（平台）未选择');
              // }, 500);
              valve = false;
              break;
            }

            if (item[6].value == '') {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（台数）未填写');
              // }, 500);
              valve = false;
              break;
            } else if (/.*[^\d]+.*/.test(item[6].value)) {
              // setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（台数）只允许输入数字');
              // }, 500);
              valve = false;
              break;
            }
          // }
        }
        // })
      }

      if (!valve) return;

      that.form.content.children = that.group;

      that.form.applyTime.value = parseTime(new Date(), '{y}-{m}-{d} {h}:{i}:{s}');

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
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

    /** 单文件自动上传 */
    handleUpload() {
      let self = this;
      self.btnStatus = true;
      self.uploadLoading = true;
      self.uploadText = '导入中...';
      self.uploadIcon = 'el-icon-loading';
      self.fileData = new FormData();
      self.$refs.upload.submit();
      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      self.$postUpload(self.baseURL + self.site.machineOnline, self.fileData, config).then((res) => {
        self.uploadText = '批量导入';
        self.uploadIcon = 'el-icon-upload2';
        self.uploadLoading = false;
        self.$refs['upload'].clearFiles();
        if (res.code == 0) {
          self.$message.success("导入成功");
          self.processingData(res.object);
        } else {
          self.btnStatus = false;
          self.$message.error(res.msg);
        }
      }).catch((e)=>{
        self.$message.error('数据交互出现问题，请重试或调整文件后再试');
        self.uploadText = '批量导入';
        self.uploadIcon = 'el-icon-upload2';
        self.uploadLoading = false;
        self.btnStatus = false;
        self.$refs['upload'].clearFiles();
      });
    },
    processingData(data) {
      this.group = [];
      data.forEach(item => {
        item.host = item.host ? item.host.trim() : '';
        item.ipClaim = item.ipClaim ? item.ipClaim.trim() : '';
        item.plateform = item.plateform ? item.plateform.trim() : '';
        item.area = item.area ? item.area.trim() : '';
        item.system = item.system ? item.system.trim() : '';
        item.useTime = item.useTime ? item.useTime.trim() : '一个月'; // add 2024-08-14
        item.other = item.other ? item.other.trim() : '';
        this.group.push([
          { id: 'host', name: '主机名/用途', value: item.host},
          { id: 'ipClaim', name: 'IP要求', value: item.ipClaim, placeholder: '请具体说明' },
          { id: 'CPU', name: 'CPU', value: item.CPU, placeholder: '请输入核心数', tag: true },
          { id: 'ram', name: '内存', value: item.ram, placeholder: '请输入内存大小', tag: true },
          { id: 'disk', name: '磁盘', value: item.disk, tag: true },
          { id: 'plateform', name: '平台', value: item.plateform, tag: true },
          { id: 'number', name: '台数', value: item.number, tag: true },
          { id: 'area', name: '所在地区', value: item.area },
          { id: 'system', name: '操作系统', value: item.system },
          { id: 'load', name: '负载均衡器', value: item.load, placeholder: '请输入监听端口' },
          { id: 'useTime', name: '使用时间', value: item.useTime }, // add 2024-08-14
          { id: 'other', name: '备注', value: item.other }
        ])
      });
      this.$refs['upload'].clearFiles();
    },
    uploadFile(file) {
      this.fileData.append('file', file.file);
    },
    handleUploadChang(file) {
      this.handleUpload();
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.disk-item {
  &-input {
    flex: 2;
    margin-right: 5px;
  }
  &-button {
    line-height: 32px;
  }
}
.disk-item + .disk-item {
  margin-top: 5px;
}
</style>