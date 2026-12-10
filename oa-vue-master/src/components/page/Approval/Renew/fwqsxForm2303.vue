<template>
  <div class="drawer-body">

    <div class="domain-alert">
      <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="readyCloudAddGroup">混合云模式添加</el-button>
      <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="readyAddGroup">手动添加</el-button>
    </div>

    <div class="overflow">
      <div class="parent">
        <table class="table child tr-bg relative" v-for="(group, index) of groups" :key="index">
          <tbody>
              <!-- 手动添加部分 -->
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
                      <!-- 主要数据部分 -->
                      <!-- account_id: '', // 帐户 -->
                      <!-- region_id: '', // 区域 -->
                      <!-- zone_id: '', // 可用区 -->
                      <!-- image: '', // 镜像 -->
                      <!-- subscription_id: "", // 订阅 -->
                      <!-- resource_group_name: '', // 资源组 -->
                      <template v-if="info.id === 'account_id'"><!-- 帐户 -->
                        <el-select v-model="group.gconf.account_id" placeholder="请选择账户" @change="changeCloudAccount(group)" filterable clearable>
                          <el-option v-for="item in group.gdata.accounts" :label="item.username" :value="item.id" :key="item.id"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'region_id'"><!-- 区域 -->
                        <el-select v-model="group.gconf.region_id" placeholder="请选择区域" @change="changeCloudSelect(group)" filterable clearable>
                          <el-option v-for="item in group.gdata.regions" :label="item.zh_name ? (item.zh_name + '(' + item.name + ')') : item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'zone_id'"><!-- 可用区 -->
                        <el-select v-model="group.gconf.zone_id" placeholder="请选择可用区" filterable clearable>
                          <el-option v-for="item in group.gdata.zones" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'image'"><!-- 镜像 -->
                        <el-select v-model="group.gconf.image" placeholder="请选择镜像" filterable clearable>
                          <el-option v-for="item in group.gdata.images" :label="item.name" :value="item.uuid" :key="item.id"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'subscription_id'"><!-- 订阅 -->
                        <el-select v-model="group.gconf.subscription_id" placeholder="请选择订阅" @change="changeCloudSelect(group)" filterable clearable>
                          <el-option v-for="item in group.gdata.subscriptions" :label="item.name" :value="item.id" :key="item.id">
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'resource_group_name'"><!-- 资源组 -->
                        <el-select v-model="group.gconf.resource_group_name" placeholder="选择资源组" filterable clearable>
                          <el-option v-for="item in group.gdata.resources" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'plateform'"><!-- 平台 -->
                        <el-input v-model="info.value" size="small" disabled></el-input>
                      </template>
                      <!-- 列表数据部分 -->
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
                      <template v-else-if="info.id === 'remark'"><!-- 备注 -->
                        <el-input type="textarea" v-model="info.value" :rows="2" placeholder="请输入备注内容"></el-input>
                      </template>
                      <template v-else-if="info.id === 'period'"><!-- 购买时长（阿里云） -->
                        <el-input-number v-model="info.value" :min="1" :max="24"></el-input-number>
                      </template>
                      <template v-else-if="info.id === 'auto_renew'"><!-- 自动续费（阿里云） -->
                        <el-radio-group v-model="info.value">
                          <el-radio label="是" border>是</el-radio>
                        </el-radio-group>
                      </template>
                      <template v-else-if="info.id === 'name'"><!-- 主机名 -->
                        <el-input v-model="info.value" placeholder="请输入主机名"></el-input>
                      </template>
                      <template v-else-if="info.id === 'root_volume_type'"><!-- os磁盘类型 -->
                        <el-select v-model="info.value" placeholder="请选择os磁盘类型" filterable clearable>
                          <el-option v-for="item in group.gdata.volumes" :label="item.name" :value="item.id" :key="item.id"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'root_volume_size'"><!-- os磁盘大小 -->
                        <el-input-number v-model="info.value" placeholder="请输入os磁盘大小" :min="50" :max="200" :step="10" step-strictly></el-input-number>
                      </template>
                      <template v-else-if="info.id === 'ebs_volume_type'"><!-- 一般磁盘类型 -->
                        <el-select v-model="info.value" placeholder="请选择磁盘类型" filterable clearable>
                          <el-option v-for="item in group.gdata.volumes" :label="item.name" :value="item.id" :key="item.id"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'ebs_volume_size'"><!-- 一般磁盘大小 -->
                        <el-input-number v-model="info.value" placeholder="请输入磁盘大小"></el-input-number>
                      </template>
                      <template v-else-if="info.id === 'start_index'"><!-- 后缀起始值 -->
                        <el-select v-model="info.value" placeholder="请选择后缀起始值" clearable allow-create>
                          <el-option label="1" value="1"></el-option>
                          <el-option label="01" value="01"></el-option>
                          <el-option label="001" value="001"></el-option>
                          <el-option label="0001" value="0001"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'instance_type'"><!-- 实例类型 -->
                        <el-select v-model="info.value" placeholder="请选择实例类型" @visible-change="showCloudSelect(group, 'instance')" filterable clearable>
                          <el-option v-for="item in group.gdata.instances"
                            :label="item.name" :value="item.uuid" :key="item.uuid">
                            <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                            <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'public_ip'"><!-- 公有ip -->
                        <el-select v-model="info.value" placeholder="请选择公有ip">
                          <el-option label="是" value="是"></el-option>
                          <el-option label="否" value="否"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'vpc_id'"><!-- vpc -->
                        <!-- 可能存在变更后的动态其他数据变化 -->
                        <el-select v-model="info.value" placeholder="请首先选择vpc" @visible-change="showCloudSelect(group, 'vpc')" filterable clearable>
                          <el-option v-for="item in group.gdata.vpcs" :key="item.uuid" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid">
                            <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                            <span style="float: right; color: #999; font-size: 13px">    (  uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'subnet_id'"><!-- 子网 -->
                        <el-select v-model="info.value" placeholder="请选择子网" @visible-change="showCloudSelect(group, 'subnet')" filterable clearable>
                          <el-option v-for="item in group.gdata.subnets" :label="item.name" :value="item.uuid" :key="item.uuid">
                            <span style="float: left">
                              {{item.name === '' || item.name === '-' ? item.uuid : item.name}}
                            </span>
                            <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'security_group'"><!-- 安全组 -->
                        <el-select v-model="info.value" placeholder="请选择安全组" @visible-change="showCloudSelect(group, 'security')" filterable clearable>
                          <el-option v-for="item in group.gdata.securitys" :label="item.name" :value="item.uuid" :key="item.uuid">
                            <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                            <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                          </el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'backend_address_pool_id'"><!-- 后端LB池 -->
                        <el-select v-model="info.value" placeholder="请选择后端LB池" @visible-change="showCloudSelect(group, 'backend')" filterable clearable>
                          <el-option v-for="item in group.gdata.backendAddress" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
                        </el-select>
                      </template>
                      <template v-else-if="info.id === 'num'"><!-- 创建数量 -->
                        <el-input-number v-model="info.value" :min="1" :max="300"></el-input-number>
                      </template>
                      <template v-else><!-- 容错用 -->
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

    <table class="table table-width">
      <tbody>
        <tr>
          <td class="td td-width">{{form.remark.name}}</td>
          <td>
            <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.remark.name" v-model="form.remark.value"></el-input>
          </td>
        </tr>
      </tbody>
    </table>

    <div class="domain-footer">
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled" @click="release">提 交</el-button>
    </div>

    <!-- 选择新增服务类型 -->
    <el-dialog class="ready_add_group" center title="请先选择服务器类型" width="960px" :close-on-click-modal="false" :visible.sync="dlg.selType">
      <el-form style="margin-top: 24px;" size="small" label-position="left" label-width="140px">
        <el-form-item label="待增加服务器类型">
          <el-select v-model="fData.type" size="small" class="select-width" placeholder="请选择服务器类型" filterable clearable>
            <el-option v-for="(pfItem, pfInd) in plateformOptions" :label="pfItem.label" :value="pfItem.value" :key="'pf'+pfInd"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div v-if="dlg.readyCloud" style="margin: 0 auto; width: 800px;">
        <h2 style="margin: 48px 0 36px; text-align: center">
          <svg-icon icon-class="batch" style="font-size: 28px"/>
          批量填写规则(必看)
        </h2>
        <h4 style="margin: 0;">
          1.确保 vpc,子网,安全组已经创建完成
        </h4>
        <el-divider></el-divider>
        <h4 style="margin: 0;">
          2.先填写基础表单,并且从左到右填写顺序
        </h4>
        <el-divider></el-divider>
        <h4 style="margin: 0;">
          3.在excel文本编辑器中,第一行 是中文标题(模板自带)
        </h4>
        <el-divider></el-divider>
        <h4 style="margin: 0;">
          4.在excel文本编辑器中,第二行到文本末尾 是自定义数据 (每行个数和标题个数对应)
        </h4>
        <el-divider></el-divider>
        <h4 style="margin: 0;">
          5.在excel文本编辑器中,行与行之间不得有多余空行
        </h4>
        <el-divider></el-divider>
        <h4 style="margin: 0;">
          6.主机名称不得有特殊字符 ( ~ ! @ # $ % ^ & * ( ) = + _ [ ] { } \\ | ; : ' \" , < > / ?. ) , 允许使用连字符( - )
        </h4>
        <el-divider></el-divider>
        <h4 style="margin: 0;">
          7. 主机名后缀起始值 的使用规则:
        </h4>
        <div style="margin-left: 30px; margin-top: 12px;">
          <h5> (7.1).主机名后缀起始值 ="1" , 数量 = 7 时,则创建范围是 主机名1 ~ 主机名7</h5>
          <h5> (7.2).主机名后缀起始值 ="01" ,数量 = 7 时,则创建范围是 主机名01 ~ 主机名07</h5>
          <h5> (7.3).主机名后缀起始值 ="001" , 数量 = 7 时,则创建范围是 主机名001 ~ 主机名007</h5>
          <h5> (7.4).主机名后缀起始值 ="0001" , 数量= 7 时,则创建范围是 主机名0001 ~ 主机名0007</h5>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="dlg.selType = false">关 闭</el-button>
        <el-button size="small" type="primary" :icon="fData.type ? 'el-icon-check' : ''" :disabled="fData.type ? false : true" @click="handleAddGroup">开始创建</el-button>
      </div>
    </el-dialog>

    <!-- 混合云模式：新增云服务配置 -->
    <el-dialog id="cld_dlg" center title="混合云模式添加服务器列表" width="calc(100% - 96px)" :close-on-click-modal="false" :visible.sync="dlg.cloudMode">
      <!-- 头部 -->
      <el-card class="cld_center" shadow="hover" :body-style="{padding:'10px 20px'}">
        <div class="cld_btn">
          <el-row v-if="cloud.activeStep !==3">
            <el-button v-if="cloud.activeStep ==2" type="primary" @click="changeStep(1)" icon="el-icon-top" plain>上一步</el-button>
            <el-button v-if="cloud.activeStep ==1" type="primary" @click="changeStep(2)" icon="el-icon-bottom">下一步</el-button>
            <!-- FIXME: -->
            <!-- <el-button v-if="cloud.activeStep ==1" @click="downExcel" type="primary" icon="el-icon-download" plain>下载创建模板</el-button> -->
            <el-button v-if="cloud.activeStep==2" type="success" @click="changeStep(3)" icon="el-icon-upload">加入批量创建预备</el-button>
          </el-row>
        </div>
        <el-steps :active="cloud.activeStep" :space="1800">
          <el-step title="填写表单与编辑器"></el-step>
          <el-step title="数据的预览与编辑"></el-step>
          <el-step title="开始批量创建"></el-step>
        </el-steps>
      </el-card>
      <!-- TODO: 基础信息1 -->
      <el-card v-show="cloud.activeStep === 1" class="cld_center upload-form" style="margin-bottom: 5px" shadow="hover">
        <div slot="header" style="height: 10px;display:flex;align-items: center">
          <h4 style="margin: 0">
            <svg-icon icon-class="information" style="font-size: 32px"/>
            选择基础表单:
          </h4>
        </div>
        <el-row><!-- FIXME:  -->

  <!-- <el-form :inline="true" :model="fData" class="demo-form-inline" ref="formInlineValidateForm">
    <el-form-item label="账户:" prop="account_id" :rules="[{ required: true, message: '该字段必填', trigger: ['blur', 'change'] }]">
      <el-select class="selctInput" v-model="fData.account_id" placeholder="请选择账户" :disabled="disabled" @change="accountChange" filterable clearable>
        <el-option v-for="item in data.accounts" :label="item.username" :value="item.id" :key="item.id"></el-option>
      </el-select>
    </el-form-item>
    <el-form-item label="区域" prop="region_id" :rules="[{ required: true, message: '该字段必填', trigger: ['blur', 'change'] }]">
      <el-select class="selctInput" v-model="fData.region_id" placeholder="请选择区域" :disabled="disabled" @change="regionseChange" filterable clearable>
        <el-option v-for="item in data.regions" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
      </el-select>
    </el-form-item>
    <template v-if="fData.type !== '微软云'">
      <el-form-item label="可用区" prop="zone_id" :rules="[{ required: true, message: '该字段必填', trigger: ['blur', 'change'] }]">
        <el-select v-model="fData.zone_id" class="selctInput" placeholder="请选择可用区" :disabled="disabled" filterable clearable>
          <el-option v-for="item in data.zones" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
        </el-select>
      </el-form-item>
    </template>
    <template v-else>
      <el-form-item label="订阅:" prop="subscription_id" :rules="[{ required: true, message: '订阅不能为空'}]">
        <el-select class="selctInput" v-model="fData.subscription_id" placeholder="请选择订阅" :disabled="disabled" @change="subscriptionChange" filterable clearable>
          <el-option v-for="item in data.subscriptions" :label="item.name" :value="item.id" :key="item.id">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="资源组:" prop="resource_group_name" :rules="[{ required: true, message: '资源组不能为空'}]">
        <el-select class="selctInput" v-model="fData.resource_group_name" placeholder="选择资源组" :disabled="disabled" filterable clearable>
          <el-option v-for="item in data.resources" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid" :key="item.uuid"></el-option>
        </el-select>
      </el-form-item>
    </template>
    <el-form-item label="镜像:" prop="image" :rules="[{ required: true, message: '镜像不能为空'}]">
      <el-select style="width: 350px;" class="selctInput" v-model="fData.image" placeholder="请选择镜像" :disabled="disabled" filterable clearable>
        <el-option v-for="item in data.images" :label="item.name" :value="item.uuid" :key="item.id"></el-option>
      </el-select>
    </el-form-item>
  </el-form> -->

                    <el-form ref="cloudAddForm" :model="fData" :inline="true" label-width="80px">
                      <el-row>
                        <!-- 帐户 -->
                        <el-form-item label="帐户" prop="account_id" :rules="[{ required: true, message: '帐户不能为空'}]">
                          <el-select v-model="fData.account_id" placeholder="请选择账户" @change="changeCloudAccount()" filterable clearable>
                            <el-option v-for="item in data.accounts" :label="item.username" :value="item.id" :key="item.id"></el-option>
                          </el-select>
                        </el-form-item>
                      </el-row>
                      <el-row>
                        <!-- 区域 -->
                        <el-form-item label="区域" prop="region_id" :rules="[{ required: true, message: '区域不能为空'}]">
                          <el-select v-model="fData.region_id" placeholder="请选择区域" @change="changeCloudSelect()" filterable clearable>
                            <el-option v-for="item in data.regions" :label="item.zh_name ? (item.zh_name + '(' + item.name + ')') : item.name" :value="item.uuid" :key="item.uuid"></el-option>
                          </el-select>
                        </el-form-item>
                        <!-- 镜像 -->
                        <el-form-item label="镜像" prop="image" :rules="[{ required: true, message: '镜像不能为空'}]">
                          <el-select v-model="fData.image" placeholder="请选择镜像" filterable clearable>
                            <el-option v-for="item in data.images" :label="item.name" :value="item.uuid" :key="item.id"></el-option>
                          </el-select>
                        </el-form-item>
                      </el-row>
                      <el-row>
                        <template v-if="fData.type !== '微软云'">
                          <!-- 可用区 -->
                          <el-form-item label="可用区" prop="zone_id" :rules="[{ required: true, message: '可用区不能为空'}]">
                            <el-select v-model="fData.zone_id" placeholder="请选择可用区" filterable clearable>
                              <el-option v-for="item in data.zones" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
                            </el-select>
                          </el-form-item>
                        </template>
                        <template v-else>
                          <!-- 订阅 -->
                          <el-form-item label="订阅" prop="subscription_id" :rules="[{ required: true, message: '订阅不能为空'}]">
                            <el-select v-model="fData.subscription_id" placeholder="请选择订阅" @change="changeCloudSelect()" filterable clearable>
                              <el-option v-for="item in data.subscriptions" :label="item.name" :value="item.id" :key="item.id">
                              </el-option>
                            </el-select>
                          </el-form-item>
                          <!-- 资源组 -->
                          <el-form-item label="资源组" prop="resource_group_name" :rules="[{ required: true, message: '资源组不能为空'}]">
                            <el-select v-model="fData.resource_group_name" placeholder="选择资源组" filterable clearable>
                              <el-option v-for="item in data.resources" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid" :key="item.uuid"></el-option>
                            </el-select>
                          </el-form-item>
                        </template>
                      </el-row>
                    </el-form>

        </el-row>
      </el-card>
      <!-- 基础信息 2 -->
      <el-card v-show="cloud.activeStep === 2" class="cld_center upload-form" style="margin-bottom: 5px" shadow="hover">
        <div slot="header" style="height: 10px;display:flex;align-items: center">
          <h4 style="margin: 0;padding: 0">
            <svg-icon icon-class="sure" style="font-size: 32px"/>
            已选基础表单:
          </h4>
        </div>
        <el-row>

                    <el-form ref="cloudAddForm" :model="fData" :inline="true" label-width="80px">
                      <el-row>
                        <!-- 帐户 -->
                        <el-form-item label="帐户" prop="account_id" :rules="[{ required: true}]">
                          <el-select v-model="fData.account_id" :disabled="true">
                            <el-option v-for="item in data.accounts" :label="item.username" :value="item.id" :key="item.id"></el-option>
                          </el-select>
                        </el-form-item>
                      </el-row>
                      <el-row>
                        <!-- 区域 -->
                        <el-form-item label="区域" prop="region_id" :rules="[{ required: true}]">
                          <el-select v-model="fData.region_id" :disabled="true">
                            <el-option v-for="item in data.regions" :label="item.zh_name ? (item.zh_name + '(' + item.name + ')') : item.name" :value="item.uuid" :key="item.uuid"></el-option>
                          </el-select>
                        </el-form-item>
                        <!-- 镜像 -->
                        <el-form-item label="镜像" prop="image" :rules="[{ required: true}]">
                          <el-select v-model="fData.image" :disabled="true">
                            <el-option v-for="item in data.images" :label="item.name" :value="item.uuid" :key="item.id"></el-option>
                          </el-select>
                        </el-form-item>
                      </el-row>
                      <el-row>
                        <template v-if="fData.type !== '微软云'">
                          <!-- 可用区 -->
                          <el-form-item label="可用区" prop="zone_id" :rules="[{ required: true}]">
                            <el-select v-model="fData.zone_id" :disabled="true">
                              <el-option v-for="item in data.zones" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
                            </el-select>
                          </el-form-item>
                        </template>
                        <template v-else>
                          <!-- 订阅 -->
                          <el-form-item label="订阅" prop="subscription_id" :rules="[{ required: true}]">
                            <el-select v-model="fData.subscription_id" :disabled="true">
                              <el-option v-for="item in data.subscriptions" :label="item.name" :value="item.id" :key="item.id">
                              </el-option>
                            </el-select>
                          </el-form-item>
                          <!-- 资源组 -->
                          <el-form-item label="资源组" prop="resource_group_name" :rules="[{ required: true}]">
                            <el-select v-model="fData.resource_group_name" :disabled="true">
                              <el-option v-for="item in data.resources" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid" :key="item.uuid"></el-option>
                            </el-select>
                          </el-form-item>
                        </template>
                      </el-row>
                    </el-form>

        </el-row>
      </el-card>
      <!-- 第一阶段编辑区 -->
      <el-card v-show="cloud.activeStep === 1" class="excelText" shadow="hover">
        <div slot="header" style="height: 30px">
          <h4 style="margin: 0">
            <svg-icon icon-class="exceltext" style="font-size: 32px"/>
            excel文本编辑器:
          </h4>
        </div>
        <div v-if="dlg.cloudMode">
          <monaco-editor @onCodeChange="excelTextChanged" types="text" :codes="excel.code"></monaco-editor>
        </div>
      </el-card>

      <!-- 第二阶段编辑区 -->
      <el-card v-show="cloud.activeStep===2" shadow="hover" :body-style="{padding:'5px'}">
        <div slot="header" style="height: 20px">
          <div style="padding: 0">
            <svg-icon icon-class="settingspro" style="font-size: 32px"/>
            <span style="margin: 0;padding: 0;font-weight: 600">数据调整({{excel.radio1}}):</span>
            <div style="float: right; padding: 3px 0;margin-top: -10px;">
              <el-radio-group v-model="excel.radio1" size="medium">
                <el-radio-button label="预览" icon="el-icon-help">
                  <i class="el-icon-view" style="margin-right: 8px;font-size: 22px"></i>
                  <span style=" font-size: 12px">预览</span>
                </el-radio-button>
                <el-radio-button label="编辑">
                  <i class="el-icon-edit" style="margin-right:8px;font-size: 22px"></i>
                  <span style=" font-size: 12px">编辑</span>
                </el-radio-button>
              </el-radio-group>
            </div>
          </div>
        </div>
        <el-table :data="fData.tDatas" style="width: 100%;margin-top: 5px" :header-cell-style="{ background: '#3498DB',color:'#fff' }" height="580" size="mini" border type="expand">
          <el-table-column align="center" type="expand">
            <template slot-scope="props">
              <div style="display:flex;align-items: center">
                <svg-icon icon-class="remark" style="font-size: 28px;margin-right: 3px;"/>
                <h3>备注</h3>
              </div>
              <el-input type="textarea" v-model="props.row.gparams.remark" :rows="2" placeholder="请输入内容"></el-input>
              <div>
                <el-form label-position="left" label-width="140px" inline class="demo-table-expand">
                  <template v-if="props.row.gconf.supplier === 'aliyun'">
                    <div style="display:flex;margin-top:12px;align-items: center">
                      <svg-icon icon-class="auto" style="font-size: 28px;margin-right: 3px;"/>
                      <h3>时长</h3>
                    </div>
                    <el-row>
                      <el-col :span="6">
                        <el-form-item label="购买时长(月):" :rules="[{ required: (subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('period') !== -1) ? true : false}]">
                          <el-input-number v-model="props.row.gparams.period" style="width: 240px" :min="1" :max="24"></el-input-number>
                          <div v-if="!props.row.gparams.period" style="border-top: 1px solid red;height: 40px;text-align: center;display:flex;align-items: center">
                            <svg-icon icon-class="error" style="font-size:22px;margin-right: 3px;"/>
                            购买时长为空
                          </div>
                        </el-form-item>
                      </el-col>
                      <el-col :span="6">
                        <el-form-item label="自动续费:" :rules="[{ required: (subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('auto_renew') !== -1) ? true : false}]">
                          <el-radio-group v-model="props.row.gparams.auto_renew">
                            <el-radio label="是" border>是</el-radio>
                          </el-radio-group>
                          <div v-if="!props.row.gparams.auto_renew" style="height: 40px;text-align: center;display:flex;align-items: center">
                            <svg-icon icon-class="error" style="font-size:22px;margin-right: 3px;"/>
                            自动续费为空
                          </div>
                        </el-form-item>
                      </el-col>
                    </el-row>
                  </template>
              <div style="display:flex;margin-top:12px;align-items: center">
                <svg-icon icon-class="rollup" style="font-size: 28px;margin-right: 3px;"/>
                <h3>卷设置({{ props.row.gparams.name }})</h3>
              </div>
              <!-- <div> -->
                <!-- <el-form label-position="right" inline class="demo-table-expand" label-width="150px"> -->
                  <el-row>
                    <el-form-item label="os磁盘类型:" :rules="[{ required: (subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('root_volume_type') !== -1) ? true : false}]">
                      <el-select v-model="props.row.gparams.root_volume_type" class="selctInput" placeholder="请选择os磁盘类型" filterable clearable>
                        <el-option v-for="item in data.volumes" :label="item.name" :value="item.id" :key="item.id"></el-option>
                      </el-select>
                      <div v-if="!data.volumes || data.volumes.filter(c=>c.id===props.row.gparams.root_volume_type).length === 0" style="border-top: 1px solid red;height: 40px;text-align: center;display:flex;align-items: center">
                        <svg-icon icon-class="error" style="font-size:22px;margin-right: 3px;"/>
                        没有匹配的os磁盘类型
                      </div>
                      <!--                      <el-input v-model="props.row.gparams.root_volume_type" placeholder="请输入os磁盘类型" size="mini"></el-input>-->
                    </el-form-item>
                    <el-form-item label="os磁盘大小(G):" :rules="[{ required: (subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('root_volume_size') !== -1) ? true : false}]">
                      <el-tooltip class="item" effect="dark" content="os磁盘大小区间(50-200)" placement="top">
                        <el-input-number v-model="props.row.gparams.root_volume_size" placeholder="请输入os磁盘大小" :min="50" :max="200" :step="10" step-strictly></el-input-number>
                      </el-tooltip>
                      <div v-if="!props.row.gparams.root_volume_size" style="border-top: 1px solid red;height: 40px;text-align: center;display:flex;align-items: center">
                        <svg-icon icon-class="error" style="font-size:22px;margin-right: 3px;"/>
                        os磁盘大小为空
                      </div>
                    </el-form-item>
                  </el-row>
                  <el-row>
                    <el-form-item label="磁盘类型:" :rules="[{ required: (subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('ebs_volume_type') !== -1) ? true : false}]">
                      <el-select size="medium" v-model="props.row.gparams.ebs_volume_type" class="selctInput" placeholder="请输入磁盘类型" filterable clearable>
                        <el-option v-for="item in data.volumes" :label="item.name" :value="item.id" :key="item.id"></el-option>
                      </el-select>
                      <div v-if="!props.row.gparams.ebs_volume_type" style="border-top: 1px solid #409EFF;height: 40px;text-align: center;display:flex;align-items: center">
                        <svg-icon icon-class="tips" style="font-size:22px;margin-right: 3px;"/>
                        磁盘类型为空(非必填)
                      </div>
                    </el-form-item>
                    <el-form-item label="磁盘大小(G):" :rules="[{ required: (subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('ebs_volume_size') !== -1) ? true : false}]">
                      <el-input-number v-model="props.row.gparams.ebs_volume_size" placeholder="请输入" :min="50" :max="200" :step="10" step-strictly></el-input-number>
                      <div v-if="!props.row.gparams.ebs_volume_size" style="border-top: 1px solid #409EFF;height: 40px;text-align: center;display:flex;align-items: center">
                        <svg-icon icon-class="tips" style="font-size:22px;margin-right: 3px;"/>
                        磁盘大小为空(非必填)
                      </div>
                    </el-form-item>
                  </el-row>
                </el-form>
              </div>
            </template>
          </el-table-column>
          <el-table-column align="center" type="index" label="#" width="50"></el-table-column>
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('name') !== -1) ? '* 主机名' : '主机名'" prop="name" width="310">
            <template slot-scope="ctScope">
              <div v-if="excel.radio1==='编辑'">
                <el-input v-model="ctScope.row.gparams.name" placeholder="请输入主机名" :disabled="true" :rows="1"></el-input>
              </div>
              <div v-else>
                <span v-if="validateNameTruly(ctScope.row.gparams.name)">
                  <span style="display:flex;flex-direction: column;align-items: start;justify-content: center">
                    <span>不合法主机名: {{ ctScope.row.gparams.name }}</span>
                    <span style="display:flex;align-items: center;justify-content: center">
                      <el-tag type="warning" effect="dark" style="margin-top: 5px;">不得含特殊字符: </el-tag>
                      <template v-for="(item, nInd) in validateName(ctScope.row.gparams.name)">
                        <template v-if="item!==','">
                          <el-tag type="danger" effect="dark" style="margin-left: 2px;margin-top: 5px;" :key="'n_'+nInd">{{ item }}</el-tag>
                        </template>
                      </template>
                    </span>
                  </span>
                </span>
                <span v-else>{{ ctScope.row.gparams.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('start_index') !== -1) ? '* 主机名后缀起始值' : '主机名后缀起始值'" prop="start_index" width="130">
            <template slot-scope="ctScope">
              <el-select v-if="excel.radio1==='编辑'" v-model="ctScope.row.gparams.start_index" class="selctInput" size="medium" allow-create default-first-option placeholder="请输入后缀起始值" clearable>
                <el-option label="1" value="1"></el-option>
                <el-option label="01" value="01"></el-option>
                <el-option label="001" value="001"></el-option>
                <el-option label="0001" value="0001"></el-option>
              </el-select>
              <template v-else>
                <div :style="ctScope.row.gparams.start_index ? '':'border: 1px solid red;text-align: center;color: darkred;'">
                  {{ ctScope.row.gparams.start_index ? ctScope.row.gparams.start_index : "未选择后缀起始值" }}
                </div>
              </template>
            </template>
          </el-table-column>
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('instance_type') !== -1) ? '* 实例类型' : '实例类型'" prop="instance_type" width="300">
            <template slot-scope="ctScope">
              <el-select v-if="excel.radio1==='编辑'" size="medium" v-model="ctScope.row.gparams.instance_type" class="selctInput" placeholder="请选择实例类型" @visible-change="showCloudSelect(ctScope.row, 'instance')" clearable>
                <el-option v-for="item in data.instances"
                  :label="item.name" :value="item.uuid" :key="item.uuid">
                  <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                  <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                </el-option>
              </el-select>
              <template v-else>
                <div :style="ctScope.row.gparams.instance_type ? '':'border: 1px solid red;text-align: center;color: darkred;'">
                  {{ ctScope.row.gparams.instance_type && data.instances.filter(c=>c.id===ctScope.row.gparams.instance_type).length === 0 ? ctScope.row.gparams.instance_type : "未选择实例类型" }}
                </div>
              </template>
            </template>
          </el-table-column>
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('public_ip') !== -1) ? '* 公有ip' : '公有ip'" prop="public_ip" width="90">
            <template slot-scope="ctScope">
              <el-select v-if="excel.radio1==='编辑'" v-model="ctScope.row.gparams.public_ip" class="selctInput" size="medium" placeholder="请选择公有ip">
                <el-option label="是" value="是"></el-option>
                <el-option label="否" value="否"></el-option>
              </el-select>
              <template v-else>{{ ctScope.row.gparams.public_ip }}</template>
            </template>
          </el-table-column>
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('vpc') !== -1) ? '* vpc' : 'vpc'" prop="vpc" width="200">
            <template slot-scope="ctScope">
              <div v-if="excel.radio1==='编辑'">
                <el-select v-model="ctScope.row.gparams.vpc_id" class="selctInput" placeholder="请首先选择vpc" size="medium" @visible-change="showCloudSelect(ctScope.row, 'vpc')" filterable clearable>
                  <el-option v-for="item in ctScope.row.gdata.vpcs" :key="item.uuid" :label="item.name==='' || item.name==='-'?item.uuid:item.name" :value="item.uuid">
                    <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                    <span style="float: right; color: #999; font-size: 13px">    (  uuid:{{ item.uuid }} )</span>
                  </el-option>
                </el-select>
              </div>
              <template v-else>
                <div :style="ctScope.row.gparams.vpc_id ? '':'border: 1px solid red;text-align: center;color: darkred'">
                  {{ ctScope.row.gparams.vpc_id ? ctScope.row.gparams.vpc_id : "未选择vpc" }}
                </div>
              </template>
            </template>
          </el-table-column>
          <!-- 子网只需要订阅,资源组和账户id,vpc-->
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('subnet_id') !== -1) ? '* 选择子网' : '选择子网'" prop="subnet_id" width="200" >
            <template slot-scope="ctScope">
              <div v-if="excel.radio1==='编辑'">
                <el-select v-model="ctScope.row.gparams.subnet_id" class="selctInput" size="medium" placeholder="请选择子网"  @visible-change="showCloudSelect(ctScope.row, 'subnet')" filterable clearable>
                  <el-option v-for="item in ctScope.row.gdata.subnets" :label="item.name" :value="item.uuid" :key="item.uuid">
                    <span style="float: left">
                      {{item.name === '' || item.name === '-' ? item.uuid : item.name}}
                    </span>
                    <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                  </el-option>
                </el-select>
              </div>
              <span v-else>
                <div :style="ctScope.row.gparams.subnet_id ? '':'border: 1px solid red;text-align: center;color: darkred'">
                  {{ ctScope.row.gparams.subnet_id ? ctScope.row.gparams.subnet_id : "未选择子网" }}
                </div>
              </span>
            </template>
          </el-table-column>
          <!-- 安全组只需要订阅,资源组和账户id-->
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('security_group') !== -1) ? '* 安全组' : '安全组'" prop="security_group" width="180">
            <template slot-scope="ctScope">
              <el-select v-if="excel.radio1==='编辑'" v-model="ctScope.row.gparams.security_group" class="selctInput" size="medium" placeholder="请选择安全组"  @visible-change="showCloudSelect(ctScope.row, 'security')" filterable clearable>
                <el-option v-for="item in ctScope.row.gdata.securitys" :label="item.name" :value="item.uuid" :key="item.uuid">
                  <span style="float: left">{{ item.name === '' || item.name === '-' ? item.uuid : item.name }}</span>
                  <span style="float: right; color: #999; font-size: 13px"> ( uuid:{{ item.uuid }} )</span>
                </el-option>
              </el-select>
              <span v-else>
                <div :style="ctScope.row.gparams.security_group ? '':'border: 1px solid red;text-align: center;color: darkred'">
                  {{ ctScope.row.gparams.security_group ? ctScope.row.gparams.security_group : '未选择安全组' }}
                </div>
              </span>
            </template>
          </el-table-column>
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('backend_address_pool_id') !== -1) ? '* 后端LB池' : '后端LB池'" prop="backend_address_pool_id" width="180">
            <template slot-scope="ctScope">
              <template v-if="excel.radio1==='编辑'">
                <el-select size="medium" v-model="ctScope.row.gparams.backend_address_pool_id" class="selctInput"  placeholder="请选择后端LB池" @visible-change="showCloudSelect(ctScope.row, 'backend')" filterable clearable>
                  <el-option v-for="item in ctScope.row.gdata.backendAddress" :label="item.name" :value="item.uuid" :key="item.uuid"></el-option>
              </el-select>
              </template>
              <template v-else>
                <div :style="ctScope.row.gparams.backend_address_pool_id ? '':'border: 1px solid #409EFF;text-align: center;color: darkred'">
                  {{ctScope.row.gparams.backend_address_pool_id ? ctScope.row.gparams.backend_address_pool_id : "未选择后端LB池(非必填)"}}
                </div>
              </template>
            </template>
          </el-table-column>
          <el-table-column align="center" :label="(subValids[fData.supplier] && subValids[fData.supplier].indexOf && subValids[fData.supplier].indexOf('num') !== -1) ? '* 数量(台)' : '数量(台)'" prop="num" width="160">
            <template slot-scope="ctScope">
              <div v-if="excel.radio1==='编辑'">
                <el-tooltip class="item" effect="dark" content="数量区间(1-300)" placement="top">
                  <el-input-number v-model="ctScope.row.gparams.num" size="mini" :min="1" :max="300" label="填写存储"></el-input-number>
                </el-tooltip>
              </div>
              <template v-else>
                <div :style="ctScope.row.gparams.num ? '':'border: 1px solid red;text-align: center;color: darkred;'">
                {{ ctScope.row.gparams.num ? ctScope.row.gparams.num : "数量为空" }}
              </div>
              </template>
            </template>
          </el-table-column>
          <el-table-column align="center" label="操作" prop="remark">
            <template slot-scope="ctScope">
              <el-tooltip class="item" effect="dark" content="将此行设为模板,把vpc,子网,安全组,实例类型.os磁盘大小,os磁盘类型,的参数克隆到其他行" placement="right-start">
                <el-button v-if="ctScope.$index===0" type="primary" icon="el-icon-attract" size="mini" @click="clonebaseResource(ctScope.row)">克隆</el-button>
              </el-tooltip>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

    </el-dialog>
  </div>
