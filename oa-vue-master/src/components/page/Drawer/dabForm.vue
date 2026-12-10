<template>
  <!-- 域名自动购买流程 -->
  <div class="drawer-body">
    <div class="button-header">
      <el-button
        size="small"
        type="info"
        icon="el-icon-back"
        :disabled="disabled"
        @click="close"
        >返 回
      </el-button>
      <el-button
        size="small"
        type="primary"
        icon="el-icon-check"
        :disabled="disabled"
        :loading="disabled"
        @click="release"
        >发 布</el-button
      >

      <el-button
        v-if="!detail"
        size="small"
        type="primary"
        icon="el-icon-paperclip"
        @click="handleSaveDraft"
        >保存草稿
      </el-button>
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

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.belongsProject.name }}
                  </td>
                  <td>
                    <el-select
                      v-model="belongsProject"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.belongsProject.name"
                    >
                      <el-option
                        v-for="item in domainProjectOptions"
                        :key="item.value"
                        :label="item.value"
                        :value="item.value"
                      >
                      </el-option>
                    </el-select>
                  </td>

                  <td class="td">
                    <span class="tag">*</span>{{ form.domainUse.name }}
                  </td>
                  <td>
                    <el-select
                      v-model="form.domainUse.value"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.domainUse.name"
                    >
                      <el-option
                        v-for="item in domainUseOptions"
                        :key="item.value"
                        :label="item.label"
                        :value="item.label"
                      >
                      </el-option>
                    </el-select>
                  </td>
                </tr>

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.domainContent.name }}
                  </td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 7 }"
                      :placeholder="'一行一个，最大2000行\n禁止输入中文\n举例:\nbaidu.com\nqq.com\ngoogle.com\n……'"
                      v-model="form.domainContent.value"
                      onkeyup="value=value.replace(/[\u4e00-\u9fa5]/ig,'')"
                    >
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.domainLable.name }}
                  </td>
                  <td colspan="3">
                    <el-select
                      v-model="form.domainLable.value"
                      size="small"
                      filterable
                      class="select-width"
                      :placeholder="'请选择' + form.domainLable.name"
                    >
                      <el-option
                        v-for="item in domainTag"
                        :key="item.name"
                        :label="item.name"
                        :value="item.name"
                      >
                      </el-option>
                    </el-select>
                  </td>
                </tr>

                <tr>
                  <td class="td">
                    <span class="tag">*</span>{{ form.isParsingDomain.name }}
                  </td>
                  <td colspan="3">
                    <el-radio-group v-model="form.isParsingDomain.value">
                      <el-radio :label="true">是</el-radio>
                      <el-radio :label="false">否</el-radio>
                    </el-radio-group>
                  </td>
                </tr>

                <tr>
                  <td class="td">
                    <span v-if="form.isParsingDomain.value" class="tag">*</span
                    >{{ form.parsingModel.name }}
                  </td>
                  <td colspan="3">
                    <el-select
                      v-model="form.parsingModel.value"
                      size="small"
                      filterable
                      :disabled="!form.isParsingDomain.value"
                      class="select-width"
                      :placeholder="'请选择模板'"
                    >
                      <el-option
                        v-for="item in parsingModelList"
                        :key="item.name"
                        :label="item.name"
                        :value="item.name"
                      >
                      </el-option>
                    </el-select>
                  </td>
                </tr>

                <tr>
                  <td class="td">{{ form.remarks.name }}</td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 2 }"
                      :placeholder="'请输入' + form.remarks.name"
                      v-model="form.remarks.value"
                    >
                    </el-input>
                  </td>
                </tr>
              </tbody>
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
      title: "",
      disabled: false,
      belongsProject: "",
      form: {
        domainUse: { id: "domainUse", name: "域名用途", value: "" },

        belongsProject: {
          id: "belongsProject",
          name: "所属项目",
          value: [],
        },

        domainLable: { id: "domainLable", name: "域名标签", value: "" },

        domainLableId: {
          id: "domainLableId",
          name: "域名标签id",
          type: "hide",
          value: "",
        },

        parsingModel: { id: "parsingModel", name: "模板选择", value: "" },

        parsingModelId: {
          id: "parsingModelId",
          type: "hide",
          name: "模板id",
          value: "",
        },

        isParsingDomain: {
          id: "isParsingDomain",
          name: "配置解析",
          value: false,
        },

        domainContent: { id: "domainContent", name: "域名列表", value: "" },

        remarks: { id: "remarks", name: "备注", value: "" },
      },
      domainProjectOptions: [
        // {
        //   value: "K站",
        //   label: "K站",
        // },
        // {
        //   value: "S站",
        //   label: "S站",
        // },
        // {
        //   value: "G站",
        //   label: "G站",
        // },
        // {
        //   value: "HOUTU",
        //   label: "HOUTU",
        // },
        // {
        //   value: "ZF",
        //   label: "ZF",
        // },
        // {
        //   value: "BFW",
        //   label: "BFW",
        // },
        // {
        //   value: "公共",
        //   label: "公共",
        // },
        // {
        //   value: "其他",
        //   label: "其他",
        // },
      ],
      domainTag: [],
      parsingModelList: [],
      domainUseOptions: [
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
  computed: {},
  watch: {
    "form.isParsingDomain.value"(val) {
      if (!val) {
        this.form.parsingModel.value = "";
        this.form.parsingModelId.value = "";
      }
    },
  },
  created() {
    // 获取项目
    // this.getDomainTagOptions();
    // 获取标签
    this.getDomaintagTag();

    // 获取模板
    this.getParsingModel();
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
      this.$getConfCode('domainAutoBuyProcess', this, 'domainProjectOptions');
    }, // initConfData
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

    /** 获取模板 */
    getParsingModel() {
      let that = this;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/domains/templates/?all=1",
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          that.parsingModelList = res_obj.data || [];
        });
    },

    /** 获取域名项目 */
    getDomainTagOptions() {
      let that = this;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/projects/?all=1",
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          that.domainProjectOptions = res_obj.data || [];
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
          let res_obj = JSON.parse(res.object);
          that.domainTag = res_obj.data || [];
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

      if (!that.belongsProject) {
        that.$message.warning("请选择" + that.form.belongsProject.name);
        return;
      }

      if (!that.form.domainUse.value) {
        that.$message.warning("请选择" + that.form.domainUse.name);
        return;
      }

      if (!that.form.domainLable.value) {
        that.$message.warning("请选择" + that.form.domainLable.name);
        return;
      }
      if (!that.form.domainContent.value) {
        that.$message.warning(
          "域名列表内的内容符合FQDN标准、禁止输入中文,一条域名对应一行。"
        );
        return;
      }

      if (!that.form.parsingModel.value && that.form.isParsingDomain.value) {
        that.$message.warning("请选择模板");
        return;
      } else if (that.form.isParsingDomain.value) {
        const rowModel = that.parsingModelList.filter(
          (it) => it.name === that.form.parsingModel.value
        );
        that.form.parsingModelId.value = rowModel[0].id;
      } else if (!that.form.isParsingDomain.value) {
        delete that.form["parsingModelId"];
      }

      const rowTag = that.domainTag.filter(
        (it) => it.name === that.form.domainLable.value
      );

      that.form.domainContent.value =  that.form.domainContent.value
        .replace(/\n/g, ",")
        .replace(/\s+/g, "");
      if (that.form.domainContent.value.split(",").length > 2000) {
        that.$message.warning("域名最大2000个");
        return;
      }
      that.form.domainLableId.value = rowTag[0].id;

      // 明文显示域名项目
      that.form.belongsProject.value = [that.belongsProject];

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      that.disabled = true;
      that
        .$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
          detail: JSON.stringify([contValue]),
          keyWord: that.form.belongsProject.value.join('、'), // add 2022-05-18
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
</style>