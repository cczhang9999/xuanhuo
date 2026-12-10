<template>
  <div class="drawer-body">
    <!-- IM发布流程 -->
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
            <table class="table">
              <tbody>

                <tr>
                  <td class="td td-width"><span class="tag">*</span>流程标题</td>
                  <td colspan="3">
                    <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr"><!-- add 2023-03-03 -->
                  <td class="td"><span class="tag">*</span>{{form.projectName.name}}</td>
                  <td colspan="3">
                    <el-checkbox-group v-model="form.projectName.Arr">
                      <el-checkbox v-for="item in project_list" :label="item.label" :key="item.label">{{item.value}}</el-checkbox>
                    </el-checkbox-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
                  <td colspan="3">
                    <el-radio-group v-model="form.environment.value" @change="handleChangeEnvronment">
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
                    <el-radio-group v-model="form.category.value" @change="handleChangeCtegory">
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
                  <!-- <td class="td">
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
                      :placeholder="form.application.job_status ? '请选择项目' : '可重复选择'" filterable
                      :disabled="form.application.job_status" @change="handleChangeAccountName">
                      <el-option v-for="item in form.application.account_data" :key="item.job_id" :label="item.name"
                        :value="item.job_id">
                        <span style="float: left">{{item.name}}</span>
                        <span style="float: right; color: #8492a6;">{{item.project_name}}</span>
                      </el-option>
                    </el-select>
                  </td> -->
                  <td class="td">
                    <span class="tag">*</span>{{form.apps.name}}
                  </td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 10 }" :placeholder="'请输入' + form.apps.name"
                      v-model="form.apps.value">
                    </el-input>
                  </td>
                </tr>
              </tbody>

            </table>
          </div>

          <!-- <div class="table-main-item">

            <div class="table-box" v-for="(elem, index) in group" :key="index" v-if="elem.length > 0">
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
                    <td class="td">更新文件</td>
                    <td colspan="3">
          
                      <el-input placeholder='应用文件下载路径（file_path）' v-model.trim="group[index][i].parameters.file_path"
                        size="small"></el-input>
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

          </div> -->

        </el-col>

        <el-col :span="12">

          <div class="table-main-right margin-bottom">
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
          </div>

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

                <tr>
                  <td class="td">{{form.configUpdate.name}}</td>
                  <td colspan="3">
                    <el-switch v-model="form.configUpdate.value" active-text="是" inactive-text="否">
                    </el-switch>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{form.supportRollback.name}}</td>
                  <td>
                    <el-switch v-model="form.supportRollback.value" active-text="是" inactive-text="否">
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

    <!-- <el-dialog title="设置应用发布批次(顺序)" :visible.sync="dialogStatus" center width="35%">
      <div>

        <div class="plus-outline">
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
                    <el-radio v-for="item in appOptions" :label="item.id">{{item.name}}</el-radio>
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
        <el-button type="primary" size="small" icon="el-icon-check" @click="handleSeparateGroup">确 定</el-button>
      </div>
    </el-dialog> -->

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

      title: '',
      disabled: false,
      // job_status: true,
      dialogStatus: false,
      job_id: '',
      job_name: '',
      account_env: 'PRD',
      project_list: [{
        label: 'Mango',
        value: 'Mango',
      }, {
        label: 'Meetalk',
        value: 'Meetalk',
      },],
      group: [[]],

      form: {

        projectName: { id: 'projectName', name: '项目', value: '', Arr: [] }, // add 2023-03-03
        environment: { id: 'environment', name: '上线环境', value: '生产环境' },
        releaseType: { id: 'releaseType', name: '发布类型', value: '常规发布' },
        category: { id: 'category', name: '应用分类', value: '后端组' },
        releaseTime: { id: 'releaseTime', name: '上线时间', value: this.defaultTime() },
        ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false },
        // standardPlatformName: { id: 'standardPlatformName', name: '涉及平台标准名称', value: 'BW' },
        sqlUpdate: { id: 'sqlUpdate', name: '是否需要DBA支持', value: false },
        // standardAppName: { id: 'standardAppName', name: '涉及应用标准名称', value: '' },
        // onlineCommitId: { id: 'onlineCommitId', name: '上线tag', value: '' },
        // application: { id: 'application', name: '发布应用', children: [], account_data: [], job_status: true },
        // application: { id: 'application', name: '发布应用', value: '' },
        apps: { id: 'apps', name: '发布的应用', value: '' }, // change 2023-03-02
        rollbackCommitId: { id: 'rollbackCommitId', name: '回滚tag', value: '' },
        // updateSequence: { id: 'updateSequence', name: '更新顺序', value: '' },
        rollbackStep: { id: 'rollbackStep', name: '回滚步骤说明', value: '' },
        // repository: { id: 'repository', name: '仓库地址和分支', value: '' },
        DBAModify: { id: 'DBAModify', name: 'DB修改', value: '' },
        updateContent: { id: 'updateContent', name: '更新内容', value: '' },
        updateReleaseRemark: { id: 'updateReleaseRemark', name: '更新发布说明', value: '' },
        affectScope: { id: 'affectScope', name: '更新发布影响范围', value: '' },
        updateStep: { id: 'updateStep', name: '更新步骤说明', value: '' },
        configUpdate: { id: 'configUpdate', name: '配置文件更改', value: false },
        supportRollback: { id: 'supportRollback', name: '是否支持回滚', value: false },
        estimationRisk: { id: 'estimationRisk', name: '研发主管是否已评估风险', value: false },
        assignDBA: { id: 'assignDBA', name: '是否需要指定DBA操作', value: false },
        isFirstOnline: { id: 'isFirstOnline', name: '是否是应用首次上线', value: false },
        upload: { id: 'upload', name: '附件上传', files: [] },
        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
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
    }
  },
  computed: {},
  watch: {},
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };

    // this.getConfiguration(); 没有用到此数据 关闭2022/10/14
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
            that.form[key].value = item.value;
            // that.form[key].Arr = item.Arr;
            // that.form[key].job_status = item.job_status;
            // that.form[key].account_data = item.account_data;
            // if (item.children) {
            //   this.group = item.children;
            // }
          }
        }
      });
      // that.getAccountGroupData(that.form.category.value, that.form.projectCycle.Arr, that.account_env);
    },

    /** 同步发布系统项目 */
    getConfiguration() {
      this.$get(this.baseURL + this.site.getConfiguration, {
        code: 'publish-new',
        url: '/v2/project?all=1&process=1&order_by=sort',
      }).then((res) => {
        if (res.code == 0) {
          let obj = JSON.parse(res.object);
          this.project_list = obj.data;
        } else {
          this.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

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

    /** 选择项目 */
    handleCycleChange(value) {
      // this.form.projectCycle.value = this.form.projectCycle.Arr.join('、');

      // 解除发布应用选择锁定状态
      // if (this.form.projectCycle.Arr.length > 0 &&
      //   this.form.category.value != '' &&
      //   this.form.environment.value != '') {
      //   this.form.application.job_status = false;
      // }

      // this.getAccountGroupData(this.form.category.value, this.form.projectCycle.Arr, this.account_env);
    },

    /** 选择上线环境筛选发布应用 */
    handleChangeEnvronment(value) {
    },

    /** 选择应用分类 */
    handleChangeCtegory(value) {
      // this.group = [[]];
      // 解除发布应用选择锁定状态
      // if (this.form.projectCycle.Arr.length > 0 &&
      //   this.form.category.value != '' &&
      //   this.form.environment.value != '') {
      //   this.form.application.job_status = false;
      // }

      // this.getAccountGroupData(this.form.category.value, this.form.projectCycle.Arr, this.account_env);
    },

    /** 筛选应用 */
    getAccountGroupData(type, name, env) {

      // this.job_id = '';
      // let URL_api = '';

      // switch (type) {
      //   case '前端组':
      //     URL_api = "/v2/jks_job2";
      //     break;
      //   case '后端组':
      //     URL_api = "/v2/same_pro_job";
      //     break;
      //   default:
      //     break;
      // }


      // let d = {};
      // let arr = [];
      // this.form.application.account_data = [];

      // this.$get(this.baseURL + this.site.getConfiguration, {
      //   code: 'publish-new',
      //   url: URL_api + '?all=1&account__env=' + env + '&account__project__name__in=' + name.join(','),
      // }).then((res) => {
      //   if (res.code == 0) {
      //     let res_obj = JSON.parse(res.object);
      //     res_obj.data.forEach(e => {
      //       d = {
      //         project_name: e.account__project__name,
      //         job_id: e.id,
      //         name: e.name,
      //         parameters: {}
      //       }
      //       e.parameters.forEach(s => {
      //         if (s.name == 'node_list') {
      //           if (!s.defaultParameterValue) {
      //             s.defaultParameterValue = '';
      //           } else {
      //             s.defaultParameterValue.value = s.defaultParameterValue.value.split(',');
      //           }
      //         }
      //         d.parameters[s.name] = s.defaultParameterValue ? s.defaultParameterValue.value : ''
      //       })
      //       arr.push(d)
      //     })
      //     this.form.application.account_data = arr;
      //   } else {
      //     this.$message({
      //       message: res.msg,
      //       type: "erro",
      //     });
      //   }
      // });
    },

    /** 选择应用时设置分组 */
    // handleChangeAccountName(value) {
    //   this.dialogStatus = true;
    //   this.form.application.account_data.forEach(elem => {
    //     if (elem.job_id == value) {
    //       this.job_name = elem.name;
    //     }
    //   })
    // },

    /** 添加分组 */
    // handleAddGroup() {
    //   let group = [];
    //   this.group.push(group);
    //   this.appOptions.push({ name: '发布批次-' + this.group.length, id: this.group.length - 1 })
    // },

    /** 选择应用 */
    // handleSeparateGroup() {
    //   switch (this.form.category.value) {
    //     case '前端组':
    //       this.getFrontEndApplication();
    //       break;
    //     case '后端组':
    //       this.getRearEndApplication();
    //       break;
    //     default:
    //       break;
    //   }
    // },

    /** 取消选择 */
    // handleCloseChange() {
    //   this.job_id = "";
    //   this.dialogStatus = false;
    // },

    /** 选择前端应用 */
    // getFrontEndApplication() {

    //   let valve = true;
    //   if (this.group[this.appClass]) {
    //     this.group[this.appClass].forEach(elem => {
    //       if (elem.job_id == this.job_id) {
    //         valve = false;
    //       }
    //     });
    //   }
    //   if (!valve) {
    //     this.$message.warning("需要重复发布的应用，请添加到不同的发布批次中。");
    //     return;
    //   }

    //   this.form.application.account_data.forEach(elem => {
    //     if (elem.job_id == this.job_id) {
    //       this.group[this.appClass].push(JSON.parse(JSON.stringify(elem)))
    //     }
    //   });
    //   this.job_id = "";
    //   this.dialogStatus = false;
    // },

    /** 选择后端应用 */
    // getRearEndApplication() {

    //   let valve = true;
    //   if (this.group[this.appClass]) {
    //     this.group[this.appClass].forEach(elem => {
    //       if (elem.job_id == this.job_id) {
    //         valve = false;
    //       }
    //     });
    //   }
    //   if (!valve) {
    //     this.$message.warning("需要重复发布的应用，请添加到不同的发布批次中。");
    //     return;
    //   }

    //   this.form.application.account_data.forEach(elem => {
    //     if (elem.name == this.job_name) {
    //       this.group[this.appClass].push(JSON.parse(JSON.stringify(elem)))
    //     }
    //   });
    //   this.job_id = "";
    //   this.dialogStatus = false;
    // },

    /**删除应用 */
    // handleDeleItem(num, index) {
    //   this.group[num].splice(index, 1);
    // },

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
      // that.form.application.children = that.group;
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
      if (!that.form.category.value) {
        that.$message.warning('请选择' + that.form.category.name);
        return;
      }
      // if (!that.form.projectCycle.value) {
      //   that.$message.warning('请输入' + that.form.projectCycle.name);
      //   return;
      // }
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
      // if (!that.form.application.value) {
      //   that.$message.warning('请输入' + that.form.application.name);
      //   return;
      // }
      if (!that.form.apps.value) {
        that.$message.warning('请输入' + that.form.apps.name);
        return;
      }

      // that.group = that.group.filter(function (item) { return item.length > 0 });

      // let project_name = [];
      // that.group.forEach(elem => {
      //   elem.forEach(item => {
      //     project_name.push(item.project_name)
      //     Object.keys(item.parameters).forEach(key => {
      //       if (key == 'node_list') {
      //         if (!item.parameters[key]) {
      //           item.parameters[key] = '';
      //         } else if (!item.parameters[key] instanceof Array) {
      //           item.parameters[key] = item.parameters[key].split(',');
      //         }
      //       }
      //       item.parameters[key] = item.parameters[key] ? item.parameters[key] : ''
      //     })
      //   });
      // });

      // that.form.application.children = that.group;

      // that.form.projectCycle.value = [...new Set(project_name)].join('、');

      // if (that.form.application.children.length == 0) {
      //   that.group = [[]];
      //   that.$message.warning('请选择' + that.form.application.name);
      //   return;
      // }

      let keyWords = [ ...that.form.projectName.Arr ];
      let keyWord = [...new Set(keyWords)].join('、');
      that.form.projectName.value = keyWord;
      
      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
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
          that.$message.warning(res.msg);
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
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.td-width {
  width: 142px;
}
.button-list {
  margin-bottom: 10px;
}

.table-box {
  padding: 10px;
  border: 1px solid #dfe6ec;
  background-color: #eef1f6;
}

.table-box + .table-box {
  margin-top: 20px;
}
.description {
  font-size: 14px;
}
</style>