</template>

<script>
import monacoEditor from '@/components/page/Tool/monacoEditor'

export default {
  components: { monacoEditor },
  props: {
    detail: Array,
    nodeName: String,
    modelKey: String,
    modelId: String,
    userId: String
  },
  data() {
    return {
      disabled: false,
      form: {
        details: { id: 'details', name: '机器列表', value: '', children: [] },
        remark: { id: 'remark', name: '备注', value: '' }
      },
      // 字段排序
      detailsChildrenParamsSort: [ 'account_id', 'region_id', 'zone_id', 'subscription_id', 'resource_group_name', 'image', 'plateform', 'name', 'remark', 'period', 'auto_renew', 'root_volume_type', 'root_volume_size', 'ebs_volume_type', 'ebs_volume_size', 'start_index', 'instance_type', 'public_ip', 'vpc_id', 'subnet_id', 'security_group', 'backend_address_pool_id', 'num',],
      // group: [],
      cloud: { // 混合云模型下的独立属性
        activeStep: 1, // 当前步骤
      }, // cloud
      data: { //
        accounts: [],
        regions: [],
        zones: [],
        subscriptions: [],
        resources: [],
        images: [],
        volumes: [],
        instances: [],

      },
      groups: [],
      excel: {
        code: '',
        finaltext: [],
        radio1: '预览',
        tableHeader: [],
      },
      fData: {
        type: '', // 新增服务器的临时类型
        inCloud: 0, // 是否云服务
        platform: '',
        supplier: '',
        // 新增服务，头部
        account_id: '',
        region_id: '',
        zone_id: '', // 仅微软云无
        image: '',
        // 新增列表相关
        tDatas: [], // 新增服务列表数据
        subscription_id: '', // 微软云特有
        resource_group_name: '', // 微软云特有
      }, // 
      // children: [],
      plateformClouds: ['阿里云', '谷歌云', '微软云', '腾讯云', '亚马逊云'],
      plateformOptions: [{
          value: '阿里云',
          label: '阿里云(Aliyun)'
        }, {
          value: '谷歌云',
          label: '谷歌云(Gcp)'
        }, {
          value: '微软云',
          label: '微软云(Azure)'
        }, {
          value: '腾讯云',
          label: '腾讯云(Tencent)'
        }, {
          value: '亚马逊云',
          label: '亚马逊云(Aws)'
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
      dlg: {
        selType: false, // 选择服务器类型
        readyCloud: false, // 是否预备混合云模型
        cloudMode: false, // 混合云模型添加
      },
    }
  },
  created() {
    this.getTableHeader();
  },

  methods: {
    /**
     * 准备添加配置
     * 2023-03-10
     */
    readyAddGroup() {
      this.fData.type = '';
      this.dlg.readyCloud = false;
      this.dlg.selType = true;
    }, // readyAddGroup
    /**
     * 打开混合云模式添加窗体
     */
    readyCloudAddGroup() {
      // console.log(` readyCloudAddGroup ... `);
      this.fData.type = '';
      this.dlg.readyCloud = true;
      this.dlg.selType = true;
    }, // readyCloudAddGroup

    /** 添加配置项 */
    handleAddGroup() {
      if (!this.fData.type) {
        this.$message.warning('请先选择平台类型');
        return;
      }
      if (this.dlg.readyCloud) {
        // 混合云模式
        let sup = undefined;
        switch (this.fData.type) {
          case '亚马逊云':
            sup = 'amazon';
            break;
          case '微软云':
            sup = 'azure';
            break;
          case '腾讯云':
            sup = 'tencent';
            break;
          case '谷歌云':
            sup = 'gcp';
            break;
          case '阿里云':
            sup = 'aliyun';
            break;
        }
        this.cloud.activeStep = 1;

        this.excel.code = ' ';
        this.excel.radio1 = '预览';
        this.excel.finaltext = [];

        this.fData.platform = this.fData.type;
        this.fData.supplier = sup;
        this.fData.inCloud = true;

        this.fData.account_id = '';
        this.fData.region_id = '';
        this.fData.zone_id = '';
        this.fData.image = '';
        this.fData.subscription_id = '';
        this.fData.resource_group_name = '';
        this.fData.tDatas = [];

        this.dlg.cloudMode = true;
        this.dlg.readyCloud = false;
        this.dlg.selType = false;
        this.initCloudAcconutList();
        return;
      }
      let type = this.fData.type;
      console.log(` handleAddGroup [${this.fData.type}] ... `);
      this.dlg.selType = false;
      // this.btnStatus = false;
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
        // 增加其他属性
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
      this.dlg.readyCloud = false;
      this.dlg.selType = false;
      if (inCloud) {
        this.initCloudAcconutList(group);
      }
    }, // handleAddGroup

    /**删除配置项 */
    handleDeleItem(index) {
      // if (index != 0) {
        this.groups.splice(index, 1);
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

    /** 提交审核 */
    release() {
      let that = this;
      let check = true;

      if (!check) return;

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
          // 云服务器相关验证处理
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
        })
        if (hasErr) return;
      } else {
        that.$message.warning(`请至少填入一组要创建的主机信息`);
        return;
      }

      // }
      // if (!valve) return;

      // that.form.details.children = that.group;
      that.form.details.children = that.analysisGroups(that.groups);

      let contValue = [{ status: this.nodeName }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }
      console.log(` contValue ... `, JSON.stringify(contValue));
      that.disabled = true;
      that.$post(that.baseURL + that.site.taskExecute + "/" + that.modelId, {
        params: JSON.stringify(contValue),
        uid: that.userId,
      }).then((res) => {
        if (res.code == 0) {
          that.$message.success(res.msg);
          that.disabled = false;
          that.$emit("operating");
        } else {
          that.disabled = false;
          that.$message.error(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });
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
      let isFData = false;
      if (!group) {
        group = {
          gconf: this.fData
        }
        isFData = true;
      }
      const url = `/api/cloud/v1/accounts/setting/?supplier=${group.gconf.supplier}`;
      // let url = `/v1/accounts/setting/?supplier=${group.gconf.supplier}`;
      const that = this;
      this.$proxy.cloud(url).then((res)=>{
        console.log(` proxy cloud [${url}] bak ... `, res);
        if (res.code + '' === '200') {
          // 是有效数据
          if (isFData) {
            that.data.accounts = res.result;
          } else {
            that.$set(group.gdata, 'accounts', res.result);
          }
        }
      });
    }, // initCloudAcconutList

    /**
     * 变更云主机帐号
     */
    changeCloudAccount(group) {
      console.log(` changeCloudAccount ...`);
      let isFData = false;
      if (!group) {
        group = {
          gconf: this.fData
        }
        isFData = true;
      }
      const url = `/api/cloud/v1/resources/regions/?supplier=${group.gconf.supplier}&account_id=${group.gconf.account_id}`;
      const that = this;
      this.$proxy.cloud(url).then((res)=>{
        console.log(` proxy cloud [${url}] bak ... `, res);
        if (res.code + '' === '200') {
          // 是有效数据
          if (isFData) {
            that.data.regions = res.result;
          } else {
            that.$set(group.gdata, 'regions', res.result);
          }
        }
      });
    }, // changeCloudAccount
    /**
     * 变更云主机帐号区域
     */
    changeCloudSelect(group) {
      console.log(` changeCloudSelect ...`);
      let isFData = false;
      if (!group) {
        group = {
          gconf: this.fData
        }
        isFData = true;
      }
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
              if (isFData) {
                that.data.zones = res.result.zones;
              } else {
                that.$set(group.gdata, 'zones', res.result.zones);
              }
            }
            if (res.result.images) {
              if (isFData) {
                that.data.images = res.result.images;
              } else {
                that.$set(group.gdata, 'images', res.result.images);
              }
            }
            if (res.result.subscription_id) {
              if (isFData) {
                that.data.subscriptions = res.result.subscription_id;
              } else {
                that.$set(group.gdata, 'subscriptions', res.result.subscription_id);
              }
            }
            if (res.result.resource_group) {
              if (isFData) {
                that.data.resources = res.result.resource_group;
              } else {
                that.$set(group.gdata, 'resources', res.result.resource_group);
              }
            }
            if (res.result.volume_type) {
              if (isFData) {
                that.data.volumes = res.result.volume_type;
              } else {
                that.$set(group.gdata, 'volumes', res.result.volume_type);
              }
            }
            if (res.result.instance_type) {
              if (isFData) {
                that.data.instances = res.result.instance_type;
              } else {
                that.$set(group.gdata, 'instances', res.result.instance_type);
              }
            }
            if (res.result.vpc) {
              if (group && group.gdata) {
                that.$set(group.gdata, 'vpcs', res.result.vpc);
              }
            }
            if (res.result.subnet) {
              if (group && group.gdata) {
                that.$set(group.gdata, 'subnets', res.result.subnet);
              }
            }
            if (res.result.security_group) {
              if (group && group.gdata) {
                that.$set(group.gdata, 'securitys', res.result.security_group);
              }
            }
            if (res.result.backend_address_pool) {
              if (group && group.gdata) {
                that.$set(group.gdata, 'backendAddress', res.result.backend_address_pool);
              }
            }
          }
        }
      });
    }, // changeCloudSelect

    /**
     * 部分选项选择前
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
          subnet: ['vpc_id', 'zone_id'],
          security: ['vpc_id', 'region_id'],
          // instance: [''],
          backend: ['vpc_id'],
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
          backend: ['vpc_id'],
        },
        gcp: {
          vpc: [],
          subnet: ['zone_id', 'vpc_id'],
          security: ['region_id', 'vpc_id'],
          // instance: [''],
          backend: ['region_id', 'vpc_id'],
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
              if (gpInd === pKey) {
                params[pKey] = group.gparams[gpInd];
                break;
              }
              let gp = group.gparams[gpInd];
              if (gp.id === pKey) {
                params[pKey] = gp.value;
                break;
              }
            }
          }
          if (!params[pKey]) {
            // 不存在目标属性的值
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
            // 备选数据返回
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
    changeStep(step) {
      if (step === 2) {
        // this.$refs.setp1Form.ValidateFormValue()
        // const formValue = this.$refs.setp1Form.getValue()
        // if (formValue) {
        //   this.currentUploadForm = formValue
        //   await this.getChoicesList()
        // }
        let subVal = this.subValids[this.fData.supplier];

        let errKey = '';
        for (const fKey in this.fData) {
          // console.log(` fData[${fKey}] `, this.fData[fKey])
          if (subVal.indexOf(fKey) !== -1) {
            if (this.fData[fKey] === '') {
              switch(fKey) {
                case 'account_id':
                  errKey = '账户';
                  break;
                case 'region_id':
                  errKey = '区域';
                  break;
                case 'zone_id':
                  errKey = '可用区';
                  break;
                case 'image':
                  errKey = '镜像';
                  break;
                case 'subscription_id':
                  errKey = '订阅';
                  break;
                case 'resource_group_name':
                  errKey = '资源组';
                  break;
              }
            }
          }
        }
        if (errKey) {
          this.$message({
            message: `请填写表单中:${errKey}`,
            type: 'warning'
          });
          return;
        }
        if (JSON.parse(JSON.stringify(this.excel.finaltext)).length >= 1) {
          const newValueobj = {
            region_id: this.fData.region_id,
            zone_id: this.fData.zone_id,
            account_id: this.fData.account_id,
            image: this.fData.image,
            resource_group_name: this.fData.resource_group_name,
            subscription_id: this.fData.subscription_id,
            upload: JSON.parse(JSON.stringify(this.excel.finaltext)),
          }
          console.log(` ready excel data ... `, newValueobj);
          const that = this;
          this.uploadOne(newValueobj, ()=>{
            console.log(` uploadOne over ... `);
            that.cloud.activeStep = step;
          });
          return;
        } else {
          this.$message({
            message: "excel表格数据不合规,请查看填写规则,并重新尝试!",
            type: 'warning'
          });
          return
        }
      }

      if (step === 3) {
        let valids = this.subValids[this.fData.supplier];
        if (!valids) {
          valids = [];
        }
        let groups = [];
        for (let i = 0; i < this.fData.tDatas.length; i++) {
          let params = this.fData.tDatas[i].gparams;
          const keyList = Object.keys(params);
          console.log(` this.excel.tableHeader ... `, keyList, JSON.stringify(this.excel.tableHeader));
          let gparams = [];
          for (const key of keyList) {
            switch (key) {
              // case 'app':
              //   break;
              case 'name':
                gparams.push({id: 'name', name: '主机名', value: params[key]});
                break;
              case 'remark':
                gparams.push({id: 'remark', name: '备注', value: params[key]});
                break;
              case 'period': // add
                if (this.fData.supplier === 'aliyun') {
                  gparams.push({id: 'period', name: '购买时长', value: params[key]});
                }
                break;
              case 'auto_renew': // add
                if (this.fData.supplier === 'aliyun') {
                  gparams.push({id: 'auto_renew', name: '自动续费', value: params[key]});
                }
                break;
              case 'root_volume_type':
                gparams.push({id: 'root_volume_type', name: 'os磁盘类型', value: params[key]});
                break;
              case 'root_volume_size':
                gparams.push({id: 'root_volume_size', name: 'os磁盘大小(G)', value: params[key], placeholder: 'os磁盘大小区间(50-200)'});
                break;
              case 'ebs_volume_type': // add
                gparams.push({id: 'ebs_volume_type', name: '磁盘类型', value: params[key]});
                break;
              case 'ebs_volume_size':
                gparams.push({id: 'ebs_volume_size', name: '磁盘大小(G)', value: params[key], placeholder: '磁盘大小区间(50-200)'});
                break;
              case 'start_index':
                gparams.push({id: 'start_index', name: '主机名后缀起始值', value: params[key]});
                break;
              case 'instance_type':
                gparams.push({id: 'instance_type', name: '实例类型', value: params[key]});
                break;
              case 'public_ip':
                gparams.push({id: 'public_ip', name: '公有ip', value: params[key]});
                break;
              case 'vpc_id':
                gparams.push({id: 'vpc_id', name: 'vpc', value: params[key]});
                break;
              case 'subnet_id':
                gparams.push({id: 'subnet_id', name: '子网', value: params[key]});
                break;
              case 'security_group':
                gparams.push({id: 'security_group', name: '安全组', value: params[key]});
                break;
              case 'backend_address_pool_id':
                gparams.push({id: 'backend_address_pool_id', name: '后端LB池', value: params[key]});
                break;
              case 'num':
                gparams.push({id: 'num', name: '创建数量', value: params[key], placeholder: '创建数量（1~300）'});
                break;
              //////////////////////
              case 'account_id':
                switch(this.fData.supplier) {
                  case 'amazon':
                    gparams.push({id: 'account_id', name: 'aws帐户', value: params[key]});
                    break;
                  case 'azure':
                    gparams.push({id: 'account_id', name: 'azure帐户', value: params[key]});
                    break;
                  case 'tencent':
                    gparams.push({id: 'account_id', name: 'tencent帐户', value: params[key]});
                    break;
                  case 'gcp':
                    gparams.push({id: 'account_id', name: 'gcp帐户', value: params[key]});
                    break;
                  case 'aliyun':
                    gparams.push({id: 'account_id', name: 'alyun帐户', value: params[key]});
                    break;
                  default:
                    gparams.push({id: 'account_id', name: '帐户', value: params[key]});
                    break;
                }
                break;
              case 'region_id':
                gparams.push({id: 'region_id', name: '区域', value: params[key]});
                break;
              case 'image':
                gparams.push({id: 'image', name: '镜像', value: params[key]});
                break;
              ///////
              case 'zone_id':
                if (this.fData.supplier !== 'azure') {
                  gparams.push({id: 'zone_id', name: '可用区', value: params[key]});
                }
                break;
              case 'resource_group_name':
                if (this.fData.supplier === 'azure') {
                  gparams.push({id: 'resource_group_name', name: '资源组', value: params[key]});
                }
                break;
              case 'subscription_id':
                if (this.fData.supplier === 'azure') {
                  gparams.push({id: 'subscription_id', name: '订阅', value: params[key]});
                }
                break;
            }

            if (params[key] === '') {
              if (key === 'resource_group_name' || key === 'subscription_id') {
                if (this.fData.supplier !== 'azure') {
                  // 不是微软云，进行下一个
                  continue;
                }
              }
              if (key === 'zone_id') {
                if (this.fData.supplier === 'azure') {
                  // 是微软云，进行下一个
                  continue;
                }
              }
              if (key === 'period') {
                if (this.fData.supplier === 'aliyun') {
                  this.$message({
                    message: `第${i + 1}行的时长不能为空`,
                    type: 'warning'
                  });
                  return;
                }
              }
              if (key === 'auto_renew') {
                if (this.fData.supplier === 'aliyun') {
                  this.$message({
                    message: `第${i + 1}行的自动续费不能为空`,
                    type: 'warning'
                  });
                  return;
                }
              }
              if (valids.indexOf(key) !== -1) {
                const lableItem = this.excel.tableHeader.filter(a => a.value === key)[0];
                console.log(` null lableItem [${key}] ... `, lableItem);
                // 需要有值得
                this.$message({
                  message: `第${i + 1}行的${lableItem.lable}不能为空`,
                  type: 'warning'
                });
                return;
              }
              const lableItem = this.excel.tableHeader.filter(a => a.value === key)[0];
              console.log(` null lableItem [${key}] ... `, lableItem);
              if (lableItem && lableItem.value !== 'backend_address_pool_id' && lableItem.value !== 'ebs_volume_type' && lableItem.value !== 'ebs_volume_size') {
                console.log("this.lableItem", lableItem);
                this.$message({
                  message: `第${i + 1}行的${lableItem.lable}不能为空`,
                  type: 'warning'
                });
                return
              }
            }
          }
          gparams.push({ id: 'plateform', name: '平台', value: this.fData.platform, tag: true });
          // 对gparams进行排序
          const that = this;
          gparams.sort(function(gp1, gp2){
            let ind1 = that.detailsChildrenParamsSort.indexOf(gp1.id);
            let ind2 = that.detailsChildrenParamsSort.indexOf(gp2.id);
            if (ind1 === -1 || ind2 === -1) {
              // 问题字段
              return -999;
            }
            return ind1 - ind2;
          });

          groups.push({
            gconf: this.fData.tDatas[i].gconf,
            gdata: {
              accounts: [ ...this.data.accounts ],
              regions: [ ...this.data.regions ],
              zones: [ ...this.data.zones ],
              subscriptions: [ ...this.data.subscriptions ],
              resources: [ ...this.data.resources ],
              images: [ ...this.data.images ],
              volumes: [ ...this.data.volumes ],
              instances: [ ...this.data.instances ],
              ...this.fData.tDatas[i].gdata,
            },
            gparams: gparams,
          });
        }
        this.groups = this.groups.concat(groups);
        // const newValueobj = {
        //   instances: JSON.parse(JSON.stringify(params)),
        // }
        // 二次修改后的提交
        console.log(` this.groups ... `, this.groups, this.fData);
        this.dlg.cloudMode = false;
        return;
      }
      // this.cloud.activeStep = step;
    }, // changeStep

    uploadOne(data, bakFun) {
      const url = '/api/cloud/v1/instances/instance/bulk_validation';
      const that = this;
      this.$proxy.cloudPost(url, data).then((res)=>{
        console.log(` proxy cloudPost [${url}] bak ... `, res);
        if (res.code + '' === '200') {
          if (res.result) {
            let datas = res.result;
            let tDatas = [];
            datas.forEach((rd)=>{
              // FIXME:
              if (!rd['ebs_volume_type']) {
                rd['ebs_volume_type'] = '';
              }
              if (!rd['backend_address_pool_id']) {
                rd['backend_address_pool_id'] = '';
              }
              if (that.fData.supplier === 'aliyun') {
                if (!rd['period']) {
                  rd['period'] = '';
                }
                if (!rd['auto_renew']) {
                  rd['auto_renew'] = '';
                }
              }
              let d = {
                gconf: {
                  inCloud: that.fData.inCloud,
                  platform: that.fData.type,
                  supplier: that.fData.supplier,
                  account_id: that.fData.account_id,
                  region_id: that.fData.region_id,
                  zone_id: that.fData.zone_id,
                  image: that.fData.image,
                  subscription_id: that.fData.subscription_id,
                  resource_group_name: that.fData.resource_group_name,
                },
                gdata: {}, // 相关独立数据
                gparams: rd,

              };
              tDatas.push(d);

            });
            that.fData.tDatas = tDatas;
          }
        }
        bakFun();
      });
    },

    excelTextChanged(text) {
      console.log("excelTextChanged text", text)
      this.excel.code = text
      this.ExcelToJson(text)
    },
    // excel转JSon
    ExcelToJson(text) {
      try {
        const strList = text.split("\r\n").filter(item => item.length > 0) //筛选出有效的数据
        // this.jsonKey = strList.shift()  // 中文表头
        const jsonKey = strList.shift()   // json的key,英文
        const tableData = []
        // console.log('strList----------->', strList)
        console.log('strList jsonKey----------->', strList, jsonKey)

        // 外循环行数
        for (let i = 0; i < strList.length; i++) {
          let item = {}
          // 保证每一行不为空
          // console.log("strList[i]--->", strList[i], strList[i].length, strList[i].trim().length)
          if (strList[i].trim().length > 0) {
            const strListLine = strList[i].split("\t")
            const jsonKeyList = jsonKey.split("\t");
            // 如果某一行的个数和标题个数不匹配
            if (jsonKeyList.length !== strListLine.length) {
              this.$message({
                message: `文本编辑器中第${i + 3}行数据有误,请确定该行数据个数与标题的个数相等!`,
                type: 'warning',
                duration: 5000,
              });
            }
            // 内循环列数
            for (let j = 0; j < jsonKeyList.length; j++) {
              // console.log(' strListLine[j]', strListLine[j])
              const comparaValue = this.excel.tableHeader.filter(a => a.lable === jsonKeyList[j])
              // console.log('comparaValue----------->',comparaValue)
              if (comparaValue[0]) {
                // console.log('comparaValue----------->', comparaValue[0].value)
                const keyname = comparaValue[0].value
                if (keyname !== 'start_index') {
                  // 如果是数字就转换,不是数字就为字符
                  item[keyname] = isNaN(Number(strListLine[j])) ? strListLine[j] : Number(strListLine[j])
                } else {
                  item[keyname] = strListLine[j]
                }

              }
            }
          }
          //
          if (Object.keys(item).length > 0) {
            tableData.push(item)
          }
        }
        //
        console.log("tableData", tableData)
        this.excel.finaltext = JSON.parse(JSON.stringify(tableData))
        console.log("excel.finaltext", JSON.parse(JSON.stringify(this.excel.finaltext)))
      } catch (e) {
        console.log(e)
        this.$message({
          message: "粘贴excel数据有误,请检查格式后,在重新粘贴",
          type: 'warning'
        });
      }
      // this.tableDataPerView = tableData
    },

    getTableHeader() {
      const that = this;
      const url = '/api/cloud/v1/instances/instance/table_header';
      this.$proxy.cloud(url).then((res)=>{
        console.log(`bak cloud [${url}] ... `, res);
        if (res.code + '' === '200') {
          if (res.result) {
            that.excel.tableHeader = res.result;
          }
        }
      });
    }, // getTableHeader

    validateNameTruly(value) {
      const param = ['~', '!', '@', '#', '$', "%", "^", '&', "*", "(", ")", "=", "+", "_", "[", "]", "{", "}", "\\", "|", ";", ":", "'", "\" ,", "<", ">", "/", "?", ".", ","]
      for (let i of param) {
        if (value.includes(i)) {
          return true
        }
      }
      return false
    },
    validateName(value) {
      const param = ['~', '!', '@', '#', '$', "%", "^", '&', "*", "(", ")", "=", "+", "_", "[", "]", "{", "}", "\\", "|", ";", ":", "'", "\" ,", "<", ">", "/", "?", ".", ","]
      let includesParam = []
      for (let i of param) {
        if (value.includes(i)) {
          includesParam.push(i)
        }
      }
      if (includesParam.length > 0) {
        return `${includesParam}`
      } else {
        return value
      }
    },

    /**
     * FIXME: 下载混合云创建模板文件
     */
    downExcel() {
      const that = this
      const url = `/api/cloud/v1/instances/instance/template?supplier=${this.fData.supplier}`;
      this.$proxy.cloudBlob(url).then((res)=>{
        let d = new Date();
        let name = `${that.fData.supplier}_模板_${that.$moment(d).format('YYYYMMDDHHmmssSSS')}`;
        console.log(` bak cloudBlob [${url}] -> [${name}] ... `, res);

      });
    }, // downExcel

    downSaveExcel(res, name) {
      const blob = new Blob([res], {type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8"});
      const elink = document.createElement("a")
      elink.download = name + '.xlsx'
      elink.style.display = "none"
      elink.href = URL.createObjectURL(blob)
      document.body.appendChild(elink)
      elink.click()
      URL.revokeObjectURL(elink.href)
      document.body.removeChild(elink)
    },
    
  }
}
</script>

