<template>
  <div class="drawer-body">
    <!-- 域名自动购买及自动配置流程:老版测试用 -->
    <div class="button-header">
      <el-row :gutter="10">
        <el-col :span="10">
          <el-button  size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
          <el-button  size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
            @click="release">发 布</el-button>

          <el-tooltip class="item" effect="dark" content="注：上传的附件无法保存至草稿箱" placement="top">
            <el-button v-if="!detail"  size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
            </el-button>
          </el-tooltip>
        </el-col>
      </el-row>
    </div>

    <div class="table-main">
      <el-row :gutter="24">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{header}}</div>

        <table class="table table-width">
          <tbody>

            <tr>
              <td class="td td-width"><span class="tag">*</span>流程标题</td>
              <td>
                <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit"></el-input>
              </td>
            </tr>

            <!-- <tr>
              <td class="td td-width"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.project.name">
                  <el-option v-for="item in domainAttributionOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr> -->
            <!-- <tr><! -- 配置应用选择 -- //>
              <td class="td td-width"><span class="tag">*</span>配置应用</td>
              <td>
                <el-select v-model="tempForm.confProject" size="small" class="select-width" placeholder="请选择配置应用" @change="chagneConfProject" filterable clearable>
                  <el-option v-for="item in confProjects" :label="item.app" :value="item.id" :key="item.id">
                  </el-option>
                </el-select>
              </td>
            </tr> -->
            <tr><!-- 配置应用选择 -->
              <td class="td td-width"><span class="tag">*</span>项目</td>
              <td>
                <el-select v-model="tempForm.confProject" size="small" class="select-width" placeholder="请选择项目" @change="chagneConfProject" filterable clearable>
                  <el-option v-for="item in confProjects" :label="item.projectName" :value="item.id" :key="item.id">
                  </el-option>
                </el-select>
              </td>
            </tr>
            <!-- <tr><! -- 配置应用对应的项目 -- //>
              <td class="td td-width">{{form.projectName.name}}</td>
              <td>
                <el-input placeholder="请先选择项目" v-model="form.projectName.value" size="small" disabled></el-input>
              </td>
            </tr> -->
            <!-- <tr><! -- 配置应用对应的环境 -- //>
              <td class="td td-width">{{form.env.name}}</td>
              <td>
                <el-input placeholder="请先选择配置应用" v-model="form.env.value" size="small" disabled></el-input>
              </td>
            </tr> -->
            <!-- <tr><! -- 配置应用对应的应用git分支 -- //>
              <td class="td td-width">{{form.branch.name}}</td>
              <td>
                <el-input placeholder="请先选择项目" v-model="form.branch.value" size="small" disabled></el-input>
              </td>
            </tr> -->

            <template v-if="tempForm.confJenkins">
              <!-- <tr>
                <td class="td td-width">git路径选择</td>
                <td>
                  <template v-for="(gPath, gpInd) in tempForm.gitPaths">
                    <el-select v-model="tempForm.gitPaths[gpInd]" style="width:120px;" :key="'gp_' + gpInd" @visible-change="(show)=>{if(show){getProjectGitLevelPath(gpInd)}}" @change="(d)=>{changeProjectGitLevelPath(gpInd, d);}">
                      <template v-if="tempForm.pathLvl === gpInd && tempForm.gitLvlFiles.length">
                        <el-option v-for="(gpp, gppInd) in tempForm.gitLvlFiles" :label="gpp.nm" :value="gpp.pt" :key="'gpp_' + gppInd"></el-option>
                      </template>
                      <template v-else-if="tempForm.gitPathsObj[gpInd]">
                        <el-option :label="tempForm.gitPathsObj[gpInd].nm" :value="tempForm.gitPathsObj[gpInd].nm"></el-option>
                      </template>
                    </el-select>
                    <template v-if="gpInd < (tempForm.gitPaths.length - 1)">
                      /
                    </template>
                    <template v-else-if="!tempForm.gitPathOver">
                      /
                    </template>
                  </template>
                  <template v-if="!tempForm.gitPathOver">
                    <el-select v-model="tempForm.gitEndPath" style="width:120px;" @visible-change="(show)=>{if(show){getProjectGitLevelPath(tempForm.gitPaths.length)}}" @change="(d)=>{changeProjectGitLevelPath(tempForm.gitPaths.length, d)}">
                      <template v-if="tempForm.pathLvl === tempForm.gitPaths.length && tempForm.gitLvlFiles.length">
                        <el-option v-for="(gpp, gppInd) in tempForm.gitLvlFiles" :label="gpp.nm" :value="gpp.pt" :key="'gpp_' + gppInd"></el-option>
                      </template>
                    </el-select>
                  </template>
                </td>
              </tr> -->

              <tr>
                <td class="td td-width">git路径选择</td>
                <td>
                  <div style="width: 100%; max-height: 480px; overflow: auto;">
                    <el-tree :data="tempForm.gitPathTreeData" :props="tempForm.gitPathTreeProps" :load="loadGitPath" lazy @node-click="selGitPath"></el-tree>
                  </div>
                </td>
              </tr>

              <tr>
                <td class="td td-width">{{form.gitPath.name}}</td>
                <td>
                  <el-input placeholder="请通过“git路径选择”选取" v-model="form.gitPath.value" size="small" disabled clearable></el-input>
                </td>
              </tr>

              <!-- <tr>
                <td class="td td-width">
                  jenkins参数
                </td>
                <td>
                  {{tempForm.confJenkins}}
                </td>
              </tr> -->
              <!-- <tr>
                <td class="td td-width">
                  发布说明
                </td>
                <td>
                  <el-input type="textarea" rows='5' v-model="tempForm.remark" placeholder="请输入发布说明">
                  </el-input>
                </td>
              </tr> -->
              
            <tr><!-- 配置应用对应的应用名 -->
              <td class="td td-width">{{form.app.name}}</td>
              <td>
                <el-input placeholder="请先选择项目" v-model="form.app.value" size="small" disabled></el-input>
              </td>
            </tr>

              <!-- 配置信息 -->
              <template v-for="(itemOP, pInd) in tempForm.confJenkins">
                <tr :key="'jp_' + pInd">
                  <td class="td td-width">
                    {{itemOP.name}}
                  </td>
                  <td>
                    <template v-if="itemOP.type === 'StringParameterDefinition'">
                      <el-input size="small" v-model="tempForm.jenkinsFData[itemOP.name]" :placeholder="itemOP.description">
                      </el-input>
                      <span v-if="itemOP.name === 'version'" style="color:#F56C6C">{{itemOP.description}}</span><!-- 针对version，红色提示 haaland通过业务人需求 2023-01-17 -->
                      <span v-else style="color:#a2a2a2">{{itemOP.description}}</span>
                    </template>
                    <template v-else-if="itemOP.type === 'ChoiceParameterDefinition'">
                      <el-select v-model="tempForm.jenkinsFData[itemOP.name]" :placeholder="itemOP.description">
                        <el-option v-for="i in itemOP.choices" :key="i" :value="i">{{i}}</el-option>
                      </el-select>
                      <span style="color:#a2a2a2">{{itemOP.description}}</span>
                    </template>
                    <template v-else-if="itemOP.type === 'PT_CHECKBOX'||itemOP.type === 'PT_SINGLE_SELECT'">
                      <div>
                        <el-checkbox v-model="tempForm.allCheck[itemOP.name]" @change="handleCheckAll(itemOP.name,itemOP.choices)">
                          全选</el-checkbox>
                      </div>
                      <el-checkbox-group v-model="tempForm.jenkinsFData[itemOP.name]" @change="(vals)=>{selectJobNodes(itemOP.name, vals)}">
                        <el-checkbox v-for="(i, cInd) in itemOP.choices" :label="i" :key="cInd"></el-checkbox>
                      </el-checkbox-group>
                      <span style="color:#a2a2a2">{{itemOP.description}}</span>
                    </template>
                    <template v-else-if="itemOP.type === 'BooleanParameterDefinition'">
                      <el-switch v-model="tempForm.jenkinsFData[itemOP.name]">
                      </el-switch>
                      <span style="color:#a2a2a2">{{itemOP.description}}</span>
                    </template>
                    <template v-else-if="itemOP.type === 'PT_RADIO'">
                      <el-radio-group v-model="tempForm.jenkinsFData[itemOP.name]">
                        <el-radio v-for="(i, cInd) in itemOP.choices" :label="i" :key="cInd">{{i}}</el-radio>
                      </el-radio-group>
                      <div style="color:#a2a2a2">{{itemOP.description}}</div>
                    </template>

                  </td>
                </tr>
              </template>

            </template>

            <tr>
              <td class="td td-width">{{form.sourceRemark.name}}</td>
              <td>
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.sourceRemark.name"
                  v-model="form.sourceRemark.value">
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
                  <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                    :http-request="uploadFile" multiple :limit="10" ref="upload" :on-change="handleUploadChang"
                    :on-remove="handleUploadRemove">
                    <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading">{{uploadText}}</el-button>
                    <div class="trigger-tag">
                      <el-alert title="请注意：文件名称不要使用英文逗号。" type="warning" show-icon :closable="false"></el-alert>
                    </div>
                  </el-upload>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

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

              <tr>
                <td class="td">腾讯CDN</td>
                <td>API域名、静态资源域名等备案域名</td>
                <td>非备案域名</td>
                <td>可回源高端口</td>
              </tr>

              <tr>
                <td class="td">阿里云CDN</td>
                <td>API域名、静态资源域名等备案域名</td>
                <td>非备案域名</td>
                <td>不可回源高端口</td>
              </tr>

              <tr>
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
              </tr>

              <tr>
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
              </tr>

              <tr>
                <td class="td">sky301</td>
                <td>仅被墙域名</td>
                <td></td>
                <td></td>
              </tr>

              <tr>
                <td class="td">http301</td>
                <td>仅被墙域名</td>
                <td></td>
                <td></td>
              </tr>
              
            </tbody>
          </table>
        </div>

        </el-col>

        <el-col :span="12">
          <div class="table-main-right" v-if="domain_group.length > 0">
            <!-- <div class="parent"> -->

              <table class="table child tr-bg relative" v-for="(group, index) of domain_group" :key="index">
                <tbody>
                  <template v-for="(info, key) of group">
                    <tr v-if="!info.noShow" :key="key">
                      <td class="td td-width"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                      <td>

                        <el-select v-if="info.id == 'domainType'" v-model="info.value" size="small" class="select-width"
                          :placeholder="'请选择' + info.name" @change="handleChangeDomain(index, info.value)">
                          <el-option v-for="item in domainTypeOptions" :key="item.value" :label="item.label"
                            :value="item.value">
                          </el-option>
                        </el-select>

                        <el-select v-else-if="info.id == 'safeArea'" v-model="info.value" size="small" class="select-width" @change="handleIPlist(index, info.value)"
                          :placeholder="'请选择' + info.name" :disabled="info.disabled">
                          <el-option v-for="item in safeAreaOptions" :key="item.value" :label="item.label"
                            :value="item.value">
                          </el-option>
                        </el-select>
                        
                        <el-select v-else-if="info.id == 'domainTagBelong'" v-model="info.value" size="small" class="select-width"
                          :placeholder="'请选择' + info.name" filterable @change="handleChangeDomainTag(index, info.value)">
                          <el-option v-for="item in domainTagOptions" :key="item.id" :label="item.name" :value="item.id">
                          </el-option>
                        </el-select>

                        <el-select v-else-if="info.id == 'domainUse'" v-model="info.value" size="small" filterable class="select-width"
                          :placeholder="'请选择' + info.name">
                          <el-option v-for="item in info.group" :key="item.id" :label="item.name" :value="item.id">
                          </el-option>
                        </el-select>

                        <el-switch v-else-if="info.id == 'CDNSelect'" v-model="info.value"  active-value="接入CDN" inactive-value="不接入CDN" active-text="是" inactive-text="否" @change="handleCDNSwitch(index, info.value)"></el-switch>

                        <!-- 是否开启跨域 2022-02-10 -->
                        <el-switch v-else-if="info.id == 'CDSelect'" v-model="info.value"  active-value="跨域" inactive-value="不跨域" active-text="是" inactive-text="否"></el-switch>
                        <!-- 是否开启websocket 2022-02-10 -->
                        <el-switch v-else-if="info.id == 'WSSelect'" v-model="info.value"  active-value="开启WebSocket" inactive-value="不开启WebSocket" active-text="是" inactive-text="否" ></el-switch>

                        <template v-else-if="info.id == 'CDNFactory'">
                          <el-select v-model="info.arrIds" class="select-width" size="small" :placeholder="info.disabled ? '无需选择' :'请选择' + info.name" multiple :disabled="info.disabled" @change="handleCDNFactoryChange(index, info)" filterable><!-- 这里有特殊处理 2023-05-23 -->
                            <!-- <el-option v-for="item in CDNFactoryOptions" :key="item.id" :label="item.vendor" :value="item.id"></el-option> -->
                            <el-option v-for="item in CDNFactoryOptions" :label="item.showVendor" :value="item.id" :key="item.id"></el-option>
                          </el-select>
                            <!-- FIXME: grey 的 显示站点 -->
                            <template v-if="info.hasCFGrey">

                            <!-- </td>
                          </tr>
                          <tr>
                            <td class="td td-width"><span class="tag">*</span>{{group[18 + ind5Add].name}}</td>
                            <td> -->
                              <el-select v-model="group[18 + ind5Add].value" class="select-width" size="small" :placeholder="'请选择' + group[18 + ind5Add].name" filterable clearable>
                                <el-option v-for="sItem in info.siteArr" :label="sItem.name" :value="sItem.id" :key="sItem.id"></el-option>
                              </el-select>
                            </template>
                            
                            <!-- FIXME: cdnetworks 的 显示合同号 -->
                            <template v-if="info.hasCFCdnetwork">

                            <!-- </td>
                          </tr>
                          <tr>
                            <td class="td td-width"><span class="tag">*</span>{{group[18 + ind5Add].name}}</td>
                            <td> -->
                              <el-select v-model="group[19 + ind5Add].value" class="select-width" size="small" :placeholder="'请选择' + group[19 + ind5Add].name" filterable clearable>
                                <el-option v-for="sItem in info.contractItemArr" :label="sItem.name" :value="sItem.name" :key="sItem.id"></el-option>
                              </el-select>
                              
                            </template>

                        </template>

                        <el-select v-else-if="info.id == 'subAccount'"  v-model="info.arr" size="small" class="select-width" placeholder="请先选择CDN厂商：incapsula" multiple :disabled="info.disabled" @change="handleChangeSubAccount(index, info.arr)" filterable>
                          <el-option v-for="item in incapsulaOptions" :key="item.value" :label="item.label"
                            :value="item.value">
                            <span style="float: left">{{ item.label }}</span>
                            <span style="float: right; color: #8492a6; font-size: 13px">{{ item.porject }}</span>
                          </el-option>
                        </el-select>

                        <el-input v-else-if="info.id == 'domainKey'"
                          :placeholder="info.disabled ? '备案域名无需输入' : '可使用回车、空格、及(,)进行分隔'" v-model="info.value"
                          :disabled="info.disabled" type="textarea" :autosize="{ minRows: 3 }" size="small"
                          oninput="value=value.replace(/[^a-za-z0-9,.\n\s\*-]/ig,'')">
                        </el-input>

                        <template v-else-if="info.id == 'originIP'">
                          <el-cascader
                            style="width:100%;"
                            :disabled="info.disabled"
                            :placeholder="info.disabled ? '无需选择' :'请选择' + info.name"
                            v-model="info.arr"
                            :options="backSourceAddress"
                            :props="props"
                            @change="handleOriginIPArr(index, info.arr)"
                            filterable
                            clearable></el-cascader>
                          
                          <div style="margin-top:10px;">
                            <el-input type="textarea" size="small" :autosize="{ minRows: 3 }" :disabled="info.disabled" :placeholder="info.disabled ? '无需输入' : '主备回源地址不得重复\n主备回源地址必须为域名,不得为IP\n回源地址一行一个'" v-model="info.value" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')"></el-input>
                          </div>
                        </template>

                        <el-input v-else-if="info.id == 'originIP_spare'" :disabled="info.disabled" :placeholder="info.disabled ? '无需输入' : '主备回源地址不得重复\n主备回源地址必须为域名,不得为IP\n回源地址一行一个'" v-model="info.value"
                          type="textarea" :autosize="{ minRows: 3 }" size="small" oninput="value=value.replace(/[^a-za-z0-9,.\n\s\*-]/ig,'')">
                        </el-input>

                        <el-select v-else-if="info.id == 'originProtocol'" :disabled="info.disabled" v-model="info.value" size="small" class="select-width"
                          :placeholder="info.disabled ? '无需选择' : '请选择' + info.name" @change="handleOriginPort(index, info.value)">
                          <el-option v-for="item in originProtocolOptions" :key="item.value" :label="item.label"
                            :value="item.value">
                          </el-option>
                        </el-select>

                        <el-input v-else-if="info.id == 'originPort'" :placeholder="info.disabled ? '无需输入' : '请输入' + info.name"
                          v-model="info.value" suffix-icon="el-icon-edit" size="small" :disabled="info.disabled"
                          oninput="value=value.replace(/[^\0-9,.]/ig,'')">
                        </el-input>

                        <el-select v-else-if="info.id == 'certType'" v-model="info.value" size="small" class="select-width"
                          :placeholder="'请选择' + info.name" :disabled="info.disabled">
                          <el-option v-for="item in certificateTypeOptions" :key="item.value" :label="item.label"
                            :value="item.value">
                          </el-option>
                        </el-select>

                        <el-switch v-else-if="info.id == 'needCert'" v-model="info.value" active-text="是" inactive-text="否" @change="handleSwitch(index, info.value)"></el-switch>

                        <el-select v-else-if="info.id == 'httpToHttps'" v-model="info.value" size="small" class="select-width" :placeholder="'请选择是否' + info.name" :disabled="info.disabled">
                          <el-option label="是" value="是"></el-option>
                          <el-option label="否" value="否"></el-option>
                        </el-select>

                        <el-select v-else-if="info.id == 'connectWAF'" v-model="info.value" size="small" class="select-width" :placeholder="'请选择' + info.name">
                          <el-option label="是" value="是"></el-option>
                          <el-option label="否" value="否"></el-option>
                        </el-select>

                        <el-input v-else-if="info.id == 'remark'" type="textarea" :autosize="{ minRows: 2 }" placeholder="请请输入备注" v-model="info.value"></el-input>

                      </td>
                    </tr>
                  </template>
                  <el-tooltip effect="dark" content="删除此项" placement="top">
                    <div v-if="index > 0" class="delete-icon" @click="handleDeleItem(index)">
                      <i class="el-icon-circle-close"></i>
                    </div>
                  </el-tooltip>

                </tbody>
              </table>

            <!-- </div> -->
          </div>
        </el-col>
      </el-row>
      </div>

  </div>
