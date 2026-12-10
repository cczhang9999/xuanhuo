<template>
  <div class="drawer-body">
    <!-- DPZR应用发布流程 -->
    <div class="button-header">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release()">发 布</el-button>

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
            <table class="table">
              <tbody>

                <tr>
                  <td class="td td-width"><span class="tag">*</span>流程标题</td>
                  <td colspan="3">
                    <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                    </el-input>
                  </td>
                </tr>

                <!-- add 2022-02-07 del 2022-04-26 -->
                <!-- <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.publish_version.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.publish_version.value" @change="handleChangePublishVersion">
                      <el-radio label="0">老系统</el-radio>
                      <el-radio label="1">新系统（默认）</el-radio>
                    </el-radio-group>
                  </td>
                </tr> -->

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.projectName.name}}</td>
                  <td colspan="3">
                    <!-- <div style="margin-bottom:8px;">
                      <el-alert title="发布K站务必要发布G站，目前暂不支持同时勾选K站和G站，需要分开勾选" type="warning" show-icon :closable="false">
                      </el-alert>
                    </div> -->
                    <!-- <el-checkbox-group v-model="form.projectName.Arr" @change="handleCycleChange" :disabled="temp.jobsBaking"> -->
                    <el-checkbox-group v-model="form.projectName.Arr" :disabled="true">
                      <el-checkbox v-for="item in project_list" :label="item.baseName" :key="item.baseName">{{item.baseName}}
                      </el-checkbox>
                    </el-checkbox-group>
                  </td>
                </tr>

                <tr v-if="temp.needRes"><!-- add 2022-01-02 -->
                  <td class="td td-width"><span class="tag">*</span>不选{{temp.needRes}}理由</td>
                  <td colspan="3">
                    <div style="margin-bottom:8px;">
                      <el-alert :title="temp.title" type="warning" show-icon :closable="false">
                      </el-alert>
                    </div>
                    <el-input :placeholder="'请输入不选择'+temp.needRes+'的理由'" v-model="temp.noSelRes" size="small" suffix-icon="el-icon-edit">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.environment.value" @change="handleChangeEnvronment" :disabled="temp.jobsBaking">
                      <el-radio label="生产环境">生产环境</el-radio>
                      <el-radio label="预发环境">预发环境</el-radio>
                      <!-- <el-radio label="压测环境">压测环境</el-radio> -->
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.releaseType.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.releaseType.value">
                      <el-radio label="常规发布">常规发布</el-radio>
                      <el-radio label="紧急发布">紧急发布</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.category.value" @change="handleChangeCtegory" :disabled="temp.jobsBaking">
                      <el-radio label="后端组">后端组</el-radio>
                      <el-radio label="前端组">前端组</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.releaseTime.name}}</td>
                  <td colspan="3">
                    <el-date-picker type="datetime" class="select-width" v-model="form.releaseTime.value"
                      :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.releaseTime.name"
                      align="right" :clearable="false" :editable="false" @change="handleDate(form.releaseTime.value)">
                    </el-date-picker>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.ifUploadJT.name}}</td>
                  <td>
                    <el-tooltip effect="dark" placement="top">
                      <div slot="content">上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断</div>
                      <el-switch v-model="form.ifUploadJT.value" active-text="是" inactive-text="否">
                      </el-switch>
                    </el-tooltip>
                  </td>

                  <td class="td td-width"><span class="tag">*</span>{{form.sqlUpdate.name}}</td>
                  <td>
                    <el-switch v-model="form.sqlUpdate.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">
                    <span class="tag">*</span>{{form.application.name}}
                    <el-tooltip effect="dark" placement="right">
                      <div slot="content">选择一个应用，设置其发布优先级后，可再次选择其他应用，并可重复以上操作。</div>
                      <i class="el-icon-question"></i>
                    </el-tooltip>
                  </td>
                  <td colspan="3">
                    <div style="margin-bottom:8px;">
                      <el-alert title="请仔细确认您选择的应用，不需要发布的应用，请点击右侧的红X删除。" type="warning" show-icon :closable="false">
                      </el-alert>
                    </div>
                    <el-select v-model="job_id" size="small" class="select-width"
                      :placeholder="form.application.job_status ? '请选择项目' : (temp.jobsBaking ? '获取应用列表中...' : '可重复选择')" filterable :disabled="form.application.job_status || temp.jobsBaking" @change="handleChangeAccountName">
                      <el-option v-for="item in form.application.account_data" :key="item.job_id" :label="item.name"
                        :value="item.job_id">
                        <span style="float: left">{{item.name}}</span>
                        <span style="float: right; color: #8492a6;">{{item.project_name}}</span>
                      </el-option>
                    </el-select>
                  </td>
                </tr>
              </tbody>

            </table>
          </div>

          <div class="table-main-item">
            <template v-for="(elem, index) in group">
              <div v-if="elem.length > 0" class="table-box" :key="index">
                <table class="table tr-bg relative table-item" v-for="(item, i) in group[index]" :key="item.job_id">
                  <tbody>
                    <tr class="tr">
                      <td class="td">
                        <el-tag type="primary" effect="dark">{{group[index][i].project_name}}</el-tag>
                        <span style="margin-left:10px;">应用</span>
                      </td>
                      <td colspan="3">
                        <span class="job-name">{{group[index][i].name}}</span>
                        <span class="tag-group">
                          <el-tag type="primary" effect="dark">发布批次-{{index + 1}}</el-tag>
                        </span>
                      </td>
                    </tr>

                    <tr class="tr" v-if="group[index][i].parameters.hasOwnProperty('file_path')">
                      <td class="td"><span class="tag">*</span>更新文件</td>
                      <td colspan="3">
                        <!-- <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder='应用文件下载路径（file_path）' v-model="group[index][i].parameters.file_path" size="small"></el-input> -->
                        <el-input placeholder='应用文件下载路径（file_path）必填！' v-model.trim="group[index][i].parameters.file_path"
                          size="small"></el-input>
                      </td>
                    </tr>

                    <!-- add 流程系统应用发布增加回滚模块 2021-12-13 -->
                    <tr class="tr" v-if="group[index][i].parameters.hasOwnProperty('canRollback')">
                      <td class="td">回滚设置</td>
                      <td>
                        <div v-if="appMsg[group[index][i].job_id + '']" style="margin-bottom:8px;">
                          <el-alert :title="appMsg[group[index][i].job_id + '']" type="warning" show-icon :closable="false">
                          </el-alert>
                        </div>
                        <el-radio-group v-model="group[index][i].parameters.canRollback" style="width: 100%;" size="small">
                          <el-radio style="margin-top:7px;" label="支持" value="yes"></el-radio>
                          <div style="display:inline-block;float:right;width:calc(100% - 100px);">
                            <el-input v-model.trim="group[index][i].parameters.rollback_ver" placeholder='等待获取版本号' style="display:inline-block;width:calc(100% - 148px);" size="small" :disabled="group[index][i].parameters.canRollback !== '支持'"></el-input>
                            <el-button style="display:inline-block;float:right;" type="primary" size="small" :disabled="group[index][i].parameters.loadVer" @click="handleRollbackVer(index, i, group[index][i])">{{group[index][i].parameters.loadVer ? '正在' : ''}}{{group[index][i].parameters.rollback_ver ? '重新获取版本号' : '获取版本号'}}</el-button>
                          </div>
                          <div style="height:1px;clear:both;"></div>
                          <el-radio label="不支持" value="no"></el-radio>
                        </el-radio-group>
                      </td>
                    </tr>

                  <tr class="tr"><!-- add 2022-01-07  -->
                    <td class="td">
                      <span class="tag">*</span>commitid
                    </td>
                    <td colspan="3">
                      <el-input placeholder='请输入commitid' v-model.trim="group[index][i].parameters.commitid" size="small"></el-input>
                    </td>
                  </tr>

                    <tr class="tr" v-if="group[index][i].parameters.hasOwnProperty('check_commit')">
                      <td class="td">是否关闭检测</td>
                      <td>
                        <el-select v-model="group[index][i].parameters.check_commit" size="small">
                          <el-option label="是" value="yes"></el-option>
                          <el-option label="否" value="no"></el-option>
                        </el-select>
                        <span style="margin-left:10px;">是否关闭检测：预发更新记录</span>
                      </td>
                    </tr>

                    <tr class="tr" v-if="group[index][i].parameters.hasOwnProperty('isssr')">
                      <td class="td">是否部署(ssr)</td>
                      <td>
                        <el-select v-model="group[index][i].parameters.isssr" size="small">
                          <el-option label="是" value="yes"></el-option>
                          <el-option label="否" value="no"></el-option>
                        </el-select>
                      </td>
                    </tr>

                    <el-tooltip effect="dark" content="删除此项" placement="top">
                      <div class="delete-icon" @click="handleDeleItem(index, i)">
                        <i class="el-icon-circle-close"></i>
                      </div>
                    </el-tooltip>
                  </tbody>
                </table>
              </div>
            </template>
          </div>

        </el-col>

        <el-col :span="12">

          <!-- <div class="table-main-right margin-bottom">
            <table class="table">
              <tbody>
                <tr class="tr">
                  <td class="td td-width">{{form.rollbackCommitId.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.rollbackCommitId.name" v-model="form.rollbackCommitId.value">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.rollbackStep.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackStep.name"
                      v-model="form.rollbackStep.value">
                    </el-input>
                  </td>
                </tr>
              </tbody>
            </table>
          </div> -->

          <div class="table-main-right">
            <table class="table">
              <tbody>

                <!-- <tr>
              <td class="td td-width">{{form.repository.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.repository.name"
                  v-model="form.repository.value">
                </el-input>
              </td>
            </tr> -->

                <tr>
                  <td class="td td-width">{{form.DBAModify.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.DBAModify.name"
                      v-model="form.DBAModify.value">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.updateContent.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateContent.name"
                      v-model="form.updateContent.value">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.updateReleaseRemark.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.updateReleaseRemark.name" v-model="form.updateReleaseRemark.value">
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{form.updateStep.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.updateStep.name"
                      v-model="form.updateStep.value">
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{form.affectScope.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.affectScope.name"
                      v-model="form.affectScope.value">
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

                <!-- <tr>
                  <td class="td">{{form.configUpdate.name}}</td>
                  <td colspan="3">
                    <el-switch v-model="form.configUpdate.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>
                </tr> -->

                <tr class="tr">
                  <!-- <td class="td">{{form.supportRollback.name}}</td>
                  <td>
                    <el-switch v-model="form.supportRollback.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td> -->
                  <td class="td">{{form.configUpdate.name}}</td>
                  <td>
                    <el-switch v-model="form.configUpdate.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>

                  <td class="td td-width">{{form.estimationRisk.name}}</td>
                  <td>
                    <el-switch v-model="form.estimationRisk.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.assignDBA.name}}</td>
                  <td>
                    <el-switch v-model="form.assignDBA.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>

                  <td class="td td-width">{{form.isFirstOnline.name}}</td>
                  <td>
                    <el-switch v-model="form.isFirstOnline.value" active-text="是" inactive-text="否">
                    </el-switch>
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
    </div>

    <el-dialog title="设置应用发布批次(顺序)" :visible.sync="dialogStatus" center width="35%">
      <div>

        <div class="plus-outline">
           <font class="font">请确认好发布批次顺序，发布会按照这个顺序，逐次发布</font>
          <el-button type="primary" size="small" icon="el-icon-circle-plus-outline" @click="handleAddGroup">增加更多批次
          </el-button>
        </div>

        <table class="table">
          <tbody>
            <tr class="tr">
              <td class="td td-width">
                应用名称
              </td>
              <td>{{job_name}}</td>
            </tr>
            <tr class="tr">
              <td class="td">
                发布批次
                <el-tooltip effect="dark" placement="right">
                  <div slot="content">
                    点击增加批次，增加列表中的发布批次单选项，从数字1开始递增。<br />
                    应用发布的顺序是：按照发布批次的数字从小到大依次执行。<br />
                    相同批次的应用，发布顺序为并发。
                  </div>
                  <i class="el-icon-question"></i>
                </el-tooltip>
              </td>
              <td>
                <div class="app-class-number">
                  <el-radio-group v-model="appClass">
                    <el-radio v-for="item in appOptions" :label="item.id" :key="item.id">{{item.name}}</el-radio>
                  </el-radio-group>
                </div>
              </td>
            </tr>
          </tbody>
        </table>

      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="info" size="small" icon="el-icon-close" @click="handleCloseChange">关 闭
        </el-button>
        <el-button type="primary" size="small" icon="el-icon-check" v-preventMultiClick @click="handleSeparateGroup">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 针对无需回滚 2021-12-07 -->
    <el-dialog title="不支持回滚二次确认" :visible.sync="rollback.dialog" center width="600px">
      <div>
        <font style="font-size: 20px;font-weight:700;color:#ff4d4f;">确认本次发布的应用不支持回滚。</font>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="info" size="small" icon="el-icon-close" @click="rollback.dialog = false;">取消</el-button>
        <el-button v-if="rollback.releaseWait > 0" type="primary" size="small" icon="el-icon-check" disabled>发布{{`(${rollback.releaseWait})`}}</el-button>
        <el-button v-else type="primary" size="small" icon="el-icon-check" @click="release(true)">发布</el-button>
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
      iTime: null,
      uploadText: '选取文件',
      uploadIcon: 'el-icon-paperclip',
      uploadLoading: false,

      appOptions: [
        {
          name: '发布批次-1',
          id: 0
        }
      ],
      appClass: 0,
      appMsg:{ // 用于app处理时候的问题显示 2022-01-09
      },

      title: '',
      disabled: false,
      // job_status: true,
      dialogStatus: false,
      job_id: '',
      job_name: '',
      account_env: 'PRD',
      project_list: [
        { // change 2024-05-06
          baseName: 'DPZR',
        },
      ],
      group: [[]],
      isfirst: false,
      form: {
        // 0 老发布系统，1 新发布系统 名字 ：publish_version

        publish_version: { // 发布系统版本：0，老发布系统；1、新发布系统；
          id: 'publish_version',
          name: '发布系统',
          value: '1',
        },

        projectName: { id: 'projectName', name: '项目', value: 'DPZR', Arr: ['DPZR'] },

        environment: { id: 'environment', name: '上线环境', value: '生产环境' },

        releaseType: { id: 'releaseType', name: '发布类型', value: '常规发布' },

        category: { id: 'category', name: '应用分类', value: '后端组' },

        releaseTime: { id: 'releaseTime', name: '上线时间', value: this.defaultTime() },

        ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },

        // standardPlatformName: { id: 'standardPlatformName', name: '涉及平台标准名称', value: 'BW' },

        sqlUpdate: { id: 'sqlUpdate', name: '是否需要DBA支持', value: false },

        // standardAppName: { id: 'standardAppName', name: '涉及应用标准名称', value: '' },
        // onlineCommitId: { id: 'onlineCommitId', name: '上线tag', value: '' },

        application: { id: 'application', name: '发布应用', children: [], account_data: [], job_status: true },

        // rollbackCommitId: { id: 'rollbackCommitId', name: '回滚tag', value: '' }, // del 流程系统应用发布增加回滚模块1208 2021-12-13

        // updateSequence: { id: 'updateSequence', name: '更新顺序', value: '' },

        // rollbackStep: { id: 'rollbackStep', name: '回滚步骤说明', value: '' }, // del 流程系统应用发布增加回滚模块1208 2021-12-13

        // repository: { id: 'repository', name: '仓库地址和分支', value: '' },

        DBAModify: { id: 'DBAModify', name: 'DB修改', value: '' },

        updateContent: { id: 'updateContent', name: '更新内容', value: '' },

        updateReleaseRemark: { id: 'updateReleaseRemark', name: '更新发布说明', value: '' },

        affectScope: { id: 'affectScope', name: '更新发布影响范围', value: '' },

        updateStep: { id: 'updateStep', name: '更新步骤说明', value: '' },

        configUpdate: { id: 'configUpdate', name: '配置文件更改', value: false },

        // supportRollback: { id: 'supportRollback', name: '是否支持回滚', value: false }, // del 2022-01-09

        estimationRisk: { id: 'estimationRisk', name: '研发主管是否已评估风险', value: false },

        assignDBA: { id: 'assignDBA', name: '是否需要指定DBA操作', value: false },

        isFirstOnline: { id: 'isFirstOnline', name: '是否是应用首次上线', value: false },

        upload: { id: 'upload', name: '附件上传', files: [] },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      publishVerConf:{ // 新老版本配置 2022-02-07
        vero: { // 老版本
          code: 'publish-new',
          project: '/v2/project?all=1&process=1&order_by=sort',
          // client: '/publish2/v2/jks_job2/',
          // server: '/publish2/v2/same_pro_job/',
          client: (env, nameCont)=>{
            return `/v2/jks_job2?all=1&account__env=${env}&account__project__name__in=${nameCont}`;
          },
          server: (env, nameCont)=>{
            return `/v2/same_pro_job?all=1&account__env=${env}&account__project__name__in=${nameCont}`;
          },
          vercode: 'publish-sdyw',
          jobver: '/publish/getVersionNo',
        },
        ver3: { // 新版本
          code: 'publish-new-java',
          project: '/publish/project/oaProject',
          // client: '/publish/jenkinsJob/queryOaJob',
          // server: '/publish/jenkinsJob/queryOaSameJob',
          client: (env, nameCont)=>{
            return `/publish/jenkinsJob/queryOaJob?env=${env}&projects=${nameCont}`
          },
          server: (env, nameCont)=>{
            return `/publish/jenkinsJob/queryOaSameJob?env=${env}&projects=${nameCont}`
          },
          vercode: 'publish-new-java',
          jobver: '/publish/rollback/getVersionNo',
        },
      },
      curPublishConf: {}, // 当前发布配置 2022-02-07
      temp: { // 2022-01-02
        needRes: '', // 需要理由
        stu: '00', // 前一次得项目勾选状态
        noSelRes: '', // 没有选择的理由
        title: 'K站和JPG站勾选一方后，必须同时勾选另外一方，S站、JPS站、TWS站勾选一方后，必须同时勾选另外两方，如果有特殊情况不勾选需注明原因。',
        jobsBaking: false, // 是否等待应用列表返回中 add 2022-02-14
      },

      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        },
        shortcuts: [{
          text: '20分钟后',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.setMinutes(date.getMinutes() + 20));
            picker.$emit('pick', date);
          }
        }, {
          text: '凌晨1点',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
            date.setTime(date.setHours(1, 0, 0, 0));
            picker.$emit('pick', date);
          }
        }, {
          text: '凌晨3点',
          onClick(picker) {
            const date = new Date();
            date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
            date.setTime(date.setHours(3, 0, 0, 0));
            picker.$emit('pick', date);
          }
        }]
      },
      rollback:{ // 不支持回滚相关 2021-12-07
        releaseWait: 10, // 特殊情况发布等待时间 2021-12-07
        dialog: false, // 确认窗体
      },
      
    }
  },
  computed: {},
  watch: {},
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };

    // this.getConfiguration();
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
    this.handleChangePublishVersion(); // add 2022-02-08
  },
  // mounted(){
  //   this.initConfData();
  // }, // mounted

  methods: {
    // /**
    //  * 得到配置相关数据
    //  * 2024-03-20
    //  */
    // initConfData() {
    //   this.$getConfCode('dp2ReleaseProcess', this, 'project_list');
    // }, // initConfData

    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
            that.form[key].Arr = item.Arr;
            that.form[key].job_status = item.job_status;
            // that.form[key].account_data = item.account_data;
            if (item.children) {
              this.group = item.children;
            }
          }
        }
      });
      switch (that.form.environment.value) {
        case '预发环境':
          that.account_env = 'UAT';
          break;
        case '生产环境':
          that.account_env = 'PRD';
          break;
        case '生产灰度':
          that.account_env = 'PRODGAY';
          break;
        case '预发灰度':
          that.account_env = 'UATGAY';
          break;
        case '压测环境':
          that.account_env = 'UAT02';
          break;
        default:
          break;
      }
      that.getAccountGroupData(that.form.category.value, that.form.projectName.Arr, that.account_env);
    },

    // /** 同步发布系统项目 */
    // getConfiguration() {
    //   // this.$get(this.baseURL + this.site.getConfiguration, {
    //   //   // code: 'publish-new',
    //   //   // url: '/v2/project?all=1&process=1&order_by=sort',
    //   //   // code: 'publish-new-java',
    //   //   // url: '/publish/project/oaProject',  code=appReleasePublishProcess
    //   //   code: this.curPublishConf.code,
    //   //   url: this.curPublishConf.project,
    //   // })
    //    this.$get(this.baseURL + this.site.basicConfigCode, {
    //     // code: 'appReleasePublishProcess'
    //     code: this.modelKey, // change 2023-03-01
    //   }).then((res) => {
    //     if (res.code == 0) {
    //       if (res.object) {
    //         let obj = res.object
    //         this.project_list = obj;
    //       } else {
    //         this.project_list = [];
    //       }
    //       // 清空部分选项 add 2022-02-07
    //       this.form.application.account_data = [];
    //       this.form.projectName.Arr = [];
    //       this.group = [[]];
    //     } else {
    //       this.$message({
    //         message: res.mesg ? res.mesg : (res.msg ? res.msg : '请求出现问题'),
    //         type: "erro",
    //       });
    //       this.project_list = [];
    //       this.form.application.account_data = [];
    //       this.form.projectName.Arr = [];
    //       this.group = [[]];
    //     }
    //   });
    // },

    /** 同步发布系统项目 */
    // getReleaseProject() {
    //   this.$get(this.privateURL + this.site.applicationProject, {
    //     all: 1,
    //     process: 1,
    //     order_by: 'sort',
    //   }).then((res) => {
    //     if (res.code == 0) {
    //       this.project_list = res.data;
    //     } else {
    //       this.$message({
    //         message: res.msg,
    //         type: "erro",
    //       });
    //     }
    //   });
    // },
    /**
     * 切换发布版本
     * 2022-02-07
     */
    handleChangePublishVersion(){
      console.log(` handleChangePublishVersion [${this.modelKey}] [${this.form.publish_version.value}]... `);
      switch(this.form.publish_version.value){
        case '0': // 老版本
          this.curPublishConf = this.publishVerConf.vero;
          break;
        case '1': // 新版本
          this.curPublishConf = this.publishVerConf.ver3;
          break;
        default:
          this.$message.warning("不要瞎选...");
          return;
      }
      // this.getConfiguration();
      this.handleChangeCtegory();
    }, // handleChangePublishVersion

    // /** 选择项目 */
    // handleCycleChange(value) {
    //   // this.form.projectName.value = this.form.projectName.Arr.join('、');
    //   // // 00 -> 10：处理为 11
    //   // // 00 -> 01：处理为 11
    //   const gz = 'JPG站'; // 2022-02-26
    //   const kz = 'K站';
    //   let newStu = '';
    //   if (value.indexOf(gz) !== -1) {
    //     newStu += '1';
    //   } else {
    //     newStu += '0';
    //   }
    //   if (value.indexOf(kz) !== -1) {
    //     newStu += '1';
    //   } else {
    //     newStu += '0';
    //   }
    //   let st = 0; // 0，无操作；1，变更为全；2，变更为少G；3，变更为少K；4，变更为空
    //   if (this.temp.stu === '00') {
    //     // 之前无
    //     if (newStu === '00') {
    //       // 无处理
    //     } else if (newStu === '01') {
    //       st = 1;
    //     } else if (newStu === '10') {
    //       st = 1;
    //     } else if (newStu === '11') {
    //       // 不可能
    //       st = 1;
    //     }
    //   } else if (this.temp.stu === '01') {
    //     // 之前单K
    //     if (newStu === '00') {
    //       st = 4;
    //     } else if (newStu === '01') {
    //       // 无处理
    //     } else if (newStu === '10') {
    //       // 不可能
    //       st = 3;
    //     } else if (newStu === '11') {
    //       st = 1;
    //     }
    //   } else if (this.temp.stu === '10') {
    //     // 之前单G
    //     if (newStu === '00') {
    //       st = 4;
    //     } else if (newStu === '01') {
    //       // 不可能
    //       st = 2;
    //     } else if (newStu === '10') {
    //       // 无处理
    //     } else if (newStu === '11') {
    //       st = 1;
    //     }
    //   } else if (this.temp.stu === '11') {
    //     // 之前全
    //     if (newStu === '00') {
    //       // 不可能
    //       st = 4;
    //     } else if (newStu === '01') {
    //       st = 2;
    //     } else if (newStu === '10') {
    //       st = 3;
    //     } else if (newStu === '11') {
    //       // 无处理
    //     }
    //   }
    //   switch (st) {
    //     case 1: // 变更为全
    //     if (this.form.projectName.Arr.indexOf(gz) === -1) {
    //       this.form.projectName.Arr.push(gz);
    //     }
    //     if (this.form.projectName.Arr.indexOf(kz) === -1) {
    //       this.form.projectName.Arr.push(kz);
    //     }
    //     this.temp.needRes = '';
    //     this.temp.stu = '11';
    //     break;
    //     case 2: // 变更为少G
    //     this.temp.needRes = gz;
    //     this.temp.stu = '01';
    //     break;
    //     case 3: // 变更为少K
    //     this.temp.needRes = kz;
    //     this.temp.stu = '10';
    //     break;
    //     case 4: // 变更为空
    //     this.temp.needRes = '';
    //     this.temp.stu = '00';
    //     break;
    //   }
    //   // console.log(` handleCycleChange [${st}] [${this.temp.stu}] value ... `, JSON.stringify(this.form.projectName.Arr));
    //   let kList = []
    //   let sList = []
    //   this.project_list.forEach(it => {
    //     if(['S站','JPS站','TWS站'].includes(it.name)){
    //       sList.push(it.name)
    //     }
    //     if(['JPG站','K站'].includes(it.name)){
    //       kList.push(it.name)
    //     }
    //   });
    //   const sdata = sList.filter(it=> value.includes(it))
    //   if(sdata.length == 0 ){
    //      this.isfirst = false
    //   }
    //   if(sdata.length > 0 && !this.isfirst){
    //     this.isfirst = true
    //     const listArry = this.form.projectName.Arr.concat(sList)
    //     this.form.projectName.Arr = Array.from(new Set(listArry))
    //   }
    //   const projectData = sList.concat(value)
    //   const kdata = kList.filter(it=> value.includes(it))
    //   let k = []
    //   if(kdata.length > 0){
    //     k = kList.filter(it=> !value.includes(it))
    //   }
    //   const sdata2 = sList.filter(it=> this.form.projectName.Arr.includes(it))
    //   const kdata2 = kList.filter(it=> this.form.projectName.Arr.includes(it))
    //   if(sdata2.length !== sList.length && sdata2.length>0){
    //     const s = sList.filter(it=> !value.includes(it))
    //     const all = s.concat(k)
    //     this.temp.needRes = all.join(',')
    //   }else if(new Set(projectData).size == projectData.length){
    //     this.temp.needRes = k.join(',')
    //   } else if(sdata2.length == sList.length && kList.length == kdata2.length){
    //      this.temp.needRes = ''
    //   }else if(sdata2.length == sList.length && kList.length !== kdata2.length && kdata.length == 0){
    //      this.temp.needRes = ''
    //   } else if(kdata.length == 0 && sdata.length == 0){
    //     this.temp.needRes = ''
    //   }
    //   // 解除发布应用选择锁定状态
    //   if (this.form.projectName.Arr.length > 0 &&
    //     this.form.category.value != '' &&
    //     this.form.environment.value != '') {
    //     this.form.application.job_status = false;
    //   }
    //   this.getAccountGroupData(this.form.category.value, this.form.projectName.Arr, this.account_env);
    // }, // handleCycleChange

    /** 选择上线环境筛选发布应用 */
    handleChangeEnvronment(value) {
      this.group = [[]];
      switch (value) {
        case '预发环境':
          this.account_env = 'UAT';
          break;
        case '生产环境':
          this.account_env = 'PRD';
          break;
        case '生产灰度':
          this.account_env = 'PRODGAY';
          break;
        case '预发灰度':
          this.account_env = 'UATGAY';
          break;
        case '压测环境':
          this.account_env = 'UAT02';
          break;
        default:
          break;
      }

      // 解除发布应用选择锁定状态
      if (this.form.projectName.Arr.length > 0 &&
        this.form.category.value != '' &&
        this.form.environment.value != '') {
        this.form.application.job_status = false;
      }

      this.getAccountGroupData(this.form.category.value, this.form.projectName.Arr, this.account_env);
    },

    /** 选择应用分类 */
    handleChangeCtegory(value) {
      // this.group = [[]];
      // 解除发布应用选择锁定状态
      if (this.form.projectName.Arr.length > 0 &&
        this.form.category.value != '' &&
        this.form.environment.value != '') {
        this.form.application.job_status = false;
      }

      this.getAccountGroupData(this.form.category.value, this.form.projectName.Arr, this.account_env);
    },

    /** 筛选应用 */
    getAccountGroupData(type, name, env) {

      this.job_id = '';
      let URL_api = '';

      let arr = [];
      this.form.application.account_data = [];

      // this.$get(this.privateURL + URL_api, {
      //   all: 1,
      //   account__env: env,
      //   account__project__name__in: name.join(',')
      let nameCont = name.join(',');
      if (!nameCont) {
        nameCont = ' ';
      }
      
      switch (type) {
        case '前端组':
          // URL_api = this.site.applicationStandardFront;
          // /configuration/api?code=publish-new-java&url=/publish/jenkinsJob/queryOaJob?env=xxx&projects=S站,G站
          // URL_api = "/publish/jenkinsJob/queryOaJob";
          URL_api = this.curPublishConf.client(env, nameCont);
          break;
        case '后端组':
          // URL_api = this.site.applicationStandardRear;
          // /configuration/api?code=publish-new-java&url=/publish/jenkinsJob/queryOaSameJob?env=xxx&projects=S站,G站
          // URL_api = "/publish/jenkinsJob/queryOaSameJob";
          URL_api = this.curPublishConf.server(env, nameCont);
          break;
        default:
          break;
      }
      this.temp.jobsBaking = true;
      let url = this.baseURL + this.site.getConfiguration;
      this.$get(url, {
        // code: 'publish-new',
        // url: URL_api + '?all=1&account__env=' + env + '&account__project__name__in=' + nameCont,
        // code: 'publish-new-java',
        // url: `${URL_api}?env=${env}&projects=${nameCont}`,
        code: this.curPublishConf.code,
        // url: `${URL_api}?env=${env}&projects=${nameCont}`,
        url: URL_api,
      }).then((res) => {
        this.temp.jobsBaking = false;
        if (res.code == 0) {
          let res_obj = JSON.parse(res.object);
          if (res_obj && res_obj.data && res_obj.data.forEach) { // add 2021-12-08 增加该容错判定
            let d = {};
            console.log(' res_obj.data >> ', res_obj.data);
            res_obj.data.forEach(e => {
              d = {
                project_name: e.projectName ? e.projectName : e.account__project__name,
                env: e.environment ? e.environment : e.account__env,
                job_id: e.jobId ? e.jobId : e.id,
                name: e.jobName ? e.jobName : e.name,
                parameters: {}
              };
              // let parameters = e.parameters;
              // if (parameters.parameterDefinitions && parameters.parameterDefinitions.length) {
              //   parameters = parameters.parameterDefinitions;
              // }
              // e.parameters.forEach(s => {
              if (e.parameters) {
                if (typeof(e.parameters) === 'string') {
                  e.parameters = JSON.parse(e.parameters);
                }
                e.parameters.forEach(ite => {
                  if (ite.parameterDefinitions && ite.parameterDefinitions.forEach) {
                    // 新版数据 2022-01-05
                    ite.parameterDefinitions.forEach(s => {
                      if (s.name == 'node_list') {
                        if (!s.defaultParameterValue || !s.defaultParameterValue.value) {
                          s.defaultParameterValue = '';
                          d['no_node_list'] = true;
                        } else {
                          s.defaultParameterValue.value = s.defaultParameterValue.value.split(',');
                        }
                      }
                      d.parameters[s.name] = (s.defaultParameterValue && s.defaultParameterValue.value) ? s.defaultParameterValue.value : '';
                      // d.parameters['canRollback'] = '支持'; // add 2022-01-05
                      // d.parameters['rollback_ver'] = ''; // add 2022-01-05
                    });
                  } else {
                    let s = ite;
                    if (s.name == 'node_list') {
                      if (!s.defaultParameterValue || !s.defaultParameterValue.value) {
                        s.defaultParameterValue = '';
                        d['no_node_list'] = true;
                      } else {
                        s.defaultParameterValue.value = s.defaultParameterValue.value.split(',');
                      }
                    }
                    d.parameters[s.name] = (s.defaultParameterValue && s.defaultParameterValue.value) ? s.defaultParameterValue.value : '';
                    // d.parameters['canRollback'] = '支持'; // add 2021-12-13
                    // d.parameters['rollback_ver'] = ''; // add 2021-12-17
                  }
                })
              }
              d.parameters['canRollback'] = '支持'; // add 2022-06-28
              d.parameters['rollback_ver'] = ''; // add 2022-06-28
              arr.push(d)
            })
          }
          this.form.application.account_data = arr;
        } else {
          this.$message({
            message: res.mesg ? res.mesg : (res.msg ? res.msg : '请求出现问题'),
            type: "erro",
          });
          this.form.application.account_data = [];
        }
      });
    }, // getAccountGroupData

    /** 选择应用时设置分组 */
    handleChangeAccountName(value) {
      let canContinue = true;
      let name = '';
      this.form.application.account_data.forEach(elem => {
        if (elem.job_id == value) {
          if (elem.no_node_list) { // add 2022-06-28
            // 特殊情况不能继续
            name = elem.name;
            canContinue = false;
            return true;
          }
          let eleName = elem.name;
          if (eleName.endsWith('_fat') || eleName.endsWith('_pro') || eleName.endsWith('_uat')) {
            eleName = eleName.substring(0, eleName.length - 4);
          } else if (eleName.endsWith('_uat02')) {
            eleName = eleName.substring(0, eleName.length - 6);
          }
          this.job_name = eleName;
        }
      });
      if (!name) { // 二次验证 2022-06-28
        if (this.form.category.value === '后端组') {
          // 当前仅针对后端组
          this.form.application.account_data.forEach(elem => {
            if (elem.name === this.job_name || elem.name === this.job_name + '_fat' || elem.name === this.job_name + '_pro' || elem.name === this.job_name + '_uat' || elem.name === this.job_name + '_uat02' ) {
              if (elem.no_node_list) { // add 2022-06-28
                // 特殊情况不能继续
                name = elem.name;
                canContinue = false;
                return true;
              }
            }
          });
        }
      }
      if (canContinue) {
        this.dialogStatus = true;
      } else {
        this.job_id = '';
        // 并且报错
        this.$message.warning(`应用:${name} 主机参数：node_list为空，请在发布系统重新同步相关应用后再申请`);
      }
    },

    /** 添加分组 */
    handleAddGroup() {
      let group = [];
      this.group.push(group);
      this.appOptions.push({ name: '发布批次-' + this.group.length, id: this.group.length - 1 })
    },

    /** 选择应用 */
    handleSeparateGroup() {
      switch (this.form.category.value) {
        case '前端组':
          this.getFrontEndApplication();
          break;
        case '后端组':
          this.getRearEndApplication();
          break;
        default:
          break;
      }
    },

    /** 取消选择 */
    handleCloseChange() {
      this.job_id = "";
      this.dialogStatus = false;
    },

    /** 选择前端应用 */
    getFrontEndApplication() {

      let valve = true;
      if (this.group[this.appClass]) {
        this.group[this.appClass].forEach(elem => {
          if (elem.job_id == this.job_id) {
            valve = false;
          }
        });
      }
      if (this.group[this.appClass] && this.group[this.appClass].length >=3) {
        this.$message.warning("当前批次最多3个应用");
        return;
      }
      if (!valve) {
        this.$message.warning("需要重复发布的应用，请添加到不同的发布批次中。");
        return;
      }

      this.form.application.account_data.forEach(elem => {
        if (elem.job_id == this.job_id) {
	  // change 2021-12
          const item = JSON.parse(JSON.stringify(elem));
          const len = this.group[this.appClass].length;
          this.group[this.appClass].push(item)
          this.handleRollbackVer(this.appClass, len, item);
	  // this.group[this.appClass].push(JSON.parse(JSON.stringify(elem)))
        }
      });
      this.job_id = "";
      this.dialogStatus = false;
    },

    /** 选择后端应用 */
    getRearEndApplication() {

      let valve = true;
      if (this.group[this.appClass]) {
        this.group[this.appClass].forEach(elem => {
          if (elem.job_id == this.job_id) {
            valve = false;
          }
        });
      }

      if (this.group[this.appClass] && this.group[this.appClass].length >=10) {
        this.$message.warning("当前批次最多10个应用");
        return;
      }

      if (!valve) {
        this.$message.warning("需要重复发布的应用，请添加到不同的发布批次中。");
        return;
      }

      this.form.application.account_data.forEach(elem => {
        if (elem.name === this.job_name || elem.name === this.job_name + '_fat' || elem.name === this.job_name + '_pro' || elem.name === this.job_name + '_uat' || elem.name === this.job_name + '_uat02' ) {
	  // change 2021-12
          const item = JSON.parse(JSON.stringify(elem));
          const len = this.group[this.appClass].length;
          this.group[this.appClass].push(item)
          this.handleRollbackVer(this.appClass, len, item);
	  // this.group[this.appClass].push(JSON.parse(JSON.stringify(elem)))
        }
      });
      this.job_id = "";
      this.dialogStatus = false;
    },

    /**
     * 获取版本号
     * add 2021-12-13
     */
    handleRollbackVer(num, index, info) {
      // console.log(` in handleRollbackVer [${num}][${index}] ...`, info);
      const that = this;
      let name = info.name;
      that.$set(info.parameters, 'loadVer', true);
      // /configuration/api?code=publish-new-java&url=/publish/rollback/getVersionNo?
      this.$get(
        this.baseURL + this.site.getConfiguration, {
          // code: 'publish-sdyw',
          // url: '/publish/getVersionNo?appName=' + name + '&project=' + info.project_name + '&env=' + info.env,
          // code: 'publish-new-java',
          // url: `/publish/rollback/getVersionNo?appName=${name}&project=${info.project_name}&env=${info.env}`,
          code: this.curPublishConf.vercode,
          url: `${this.curPublishConf.jobver}?appName=${name}&project=${info.project_name}&env=${info.env}`,
      }).then((res) => {
        // console.log(res);
        if (res && res.object && typeof(res.object) === 'string') {
          res = JSON.parse(res.object);
        }
        // delete that.group[num][index].parameters.loadVer;
        info.parameters.loadVer = false;
        setTimeout(()=>{
          delete info.parameters.loadVer;
        },1000);
        // debugger
        let hasErr = false;
        if (res && res.data) {
          that.group[num][index].parameters.rollback_ver = res.data;
          if (!that.group[num][index].parameters.canRollback) {
            that.group[num][index].parameters.canRollback = '支持';
          }
          // console.log(JSON.stringify(that.group[num][index]));
        } else if (res.mesg || res.msg) {
          // that.appMsg[that.group[num][index].name] = res.message;
          that.$set(that.appMsg, that.group[num][index].job_id + '', res.mesg ? res.mesg : res.msg);
          hasErr = true;
          that.$message.warning(info.project_name + ':' + info.name + ':' + res.mesg ? res.mesg : res.msg);
        } else {
          // that.appMsg[that.group[num][index].name] = '请求出现问题';
          that.$set(that.appMsg, that.group[num][index].job_id + '', '网络异常，请再次点击获取版本号');
          hasErr = true;
          that.$message.warning(info.project_name + ':' + info.name + ':网络异常，请再次点击获取版本号');
        }
        if (!hasErr) {
          that.$set(that.appMsg, that.group[num][index].job_id + '', '');
        }
      });
    }, // handleRollbackVer

    /**删除应用 */
    handleDeleItem(num, index) {
      this.group[num].splice(index, 1);
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.releaseTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 默认时间 */
    defaultTime() {
      const date = new Date();
      date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
      date.setTime(date.setHours(1, 0, 0, 0));
      return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      that.form.application.children = that.group;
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
    /**
     * 变更发布等待时间
     * add 2021-12-07
     */
    changeReleaseWait () {
      // console.log(` changeReleaseWait ... `);
      if (this.rollback.releaseWait > 0) {
        const that = this;
        setTimeout(()=>{
          that.rollback.releaseWait--;
          that.changeReleaseWait();
        }, 1000);
      }
    }, // changeReleaseWait

    /** 发布 */
    release(must) {
      let that = this;
      if (!that.title) {
        that.$message.warning('请输入流程标题');
        return;
      }
      if (!that.form.category.value) {
        that.$message.warning('请选择' + that.form.category.name);
        return;
      }
      if (that.form.projectName.Arr.length <= 0) {
        that.$message.warning('请选择' + that.form.projectName.name);
        return;
      }
      if (!that.form.environment.value) {
        that.$message.warning('请选择' + that.form.environment.name);
        return;
      }
      if (!that.form.releaseType.value) {
        that.$message.warning('请选择' + that.form.releaseType.name);
        return;
      }
      // GK站，有空选原因 add 2022-01-03
      let noSelRes = undefined; // 2022-01-05
      if (that.temp.needRes) {
        if (!that.temp.noSelRes) {
          that.$message.warning(`请输入未选择${that.temp.needRes}的原因`);
          return;
        }
        noSelRes = {
          id: 'noSelRes',
          name: `不选${that.temp.needRes}理由`,
          value: that.temp.noSelRes,
          tp: 'textarea',
        };
      }

      that.group = that.group.filter(function (item) { return item.length > 0 });

      let project_name = [];
      let hasEmpComm = false;
      let needVer = '';
      let hasNoVer = true;
      let file_path = false
      // 发布应用判定
      that.group.forEach(elem => {
        if (hasEmpComm || needVer) {
          return;
        }
        elem.forEach(item => {
          if (hasEmpComm || needVer) {
            return;
          }
          if (!item.parameters.commitid) { // add 2022-01-07
            hasEmpComm = true;
            return;
          }
          item.parameters.commitid = item.parameters.commitid.trim();
          if (!item.parameters.commitid) {
            hasEmpComm = true;
            return;
          }
          if (!item.parameters.canRollback) { // add 2022-01-09
            needVer = item.name;
            return;
          }
          // console.log(` .... [${item.parameters.canRollback}]--[${item.parameters.rollback_ver}]`);
          if (item.parameters.canRollback !== '不支持' && !item.parameters.rollback_ver) { // add 2022-01-09
            needVer = item.name;
            return;
          }
          if (item.parameters.canRollback === '支持') {
            // 一个支持就不显示弹窗
            hasNoVer = false;
          }
          if(item.parameters.file_path==''){
            file_path = true
          }
          project_name.push(item.project_name)
          Object.keys(item.parameters).forEach(key => {
            if (key == 'node_list') {
              if (!item.parameters[key]) {
                item.parameters[key] = '';
              } else if (!item.parameters[key] instanceof Array) {
                item.parameters[key] = item.parameters[key].split(',');
              }
            }
            item.parameters[key] = item.parameters[key] ? item.parameters[key] : ''
          })
        });
      });
      if (hasEmpComm) {
        that.$message.warning('请输入发布批次的commitid');
        return;
      }
      if (needVer) {
        that.$message.warning(`应用:${needVer}，还未获取到回滚用版本号。`);
        return;
      }
      if(file_path){
          that.$message.warning(`请输入应用文件下载路径`);
        return;
      }

      that.form.application.children = that.group;

      // console.log(that.form.application.children)

      that.form.projectName.value = [...new Set(project_name)].join('、');

      if (that.form.application.children.length == 0) {
        that.group = [[]];
        that.$message.warning('请选择' + that.form.application.name);
        return;
      }

      // 增加对是否回滚选择的判定 2021-12-07
      // if (!must && !that.form.supportRollback.value) {
      if (!must && hasNoVer) {
        // 回滚否情况
        that.rollback.releaseWait = 10;
        that.rollback.dialog = true;
        that.changeReleaseWait();
        return;
      } else {
        that.rollback.dialog = false;
        // if (must) { // 只有确认否前提下，有这个消息 2021-12-10
        //   that.form.supportRollback.addi = '确认者：' + sessionStorage.getItem("ms_username");
        // }
      }
      // console.log(` release continue ... `, JSON.stringify(that.form));

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
        if (value === 'environment') { // 2022-01-05
          // 同时，是否需要增加理由
          if (noSelRes) {
            contValue.push(noSelRes);
          }
        }
      }
      // console.log('to submit ...', JSON.stringify(contValue));
      // return;
      // 调整keyword取值逻辑 2022-05-14
      let keyWords = [ ...that.form.projectName.Arr, ...project_name];
      let keyWord = [...new Set(keyWords)].join('、');

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        // keyWord: that.form.projectName.value,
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
          that.$message.warning(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });

    }, // release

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
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.td-width {
  width: 142px;
}
.font {
  margin-right: 13px; 
  color: red;
}
// .button-list {
//   margin-bottom: 10px;
// }

.table-box {
  padding: 10px;
  border: 1px solid #dfe6ec;
  background-color: #eef1f6;
}

.table-box + .table-box {
  margin-top: 20px;
}
// .description {
//   font-size: 14px;
// }
</style>