<style lang="scss">
.drawer-body {
  .ready_add_group {
    .el-divider--horizontal {
      margin: 12px auto;
    }
    .el-dialog__body {
      h4 {
        font-size: 16px !important;
      }
      h5 {
        margin-bottom: 6px;
        font-size: 14px !important;
      }
    }
  }
}
#cld_dlg {
  .el-form {
    .el-row {
      margin: 0 auto;
      width: 1000px;
      display: flex;
      .el-form-item {
        flex: 1;
      }
      .el-form-item__content {
        width: calc(100% - 100px);
        .el-select {
          width: 100%;
        }
      }
    }
  }
  .el-table__expanded-cell {
    padding: 12px 24px !important;
  }
  .demo-table-expand {
    .el-row {
      width: 100% !important;
    }
  }
}
</style>

<style lang="scss" scoped>
.upload-button {
  display: inline-block;
  margin: 0 10px;
}
.domain-alert {
  margin-bottom: 10px;
}
.overflow {
  border-top: 1px solid #f6f6f6;
  border-bottom: 1px solid #f6f6f6;
  margin-bottom: 10px;
  padding-top: 16px;
  max-height: 540px;
  overflow: auto;
}
.parent {
  display: flex;
  flex-flow: wrap;
  justify-content: space-between;
}
.child {
  flex: 0 0 49%;
}
.relative {
  position: relative;
}
.table {
  border-collapse: collapse;
  margin-bottom: 16px;
  td {
    padding: 8px;
    border: 1px solid #dfe6ec;
  }
  .td {
    font-size: 13px;
    text-align: left;
    background-color: #eef1f6;
  }
  .tag {
    color: red;
    padding: 0 2px;
  }
}
.select-width, .table-width {
  width: 100%;
}
.td-width {
  width: 102px;
}
.index-icon {
  width: 20px;
  height: 20px;
  color: #33bdc4;
  line-height: 20px;
  text-align: center;
  border: 1px solid #33bdc4;
  border-radius: 50%;
  position: absolute;
  top: -10px;
  left: 0;
  z-index: 9;
}
.delete-icon {
  cursor: pointer;
  color: red;
  font-size: 24px;
  position: absolute;
  top: -18px;
  right: 0;
  z-index: 9;
}
.error-text {
  color: #f5365c;
}
#cld_dlg {
  .cld_center {
    margin: 0 10px;
  }
  .cld_btn {
    float: right;
    margin-top: 10px;
  }
}

</style>