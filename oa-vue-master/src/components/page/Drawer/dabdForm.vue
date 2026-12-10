<template>
  <div class="drawer-body">
    <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="8">
          <div class="table-main-left">
            <div class="table-main-header-title">
              <el-row :gutter="10">
                <el-form
                  ref="dynamic-form"
                  :model="''"
                  label-width="80px"
                  :label-position="'right'"
                >
                  <el-col :span="12">
                    <el-form-item label="审批人员"> kkkjjnj </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="审批时间"> fdsfds </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="审批用时"> fdasfdsa </el-form-item>
                  </el-col>
                  <el-col :span="24">
                    <el-form-item>
                      <el-link
                        class="link-detail"
                        @click="dialogFormVisible = true"
                        >点击查看详情</el-link
                      >
                    </el-form-item>
                  </el-col>
                  <el-col :span="24">
                    <el-form-item label="备注">
                      <el-input
                        type="textarea"
                        :autosize="{ minRows: 2 }"
                        :placeholder="'请输入备注'"
                        v-model="form.sourceRemark.value"
                      >
                      </el-input>
                    </el-form-item>
                  </el-col>
                </el-form>
                <el-col :span="24">
                  <el-button
                    size="small"
                    type="primary"
                    :disabled="disabled"
                    :loading="disabled"
                    @click="release"
                    >确 定</el-button
                  >
                </el-col>
              </el-row>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
    <el-dialog
      center
      title="修改资料"
      width="30%"
      :close-on-click-modal="false"
      :visible.sync="dialogFormVisible"
    >
      <el-form
        size="small"
        label-position="top"
        :model="ruleForm"
        ref="ruleForm"
      >
        <el-form-item>
          <p>
            <span>自动购买域名</span>成功：<span>失败：</span
            ><span>失败域名如下：</span>
          </p>
          <el-input
            v-model="ruleForm.department"
            type="textarea"
            :autosize="{ minRows: 3 }"
            placeholder="请输入所属部门"
            clearable
          ></el-input>
        </el-form-item>

        <el-form-item>
          <p>
            <span>自动添加托管商</span>成功：<span>失败：</span
            ><span>失败域名如下：</span>
          </p>
          <el-input
            v-model="ruleForm.name"
            type="textarea"
            :autosize="{ minRows: 3 }"
            placeholder="请输入用户名"
            clearable
          ></el-input>
        </el-form-item>

        <el-form-item>
          <p>
            <span>自动添加NS</span>成功：<span>失败：</span
            ><span>失败域名如下：</span>
          </p>
          <el-input
            v-model="ruleForm.no"
            type="textarea"
            :autosize="{ minRows: 3 }"
            disabled
            placeholder="请输入小飞机ID"
            onkeyup="value=value.replace(/[^\d]/g,'')"
            clearable
          >
          </el-input>
        </el-form-item>
        <!-- <el-form-item label="工作机号">
          <el-input v-model="ruleForm.tel" placeholder="请输入工作机号" clearable></el-input>
        </el-form-item> -->
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button
          size="small"
          type="info"
          icon="el-icon-close"
          @click="resetForm()"
          >关 闭</el-button
        >
        <el-button
          size="small"
          type="primary"
          icon="el-icon-check"
          @click="changeUserData()"
          >提 交</el-button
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
      dialogFormVisible: false,
      ruleForm: {},
      disabled: false,
      form: {
        domainType: { id: "domainType", name: "域名用途", value: "" },

        domainTagBelong: {
          id: "domainTagBelong",
          name: "所属项目",
          value: "",
          label: "",
        },

        tag: { id: "tag", name: "域名标签", value: "" },

        parsing: { id: "parsing", name: "配置解析", value: "" },

        domainKey: { id: "domainKey", name: "域名列表", value: "" },

        sourceRemark: { id: "sourceRemark", name: "备注", value: "" },
      },
      domainTagOptions: [],
      domainTag: [],
      domainTypeOptions: [
        {
          value: "普通域名",
          label: "普通域名",
        },
        {
          value: "后台域名",
          label: "后台域名",
        },
      ],
    };
  },
  created() {
    // 获取项目
    this.getDomainTagOptions();
    // 获取标签
    this.getDomaintagTag();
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
      data.forEach((item) => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
          }
        }
      });
    },

    /** 获取域名项目 */
    getDomainTagOptions() {
      let that = this;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/projects?all=1",
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object) || [];
          that.domainTagOptions = res_obj.data;
        });
    },

    // 标签列表
    getDomaintagTag() {
      let that = this;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/tags/?all=1",
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object) || [];
          that.domainTag = res_obj.data;
        });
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

    /** 发布 */
    release() {
      let that = this;
      if (!that.title) {
        that.$message.warning("请输入流程标题");
        return;
      }
      if (!that.form.domainType.value) {
        that.$message.warning("请选择" + that.form.domainType.name);
        return;
      }
      if (!that.form.domainTagBelong.value) {
        that.$message.warning("请选择" + that.form.domainTagBelong.name);
        return;
      }
      if (!that.form.tag.value) {
        that.$message.warning("请选择" + that.form.tag.name);
        return;
      }
      if (!that.form.parsing.value) {
        that.$message.warning("请选择" + that.form.parsing.name);
        return;
      }
      if (!that.form.domainKey.value) {
        that.$message.warning(
          "域名列表内的内容符合FQDN标准、禁止输入中文,一条域名对应一行。"
        );
        return;
      }

      // 明文显示域名项目
      that.domainTagOptions.forEach((elem) => {
        if (that.form.domainTagBelong.value == elem.id) {
          that.form.domainTagBelong.label = elem.name;
        }
      });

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
  },
};
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.link-detail {
  left: -70px;
  top: -25px;
  font-weight: bold;
  color: #00adb5;
  position: absolute;
}
</style>