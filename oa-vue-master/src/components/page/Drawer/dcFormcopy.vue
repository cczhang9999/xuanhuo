<template>
  <div class="drawer-body">
    <!-- DC-ebpay应用发布流程 -->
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
                  <td class="td"><span class="tag">*</span>发布类型</td>
                  <td colspan="3">
                    <el-radio-group
                      v-model="form.releaseType.value"
                      @change="handleChangeReleaseType"
                    >
                      <el-radio label="常规发布">常规发布</el-radio>
                      <el-radio label="紧急发布">紧急发布</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>项目名称</td>
                  <td>
                    <el-select
                      v-model="form.projectName.value"
                      class="select-width"
                      size="small"
                      placeholder="请选择项目名称"
                      @change="handleChangeProjectName"
                    >
                      <el-option label="EBPAY" value="EBPAY"> </el-option>
                    </el-select>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>上线环境</td>
                  <td colspan="3">
                    <el-radio
                      v-model="form.environment.value"
                      :disabled="temp.jobsBaking"
                      label="预发环境"
                      >预发环境</el-radio
                    >
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td">
                    <span class="tag">*</span>发布应用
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
                      placeholder="请先选择环境"
                      filterable
                      multiple
                      @change="handleChangeAccountName"
                    >
                      <el-option
                        v-for="(item,index) in form.application.account_data"
                        :key="index"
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
                <tr class="tr">
                  <td class="td">备注</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      placeholder="请输入备注"
                      v-model="form.sourceRemark.value"
                    >
                    </el-input>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-col>

        <el-col :span="12">
          <div class="table-main-item">
            <template v-for="(elem, index) in group">
              <div v-if="elem.length > 0" class="table-box" :key="index">
                <table
                  class="table tr-bg relative table-item"
                  v-for="(item, i) in group[index]"
                  :key="i"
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
                        <el-input
                          placeholder="应用文件下载路径（file_path）"
                          v-model.trim="group[index][i].parameters.file_path"
                          size="small"
                        ></el-input>
                      </td>
                    </tr>
                    <tr
                      class="tr"
                      v-if="
                        group[index][i].parameters.hasOwnProperty('gitBranch')
                      "
                    >
                      <td class="td"><span class="tag">*</span>git分支</td>
                      <td>
                        <el-input
                          placeholder="git分支"
                          v-model.trim="group[index][i].parameters.gitBranch"
                          size="small"
                        ></el-input>
                      </td>
                    </tr>

                    <tr class="tr">
                      <td class="td">
                        <span class="tag">*</span>check_commitID
                      </td>
                      <td colspan="3">
                        <el-input
                          placeholder="请输入check_commitID"
                          v-model.trim="
                            group[index][i].parameters.check_commitID
                          "
                          size="small"
                        ></el-input>
                      </td>
                    </tr>
                    <tr class="tr">
                      <td class="td">备注</td>
                      <td colspan="3">
                        <el-input
                          placeholder="请输入备注"
                          v-model.trim="group[index][i].parameters.remark"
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
        projectName: { id: "projectName", name: "项目名称", value: "EBPAY" },
        releaseType: { id: "releaseType", name: "发布类型", value: "常规发布" },
        environment: { id: "environment", name: "上线环境", value: "预发环境" },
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
      dcEbpayRelease: [],
      branchDisabled: true,
    };
  },
  computed: {},
  watch: {},
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
    this.handleChangeEnvronment('预发环境')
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
      this.group = [[]];
      // 切换时候重置数据
      this.form.application.account_data = [];
      let env = "";
      // this.branchDisabled = true
      switch (value) {
        case "生产环境":
          env = "PRD";
          this.branchDisabled =
            this.form.releaseType.value == "紧急发布" ? false : true;
          break;
        case "预发环境":
          env = "UAT";
          this.branchDisabled = false;
          break;
        case "压测环境":
          env = "UAT02";
          break;
        case "生产灰度":
          env = "PRODGAY";
          break;
        case "预发灰度":
          env = "UATGAY";
          break;
        default:
          that.$message.error(`环境选择存在问题...`);
          return;
      }

      this.getdcEbpayRelease('UAT');
    },
    handleChangeReleaseType(value) {
      if (value == "常规发布" && this.form.environment.value == "生产环境") {
        this.branchDisabled = true;
        this.group.forEach((e) => {
          e.forEach((j) => {
            // j.parameters.gitBranch = this.dcEbpayRelease[0].value
          });
        });
      } else if (
        value == "紧急发布" &&
        this.form.environment.value == "生产环境"
      ) {
        this.branchDisabled = false;
      }
    },
    /**
     * 新增获取项目
     * 2022-07-07
     */
    getProjects(env) {
      this.job_id = "";
      let arr = [];
      this.form.application.account_data = [];
      let that = this;
      let url = `/publish/jenkinsJob/queryOaSameJob?env=${env}&projects=EBPAY&jobName=KOIPAY&includeFlag=2`;
      if (that.form.projectName.value == "KOIPAY") {
        url = `/publish/jenkinsJob/queryOaSameJob?env=${env}&projects=EBPAY&jobName=KOIPAY&includeFlag=1`;
      }
      that.temp.jobsBaking = true;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "publish-new-java",
          url: url,
        })
        .then((res) => {
          that.temp.jobsBaking = false;
          if (res.code === 0 && res.object) {
            let res_obj = JSON.parse(res.object);
            if (res_obj && res_obj.data && res_obj.data.forEach) {
              // add 2021-12-08 增加该容错判定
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
                        if (s.name == "gitBranch") {
                          d.parameters["gitBranch"] = "origin/uat";
                        }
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
                      if (s.name == "gitBranch") {
                        d.parameters["gitBranch"] = "origin/uat";
                      }
                    }
                  });
                }

                d.parameters["remark"] = "";
                arr.push(d);
              });
            } else {
              that.$message.error(
                "获取到EBPAY项目数据结果有问题，请联系管理员..."
              );
            }
          } else {
            that.$message.error("获取到EBPAY项目数据有问题，请联系管理员...");
          }
          that.form.application.account_data = arr;
        })
        .catch((err) => {
          that.temp.jobsBaking = false;
          that.$message.error(
            "获取EBPAY项目数据失败，请重进页面，或联系管理员..."
          );
        });
    },
    /** 获取发布地址 */
    getdcEbpayRelease(env) {
      let that = this;
      that
        .$get(that.baseURL + that.site.basicConfigCode, {
          code:
            that.form.projectName.value == "EBPAY"
              ? "dcEbpayReleaseProcess_git"
              : "dcKoipayReleaseProcess_git",
        })
        .then((res) => {
          let obj = [];
          res.object.forEach((elem, number) => {
            obj.push({
              value: elem.value || elem.baseName,
              label: elem.value || elem.baseName,
            });
          });
          this.dc_app_release = obj;
          this.getProjects(env);
        });
    },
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

      if (!that.form.environment.value) {
        that.$message.warning("请选择" + that.form.environment.name);
        return;
      }

      that.group = that.group.filter(function (item) {
        return item.length > 0;
      });
      let project_name = [];
      let hasEmpComm = false;
      let needVer = "";
      let hasNoVer = true;
      // 发布应用判定
      that.group.forEach((elem) => {
        if (hasEmpComm || needVer) {
          return;
        }
        elem.forEach((item) => {
          if (hasEmpComm || needVer) {
            return;
          }
          if (!item.parameters.check_commitID) {
            // add 2022-01-07
            hasEmpComm = true;
            return;
          }
          item.parameters.check_commitID =
            item.parameters.check_commitID.trim();
          if (!item.parameters.check_commitID) {
            hasEmpComm = true;
            return;
          }

          project_name.push(item.project_name);
          Object.keys(item.parameters).forEach((key) => {
            if (key == "node_list") {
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
        that.$message.warning("请输入发布批次的check_commitID");
        return;
      }
      // if (needVer) {
      //   that.$message.warning(`还未获取到回滚用版本号。`);
      //   return;
      // }

      that.form.application.children = that.group;

      if (that.form.application.children.length == 0) {
        that.group = [[]];
        that.$message.warning("请选择" + that.form.application.name);
        return;
      }

      if (!must && hasNoVer) {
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
      console.log(contValue,'contValuecontValue')
      return
      that.disabled = true;
      that
        .$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
          detail: JSON.stringify([contValue]),
          type: that.modelKey,
          userId: that.userId,
          title: that.title,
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
    /** 选择应用时设置分组 */
    handleChangeAccountName(value) {
      let canContinue = true;
      let name = "";
      this.form.application.account_data.forEach((elem) => {
        if (elem.job_id == value) {
          if (elem.no_hosts) {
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
        this.handleSeparateGroup();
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
      console.log(this.job_id)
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
        this.$message.warning("不能重复选择发布的应用");
        this.job_id = "";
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
          const item = JSON.parse(JSON.stringify(elem));
          const len = this.group[this.appClass].length;
          this.group[this.appClass].push(item);
        }
      });
      // this.job_id = "";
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
      let url = `/publish/rollback/getVersionNo?appName=${name}&project=EBPAY&env=${info.env}`;
      if (that.form.projectName.value == "KOIPAY") {
        url = `/publish/rollback/getVersionNo?appName=${name}&project=EBPAY&env=${info.env}&projectExt=KOIPAY`;
      }
      this.$get(this.baseURL + this.site.getConfiguration, {
        code: "publish-new-java",
        url: url,
      }).then((res) => {
        if (res && res.object && typeof res.object === "string") {
          res = JSON.parse(res.object);
        }
        console.log(res);
        info.parameters.loadVer = false;
        setTimeout(() => {
          delete info.parameters.loadVer;
        }, 1000);
        // debugger
        let hasErr = false;
        if (res && res.data) {
          that.group[num][index].parameters.rollback_ver = res.data;
          // if (!that.group[num][index].parameters.canRollback) {
          //   that.group[num][index].parameters.canRollback = '支持';
          // }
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
    },

    /**删除应用 */
    handleDeleItem(num, index) {
      this.group[num].splice(index, 1);
    },

    changeRollback(data) {
      if (data.canRollback !== "支持") {
        data.rollback_ver = "";
      }
    }, // changeRollback
    handleChangeProjectName() {
      let env = "";
      this.branchDisabled = true;
      switch (this.form.environment.value) {
        case "生产环境":
          env = "PRD";
          this.branchDisabled =
            this.form.releaseType.value == "紧急发布" ? false : true;
          break;
        case "预发环境":
          env = "UAT";
          this.branchDisabled = false;
          break;
        case "压测环境":
          env = "UAT02";
          break;
        default:
          return;
      }

      if (env) {
        this.getdcEbpayRelease(env);
      }
      this.group = [[]];
    },
  },
};
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
</style>
