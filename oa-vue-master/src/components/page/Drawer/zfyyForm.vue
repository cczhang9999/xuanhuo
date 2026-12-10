<template>
  <!-- ZF应用发布流程 -->
  <div class="drawer-body">
    <div class="button-header">
      <el-button
        size="small"
        type="info"
        icon="el-icon-back"
        :disabled="disabled"
        @click="close"
        >返 回</el-button
      >
      <el-button
        size="small"
        type="primary"
        icon="el-icon-check"
        :disabled="disabled"
        :loading="disabled"
        @click="release"
        >发 布</el-button
      >

      <el-tooltip
        class="item"
        effect="dark"
        content="注：上传的附件无法保存至草稿箱"
        placement="top"
      >
        <el-button
          v-if="!detail"
          size="small"
          type="primary"
          icon="el-icon-paperclip"
          @click="handleSaveDraft"
          >保存草稿
        </el-button>
      </el-tooltip>
    </div>

    <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{ header }}</div>
            <table class="table table-width">
              <tbody>
                <tr>
                  <td class="td"><span class="tag">*</span>流程标题</td>
                  <td colspan="3">
                    <el-input
                      placeholder="请输入流程标题"
                      v-model="title"
                      size="small"
                      suffix-icon="el-icon-edit"
                    >
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">
                    <span class="tag">*</span>{{ form.releaseType.name }}
                  </td>
                  <td colspan="3">
                    <el-radio-group v-model="form.releaseType.value">
                      <el-radio label="常规发布">常规发布</el-radio>
                      <el-radio label="紧急发布">紧急发布</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">
                    <span class="tag">*</span>{{ form.projectName.name }}
                  </td>
                  <td>
                    <el-select
                      v-model="form.projectName.value"
                      class="select-width"
                      size="small"
                      @change="handleChangeEnvronment(form.environment.value)"
                      :placeholder="'请选择' + form.projectName.name"
                    >
                      <el-option label="ZF" value="ZF"> </el-option>
                      <el-option label="ZF-外网" value="ZF-外网"> </el-option>
                    </el-select>
                  </td>

                  <!-- <td class="td"><span class="tag">*</span>{{form.category.name}}</td>
              <td>
                <el-input disabled size="small" suffix-icon="el-icon-edit"
                  v-model="form.category.value">
                </el-input>
              </td> -->
                  <td class="td">
                    <span class="tag">*</span>{{ form.releaseTime.name }}
                  </td>
                  <td>
                    <el-date-picker
                      type="datetime"
                      class="select-width"
                      v-model="form.releaseTime.value"
                      :picker-options="expireTimeOption"
                      size="small"
                      :placeholder="form.releaseTime.name"
                      align="right"
                      :clearable="false"
                      :editable="false"
                      @change="handleDate(form.releaseTime.value)"
                    >
                    </el-date-picker>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">
                    <span class="tag">*</span>{{ form.environment.name }}
                  </td>
                  <td colspan="3">
                    <!-- <el-select v-model="form.environment.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.environment.name">
                  <el-option v-for="item in environmentOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select> -->
                    <el-radio-group
                      v-model="form.environment.value"
                      @change="handleChangeEnvronment"
                      :disabled="temp.jobsBaking"
                    >
                      <el-radio label="生产环境">生产环境</el-radio>
                      <el-radio label="预发环境">预发环境</el-radio>
                      <!-- <el-radio label="压测环境">压测环境</el-radio> -->
                    </el-radio-group>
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
                  <td>
                    <el-date-picker
                      v-model="commonExpectDate"
                      type="date"
                      size="small"
                      value-format="yyyy-MM-dd"
                      placeholder="选择期望时间"
                      class="select-width"
                      :clearable="false"
                      :editable="false"
                    />
                  </td>
                  <td class="td">预期完成时间</td>
                  <td>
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

                <!-- <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.repository.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.repository.name"
                  v-model="form.repository.value">
                </el-input>
              </td>
            </tr> -->

                <!-- <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.codeBranch.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.codeBranch.name"
                  v-model="form.codeBranch.value">
                </el-input>
              </td>
            </tr> -->

                <tr class="tr">
                  <td class="td">{{ form.onlineVersion.name }}</td>
                  <td>
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.onlineVersion.name"
                      v-model="form.onlineVersion.value"
                    >
                    </el-input>
                  </td>

                  <td class="td">{{ form.onlineMD5.name }}</td>
                  <td>
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.onlineMD5.name"
                      v-model="form.onlineMD5.value"
                    >
                    </el-input>
                  </td>
                </tr>

                <!-- <tr class="tr">
              <td class="td">{{form.rollbackVersion.name}}</td>
              <td>
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackVersion.name"
                  v-model="form.rollbackVersion.value">
                </el-input>
              </td>

              <td class="td">{{form.rollbackMD5.name}}</td>
              <td>
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackMD5.name"
                  v-model="form.rollbackMD5.value">
                </el-input>
              </td>
            </tr> -->

                <tr class="tr">
                  <td class="td">{{ form.updateContent.name }}</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.updateContent.name"
                      v-model="form.updateContent.value"
                    >
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.sqlUpdate.name }}
                  </td>
                  <td>
                    <el-switch
                      v-model="form.sqlUpdate.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                  <td class="td">
                    <span class="tag">*</span>{{ form.configUpdate.name }}
                  </td>
                  <td>
                    <el-switch
                      v-model="form.configUpdate.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{ form.affectScope.name }}</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.affectScope.name"
                      v-model="form.affectScope.value"
                    >
                    </el-input>
                  </td>
                </tr>

                <!-- <tr class="tr">
              <td class="td">{{form.rollbackInstructions.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.rollbackInstructions.name"
                  v-model="form.rollbackInstructions.value">
                </el-input>
              </td>
            </tr> -->

                <tr class="tr">
                  <td class="td">{{ form.releaseProcess.name }}</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.releaseProcess.name"
                      v-model="form.releaseProcess.value"
                    >
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.mainBusiness.name }}
                  </td>
                  <td>
                    <el-switch
                      v-model="form.mainBusiness.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                  <td class="td">
                    <span class="tag">*</span>{{ form.needTest.name }}
                  </td>
                  <td>
                    <el-switch
                      v-model="form.needTest.value"
                      active-text="是"
                      inactive-text="否"
                    >
                    </el-switch>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">
                    <span class="tag">*</span>{{ form.ifUploadJT.name }}
                  </td>
                  <td colspan="3">
                    <el-tooltip effect="dark" placement="right">
                      <div slot="content">
                        上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断
                      </div>
                      <el-switch
                        v-model="form.ifUploadJT.value"
                        active-text="是"
                        inactive-text="否"
                      >
                      </el-switch>
                    </el-tooltip>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">{{ form.sourceRemark.name }}</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.sourceRemark.name"
                      v-model="form.sourceRemark.value"
                    >
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <!-- add 2022-07-07 -->
                  <td class="td">
                    <span class="tag">*</span>{{ form.application.name }}
                    <el-tooltip effect="dark" placement="right">
                      <div slot="content">
                        选择一个应用，设置其发布优先级后，可再次选择其他应用，并可重复以上操作。
                      </div>
                      <i class="el-icon-question"></i>
                    </el-tooltip>
                  </td>
                  <td colspan="3">
                    <div style="margin-bottom: 8px">
                      <el-alert
                        title="请仔细确认您选择的应用，不需要发布的应用，请点击右侧的红X删除。"
                        type="warning"
                        show-icon
                        :closable="false"
                      >
                      </el-alert>
                    </div>
                    <el-select
                      v-model="job_id"
                      size="small"
                      class="select-width"
                      :placeholder="
                        !form.environment.value
                          ? '请先选择环境'
                          : temp.jobsBaking
                          ? '获取应用列表中...'
                          : '可重复选择'
                      "
                      filterable
                      :disabled="!form.environment.value || temp.jobsBaking"
                      @change="handleChangeAccountName"
                    >
                      <el-option
                        v-for="item in form.application.account_data"
                        :key="item.job_id"
                        :label="item.name"
                        :value="item.job_id"
                      >
                        <span style="float: left">{{ item.name }}</span>
                        <span style="float: right; color: #8492a6">{{
                          item.project_name
                        }}</span>
                      </el-option>
                    </el-select>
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
                  <td class="td title-width">{{ form.upload.name }}</td>
                  <td class="upload">
                    <el-upload
                      class="upload-demo"
                      :headers="Authorization"
                      action="file/multiUpload"
                      :auto-upload="false"
                      :http-request="uploadFile"
                      multiple
                      :limit="10"
                      ref="upload"
                      :on-change="handleUploadChang"
                      :on-remove="handleUploadRemove"
                    >
                      <el-button
                        slot="trigger"
                        type="primary"
                        size="small"
                        :icon="uploadIcon"
                        :disabled="uploadLoading"
                        >{{ uploadText }}
                      </el-button>
                      <div class="trigger-tag">
                        <el-alert
                          title="请注意：文件名称不要使用英文逗号。"
                          type="warning"
                          show-icon
                          :closable="false"
                        ></el-alert>
                      </div>
                    </el-upload>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="table-main-item">
            <template v-for="(elem, index) in group">
              <div v-if="elem.length > 0" class="table-box" :key="index">
                <table
                  class="table tr-bg relative table-item"
                  v-for="(item, i) in group[index]"
                  :key="item.job_id"
                >
                  <tbody>
                    <tr class="tr">
                      <td class="td">
                        <el-tag type="primary" effect="dark">{{
                          group[index][i].project_name
                        }}</el-tag>
                        <span style="margin-left: 10px">应用</span>
                      </td>
                      <td colspan="3">
                        <span class="job-name">{{ group[index][i].name }}</span>
                        <span class="tag-group">
                          <el-tag type="primary" effect="dark"
                            >发布批次-{{ index + 1 }}</el-tag
                          >
                        </span>
                      </td>
                    </tr>

                    <tr
                      class="tr"
                      v-if="
                        group[index][i].parameters.hasOwnProperty('file_path')
                      "
                    >
                      <td class="td">更新文件</td>
                      <td colspan="3">
                        <!-- <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder='应用文件下载路径（file_path）' v-model="group[index][i].parameters.file_path" size="small"></el-input> -->
                        <el-input
                          placeholder="应用文件下载路径（file_path）"
                          v-model.trim="group[index][i].parameters.file_path"
                          size="small"
                        ></el-input>
                      </td>
                    </tr>

                    <!-- add 流程系统应用发布增加回滚模块 2021-12-13 -->
                    <tr
                      class="tr"
                      v-if="
                        group[index][i].parameters.hasOwnProperty('canRollback')
                      "
                    >
                      <td class="td">
                        <span
                          class="tag"
                          v-if="
                            group[index][i].parameters.canRollback === '支持'
                          "
                          >*</span
                        >回滚设置
                      </td>
                      <td>
                        <!-- <div v-if="appMsg[group[index][i].job_id + '']" style="margin-bottom:8px;">
                          <el-alert :title="appMsg[group[index][i].job_id + '']" type="warning" show-icon :closable="false">
                          </el-alert>
                        </div> -->
                        <el-radio-group
                          v-model="group[index][i].parameters.canRollback"
                          style="width: 100%"
                          size="small"
                          @change="changeRollback(group[index][i].parameters)"
                        >
                          <el-radio
                            style="margin-top: 7px"
                            label="支持"
                            value="yes"
                          ></el-radio>
                          <div
                            style="
                              display: inline-block;
                              float: right;
                              width: calc(100% - 100px);
                            "
                          >
                            <el-input
                              v-model.trim="
                                group[index][i].parameters.rollback_ver
                              "
                              placeholder="请输入回滚commitid"
                              style="display: inline-block; width: calc(100%)"
                              size="small"
                              :disabled="
                                group[index][i].parameters.canRollback !==
                                '支持'
                              "
                            ></el-input>
                            <!-- <el-button style="display:inline-block;float:right;" type="primary" size="small" :disabled="group[index][i].parameters.loadVer" @click="handleRollbackVer(index, i, group[index][i])">{{group[index][i].parameters.loadVer ? '正在' : ''}}{{group[index][i].parameters.rollback_ver ? '重新获取版本号' : '获取版本号'}}</el-button> -->
                          </div>
                          <div style="height: 1px; clear: both"></div>
                          <el-radio label="不支持" value="no"></el-radio>
                        </el-radio-group>
                      </td>
                    </tr>

                    <tr class="tr">
                      <!-- add 2022-01-07  -->
                      <td class="td"><span class="tag">*</span>commitid</td>
                      <td colspan="3">
                        <el-input
                          placeholder="请输入commitid"
                          v-model.trim="group[index][i].parameters.commitid"
                          size="small"
                        ></el-input>
                      </td>
                    </tr>

                    <tr
                      class="tr"
                      v-if="
                        group[index][i].parameters.hasOwnProperty(
                          'check_commit'
                        )
                      "
                    >
                      <td class="td">是否关闭检测</td>
                      <td>
                        <el-select
                          v-model="group[index][i].parameters.check_commit"
                          size="small"
                        >
                          <el-option label="是" value="yes"></el-option>
                          <el-option label="否" value="no"></el-option>
                        </el-select>
                        <span style="margin-left: 10px"
                          >是否关闭检测：预发更新记录</span
                        >
                      </td>
                    </tr>

                    <tr
                      class="tr"
                      v-if="group[index][i].parameters.hasOwnProperty('isssr')"
                    >
                      <td class="td">是否部署(ssr)</td>
                      <td>
                        <el-select
                          v-model="group[index][i].parameters.isssr"
                          size="small"
                        >
                          <el-option label="是" value="yes"></el-option>
                          <el-option label="否" value="no"></el-option>
                        </el-select>
                      </td>
                    </tr>

                    <el-tooltip
                      effect="dark"
                      content="删除此项"
                      placement="top"
                    >
                      <div
                        class="delete-icon"
                        @click="handleDeleItem(index, i)"
                      >
                        <i class="el-icon-circle-close"></i>
                      </div>
                    </el-tooltip>
                  </tbody>
                </table>
              </div>
            </template>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-dialog
      title="设置应用发布批次(顺序)"
      :visible.sync="dialogStatus"
      center
      width="35%"
    >
      <div>
        <div class="plus-outline">
          <font class="font"
            >请确认好发布批次顺序，发布会按照这个顺序，逐次发布</font
          >
          <el-button
            type="primary"
            size="small"
            icon="el-icon-circle-plus-outline"
            @click="handleAddGroup"
            >增加更多批次
          </el-button>
        </div>

        <table class="table">
          <tbody>
            <tr class="tr">
              <td class="td td-width">应用名称</td>
              <td>{{ job_name }}</td>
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
                    <el-radio
                      v-for="item in appOptions"
                      :label="item.id"
                      :key="item.id"
                      >{{ item.name }}</el-radio
                    >
                  </el-radio-group>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button
          type="info"
          size="small"
          icon="el-icon-close"
          @click="handleCloseChange"
          >关 闭
        </el-button>
        <el-button
          type="primary"
          size="small"
          icon="el-icon-check"
          v-preventMultiClick
          @click="handleSeparateGroup"
          >确 定</el-button
        >
      </div>
    </el-dialog>

    <!-- 针对无需回滚 -->
    <el-dialog
      title="不支持回滚二次确认"
      :visible.sync="rollback.dialog"
      center
      width="600px"
    >
      <div>
        <font style="font-size: 20px; font-weight: 700; color: #ff4d4f"
          >确认本次发布的应用不支持回滚。</font
        >
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button
          type="info"
          size="small"
          icon="el-icon-close"
          @click="rollback.dialog = false"
          >取消</el-button
        >
        <el-button
          v-if="rollback.releaseWait > 0"
          type="primary"
          size="small"
          icon="el-icon-check"
          disabled
          >发布{{ `(${rollback.releaseWait})` }}</el-button
        >
        <el-button
          v-else
          type="primary"
          size="small"
          icon="el-icon-check"
          @click="release(true)"
          >发布</el-button
        >
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { parseTime } from "@/utils/validate";
import commonStartFieldsMixin from "./commonStartFieldsMixin";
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
    header: String,
  },
  data() {
    return {
      iTime: null,
      uploadText: "选取文件",
      uploadIcon: "el-icon-paperclip",
      uploadLoading: false,
      title: "",
      disabled: false,
      form: {
        projectName: { id: "projectName", name: "项目名称", value: "ZF" },

        releaseType: { id: "releaseType", name: "发布类型", value: "常规发布" },

        category: { id: "category", name: "依赖业务", value: "" },

        environment: { id: "environment", name: "上线环境", value: "生产环境" },

        releaseTime: {
          id: "releaseTime",
          name: "上线时间",
          value: this.defaultTime(),
        },

        repository: { id: "repository", name: "仓库地址", value: "" },

        codeBranch: { id: "codeBranch", name: "代码分支", value: "" },

        onlineVersion: { id: "onlineVersion", name: "上线版本", value: "" },

        onlineMD5: { id: "onlineMD5", name: "MD5", value: "" },

        rollbackVersion: { id: "rollbackVersion", name: "回滚版本", value: "" },

        rollbackMD5: { id: "rollbackMD5", name: "MD5", value: "" },

        updateContent: { id: "updateContent", name: "更新内容", value: "" },

        sqlUpdate: { id: "sqlUpdate", name: "SQL更新", value: false },

        configUpdate: {
          id: "configUpdate",
          name: "配置文件更新",
          value: false,
        },

        affectScope: { id: "affectScope", name: "影响范围", value: "" },

        rollbackInstructions: {
          id: "rollbackInstructions",
          name: "回滚说明",
          value: "",
        },

        releaseProcess: { id: "releaseProcess", name: "发布流程", value: "" },

        mainBusiness: {
          id: "mainBusiness",
          name: "是否主线业务",
          value: false,
        },

        needTest: { id: "needTest", name: "是否需要测试", value: false },

        upload: { id: "upload", name: "SQL脚本", value: "" },

        ifUploadJT: { id: "ifUploadJT", name: "截图审批", value: false },

        sourceRemark: { id: "sourceRemark", name: "备注", value: "" },

        application: {
          id: "application",
          name: "发布应用",
          children: [],
          account_data: [],
          job_status: true,
        },
      },
      activeNames: ["1", "2", "3"],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        },
        shortcuts: [
          {
            text: "20分钟后",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.setMinutes(date.getMinutes() + 20));
              picker.$emit("pick", date);
            },
          },
          {
            text: "凌晨1点",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
              date.setTime(date.setHours(1, 0, 0, 0));
              picker.$emit("pick", date);
            },
          },
          {
            text: "凌晨3点",
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
              date.setTime(date.setHours(3, 0, 0, 0));
              picker.$emit("pick", date);
            },
          },
        ],
      },
      temp: {
        jobsBaking: false,
      },
      // 发布批次相关 2022-07-07
      appClass: 0,
      appMsg: {
        // 用于app处理时候的问题显示 2022-07-07
      },
      group: [[]],
      dialogStatus: false,
      job_id: "",
      job_name: "",
      appOptions: [
        {
          name: "发布批次-1",
          id: 0,
        },
      ],
      rollback: {
        // 不支持回滚相关 2022-07-07
        releaseWait: 10, // 特殊情况发布等待时间
        dialog: false, // 确认窗体
      },
    };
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
    this.handleChangeEnvronment(this.form.environment.value);
  },

  methods: {
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach((item) => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            if (that.form[key].arr && item.arr) {
              that.form[key].arr = item.arr;
            }
            that.form[key].value = item.value;
          }
        }
      });
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.releaseTime.value = parseTime(value, "{y}-{m}-{d} {h}:{i}:{s}");
    },

    /** 默认时间 */
    defaultTime() {
      const date = new Date();
      date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
      date.setTime(date.setHours(1, 0, 0, 0));
      return parseTime(date, "{y}-{m}-{d} {h}:{i}:{s}");
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }
      let formData = new FormData();
      formData.append("title", that.title);
      formData.append("processDefinitionId", that.modelId);
      formData.append("formKey", that.formKey);
      formData.append("modelKey", that.modelKey);
      formData.append("userId", that.userId);
      formData.append("detail", JSON.stringify(contValue));
      that
        .$putFormData(that.baseURL + that.site.addDraftProcess, formData)
        .then((res) => {
          if (res.code == 0) {
            that.$message.success("保存草稿成功! 请稍后在草稿箱查看编辑。");
          } else {
            that.$message.error(res.msg);
          }
        })
        .catch((err) => {
          that.$message.error(err);
        });
    },
    handleChangeEnvronment(value) {
      console.log(` handleChangeEnvronment [${value}] ... `);
      this.group = [[]];
      let env = "";
      switch (value) {
        case "生产环境":
          env = "PRD";
          break;
        case "预发环境":
          env = "UAT";
          break;
        case "生产灰度":
          env = "PRODGAY";
          break;
        case "预发灰度":
          env = "UATGAY";
          break;
        case "压测环境":
          env = "UAT02";
          break;
        default:
          that.$message.error(`环境选择存在问题...`);
          return;
      }
      this.getProjects(env);
    }, // handleChangeEnvronment
    /**
     * 新增获取项目
     * 2022-07-07
     */
    getProjects(env) {
      this.job_id = "";
      let arr = [];
      this.form.application.account_data = [];
      let that = this;
      that.temp.jobsBaking = true;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "publish-new-java",
          url: `/publish/jenkinsJob/queryOaSameJob?env=${env}&projects=${this.form.projectName.value}`,
        })
        .then((res) => {
          that.temp.jobsBaking = false;
          if (res.code === 0 && res.object) {
            let res_obj = JSON.parse(res.object);
            if (res_obj && res_obj.data && res_obj.data.forEach) {
              // add 2021-12-08 增加该容错判定
              console.log(" res_obj.data >> ", res_obj.data);
              let d = {};
              res_obj.data.forEach((e) => {
                d = {
                  project_name: e.projectName
                    ? e.projectName
                    : e.account__project__name,
                  env: e.environment ? e.environment : e.account__env,
                  job_id: e.jobId ? e.jobId : e.id,
                  name: e.jobName ? e.jobName : e.name,
                  parameters: {},
                };
                // let parameters = e.parameters;
                // if (parameters.parameterDefinitions && parameters.parameterDefinitions.length) {
                //   parameters = parameters.parameterDefinitions;
                // }
                // e.parameters.forEach(s => {
                if (e.parameters) {
                  if (typeof e.parameters === "string") {
                    e.parameters = JSON.parse(e.parameters);
                  }
                  e.parameters.forEach((ite) => {
                    if (
                      ite.parameterDefinitions &&
                      ite.parameterDefinitions.forEach
                    ) {
                      // 新版数据 2022-01-05
                      ite.parameterDefinitions.forEach((s) => {
                        if (s.name == "hosts") {
                          if (
                            !s.defaultParameterValue ||
                            !s.defaultParameterValue.value ||
                            (s.defaultParameterValue.value + "").length < 4
                          ) {
                            s.defaultParameterValue = "";
                            d["no_hosts"] = true;
                          } else {
                            if (!Array.isArray(s.defaultParameterValue.value)) {
                              s.defaultParameterValue.value =
                                s.defaultParameterValue.value.split(",");
                            }
                            let defVal = s.defaultParameterValue.value;
                            for (let dvInd in defVal) {
                              let dv = defVal[dvInd];
                              while (dv.startsWith('"') || dv.startsWith("'")) {
                                dv = dv.substring(1);
                              }
                              while (dv.endsWith('"') || dv.endsWith("'")) {
                                dv = dv.substring(0, dv.length - 1);
                              }
                              defVal[dvInd] = dv;
                            }
                            s.defaultParameterValue.value = defVal;
                          }
                        }
                        d.parameters[s.name] =
                          s.defaultParameterValue &&
                          s.defaultParameterValue.value
                            ? s.defaultParameterValue.value
                            : "";
                        // d.parameters['canRollback'] = '支持'; // add 2022-01-05
                        // d.parameters['rollback_ver'] = ''; // add 2022-01-05
                      });
                    } else {
                      let s = ite;
                      if (s.name == "hosts") {
                        if (
                          !s.defaultParameterValue ||
                          !s.defaultParameterValue.value ||
                          (s.defaultParameterValue.value + "").length < 4
                        ) {
                          s.defaultParameterValue = "";
                          d["no_hosts"] = true;
                        } else {
                          if (!Array.isArray(s.defaultParameterValue.value)) {
                            s.defaultParameterValue.value =
                              s.defaultParameterValue.value.split(",");
                          }
                          let defVal = s.defaultParameterValue.value;
                          for (let dvInd in defVal) {
                            let dv = defVal[dvInd];
                            while (dv.startsWith('"') || dv.startsWith("'")) {
                              dv = dv.substring(1);
                            }
                            while (dv.endsWith('"') || dv.endsWith("'")) {
                              dv = dv.substring(0, dv.length - 1);
                            }
                            defVal[dvInd] = dv;
                          }
                          s.defaultParameterValue.value = defVal;
                        }
                      }
                      d.parameters[s.name] =
                        s.defaultParameterValue && s.defaultParameterValue.value
                          ? s.defaultParameterValue.value
                          : "";
                      // d.parameters['canRollback'] = '支持'; // add 2021-12-13
                      // d.parameters['rollback_ver'] = ''; // add 2021-12-17
                    }
                  });
                }
                d.parameters["canRollback"] = "支持"; // add 2022-06-28
                d.parameters["rollback_ver"] = ""; // add 2022-06-28
                arr.push(d);
              });
            } else {
              that.$message.error(
                "获取到ZF项目数据结果有问题，请联系管理员..."
              );
            }
          } else {
            that.$message.error("获取到ZF项目数据有问题，请联系管理员...");
          }
          that.form.application.account_data = arr;
          // let res_obj = JSON.parse(res.object);
        })
        .catch((err) => {
          that.temp.jobsBaking = false;
          that.$message.error(
            "获取ZF项目数据失败，请重进页面，或联系管理员..."
          );
        });
    }, // getProjects

    /**
     * 变更发布等待时间
     * add 2022-07-07
     */
    changeReleaseWait() {
      // console.log(` changeReleaseWait ... `);
      if (this.rollback.releaseWait > 0) {
        const that = this;
        setTimeout(() => {
          that.rollback.releaseWait--;
          that.changeReleaseWait();
        }, 1000);
      }
    }, // changeReleaseWait

    /** 发布 */
    release(must) {
      let that = this;
      if (!that.title) {
        that.$message.warning("请输入流程标题");
        return;
      }
      if (!that.form.projectName.value) {
        that.$message.warning("请选择" + that.form.projectName.name);
        return;
      }
      // that.form.category.value = that.form.category.arr.join("、");
      // if (!that.form.category.value) {
      //   that.$message.warning('请选择' + that.form.category.name);
      //   return;
      // }
      if (!that.form.environment.value) {
        that.$message.warning("请选择" + that.form.environment.name);
        return;
      }
      // if (!that.form.repository.value) {
      //   that.$message.warning('请输入' + that.form.repository.name);
      //   return;
      // }
      // if (!that.form.codeBranch.value) {
      //   that.$message.warning('请输入' + that.form.codeBranch.name);
      //   return;
      // }

      // 以下应用相关 2022-07-07
      that.group = that.group.filter(function (item) {
        return item.length > 0;
      });

      let hasEmpComm = false;
      let needVer = "";
      let hasNoVer = true;
      // 发布应用判定
      that.group.forEach((elem,index) => {
        if (hasEmpComm || needVer) {
          return;
        }
        elem.forEach((item) => {
          if (hasEmpComm || needVer) {
            return;
          }
          item.pici = index + 1
          if (!item.parameters.commitid) {
            // add 2022-01-07
            hasEmpComm = true;
            return;
          }
          item.parameters.commitid = item.parameters.commitid.trim();
          if (!item.parameters.commitid) {
            hasEmpComm = true;
            return;
          }
          // 仅针对ZF，多一个version处理
          item.parameters.version = item.parameters.commitid;
          if (!item.parameters.canRollback) {
            // add 2022-01-09
            needVer = item.name;
            return;
          }
          if (
            item.parameters.canRollback !== "不支持" &&
            !item.parameters.rollback_ver
          ) {
            // add 2022-01-09
            needVer = item.name;
            return;
          }
          if (item.parameters.canRollback === "支持") {
            // 一个支持就不显示弹窗
            hasNoVer = false;
          }
          Object.keys(item.parameters).forEach((key) => {
            if (key == "hosts") {
              if (!item.parameters[key]) {
                item.parameters[key] = "";
              } else if (!item.parameters[key] instanceof Array) {
                item.parameters[key] = item.parameters[key].split(",");
              }
            }
            item.parameters[key] = item.parameters[key]
              ? item.parameters[key]
              : "";
          });
        });
      });
      if (hasEmpComm) {
        that.$message.warning("请输入发布批次的commitid");
        return;
      }
      if (needVer) {
        that.$message.warning(`应用:${needVer}，还未输入到回滚commitid。`);
        return;
      }

      that.form.application.children = that.group;

      if (that.form.application.children.length == 0) {
        that.group = [[]];
        that.$message.warning("请选择" + that.form.application.name);
        return;
      }

      // 增加对是否回滚选择的判定 2022-07-07
      if (!must && hasNoVer) {
        // 回滚否情况
        that.rollback.releaseWait = 10;
        that.rollback.dialog = true;
        that.changeReleaseWait();
        return;
      } else {
        that.rollback.dialog = false;
      }

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {

        contValue.push(that.form[value]);
      }
      that.disabled = true;
      that
        .$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
          detail: JSON.stringify([contValue]),
          type: that.modelKey,
          userId: that.userId,
          title: that.title,
          // 草稿ID
          draftId: that.draftId,
        })
        .then((res) => {
          if (res.code == 0) {
            that.$message.success(res.msg);
            that.disabled = false;
            that.$emit("jump");
          } else {
            that.disabled = false;
            that.$message.error(res.msg);
          }
        })
        .catch((err) => {
          that.$message.error(err);
        });
    },

    /** 关闭窗口 */
    close() {
      this.$emit("refresh");
    },

    /** 多文件上传处理 */
    handleUpload() {
      let self = this;
      self.uploadLoading = true;
      self.uploadText = "上传中...";
      self.uploadIcon = "el-icon-loading";
      self.fileData = new FormData();
      self.$refs.upload.submit();

      let fileRun = true;
      let fileList = self.fileData.getAll("file");
      fileList.forEach((item) => {
        if (/.*[,].*/.test(item.name)) {
          fileRun = false;
        }
      });
      if (!fileRun) {
        this.$message.warning(
          "请注意：文件名称不要使用英文逗号，请在上传列表中删除，修改名称后重新上传。"
        );
        return;
      }

      let config = {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      };
      self
        .$postUpload(
          self.baseURL + self.site.multiUpload,
          self.fileData,
          config
        )
        .then((res) => {
          if (res.code == 0) {
            let data = res.object;
            if (data.length != 0) {
              self.form.upload.files = [];
              for (let i = 0; i < data.length; i++) {
                if (data[i].result) {
                  self.$message.error(
                    data[i].result +
                      "，请在上传列表中删除后尝试重新上传或联系管理员。"
                  );
                } else {
                  self.form.upload.files.push({
                    value: data[i].fileName,
                    link: data[i].filePath,
                  });
                  setTimeout(() => {
                    self.$message.success(
                      "上传文件成功" + "：" + data[i].fileName
                    );
                  }, 500);
                }
              }
              self.uploadText = "选取文件";
              self.uploadIcon = "el-icon-paperclip";
              self.uploadLoading = false;
            } else {
              self.form.upload.files = [];
              self.$message.info("上传0个文件");
              self.uploadText = "选取文件";
              self.uploadIcon = "el-icon-paperclip";
              self.uploadLoading = false;
            }
          } else {
            self.$message.error(res.msg);
          }
        });
    },
    uploadFile(file) {
      this.fileData.append("file", file.file);
    },
    handleUploadChang(file) {
      clearTimeout(this.iTime);
      this.iTime = setTimeout(this.handleUpload, 500);
    },
    handleUploadRemove(file, fileList) {
      this.handleUpload();
    },
    // 新增独立应用发布，主要代码来自bwForm add 2022-07-07

    /** 选择应用时设置分组 */
    handleChangeAccountName(value) {
      let canContinue = true;
      let name = "";
      this.form.application.account_data.forEach((elem) => {
        if (elem.job_id == value) {
          if (elem.no_hosts) {
            // add 2022-06-28
            // 特殊情况不能继续
            name = elem.name;
            canContinue = false;
            return true;
          }
          let eleName = elem.name;
          if (
            eleName.endsWith("_fat") ||
            eleName.endsWith("_pro") ||
            eleName.endsWith("_uat")
          ) {
            eleName = eleName.substring(0, eleName.length - 4);
          } else if (eleName.endsWith("_uat02")) {
            eleName = eleName.substring(0, eleName.length - 6);
          }
          this.job_name = eleName;
        }
      });
      if (!name) {
        // 二次验证 2022-06-28
        // 这里只有后端组
        this.form.application.account_data.forEach((elem) => {
          if (
            elem.name === this.job_name ||
            elem.name === this.job_name + "_fat" ||
            elem.name === this.job_name + "_pro" ||
            elem.name === this.job_name + "_uat" ||
            elem.name === this.job_name + "_uat02"
          ) {
            if (elem.no_hosts) {
              // add 2022-06-28
              // 特殊情况不能继续
              name = elem.name;
              canContinue = false;
              return true;
            }
          }
        });
      }
      if (canContinue) {
        this.dialogStatus = true;
      } else {
        this.job_id = "";
        // 并且报错
        this.$message.warning(
          `应用:${name} 主机参数：hosts为空，请在发布系统重新同步相关应用后再申请`
        );
      }
    },

    /** 添加分组 */
    handleAddGroup() {
      let group = [];
      this.group.push(group);
      this.appOptions.push({
        name: "发布批次-" + this.group.length,
        id: this.group.length - 1,
      });
    },

    /** 选择应用 */
    handleSeparateGroup() {
      // '后端组'
      this.getRearEndApplication();
    },

    /** 取消选择 */
    handleCloseChange() {
      this.job_id = "";
      this.dialogStatus = false;
    },

    /** 选择后端应用 */
    getRearEndApplication() {
      let valve = true;
      if (this.group[this.appClass]) {
        this.group[this.appClass].forEach((elem) => {
          if (elem.job_id == this.job_id) {
            valve = false;
          }
        });
      }

      if (this.group[this.appClass] && this.group[this.appClass].length >= 10) {
        this.$message.warning("当前批次最多10个应用");
        return;
      }

      if (!valve) {
        this.$message.warning("需要重复发布的应用，请添加到不同的发布批次中。");
        return;
      }

      this.form.application.account_data.forEach((elem) => {
        if (
          elem.name === this.job_name ||
          elem.name === this.job_name + "_fat" ||
          elem.name === this.job_name + "_pro" ||
          elem.name === this.job_name + "_uat" ||
          elem.name === this.job_name + "_uat02"
        ) {
          // change 2021-12
          const item = JSON.parse(JSON.stringify(elem));
          const len = this.group[this.appClass].length;
          this.group[this.appClass].push(item);
          // this.handleRollbackVer(this.appClass, len, item); // 暂时不要 2022-07-07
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
      that.$set(info.parameters, "loadVer", true);
      // /configuration/api?code=publish-new-java&url=/publish/rollback/getVersionNo?
      this.$get(this.baseURL + this.site.getConfiguration, {
        code: "publish-new-java",
        url: `/publish/rollback/getVersionNo?appName=${name}&project=ZF&env=${info.env}`,
      }).then((res) => {
        // console.log(res);
        if (res && res.object && typeof res.object === "string") {
          res = JSON.parse(res.object);
        }
        // delete that.group[num][index].parameters.loadVer;
        info.parameters.loadVer = false;
        setTimeout(() => {
          delete info.parameters.loadVer;
        }, 1000);
        // debugger
        let hasErr = false;
        if (res && res.data) {
          that.group[num][index].parameters.rollback_ver = res.data;
          if (!that.group[num][index].parameters.canRollback) {
            that.group[num][index].parameters.canRollback = "支持";
          }
          // console.log(JSON.stringify(that.group[num][index]));
        } else if (res.mesg || res.msg) {
          // that.appMsg[that.group[num][index].name] = res.message;
          that.$set(
            that.appMsg,
            that.group[num][index].job_id + "",
            res.mesg ? res.mesg : res.msg
          );
          hasErr = true;
          that.$message.warning(
            info.project_name + ":" + info.name + ":" + res.mesg
              ? res.mesg
              : res.msg
          );
        } else {
          // that.appMsg[that.group[num][index].name] = '请求出现问题';
          that.$set(
            that.appMsg,
            that.group[num][index].job_id + "",
            "网络异常，请再次点击获取版本号"
          );
          hasErr = true;
          that.$message.warning(
            info.project_name +
              ":" +
              info.name +
              ":网络异常，请再次点击获取版本号"
          );
        }
        if (!hasErr) {
          that.$set(that.appMsg, that.group[num][index].job_id + "", "");
        }
      });
    }, // handleRollbackVer

    /**删除应用 */
    handleDeleItem(num, index) {
      this.group[num].splice(index, 1);
    },

    changeRollback(data) {
      if (data.canRollback !== "支持") {
        data.rollback_ver = "";
      }
    }, // changeRollback
  },
};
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
.table-box {
  padding: 10px;
  border: 1px solid #dfe6ec;
  background-color: #eef1f6;
}

.table-box + .table-box {
  margin-top: 20px;
}
</style>