</template>

<script>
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
      total: null,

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

      domainAttributionOptions: [
        // {
        //   value: 'BW',
        //   label: 'BW'
        // }, {
        //   value: 'Y0',
        //   label: 'Y0'
        // }, {
        //   value: 'Y1',
        //   label: 'Y1'
        {
          value: 'KST',
          label: 'KST'
        }, {
          value: 'BFW',
          label: 'BFW'
        // }, {
          // value: 'CW',
          // label: 'CW'
        }, {
          value: 'ZF',
          label: 'ZF'
        }, {
          value: '公共',
          label: '公共'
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

      CDNFactoryOptions: [],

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

      props: { multiple: true },
      
      incapsulaOptions: [
        {
          porject: 'CW',
          label: 'CHINA04 (1425726)',
          value: 'CHINA04 (1425726)'
        },
        {
          porject: 'BW-OUB',
          label: 'CHINA05 (1425727)',
          value: 'CHINA05 (1425727)'
        },
        {
          porject: 'BW-HUANQ',
          label: 'CHINA06 (1425728)',
          value: 'CHINA06 (1425728)'
        },
        {
          porject: 'BW-HUOH',
          label: 'CHINA07 (1425729)',
          value: 'CHINA07 (1425729)'
        },
        {
          porject: 'BW-AOA',
          label: 'CHINA08 (1425730)',
          value: 'CHINA08 (1425730)'
        },
        {
          porject: 'BW-KOK',
          label: 'CHINA09 (1425731)',
          value: 'CHINA09 (1425731)'
        },
        {
          porject: 'BW-YIB、BWGongYong',
          label: 'CHINA10 (1425736)',
          value: 'CHINA10 (1425736)'
        },
        {
          porject: 'CW',
          label: 'CHINA12 (1458106)',
          value: 'CHINA12 (1458106)'
        },
        {
          porject: 'CW',
          label: 'CHINA13 (1458107)',
          value: 'CHINA13 (1458107)'
        },
        {
          porject: 'CW',
          label: 'CHINA14 (1458108)',
          value: 'CHINA14 (1458108)'
        },
        {
          porject: 'BW-KOK',
          label: 'CHINA17 (1458112)',
          value: 'CHINA17 (1458112)'
        },
        {
          porject: 'BW-KOK',
          label: 'CHINA18 (1458113)',
          value: 'CHINA18 (1458113)'
        },
        {
          porject: 'BW-KOK',
          label: 'CHINA19 (1458114)',
          value: 'CHINA19 (1458114)'
        },
        {
          porject: 'BW-FENGH&QIUS',
          label: 'CHINA20 (1458115)',
          value: 'CHINA20 (1458115)'
        },
        {
          porject: 'BW-KOK',
          label: 'CHINA23 (1506775)',
          value: 'CHINA23 (1506775)'
        },
        {
          porject: 'BW-KOK',
          label: 'CHINA24 (1506776)',
          value: 'CHINA24 (1506776)'
        },
        {
          porject: 'BW-OUB',
          label: 'CHINA25 (1506777)',
          value: 'CHINA25 (1506777)'
        },
        {
          porject: 'Y5',
          label: 'CHINA30 (1817822)',
          value: 'CHINA30 (1817822)'
        },
        {
          porject: 'B端-ZR',
          label: 'CHINA31 (1818180)',
          value: 'CHINA31 (1818180)'
        },
        {
          porject: 'B端-CP、DJ',
          label: 'CHINA32 (1818181)',
          value: 'CHINA32 (1818181)'
        },
        {
          porject: 'B端-TY',
          label: 'CHINA33 (1818182)',
          value: 'CHINA33 (1818182)'
        },
        {
          porject: 'B端-QP',
          label: 'CHINA34 (1818183)',
          value: 'CHINA34 (1818183)'
        },
        {
          porject: 'B端-DY',
          label: 'CHINA35 (1818184)',
          value: 'CHINA35 (1818184)'
        },
        {
          porject: 'BFW-DOUQIU',
          label: 'CHINA36',
          value: 'CHINA36'
        },
        {
          porject: 'KST-7站域名-kok',
          label: 'CHINA37',
          value: 'CHINA37'
        },
        {
          porject: 'KST-7站域名-aoa',
          label: 'CHINA38',
          value: 'CHINA38'
        },
        {
          porject: 'KST-7站域名-huanqin',
          label: 'CHINA39',
          value: 'CHINA39'
        },
        {
          porject: 'KST-7站域名-huohu',
          label: 'CHINA40',
          value: 'CHINA40'
        },
        {
          porject: 'KST-7站域名-oubao',
          label: 'CHINA41',
          value: 'CHINA41'
        },
        {
          porject: 'KST-7站域名-fenghuang',
          label: 'CHINA42',
          value: 'CHINA42'
        },
        {
          porject: 'KST-7站域名-yibo',
          label: 'CHINA43',
          value: 'CHINA43'
        },
        {
          porject: 'Y5-5214',
          label: 'CHINA44',
          value: 'CHINA44'
        },
        {
          porject: 'Y5-5222',
          label: 'CHINA45',
          value: 'CHINA45'
        },
        {
          porject: 'Y5-5215',
          label: 'CHINA46',
          value: 'CHINA46'
        },
        {
          porject: 'Y5-5230',
          label: 'CHINA47',
          value: 'CHINA47'
        },
        {
          porject: 'Y5-5231',
          label: 'CHINA48',
          value: 'CHINA48'
        },
        {
          porject: 'Y5-5207',
          label: 'CHINA49',
          value: 'CHINA49'
        },
        {
          porject: 'Y5-232',
          label: 'CHINA50',
          value: 'CHINA50'
        },
        {
          porject: 'Y5-5201',
          label: 'CHINA51',
          value: 'CHINA51'
        },
        {
          porject: 'Y5-5206',
          label: 'CHINA52',
          value: 'CHINA52'
        },
        {
          porject: 'Y5-5203',
          label: 'CHINA53',
          value: 'CHINA53'
        },
        {
          porject: 'Y5-5235',
          label: 'CHINA54',
          value: 'CHINA54'
        },
        {
          porject: 'Y5-5234',
          label: 'CHINA55',
          value: 'CHINA55'
        },
        {
          porject: '',
          label: 'CHINA56',
          value: 'CHINA56'
        },
        {
          porject: '',
          label: 'CHINA57',
          value: 'CHINA57'
        },
        {
          porject: '',
          label: 'CHINA58',
          value: 'CHINA58'
        },
        {
          porject: '',
          label: 'CHINA59',
          value: 'CHINA59'
        },
        {
          porject: '',
          label: 'CHINA60',
          value: 'CHINA60'
        },
        {
          porject: '',
          label: 'CHINA61',
          value: 'CHINA61'
        },
        {
          porject: '',
          label: 'CHINA62',
          value: 'CHINA62'
        },
        {
          porject: '',
          label: 'CHINA63',
          value: 'CHINA63'
        },
        {
          porject: '',
          label: 'CHINA64',
          value: 'CHINA64'
        },
        {
          porject: '',
          label: 'CHINA65',
          value: 'CHINA65'
        },
        {
          porject: '',
          label: 'CHINA66',
          value: 'CHINA66'
        },
        {
          porject: '',
          label: 'CHINA67',
          value: 'CHINA67'
        },
        {
          porject: '',
          label: 'CHINA68',
          value: 'CHINA68'
        },
        {
          porject: '',
          label: 'CHINA69',
          value: 'CHINA69'
        },
        {
          porject: '',
          label: 'CHINA70',
          value: 'CHINA70'
        },
        {
          porject: '',
          label: 'CHINA71',
          value: 'CHINA71'
        },
      ],

      title: '',
      disabled: false,
      
      domainTagOptions: [],
      belongAccountOptions: [],
      confProjects: {}, // 配置的项目列表 2023-07-08

      tempForm: {
        confProject: '', // 对应配置应用选项 2023-07-08
        confJenkinsId: '', // 
        confGitId: '', // 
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
        // project: { id: 'project', name: '审批组', value: '' },
        projectName: { id: 'projectName', name: '项目', value: '' },
        env: { id: 'env', name: '环境', value: '' },
        app: { id: 'app', name: '应用', value: '' },
        branch: { id: 'branch', name: '分支', value: '' },
        gitPath: { id: 'gitPath', name: 'git路径', value: '' },
        jenkinsParams: {id: 'jenkinsParams', name: 'jenkins参数', value: ''},
        CDNFactory: { id: 'CDNFactory', name: '是否接入CDN', value: '' },
        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' },
        upload: { id: 'upload', name: '附件上传', value: '' },
        domainList: { id: 'domainList', name: '域名配置', value: '', children: [] },
      },
      domain_group: [
        [ // FIXME:
          { id: 'domainType', name: '域名类型', value: '', tag: true },
          { id: 'safeArea', name: '加白区域', value: '', ip_list: [], disabled: true, tag: false },
          { id: 'domainTagBelong', name: '域名项目', value: '', label: '', tag: true },
          { id: 'domainUse', name: '域名标签', value: '', label: '', group: [], tag: true },
          { id: 'CDSelect', name: '是否跨域', value: '不跨域' }, // 2022-02-10
          { id: 'WSSelect', name: '是否开启WebSocket', value: '不开启WebSocket' }, // 2022-02-10
          { id: 'CDNSelect', name: '是否接入CDN', value: '接入CDN' },
          { id: 'CDNFactory', name: 'CDN厂商', value: '', arr: [], arrIds: [], disabled: false, tag: true, hasCFGrey: '', siteArr: [], hasCFCdnetwork: '', contractItemArr: [], },
          { id: 'subAccount', name: '子账号', value: '', arr: [], disabled: true, tag: false},
          { id: 'domainKey', name: '域名列表', value: '', disabled: false, tag: true},
          { id: 'originIP', name: '回源地址(主)', value: '', arr:[], tag: true},
          { id: 'originIP_spare', name: '回源地址(备)', value: '', tag: true  },
          { id: 'originProtocol', name: '回源协议', value: '协议跟随', tag: true },
          { id: 'originPort', name: '回源端口', value: '', disabled: true, tag: false },
          { id: 'needCert', name: '需要证书', value: true },
          { id: 'certType', name: '证书类别', value: '泛域名', disabled: false, tag: true },
          { id: 'httpToHttps', name: '开启强制https', value: '是', disabled: false, tag: true },
          { id: 'connectWAF', name: '是否接入/移除 WAF', value: '是', tag: true },
          { id: 'remark', name: '备注', value: '' },
          { id: 'vendor_id', name: '----CDN厂商ID', value: '', arr: [], noShow: true }, // add 2023-05-23
          { id: 'site', name: '站点', value: ''}, // add 2023-08-08
          { id: 'contract-item', name: '合同号', value: ''}, // add 2023-08-08
        ]
      ],
      result: null,
      domainPage: null,
      backSourceAddress: [],
      safeAreaOptions: [],
      ind5Add: 2, // group中ind5，向后位置，增加运算索引位置 2022-02-10
    }
  },
  computed: {},
  watch: {},
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };

    /** 获取归属账号列表 */
    this.getDomainProject(); // add 2021-11-09
    this.getCDN();
    this.getDomainTagOptions();
    this.getBackSourceAddress();
    this.getConfProjects(); // add 2023-07-10

    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
  }, // created

  mounted () {
    this.$alert('<strong>代理域名处理周期为一周，请<font color="#DA1D21">提前至少一周</font>申请</strong>', '注意', {
      dangerouslyUseHTMLString: true
    });
    this.initConfData();
  }, // mounted

  methods: {
    /**
     * 得到配置相关数据
     * 2022-07-15
     */
    initConfData() {
      this.$getConfCode('domainOnlineProcess', this, 'domainAttributionOptions');
    }, // initConfData
    
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
            if (that.form[key].children && item.children) {
              that.domain_group = item.children;
            }
          }
        }
      });
    },
    /**
     * 得到配置的项目列表
     * 2023-07-08
     */
    getConfProjects() {
      // console.log(` ymzdgmpzForm getConfProjects ... `);
      let that = this;
      let url = that.baseURL + '/gitlabConfig/pageList?limit=1000&page=1';
      that.$get(url).then((res) => {
        console.log(` bak getConfProjects [${url}] ... `, res);
        let confProjects = {};
        if (res.code === 0) {
          if (res.object && res.object.content && res.object.content.forEach) {
            res.object.content.forEach((d)=>{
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
    chagneConfProject () {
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
      console.log(` chagneConfProject ... `, confProj);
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
        console.log(` bak getProjectInfo [${url}] ... `, res);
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
              cJParams = [ cJParams ]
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
                  dpVal = dpVal.replace(/\s*/g, "");
                  while (dpVal.startsWith('"') || dpVal.startsWith("'")) {
                    dpVal = dpVal.substring(1);
                  }
                  while (dpVal.endsWith('"') || dpVal.endsWith("'")) {
                    dpVal = dpVal.substring(0, dpVal.length - 1);
                  }
                  let Checkbox = dpVal.split(',');
                  // let Checkbox = e.defaultParameterValue.value.replace(/\s*/g, "").split(',')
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

    /**
     */
    loadGitPath(node, resolve) {
      // console.log(`  loadgitPath  ... `, node, resolve);
      if (node.level === 0) {
        // 第一层数据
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
    }, // 

    getProjectGitLevelPath(lvl) {
      // console.log(` getProjectGitLevelPath [${lvl}] ... `);
      let id = this.tempForm.confGitId;
      let directory = '';
      if (lvl) {
        // 这里认为路径长度一定是够用的
        for (let i = 0; i < lvl; i++) {
          directory += (directory ? '/' : '') + this.tempForm.gitPaths[i];
        }
      }
      this.getProjectGitPath(id, directory);
      this.tempForm.pathLvl = lvl;
    }, // getgetProjectGitLevelPath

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

    }, // 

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
     * 动态获取审核组选项信息
     * add 2021-11-09
     */
    getDomainProject () {
      let that = this;
      let url = that.baseURL + that.site.basicConfigCode + '?code=domainProject';
      that.$get(url).then((res) => {
        // console.log('getDomainProject ... ', res);
        if (res && res.code === 0 && res.object && res.object.length) {
          let dp = [];
          res.object.forEach((item)=>{
            if (item && item.baseName) {
              dp.push({
                value: item.baseName + '',
                label: item.baseName + '',
              });
            }
          });
          if (dp.length) {
            that.domainAttributionOptions = dp;
          }
        }
      })
    }, // getDomainProject

    /** 获取CDN */
    getCDN() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        // url: '/v2/cdn_vendors/?all=1',
        url: '/v2/cdn_vendor_accounts/?all=1',
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        // console.log(` getCDN /v2/cdn_vendor_accounts/?all=1 bak ... `, res_obj);
        let cdnfs = [];
        if (res_obj.data && res_obj.data.forEach) {
          res_obj.data.forEach((d)=>{
            if (['incapsula', '云盾', 'grey', 'greypanel', '灰域', 'cdnetwork', 'cdnetworks'].indexOf(d.vendor.toLowerCase()) !== -1) {
              d.showVendor = `${d.vendor} (${d.account})`
              cdnfs.push(d);
            }
          });
        }
        that.CDNFactoryOptions = cdnfs;
        console.log(` getCDN /v2/cdn_vendor_accounts/?all=1 bak ... `, res_obj, that.CDNFactoryOptions);
      })
    },
    // FIXME:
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
    // FIXME:
    getCDNContractItem(info, id) {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/cdn_vendor_accounts/' + id,
      }).then((res) => {
        let resObj = JSON.parse(res.object);
        console.log(` bak getCDNContractItem ...`, resObj);
        if (resObj.code === 0 && resObj.data) {
          info.contractItemArr = resObj.data;
        }
      })
    }, // getCDNSite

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

    /** 获取加白区域 */
    getsafeAreaList() {
      let that = this;
      // that.$get(that.baseURL + that.site.safeAreaList, {
      that.$get(that.baseURL + that.site.basicConfigCode, {
        // code: 'domainOnlineProcess'
        code: 'domainAddWhiteArea', // 2022-05-17 with halland
      }).then((res) => {
        if(res&&res.code==0){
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
    },

    /** 储存加白区域IP */
    handleIPlist(index, value) {
      let that = this;
      that.safeAreaOptions.forEach(elem => {
        if (elem.label == value) {
          that.domain_group[index][1].ip_list = elem.children;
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

    /** 根据域名项目获取域名标签 */
    handleChangeDomainTag(index, id) {
      let that = this;
      that.domain_group[index][3].group = [];
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/tags?project_id=' + (id ? id : '') + '&limit=1000',
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.domain_group[index][3].group = res_obj.data;
      })
    },

    /** 域名类型控制域名列表是否可以输入 */
    handleChangeDomain(index, value) {
      let that = this;
      if (value == '后台域名') {
        that.getsafeAreaList();
        that.domain_group[index][1].tag = true;
        that.domain_group[index][1].disabled = false;

        that.domain_group[index][7+this.ind5Add].tag = true;
        that.domain_group[index][7+this.ind5Add].disabled = false;
      } else if (value == '备案域名') {
        that.domain_group[index][7+this.ind5Add].value = '';
        that.domain_group[index][7+this.ind5Add].tag = false;
        that.domain_group[index][7+this.ind5Add].disabled = true;
      } else {
        that.domain_group[index][1].value = '';
        that.domain_group[index][1].ip_list = [];
        that.domain_group[index][1].tag = false;
        that.domain_group[index][1].disabled = true;
      }
    },

    /** 是否接入CDN */
    handleCDNSwitch(index, value) {
      let that = this;
      if (value == '接入CDN') {
        that.domain_group[index][5+this.ind5Add].tag = true;
        that.domain_group[index][5+this.ind5Add].disabled = false;

        that.domain_group[index][8+this.ind5Add].tag = true;
        that.domain_group[index][8+this.ind5Add].disabled = false;

        that.domain_group[index][9+this.ind5Add].tag = true;
        that.domain_group[index][9+this.ind5Add].disabled = false;

        that.domain_group[index][10+this.ind5Add].tag = true;
        that.domain_group[index][10+this.ind5Add].value = '';
        that.domain_group[index][10+this.ind5Add].disabled = false;

        that.domain_group[index][11+this.ind5Add].tag = true;
        that.domain_group[index][11+this.ind5Add].disabled = false;

      } else {
        that.domain_group[index][5+this.ind5Add].arr = [];
        that.domain_group[index][5+this.ind5Add].value = '';
        that.domain_group[index][5+this.ind5Add].tag = false;
        that.domain_group[index][5+this.ind5Add].disabled = true;

        that.domain_group[index][6+this.ind5Add].arr = [];
        that.domain_group[index][6+this.ind5Add].value = '';
        that.domain_group[index][6+this.ind5Add].tag = false;
        that.domain_group[index][6+this.ind5Add].disabled = true;

        that.domain_group[index][8+this.ind5Add].arr = [];
        that.domain_group[index][8+this.ind5Add].value = '';
        that.domain_group[index][8+this.ind5Add].tag = false;
        that.domain_group[index][8+this.ind5Add].disabled = true;

        that.domain_group[index][9+this.ind5Add].value = '';
        that.domain_group[index][9+this.ind5Add].tag = false;
        that.domain_group[index][9+this.ind5Add].disabled = true;

        that.domain_group[index][10+this.ind5Add].value = '';
        that.domain_group[index][10+this.ind5Add].tag = false;
        that.domain_group[index][10+this.ind5Add].disabled = true;

        that.domain_group[index][11+this.ind5Add].value = '';
        that.domain_group[index][11+this.ind5Add].tag = false;
        that.domain_group[index][11+this.ind5Add].disabled = true;
      }
    },

    /** 接入CDN
     * change 2023-05-23
     */
    handleCDNFactoryChange(index, data) {
      let that = this;
      // that.domain_group[index][5+this.ind5Add].value = value.join('、');
      let ids = data.arrIds;
      let names = [];
      let has = false;
      // FIXME: 
      let hasCFGrey = '';
      let hasCFCdnetwork = '';
      this.CDNFactoryOptions.forEach((d)=>{ // 这里应该优化效率，暂时懒了 2023-07-26
        if (ids.indexOf(d.id) !== -1) {
          // 存在选项
          names.push(d.vendor);
          if (['incapsula'].indexOf(d.vendor.toLowerCase()) !== -1) {
            // 与上面逻辑有重复，容错类处理 2023-07-22
            has = true;
          }
          if (d.vendor.toLowerCase().startsWith('grey') || d.vendor.toLowerCase().startsWith('灰域')) {
            hasCFGrey = d.id;
          }
          if (d.vendor.toLowerCase().startsWith('cdnetwork')) {
            hasCFCdnetwork = d.id;
          }
        }
      });
      that.domain_group[index][5+this.ind5Add].arr = names;
      that.domain_group[index][5+this.ind5Add].hasCFGrey = hasCFGrey; // add 2023-08-08
      that.domain_group[index][5+this.ind5Add].siteArr = []; // add 2023-08-09
      that.domain_group[index][5+this.ind5Add].hasCFCdnetwork = hasCFCdnetwork; // add 2023-08-08
      that.domain_group[index][5+this.ind5Add].contractItemArr = []; // add 2023-08-09
      that.domain_group[index][5+this.ind5Add].value = names.join('、');
      that.domain_group[index][17+this.ind5Add].arr = ids;
      that.domain_group[index][17+this.ind5Add].value = ids.join('、');
      if (hasCFGrey) {
        this.getCDNSite(data, hasCFGrey);
      }
      if (hasCFCdnetwork) {
        this.getCDNContractItem(data, hasCFCdnetwork);
      }
      // if (names.indexOf('incapsula') != -1) {
      if (has) {
        that.domain_group[index][6+this.ind5Add].tag = true;
        that.domain_group[index][6+this.ind5Add].disabled = false;
      } else {
        that.domain_group[index][6+this.ind5Add].value = '';
        that.domain_group[index][6+this.ind5Add].arr = [];
        that.domain_group[index][6+this.ind5Add].tag = false;
        that.domain_group[index][6+this.ind5Add].disabled = true;
      }
      // console.log(` handleCDNFactoryChange end [${that.domain_group[index][5+this.ind5Add].value}] :: [${that.domain_group[index][17+this.ind5Add].value}] ... `);
    },

    /** 选择子账号 */
    handleChangeSubAccount(index, value) {
      this.domain_group[index][6+this.ind5Add].value = value.join('\n');
    },

    /** 多选回源地址 */
    handleOriginIPArr(index, value) {
      let item_value = [];
      value.forEach(elem => {
        item_value.push(elem[2])
      });
      this.domain_group[index][8+this.ind5Add].value = item_value.join('\n');
    },

    /** 回源协议状态 */
    handleOriginPort(index, value) {
      if (value == '协议跟随') {
        this.domain_group[index][11+this.ind5Add].value = '';
        this.domain_group[index][11+this.ind5Add].tag = false;
        this.domain_group[index][11+this.ind5Add].disabled = true;
      } else {
        this.domain_group[index][11+this.ind5Add].tag = true;
        this.domain_group[index][11+this.ind5Add].disabled = false;
      }
    },

    /** 是否需要证书 */
    handleSwitch(index, value) {
      if (value) {
        this.domain_group[index][13+this.ind5Add].tag = true;
        this.domain_group[index][13+this.ind5Add].disabled = false;

        this.domain_group[index][14+this.ind5Add].tag = true;
        this.domain_group[index][14+this.ind5Add].disabled = false;
      } else {
        this.domain_group[index][13+this.ind5Add].value = '';
        this.domain_group[index][13+this.ind5Add].tag = false;
        this.domain_group[index][13+this.ind5Add].disabled = true;
        
        this.domain_group[index][14+this.ind5Add].value = '';
        this.domain_group[index][14+this.ind5Add].tag = false;
        this.domain_group[index][14+this.ind5Add].disabled = true;
      }
    },

    /** 添加配置 */
    handleAddDomainGroup() {
      let item = [ // FIXME:
        { id: 'domainType', name: '域名类型', value: '', tag: true },
          { id: 'safeArea', name: '加白区域', value: '', ip_list: [], disabled: true, tag: false },
          { id: 'domainTagBelong', name: '域名项目', value: '', label: '', tag: true },
          { id: 'domainUse', name: '域名标签', value: '', label: '', group: [], tag: true },
          { id: 'CDSelect', name: '是否跨域', value: '不跨域' }, // 2022-02-10
          { id: 'WSSelect', name: '是否开启WebSocket', value: '不开启WebSocket' }, // 2022-02-10
          { id: 'CDNSelect', name: '是否接入CDN', value: '接入CDN' },
          { id: 'CDNFactory', name: 'CDN厂商', value: '', arr: [], arrIds: [], disabled: false, tag: true, hasCFGrey: '', siteArr: [], hasCFCdnetwork: '', contractItemArr: [], },
          { id: 'subAccount', name: '子账号', value: '', arr: [], disabled: true, tag: false},
          { id: 'domainKey', name: '域名列表', value: '', disabled: false, tag: true},
          { id: 'originIP', name: '回源地址(主)', value: '', arr:[], tag: true},
          { id: 'originIP_spare', name: '回源地址(备)', value: '', tag: true },
          { id: 'originProtocol', name: '回源协议', value: '协议跟随', tag: true },
          { id: 'originPort', name: '回源端口', value: '', disabled: true, tag: false },

          { id: 'needCert', name: '需要证书', value: true },
          { id: 'certType', name: '证书类别', value: '泛域名', disabled: false, tag: true },
          { id: 'httpToHttps', name: '开启强制https', value: '是', disabled: false, tag: true },
          { id: 'connectWAF', name: '是否接入/移除 WAF', value: '是', tag: true },
          { id: 'remark', name: '备注', value: '' },
          { id: 'vendor_id', name: '----CDN厂商ID', value: '', arr: [], noShow: true }, // add 2023-05-23
          { id: 'site', name: '站点', value: ''}, // add 2023-08-08
          { id: 'contract-item', name: '合同号', value: ''}, // add 2023-08-08
      ]
      this.domain_group.push(item)
    },

    /**删除配置项 */
    handleDeleItem(index) {
      if (index != 0) {
        this.domain_group.splice(index, 1);
      }
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      that.form.domainList.children = that.domain_group;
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

    // IP 地址验证，可以输入多个，用英文逗号分隔
    multipleUPfiterIpAdress(str) {
      return {
        flag: /^(?:(?:^|,)(?:[0-9]|[1-9]\d|1\d{2}|2[0-4]\d|25[0-5])(?:\.(?:[0-9]|[1-9]\d|1\d{2}|2[0-4]\d|25[0-5])){3})+$/.test(
          str
        ),
        msg: 'IP格式不正确,且多个IP地址用英文逗号分隔'
      }
    },

    /** 发布 */
    release() {
      let that = this;
      if (!that.title) {
        that.$message.warning('请输入流程标题');
        return;
      }

      if (!that.form.projectName.value) {
        that.$message.warning('请选择项目');
        return;
      }

      let valve = true;
      that.domain_group.map(function (item, index) {

        if (!item[0].value) {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[0].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (item[0].value == '后台域名' && !item[1].value) {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[1].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (!item[2].value) {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[2].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (!item[3].value) {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[3].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (item[5+that.ind5Add].tag && item[5+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[5+that.ind5Add].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (item[6+that.ind5Add].tag && item[6+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[6+that.ind5Add].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }


        if (item[7+that.ind5Add].tag && item[7+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[7+that.ind5Add].name + '）未填写');
          }, 500);
          valve = false;
          return;
        }
        
        if (item[8+that.ind5Add].tag && item[8+that.ind5Add].value == '') {
          setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列（' + item[8+that.ind5Add].name + '）未选择');
            }, 500);
            valve = false;
            return;
        }
      
        // 回源地址主不能包含ip
        const item8 =  item[8+that.ind5Add].value.replace(/\n/g, ",").replace(/\s+/g, ",").split(',');
        let isIP = false
        item8.forEach(i => {
          const validRes = that.multipleUPfiterIpAdress(i)
          if (validRes.flag) {
            isIP = true
          }
        });

        if(isIP) {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[8+that.ind5Add].name + '）不能包含IP地址');
          }, 500);
          valve = false;
          return;
        }
        

        if (item[9+that.ind5Add].tag && item[9+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[9+that.ind5Add].name + '）未填写');
          }, 500);
          valve = false;
          return;
        }

        if (item[9+that.ind5Add].value) {
          item[9+that.ind5Add].value = item[9+that.ind5Add].value.trim();
          item[8+that.ind5Add].value = item[8+that.ind5Add].value.trim();
          let item9 =  item[9+that.ind5Add].value.replace(/\n/g, ",").replace(/\s+/g, ",").split(',');
          const item8 =  item[8+that.ind5Add].value.replace(/\n/g, ",").replace(/\s+/g, ",").split(',');
          item9 = item9.concat(item8)
          const data = item9.reduce((r,v)=>{
            r[0].has(v)?r[1][v]?r[1][v]++:r[1][v]=2:r[0].add(v); 
            return r;
          },[new Set,{}])[1]
          if(JSON.stringify(data) !== '{}') {
            setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列（' + item[9+that.ind5Add].name + '）不能和（' + item[8+that.ind5Add].name + '）有相同的项');
            }, 500);
            valve = false;
            return;
          }
          
        }

        // 回源地址备不能包含ip地址
        const item9 =  item[9+that.ind5Add].value.replace(/\n/g, ",").replace(/\s+/g, ",").split(',');
        let isIP9 = false
        item9.forEach(i => {
          const validRes = that.multipleUPfiterIpAdress(i)
          if (validRes.flag) {
            isIP9 = true
          }
        });

        if(isIP9) {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[9+that.ind5Add].name + '）不能包含IP地址');
          }, 500);
          valve = false;
          return;
        }

        if (item[10+that.ind5Add].tag && item[10+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[10+that.ind5Add].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (item[11+that.ind5Add].tag && item[11+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[11+that.ind5Add].name + '）未填写');
          }, 500);
          valve = false;
          return;
        }

        if (item[13+that.ind5Add].tag && item[13+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[13+that.ind5Add].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (item[14+that.ind5Add].tag && item[14+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[14+that.ind5Add].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

        if (item[15+that.ind5Add].tag && item[15+that.ind5Add].value == '') {
          setTimeout(() => {
            that.$message.warning('第' + (index + 1) + '列（' + item[15+that.ind5Add].name + '）未选择');
          }, 500);
          valve = false;
          return;
        }

      })

      if (!valve) return;

      // 明文显示域名项目
      that.domainTagOptions.forEach(elem => {
        that.domain_group.forEach(item => {
          item.forEach(obj => {
            if (obj.id == 'domainTagBelong') {
              if (obj.value == elem.id) {
                obj.label = elem.name;
              }
            }
          });
        });
      });

      // 明文显示域名标签
      that.domain_group.forEach(elem => {
        elem.forEach(item => {
          if (item.id == 'domainUse') {
            if (item.group) {
              item.group.forEach(obj => {
                if (item.value == obj.id) {
                  item.label = obj.name;
                }
              });
            }
          }
        });
      });

      // CDN厂商
      let CDN_Arr = [];
      that.domain_group.forEach(item => {
        item.forEach(obj => {
          if (obj.id == 'CDNSelect') {
            CDN_Arr.push(obj.value)
          }
        });
      });

      let flag = '不接入CDN';
      let result = CDN_Arr.every(item => item === flag);
      if (result) {
        that.form.CDNFactory.value = '不接入CDN';
      } else {
        that.form.CDNFactory.value = '接入CDN';
      }
      let domainGroups = JSON.parse(JSON.stringify(this.domain_group));
      for (let gInd = 0; gInd < domainGroups.length; gInd++) {
        let cdnIds = domainGroups[gInd][17 + this.ind5Add].arr;
        let cdnVals = [];
        for (let iInd = 0; iInd < cdnIds.length; iInd++) {
          let cId = cdnIds[iInd];
          for (let cfoInd = 0; cfoInd < this.CDNFactoryOptions.length; cfoInd++) {
            let cfo = this.CDNFactoryOptions[cfoInd];
            if (cfo.id + '' === cId + '') {
              cdnVals.push(cfo.vendor);
              break;
            }
          }
        }
        domainGroups[gInd][5 + this.ind5Add].arr = cdnVals;
        domainGroups[gInd][5 + this.ind5Add].value = cdnVals.join('、');
        delete domainGroups[gInd][5 + this.ind5Add].arrIds;
        delete domainGroups[gInd][5 + this.ind5Add].hasCFGrey; // add 2023-08-08
        delete domainGroups[gInd][5 + this.ind5Add].hasCFCdnetwork; // add 2023-08-08
        delete domainGroups[gInd][5 + this.ind5Add].siteArr; // add 2023-08-09
        delete domainGroups[gInd][5 + this.ind5Add].contractItemArr; // add 2023-08-09
      }
      that.form.domainList.children = domainGroups;
      that.handleRelease()
    },

    /**
     * 2023-07-09
     */
    handleCheckAll(itemOP, choices) {
      if (this.tempForm.allCheck[itemOP] == true) {
        this.tempForm.jenkinsFData[itemOP] = choices;
        // this.$set(this.tempForm.jenkinsFData, itemOP, choices)
      } else {
        this.tempForm.jenkinsFData[itemOP] = [];
        // this.$set(this.tempForm.jenkinsFData, itemOP, [])
      }
    },
    /**
     * 项目选择控制
     * 2023-07-09
     */
    selectJobNodes(name, vals) {
      let click = false;
      this.tempForm.confJenkins.forEach((itemOP)=>{
        if (name === itemOP.name) {
          click = (vals.length === itemOP.choices.length);
          // console.log(` selectJobNodes [${vals.length}][${itemOP.choices.length}] `);
          return true;
        }
      });
      let tar = {};
      tar[name] = click;
      this.tempForm.allCheck[name] = click;
      // this.$set(this, 'check', tar);
    }, // selectJobNodes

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
        // remark: this.tempForm.remark,
        paramMap: param,
      };
      return params;
    }, // jobToParam

    /** 发布 */
    handleRelease() {
      let that = this;

      // 组合应用jenkins信息
      const jenkinsParams = this.jobToParam();
      let contValue = [{ status: "申请详情" }];
      for (let ind in that.form) {
        let valObj = that.form[ind];
        if (valObj.id === 'jenkinsParams') {
          // 2023-07-10
          valObj.value = JSON.stringify(jenkinsParams);
        }
        contValue.push(valObj);
      }

      that.disabled = true;
      // console.log(` handleRelease contValue ... `, JSON.stringify(contValue));
      // return;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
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
.td-width {
  width: 120px;
}
</style>