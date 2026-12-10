<template>
  <div class="drawer-body dc-release-form">
    <el-row :gutter="10">
      <el-col :span="12">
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
            @click="submitForm"
            >发 布</el-button
          >
        </div>
      </el-col>
    </el-row>

    <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{ header }}</div>
            <table class="table table-width dc-release-table">
              <tbody>
                <tr>
                  <td class="td" style="width: 120px">
                    <span class="tag">*</span>流程标题
                  </td>
                  <td>
                    <el-input
                      placeholder="请输入标题"
                      v-model="ruleForm.title"
                    />
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>发布类型</td>
                  <td>
                    <el-radio-group v-model="ruleForm.releaseType">
                      <el-radio label="常规发布">常规发布</el-radio>
                      <el-radio label="紧急发布">紧急发布</el-radio>
                    </el-radio-group>
                  </td>
                </tr>
                <tr class="tr">
                  <!-- <td class="td"><span class="tag">*</span>项目名称</td>
                  <td>
                    <el-select
                      v-model="ruleForm.projectName"
                      class="select-width"
                      size="small"
                      placeholder="请选择项目名称"
                    >
                      <el-option label="EBPAY" value="EBPAY"> </el-option>
                    </el-select>
                  </td> -->
                  <td class="td"><span class="tag">*</span>项目名称</td>
                  <td>
                    <el-select v-model="ruleForm.projectName" class="select-width" size="small" @change="getProjects('UAT')"
                      :placeholder="`请选择项目名称`" filterable>
                      <el-option v-for="(item,index) in projectGrouList"  :label="item.baseName" :value="item.baseName"
                        :key="index"></el-option>
                    </el-select>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>上线环境</td>
                  <td>
                    <el-radio v-model="ruleForm.environment" label="预发环境"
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
                  <td>
                    <div style="margin-bottom: 8px">
                      <el-alert
                        title="请仔细确认您选择的应用，不需要发布的应用，请点击右侧的红X删除。"
                        type="warning"
                        show-icon
                        :closable="false"
                      >
                      </el-alert>
                    </div>
                    <div
                      style="
                        border: 1px solid #ccc;
                        border-radius: 4px;
                        padding: 0 10px;
                        display: flex;
                        flex-direction: column;
                      "
                    >
                      <div style="padding: 10px 0">
                        <el-input
                          placeholder="搜索发布应用"
                          v-model="jobName"
                          @input="inputJobName"
                          clearable
                        />
                      </div>
                      <div style="height: 200px;overflow-y: scroll;">
                        <div
                          style="
                            padding: 5px 0;
                            display: flex;
                            align-items: center;
                            justify-content: space-between;
                          "
                          v-for="(item, index) in jobList"
                          :key="index"
                        >
                          <el-checkbox
                            @change="changeJob($event, item)"
                            :label="item.jobName"
                            v-model="item.checked"
                          >
                          </el-checkbox>
                          <span>{{ item.projectName }}</span>
                        </div>
                      </div>
                    </div>
                  </td>
                </tr>
                <tr class="tr">
                  <td class="td">是否需要 DBA 支持</td>
                  <td>
                    <el-radio-group v-model="ruleForm.needDbaSupport">
                      <el-radio :label="true">是</el-radio>
                      <el-radio :label="false">否</el-radio>
                    </el-radio-group>
                  </td>
                </tr>
                <tr class="tr" v-if="ruleForm.needDbaSupport">
                  <td class="td"><span class="tag">*</span>数据库相关文档链接</td>
                  <td><el-input v-model="ruleForm.dbaDocumentUrl" placeholder="请输入完整的 http:// 或 https:// 文档链接" /></td>
                </tr>
                <tr class="tr">
                  <td class="td">是否有 nacos / xxljob / mq 变更</td>
                  <td>
                    <el-radio-group v-model="ruleForm.hasMiddlewareChange">
                      <el-radio :label="true">是</el-radio>
                      <el-radio :label="false">否</el-radio>
                    </el-radio-group>
                  </td>
                </tr>
                <tr class="tr" v-if="ruleForm.hasMiddlewareChange">
                  <td class="td"><span class="tag">*</span>变更 / 需求内容</td>
                  <td><el-input type="textarea" :autosize="{ minRows: 3 }" v-model="ruleForm.middlewareChangeContent" placeholder="请输入变更 / 需求内容，可附完整文档链接" /></td>
                </tr>
                <tr class="tr">
                  <td class="td" style="width: 120px">
                    <span class="tag"></span>备注
                  </td>
                  <td>
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 4 }"
                      placeholder="请输入备注"
                      v-model="ruleForm.remark"
                    />
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="table-main-item" v-if="rightList.length">
            <div
              v-for="(item, index) in rightList"
              :key="index"
              style="margin-bottom: 15px"
            >
              <table class="table tr-bg relative table-item">
                <tbody>
                  <tr v-for="(item1, index1) in item" :key="index1">
                    <td class="td" style="width: 150px">
                      <el-tag
                        type="primary"
                        v-if="item1.id == 'name'"
                        effect="dark"
                        >EBPAY</el-tag
                      >
                      <span
                        class="tag"
                        v-if="item1.id != 'remark' && item1.id != 'name'"
                        >*</span
                      >
                      {{ item1.name }}
                    </td>
                    <td>
                      <el-input
                        :placeholder="item1.name"
                        v-model="item1.value"
                      >
                      </el-input>
                    </td>
                  </tr>
                  <div class="delete-icon" @click="handleDeleItem(index, item)">
                    <i class="el-icon-circle-close"></i>
                  </div>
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
      ruleForm: {
        title: "",
        releaseType: "常规发布",
        projectName: "",
        environment: "预发环境",
        needDbaSupport: false,
        dbaDocumentUrl: "",
        hasMiddlewareChange: false,
        middlewareChangeContent: "",
        job_id: "",
        remark: "",
      },
      jobList: [],
      jobListData: [],
      rightList: [],
      disabled: false,
      jobName: "",
      groupName: "",
      projectGrouList:[]
    };
  },
  created() {
    
    this.getProjectGrouList();
  },
  methods: {
    updateParameterValue(item, value) {
      if (item.id === "gitBranch" || item.id === "checkCommitID") {
        item.value = String(value == null ? "" : value).trim();
      } else {
        item.value = value;
      }
    },
    getProjectGrouList(){
      this.$get(this.baseURL + this.site.basicConfigCode, {
                code: this.modelKey
            }).then((res) => {
                if (res && res.code == 0) {
                  const group = (res.object || [])[0];
                  this.projectGrouList = (group && group.children) || [];

                  const first = this.projectGrouList[0];
                  this.ruleForm.projectName = first ? first.baseName : "";
                  this.getProjects("UAT");
                }
            });
    },
    changeJob(val, obj) {
      if (val) {
        this.rightList.push([
          {
            id: "name",
            name: "应用",
            value: obj.jobName,
            projectName: obj.projectName,
            jobId: obj.jobId,
            actionType: obj.actionType,
          },
          {
            id: "gitBranch",
            name: "git分支",
            value: "origin/uat",
            jobId: obj.jobId,
          },
          {
            id: "checkCommitID",
            name: "check_commitID",
            value: "",
            jobId: obj.jobId,
          },
          {
            id: "remark",
            name: "备注",
            value: "",
            jobId: obj.jobId,
          },
        ]);
      } else {
        if (this.rightList.length) {
          let num = "";
          this.rightList.forEach((item, index) => {
            if (item.every((ele) => ele.jobId == obj.jobId)) {
              num = index;
            }
          });
          this.rightList.splice(num, 1);
        }
      }
    },
    handleDeleItem(index, obj) {
      let num = "";
      this.jobList.forEach((item, index) => {
        if (obj.every((ele) => ele.jobId == item.jobId)) {
          item.checked = false;
        }
      });
      this.rightList.splice(index, 1);
    },
    inputJobName(val) {
      this.jobList = this.jobListData.filter(
        (item) => item.jobName.indexOf(val) != -1
      );
    },
    getProjects(env) {
      let url = `/publish/jenkinsJob/queryOaSameJob?env=${env}&projects=${this.ruleForm.projectName}`;
      this.$get(this.baseURL + this.site.getConfiguration, {
        code: "publish-new-java",
        url: url,
      })
        .then((res) => {
          try {
            let obj = JSON.parse(res.object) || {};
            this.jobList = obj.data.map((item) => {
              let actionType = "";
              if (item.parameters) {
                let arr = JSON.parse(item.parameters) || [];
                arr.forEach((ele) => {
                  if (ele.name == "action_type" && ele.defaultParameterValue) {
                    actionType = ele.defaultParameterValue.value;
                  }
                });
              }
              return {
                jobName: item.jobName,
                projectName: item.projectName,
                jobId: item.jobId,
                checked: false,
                actionType: actionType,
              };
            });

            this.jobListData = JSON.parse(JSON.stringify(this.jobList));
          } catch (error) {
            this.$message.error("发布应用加载失败，请刷新页面重试");
          }
        })
        .catch(() => {
          this.$message.error("发布应用加载失败，请检查网络后重试");
        });
    },
    submitForm() {
      // 提交前再次清理，覆盖默认值或程序赋值，并在必填校验前执行。
      this.rightList.forEach((items) => {
        items.forEach((item) => {
          this.updateParameterValue(item, item.value);
        });
      });
      if (!this.ruleForm.title) return this.$message.error("请输入流程标题");
      if (this.ruleForm.needDbaSupport) {
        try {
          const url = new URL(this.ruleForm.dbaDocumentUrl);
          if (!['http:', 'https:'].includes(url.protocol) || !url.hostname) throw new Error('invalid URL');
        } catch (e) {
          return this.$message.error("请输入有效的数据库文档链接（http:// 或 https://）");
        }
      }
      if (this.ruleForm.hasMiddlewareChange && !this.ruleForm.middlewareChangeContent.trim())
        return this.$message.error("请输入 nacos / xxljob / mq 变更 / 需求内容");
      if (!this.rightList.length) return this.$message.error("请选择发布应用");
      for (let index = 0; index < this.rightList.length; index++) {
        if (!this.rightList[index][1].value)
          return this.$message.warning("第" + (index + 1) + "git分支未填写");
        if (!this.rightList[index][2].value)
          return this.$message.warning(
            "第" + (index + 1) + "check_commitID未填写"
          );
      }
      let arr = [];
      this.rightList.forEach((item) => {
        arr.push({
          job_id: item[0].jobId,
          name: item[0].value,
          project_name: item[0].projectName,
          env: "UAT",
          parameters: {
            check_commitID: item[2].value,
            action_type: item[0].actionType,
            gitBranch: item[1].value,
            remark: item[3].value,
          },
        });
      });
      let data = [
        { status: "申请详情" },
        {
          id: "releaseType",
          name: "发布类型",
          value: this.ruleForm.releaseType,
        },
        {
          id: "projectName",
          name: "项目名称",
          value: this.ruleForm.projectName,
        },
        {
          id: "environment",
          name: "上线环境",
          value: this.ruleForm.environment,
        },
        { id: "needDbaSupport", name: "是否需要 DBA 支持", value: this.ruleForm.needDbaSupport },
        { id: "dbaDocumentUrl", name: "数据库相关文档链接", value: this.ruleForm.needDbaSupport ? this.ruleForm.dbaDocumentUrl : "" },
        { id: "hasMiddlewareChange", name: "是否有 nacos / xxljob / mq 变更", value: this.ruleForm.hasMiddlewareChange },
        { id: "middlewareChangeContent", name: "变更 / 需求内容", value: this.ruleForm.hasMiddlewareChange ? this.ruleForm.middlewareChangeContent : "" },
        { id: "remark", name: "备注", value: this.ruleForm.remark },
        {
          id: "application",
          name: "发布应用",
          value: "",
          children: [arr],
        },
      ];

      this.disabled = true;
      this.$post(this.baseURL + this.site.taskStart + "/" + this.modelId, {
        detail: JSON.stringify([data]),
        type: this.modelKey,
        userId: this.userId,
        title: this.ruleForm.title,
      })
        .then((res) => {
          if (res.code == 0) {
            this.$message.success(res.msg);
            this.disabled = false;
            this.$emit("jump");
          } else {
            this.disabled = false;
            this.$message.error(res.msg);
          }
        })
        .catch((err) => {
          this.disabled = false;
          this.$message.error((err && err.message) || "发布失败，请稍后重试");
        });
    },
    //返回
    close() {
      this.$emit("refresh");
    },
  },
};
</script>

<style lang="scss" scoped>
@import "./drawer.scss";

.dc-release-table {
  table-layout: fixed;
  td:first-child {
    width: 120px;
    line-height: 20px;
    overflow-wrap: break-word;
  }
  .el-radio-group {
    display: inline-flex;
    align-items: center;
    min-height: 32px;
  }
}
</style>
