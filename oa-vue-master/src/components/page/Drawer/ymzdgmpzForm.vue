<template>
  <div class="drawer-body">
    <!-- 域名自动购买及自动配置流程 -->
    <!-- 三期大改：2023-08-13  -->
    <div class="button-header">
      <el-row :gutter="10">
        <el-col :span="10">
          <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
          <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
                     @click="release">发 布
          </el-button>
        </el-col>
      </el-row>
    </div>

    <div class="table-main">
      <el-row :gutter="24">
        <el-col :span="12"><!-- TODO: 左边开始 -->
          <div class="table-main-left">
            <div class="table-main-header-title">{{ header }}</div>

            <table class="table table-width">
              <tbody>

              <tr>
                <td class="td td-width"><span class="tag">*</span>流程标题</td>
                <td>
                  <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit"></el-input>
                </td>
              </tr>

              <tr><!-- 配置应用选择 -->
                <td class="td td-width"><span class="tag">*</span>项目</td>
                <td>
                  <el-select v-model="tempForm.confProject" size="small" class="select-width" placeholder="请选择项目"
                             @change="chagneConfProject" filterable clearable>
                    <el-option v-for="item in confProjects" :label="item.projectName+'-'+item.branch+'-'+item.env"
                               :value="item.id" :key="item.id"></el-option>
                  </el-select>
                </td>
              </tr>

              <template v-if="tempForm.confJenkins">

                <tr>
                  <td class="td td-width">git路径选择</td>
                  <td>
                    <div style="width: 100%; max-height: 480px; overflow: auto;">
                      <el-tree :data="tempForm.gitPathTreeData" :props="tempForm.gitPathTreeProps" :load="loadGitPath"
                               lazy @node-click="selGitPath"></el-tree>
                    </div>
                  </td>
                </tr>

                <tr>
                  <td class="td td-width">{{ form.gitPath.name }}</td>
                  <td>
                    <el-input placeholder="请通过“git路径选择”选取" v-model="form.gitPath.value" size="small" disabled
                              clearable></el-input>
                  </td>
                </tr>

                <tr><!-- 配置应用对应的应用名 -->
                  <td class="td td-width">{{ form.app.name }}</td>
                  <td>
                    <el-input placeholder="请先选择项目" v-model="form.app.value" size="small" disabled></el-input>
                  </td>
                </tr>

                <!-- 配置信息 -->
                <template v-for="(itemOP, pInd) in tempForm.confJenkins">
                  <tr :key="'jp_' + pInd">
                    <td class="td td-width">
                      {{ itemOP.name }}
                    </td>
                    <td>
                      <template v-if="itemOP.type === 'StringParameterDefinition'">
                        <el-input size="small" v-model="tempForm.jenkinsFData[itemOP.name]"
                                  :placeholder="itemOP.description"></el-input>
                        <span v-if="itemOP.name === 'version'" style="color:#F56C6C">{{ itemOP.description }}</span>
                        <span v-else style="color:#a2a2a2">{{ itemOP.description }}</span>
                      </template>
                      <template v-else-if="itemOP.type === 'ChoiceParameterDefinition'">
                        <el-select v-model="tempForm.jenkinsFData[itemOP.name]" :placeholder="itemOP.description"
                                   filterable>
                          <el-option v-for="i in itemOP.choices" :key="i" :value="i">{{ i }}</el-option>
                        </el-select>
                        <span style="color:#a2a2a2">{{ itemOP.description }}</span>
                      </template>
                      <template v-else-if="itemOP.type === 'PT_CHECKBOX'||itemOP.type === 'PT_SINGLE_SELECT'">
                        <div>
                          <el-checkbox v-model="tempForm.allCheck[itemOP.name]"
                                       @change="handleCheckAll(itemOP.name,itemOP.choices)">
                            全选
                          </el-checkbox>
                        </div>
                        <el-checkbox-group v-model="tempForm.jenkinsFData[itemOP.name]"
                                           @change="(vals)=>{selectJobNodes(itemOP.name, vals)}">
                          <el-checkbox v-for="(i, cInd) in itemOP.choices" :label="i" :key="cInd"></el-checkbox>
                        </el-checkbox-group>
                        <span style="color:#a2a2a2">{{ itemOP.description }}</span>
                      </template>
                      <template v-else-if="itemOP.type === 'BooleanParameterDefinition'">
                        <el-switch v-model="tempForm.jenkinsFData[itemOP.name]">
                        </el-switch>
                        <span style="color:#a2a2a2">{{ itemOP.description }}</span>
                      </template>
                      <template v-else-if="itemOP.type === 'PT_RADIO'">
                        <el-radio-group v-model="tempForm.jenkinsFData[itemOP.name]">
                          <el-radio v-for="(i, cInd) in itemOP.choices" :label="i" :key="cInd">{{ i }}</el-radio>
                        </el-radio-group>
                        <div style="color:#a2a2a2">{{ itemOP.description }}</div>
                      </template>

                    </td>
                  </tr>
                </template>

              </template>

              <tr class="tr"><!-- 供应商相关 -->
                <td class="td td-width">
                  <span class="tag">*</span>
                  {{ form.vendors.name }}
                </td>
                <td>
                  <el-row>
                    <el-col :span="8">
                      <el-select v-model="form.vendors.value" class="select-width" size="small" placeholder="请选择供应商"
                                 @change="supplierChange" filterable clearable>
                        <el-option v-for="dsItem in domainSuppliers" :label="dsItem.vendor" :value="dsItem.vendor"
                                   :key="dsItem.id"></el-option>
                      </el-select>
                    </el-col>
                    <el-col :span="16">
                      <el-select v-model="form.vendorsAccount.value" class="select-width" size="small"
                                 :placeholder="form.vendors.value ? ('请选择'+form.vendorsAccount.name) : '请先选择供应商'"
                                 filterable clearable>
                        <template v-if="form.vendors.value">
                          <el-option v-for="dsaItem in supplierAccount" :label="dsaItem.account"
                                     :value="dsaItem.account" :key="dsaItem.id"></el-option>
                        </template>
                      </el-select>
                    </el-col>
                  </el-row>
                </td>
              </tr>

              <tr class="tr"><!-- 托管商相关 -->
                <td class="td">
                  <span class="tag">*</span>
                  {{ form.hoster.name }}
                </td>
                <td>
                  <el-row>
                    <el-col :span="8">
                      <el-select v-model="form.hoster.value" class="select-width" size="small" placeholder="请选择托管商"
                                 @change="hostersrChange" filterable clearable>
                        <el-option v-for="dhItem in domainHosters" :label="dhItem.vendor" :value="dhItem.vendor"
                                   :key="dhItem.id"></el-option>
                      </el-select>
                    </el-col>
                    <el-col :span="16">
                      <el-select v-model="form.hosterAccount.value" class="select-width" size="small"
                                 :placeholder="form.hoster.value ? ('请选择'+form.hosterAccount.name) : ('请先选择托管商')"
                                 filterable clearable>
                        <template v-if="form.hoster.value">
                          <el-option v-for="dhaItem in hostersAccount" :label="dhaItem.account" :value="dhaItem.account"
                                     :key="dhaItem.id"></el-option>
                        </template>
                      </el-select>
                    </el-col>
                  </el-row>
                </td>
              </tr>

              <!-- 添加NS -->
              <template>
                <tr class="tr">
                  <td class="td" :rowspan="form.domainNS.arrLen >= 4 ? 4 : form.domainNS.arrLen">
                    <span class="tag">*</span>
                    {{ form.domainNS.name }}
                  </td>
                  <td>
                    <el-input v-model="form.domainNS.arrObj[0]"
                              :style="form.domainNS.arrLen > 2 ? 'width:calc(100% - 48px);margin-right:12px;' : ''"
                              size="small" suffix-icon="el-icon-edit" placeholder="请输入NS，结尾不需要加点！"></el-input>
                    <template v-if="form.domainNS.arrLen > 2">
                      <el-tooltip effect="dark" content="删除 第1个 NS" placement="top">
                        <el-button size="small" type="primary" icon="el-icon-minus" plain @click="delNS(0)"
                                   circle></el-button>
                      </el-tooltip>
                    </template>
                  </td>
                </tr>
                <template v-if="form.domainNS.arrLen > 1">
                  <tr v-for="dnInd in (form.domainNS.arrLen - 1)" class="tr" :key="'dn_' + dnInd">
                    <td>
                      <template v-if="form.domainNS.arrLen < 4 && (dnInd + 1 === form.domainNS.arrLen)">
                        <el-tooltip effect="dark" content="新增一个NS" placement="top">
                          <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus" plain
                                     @click="addNS()" circle></el-button>
                        </el-tooltip>
                      </template>
                      <el-input v-model="form.domainNS.arrObj[dnInd]"
                                :style="form.domainNS.arrLen >= 4 ? 'width:calc(100% - 48px);margin-right:12px;' : (form.domainNS.arrLen <= 2 ? 'width:calc(100% - 48px);' : (dnInd + 1 === form.domainNS.arrLen ? 'width:calc(100% - 92px);margin-right:12px;' : 'width:calc(100% - 48px);margin-right:12px;'))"
                                size="small" suffix-icon="el-icon-edit" placeholder="请输入NS，结尾不需要加点！"></el-input>
                      <template v-if="form.domainNS.arrLen > 2">
                        <el-tooltip effect="dark" :content="`删除 第${dnInd + 1}个 NS`" placement="top">
                          <el-button size="small" type="primary" icon="el-icon-minus" plain @click="delNS(dnInd)"
                                     circle></el-button>
                        </el-tooltip>
                      </template>
                    </td>
                  </tr>
                </template>
              </template>

              <tr><!-- isApproved -->
                <td class="td td-width">
                  <span class="tag">*</span>
                  {{ form.isApproved.name }}
                </td>
                <td>
                  <el-radio-group v-model="form.isApproved.value" class="select-width" size="small"
                                  @change="hanleApproved">
                    <el-radio :label="true">需要</el-radio>
                    <el-radio :label="false">不需要</el-radio>
                  </el-radio-group>
                </td>
              </tr>

              <tr><!-- sourceRemark -->
                <td class="td td-width">{{ form.sourceRemark.name }}</td>
                <td>
                  <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.sourceRemark.name"
                            v-model="form.sourceRemark.value"></el-input>
                </td>
              </tr>

              </tbody>
            </table>
          </div><!-- TODO: 需要整改的逻辑 -->

          <!-- TODO: 原始保留 -->
          <div class="table-main-item">
            <table class="table">
              <tbody>
              <tr class="tr">
                <td class="td td-width">{{ form.upload.name }}</td>
                <td class="upload">
                  <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                             :http-request="uploadFile" multiple :limit="10" ref="upload" :on-change="handleUploadChang"
                             :on-remove="handleUploadRemove">
                    <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading">
                      {{ uploadText }}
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

          <!-- TODO: 原始保留 -->
          <div class="table-main-item">
            <table class="table">
              <thead>
              <tr>
                <th class="th">不接入WAF域名类型</th>
                <th class="th">不接入WAF项目</th>
              </tr>
              </thead>
              <tbody>
              <tr>
                <td>
                  <p>1、非生产环境类域名</p>
                  <p>2、代理域名</p>
                  <p>3、二级防封域名</p>
                  <p>4、短链接域名</p>
                  <p>5、APP下载包域名</p>
                  <p>6、静态资源域名</p>
                </td>
                <td>
                  <p>1、B端域名</p>
                  <p>2、BFW域名</p>
                </td>
              </tr>
              </tbody>
            </table>
          </div>

          <!-- TODO: 原始保留 -->
          <div class="table-main-item">
            <table class="table">
              <thead>
              <tr>
                <th class="th">CDN厂商</th>
                <th class="th">可接入域名类型</th>
                <th class="th">禁止接入域名类型</th>
                <th class="th">特殊注意</th>
              </tr>
              </thead>
              <tbody>
              <tr>
                <td class="td">云盾</td>
                <td>所有域名均可接入</td>
                <td>无</td>
                <td>
                  <p>1、代理域名只接入云盾</p>
                  <p>2、可接入需要配置鉴权域名</p>
                </td>
              </tr>
              <!-- <tr>
									<td class="td">腾讯CDN</td>
									<td>API域名、静态资源域名等备案域名</td>
									<td>非备案域名</td>
									<td>可回源高端口</td>
								</tr> -->
              <!-- <tr>
									<td class="td">阿里云CDN</td>
									<td>API域名、静态资源域名等备案域名</td>
									<td>非备案域名</td>
									<td>不可回源高端口</td>
								</tr> -->
              <!-- <tr>
									<td class="td">DDOS高防(国际)</td>
									<td>核心域名(每个项目各类型域名最多只能接入5条)</td>
									<td>
										<p>1、静态资源域名</p>
										<p>2、回源到oss的域名</p>
										<p>3、需要配置鉴权的域名</p>
										<p>4、源站必须支持https协议(证书复用接入)</p>
										<p>5、大流量域名</p>
										<p>6、二级防封域名</p>
										<p>7、短连接域名</p>
										<p>8、代理域名</p>
									</td>
									<td></td>
								</tr> -->
              <!-- <tr>
									<td class="td">INCAPSULA</td>
									<td>核心域名</td>
									<td>
										<p>1、静态资源域名</p>
										<p>2、回源到oss的域名</p>
										<p>3、需要配置鉴权的域名</p>
										<p>4、源站必须支持https协议(证书复用接入)</p>
										<p>5、大流量域名</p>
										<p>6、二级防封域名</p>
										<p>7、短连接域名</p>
										<p>8、代理域名</p>
									</td>
									<td></td>
								</tr> -->
              <!-- <tr>
									<td class="td">sky301</td>
									<td>仅被墙域名</td>
									<td></td>
									<td></td>
								</tr> -->
              <!-- <tr>
									<td class="td">http301</td>
									<td>仅被墙域名</td>
									<td></td>
									<td></td>
								</tr> -->
              </tbody>
            </table>
          </div>

        </el-col><!-- TODO: 左边结束 -->

        <el-col :span="12">

          <div class="table-main-right">
            <table class="table child tr-bg relative">
              <tr><!-- domainType -->
                <td class="td td-width">
                  <span v-if="domainForm['domainType'].tag" class="tag">*</span>
                  {{ domainForm['domainType'].name }}
                </td>
                <td>
                  <el-select v-model="domainForm['domainType'].value" size="small" class="select-width"
                             :placeholder="'请选择' + domainForm['domainType'].name"
                             @change="handleChangeDomain(domainForm['domainType'].value)" filterable clearable>
                    <el-option v-for="dtItem in domainTypeOptions" :label="dtItem.label" :value="dtItem.value"
                               :key="dtItem.value"></el-option>
                  </el-select>
                </td>
              </tr>

              <tr><!-- safeArea -->
                <td class="td td-width">
                  <span v-if="domainForm['safeArea'].tag" class="tag">*</span>
                  {{ domainForm['safeArea'].name }}
                </td>
                <td>
                  <el-select v-model="domainForm['safeArea'].value" size="small" class="select-width"
                             @change="handleIPlist(domainForm['safeArea'].value)"
                             :placeholder="'请选择' + domainForm['safeArea'].name"
                             :disabled="domainForm['safeArea'].disabled" filterable clearable>
                    <el-option v-for="saItem in safeAreaOptions" :label="saItem.label" :value="saItem.value"
                               :key="saItem.value"></el-option>
                  </el-select>
                </td>
              </tr>

              <tr><!-- domainTagBelong -->
                <td class="td td-width">
                  <span v-if="domainForm['domainTagBelong'].tag" class="tag">*</span>
                  {{ domainForm['domainTagBelong'].name }}
                </td>
                <td>
                  <el-select v-model="domainForm['domainTagBelong'].vid" size="small" class="select-width"
                             :placeholder="'请选择' + domainForm['domainTagBelong'].name"
                             @change="handleChangeDomainTag(domainForm['domainTagBelong'])" filterable clearable>
                    <el-option v-for="dtItem in domainTagOptions" :label="dtItem.name" :value="dtItem.id"
                               :key="dtItem.id"></el-option>
                  </el-select>
                </td>
              </tr>

              <tr><!-- domainUse -->
                <td class="td td-width">
                  <span v-if="domainForm['domainUse'].tag" class="tag">*</span>
                  {{ domainForm['domainUse'].name }}
                </td>
                <td>
                  <el-select v-model="domainForm['domainUse'].vid" size="small" class="select-width"
                             :placeholder="'请选择' + domainForm['domainUse'].name"
                             @change="changeDomainTag(domainForm['domainUse'])" filterable clearable>
                    <el-option v-for="item in domainForm['domainUse'].group" :key="item.id" :label="item.name"
                               :value="item.id"></el-option>
                  </el-select>
                </td>
              </tr>

              <tr><!-- CDSelect -->
                <td class="td td-width">
                  <span v-if="domainForm['CDSelect'].tag" class="tag">*</span>
                  {{ domainForm['CDSelect'].name }}
                </td>
                <td>
                  <el-switch v-model="domainForm['CDSelect'].value" active-value="跨域" inactive-value="不跨域"
                             active-text="是" inactive-text="否"></el-switch>
                </td>
              </tr>

              <tr><!-- WSSelect -->
                <td class="td td-width">
                  <span v-if="domainForm['WSSelect'].tag" class="tag">*</span>
                  {{ domainForm['WSSelect'].name }}
                </td>
                <td>
                  <el-switch v-model="domainForm['WSSelect'].value" active-value="开启WebSocket"
                             inactive-value="不开启WebSocket" active-text="是" inactive-text="否"></el-switch>
                </td>
              </tr>

              <!-- <tr>< !-- CDNSelect -- //>
								<td class="td td-width">
									<span v-if="domainForm['CDNSelect'].tag" class="tag">*</span>
									{{domainForm['CDNSelect'].name}}
								</td>
								<td>
									<el-switch v-model="domainForm['CDNSelect'].value" active-value="接入CDN" inactive-value="不接入CDN" active-text="是" inactive-text="否"></el-switch>
								</td>
							</tr> -->

              <template v-if="domainForm['CDNSelect'].value === '接入CDN'">
                <!-- TODO:: cdn分组部分 -->
                <tr>
                  <td colspan="2" style="color: #0070cc;">
                    -- cdn 部分开始 --
                  </td>
                </tr>
                <template v-for="(cdn, cInd) in domainForm['cdns']">

                  <tr :key="'cf_' + cInd"><!-- FIXME: cdn.CDNFactory 解析CDN -->
                    <td class="td td-width">
                      <span v-if="cdn['CDNFactory'].tag" class="tag">*</span>
                      {{ cdn['CDNFactory'].name }}
                    </td>
                    <td>
                      <template v-if="CDNFactoryTypes > 1 && cdn['planCDNFactory'].length === 0">
                        <el-tooltip effect="dark" content="新增一个预备解析" placement="top">
                          <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus" plain
                                     @click="addPlanCDN(cInd)" circle></el-button>
                        </el-tooltip>
                      </template>
                      <el-select v-model="cdn['CDNFactory'].vid"
                                 :style="(CDNFactoryOptions.length > 1 && cdn['planCDNFactory'].length === 0) ? 'width:calc(100% - 48px);' : ''"
                                 class="select-width" size="small" :placeholder="'请选择' + cdn['CDNFactory'].name"
                                 @change="handleCDNFactoryChange(cInd, cdn['CDNFactory'])" filterable clearable>
                        <template v-for="cfItem in CDNFactoryOptions">
                          <el-option
                              v-if="cdn['planCDNFactoryValue'].indexOf(cfItem.vendor) === -1 || cfItem.vendor === cdn['CDNFactory'].value"
                              :label="cfItem.showVendor" :value="cfItem.id" :key="cfItem.id"></el-option>
                        </template>
                      </el-select>
                    </td>
                  </tr>

                  <template v-if="cdn['CDNFactory'].cdnSite">
                    <tr :key="'cfs_' + cInd">
                      <td class="td td-width">
                        <span class="tag">*</span>
                        {{ cdn['CDNFactory'].cdnSite.name }}{{ domainForm['cdns'].length > 1 ? `_${cInd + 1}` : '' }}
                      </td>
                      <td>
                        <el-select v-model="cdn['CDNFactory'].cdnSite.vid" class="select-width" size="small"
                                   :placeholder="'请选择' + cdn['CDNFactory'].cdnSite.name"
                                   @change="hanleCDNSiteChange(cdn['CDNFactory'])" filterable clearable>
                          <el-option v-for="sItem in cdn['CDNFactory'].siteArr" :label="sItem.name" :value="sItem.id"
                                     :key="sItem.id"></el-option>
                        </el-select>
                      </td>
                    </tr>
                  </template>

                  <template v-if="cdn['CDNFactory'].cdnContractItem">
                    <tr :key="'cfc_' + cInd">
                      <td class="td td-width">
                        <span class="tag">*</span>
                        {{
                          cdn['CDNFactory'].cdnContractItem.name
                        }}{{ domainForm['cdns'].length > 1 ? `_${cInd + 1}` : '' }}
                      </td>
                      <td>
                        <el-select v-model="cdn['CDNFactory'].cdnContractItem.vid" class="select-width" size="small"
                                   :placeholder="'请选择' + cdn['CDNFactory'].cdnContractItem.name"
                                   @change="hanleCDNContractChange(cdn['CDNFactory'])" filterable clearable>
                          <el-option v-for="cItem in cdn['CDNFactory'].contractItemArr" :label="cItem.name"
                                     :value="cItem.id" :key="cItem.id"></el-option>
                        </el-select>
                      </td>
                    </tr>
                  </template>

                  <template v-if="cdn['CDNFactory'].cdnLinks && cdn['CDNFactory'].cdnLinks.length">
                    <tr :key="'cfl_' + cInd + '_0'">
                      <td class="td td-width">
                        <span class="tag">*</span>
                        {{ cdn['CDNFactory'].cdnLinks[0].name }}(主)
                      </td>
                      <td>
                        <template
                            v-if="1 === cdn['CDNFactory'].cdnLinks.length && (cdn['CDNFactory'].cdnLinks.length < 3)">
                          <el-tooltip effect="dark" content="新增一个备" placement="top">
                            <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus" plain
                                       @click="addCDNLink(cdn['CDNFactory'])" circle></el-button>
                          </el-tooltip>
                        </template>
                        <el-select v-model="cdn['CDNFactory'].cdnLinks[0].vid" class="select-width"
                                   :style="(1 === cdn['CDNFactory'].cdnLinks.length && (cdn['CDNFactory'].cdnLinks.length < 3)) ? 'width:calc(100% - 48px);' : ''"
                                   size="small" :placeholder="'请选择' + cdn['CDNFactory'].cdnLinks[0].name + '(主)'"
                                   @change="hanleCDNLinkChange(cdn['CDNFactory'].cdnLinks[0], cdn['CDNFactory'])"
                                   filterable clearable>
                          <template v-for="lItem in cdn['CDNFactory'].linkArr">
                            <el-option
                                v-if="cdn['CDNFactory'].linkSels.indexOf(lItem.id) === -1 || lItem.id === cdn['CDNFactory'].cdnLinks[0].vid"
                                :label="lItem.name" :value="lItem.id" :key="lItem.id"></el-option>
                          </template>
                        </el-select>
                      </td>
                    </tr>
                    <template v-if="cdn['CDNFactory'].cdnLinks.length > 1">
                      <tr v-for="lInd in (cdn['CDNFactory'].cdnLinks.length - 1)" :key="'cflb_' + cInd + '_' + lInd">
                        <td class="td td-width">
                          <span class="tag">*</span>
                          {{ cdn['CDNFactory'].cdnLinks[lInd].name }}(备)_{{ lInd }}
                        </td>
                        <td>
                          <template
                              v-if="lInd + 1 === cdn['CDNFactory'].cdnLinks.length && (cdn['CDNFactory'].cdnLinks.length < 3)">
                            <el-tooltip effect="dark" content="新增一个备" placement="top">
                              <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus"
                                         plain @click="addCDNLink(cdn['CDNFactory'])" circle></el-button>
                            </el-tooltip>
                          </template>
                          <el-select v-model="cdn['CDNFactory'].cdnLinks[lInd].vid" class="select-width"
                                     :style="(lInd + 1 === cdn['CDNFactory'].cdnLinks.length && (cdn['CDNFactory'].cdnLinks.length < 3)) ? 'width:calc(100% - 92px);margin-right:12px;' : 'width:calc(100% - 48px);margin-right:12px;'"
                                     size="small"
                                     :placeholder="'请选择' + cdn['CDNFactory'].cdnLinks[lInd].name + '(备)_' + lInd"
                                     @change="hanleCDNLinkChange(cdn['CDNFactory'].cdnLinks[lInd], cdn['CDNFactory'])"
                                     filterable clearable>
                            <template v-for="lItem in cdn['CDNFactory'].linkArr">
                              <el-option
                                  v-if="cdn['CDNFactory'].linkSels.indexOf(lItem.id) === -1 || lItem.id === cdn['CDNFactory'].cdnLinks[lInd].vid"
                                  :label="lItem.name" :value="lItem.id" :key="lItem.id"></el-option>
                            </template>
                          </el-select>

                          <el-tooltip effect="dark" :content="`删除 第${lInd}个 备`" placement="top">
                            <el-button size="small" type="primary" icon="el-icon-minus" plain
                                       @click="delCDNLink(cdn['CDNFactory'], lInd)" circle></el-button>
                          </el-tooltip>

                        </td>
                      </tr>
                    </template>
                  </template>

                  <!-- 云盾特有http跳https -->
                  <template v-if="cdn['CDNFactory'].http2https">
                    <tr :key="'cfhh_' + cInd">
                      <td class="td td-width">
                        <span class="tag">*</span>
                        {{ cdn['CDNFactory'].http2https.name }}
                      </td>
                      <td>
                        <el-radio-group v-model="cdn['CDNFactory'].http2https.vid"
                                        @change="hanleCDNHttp2Https(cdn['CDNFactory'].http2https)">
                          <el-radio label="off">关闭</el-radio>
                          <el-radio label="all">全量跳转</el-radio>
                          <el-radio label="special">指定浏览器跳转</el-radio>
                        </el-radio-group>
                      </td>
                    </tr>
                  </template>

                  <!-- 云盾特有是否支持http2 -->
                  <template v-if="cdn['CDNFactory'].http2">
                    <tr :key="'cfh2_' + cInd">
                      <td class="td td-width">
                        <span class="tag">*</span>
                        {{ cdn['CDNFactory'].http2.name }}
                      </td>
                      <td>
                        <el-switch v-model="cdn['CDNFactory'].http2.vid" active-text="是" inactive-text="否"
                                   @change="hanleCDNHttp2(cdn['CDNFactory'].http2)"></el-switch>
                      </td>
                    </tr>
                  </template>

                  <tr :key="'co_' + cInd"><!-- cdn.cdnOriginIP -->
                    <td class="td td-width">
                      <span v-if="cdn['cdnOriginIP'].tag" class="tag">*</span>
                      {{ cdn['cdnOriginIP'].name }}{{ domainForm['cdns'].length > 1 ? `_${cInd + 1}` : '' }}
                    </td>
                    <td>
                      <el-input v-model="cdn['cdnOriginIP'].value" :placeholder="'回源地址不得重复\n回源地址必须为域名,不得为IP\n回源地址一行一个'"
                                type="textarea" :autosize="{ minRows: 3 }" size="small"
                                oninput="value=value.replace(/[^a-za-z0-9,.\n\s\*-]/ig,'')"></el-input>
                    </td>
                  </tr>

                  <template v-for="(pCdnF, pcInd) in cdn['planCDNFactory']">

                    <tr style="border-top: 2px solid rgba(0, 112, 204, 0.2);" :key="'pcf_' + cInd + '_' + pcInd">
                      <!-- cdn.planCDNFactory 预备解析CDN -->
                      <td class="td td-width">
                        <span v-if="pCdnF.tag" class="tag">*</span>
                        {{ pCdnF.name }}{{
                          domainForm['cdns'].length > 1 ? `_${cInd + 1}` : ''
                        }}{{ cdn['planCDNFactory'].length > 1 ? `_${pcInd + 1}` : '' }}
                      </td>
                      <td>
                        <template
                            v-if="(CDNFactoryTypes > (cdn['planCDNFactory'].length  + 1)) && pcInd + 1 === cdn['planCDNFactory'].length">
                          <el-tooltip effect="dark" content="新增一个预备解析" placement="top">
                            <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus" plain
                                       @click="addPlanCDN(cInd)" circle></el-button>
                          </el-tooltip>
                        </template>

                        <el-select v-model="pCdnF.vid"
                                   :style="((CDNFactoryTypes > (cdn['planCDNFactory'].length  + 1)) && pcInd + 1 === cdn['planCDNFactory'].length) ? (/* 有加号 */'width:calc(100% - 92px);margin-right:12px;') : (/* 无加号 */'width:calc(100% - 48px);margin-right:12px;')"
                                   class="select-width" size="small" :placeholder="'请选择' + pCdnF.name"
                                   @change="handlePlanCDNFactoryChange(cInd, pcInd, pCdnF)" filterable clearable>
                          <template v-for="cfItem in CDNFactoryOptions">
                            <el-option
                                v-if="cdn['planCDNFactoryValue'].indexOf(cfItem.vendor) === -1 || cfItem.vendor === pCdnF.value"
                                :label="cfItem.showVendor" :value="cfItem.id" :key="cfItem.id"></el-option>
                          </template>
                        </el-select>

                        <el-tooltip effect="dark" :content="`删除 ${pcInd + 1} 预备解析`" placement="top">
                          <el-button size="small" type="primary" icon="el-icon-minus" plain
                                     @click="delPlanCDN(cInd, pcInd)" circle></el-button>
                        </el-tooltip>

                        <!-- <template v-if="domainForm['cdns'].length > 1 && pcInd === 0">
													<el-tooltip effect="dark" :content="`删除 ${cInd + 1}组CDN配置`" placement="top">
														<el-button  size="small" type="primary" icon="el-icon-delete" plain @click="delCdn(cInd)" circle></el-button>
													</el-tooltip>
												</template> -->
                      </td>
                    </tr>

                    <!-- 灰域特有站点 -->
                    <template v-if="pCdnF.cdnSite">
                      <tr :key="'cfs_' + cInd + '_' + pcInd">
                        <td class="td td-width">
                          <span class="tag">*</span>
                          {{ pCdnF.cdnSite.name }}{{
                            domainForm['cdns'].length > 1 ? `_${cInd + 1}` : ''
                          }}{{ cdn['planCDNFactory'].length > 1 ? `_${pcInd + 1}` : '' }}
                        </td>
                        <td>
                          <el-select v-model="pCdnF.cdnSite.vid" class="select-width" size="small"
                                     :placeholder="'请选择' + pCdnF.cdnSite.name" @change="hanleCDNSiteChange(pCdnF)"
                                     filterable clearable>
                            <el-option v-for="sItem in pCdnF.siteArr" :label="sItem.name" :value="sItem.id"
                                       :key="sItem.id"></el-option>
                          </el-select>
                        </td>
                      </tr>
                    </template>

                    <!-- cdnetwork特有合同号 -->
                    <template v-if="pCdnF.cdnContractItem">
                      <tr :key="'cfc_' + cInd + '_' + pcInd">
                        <td class="td td-width">
                          <span class="tag">*</span>
                          {{ pCdnF.cdnContractItem.name }}{{
                            domainForm['cdns'].length > 1 ? `_${cInd + 1}` : ''
                          }}{{ cdn['planCDNFactory'].length > 1 ? `_${pcInd + 1}` : '' }}
                        </td>
                        <td>
                          <el-select v-model="pCdnF.cdnContractItem.vid" class="select-width" size="small"
                                     :placeholder="'请选择' + pCdnF.cdnContractItem.name"
                                     @change="hanleCDNContractChange(pCdnF)" filterable clearable>
                            <el-option v-for="cItem in pCdnF.contractItemArr" :label="cItem.name" :value="cItem.id"
                                       :key="cItem.id"></el-option>
                          </el-select>
                        </td>
                      </tr>
                    </template>

                    <!-- 云盾特有链接 -->
                    <template v-if="pCdnF.cdnLinks && pCdnF.cdnLinks.length">
                      <tr :key="'cfl_' + cInd + '_' + pcInd + '_0'">
                        <td class="td td-width">
                          <span class="tag">*</span>
                          {{ pCdnF.cdnLinks[0].name }}(主)
                        </td>
                        <td>
                          <template v-if="1 === pCdnF.cdnLinks.length && (pCdnF.cdnLinks.length < 3)">
                            <el-tooltip effect="dark" content="新增一个备" placement="top">
                              <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus"
                                         plain @click="addCDNLink(pCdnF)" circle></el-button>
                            </el-tooltip>
                          </template>
                          <el-select v-model="pCdnF.cdnLinks[0].vid" class="select-width"
                                     :style="(1 === pCdnF.cdnLinks.length && (pCdnF.cdnLinks.length < 3)) ? 'width:calc(100% - 48px);' : ''"
                                     size="small" :placeholder="'请选择' + pCdnF.cdnLinks[0].name + '(主)'"
                                     @change="hanleCDNLinkChange(pCdnF.cdnLinks[0], pCdnF)" filterable clearable>
                            <template v-for="lItem in pCdnF.linkArr">
                              <el-option
                                  v-if="pCdnF.linkSels.indexOf(lItem.id) === -1 || lItem.id === pCdnF.cdnLinks[0].vid"
                                  :label="lItem.name" :value="lItem.id" :key="lItem.id"></el-option>
                            </template>
                          </el-select>
                        </td>
                      </tr>
                      <template v-if="pCdnF.cdnLinks.length > 1">
                        <tr v-for="lInd in (pCdnF.cdnLinks.length - 1)"
                            :key="'cflb_' + cInd + '_' + pcInd + '_' + lInd">
                          <td class="td td-width">
                            <span class="tag">*</span>
                            {{
                              pCdnF.cdnLinks[lInd].name
                            }}(备)_{{ cdn['planCDNFactory'].length > 1 ? `_${pcInd + 1}` : '' }}_{{ lInd }}
                          </td>
                          <td>
                            <template v-if="lInd + 1 === pCdnF.cdnLinks.length && (pCdnF.cdnLinks.length < 3)">
                              <el-tooltip effect="dark" content="新增一个备" placement="top">
                                <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus"
                                           plain @click="addCDNLink(pCdnF)" circle></el-button>
                              </el-tooltip>
                            </template>
                            <el-select v-model="pCdnF.cdnLinks[lInd].vid" class="select-width"
                                       :style="(lInd + 1 === pCdnF.cdnLinks.length && (pCdnF.cdnLinks.length < 3)) ? 'width:calc(100% - 92px);margin-right:12px;' : 'width:calc(100% - 48px);margin-right:12px;'"
                                       size="small" :placeholder="'请选择' + pCdnF.cdnLinks[lInd].name + '(备)_' + lInd"
                                       @change="hanleCDNLinkChange(pCdnF.cdnLinks[lInd], pCdnF)" filterable clearable>
                              <template v-for="lItem in pCdnF.linkArr">
                                <el-option
                                    v-if="pCdnF.linkSels.indexOf(lItem.id) === -1 || lItem.id === pCdnF.cdnLinks[lInd].vid"
                                    :label="lItem.name" :value="lItem.id" :key="lItem.id"></el-option>
                              </template>
                            </el-select>

                            <el-tooltip effect="dark" :content="`删除 第${lInd}个 备`" placement="top">
                              <el-button size="small" type="primary" icon="el-icon-minus" plain
                                         @click="delCDNLink(pCdnF, lInd)" circle></el-button>
                            </el-tooltip>

                          </td>
                        </tr>
                      </template>
                    </template>

                    <!-- 云盾特有http跳https -->
                    <template v-if="pCdnF.http2https">
                      <tr :key="'cfhh_' + cInd + '_' + pcInd">
                        <td class="td td-width">
                          <span class="tag">*</span>
                          {{ pCdnF.http2https.name }}{{
                            domainForm['cdns'].length > 1 ? `_${cInd + 1}` : ''
                          }}{{ cdn['planCDNFactory'].length > 1 ? `_${pcInd + 1}` : '' }}
                        </td>
                        <td>
                          <el-radio-group v-model="pCdnF.http2https.vid" @change="hanleCDNHttp2Https(pCdnF.http2https)">
                            <el-radio label="off">关闭</el-radio>
                            <el-radio label="all">全量跳转</el-radio>
                            <el-radio label="special">指定浏览器跳转</el-radio>
                          </el-radio-group>
                        </td>
                      </tr>
                    </template>

                    <!-- 云盾特有是否支持http2  TODO -->
                    <template v-if="pCdnF.http2">
                      <tr :key="'cfh2_' + cInd + '_' + pcInd">
                        <td class="td td-width">
                          <span class="tag">*</span>
                          {{ pCdnF.http2.name }}{{
                            domainForm['cdns'].length > 1 ? `_${cInd + 1}` : ''
                          }}{{ cdn['planCDNFactory'].length > 1 ? `_${pcInd + 1}` : '' }}
                        </td>
                        <td>
                          <el-switch v-model="pCdnF.http2.vid" active-text="是" inactive-text="否"
                                     @change="hanleCDNHttp2(pCdnF.http2)"></el-switch>
                        </td>
                      </tr>
                    </template>

                    <!-- 预备的回源 -->
                    <tr :key="'pco_' + cInd + '_' + pcInd">
                      <td class="td td-width">
                        <span class="tag">*</span>
                        {{ pCdnF.cdnOriginIP.name }}{{
                          domainForm['cdns'].length > 1 ? `_${cInd + 1}` : ''
                        }}{{ cdn['planCDNFactory'].length > 1 ? `_${pcInd + 1}` : '' }}
                      </td>
                      <td>
                        <el-input v-model="pCdnF.cdnOriginIP.value" :placeholder="'回源地址不得重复\n回源地址必须为域名,不得为IP\n回源地址一行一个'"
                                  type="textarea" :autosize="{ minRows: 3 }" size="small"
                                  oninput="value=value.replace(/[^a-za-z0-9,.\n\s\*-]/ig,'')"></el-input>
                      </td>
                    </tr>
                  </template>

                </template>

                <tr><!-- TODO: cdn结尾 -->
                  <td colspan="2" style="color: #0070cc;">
                    <!-- <el-button style="width: 100%;" size="small" type="primary" icon="el-icon-plus" plain @click="addCdn">增加cdn厂商</el-button> -->
                    -- cdn 部分结束 --
                  </td>
                </tr>

              </template>

              <tr><!-- domainKey -->
                <td class="td td-width">
                  <span v-if="domainForm['domainKey'].tag" class="tag">*</span>
                  {{ domainForm['domainKey'].name }}
                </td>
                <td>
                  <el-input v-model="domainForm['domainKey'].value" :placeholder="domainForm['domainKey'].disabled ? '备案域名无需输入' : `一行一条域名；
