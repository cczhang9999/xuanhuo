<template>
  <!-- 服务器上线流程 -->
  <div class="drawer-body">

    <div class="button-header">
      <el-row :gutter="10">
         <el-col :span="12">
            <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled" @click="release">发 布</el-button>

            <!-- <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
            </el-button> -->
         </el-col>
        <el-col :span="12">
          <div class="button-header-right">

            <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" :disabled="btnStatus" @click="readyAddGroup">手动添加</el-button>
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

              <td class="td">{{form.ambience.name}}</td>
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
        <div class="table-main-right" v-if="groups.length > 0">
        <!-- 手动添加 -->
        <div v-if="!btnStatus" class="parent">
          <div v-for="(group, index) of groups" class="child" :key="index">
          <table class="table tr-bg relative">
            <!-- {{group}} -->
            <tbody>
              <!-- TODO: 手动添加部分 -->
              <template v-for="(info, key) of group.gparams">
                <tr :key="'it_' + key"><!--  -->
                  <!-- 单个分组开始 -->
                  <td class="td">
                    <span v-if="info.tag" class="tag">*</span>
                    <span v-else-if="subValids[group.gconf.supplier] && subValids[group.gconf.supplier].indexOf && subValids[group.gconf.supplier].indexOf(info.id) !== -1" class="tag">*</span>
                    {{info.name}}
                  </td>
                  <td>
                    <template><!-- 机房、物理服务器: 云服务部分 -->
                      <!-- account_id: '', // 帐户 -->
                      <!-- region_id: '', // 区域 -->
                      <!-- zone_id: '', // 可用区 -->
                      <!-- image: '', // 镜像 -->
                      <!-- subscription_id: "", // 订阅 -->
                      <!-- resource_group_name: '', // 资源组 -->
                      <template v-if="info.id === 'account_id'"><!-- FIXME: 帐户 -->
                        <el-select v-model="group.gconf.account_id" placeholder="请选择账户" @change="changeCloudAccount(group)" filterable clearable>
                          <el-option v-for="item in group.gdata.accounts" :label="item.username" :value="item.id" :key="item.id"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'region_id'"><!-- FIXME: 区域 -->
                        <el-select v-model="group.gconf.region_id" placeholder="请选择区域" @change="changeCloudSelect(group)" filterable clearable>
                          <el-option v-for="item in group.gdata.regions" :label="item.zh_name ? (item.zh_name + '(' + item.name + ')') : item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'zone_id'"><!-- FIXME: 可用区 -->
                        <el-select v-model="group.gconf.zone_id" placeholder="请选择可用区" filterable clearable>
                          <el-option v-for="item in group.gdata.zones" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'image'"><!-- FIXME: 镜像 -->
                        <el-select v-model="group.gconf.image" placeholder="请选择镜像" filterable clearable>
                          <el-option v-for="item in group.gdata.images" :label="item.name" :value="item.uuid" :key="item.id"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'subscription_id'"><!-- FIXME: 订阅 -->
                        <el-select v-model="group.gconf.subscription_id" placeholder="请选择订阅" @change="changeCloudSelect(group)" filterable clearable>
                          <el-option v-for="item in group.gdata.subscriptions" :label="item.name" :value="item.id" :key="item.id">
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'resource_group_name'"><!-- FIXME: 资源组 -->
                        <el-select v-model="group.gconf.resource_group_name" placeholder="选择资源组" filterable clearable>
                          <el-option v-for="item in group.gdata.resources" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'plateform'"><!-- FIXME: 平台 -->
                        <el-input v-model="info.value" size="small" disabled></el-input>
                      </template>
                      <!-- remark										备注 -->
                      <!-- period										购买时长（阿里云） -->
                      <!-- auto_renew								自动续费（阿里云） -->
                      <!-- name											主机名 -->
                      <!-- root_volume_type					os磁盘类型 -->
                      <!-- root_volume_size					os磁盘大小 -->
                      <!-- ebs_volume_type						一般磁盘类型 -->
                      <!-- ebs_volume_size						一般磁盘大小 -->
                      <!-- start_index								后缀起始值 -->
                      <!-- instance_type							实例类型 -->
                      <!-- public_ip									公有ip -->
                      <!-- vpc_id										vpc -->
                      <!-- subnet_id									子网 -->
                      <!-- security_group						安全组 -->
                      <!-- backend_address_pool_id		后端LB池 -->
                      <!-- num												创建数量（1~300） -->
                      <template v-else-if="info.id === 'remark'"><!-- FIXME: 备注 -->
                        <el-input type="textarea" v-model="info.value" :rows="2" placeholder="请输入备注内容"></el-input>
                      </template>
                      <template v-else-if="info.id === 'period'"><!-- FIXME: 购买时长（阿里云） -->
                        <el-input-number v-model="info.value" :min="1" :max="24"></el-input-number>
                      </template>
                      <template v-else-if="info.id === 'auto_renew'"><!-- FIXME: 自动续费（阿里云） -->
                        <el-radio-group v-model="info.value">
                          <el-radio label="是" border>是</el-radio>
                        </el-radio-group>
                      </template>
                      <template v-else-if="info.id === 'name'"><!-- FIXME: 主机名 -->
                        <el-input v-model="info.value" placeholder="请输入主机名"></el-input>
                      </template>
                      <template v-else-if="info.id === 'root_volume_type'"><!-- FIXME: os磁盘类型 -->
                        <el-select v-model="info.value" placeholder="请选择os磁盘类型" filterable clearable>
                          <el-option v-for="item in group.gdata.volumes" :label="item.name" :value="item.id" :key="item.id"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'root_volume_size'"><!-- FIXME: os磁盘大小 -->
                        <el-input-number v-model="info.value" placeholder="请输入os磁盘大小" :min="50" :max="200" :step="10" step-strictly></el-input-number>
                      </template>
                      <template v-else-if="info.id === 'ebs_volume_type'"><!-- FIXME: 一般磁盘类型 -->
                        <el-select v-model="info.value" placeholder="请选择磁盘类型" filterable clearable>
                          <el-option v-for="item in group.gdata.volumes" :label="item.name" :value="item.id" :key="item.id">
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'ebs_volume_size'"><!-- FIXME: 一般磁盘大小 -->
                        <el-input-number v-model="info.value" placeholder="请输入磁盘大小"></el-input-number>
                      </template>
                      <template v-else-if="info.id === 'start_index'"><!-- FIXME: 后缀起始值 -->
                        <el-select v-model="info.value" placeholder="请选择后缀起始值" clearable allow-create>
                          <el-option label="1" value="1"></el-option>
                          <el-option label="01" value="01"></el-option>
                          <el-option label="001" value="001"></el-option>
                          <el-option label="0001" value="0001"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'instance_type'"><!-- FIXME: 实例类型 -->
                        <el-select v-model="info.value" placeholder="请选择实例类型" @visible-change="showCloudSelect(group, 'instance')" filterable clearable>
                          <el-option v-for="item in group.gdata.instances"
                            :label="item.name" :value="item.uuid" :key="item.uuid">
                            <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                            <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'public_ip'"><!-- FIXME: 公有ip -->
                        <el-select v-model="info.value" placeholder="请选择公有ip">
                          <el-option label="是" value="是"></el-option>
                          <el-option label="否" value="否"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'vpc_id'"><!-- FIXME: vpc -->
                        <!-- 可能存在变更后的动态其他数据变化 -->
                        <el-select v-model="info.value" placeholder="请首先选择vpc" @visible-change="showCloudSelect(group, 'vpc')" filterable clearable>
                          <el-option v-for="item in group.gdata.vpcs" :key="item.uuid" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid">
                            <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                            <span style="float: right; color: #999; font-size: 13px">    (  uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'subnet_id'"><!-- FIXME: 子网 -->
                        <el-select v-model="info.value" placeholder="请选择子网" @visible-change="showCloudSelect(group, 'subnet')" filterable clearable>
                          <el-option v-for="item in group.gdata.subnets" :label="item.name" :value="item.uuid" :key="item.uuid">
                            <span style="float: left">
                              {{item.name === '' || item.name === '-' ? item.uuid : item.name}}
                            </span>
                            <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'security_group'"><!-- FIXME: 安全组 -->
                        <el-select v-model="info.value" placeholder="请选择安全组" @visible-change="showCloudSelect(group, 'security')" filterable clearable>
                          <el-option v-for="item in group.gdata.securitys" :label="item.name" :value="item.uuid" :key="item.uuid">
                            <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                            <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'backend_address_pool_id'"><!-- FIXME: 后端LB池 -->
                        <el-select v-model="info.value" placeholder="请选择后端LB池" @visible-change="showCloudSelect(group, 'backend')" filterable clearable>
                          <el-option v-for="item in group.gdata.backendAddress" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'num'"><!-- FIXME: 创建数量 -->
                        <el-input-number v-model="info.value" :min="1" :max="300"></el-input-number>
                      </template>
                      <template v-else><!-- FIXME: 容错用 -->
                        ***<el-input :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value" size="small" suffix-icon="el-icon-edit"></el-input>
                      </template>
                    </template>
                  </td>
                  <!-- 单个分组结束 -->
                </tr>
              </template>
              <el-tooltip effect="dark" content="删除此项" placement="top"><!-- 删除x -->
                <div class="delete-icon" @click="handleDeleItem(index)">
                  <i class="el-icon-circle-close"></i>
                </div>
              </el-tooltip>
            </tbody>
          </table>
          </div>
        </div>


        <!-- 批量导入 -->
        <div v-if="btnStatus" class="parent">
          <table class="table child tr-bg relative" v-for="(group, index) of groups" :key="index">
            <tbody>
              <tr v-for="(info, key) of group.gparams" :key="key">
                <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                <td>
                  <el-tooltip v-if="info.id === 'plateform'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。" placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name" filterable allow-create>
                      <el-option v-for="item in plateformOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id === 'area'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。" placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name" filterable allow-create>
                      <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id === 'system'" effect="dark" content="如果列表内容不满足业务需求，可直接手动输入，然后回车选择输入的内容。"
                    placement="top">
                    <el-select v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name" filterable allow-create>
                      <el-option v-for="item in systemOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
                    </el-select>
                  </el-tooltip>

                  <div v-else-if="info.id === 'CPU'">
                    <el-input :placeholder="info.placeholder" v-model="info.value" size="small" oninput="value=value.replace(/[^\d]/g,'')">
                      <template slot="append">核</template>
                    </el-input>
                  </div>

                  <el-input v-else-if="info.id === 'ram'" :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value" size="small" oninput="value=value.replace(/[^\d]/g,'')">
                    <template slot="append">GB</template>
                  </el-input>

                  <div v-else-if="info.id === 'disk'">
                    <el-input placeholder="请输入磁盘大小" v-model="info.value" size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^A-Z0-9,/]/g,'')">
                    </el-input>
                  </div>

                  <el-input v-else-if="info.id === 'number'" :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value" size="small" oninput="value=value.replace(/[^\d]/g,'')">
                    <template slot="append">台</template>
                  </el-input>

                  <el-input v-else :placeholder="info.placeholder ? info.placeholder : '请输入' + info.name" v-model="info.value" size="small" suffix-icon="el-icon-edit">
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
    <!-- TODO: 选择新增服务类型 -->
    <el-dialog center title="请先选择服务器类型" width="480px" :close-on-click-modal="false" :visible.sync="dlg.selType">
      <el-form style="margin-top: 24px;" size="small" label-position="left" label-width="140px">
        <el-form-item label="待增加服务器类型">
          <el-select v-model="fData.type" size="small" class="select-width" placeholder="请选择服务器类型" filterable clearable>
            <el-option v-for="(pfItem, pfInd) in plateformOptions" :label="pfItem.label" :value="pfItem.value" :key="'pf'+pfInd"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="dlg.selType = false">关 闭</el-button>
        <el-button size="small" type="primary" :icon="fData.type ? 'el-icon-check' : ''" :disabled="fData.type ? false : true" @click="handleAddGroup">提 交</el-button>
      </div>
    </el-dialog>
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
      groups: [],
      // platformTypes: [{
      //     value: '1',
      //     label: '机房'
      //   }, {
      //     value: '2',
      //     label: '云'
      // },],
      fData: {
        type: '', // 新增服务器的临时类型
        inCloud: 0, // 是否云服务
      }, // 
      // aws 亚马逊云
      // azure 微软云
      // tencent 腾讯云
      // gcp 谷歌云
      // alyun 阿里云
      // 当前没有 华为云 2023-02-20
      plateformClouds: ['阿里云', '谷歌云', '微软云', '腾讯云', '亚马逊云'],
      plateformOptions: [{
          value: '阿里云',
          label: '阿里云'
        }, {
          value: '谷歌云',
          label: '谷歌云'
        }, {
          value: '微软云',
          label: '微软云'
        }, {
          value: '腾讯云',
          label: '腾讯云'
        }, {
          value: '亚马逊云',
          label: '亚马逊云'
        },
      ],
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
      subValids: { // 必须存在的 2023-03-15
        aliyun: [
          // 账户 account_id
          // 区域 region_id
          // 可用区 zone_id
          // 镜像 image

          // 实例类型 instance_type
          // vpc vpc_id
          // 安全组 security_group
          // 子网 subnet_id
          // 分配公共ip public_ip
          // os磁盘类型 root_volume_type
          // os磁盘大小 root_volume_size
          // 时长 period
          // 自动续费 auto_renew
          // 主机名 name
          // 数量 num
          // 起始值 start_index 
          // 带宽 bandwidth
          'account_id','region_id','zone_id','image',
          'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','period','auto_renew','name','num','start_index','bandwidth'
        ],
        amazon: [
          // 账户 account_id
          // 区域 region_id
          // 可用区 zone_id
          // 镜像 image

          // 实例类型 instance_type
          // vpc vpc_id
          // 安全组 security_group
          // 子网 subnet_id
          // 分配公共ip public_ip
          // os磁盘类型 root_volume_type
          // os磁盘大小 root_volume_size
          // 主机名 name
          // 数量 num
          // 起始值 start_index
          'account_id','region_id','zone_id','image',
          'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index'
        ],
        azure: [
          // 账户 account_id
          // 区域 region_id
          // 订阅 subscription_id
          // 资源组 resource_group_name
          // 镜像 image

          // 实例类型 instance_type
          // vpc vpc_id
          // 安全组 security_group
          // 子网 subnet_id
          // 分配公共ip public_ip
          // os磁盘类型 root_volume_type
          // os磁盘大小 root_volume_size
          // 主机名 name
          // 数量 num
          // 起始值 start_index
          'account_id','region_id','subscription_id','resource_group_name','image',
          'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index'
        ],
        tencent: [
          // 账户 account_id
          // 区域 region_id
          // 可用区 zone_id
          // 镜像 image

          // 实例类型 instance_type
          // vpc vpc_id
          // 安全组 security_group
          // 子网 subnet_id
          // 分配公共ip public_ip
          // os磁盘类型 root_volume_type
          // os磁盘大小 root_volume_size
          // 主机名 name
          // 数量 num
          // 起始值 start_index
          // 带宽 bandwidth
          'account_id','region_id','zone_id','image',
          'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index','bandwidth'
        ],
        gcp: [
          // 账户 account_id
          // 区域 region_id
          // 可用区 zone_id
          // 镜像 image

          // 实例类型 instance_type
          // vpc vpc_id
          // 子网 subnet_id
          // 分配公共ip public_ip
          // os磁盘类型 root_volume_type
          // os磁盘大小 root_volume_size
          // 主机名 name
          // 数量 num
          // 起始值 start_index
          'account_id','region_id','zone_id','image',
          'instance_type','vpc_id','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index'
        ],
      }, // subValids
      // activeNames: ['1', '2'],
      btnStatus: false,
      dlg: {
        selType: false, // 选择服务器类型
      },
    }
  },
  created() {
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
              let items = [];
              item.children.forEach((c)=>{
                // let pf = '';
                // for (let cInd in c) {
                //   let cVal = c[cInd];
                //   if (cVal.id === 'plateform') {
                //     pf = cVal.value;
                //     break;
                //   }
                // }
                // 云服务相关
                // account_id: 47
                // image: "aliyun_3_x64_20G_qboot_alibase_20220907.vhd"
                // inCloud: true
                // platform: "阿里云"
                // region_id: "cn-qingdao"
                // resource_group_name: ""
                // subscription_id: ""
                // supplier: "aliyun"
                // zone_id: "cn-qingdao-c"
                // let it = {
                //   gconf: {
                //     platform: pf,
                //   },
                //   gparams: c,
                // };
                let it = that.reloadCloudData(c);
                items.push(it);
              });
              that.groups = items;
            }
          }
        }
      });
    },
    /**
     * TODO: 重读云相关数据
     * 2023-03-03
     */
    reloadCloudData(params) {
      console.log(` reloadCloudData ... `, params);
      let pf = '';
      let account_id = undefined;
      let region_id = undefined;
      let zone_id = undefined;
      let image = undefined;
      let subscription_id = undefined;
      let resource_group_name = undefined;
      for (let cInd in params) {
        let cVal = params[cInd];
        switch (cVal.id) {
          case 'plateform':
            pf = cVal.value;
            break;
          case 'account_id':
            account_id = cVal.value;
            break;
          case 'region_id':
            region_id = cVal.value;
            break;
          case 'zone_id':
            zone_id = cVal.value;
            break;
          case 'image':
            image = cVal.value;
            break;
          case 'subscription_id':
            subscription_id = cVal.value;
            break;
          case 'resource_group_name':
            resource_group_name = cVal.value;
            break;
        }
      }
      let conf = {};
      let sup = undefined;
      switch (pf) {
        case '亚马逊云':
          // 账户 account_id
          // 区域 region_id
          // 可用区 zone_id
          // 镜像 image
          // 订阅 subscription_id
          // 资源组 resource_group_name
          sup = 'amazon';
          conf = {
            inCloud: true,
            platform: pf,
            supplier: sup,
            account_id: account_id,
            region_id: region_id,
            zone_id: zone_id,
            image: image,
            subscription_id: subscription_id,
            resource_group_name: resource_group_name,
          };
          break;
        case '微软云':
          sup = 'azure';
          conf = {
            inCloud: true,
            platform: pf,
            supplier: sup,
            account_id: account_id,
            region_id: region_id,
            zone_id: zone_id,
            image: image,
            subscription_id: subscription_id,
            resource_group_name: resource_group_name,
          };
          break;
        case '腾讯云':
          sup = 'tencent';
          conf = {
            inCloud: true,
            platform: pf,
            supplier: sup,
            account_id: account_id,
            region_id: region_id,
            zone_id: zone_id,
            image: image,
            subscription_id: subscription_id,
            resource_group_name: resource_group_name,
          };
          break;
        case '谷歌云':
          sup = 'gcp';
          conf = {
            inCloud: true,
            platform: pf,
            supplier: sup,
            account_id: account_id,
            region_id: region_id,
            zone_id: zone_id,
            image: image,
            subscription_id: subscription_id,
            resource_group_name: resource_group_name,
          };
          break;
        case '阿里云':
          sup = 'aliyun';
          conf = {
            inCloud: true,
            platform: pf,
            supplier: sup,
            account_id: account_id,
            region_id: region_id,
            zone_id: zone_id,
            image: image,
            subscription_id: subscription_id,
            resource_group_name: resource_group_name,
          };
          break;
        default:
          conf = {
            platform: pf,
          };
          break;
      }
      let group = {
        gconf: conf, // 相关独立数据
        gparams: { ...params },
      };
      return group;
    }, // reloadCloudData


    /** 获取账号名称 */
    getUserName() {
      let userData = JSON.parse(sessionStorage.getItem('user'));
      return userData.user.name;
    },

    /**
     * 准备添加配置
     * 2023-02-20
     */
    readyAddGroup() {
      this.fData.type = '';
      this.dlg.selType = true;
    }, // readyAddGroup

    /** 添加配置项 */
    handleAddGroup() {
      if (!this.fData.type) {
        this.$message.warning('请先选择平台类型');
        return;
      }
      let type = this.fData.type;
      console.log(` handleAddGroup [${this.fData.type}] ... `);
      this.dlg.selType = false;
      this.btnStatus = false;
      // 云服务相关
      // 系统用途
      // 业务类型
      // 主机名
      // vpc
      // 子网
      // 实例配置
      // os磁盘类型
      // os磁盘大小
      // 公网IP
      // 安全组
      // 起始值
      // 数量
      // 备注
      let inCloud = false;
      if (this.plateformClouds.indexOf(type) !== -1) {
        // 属于云
        inCloud = true;
      }
      this.fData.inCloud = inCloud;
      let item = undefined;
      let sup = undefined;
      if (inCloud) {
        // aws 亚马逊云
        // azure 微软云
        // tencent 腾讯云
        // gcp 谷歌云
        // alyun 阿里云
        switch (type) {
          case '亚马逊云':
            // 账户 account_id
            // 区域 region_id
            // 可用区 zone_id
            // 镜像 image
            // 订阅 subscription_id
            // 资源组 resource_group_name
            item = [
              { id: 'account_id', name: 'aws帐户', value: '' },
              { id: 'region_id', name: '区域', value: '' },
              { id: 'zone_id', name: '可用区', value: '' },
              { id: 'image', name: '镜像', value: '' },
            ];
            sup = 'amazon';
            break;
          case '微软云':
            item = [
              { id: 'account_id', name: 'azure帐户', value: '' },
              { id: 'region_id', name: '区域', value: '' },
              { id: 'subscription_id', name: '订阅', value: '' },
              { id: 'resource_group_name', name: '资源组', value: '' },
              { id: 'image', name: '镜像', value: '' },
            ];
            sup = 'azure';
            break;
          case '腾讯云':
            item = [
              { id: 'account_id', name: 'tencent帐户', value: '' },
              { id: 'region_id', name: '区域', value: '' },
              { id: 'zone_id', name: '可用区', value: '' },
              { id: 'image', name: '镜像', value: '' },
            ];
            sup = 'tencent';
            break;
          case '谷歌云':
            item = [
              { id: 'account_id', name: 'gcp帐户', value: '' },
              { id: 'region_id', name: '区域', value: '' },
              { id: 'zone_id', name: '可用区', value: '' },
              { id: 'image', name: '镜像', value: '' },
            ];
            sup = 'gcp';
            break;
          case '阿里云':
            item = [
              { id: 'account_id', name: 'alyun帐户', value: '' },
              { id: 'region_id', name: '区域', value: '' },
              { id: 'zone_id', name: '可用区', value: '' },
              { id: 'image', name: '镜像', value: '' },
            ];
            sup = 'aliyun';
            break;
          default:
            item = [
              { id: 'account_id', name: '问题数据', value: '' },
            ];
            break;
        }
        // FIXME: 增加其他属性
        item.push({ id: 'plateform', name: '平台', value: type, tag: true });
        // remark										备注
        // period										购买时长（阿里云）
        // auto_renew								自动续费（阿里云）
        // name											主机名
        // root_volume_type					os磁盘类型
        // root_volume_size					os磁盘大小
        // ebs_volume_type						一般磁盘类型
        // ebs_volume_size						一般磁盘大小
        // start_index								后缀起始值
        // instance_type							实例类型：
        // public_ip									公有ip
        // vpc_id										vpc
        // subnet_id									子网
        // security_group						安全组
        // backend_address_pool_id		后端LB池
        // num												创建数量（1~300）
        item.push({ id: 'name', name: '主机名', value: ''});
        item.push({ id: 'remark', name: '备注', value: ''});
        if (type === '阿里云') {
          item.push({ id: 'period', name: '购买时长', value: ''});
          item.push({ id: 'auto_renew', name: '自动续费', value: ''});
        }
        item.push({ id: 'root_volume_type', name: 'os磁盘类型', value: ''});
        item.push({ id: 'root_volume_size', name: 'os磁盘大小(G)', value: '', placeholder: 'os磁盘大小区间(50-200)'});
        item.push({ id: 'ebs_volume_type', name: '磁盘类型', value: ''});
        item.push({ id: 'ebs_volume_size', name: '磁盘大小(G)', value: '', placeholder: '磁盘大小区间(50-200)'});
        item.push({ id: 'start_index', name: '主机名后缀起始值', value: ''});
        item.push({ id: 'instance_type', name: '实例类型', value: ''});
        item.push({ id: 'public_ip', name: '公有ip', value: ''});
        item.push({ id: 'vpc_id', name: 'vpc', value: ''});
        item.push({ id: 'subnet_id', name: '子网', value: ''});
        item.push({ id: 'security_group', name: '安全组', value: ''});
        item.push({ id: 'backend_address_pool_id', name: '后端LB池', value: ''});
        item.push({ id: 'num', name: '创建数量', value: '', placeholder: '创建数量（1~300）'});
        // item.push({ id: '', name: '', value: ''});
      } else {
      }
      let group = {
        gconf: {
          inCloud: inCloud,
          platform: type,
          supplier: sup,
          account_id: '',
          region_id: '',
          zone_id: '',
          image: '',
          subscription_id: '',
          resource_group_name: '',
        },
        gdata: {}, // 相关独立数据
        gparams: item,
      };
      this.groups.push(group);
      if (inCloud) {
        this.initCloudAcconutList(group);
      }
    }, // handleAddGroup

    /**删除配置项 */
    handleDeleItem(index) {
      this.groups.splice(index, 1);
      // // 恢复手动添加按钮使用
      // if (this.groups.length == 0) {
      //   this.btnStatus = false;
      // }
    },

    /**
     * 解析组内存数据为保存用数据
     * 2023-03-01
     */
    analysisGroups(groups) {
      let gps = [];
      groups.forEach((g)=>{
        // let conf = [];
        // if (g.gconf && g.gconf.inCloud) {
        //   // account_id: ""
        //   // image: ""
        //   // inCloud: false
        //   // platform:"日本机房"
        //   // region_id: ""
        //   // resource_group_name: ""
        //   // subscription_id: ""
        //   // supplier: undefined
        //   // zone_id: ""  
        // }
        g.gparams.forEach((gp)=>{
          switch (gp.id) {
            case 'account_id':
              gp.value = g.gconf.account_id;
              break;
            case 'image':
              gp.value = g.gconf.image;
              break;
            case 'region_id':
              gp.value = g.gconf.region_id;
              break;
            case 'resource_group_name':
              gp.value = g.gconf.resource_group_name;
              break;
            case 'subscription_id':
              gp.value = g.gconf.subscription_id;
              break;
            case 'zone_id':
              gp.value = g.gconf.zone_id;
              break;
          }
        });
        let params = [ ...g.gparams ];
        gps.push(params);
        console.log(` analysisGroups groups.forEach ... `, g, params);
      });
      console.log(` analysisGroups ... `, gps, groups);
      return gps;
    }, // analysisGroups

    // /** 保存草稿 */
    // handleSaveDraft() {
    //   let that = this;
    //   let contValue = [];
    //   // that.form.content.children = that.groups;
    //   that.form.content.children = that.analysisGroups(that.groups);
    //   for (let value in that.form) {
    //     contValue.push(that.form[value]);
    //   }
    //   let formData = new FormData();
    //   formData.append('title', that.title);
    //   formData.append('processDefinitionId', that.modelId);
    //   formData.append('formKey', that.formKey);
    //   formData.append('modelKey', that.modelKey);
    //   formData.append('userId', that.userId);
    //   formData.append('detail', JSON.stringify(contValue));
    //   that.$putFormData(that.baseURL + that.site.addDraftProcess, formData).then((res) => {
    //     if (res.code == 0) {
    //       that.$message.success('保存草稿成功! 请稍后在草稿箱查看编辑。');
    //     } else {
    //       that.$message.error(res.msg);
    //     }
    //   }).catch((err) => {
    //     that.$message.error(err);
    //   });
    // },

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

      // 处理机器配置字段
      if (!this.btnStatus) {
        that.groups.map(function (group, index) {
          // for (let i = 0; i < item.length; i++) {
          //   item[2].value = item[2].value + '核';
          //   item[3].value = item[3].value + 'GB';
          // }
          let item = group.gparams;
          item.map(obj => {
            if (obj.id === 'disk') {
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

      // const subValids = { // TODO: 待完善
      //   aliyun: [
      //     // 账户 account_id
      //     // 区域 region_id
      //     // 可用区 zone_id
      //     // 镜像 image

      //     // 实例类型 instance_type
      //     // vpc vpc_id
      //     // 安全组 security_group
      //     // 子网 subnet_id
      //     // 分配公共ip public_ip
      //     // os磁盘类型 root_volume_type
      //     // os磁盘大小 root_volume_size
      //     // 时长 period
      //     // 自动续费 auto_renew
      //     // 主机名 name
      //     // 数量 num
      //     // 起始值 start_index 
      //     // 带宽 bandwidth
      //     'account_id','region_id','zone_id','image',
      //     'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','period','auto_renew','name','num','start_index','bandwidth'
      //   ],
      //   amazon: [
      //     // 账户 account_id
      //     // 区域 region_id
      //     // 可用区 zone_id
      //     // 镜像 image

      //     // 实例类型 instance_type
      //     // vpc vpc_id
      //     // 安全组 security_group
      //     // 子网 subnet_id
      //     // 分配公共ip public_ip
      //     // os磁盘类型 root_volume_type
      //     // os磁盘大小 root_volume_size
      //     // 主机名 name
      //     // 数量 num
      //     // 起始值 start_index
      //     'account_id','region_id','zone_id','image',
      //     'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index'
      //   ],
      //   azure: [
      //     // 账户 account_id
      //     // 区域 region_id
      //     // 订阅 subscription_id
      //     // 资源组 resource_group_name
      //     // 镜像 image

      //     // 实例类型 instance_type
      //     // vpc vpc_id
      //     // 安全组 security_group
      //     // 子网 subnet_id
      //     // 分配公共ip public_ip
      //     // os磁盘类型 root_volume_type
      //     // os磁盘大小 root_volume_size
      //     // 主机名 name
      //     // 数量 num
      //     // 起始值 start_index
      //     'account_id','region_id','subscription_id','resource_group_name','image',
      //     'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index'
      //   ],
      //   tencent: [
      //     // 账户 account_id
      //     // 区域 region_id
      //     // 可用区 zone_id
      //     // 镜像 image

      //     // 实例类型 instance_type
      //     // vpc vpc_id
      //     // 安全组 security_group
      //     // 子网 subnet_id
      //     // 分配公共ip public_ip
      //     // os磁盘类型 root_volume_type
      //     // os磁盘大小 root_volume_size
      //     // 主机名 name
      //     // 数量 num
      //     // 起始值 start_index
      //     // 带宽 bandwidth
      //     'account_id','region_id','zone_id','image',
      //     'instance_type','vpc_id','security_group','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index','bandwidth'
      //   ],
      //   gcp: [
      //     // 账户 account_id
      //     // 区域 region_id
      //     // 可用区 zone_id
      //     // 镜像 image

      //     // 实例类型 instance_type
      //     // vpc vpc_id
      //     // 子网 subnet_id
      //     // 分配公共ip public_ip
      //     // os磁盘类型 root_volume_type
      //     // os磁盘大小 root_volume_size
      //     // 主机名 name
      //     // 数量 num
      //     // 起始值 start_index
      //     'account_id','region_id','zone_id','image',
      //     'instance_type','vpc_id','subnet_id','public_ip','root_volume_type','root_volume_size','name','num','start_index'
      //   ],
      // };
      
      // 账户 account_id
      // 区域 region_id
      // 可用区 zone_id
      // 镜像 image
      // 订阅 subscription_id
      // 资源组 resource_group_name
      ////////////////////////////
      // remark										备注
      // period										购买时长（阿里云）
      // auto_renew								自动续费（阿里云）
      // name											主机名
      // root_volume_type					os磁盘类型
      // root_volume_size					os磁盘大小
      // ebs_volume_type						一般磁盘类型
      // ebs_volume_size						一般磁盘大小
      // start_index								后缀起始值
      // instance_type							实例类型：
      // public_ip									公有ip
      // vpc_id										vpc
      // subnet_id									子网
      // security_group						安全组
      // backend_address_pool_id		后端LB池
      // num												创建数量（1~300）
      if (that.groups.length != 0) {
        let hasErr = false;
        that.groups.map((group, index) => {
          if (hasErr) {
            // 已经有问题直接跳出
            return;
          }
          let subV = that.subValids[group.gconf.supplier];
          if (!subV) {
            // 没有需要验证的
            return;
          }
          let params = group.gparams;
          // if (group.gconf.inCloud) {
          // TODO: 云服务器相关验证处理，待完善
          params.forEach((p)=>{
            if (hasErr) {
              // 已经有问题直接跳出
              return;
            }
            if (subV.indexOf(p.id) !== -1) {
              // 需要验证非空的
              if (!p.value || (p.value.trim && !p.value.trim())) {
                // param中不存在，再到conf中找一下
                if (!group.gconf[p.id]) {
                  that.$message.warning(`第${index + 1}列（${p.name}）未填写`);
                  hasErr = true;
                  return;
                }
              }
            }
            // root_volume_size>=50
            if (p.id === 'root_volume_size') {
              if (!p.value || p.value < 50) {
                that.$message.warning(`第${index + 1}列（${p.name}）不能小于50`);
                hasErr = true;
                return;
              }
            }
          });
          // } else {
          // }
        })
        if (hasErr) return;
      } else {
        that.$message.warning(`请至少填入一组要创建的主机信息`);
        return;
      }


      // that.form.content.children = that.groups;
      that.form.content.children = that.analysisGroups(that.groups);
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

    /**
     * 云主机相关，初始化云主机帐号
     */
    initCloudAcconutList(group) {
      console.log(` initCloudAcconutList ...`);
      // const {result: AccountRes} = getAccountList({
      //   supplier: this.supplier,
      // })
      // this.AccountResList = AccountRes
      const url = `/api/cloud/v1/accounts/setting/?supplier=${group.gconf.supplier}`;
      // let url = `/v1/accounts/setting/?supplier=${group.gconf.supplier}`;
      const that = this;
      this.$proxy.cloud(url).then((res)=>{
        console.log(` proxy cloud [${url}] bak ... `, res);
        if (res.code + '' === '200') {
          // 是有效数据
          that.$set(group.gdata, 'accounts', res.result);
        }
      });
    }, // initCloudAcconutList

    /**
     * 变更云主机帐号
     */
    changeCloudAccount(group) {
      console.log(` changeCloudAccount ...`);
      const url = `/api/cloud/v1/resources/regions/?supplier=${group.gconf.supplier}&account_id=${group.gconf.account_id}`;
      const that = this;
      this.$proxy.cloud(url).then((res)=>{
        console.log(` proxy cloud [${url}] bak ... `, res);
        if (res.code + '' === '200') {
          // 是有效数据
          that.$set(group.gdata, 'regions', res.result);
          // group.gdata.regions = res.result;
        }
      });
    }, // changeCloudAccount
    /**
     * TODO: 变更云主机帐号区域
     */
    changeCloudSelect(group) {
      console.log(` changeCloudSelect ...`);
      let url = undefined;
      if (group.gconf.platform === '微软云') {
        url = `/api/cloud/v1/instances/instance/choices/?account_id=${group.gconf.account_id}&subscription_id=${group.gconf.subscription_id}`;
      } else {
        url = `/api/cloud/v1/instances/instance/choices/?account_id=${group.gconf.account_id}&region_id=${group.gconf.region_id}`;
      }
      const that = this;
      this.$proxy.cloud(url).then((res)=>{
        console.log(` proxy cloud [${url}] bak ... `, res);
        if (res.code + '' === '200') {
          // 是有效数据
          // group.gdata.regions = res.result;
          if (res.result) {
            if (res.result.zones) {
              that.$set(group.gdata, 'zones', res.result.zones);
              // group.gdata.zones = res.result.zones;
            }
            if (res.result.images) {
              that.$set(group.gdata, 'images', res.result.images);
              // group.gdata.images = res.result.images;
            }
            if (res.result.subscription_id) {
              that.$set(group.gdata, 'subscriptions', res.result.subscription_id);
              // group.gdata.subscriptions = res.result.subscription_id;
            }
            if (res.result.resource_group) {
              that.$set(group.gdata, 'resources', res.result.resource_group);
              // group.gdata.resources = res.result.resource_group;
            }
            if (res.result.vpc) {
              that.$set(group.gdata, 'vpcs', res.result.vpc);
            }
            if (res.result.subnet) {
              that.$set(group.gdata, 'subnets', res.result.subnet);
            }
            if (res.result.security_group) {
              that.$set(group.gdata, 'securitys', res.result.security_group);
            }
            if (res.result.backend_address_pool) {
              that.$set(group.gdata, 'backendAddress', res.result.backend_address_pool);
            }
            if (res.result.volume_type) {
              that.$set(group.gdata, 'volumes', res.result.volume_type);
            }
            if (res.result.instance_type) {
              that.$set(group.gdata, 'instances', res.result.instance_type);
            }
          }
        }
      });
    }, // changeCloudSelect

    /**
     * TODO: 部分选项选择前
     */
    showCloudSelect(group, type) {
      console.log(` showCloudSelect ...`);
      let url = undefined;
      // if (group.gconf.platform === '微软云') {
      //   url = `/api/cloud/v1/instances/instance/choices/?account_id=${group.gconf.account_id}&subscription_id=${group.gconf.subscription_id}`;
      // } else {
      //   url = `/api/cloud/v1/instances/instance/choices/?account_id=${group.gconf.account_id}&region_id=${group.gconf.region_id}`;
      // }
      let params = {
        account_id: group.gconf.account_id,
      };
      const typeParams = {
        aliyun: {
          vpc: ['region_id'],
          subnet: ['resource_group_name', 'vpc_id', 'zone_id'],
          security: ['vpc_id', 'region_id'],
          // instance: [''],
          backend: ['resource_group_name', 'vpc_id'],
        },
        amazon: {
          vpc: ['region_id'],
          subnet: ['vpc_id', 'zone_id'],
          security: ['vpc_id', 'region_id'],
          instance: ['region_id'],
          backend: ['vpc_id'],
        },
        azure: {
          vpc: ['subscription_id', 'resource_group_name'],
          subnet: ['subscription_id', 'resource_group_name', 'vpc_id'],
          security: ['subscription_id', 'resource_group_name'],
          // instance: [''],
          backend: ['subscription_id', 'resource_group_name', 'vpc_id'],
        },
        tencent: {
          vpc: ['region_id'],
          subnet: ['vpc_id', 'zone_id'],
          security: ['vpc_id', 'region_id'],
          instance: ['region_id'],
          backend: ['subscription_id', 'resource_group_name', 'vpc_id'],
        },
        gcp: {
          vpc: [],
          subnet: ['zone_id', 'vpc_id'],
          security: ['region_id', 'vpc_id'],
          // instance: [''],
          backend: ['resource_group_name', 'region_id', 'vpc_id'],
        },
      };
      let paramsKeys = typeParams[group.gconf.supplier];
      if (paramsKeys) {
        let paramKeys = paramsKeys[type];
        if (!paramKeys) {
          // 无后续操作
          return;
        }
        for (let pInd in paramKeys) {
          let pKey = paramKeys[pInd];
          if (group.gconf[pKey]) {
            params[pKey] = group.gconf[pKey];
          } else {
            for (let gpInd in group.gparams) {
              let gp = group.gparams[gpInd];
              if (gp.id === pKey) {
                params[pKey] = gp.value;
              }
            }
          }
          if (!params[pKey]) {
            // FIXME: 不存在目标属性的值
            switch (pKey) {
              case 'region_id':
                this.$message.warning('请先选择 区域');
                break;
              case 'resource_group_name':
                this.$message.warning('请先选择 资源组');
                break;
              case 'vpc_id':
                this.$message.warning('请先选择 VPC');
                break;
              case 'zone_id':
                this.$message.warning('请先选择 可用区');
                break;
              case 'subscription_id':
                this.$message.warning('请先选择 订阅');
                break;
            }
            return;
          }
        }
      }
      // region_id:    区域
      // resource_group_name:    资源组
      // vpc_id:   VPC
      // zone_id:    可用区
      // subscription_id:    订阅
      url = '/api/cloud/v1/instances/instance/choices/?';
      for (let pk in params) {
        url += `${pk}=${params[pk]}&`;
      }
      const that = this;
      this.$proxy.cloud(url).then((res)=>{
        console.log(` proxy cloud [${url}] bak ... `, res);
        if (res.code + '' === '200') {
          // 是有效数据
          // group.gdata.regions = res.result;
          if (res.result) {
            // FIXME: 
            // switch (group.gconf.supplier) {
            //   case 'aliyun':
            //     break;
            //   case 'amazon':
            //     break;
            //   case 'azure':
            //     break;
            //   case 'tencent':
            //     break;
            //   case 'gcp':
            //     break;
            // }
            switch(type) {
              case 'vpc':
                if (res.result.vpc) {
                  that.$set(group.gdata, 'vpcs', res.result.vpc);
                }
                break;
              case 'subnet':
                if (res.result.subnet) {
                  that.$set(group.gdata, 'subnets', res.result.subnet);
                }
                break;
              case 'security':
                if (res.result.security_group) {
                  that.$set(group.gdata, 'securitys', res.result.security_group);
                }
                break;
              case 'backend':
                if (res.result.backend_address_pool) {
                  that.$set(group.gdata, 'backendAddress', res.result.backend_address_pool);
                }
                break;
              case 'instance':
                if (res.result.instance_type) {
                  that.$set(group.gdata, 'instances', res.result.instance_type);
                }
                break;
            }
          }
        }
      });
    }, // showCloudSelect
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