申请购买的域名必须带主机头；`" :disabled="domainForm['domainKey'].disabled" type="textarea" :autosize="{ minRows: 3 }" size="small"
                            oninput="value=value.replace(/[^a-za-z0-9,.\n\s\*-]/ig,'')"></el-input>
                </td>
              </tr>

              <!-- <template v-if="domainForm['CDNSelect'].value === '接入CDN'">

								<tr>< !-- originIP -- //>
									<td class="td td-width">
										<span v-if="domainForm['originIP'].tag" class="tag">*</span>
										{{domainForm['originIP'].name}}
									</td>
									<td>
										<el-cascader v-model="domainForm['originIP'].arr" style="width:100%;" :placeholder="'请选择' + domainForm['originIP'].name" :options="backSourceAddress" :props="cascaderProps" @change="handleOriginIPArr(domainForm['originIP'].arr)" filterable clearable></el-cascader>
										<div style="margin-top:10px;">
											<el-input v-model="domainForm['originIP'].value" type="textarea" size="small" :autosize="{ minRows: 3 }" :placeholder="'主备回源地址不得重复\n主备回源地址必须为域名,不得为IP\n回源地址一行一个'" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')"></el-input>
										</div>
									</td>
								</tr>

								<tr>< !-- originIP_spare -- //>
									<td class="td td-width">
										<span v-if="domainForm['originIP_spare'].tag" class="tag">*</span>
										{{domainForm['originIP_spare'].name}}
									</td>
									<td>
										<el-input v-model="domainForm['originIP_spare'].value" :placeholder="'主备回源地址不得重复\n主备回源地址必须为域名,不得为IP\n回源地址一行一个'" type="textarea" :autosize="{ minRows: 3 }" size="small" oninput="value=value.replace(/[^a-za-z0-9,.\n\s\*-]/ig,'')"></el-input>
									</td>
								</tr>

								<tr>< !-- originProtocol -- //>
									<td class="td td-width">
										<span v-if="domainForm['originProtocol'].tag" class="tag">*</span>
										{{domainForm['originProtocol'].name}}
									</td>
									<td>
										<el-select v-model="domainForm['originProtocol'].value" size="small" class="select-width" :placeholder="'请选择' + domainForm['originProtocol'].name" filterable clearable>
											<el-option v-for="opItem in originProtocolOptions" :label="opItem.label" :value="opItem.value" :key="opItem.value"></el-option>
										</el-select>
									</td>
								</tr>

								<template v-if="domainForm['originProtocol'].value !== '协议跟随'">
									<tr>< !-- originPort -- //>
										<td class="td td-width">
											<span v-if="domainForm['originPort'].tag" class="tag">*</span>
											{{domainForm['originPort'].name}}
										</td>
										<td>
											<el-input v-model="domainForm['originPort'].value" :placeholder="'请输入' + domainForm['originPort'].name" suffix-icon="el-icon-edit" size="small"  oninput="value=value.replace(/[^\0-9,.]/ig,'')"></el-input>
										</td>
									</tr>
								</template>

							</template> -->

              <tr><!-- 证书部分 -->
                <td colspan="2" style="color: #009688;">
                  -- 证书 部分开始 --
                </td>
              </tr>

              <tr><!-- needCert -->
                <td class="td td-width">
                  <span v-if="domainForm['needCert'].tag" class="tag">*</span>
                  {{ domainForm['needCert'].name }}
                </td>
                <td>
                  <el-switch v-model="domainForm['needCert'].value" active-value="是" inactive-value="否" active-text="是"
                             inactive-text="否"></el-switch>
                </td>
              </tr>

              <template v-if="domainForm['needCert'].value === '是'">

                <tr><!-- cert.certSelect -->
                  <td class="td td-width">
                    <span v-if="domainForm.cert['certSelect'].tag" class="tag">*</span>
                    {{ domainForm.cert['certSelect'].name }}
                  </td>
                  <td>
                    <el-select v-model="domainForm.cert['certSelect'].value" size="small" class="select-width"
                               :placeholder="'请选择' + domainForm.cert['certSelect'].name" filterable clearable>
                      <el-option v-for="ctItem in certSelectOptions" :label="ctItem.label" :value="ctItem.value"
                                 :key="ctItem.value"></el-option>
                    </el-select>
                  </td>
                </tr>
                <tr><!-- cert.certType -->
                  <td class="td td-width">
                    <span v-if="domainForm.cert['certType'].tag" class="tag">*</span>
                    {{ domainForm.cert['certType'].name }}
                  </td>
                  <td>
                    <el-select v-model="domainForm.cert['certType'].value" size="small" class="select-width"
                               :placeholder="'请选择' + domainForm.cert['certType'].name" filterable clearable>
                      <el-option v-for="ctItem in certificateTypeOptions" :label="ctItem.label" :value="ctItem.value"
                                 :key="ctItem.value"></el-option>
                    </el-select>
                  </td>
                </tr>
                <template v-if="domainForm.cert['certSelect'].value === '1'">
                  <tr><!-- cert.certAccount -->
                    <td class="td td-width">
                      <span v-if="domainForm.cert['certAccount'].tag" class="tag">*</span>
                      {{ domainForm.cert['certAccount'].name }}
                    </td>
                    <td>
                      <el-select v-model="domainForm.cert['certAccount'].vid" size="small" class="select-width"
                                 :placeholder="'请选择' + domainForm.cert['certAccount'].name" @change="changeCertAccount"
                                 filterable clearable>
                        <el-option v-for="caItem in certAccounts" :label="caItem.account" :value="caItem.id"
                                   :key="caItem.id"></el-option>
                      </el-select>
                    </td>
                  </tr>
                  <tr><!-- cert.certPid -->
                    <td class="td td-width">
                      <span v-if="domainForm.cert['certPid'].tag" class="tag">*</span>
                      {{ domainForm.cert['certPid'].name }}
                    </td>
                    <td>
                      <el-select v-model="domainForm.cert['certPid'].vid" size="small" class="select-width"
                                 :placeholder="domainForm.cert['certAccount'].value ? ('请选择' + domainForm.cert['certPid'].name) : ('请先选择' + domainForm.cert['certAccount'].name)"
                                 @change="changeCertPid" filterable clearable>
                        <template v-if="domainForm.cert['certAccount'].value">
                          <el-option v-for="cpItem in certProducts" :label="cpItem.chinese_name" :value="cpItem.pid"
                                     :key="cpItem.pid"></el-option>
                        </template>
                      </el-select>
                    </td>
                  </tr>
                  <tr><!-- cert.certPeriod -->
                    <td class="td td-width">
                      <span v-if="domainForm.cert['certPeriod'].tag" class="tag">*</span>
                      {{ domainForm.cert['certPeriod'].name }}
                    </td>
                    <td>
                      <el-select v-model="domainForm.cert['certPeriod'].vid" size="small" class="select-width"
                                 :placeholder="domainForm.cert['certPid'].value ? ('请选择' + domainForm.cert['certPeriod'].name) : ('请先选择' + domainForm.cert['certPid'].name)"
                                 @change="changeCertPeriod" filterable clearable>
                        <template v-if="domainForm.cert['certPid'].value">
                          <el-option v-for="cpItem in certPeriods" :label="cpItem.name" :value="cpItem.value"
                                     :key="cpItem.value"></el-option>
                        </template>
                      </el-select>
                    </td>
                  </tr>
                </template>

                <tr><!-- cert.certGroupId -->
                  <td class="td td-width">
                    <span v-if="domainForm.cert['certGroupId'].tag" class="tag">*</span>
                    {{ domainForm.cert['certGroupId'].name }}
                  </td>
                  <td>
                    <el-select v-model="domainForm.cert['certGroupId'].vid" size="small" class="select-width"
                               :placeholder="'请选择' + domainForm.cert['certGroupId'].name" @change="changeCertGroup"
                               filterable clearable>
                      <el-option v-for="cgItem in certGroups" :label="cgItem.name" :value="cgItem.id"
                                 :key="cgItem.id"></el-option>
                    </el-select>
                  </td>
                </tr>

              </template>

              <tr><!-- TODO: 证书部分结束 -->
                <td colspan="2" style="color: #009688;">
                  -- 证书 部分结束 --
                </td>
              </tr>

              <tr><!-- httpToHttps -->
                <td class="td td-width">
                  <span v-if="domainForm['httpToHttps'].tag" class="tag">*</span>
                  {{ domainForm['httpToHttps'].name }}
                </td>
                <td>
                  <el-switch v-model="domainForm['httpToHttps'].value" active-value="是" inactive-value="否"
                             active-text="是" inactive-text="否"></el-switch>
                </td>
              </tr>

              <tr><!-- TODO: waf部分开始 -->
                <td colspan="2" style="color: #FA8C16;">
                  -- waf 部分开始 --
                </td>
              </tr>

              <!-- <tr>< !-- connectWAF -- //>
								<td class="td td-width">
									<span v-if="domainForm['connectWAF'].tag" class="tag">*</span>
									{{domainForm['connectWAF'].name}}
								</td>
								<td>
									<el-switch v-model="domainForm['connectWAF'].value" active-value="是" inactive-value="否" active-text="是" inactive-text="否"></el-switch>
								</td>
							</tr> -->

              <template v-if="domainForm['connectWAF'].value === '是'">

                <tr><!-- waf.wafVendorId -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafVendorId'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafVendorId'].name }}
                  </td>
                  <td>
                    <el-select v-model="domainForm.waf['wafVendorId'].vid" size="small" class="select-width"
                               :placeholder="'请选择' + domainForm.waf['wafVendorId'].name" @change="getWafRoutingRule"
                               filterable clearable>
                      <el-option v-for="waItem in wafAccounts" :label="waItem.account" :value="waItem.id"
                                 :key="waItem.id"></el-option>
                    </el-select>
                  </td>
                </tr>

                <tr><!-- waf.wafNodeType -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafNodeType'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafNodeType'].name }}
                  </td>
                  <td>
                    <el-radio-group v-model="domainForm.waf['wafNodeType'].vid" class="select-width" size="small"
                                    @change="changeWafNodeType">
                      <el-radio label="0" :disabled="wafNodeDatas.length === 0">混合云静态回源</el-radio>
                      <el-radio label="1">公共集群</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr><!-- waf.wafType -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafType'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafType'].name }}
                  </td>
                  <td>
                    <el-select v-model="domainForm.waf['wafType'].arr" size="small" class="select-width"
                               :placeholder="'请选择' + domainForm.waf['wafType'].name" multiple filterable clearable>
                      <el-option label="HTTP" value="HTTP"></el-option>
                      <el-option label="HTTPS" value="HTTPS"></el-option>
                      <el-option label="HTTP2" value="HTTP2"></el-option>
                    </el-select>
                  </td>
                </tr>

                <!-- <tr>< !-- waf.wafHttpsRedirect -- //>
									<td class="td td-width">
										<span v-if="domainForm.waf['wafHttpsRedirect'].tag" class="tag">*</span>
										{{domainForm.waf['wafHttpsRedirect'].name}}
									</td>
									<td>
										<el-switch v-model="domainForm.waf['wafHttpsRedirect'].value" active-value="是" inactive-value="否" active-text="是" inactive-text="否"></el-switch>
									</td>
								</tr> -->

                <tr><!-- waf.wafHttpToUserIp -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafHttpToUserIp'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafHttpToUserIp'].name }}
                  </td>
                  <td>
                    <el-switch v-model="domainForm.waf['wafHttpToUserIp'].value" active-value="是" inactive-value="否"
                               active-text="是" inactive-text="否"></el-switch>
                  </td>
                </tr>

                <!-- waf.wafRoutingRules -->
                <template v-if="wafNodeDatas.length && domainForm.waf['wafNodeType'].vid === '0'">

                  <template v-for="(wrItem, wrInd) in domainForm.waf['wafRoutingRules']">

                    <tr :key="'wrr_' + wrInd">
                      <td class="td td-width">
                        <span v-if="wrItem.tag" class="tag">*</span>
                        {{ wrItem.name }}_{{ wrInd - 0 + 1 }}
                      </td>
                      <td>

                        <template
                            v-if="(domainForm.waf['wafRoutingRules'].length < wafNodeDatas.length) && (wrInd + 1 === domainForm.waf['wafRoutingRules'].length)">
                          <el-tooltip effect="dark" :content="'新增一个' + wrItem.name" placement="top">
                            <el-button style="margin-right:12px;" size="small" type="primary" icon="el-icon-plus" plain
                                       @click="addWafRoutingRule()" circle></el-button>
                          </el-tooltip>
                        </template>

                        <el-select v-model="wrItem.vid" size="small" class="select-width"
                                   :style="(wafNodeDatas.length > domainForm.waf['wafRoutingRules'].length) ? (domainForm.waf['wafRoutingRules'].length > 2 ? 'width:calc(100% - 92px);margin-right:12px;' : (wrInd === 0 ? '' : 'width:calc(100% - 48px);')) : (domainForm.waf['wafRoutingRules'].length > 2 ? 'width:calc(100% - 48px);margin-right:12px;' : '')"
                                   :placeholder="'请选择' + wrItem.name" @change="changeWafNodeData(wrInd)" filterable
                                   clearable>
                          <template v-for="(wNode, wnInd) in wafNodeDatas">
                            <el-option
                                v-if="(domainForm.waf.wafRoutingRuleValue.indexOf(wNode.LocationId) === -1) || (wNode.LocationId === wrItem.vid)"
                                :label="wNode.Location" :value="wNode.LocationId"
                                :key="'wn_' + wrInd + '_' + wnInd"></el-option>
                          </template>
                        </el-select>

                        <template v-if="domainForm.waf['wafRoutingRules'].length > 2">
                          <el-tooltip effect="dark" :content="`删除 ${wrInd - 0 + 1} ${wrItem.name}`" placement="top">
                            <el-button size="small" type="primary" icon="el-icon-minus" plain
                                       @click="delWafRoutingRule(wrInd)" circle></el-button>
                          </el-tooltip>
                        </template>

                      </td>
                    </tr>

                    <tr :key="'wrro_' + wrInd"><!-- waf.originIP -->
                      <td class="td td-width">
                        <span v-if="wrItem['originIP'].tag" class="tag">*</span>
                        {{ wrItem['originIP'].name }}_{{ wrInd - 0 + 1 }}
                      </td>
                      <td>

                        <el-cascader v-model="wrItem['originIP'].arr" style="width:100%;"
                                     :placeholder="'请选择' + wrItem['originIP'].name" :options="backSourceAddress"
                                     :props="cascaderProps" @change="handleOriginIPArr(wrItem['originIP'])" filterable
                                     clearable></el-cascader>
                        <div style="margin-top:10px;">
                          <el-input v-model="wrItem['originIP'].value" type="textarea" size="small"
                                    :autosize="{ minRows: 3 }"
                                    :placeholder="'回源地址不得重复\n必须为域名,不得为IP\n一行一条，换行输入多条'"></el-input>
                        </div>

                        <!-- <div style="margin-top:10px;">
													<el-input v-model="wrItem['originIP'].value" type="textarea" size="small" :autosize="{ minRows: 3 }" placeholder="一行一条，换行输入多条"></el-input>
												</div> -->
                      </td>
                    </tr>

                  </template>

                  <!-- <tr>
										<td class="td td-width">
											<span v-if="domainForm.waf['wafRoutingRules'].tag" class="tag">*</span>
											{{domainForm.waf['wafRoutingRules'].name}}
										</td>
										<td>
											<el-select v-model="domainForm.waf['wafRoutingRules'].arr" size="small" class="select-width" :placeholder="'请选择' + domainForm.waf['wafRoutingRules'].name" multiple filterable clearable>
												<el-option v-for="(wNode, wnInd) in wafNodeDatas" :label="wNode.Location" :value="wNode.Location" :key="'wn_' + wnInd"></el-option>
											</el-select>
										</td>
									</tr> -->

                  <!-- <tr>< !-- originIP -- //>
									<td class="td td-width">
										<span v-if="domainForm['originIP'].tag" class="tag">*</span>
										{{domainForm['originIP'].name}}
									</td>
									<td>
										<el-cascader v-model="domainForm['originIP'].arr" style="width:100%;" :placeholder="'请选择' + domainForm['originIP'].name" :options="backSourceAddress" :props="cascaderProps" @change="handleOriginIPArr(domainForm['originIP'].arr)" filterable clearable></el-cascader>
										<div style="margin-top:10px;">
											<el-input v-model="domainForm['originIP'].value" type="textarea" size="small" :autosize="{ minRows: 3 }" :placeholder="'主备回源地址不得重复\n主备回源地址必须为域名,不得为IP\n回源地址一行一个'" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')"></el-input>
										</div>
									</td>
								</tr> -->

                  <!-- <tr>< !-- originIP_spare -- //>
									<td class="td td-width">
										<span v-if="domainForm['originIP_spare'].tag" class="tag">*</span>
										{{domainForm['originIP_spare'].name}}
									</td>
									<td>
										<el-input v-model="domainForm['originIP_spare'].value" :placeholder="'主备回源地址不得重复\n主备回源地址必须为域名,不得为IP\n回源地址一行一个'" type="textarea" :autosize="{ minRows: 3 }" size="small" oninput="value=value.replace(/[^a-za-z0-9,.\n\s\*-]/ig,'')"></el-input>
									</td>
								</tr> -->

                </template>

                <!-- waf.wafHttpPort -->
                <template v-if="domainForm.waf['wafType'].arr.indexOf('HTTP') !== -1">
                  <tr>
                    <td class="td td-width">
                      <span v-if="domainForm.waf['wafHttpPort'].tag" class="tag">*</span>
                      {{ domainForm.waf['wafHttpPort'].name }}
                    </td>
                    <td>
                      <el-input-number v-model="domainForm.waf['wafHttpPort'].value"
                                       :placeholder="'请输入' + domainForm.waf['wafHttpPort'].name" :min="1" :max="65535"
                                       :step="1" size="small"></el-input-number>
                    </td>
                  </tr>
                </template>

                <!-- waf.wafHttpsPort -->
                <template
                    v-if="domainForm.waf['wafType'].arr.indexOf('HTTPS') !== -1 || domainForm.waf['wafType'].arr.indexOf('HTTP2') !== -1">
                  <tr>
                    <td class="td td-width">
                      <span v-if="domainForm.waf['wafHttpsPort'].tag" class="tag">*</span>
                      {{ domainForm.waf['wafHttpsPort'].name }}
                    </td>
                    <td>
                      <el-input-number v-model="domainForm.waf['wafHttpsPort'].value"
                                       :placeholder="'请输入' + domainForm.waf['wafHttpsPort'].name" :min="1" :max="65535"
                                       :step="1" size="small"></el-input-number>
                    </td>
                  </tr>
                </template>

                <tr><!-- waf.wafIsAccessProduct -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafIsAccessProduct'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafIsAccessProduct'].name }}
                  </td>
                  <td>
                    <el-switch v-model="domainForm.waf['wafIsAccessProduct'].value" active-value="是" inactive-value="否"
                               active-text="是" inactive-text="否"></el-switch>
                  </td>
                </tr>

                <tr><!-- waf.wafLoadBalancing -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafLoadBalancing'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafLoadBalancing'].name }}
                  </td>
                  <td>
                    <el-radio-group v-model="domainForm.waf['wafLoadBalancing'].value" size="small"
                                    class="select-width">
                      <el-radio label="IP hash"></el-radio>
                      <el-radio label="轮询"></el-radio>
                      <el-radio label="Least time" :disabled="domainForm.waf['wafNodeType'].vid === '0'"></el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr><!-- waf.wafLogHeadersV -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafLogHeadersV'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafLogHeadersV'].name }}
                  </td>
                  <td>
                    <el-input v-model="domainForm.waf['wafLogHeadersV'].value"
                              :placeholder="'请输入' + domainForm.waf['wafLogHeadersV'].name" size="small"></el-input>
                  </td>
                </tr>

                <tr><!-- waf.wafLogHeadersK -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafLogHeadersK'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafLogHeadersK'].name }}
                  </td>
                  <td>
                    <el-input v-model="domainForm.waf['wafLogHeadersK'].value"
                              :placeholder="'请输入' + domainForm.waf['wafLogHeadersK'].name" size="small"></el-input>
                  </td>
                </tr>

                <tr><!-- waf.wafAcScantools -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafAcScantools'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafAcScantools'].name }}
                  </td>
                  <td>
                    <el-switch v-model="domainForm.waf['wafAcScantools'].value" active-value="是" inactive-value="否"
                               active-text="是" inactive-text="否"></el-switch>
                  </td>
                </tr>

                <tr><!-- waf.wafAcCollaborative -->
                  <td class="td td-width">
                    <span v-if="domainForm.waf['wafAcCollaborative'].tag" class="tag">*</span>
                    {{ domainForm.waf['wafAcCollaborative'].name }}
                  </td>
                  <td>
                    <el-switch v-model="domainForm.waf['wafAcCollaborative'].value" active-value="是" inactive-value="否"
                               active-text="是" inactive-text="否"></el-switch>
                  </td>
                </tr>


              </template>

              <tr><!-- waf部分结束 -->
                <td colspan="2" style="color: #FA8C16;">
                  -- waf 部分结束 --
                </td>
              </tr>

              <!-- <tr>< !-- remark -- //>
								<td class="td td-width">
									<span v-if="domainForm['remark'].tag" class="tag">*</span>
									{{domainForm['remark'].name}}
								</td>
								<td>
									<el-input v-model="domainForm['remark'].value" type="textarea" :autosize="{ minRows: 2 }" placeholder="请输入备注"></el-input>
								</td>
							</tr> -->

            </table>
          </div>

        </el-col>
      </el-row>
    </div>

  </div>
</template>

<script>
export default {
  props: {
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

      domainTypeOptions: [
        {
          value: '普通域名',
          label: '普通域名',
        }, {
          value: '备案域名',
          label: '备案域名',
        }, {
          value: '后台域名',
          label: '后台域名',
        }, {
          value: '代理域名',
          label: '代理域名',
        }
      ],

      cascaderProps: {multiple: true},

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
      certSelectOptions: [
        {
          value: '1',
          label: '收费'
        }, {
          value: '0',
          label: '免费'
        },
      ],
      originProtocolOptions: [
        {
          value: 'HTTP',
          label: 'HTTP'
        }, {
          value: 'HTTPS',
          label: 'HTTPS'
        }, {
          value: '协议跟随',
          label: '协议跟随'
        }
      ],

      title: '',
      disabled: false,

      CDNFactoryOptions: [],
      CDNFactoryTypes: 0, // cdn厂商类型数量
      backSourceAddress: [],
      safeAreaOptions: [],

      domainSuppliers: [], // 获取供应商
      domainHosters: [], // 获取托管商
      supplierAccount: [], // 供应商账号
      hostersAccount: [], // 托管商账号

      certAccounts: [], // 证书账号列表
      certGroups: [], // 证书分组列表
      certProducts: [], // 证书产品列表
      certPeriods: [], // 证书时期列表

      wafAccounts: [], // waf账号列表
      wafNodeDatas: [], // waf账号节点数据

      domainTagOptions: [],
      belongAccountOptions: [],
      confProjects: {}, // 配置的项目列表 2023-07-08

      tempForm: {
        confProject: '', // 对应配置应用选项 2023-07-08
        confJenkinsId: '', //
        confGitId: '', //
        treeResolve: undefined, // 主节点回掉方法 2023-09-12
        confJenkins: undefined, // 应用jenkins配置基础信息 2023-07-08
        // remark: '', // 发布说明 2023-07-09
        jenkinsFData: {}, // 应用jenkins配置内容 2023-07-09
        allCheck: {}, // 全选相关 2023-07-09
        gitPathTreeData: [], // git路径树形结构 20236-07-10
        gitPathTreeProps: {
          label: 'name',
          children: 'files',
          isLeaf: 'end'
        },
        gitPaths: [], // git路径文本 2023-07-10
        gitPathsObj: [], // git路径对象 2023-07-10
        pathLvl: -1, // 层级
        gitLvlFiles: [], // git路径当前层选项
        gitEndPath: '', // git路径的最后一组选项 2023-07-10
        gitPathOver: false, // 当前gitpath到终点 2023-07-10
      },

      form: {
        // 以下git,jenkins 相关
        projectName: {id: 'projectName', name: '项目', value: ''},
        env: {id: 'env', name: '环境', value: ''},
        app: {id: 'app', name: '应用', value: ''},
        branch: {id: 'branch', name: '分支', value: ''},
        gitPath: {id: 'gitPath', name: 'git路径', value: ''},
        jenkinsParams: {id: 'jenkinsParams', name: 'jenkins参数', value: ''},
        // 以下供应商托管商
        vendors: {id: 'vendors', name: '选择供应商及账号', value: '', tp: 'text',},
        vendorsAccount: {id: 'vendorsAccount', name: '供应商账号', value: '', tp: 'text',},
        vendorsAccountId: {id: 'vendorsAccountId', type: 'hide', name: '供应商账号id', value: '',},
        hoster: {id: 'hoster', name: '选择托管商及账号', value: '', tp: 'text',},
        hosterAccount: {id: 'hosterAccount', name: '托管商账号', value: '', tp: 'text',},
        hosterAccountId: {id: 'hosterAccountId', type: 'hide', name: '托管商账号id', value: '',},
        domainNS: {id: "domainNS", name: "域名NS", value: [], tp: 'textarea', arrObj: ['', '', '', ''], arrLen: 2},
        isApproved: {id: 'isApproved', name: '是否需要域名组审批', value: true, vid: '需要', tp: 'textarea',},
        // 附加项
        sourceRemark: {id: 'sourceRemark', name: '备注', value: ''},
        upload: {id: 'upload', name: '附件上传', value: ''},
        // 域名相关
        domainList: {id: 'domainList', name: '域名配置', value: '', children: []},
        // CDNFactory: { id: 'CDNFactory', name: '是否接入CDN', value: '接入CDN' },
      },

      domainForm: {
        domainType: {id: 'domainType', name: '域名类型', value: '', tag: true},
        safeArea: {id: 'safeArea', name: '加白区域', value: '', tp: 'textarea', ip_list: [], disabled: true, tag: false},
        domainTagBelong: {id: 'domainTagBelong', name: '域名项目', value: '', tp: 'textarea', label: '', tag: true},
        domainUse: {id: 'domainUse', name: '域名标签', value: '', tp: 'textarea', label: '', group: [], tag: true},
        CDSelect: {id: 'CDSelect', name: '是否跨域', value: '不跨域', tag: true},
        WSSelect: {id: 'WSSelect', name: '是否开启WebSocket', value: '不开启WebSocket', tag: true},

        // cdn相关分组属性
        CDNSelect: {id: 'CDNSelect', name: '是否接入CDN', value: '接入CDN', tag: true},
        cdns: [{
          // planCDNFactory: { id: 'planCDNFactory', name: '预备解析CDN厂商', value: '', arr: [], arrIds: [], tag: true },
          planCDNFactory: [
            // { id: 'planCDNFactory', name: '预备解析CDN厂商', value: '', vid: '', tag: true, cdnSite: undefined, siteArr: [], cdnContractItem: undefined, contractItemArr: [], cdnLinks: undefined, linkArr: [], linkSels: [], subAccount: undefined, cdnOriginIP: { id: 'plan_cdn_originIP', name: '预备cdn回源地址', value: '', tag: true  }, },
          ],
          CDNFactory: {
            id: 'CDNFactory',
            name: '解析CDN厂商',
            value: '',
            vid: '',
            tag: true,
            cdnSite: undefined,
            siteArr: [],
            cdnContractItem: undefined,
            contractItemArr: [],
            cdnLinks: undefined,
            linkArr: [],
            linkSels: [],
            subAccount: undefined
          },
          planCDNFactoryValue: [], // 上面选中的集合，仅页面判定用
          // subAccount: { id: 'subAccount', name: '子账号', value: '', arr: [] }, // 不再需要
          // cdnSite: { id: 'site', name: '站点', value: ''}, // 不再需要
          // cdnContractItem: { id: 'contract-item', name: '合同号', value: ''}, // 不再需要
          // planVendorId: { id: 'plan_vendor_id', name: '----预备解析CDN厂商ID', value: '', arr: [], noShow: true }, // 不再需要
          // vendorId: { id: 'vendor_id', name: '----解析CDN厂商ID', value: '', arr: [], noShow: true }, // 不再需要

          cdnOriginIP: {id: 'cdn_originIP', name: 'cdn回源地址', value: '', tag: true},
        }],

        domainKey: {id: 'domainKey', name: '域名列表', value: '', tp: 'textarea', disabled: false, tag: true},
        originIP: {id: 'originIP', name: 'waf回源地址(主)', value: '', arr: [], tag: true},
        originIP_spare: {id: 'originIP_spare', name: 'waf回源地址(备)', value: '', tag: true},
        originProtocol: {id: 'originProtocol', name: '回源协议', value: '协议跟随', tag: true},
        originPort: {id: 'originPort', name: '回源端口', value: '', tag: true},

        // 证书相关的属性
        needCert: {id: 'needCert', name: '需要证书', value: '是', tag: true},
        cert: {
          certSelect: {id: 'certSelect', name: '证书选项', value: '1', tag: true},
          certType: {id: 'certType', name: '证书类别', value: '泛域名', tag: true},
          certAccount: {id: 'certAccount', name: '证书账号', value: '', vid: '', tag: true},
          certPid: {id: 'certPid', name: '证书产品', value: '', vid: '', tag: true},
          certPeriod: {id: 'certPeriod', name: '证书时期', value: '', vid: '', tag: true},
          certGroupId: {id: 'certGroupId', name: '证书分组', value: '', vid: '', tag: true},
        },

        httpToHttps: {id: 'httpToHttps', name: '开启强制https', value: '是', tag: true},

        // waf相关的属性
        connectWAF: {id: 'connectWAF', name: '是否接入/移除 WAF', value: '是', tag: true},
        waf: {
          // 数据来源： waf： waf_batch_addDomain/waf_batch_addDomain
          // 忽略掉的属性： rs_type、SourceIps、
          wafVendorId: {id: 'wafVendorId', name: 'waf账号', value: '', vid: '', tag: true},
          wafNodeType: {id: 'wafNodeType', name: 'waf防护资源', value: '公共集群', vid: '1', tag: true},
          wafType: {
            id: 'wafType',
            name: 'waf协议类型',
            value: 'HTTP、HTTPS、HTTP2',
            arr: ['HTTP', 'HTTPS', 'HTTP2'],
            tag: true
          }, // 至少有一
          wafHttpsRedirect: {id: 'wafHttpsRedirect', name: 'waf开启HTTPS的强制跳转', value: '否', tag: true},
          wafHttpToUserIp: {id: 'wafHttpToUserIp', name: 'waf开启HTTP回源', value: '是', tag: true},
          // wafRoutingRules: { id: 'wafRoutingRules', name: 'waf防护节点', value: '', arr:[], vids: [], tag: true },
          wafRoutingRules: [{
            id: 'wafRoutingRules',
            name: 'waf防护节点',
            value: '',
            vid: '',
            tag: true,
            originIP: {id: 'originIP', name: 'waf服务器地址', value: '', arr: [], tag: true},
          }],
          wafRoutingRuleValue: [], // 上面选中的集合，仅页面判定用
          wafHttpPort: {id: 'wafHttpPort', name: 'wafHTTP端口', value: 80, tag: true}, // 如type: 存在http
          wafHttpsPort: {id: 'wafHttpsPort', name: 'wafHTTPS端口', value: 443, tag: true}, // 如type: 存在https、http2
          wafIsAccessProduct: {id: 'wafIsAccessProduct', name: 'waf前是否有七层代理（高防/CDN等）', value: '是', tag: true},
          wafLoadBalancing: {id: 'wafLoadBalancing', name: 'waf负载均衡算法', value: 'IP hash', tag: true},
          wafLogHeadersV: {id: 'wafLogHeadersV', name: 'waf流量标记key', value: 'cloudwaf', tag: true},
          wafLogHeadersK: {id: 'wafLogHeadersK', name: 'waf流量标记value', value: 'cdn-identity', tag: true},
          wafAcScantools: {id: 'wafAcScantools', name: 'waf扫描工具封禁', value: '是', tag: true},
          wafAcCollaborative: {id: 'wafAcCollaborative', name: 'waf协同防御', value: '是', tag: true},
        },
        // remark: { id: 'remark', name: '备注', value: '' },
      },

      cdnOriginIPs: {
        '云盾': ['newwaf.gcp.pay.zfwaf.com', 'newwaf.gcp.pay.zfwaf.net'],
        'grey': ['newwaf.gcp.pay.zfwaf.com', 'newwaf.gcp.pay.zfwaf.net'],
        'greypanel': ['newwaf.gcp.pay.zfwaf.com', 'newwaf.gcp.pay.zfwaf.net'],
        'greycdn': ['newwaf.gcp.pay.zfwaf.com', 'newwaf.gcp.pay.zfwaf.net'],
        '灰域': ['newwaf.gcp.pay.zfwaf.com', 'newwaf.gcp.pay.zfwaf.net'],
        'incapsula': ['newwaf.gcp.pay.zfwaf.com'],
        'cdnetwork': ['newwaf.gcp.pay.zfwaf.com', 'newwaf.gcp.pay.zfwaf.net'],
        'cdnetworks': ['newwaf.gcp.pay.zfwaf.com', 'newwaf.gcp.pay.zfwaf.net'],
      },

      result: null,
      domainPage: null,
      cascaderProps: {multiple: true},
      ind5Add: 2, // group中ind5，向后位置，增加运算索引位置 2022-02-10
    }
  },

  created() {
    let token = sessionStorage.getItem('token');
    this.Authorization = {
      Authorization: 'bearer ' + token,
    };
    /** 获取归属账号列表 */
    // cdn相关
    this.getCDN();
    this.getDomainTagOptions();
    this.getBackSourceAddress();
    // 项目相关
    this.getConfProjects(); // add 2023-07-10
    // 供应商、托管商相关
    this.getSuppliers();
    this.getHosters();
    // 证书相关
    this.getCertAccount();
    this.getCertGroup();
    // waf相关
    this.getWafAccount();
    // 加白列表
    this.getSafeAreaList();
  }, // created

  mounted() {
    // 暂时保留 2023-08-11
    // this.$alert('<strong>代理域名处理周期为一周，请<font color="#DA1D21">提前至少一周</font>申请</strong>', '注意', {
    // 	dangerouslyUseHTMLString: true
    // });
  }, // mounted

  methods: {
    // TODO: 以下证书相关
    getCertAccount() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'cert',
        url: '/v1/ssl_vendor/?all=1&vendor=TrustOcean',
      }).then((res) => {
        // console.log(` bak getCertAccount ...`, res.object);
        let res_obj = JSON.parse(res.object);
        that.certAccounts = res_obj.data || [];
        // console.log(` bak getCertAccount ...`, that.certAccounts);
      });
    }, // getCertAccount
    getCertGroup() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'cert',
        url: '/v1/ssl_group/?all=1',
      }).then((res) => {
        // console.log(` bak getCertGroup ...`, res.object);
        let res_obj = JSON.parse(res.object);
        that.certGroups = res_obj.data || [];
        // console.log(` bak getCertGroup ...`, that.certGroups);
      });
    }, // getCertGroup
    // 证书账号
    changeCertAccount() {
      this.domainForm['cert']['certPid'].value = '';
      this.domainForm['cert']['certPid'].vid = '';
      if (!this.domainForm['cert']['certAccount'].vid) {
        this.certProducts = [];
        this.certPeriods = [];
        this.domainForm['cert']['certPeriod'].value = '';
        this.domainForm['cert']['certPeriod'].vid = '';
        return;
      }

      // 匹配文字
      let val = '';
      let vid = this.domainForm['cert']['certAccount'].vid;
      for (let caInd in this.certAccounts) {
        let caObj = this.certAccounts[caInd];
        if (caObj.id === vid) {
          val = caObj.account;
          break;
        }
      }
      this.domainForm['cert']['certAccount'].value = val;

      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'cert',
        url: `/v1/to_product/?vendor_id=${this.domainForm['cert']['certAccount'].vid}`,
      }).then((res) => {
        // console.log(` bak changeCertAccount ...`, res.object);
        let res_obj = JSON.parse(res.object);
        that.certProducts = res_obj.data || [];
        that.certPeriods = [];
        that.domainForm['cert']['certPeriod'].value = '';
        that.domainForm['cert']['certPeriod'].vid = '';
        // console.log(` bak changeCertAccount ...`, that.certProducts);
      });
    }, // changeCertAccount
    // 证书产品
    changeCertPid() {
      this.domainForm['cert']['certPeriod'].value = '';
      this.domainForm['cert']['certPeriod'].vid = '';
      let vid = this.domainForm['cert']['certPid'].vid;
      let data = this.certProducts.filter(j => j.pid == vid)[0];

      // 匹配文字
      let val = '';
      for (let cpInd in this.certProducts) {
        let cpObj = this.certProducts[cpInd];
        if (cpObj.pid === vid) {
          val = cpObj.chinese_name;
          break;
        }
      }
      this.domainForm['cert']['certPid'].value = val;

      let certPeriods = [];
      data.periods.forEach(j => {
        if (j == 'Quarterly') {
          certPeriods.push({name: '三个月', value: 'Quarterly'})
        } else if (j == 'Annually') {
          certPeriods.push({name: '一年', value: 'Annually'})
        } else if (j == 'Biennially') {
          certPeriods.push({name: '两年', value: 'Biennially'})
        }
      })
      this.certPeriods = certPeriods;
      // console.log(` bak changeCertPid ...`, this.certPeriods);
    }, // changeCertPid
    // 证书周期
    changeCertPeriod() {
      // 匹配文字
      let val = '';
      let vid = this.domainForm['cert']['certPeriod'].vid;
      for (let cpInd in this.certPeriods) {
        let cpObj = this.certPeriods[cpInd];
        if (cpObj.value === vid) {
          val = cpObj.name;
          break;
        }
      }
      this.domainForm['cert']['certPeriod'].value = val;
    }, // changeCertPeriod
    // 证书分组
    changeCertGroup() {
      // 匹配文字
      let val = '';
      let vid = this.domainForm['cert']['certGroupId'].vid;
      for (let cgInd in this.certGroups) {
        let cgObj = this.certGroups[cgInd];
        if (cgObj.id === vid) {
          val = cgObj.name;
          break;
        }
      }
      this.domainForm['cert']['certGroupId'].value = val;
    }, // changeCertGroup
    // TODO: 以上证书相关

    // TODO: 以下waf相关
    getWafAccount() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/waf_vendor/?all=1',
      }).then((res) => {
        // console.log(` bak getWafAccount ...`, res.object);
        let res_obj = JSON.parse(res.object);
        that.wafAccounts = res_obj.data || [];
        // console.log(` bak getWafAccount ...`, that.wafAccounts);
      });
    }, // getWafAccount
    changeWafNodeType() {
      if (this.domainForm['waf']['wafNodeType'].vid === '0') {
        if (this.domainForm['waf']['wafLoadBalancing'].value === 'Least time') {
          this.domainForm['waf']['wafLoadBalancing'].value = 'IP hash';
        }
        this.domainForm['waf']['wafNodeType'].value = '混合云静态回源';
      } else {
        this.domainForm['waf']['wafNodeType'].value = '公共集群';
      }
    }, // changeWafNodeType
    getWafRoutingRule() {
      let id = this.domainForm['waf']['wafVendorId'].vid;
      if (!id) {
        this.domainForm['waf']['wafVendorId'].value = '';
        this.wafNodeDatas = [];
        this.domainForm['waf']['wafRoutingRules'].value = '';
        return;
      }
      //
      let name = '';
      for (let aInd in this.wafAccounts) {
        let wa = this.wafAccounts[aInd];
        if (wa.id + '' === id + '') {
          name = wa.account;
          break;
        }
      }
      this.domainForm['waf']['wafVendorId'].value = name;
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: `/v2/waf_custom_nodes/?all=1&vendor_id=${id}&order_by=Location`,
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.wafNodeDatas = res_obj.data || [];
        if (that.wafNodeDatas.length === 0) {
          that.domainForm['waf']['wafNodeType'].vid = '1';
          that.domainForm['waf']['wafNodeType'].value = '公共集群';
        } else {
          that.domainForm['waf']['wafNodeType'].vid = '0';
          that.domainForm['waf']['wafNodeType'].value = '混合云静态回源';
          if (that.domainForm['waf']['wafLoadBalancing'].value === 'Least time') {
            that.domainForm['waf']['wafLoadBalancing'].value = 'IP hash';
          }
        }
        that.initWafRoutingRule();
        // let locations = [];
        // // let vids = [];
        // for (let wnInd in that.wafNodeDatas) {
        // 	let wn = that.wafNodeDatas[wnInd];
        // 	locations.push(wn.Location);
        // 	// vids.push(wn.LocationId);
        // }
        // this.domainForm['waf']['wafRoutingRules'].arr = locations;
        // // this.domainForm['waf']['wafRoutingRules'].vids = vids;
        // console.log(` bak getWafRoutingRule ...`, that.wafNodeDatas);
      });
    }, // getWafRoutingRule
    initWafRoutingRule() {
      if (this.wafNodeDatas.length < 2) {
        this.domainForm.waf.wafRoutingRules = [];
        return;
      }
      // if (this.wafNodeDatas.length >= 2) { // 测试效果
      // 	this.wafNodeDatas = [this.wafNodeDatas[0], this.wafNodeDatas[1]];
      // }
      let wrrs = [];
      for (let rInd in this.wafNodeDatas) {
        // let nameSuf = `_${rInd - 0 + 1}`;
        let wnd = this.wafNodeDatas[rInd];
        let wafRR = {
          id: 'wafRoutingRules',
          name: 'waf防护节点',
          value: wnd.Location,
          vid: wnd.LocationId,
          tag: true,
          originIP: {id: 'originIP', name: 'waf服务器地址', value: '', arr: [], tag: true},
        };
        wrrs.push(wafRR);
      }
      this.domainForm.waf.wafRoutingRules = wrrs;
      let wafRoutingRuleValue = [];
      for (let wrInd in this.domainForm.waf.wafRoutingRules) {
        let twrr = this.domainForm.waf.wafRoutingRules[wrInd];
        wafRoutingRuleValue.push(twrr.vid);
      }
      this.domainForm.waf.wafRoutingRuleValue = wafRoutingRuleValue;
    }, // initWafRoutingRule
    addWafRoutingRule() {
      if (this.wafNodeDatas.length <= this.domainForm.waf.wafRoutingRules.length) {
        this.$message.warning('已达到可用waf防护节点最大值，不可再新增...');
        return;
      }
      let wafRR = {
        id: 'wafRoutingRules',
        name: 'waf防护节点',
        value: '',
        vid: '',
        tag: true,
        originIP: {id: 'originIP', name: 'waf服务器地址', value: '', arr: [], tag: true},
      };
      this.domainForm.waf.wafRoutingRules.push(wafRR);
    }, // addWafRoutingRule
    delWafRoutingRule(wrInd) {
      if (this.domainForm.waf.wafRoutingRules.length <= 2) {
        this.$message.warning('仅剩数量2，不可继续移除该waf防护节点...');
        return;
      }
      this.domainForm.waf.wafRoutingRules.splice(wrInd, 1);
      let wafRoutingRuleValue = [];
      for (let wrInd in this.domainForm.waf.wafRoutingRules) {
        let twrr = this.domainForm.waf.wafRoutingRules[wrInd];
        wafRoutingRuleValue.push(twrr.vid);
      }
      this.domainForm.waf.wafRoutingRuleValue = wafRoutingRuleValue;
    }, // delWafRoutingRule
    changeWafNodeData(wrInd) {
      let wrr = this.domainForm.waf.wafRoutingRules[wrInd];
      let vid = wrr.vid;
      let val = '';
      for (let rInd in this.wafNodeDatas) {
        let wnd = this.wafNodeDatas[rInd];
        if (wnd.LocationId === vid) {
          val = wnd.Location;
          break;
        }
      }
      wrr.value = val;
      let wafRoutingRuleValue = [];
      for (let wrInd in this.domainForm.waf.wafRoutingRules) {
        let twrr = this.domainForm.waf.wafRoutingRules[wrInd];
        wafRoutingRuleValue.push(twrr.vid);
      }
      this.domainForm.waf.wafRoutingRuleValue = wafRoutingRuleValue;
    }, // changeWafNodeData
    // TODO: 以上waf相关

    // TODO: 以下供应商、托管商相关
    // 获取供应商
    getSuppliers() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/suppliers/?all=1',
      }).then((res) => {
        // console.log(` bak getSuppliers ...`, res.object);
        let res_obj = JSON.parse(res.object);
        res_obj.data = this.deDuplication(res_obj.data, 'vendor')
        that.domainSuppliers = res_obj.data || [];
      });
    }, // getSuppliers
    // 获取托管商
    getHosters() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/hosters/?all=1',
      }).then((res) => {
        // console.log(` bak getCgetHostersertProduct ...`, res.object);
        let res_obj = JSON.parse(res.object);
        res_obj.data = this.deDuplication(res_obj.data, 'vendor')
        that.domainHosters = res_obj.data || [];
      });
    }, // getHosters
    deDuplication(arr, key) {
      var obj = {};
      arr = arr.reduce(function (item, next) {
        obj[next[key]] ? '' : (obj[next[key]] = true && item.push(next));
        return item;
      }, []);
      return arr;
    }, // deDuplication
    // 动态获取供应商账号
    supplierChange(val) {
      let that = this;
      that.form.vendorsAccount.value = '';
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/suppliers/?all=1&vendor=' + val,
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.supplierAccount = res_obj.data || [];
      });
    }, // supplierChange
    // 动态获取获取托管商账号
    hostersrChange(val) {
      let that = this;
      that.form.hosterAccount.value = '';
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/hosters/?all=1&vendor=' + val,
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.hostersAccount = res_obj.data || [];
      });
    }, // hostersrChange
    addNS() {
      if (this.form.domainNS.arrLen >= 4) {
        this.$message.warning('已达到添加NS最大值，不可再新增...');
        return;
      }
      this.form.domainNS.arrObj[this.form.domainNS.arrLen] = ''; // 清数据
      this.form.domainNS.arrLen += 1;
    }, // addNS
    delNS(dnInd) {
      if (this.form.domainNS.arrLen <= 2) {
        this.$message.warning('已达到添加NS最小值，不可再减少...');
        return;
      }
      this.form.domainNS.arrObj.splice(dnInd, 1);
      this.form.domainNS.arrObj.push();
      this.form.domainNS.arrLen -= 1;
    }, // delNS
    // TODO: 以上供应商、托管商相关

    hanleApproved() {
      if (this.form.isApproved.value === true) {
        this.form.isApproved.vid = '需要';
      } else {
        this.form.isApproved.vid = '不需要';
      }
    }, // hanleApproved

    // TODO: 以下项目git,jenkins相关
    /**
     * 得到配置的项目列表
     * 2023-07-08
     */
    getConfProjects() {
      // console.log(` ymzdgmpzForm getConfProjects ... `);
      let that = this;
      let url = that.baseURL + '/gitlabConfig/pageList?limit=1000&page=1';
      that.$get(url).then((res) => {
        // console.log(` bak getConfProjects [${url}] ... `, res);
        let confProjects = {};
        if (res.code === 0) {
          if (res.object && res.object.content && res.object.content.forEach) {
            res.object.content.forEach((d) => {
              confProjects[d.id] = d;
            });
          }
        }
        that.confProjects = confProjects;
      });
    }, // getConfProjects
    /**
     * 变更配置项目
     * 2023-07-08
     */
    chagneConfProject() {
      // console.log(` ymzdgmpzForm chagneConfProject ... `, this.tempForm.confProject);
      if (!this.tempForm.confProject) {
        this.form.projectName.value = '';
        this.form.env.value = '';
        this.form.app.value = '';
        this.form.branch.value = '';
        this.tempForm.confJenkinsId = '';
        this.tempForm.confGitId = '';
        this.tempForm.confJenkins = undefined;
        this.tempForm.jenkinsFData = {};
        this.tempForm.allCheck = {};
        this.tempForm.gitPathTreeData = [];
        this.form.gitPath.value = '';
        return;
      }
      let that = this;
      let confProj = this.confProjects[this.tempForm.confProject];
      // console.log(` chagneConfProject ... `, confProj);
      this.form.projectName.value = confProj.projectName;
      this.form.env.value = confProj.env;
      this.form.app.value = confProj.app;
      this.form.branch.value = confProj.branch;
      //
      this.tempForm.confJenkinsId = confProj.jobId;
      this.tempForm.confGitId = confProj.id;
      this.tempForm.gitPathTreeData = [];
      this.form.gitPath.value = '';
      this.getProjectInfo(confProj.jobId);
      // this.getProjectGitPath(confProj.id);
      if (this.tempForm.treeResolve) {
        this.loadGitPath();
      }
    }, // chagneConfProject
    /**
     * 得到指定配置项目的git信息
     * 2023-07-08
     */
    getProjectInfo(id) {
      // console.log(` ymzdgmpzForm getProjectInfo [${id}] ... `);
      let that = this;
      let url = that.baseURL + `/gitlabConfig/getJenkinsProject?id=${id}`;
      that.$get(url).then((res) => {
        // console.log(` bak getProjectInfo [${url}] ... `, res);
        let cJParams = undefined; // 属性基础数据
        let jFData = {}; // 属性提交数据
        let allCheck = {}; // 有全选的属性
        if (res.code === 0) {
          if (res.object && res.object.parameters) {
            if (res.object.parameters.parameterDefinitions) {
              cJParams = JSON.parse(res.object.parameters.parameterDefinitions);
            } else {
              cJParams = JSON.parse(res.object.parameters);
            }
            if (!cJParams.length) {
              cJParams = [cJParams]
            }
            cJParams.forEach(e => { // 直接拿来的前代码，复用
              if (e.type == 'PT_CHECKBOX' || e.type == 'PT_RADIO' || e.type === 'PT_SINGLE_SELECT') {
                if (e.name === 'hosts') {
                  e.type = 'PT_CHECKBOX';
                }
                if (!e.defaultParameterValue) {
                  // this.$Message.error('应用节点不存在')
                  that.$message({
                    showClose: true,
                    message: '应用节点不存在,多选框请在jenkins内默认全选',
                    type: 'warning'
                  });
                } else {
                  let dpVal = e.defaultParameterValue.value;
                  dpVal = dpVal.replace(/\s*/g, '');
                  while (dpVal.startsWith('"') || dpVal.startsWith("'")) {
                    dpVal = dpVal.substring(1);
                  }
                  while (dpVal.endsWith('"') || dpVal.endsWith("'")) {
                    dpVal = dpVal.substring(0, dpVal.length - 1);
                  }
                  let Checkbox = dpVal.split(',');
                  // let Checkbox = e.defaultParameterValue.value.replace(/\s*/g, '').split(',')
                  e.choices = Checkbox;
                  if (!jFData[e.name]) {
                    if (e.type == 'PT_RADIO') {
                      jFData[e.name] = e.choices[0];
                    } else {
                      allCheck[e.name] = true;
                      jFData[e.name] = e.choices;
                    }
                  }
                }
              } else {
                if (!jFData[e.name]) {
                  jFData[e.name] = (e.defaultParameterValue && e.defaultParameterValue.value !== undefined) ? e.defaultParameterValue.value : '';
                }
              }
            });
          }
        }
        that.tempForm.confJenkins = cJParams;
        that.tempForm.jenkinsFData = jFData;
        that.tempForm.allCheck = allCheck;
      });
    }, // getConfProjects
    loadGitPath(node, resolve) {
      // console.log(`  loadgitPath  ... `, node, resolve);
      if (!node || node.level === 0) {
        // 第一层数据
        if (resolve) {
          this.tempForm.treeResolve = resolve;
        } else if (this.tempForm.treeResolve) {
          resolve = this.tempForm.treeResolve;
        }
        this.getProjectGitPath(this.tempForm.confGitId, '', resolve);
      } else {
        this.getProjectGitPath(this.tempForm.confGitId, node.data.path, resolve);
      }
    }, // loadGitPath
    selGitPath(node) {
      // console.log(`  selGitPath  ... `, node);
      if (!node.end) {
        // 是文件夹
        return;
      }
      this.form.gitPath.value = node.path;
      let paths = node.path.split('/');
      let projObj = undefined;
      for (let poInd in this.tempForm.confJenkins) {
        let poObj = this.tempForm.confJenkins[poInd];
        if (poObj && poObj.name === 'project') {
          projObj = poObj;
          break;
        }
      }
      if (projObj) {
        let projName = paths[0];
        let has = false;
        for (let pInd in projObj.choices) {
          let pName = projObj.choices[pInd];
          if (pName) {
            pName = pName.trim();
          }
          if (pName === projName) {
            has = true;
            projName = projObj.choices[pInd]; // 需要原始，保留空格 2023-09-15
            break;
          }
        }
        if (has) {
          this.tempForm.jenkinsFData['project'] = projName;
        }
      }
    }, // selGitPath
    // getProjectGitLevelPath(lvl) {
    // 	// console.log(` getProjectGitLevelPath [${lvl}] ... `);
    // 	let id = this.tempForm.confGitId;
    // 	let directory = '';
    // 	if (lvl) {
    // 		// 这里认为路径长度一定是够用的
    // 		for (let i = 0; i < lvl; i++) {
    // 			directory += (directory ? '/' : '') + this.tempForm.gitPaths[i];
    // 		}
    // 	}
    // 	this.getProjectGitPath(id, directory);
    // 	this.tempForm.pathLvl = lvl;
    // }, // getgetProjectGitLevelPath
    getProjectGitPath(id, directory, resolve) {
      // console.log(` ymzdgmpzForm getProjectGitPath [${id}] : [${directory}] ... `);
      let that = this;
      let url = that.baseURL + `/gitlabConfig/getGitlabFile?id=${id}`;
      if (directory) {
        url += `&directory=${directory}`
      }
      that.$get(url).then((res) => {
        console.log(` bak getProjectGitPath [${url}] ... `, res);
        let gitLvlFiles = [];
        let treeNodes = [];

        if (res.code === 0) {
          if (res.object && res.object.forEach) {
            res.object.forEach((d) => {
              gitLvlFiles.push({
                nm: d.name + (d.type === 'TREE' ? '(folder)' : '(file)'), // 显示用路径
                pt: d.name, // 组合用路径
                tp: d.type,
              });
              let treeNode = {
                name: d.name,
                path: d.path,
              }
              if (d.type !== 'TREE') {
                // treeNode.files = [];
                treeNode.end = true;
              }
              treeNodes.push(treeNode);
            });
          }
        }
        // console.log(` gitLvlFiles ... `, gitLvlFiles);
        // that.$set(that.tempForm, 'gitLvlFiles', gitLvlFiles);
        that.tempForm.gitLvlFiles = gitLvlFiles;
        if (resolve) {
          // console.log(` treeNodes  ... `, treeNodes);
          resolve(treeNodes);
        }
        // console.log(` that.tempForm.gitLvlFiles ... `, that.tempForm.gitLvlFiles);
      });
    }, // getProjectGitPath
    /**
     * 选择路径
     */
    changeProjectGitLevelPath(lvl, d) {
      // console.log(` changeProjectGitLevelPath [${lvl}] ... `, d);
      let selPath = undefined;
      for (let i = 0; i < this.tempForm.gitLvlFiles.length; i++) {
        let lvlFile = this.tempForm.gitLvlFiles[i];
        if (lvlFile.pt === d) {
          selPath = lvlFile;
        }
      }
      let gitPaths = [];
      let gitPathsObj = [];
      for (let i = 0; i < lvl; i++) {
        gitPaths.push(this.tempForm.gitPaths[i]);
        gitPathsObj.push(this.tempForm.gitPathsObj[i]);
      }
      selPath.nm = selPath.pt; // 变更显示内容
      gitPaths.push(d);
      gitPathsObj.push(selPath);
      this.tempForm.gitEndPath = '';
      this.tempForm.gitPathOver = selPath.tp === 'TREE' ? false : true;
      if (this.tempForm.gitPathOver) {
        // 变更路径字段内容
        let path = '';
        for (let i = 0; i < gitPathsObj.length; i++) {
          path += (path ? '/' : '') + gitPathsObj[i].pt;
        }
        this.form.gitPath.value = path;
      }
      this.tempForm.gitPaths = gitPaths;
      this.tempForm.gitPathsObj = gitPathsObj;
    }, // changeProjectGitLevelPath
    /**
     * 2023-07-09
     */
    handleCheckAll(itemOP, choices) {
      if (this.tempForm.allCheck[itemOP] == true) {
        this.tempForm.jenkinsFData[itemOP] = choices;
      } else {
        this.tempForm.jenkinsFData[itemOP] = [];
      }
    }, // handleCheckAll
    /**
     * 项目选择控制
     * 2023-07-09
     */
    selectJobNodes(name, vals) {
      let click = false;
      this.tempForm.confJenkins.forEach((itemOP) => {
        if (name === itemOP.name) {
          click = (vals.length === itemOP.choices.length);
          return true;
        }
      });
      let tar = {};
      tar[name] = click;
      this.tempForm.allCheck[name] = click;
    }, // selectJobNodes
    // TODO: 以上项目git,jenkins相关

    // TODO: 以下CDN相关
    /** 获取CDN */
    getCDN() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/cdn_vendor_accounts/?all=1',
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        let cdnfs = [];
        let ydc = 0, hyc = 0, cwc = 0;
        if (res_obj.data && res_obj.data.forEach) {
          res_obj.data.forEach((d) => {
            // if (['incapsula', '云盾', 'grey', 'greypanel', '灰域', 'cdnetwork', 'cdnetworks'].indexOf(d.vendor.toLowerCase()) !== -1) {
            if (['云盾', 'grey', 'greypanel', '灰域', 'cdnetwork', 'cdnetworks'].indexOf(d.vendor.toLowerCase()) !== -1) {
              if (['云盾'].indexOf(d.vendor.toLowerCase()) !== -1) {
                ydc++;
              } else if (['grey', 'greypanel', '灰域'].indexOf(d.vendor.toLowerCase()) !== -1) {
                hyc++;
              } else if (['cdnetwork', 'cdnetworks'].indexOf(d.vendor.toLowerCase()) !== -1) {
                cwc++;
              }
              d.showVendor = `${d.vendor} (${d.account})`
              cdnfs.push(d);
            }
          });
        }
        that.CDNFactoryOptions = cdnfs;
        that.CDNFactoryTypes = (ydc > 0 ? 1 : 0) + (hyc > 0 ? 1 : 0) + (cwc > 0 ? 1 : 0);
        // console.log(` getCDN /v2/cdn_vendor_accounts/?all=1 bak types [${that.CDNFactoryTypes}] ... `, res_obj, that.CDNFactoryOptions);
      }).catch((e) => {
        console.log(` getCDN bak err `, e);
        // debugger
      });
    }, // getCDN
    getCDNSite(info, id) {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/cdn_vendor_accounts/' + id,
      }).then((res) => {
        let resObj = JSON.parse(res.object);
        console.log(` bak getCDNSite ...`, resObj);
        if (resObj.code === 0 && resObj.data) {
          info.siteArr = resObj.data;
        }
      })
    }, // getCDNSite
    getCDNContractItem(info, id) {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/cdn_vendor_accounts/' + id,
      }).then((res) => {
        let resObj = JSON.parse(res.object);
        // console.log(` bak getCDNContractItem ...`, resObj);
        if (resObj.code === 0 && resObj.data) {
          info.contractItemArr = resObj.data;
        }
      })
    }, // getCDNContractItem
    getCDNYundun(info, id) {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/cdn_vendors/?all=1',
      }).then((res) => {
        let resObj = JSON.parse(res.object);
        // console.log(` bak getCDNYundun ...`, resObj);
        let links = [];
        let cdnLinks = [];
        let linkSels = [];
        if (resObj.code === 0 && resObj.data) {
          let datas = resObj.data;
          datas.forEach((l) => {
            // if (l.name.startsWith('支付')) {
            if (l.name.endsWith('-hk') || l.name.endsWith('-us') || l.name.endsWith('-jp')) { // with haaland 2023-09-12
              // TODO:
              links.push({
                id: l.id,
                name: l.name,
              });
              if (cdnLinks.length < 3) {
                cdnLinks.push({
                  id: 'cdn_link',
                  name: '链接',
                  // value: l.name,
                  // vid: l.id,
                  value: '',
                  vid: '',
                });
              }
              // linkSels.push(l.id);
            }
          });
        }
        // if (links.length === 0) {
        // 	// 测试情况下
        // 	links = [{"id":85,"name":"支付-hk","code":"passquick.net","created_at":"2022-10-22 21:16:13","updated_at":"2022-10-22 21:16:17","status":"同步完成","domain_count":1093},{"id":86,"name":"支付-us","code":"unionddos.com unionpcdn.com","created_at":"2022-10-22 21:16:45","updated_at":"2023-08-10 20:04:56","status":"同步完成","domain_count":386},{"id":87,"name":"支付-jp","code":"fyingnet.com","created_at":"2022-10-24 21:09:51","updated_at":"2022-10-24 21:09:55","status":"同步完成","domain_count":159}];
        // 	links.forEach((l)=>{
        // 		cdnLinks.push({
        // 			id: 'cdn_link',
        // 			name: '链接',
        // 			value: l.name,
        // 			vid: l.id,
        // 		});
        // 		linkSels.push(l.id);
        // 	});
        // }
        info.linkArr = links;
        info.cdnLinks = cdnLinks;
        info.linkSels = linkSels;
      })
    }, // getCDNYundun
    // TODO: 以上CDN相关

    /** 获取回源地址 */
    getBackSourceAddress() {
      let that = this;
      // that.$get(that.baseURL + that.site.safeAreaList, {
      that.$get(that.baseURL + that.site.basicConfigCode, {
        code: 'domainBackSourceAddress'
      }).then((res) => {
        if (res && res.code == 0) {
          let obj = []
          res.object.forEach((elem, number) => {
            obj.push({
              value: elem.baseName,
              label: elem.baseName,
              children: []
            })
            elem.children.forEach((item, index) => {
              obj[number].children.push({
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
    }, // getBackSourceAddress

    /** 获取加白区域 */
    getSafeAreaList() {
      let that = this;
      // that.$get(that.baseURL + that.site.safeAreaList, {
      that.$get(that.baseURL + that.site.basicConfigCode, {
        code: 'domainAddWhiteArea', // 2022-05-17 with halland
      }).then((res) => {
        if (res && res.code == 0) {
          that.safeAreaOptions = [];
          res.object.forEach(elem => {
            elem.ip_list = [];
            elem.children.forEach(item => {
              elem.ip_list.push(item.baseName)
            });
            that.safeAreaOptions.push({label: elem.baseName, value: elem.baseName, children: elem.ip_list})
          });
        }
      })
    }, // getSafeAreaList

    /** 储存加白区域IP */
    handleIPlist(value) {
      let that = this;
      that.safeAreaOptions.forEach(elem => {
        if (elem.label == value) {
          // that.domain_group[index][1].ip_list = elem.children;
          that.domainForm['safeArea'].ip_list = elem.children;
        }
      });
    },

    /** 获取域名项目 */
    getDomainTagOptions() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/projects?all=1',
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.domainTagOptions = res_obj.data;
      })
    },
    /** 处理 根据域名项目获取域名标签 */
    handleChangeDomainTag(data) {
      let id = data.vid;
      let that = this;
      let val = '';
      for (let doInd in this.domainTagOptions) {
        let dtItem = this.domainTagOptions[doInd];
        if (dtItem && dtItem.id === id) {
          val = dtItem.name;
          break;
        }
      }
      data.value = val;
      that.domainForm['domainUse'].group = [];
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/tags?project_id=' + (id ? id : '') + '&limit=1000',
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.domainForm['domainUse'].group = res_obj.data;
      })
    }, // handleChangeDomainTag
    changeDomainTag(data) {
      let id = data.vid;
      let val = '';
      for (let gInd in data.group) {
        let gItem = data.group[gInd];
        if (gItem && gItem.id === id) {
          val = gItem.name;
          break;
        }
      }
      data.value = val;
    }, // changeDomainTag

    /** 域名类型控制域名列表是否可以输入 */
    handleChangeDomain(value) {
      let that = this;
      if (value === '后台域名') {
        // 仅后台，需要加白
        that.domainForm['safeArea'].tag = true;
        that.domainForm['safeArea'].disabled = false;
        // 开启域名列表
        that.domainForm['domainKey'].tag = true;
        that.domainForm['domainKey'].disabled = false;
      } else if (value === '备案域名') {
        // 关闭加白
        that.domainForm['safeArea'].value = '';
        that.domainForm['safeArea'].ip_list = [];
        that.domainForm['safeArea'].tag = false;
        that.domainForm['safeArea'].disabled = true;
        // 关闭域名列表
        that.domainForm['domainKey'].value = '';
        that.domainForm['domainKey'].tag = false;
        that.domainForm['domainKey'].disabled = true;
      } else { // 其他
        // 关闭加白
        that.domainForm['safeArea'].value = '';
        that.domainForm['safeArea'].ip_list = [];
        that.domainForm['safeArea'].tag = false;
        that.domainForm['safeArea'].disabled = true;
        // 开启域名列表
        that.domainForm['domainKey'].tag = true;
        that.domainForm['domainKey'].disabled = false;
      }
    },

    addPlanCDN(cInd) {
      if (this.domainForm['cdns'][cInd]['planCDNFactory'].length >= 3 || this.domainForm['cdns'][cInd]['planCDNFactory'].length >= this.CDNFactoryOptions.length) {
        // 已达上限，当前限制3
        return;
      }
      let pCdnF = {
        id: 'planCDNFactory',
        name: '预备解析CDN厂商',
        value: '',
        vid: '',
        tag: true,
        cdnSite: undefined,
        siteArr: [],
        cdnContractItem: undefined,
        contractItemArr: [],
        cdnLinks: undefined,
        linkArr: [],
        linkSels: [],
        subAccount: undefined,
        cdnOriginIP: {id: 'plan_cdn_originIP', name: '预备cdn回源地址', value: '', tag: true},
      };
      this.domainForm['cdns'][cInd]['planCDNFactory'].push(pCdnF);
    }, // addPlanCDN
    // 移除预备解析
    delPlanCDN(cInd, pcInd) {
      // if (this.domainForm['cdns'][cInd]['planCDNFactory'].length <= 1) {
      // 	this.$message.warning('仅剩数量1，不可继续移除该预备解析...');
      // 	return;
      // }
      this.domainForm['cdns'][cInd]['planCDNFactory'].splice(pcInd, 1);
      let vendors = [];
      for (let pInd in this.domainForm['cdns'][cInd]['planCDNFactory']) {
        let pObj = this.domainForm['cdns'][cInd]['planCDNFactory'][pInd];
        if (pObj.value) {
          vendors.push(pObj.value);
        }
      }
      if (this.domainForm['cdns'][cInd]['CDNFactory'].value) {
        vendors.push(this.domainForm['cdns'][cInd]['CDNFactory'].value);
      }
      this.domainForm['cdns'][cInd]['planCDNFactoryValue'] = vendors;
    }, // delPlanCDN
    handlePlanCDNFactoryChange(cInd, pcInd, data) {
      console.log(` handlePlanCDNFactoryChange 11 `, cInd, pcInd, data);
      let that = this;
      // that.domain_group[index]['CDNFactory'].value = value.join('、');
      let name = '';
      let hasCFGrey = '';
      let hasCFCdnetwork = '';
      let hasCFYundun = '';
      let cdnSite = undefined;
      let cdnContractItem = undefined;
      // let subAccount = undefined;
      let cdnLinks = undefined;
      this.CDNFactoryOptions.forEach((d) => { // 这里应该优化效率，暂时懒了 2023-07-26
        if (data.vid === d.id) {
          name = d.vendor;
          // 存在选项
          // if (['incapsula'].indexOf(d.vendor.toLowerCase()) !== -1) {
          // 	// 与上面逻辑有重复，容错类处理 2023-07-22
          // 	subAccount = { id: 'subAccount', name: '子账号', value: '', arr: [] };
          // }
          if (d.vendor.toLowerCase().startsWith('grey') || d.vendor.toLowerCase().startsWith('灰域')) {
            hasCFGrey = d.id;
            cdnSite = {id: 'site', name: '站点', value: '', vid: ''};
          }
          if (d.vendor.toLowerCase().startsWith('cdnetwork')) {
            hasCFCdnetwork = d.id;
            cdnContractItem = {id: 'contract-item', name: '合同号', value: '', vid: ''};
          }
          if (d.vendor.toLowerCase().startsWith('云盾')) {
            hasCFYundun = d.id;
            cdnLinks = [];
          }
        }
      });
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].value = name;
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].cdnSite = cdnSite;
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].siteArr = [];
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].cdnContractItem = cdnContractItem;
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].contractItemArr = [];
      // that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].subAccount = subAccount;
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].cdnLinks = cdnLinks;
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].linkArr = [];
      that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].linkSels = [];

      // 针对的处理 2023-08-30
      if (hasCFYundun) { // 云盾
        this.$set(that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd], 'http2https', {
          id: 'http2https',
          name: 'HTTP跳HTTPS',
          value: '全量跳转',
          vid: 'all'
        });
        this.$set(that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd], 'http2', {
          id: 'http2',
          name: 'HTTP2',
          value: '是',
          vid: true
        });
      } else if (hasCFGrey) { // 灰域
        this.$set(that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd], 'http2https', {
          id: 'http2https',
          name: 'HTTP跳HTTPS',
          value: '全量跳转',
          vid: 'all'
        });
        delete that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].http2;
      } else if (hasCFCdnetwork) { // network
        this.$set(that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd], 'http2https', {
          id: 'http2https',
          name: 'HTTP跳HTTPS',
          value: '全量跳转',
          vid: 'all'
        });
        this.$set(that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd], 'http2', {
          id: 'http2',
          name: 'HTTP2',
          value: '是',
          vid: true
        });
      } else {
        delete that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].http2https;
        delete that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].http2;
      }

      let origin = that.cdnOriginIPs[name];
      // console.log(` origin plan [${name}] ... `, origin);
      if (origin) {
        that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].cdnOriginIP.value = origin.join('\n');
      } else {
        that.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].cdnOriginIP.value = '';
      }

      /////
      let vendors = [];
      for (let pInd in that.domainForm['cdns'][cInd]['planCDNFactory']) {
        let pObj = that.domainForm['cdns'][cInd]['planCDNFactory'][pInd];
        if (pObj.value) {
          vendors.push(pObj.value);
        }
      }
      if (that.domainForm['cdns'][cInd]['CDNFactory'].value) {
        vendors.push(that.domainForm['cdns'][cInd]['CDNFactory'].value);
      }
      that.domainForm['cdns'][cInd]['planCDNFactoryValue'] = vendors;
      if (hasCFGrey) {
        this.getCDNSite(data, hasCFGrey);
      }
      if (hasCFCdnetwork) {
        this.getCDNContractItem(data, hasCFCdnetwork);
      }
      if (hasCFYundun) {
        this.getCDNYundun(data, hasCFYundun);
      }
    }, // handlePlanCDNFactoryChange
    /** 接入CDN
     * change 2023-05-23
     */
    handleCDNFactoryChange(cInd, data) {
      console.log(` handleCDNFactoryChange 22 `, cInd, data);
      // return;
      let that = this;
      let name = '';
      let hasCFGrey = '';
      let hasCFCdnetwork = '';
      let hasCFYundun = '';
      let cdnSite = undefined;
      let cdnContractItem = undefined;
      let cdnLinks = undefined;
      // let subAccount = undefined;
      this.CDNFactoryOptions.forEach((d) => { // 这里应该优化效率，暂时懒了 2023-07-26
        if (data.vid === d.id) {
          name = d.vendor;
          // 存在选项
          // if (['incapsula'].indexOf(d.vendor.toLowerCase()) !== -1) {
          // 	// 与上面逻辑有重复，容错类处理
          // 	subAccount = { id: 'subAccount', name: '子账号', value: '', arr: [] };
          // }
          if (d.vendor.toLowerCase().startsWith('grey') || d.vendor.toLowerCase().startsWith('灰域')) {
            hasCFGrey = d.id;
            cdnSite = {id: 'site', name: '站点', value: '', vid: ''};
          }
          if (d.vendor.toLowerCase().startsWith('cdnetwork')) {
            hasCFCdnetwork = d.id;
            cdnContractItem = {id: 'contract-item', name: '合同号', value: '', vid: ''};
          }
          if (d.vendor.toLowerCase().startsWith('云盾')) {
            hasCFYundun = d.id;
            // TODO:
            cdnLinks = [];
          }
        }
      });
      that.domainForm['cdns'][cInd]['CDNFactory'].value = name;
      that.domainForm['cdns'][cInd]['CDNFactory'].cdnSite = cdnSite;
      that.domainForm['cdns'][cInd]['CDNFactory'].siteArr = [];
      that.domainForm['cdns'][cInd]['CDNFactory'].cdnContractItem = cdnContractItem;
      that.domainForm['cdns'][cInd]['CDNFactory'].contractItemArr = [];
      that.domainForm['cdns'][cInd]['CDNFactory'].cdnLinks = cdnLinks;
      that.domainForm['cdns'][cInd]['CDNFactory'].linkArr = [];
      that.domainForm['cdns'][cInd]['CDNFactory'].linkSels = [];
      // that.domainForm['cdns'][cInd]['CDNFactory'].subAccount = subAccount;

      // 针对的处理 2023-08-30
      if (hasCFYundun) { // 云盾
        this.$set(that.domainForm['cdns'][cInd]['CDNFactory'], 'http2https', {
          id: 'http2https',
          name: 'HTTP跳HTTPS',
          value: '全量跳转',
          vid: 'all'
        });
        this.$set(that.domainForm['cdns'][cInd]['CDNFactory'], 'http2', {
          id: 'http2',
          name: 'HTTP2',
          value: '是',
          vid: true,
          index: String(cInd + 1)
        });
      } else if (hasCFGrey) { // 灰域
        this.$set(that.domainForm['cdns'][cInd]['CDNFactory'], 'http2https', {
          id: 'http2https',
          name: 'HTTP跳HTTPS',
          value: '全量跳转',
          vid: 'all'
        });
        delete that.domainForm['cdns'][cInd]['CDNFactory'].http2;
      } else if (hasCFCdnetwork) { // network
        this.$set(that.domainForm['cdns'][cInd]['CDNFactory'], 'http2https', {
          id: 'http2https',
          name: 'HTTP跳HTTPS',
          value: '全量跳转',
          vid: 'all'
        });
        this.$set(that.domainForm['cdns'][cInd]['CDNFactory'], 'http2', {
          id: 'http2',
          name: 'HTTP2',
          value: '是',
          vid: true,
          index: String(cInd + 1)
        });
      } else {
        delete that.domainForm['cdns'][cInd]['CDNFactory'].http2https;
        delete that.domainForm['cdns'][cInd]['CDNFactory'].http2;
      }

      let origin = that.cdnOriginIPs[name];
      // console.log(` origin [${name}] ... `, origin);
      if (origin) {
        that.domainForm['cdns'][cInd]['cdnOriginIP'].value = origin.join('\n');
      } else {
        that.domainForm['cdns'][cInd]['cdnOriginIP'].value = '';
      }

      // that.domainForm.cdns[index]['CDNFactory'].value = names.length ? names[0] : '';
      /////
      let vendors = [];
      for (let pInd in that.domainForm['cdns'][cInd]['planCDNFactory']) {
        let pObj = that.domainForm['cdns'][cInd]['planCDNFactory'][pInd];
        if (pObj.value) {
          vendors.push(pObj.value);
        }
      }
      if (that.domainForm['cdns'][cInd]['CDNFactory'].value) {
        vendors.push(that.domainForm['cdns'][cInd]['CDNFactory'].value);
      }
      that.domainForm['cdns'][cInd]['planCDNFactoryValue'] = vendors;
      // that.domainForm.cdns[index]['vendorId'].value = data.vid;
      if (hasCFGrey) {
        this.getCDNSite(data, hasCFGrey);
      }
      if (hasCFCdnetwork) {
        this.getCDNContractItem(data, hasCFCdnetwork);
      }
      if (hasCFYundun) {
        this.getCDNYundun(data, hasCFYundun);
      }
    },
    hanleCDNSiteChange(cfData) {
      // console.log(` in hanleCDNSiteChange ... `);
      let vid = cfData.cdnSite.vid;
      let val = '';
      for (let saInd in cfData.siteArr) {
        let saObj = cfData.siteArr[saInd];
        if (saObj.id === vid) {
          val = saObj.name;
          break;
        }
      }
      cfData.cdnSite.value = val;
    }, // hanleCDNSiteChange
    hanleCDNContractChange(cfData) {
      // console.log(` in hanleCDNContractChange ... `);
      let vid = cfData.cdnContractItem.vid;
      let val = '';
      for (let caInd in cfData.contractItemArr) {
        let caObj = cfData.contractItemArr[caInd];
        if (caObj.id === vid) {
          val = caObj.name;
          break;
        }
      }
      cfData.cdnContractItem.value = val;
    }, // hanleCDNContractChange

    addCDNLink(cfData) {
      let cLink = cfData.cdnLinks;
      if (cLink.length >= cfData.linkArr.length) {
        this.$message.warning('已达到可用链接(备)最大值，不可再新增...');
        return;
      }
      cLink.push({
        id: 'cdn_link',
        name: '链接',
        value: '',
        vid: '',
      });
    }, // addCDNLink
    delCDNLink(cfData, lInd) {
      let cLink = cfData.cdnLinks;
      if (cLink.length <= 1) {
        this.$message.warning('不可删除 链接(主)...');
        return;
      }
      cLink.splice(lInd, 1);
      let linkSels = [];
      cLink.forEach((l) => {
        linkSels.push(l.vid);
      });
      cfData.linkSels = linkSels;
    }, // delCDNLink
    hanleCDNLinkChange(data, cfData) {
      let vid = data.vid;
      let linkArr = cfData.linkArr;
      let name = '';
      for (let lInd in linkArr) {
        let l = linkArr[lInd];
        if (l.id === vid) {
          name = l.name;
        }
      }
      let cLink = cfData.cdnLinks;
      let linkSels = [];
      cLink.forEach((l) => {
        linkSels.push(l.vid);
      });
      data.value = name;
      cfData.linkSels = linkSels;
    }, // hanleCDNLinkChange
    /**
     * cdn厂商，是否HTTP跳HTTPS
     */
    hanleCDNHttp2Https(data) {
      let vid = data.vid;
      let val = '';
      switch (vid) {
        case 'off':
          val = '关闭';
          break;
        case 'all':
          val = '全量跳转';
          break;
        case 'special':
          val = '指定浏览器跳转';
          break;
      }
      data.value = val;
    }, // hanleCDNHttp2Https
    /**
     * cdn厂商，支持HTTP2
     */
    hanleCDNHttp2(data) {
      let vid = data.vid;
      if (vid) {
        data.value = '是';
      } else {
        data.value = '否';
      }
    }, // hanleCDNHttp2

    /** 选择子账号 */
    handleChangeSubAccount(cInd, value) {
      // this.domain_group[index][6+this.ind5Add].value = value.join('\n');
      this.domainForm['cdns'][cInd]['CDNFactory'].subAccount.value = value.join('\n');
    },
    handleChangePlanSubAccount(cInd, pcInd, value) {
      // this.domain_group[index][6+this.ind5Add].value = value.join('\n');
      this.domainForm['cdns'][cInd]['planCDNFactory'][pcInd].subAccount.value = value.join('\n');
    },

    /** 多选回源地址 */
    handleOriginIPArr(wrItem) {
      let value = wrItem.arr;
      let item_value = [];
      value.forEach(elem => {
        item_value.push(elem[2])
      });
      // this.domain_group[index][8+this.ind5Add].value = item_value.join('\n');
      wrItem.value = item_value.join('\n');
    },

    // IP 地址验证，可以输入多个，用英文逗号分隔
    multipleUPfiterIpAdress(str) {
      return {
        flag: /^(?:(?:^|,)(?:[0-9]|[1-9]\d|1\d{2}|2[0-4]\d|25[0-5])(?:\.(?:[0-9]|[1-9]\d|1\d{2}|2[0-4]\d|25[0-5])){3})+$/.test(str),
        msg: 'IP格式不正确,且多个IP地址用英文逗号分隔'
      }
    },

    /** TODO: 发布 */
    release() {
      let that = this;
      if (!that.title) {
        that.$message.warning('请输入流程标题');
        // return;
      }
      if (!that.form.projectName.value) {
        that.$message.warning(`请选择${that.form.projectName.name}`);
        // return;
      }

      // git，jenkins相关
      if (!that.form.gitPath.value) {
        that.$message.warning(`请选择${that.form.gitPath.name}`);
        // return;
      }

      // 托管商、供应商相关
      if (!that.form.vendors.value) {
        that.$message.warning(`请选择${that.form.vendors.name}`);
        // return;
      }
      if (!that.form.vendorsAccount.value) {
        that.$message.warning(`请选择${that.form.vendorsAccount.name}`);
        // return;
      }
      if (!that.form.hoster.value) {
        that.$message.warning(`请选择${that.form.hoster.name}`);
        // return;
      }
      if (!that.form.hosterAccount.value) {
        that.$message.warning(`请选择${that.form.hosterAccount.name}`);
        // return;
      }
      let dNS = [];
      for (let dnInd in that.form.domainNS.arrObj) {
        let dnVal = that.form.domainNS.arrObj[dnInd];
        if (dnVal.trim()) {
          dNS.push(dnVal.trim());
        }
      }
      if (dNS.length < 2) {
        that.$message.warning(`请有效至少2组填写域名NS，如托管商为aws，则随意填写不同内容两组`);
        // return;
      }
      if (new Set(dNS).size !== dNS.length) {
        that.$message.warning(`域名NS，不可有相同内容`);
        // return;
      }
      that.form.domainNS.value = dNS;

      let domains = [];
      // 基础部分
      // const domainRequireds = ['domainType', 'safeArea', 'domainTagBelong', 'domainUse', 'CDSelect', 'WSSelect', 'domainKey', 'httpToHttps', 'remark'];
      const domainRequireds = ['domainType', 'safeArea', 'domainTagBelong', 'domainUse', 'CDSelect', 'WSSelect', 'domainKey', 'httpToHttps'];
      for (let kInd in domainRequireds) {
        let drKey = domainRequireds[kInd];
        let dParam = that.domainForm[drKey];
        if (dParam.tag) {
          if (!that.domainForm[drKey].value) {
            setTimeout(() => {
              that.$message.warning(`${that.domainForm[drKey].name} 未选择`);
            }, 500);
            // return;
          }
          if (that.domainForm[drKey].value.trim && !that.domainForm[drKey].value.trim()) {
            setTimeout(() => {
              that.$message.warning(`${that.domainForm[drKey].name} 未选择`);
            }, 500);
            // return;
          }
        }
        let dp = {
          id: dParam.id,
          name: dParam.name,
          value: dParam.value,
        };
        if (dParam.vid) { // 对应特殊情况
          dp.vid = dParam.vid;
        }
        if (dParam.tp) { // 对应非配置显示
          dp.tp = dParam.tp;
        }
        domains.push(dp);
      }

      // cdn部分
      let domainCDN = [];
      domainCDN.push({
        id: that.domainForm['CDNSelect'].id,
        name: that.domainForm['CDNSelect'].name,
        value: that.domainForm['CDNSelect'].value,
      });
      if (that.domainForm['CDNSelect'].value === '接入CDN') {
        let cdns = that.domainForm['cdns'];
        for (let cInd in cdns) {
          let cdn = cdns[cInd];
          let nameSuf = '';
          if (cdns.length > 1) {
            nameSuf += `_${cInd - 0 + 1}`;
          }
          let dPCdn = {
            id: 'planCDNCount',
            name: '预案CDN数量' + nameSuf,
            value: cdn['planCDNFactory'].length,
          };
          domainCDN.push(dPCdn);
          if (cdn['planCDNFactory'].length) {
            // 预备解析
            for (let pcInd in cdn['planCDNFactory']) {
              let pCdnF = cdn['planCDNFactory'][pcInd];
              if (!pCdnF.value) {
                that.$message.warning(`CDN配置中第${pcInd - 0 + 1} ${pCdnF.name} 未选择`);
                // return;
              }
              let subInfo = undefined;
              let subObj = undefined;
              let pNameSuf = nameSuf;
              if (cdn['planCDNFactory'].length > 1) {
                pNameSuf += `_${pcInd - 0 + 1}`;
              }
              let dPCdn = {
                id: pCdnF.id,
                name: pCdnF.name + pNameSuf,
                value: pCdnF.value,
                vid: pCdnF.vid,
                tp: 'textarea',
              };
              domainCDN.push(dPCdn);
              if (pCdnF.cdnSite) { // 站点
                if (!pCdnF.cdnSite.value) {
                  that.$message.warning(`CDN配置中第${pcInd - 0 + 1} ${pCdnF.cdnSite.name} 未选择`);
                  // return;
                }
                subInfo = `${pCdnF.cdnSite.id}${pNameSuf}`;
                subObj = {
                  id: subInfo,
                  name: pCdnF.cdnSite.name + pNameSuf,
                  value: pCdnF.cdnSite.value,
                  vid: pCdnF.cdnSite.vid,
                  tp: 'textarea',
                };
              } else if (pCdnF.cdnContractItem) { // 合同号
                if (!pCdnF.cdnContractItem.value) {
                  that.$message.warning(`CDN配置中第${pcInd - 0 + 1} ${pCdnF.cdnContractItem.name} 未选择`);
                  // return;
                }
                subInfo = `${pCdnF.cdnContractItem.id}${pNameSuf}`;
                subObj = {
                  id: subInfo,
                  name: pCdnF.cdnContractItem.name + pNameSuf,
                  value: pCdnF.cdnContractItem.value,
                  vid: pCdnF.cdnContractItem.vid,
                  tp: 'textarea',
                };
              } else if (pCdnF.cdnLinks) { // FIXME: 链接
                for (let clInd in pCdnF.cdnLinks) {
                  let cl = pCdnF.cdnLinks[clInd];
                  let plNameSuf = pNameSuf + '_' + (clInd - 0 + 1);
                  if (!cl.value) {
                    that.$message.warning(`CDN配置中第${pcInd - 0 + 1} ${cl.name} 未选择`);
                    return;
                  }
                  subInfo = `${cl.id}${plNameSuf}`;
                  subObj = {
                    id: subInfo,
                    name: cl.name + plNameSuf,
                    value: cl.value,
                    vid: cl.vid,
                    tp: 'textarea',
                  };
                  dPCdn['subInfo' + (clInd - 0 + 1)] = subInfo;
                  domainCDN.push(subObj);
                }
                subInfo = undefined;
                // subInfo = `${pCdnF.cdnContractItem.id}${pNameSuf}`;
                // subObj = {
                // 	id: subInfo,
                // 	name: pCdnF.cdnContractItem.name + pNameSuf,
                // 	value: pCdnF.cdnContractItem.value,
                // };
                // } else if (pCdnF.subAccount) { // 子账号
                // 	if (!pCdnF.subAccount.value) {
                // 		that.$message.warning(`CDN配置中第${pcInd - 0 + 1} ${pCdnF.subAccount.name} 未选择`);
                // 		return;
                // 	}
                // 	subInfo = `${pCdnF.subAccount.id}${pNameSuf}`;
                // 	subObj = {
                // 		id: pCdnF.subAccount.id + pNameSuf,
                // 		name: pCdnF.subAccount.name + pNameSuf,
                // 		value: pCdnF.subAccount.value,
                // 		arr: pCdnF.subAccount.arr,
                // 	};
              }
              if (subInfo) {
                dPCdn['subInfo'] = subInfo;
                domainCDN.push(subObj);
              }

              if (pCdnF.http2https) { // add 2023-08-30
                // let h2hInfo = `${pCdnF.http2https.id}${pNameSuf}`;
                let h2hInfo = `plan_http2https${pNameSuf}`; // 因win需求变更 2023-11-07
                let h2hObj = {
                  id: h2hInfo,
                  name: pCdnF.http2https.name + pNameSuf,
                  value: pCdnF.http2https.value,
                  vid: pCdnF.http2https.vid,
                  tp: 'textarea',
                };
                dPCdn['http2httpsInfo'] = h2hInfo;
                domainCDN.push(h2hObj);
              }
              if (pCdnF.http2) { // add 2023-08-30
                let h2Info = `${pCdnF.http2.id}${pNameSuf}`;
                let h2Obj = {
                  id: h2Info,
                  name: pCdnF.http2.name + pNameSuf,
                  value: pCdnF.http2.value,
                  vid: pCdnF.http2.vid,
                  tp: 'textarea',
                };
                dPCdn['http2Info'] = h2Info;
                domainCDN.push(h2Obj);
              }

              // 预案cdn回源
              let pCdnO = pCdnF['cdnOriginIP'];
              // 一些校验
              let pCdnOVal = pCdnO.value.replace(/\n/g, ',').replace(/\s+/g, ',').split(',');
              let hasIp = false
              pCdnOVal.forEach(line => {
                const validRes = that.multipleUPfiterIpAdress(line)
                if (validRes.flag) {
                  hasIp = true
                }
              });
              if (hasIp) {
                that.$message.warning(`CDN配置中第${pcInd - 0 + 1} ${pCdnF.cdnOriginIP.name} 不能包含IP地址`);
                // return;
              }
              let pOriginId = pCdnO.id + pNameSuf;
              let dCdnO = {
                id: pOriginId,
                name: pCdnO.name + pNameSuf,
                value: pCdnO.value,
                tp: 'textarea',
              };
              dPCdn['originInfo'] = pOriginId;
              domainCDN.push(dCdnO);
            }
          }
          { // 解析
            let cdnF = cdn['CDNFactory'];
            if (!cdnF.value) {
              that.$message.warning(`CDN配置 ${cdnF.name} 未选择`);
              // return;
            }
            let subInfo = undefined;
            let subObj = undefined;
            let dCdn = {
              id: cdnF.id,
              name: cdnF.name + nameSuf,
              value: cdnF.value,
              vid: cdnF.vid,
              tp: 'textarea',
            };
            domainCDN.push(dCdn);
            if (cdnF.cdnSite) { // 站点
              if (!cdnF.cdnSite.value) {
                that.$message.warning(`CDN配置 ${cdnF.cdnSite.name} 未选择`);
                return;
              }
              subInfo = `cdnSite${nameSuf}`;
              subObj = {
                id: cdnF.cdnSite.id,
                name: cdnF.cdnSite.name + nameSuf,
                value: cdnF.cdnSite.value,
                vid: cdnF.cdnSite.vid,
                tp: 'textarea',
              };
            } else if (cdnF.cdnContractItem) { // 合同号
              if (!cdnF.cdnContractItem.value) {
                that.$message.warning(`CDN配置 ${cdnF.cdnContractItem.name} 未选择`);
                return;
              }
              subInfo = `cdnContractItem${nameSuf}`;
              subObj = {
                id: cdnF.cdnContractItem.id,
                name: cdnF.cdnContractItem.name + nameSuf,
                value: cdnF.cdnContractItem.value,
                vid: cdnF.cdnContractItem.vid,
                tp: 'textarea',
              };
            } else if (cdnF.cdnLinks) { // FIXME: 链接
              for (let clInd in cdnF.cdnLinks) {
                let cl = cdnF.cdnLinks[clInd];

                let plNameSuf = nameSuf + '_' + (clInd - 0 + 1);

                if (!cl.value) {
                  that.$message.warning(`CDN配置 ${cl.name} 未选择`);
                  return;
                }
                subInfo = `${cl.id}${plNameSuf}`;
                subObj = {
                  id: subInfo,
                  name: cl.name + plNameSuf,
                  value: cl.value,
                  vid: cl.vid,
                  tp: 'textarea',
                };

                dCdn['subInfo' + (clInd - 0 + 1)] = subInfo;
                domainCDN.push(subObj);

              }
              subInfo = undefined;
              // if (!cdnF.cdnContractItem.value) {
              // 	that.$message.warning(`CDN配置 ${cdnF.cdnContractItem.name} 未选择`);
              // 	return;
              // }
              // subInfo = `cdnContractItem${nameSuf}`;
              // subObj = {
              // 	id: cdnF.cdnContractItem.id,
              // 	name: cdnF.cdnContractItem.name + nameSuf,
              // 	value: cdnF.cdnContractItem.value,
              // };
              // } else if (cdnF.subAccount) { // 子账号
              // 	if (!cdnF.subAccount.value) {
              // 		that.$message.warning(`CDN配置 ${cdnF.subAccount.name} 未选择`);
              // 		return;
              // 	}
              // 	subInfo = `subAccount${nameSuf}`;
              // 	subObj = {
              // 		id: cdnF.subAccount.id,
              // 		name: cdnF.subAccount.name + nameSuf,
              // 		value: cdnF.subAccount.value,
              // 		arr: cdnF.subAccount.arr,
              // 	};
            }
            if (subInfo) {
              dCdn['subInfo'] = subInfo;
              domainCDN.push(subObj);
            }

            if (cdnF.http2https) { // add 2023-08-30
              let h2hInfo = `${cdnF.http2https.id}${nameSuf}`;
              let h2hObj = {
                id: h2hInfo,
                name: cdnF.http2https.name + nameSuf,
                value: cdnF.http2https.value,
                vid: cdnF.http2https.vid,
                tp: 'textarea',
              };
              dCdn['http2httpsInfo'] = h2hInfo;
              domainCDN.push(h2hObj);
            }
            if (cdnF.http2) { // add 2023-08-30
              let h2Info = `${cdnF.http2.id}${nameSuf}`;
              console.log("cdnF.http2------->", cdnF.http2)
              let h2Obj = {
                id: h2Info,
                name: cdnF.http2.name + nameSuf,
                value: cdnF.http2.value,
                index: cdnF.http2.index,
                vid: cdnF.http2.vid,
                tp: 'textarea',
              };
              dCdn['http2Info'] = h2Info;
              domainCDN.push(h2Obj);
            }

          }
          // cdn回源
          let cdnO = cdn['cdnOriginIP'];
          // 一些校验
          let cdnOVal = cdnO.value.replace(/\n/g, ',').replace(/\s+/g, ',').split(',');
          let hasIp = false
          cdnOVal.forEach(line => {
            const validRes = that.multipleUPfiterIpAdress(line)
            if (validRes.flag) {
              hasIp = true
            }
          });
          if (hasIp) {
            that.$message.warning(`CDN配置 ${cdnOVal.name} 不能包含IP地址`);
            return;
          }
          let dCdnO = {
            id: cdnO.id,
            name: cdnO.name + nameSuf,
            value: cdnO.value,
            tp: 'textarea',
          };
          domainCDN.push(dCdnO);
        }
      }
      // 插入cdn部分到内容
      let rs = false;
      let afterId = 'WSSelect';
      for (let sInd in domains) {
        let d = domains[sInd];
        if (d.id === afterId) {
          // 插入及跳出
          domains.splice(sInd - 0 + 1, 0, ...domainCDN);
          rs = true;
          break;
        }
      }
      if (!rs) {
        domains.splice(domains.length, 0, ...domainCDN);
      }

      // 回源相关 originIP、originIP_spare、originProtocol、originPort
      // if (that.domainForm['CDNSelect'].value === '接入CDN') { // del 2023-08-18
      // 	let domainOrigin = [];
      // 	//
      // 	let oip = that.domainForm['originIP'];
      // 	let oipVal = oip.value;
      // 	oipVal = oipVal.trim();
      // 	if (!oipVal) {
      // 		that.$message.warning(`${oip.name} 未填写`);
      // 		return;
      // 	}
      // 	// 一些校验
      // 	let oipVals = oipVal.replace(/\n/g, ',').replace(/\s+/g, ',').split(',');
      // 	let hasIp = false
      // 	oipVals.forEach(line => {
      // 		const validRes = that.multipleUPfiterIpAdress(line)
      // 		if (validRes.flag) {
      // 			hasIp = true
      // 		}
      // 	});
      // 	if (hasIp) {
      // 		that.$message.warning(`${oip.name} 不能包含IP地址`);
      // 		return;
      // 	}
      // 	let dop = {
      // 		id: oip.id,
      // 		name: oip.name,
      // 		value: oip.value,
      // 	};
      // 	domainOrigin.push(dop);
      // 	//
      // 	let osip = that.domainForm['originIP_spare'];
      // 	let osipVal = osip.value;
      // 	osipVal = osipVal.trim();
      // 	if (!osipVal) {
      // 		that.$message.warning(`${osip.name} 未填写`);
      // 		return;
      // 	}
      // 	// 一些校验
      // 	hasIp = false
      // 	let osipVals = osipVal.replace(/\n/g, ',').replace(/\s+/g, ',').split(',');
      // 	osipVals.forEach(line => {
      // 		const validRes = that.multipleUPfiterIpAdress(line)
      // 		if (validRes.flag) {
      // 			hasIp = true
      // 		}
      // 	});
      // 	if (hasIp) {
      // 		that.$message.warning(`${osip.name} 不能包含IP地址`);
      // 		return;
      // 	}
      // 	osipVals = osipVals.concat(oipVals)
      // 	const data = osipVals.reduce((r,v)=>{
      // 		r[0].has(v)?r[1][v]?r[1][v]++:r[1][v]=2:r[0].add(v);
      // 		return r;
      // 	}, [new Set,{}])[1];
      // 	if (JSON.stringify(data) !== '{}') {
      // 		that.$message.warning(`${oip.name} 不能和 ${osip.name} 有相同的项`);
      // 		return;
      // 	}
      // 	dop = {
      // 		id: osip.id,
      // 		name: osip.name,
      // 		value: osip.value,
      // 	};
      // 	domainOrigin.push(dop);
      // 	//
      // 	let optl = that.domainForm['originProtocol'];
      // 	let optlVal = optl.value;
      // 	optlVal = optlVal.trim();
      // 	if (!optlVal) {
      // 		that.$message.warning(`${optl.name} 未填写`);
      // 		return;
      // 	}
      // 	dop = {
      // 		id: optl.id,
      // 		name: optl.name,
      // 		value: optl.value,
      // 	};
      // 	domainOrigin.push(dop);
      // 	//
      // 	if (optlVal !== '协议跟随') {
      // 		let opt = that.domainForm['originPort'];
      // 		let optVal = opt.value;
      // 		optVal = optVal.trim();
      // 		if (!optVal) {
      // 			that.$message.warning(`${opt.name} 未填写`);
      // 			return;
      // 		}
      // 		dop = {
      // 			id: opt.id,
      // 			name: opt.name,
      // 			value: opt.value,
      // 		};
      // 		domainOrigin.push(dop);
      // 	}
      // 	// 插入回源相关到内容
      // 	rs = false;
      // 	afterId = 'domainKey';
      // 	for (let sInd in domains) {
      // 		let d = domains[sInd];
      // 		if (d.id === afterId) {
      // 			// 插入及跳出
      // 			domains.splice(sInd - 0 + 1, 0, ...domainOrigin);
      // 			rs = true;
      // 			break;
      // 		}
      // 	}
      // 	if (!rs) {
      // 		domains.splice(domains.length, 0, ...domainOrigin);
      // 	}
      // } // 回源相关结束


      { // 证书部分，只判非空
        let domainCert = [];
        domainCert.push({
          id: that.domainForm['needCert'].id,
          name: that.domainForm['needCert'].name,
          value: that.domainForm['needCert'].value,
        });
        if (that.domainForm['needCert'].value === '是') {
          let dCert = that.domainForm['cert'];
          const domainCertRequireds = dCert.certSelect.value === '1' ? ['certType', 'certAccount', 'certPid', 'certPeriod', 'certGroupId', 'certSelect'] : ['certType', 'certGroupId', 'certSelect'];
          for (let kInd in domainCertRequireds) {
            let dcrKey = domainCertRequireds[kInd];
            let dParam = dCert[dcrKey];
            if (dParam.tag) {
              if (!dParam.value) {
                setTimeout(() => {
                  that.$message.warning(`${dParam.name} 未选择`);
                }, 500);
                return;
              }
              if (dParam.value.trim && !dParam.value.trim()) {
                setTimeout(() => {
                  that.$message.warning(`${dParam.name} 未选择`);
                }, 500);
                return;
              }
            }
            let dp = {
              id: dParam.id,
              name: dParam.name,
              value: dParam.value,
              tp: 'textarea',
            };
            if (dParam.vid) {
              dp.vid = dParam.vid;
            }
            domainCert.push(dp);
          }
        }
        // 插入证书部分到内容
        rs = false;
        // afterId = that.domainForm['CDNSelect'].value === '接入CDN' ? 'originPort' : 'domainKey';
        afterId = 'domainKey';
        for (let sInd in domains) {
          let d = domains[sInd];
          if (d.id === afterId) {
            // 插入及跳出
            domains.splice(sInd - 0 + 1, 0, ...domainCert);
            rs = true;
            break;
          }
        }
        if (!rs) {
          domains.splice(domains.length, 0, ...domainCert);
        }
      } // 证书部分结束

      { // waf部分
        let domainWaf = [];
        domainWaf.push({
          id: that.domainForm['connectWAF'].id,
          name: that.domainForm['connectWAF'].name,
          value: that.domainForm['connectWAF'].value,
        });
        if (that.domainForm['connectWAF'].value === '是') {
          let dWaf = that.domainForm['waf'];
          //
          let wp = dWaf['wafVendorId'];
          let wpVal = wp.value;
          wpVal = wpVal.trim();
          if (!wpVal) {
            that.$message.warning(`${wp.name} 未填写`);
            return;
          }
          let dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            vid: wp.vid,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafNodeType'];
          wpVal = wp.vid;
          let wafNodeType = wpVal;
          dp = {
            id: wp.id,
            name: wp.name,
            value: wp.value,
            vid: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafType'];
          wpVal = wp.arr;
          if (!wpVal.length) {
            that.$message.warning(`${wp.name} 未填写`);
            return;
          }
          let wafType = wp.arr;
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal.join('、'),
            arr: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafHttpsRedirect'];
          wpVal = wp.value;
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafHttpToUserIp'];
          wpVal = wp.value;
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          if (wafNodeType === '0') {

            for (let wrrInd in dWaf['wafRoutingRules']) {

              let wrNameSuf = '_' + (wrrInd - 0 + 1);

              wp = dWaf['wafRoutingRules'][wrrInd];

              wpVal = wp.value;
              if (!wpVal) {
                that.$message.warning(`${wp.name} 未填写`);
                return;
              }
              dp = {
                id: wp.id,
                name: wp.name + wrNameSuf,
                value: wpVal,
                vid: wp.vid,
                tp: 'textarea',
              };
              let wrrDp = dp;
              domainWaf.push(dp);

              wp = wp.originIP;
              wpVal = wp.value;
              if (!wpVal) {
                that.$message.warning(`${wp.name} 未填写`);
                return;
              }
              let wOriginId = wp.id + wrNameSuf;
              dp = {
                id: wOriginId,
                name: wp.name + wrNameSuf,
                value: wpVal,
                tp: 'textarea',
              };
              domainWaf.push(dp);
              wrrDp['originInfo'] = wOriginId;

            }

            // wp = dWaf['wafRoutingRules'];
            // wpVal = wp.arr;
            // if (!wpVal.length) {
            // 	that.$message.warning(`${wp.name} 未填写`);
            // 	return;
            // }
            // let vids = [];
            // for (let wnInd in this.wafNodeDatas) {
            // 	let wnVal = this.wafNodeDatas[wnInd];
            // 	if (wpVal.indexOf(wnVal.Location) !== -1) {
            // 		vids.push(wnVal.LocationId);
            // 	}
            // }
            // dp = {
            // 	id: wp.id,
            // 	name: wp.name,
            // 	value: wpVal.join('、'),
            // 	arr: wpVal,
            // 	vids: vids,
            // };
            // domainWaf.push(dp);

          }
          //
          if (wafType.indexOf('HTTP') !== -1) {
            wp = dWaf['wafHttpPort'];
            wpVal = wp.value;
            if (!wpVal) {
              that.$message.warning(`${wp.name} 未填写`);
              return;
            }
            dp = {
              id: wp.id,
              name: wp.name,
              value: wpVal,
              tp: 'textarea',
            };
            domainWaf.push(dp);
          }
          //
          if (wafType.indexOf('HTTPS') !== -1 || wafType.indexOf('HTTP2') !== -1) {
            wp = dWaf['wafHttpsPort'];
            wpVal = wp.value;
            if (!wpVal) {
              that.$message.warning(`${wp.name} 未填写`);
              return;
            }
            dp = {
              id: wp.id,
              name: wp.name,
              value: wpVal,
              tp: 'textarea',
            };
            domainWaf.push(dp);
          }
          //
          wp = dWaf['wafIsAccessProduct'];
          wpVal = wp.value;
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafLoadBalancing'];
          wpVal = wp.value;
          let wlbKV = {
            'IP hash': '0',
            '轮询': '1',
            'Least time': '2',
          };
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            vid: wlbKV[wpVal],
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafLogHeadersV'];
          wpVal = wp.value;
          if (!wpVal) {
            that.$message.warning(`${wp.name} 未填写`);
            return;
          }
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafLogHeadersK'];
          wpVal = wp.value;
          if (!wpVal) {
            that.$message.warning(`${wp.name} 未填写`);
            return;
          }
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafAcScantools'];
          wpVal = wp.value;
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
          //
          wp = dWaf['wafAcCollaborative'];
          wpVal = wp.value;
          dp = {
            id: wp.id,
            name: wp.name,
            value: wpVal,
            tp: 'textarea',
          };
          domainWaf.push(dp);
        }
        rs = false;
        afterId = 'httpToHttps';
        for (let sInd in domains) {
          let d = domains[sInd];
          if (d.id === afterId) {
            // 插入及跳出
            domains.splice(sInd - 0 + 1, 0, ...domainWaf);
            rs = true;
            break;
          }
        }
        if (!rs) {
          domains.splice(domains.length, 0, ...domainWaf);
        }
      }
      // TODO:

      // that.form.CDNFactory.value = that.domainForm.CDNSelect.value === '接入CDN' ? '接入CDN' : '不接入CDN'; //

      // 域名部分加入
      that.form.domainList.children = [domains];

      // FIXME: 托管商 供应商

      const rowVendors = that.supplierAccount.filter((it) => it.account === that.form.vendorsAccount.value);
      const rowHoster = that.hostersAccount.filter((it) => it.account === that.form.hosterAccount.value);
      that.form.vendorsAccountId.value = rowVendors[0].id;
      that.form.hosterAccountId.value = rowHoster[0].id;

      // 提交
      that.handleRelease();
    }, // release

    /**
     * 将项目处理为要提交的内容
     * add 2023-07-10
     */
    jobToParam() {
      // console.log(` jobToParam job ... `, this.tempForm.confJenkins, this.tempForm.jenkinsFData);
      const param = {};
      for (let ind in this.tempForm.confJenkins) {
        let item = this.tempForm.confJenkins[ind];
        if (Array.isArray(this.tempForm.jenkinsFData[item.name])) {
          param[item.name] = this.tempForm.jenkinsFData[item.name].join(',');
        } else {
          param[item.name] = this.tempForm.jenkinsFData[item.name];
        }
      }
      const params = {
        jobId: this.tempForm.confJenkinsId,
        paramMap: param,
      };
      return params;
    }, // jobToParam

    /** FIXME: 发布 */
    handleRelease() {
      let that = this;

      // 组合应用jenkins信息
      const jenkinsParams = this.jobToParam();
      let contValue = [{status: '申请详情'}];
      for (let ind in that.form) {
        let valObj = that.form[ind];
        if (valObj.id === 'jenkinsParams') {
          // 2023-07-10
          valObj.value = JSON.stringify(jenkinsParams);
          valObj.tp = 'textarea';
        } else if (valObj.id === 'domainNS') {
          valObj = JSON.parse(JSON.stringify(valObj));
          delete valObj['arrObj'];
          delete valObj['arrLen'];
        }
        contValue.push(valObj);
      }

      that.disabled = true;
      // console.log(` handleRelease contValue ... `, JSON.stringify(contValue));
      // return;
      console.log("contValue-------------->",contValue)
      that.$post(that.baseURL + that.site.taskStart + '/' + that.modelId, {
        detail: JSON.stringify([contValue]),
        type: that.modelKey,
        userId: that.userId,
        title: that.title,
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
                self.$message.warning(data[i].result + '，请在上传列表中删除后尝试重新上传或联系管理员。');
              } else {
                self.form.upload.files.push({value: data[i].fileName, link: data[i].filePath});
                setTimeout(() => {
                  self.$message.success('上传文件成功' + '：' + data[i].fileName);
                }, 500);
              }
            }
            self.uploadText = '选取文件';
            self.uploadIcon = 'el-icon-paperclip';
            self.uploadLoading = false;
          } else {
            self.form.upload.files = [];
            self.$message.info('上传0个文件');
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

.td-width {
  width: 200px;
}
</style>