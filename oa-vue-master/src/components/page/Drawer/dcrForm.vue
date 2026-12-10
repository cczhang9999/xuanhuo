<template>
  <!-- 域名配置解析操作流程 -->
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
                    <span class="tag">*</span>{{ form.category.name }}
                  </td>
                  <td>
                    <el-select
                      v-model="category"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.category.name"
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
                    <span class="tag">*</span>{{ form.domainFunction.name }}
                  </td>
                  <td>
                    <el-select
                      v-model="form.domainFunction.value"
                      size="small"
                      class="select-width"
                      :placeholder="'请选择' + form.domainFunction.name"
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
                    <span class="tag">*</span>{{ form.domainList.name }}
                  </td>
                  <td colspan="3">
                    <el-input
                      type="textarea"
                      :autosize="{ minRows: 7 }"
                      :placeholder="'一行一个，最大2000行\n禁止输入中文\n举例:\nbaidu.com\nqq.com\ngoogle.com\n……'"
                      v-model="form.domainList.value"
                      onkeyup="value=value.replace(/[\u4e00-\u9fa5]/ig,'')"
                    >
                    </el-input>
                  </td>
                </tr>

                <tr>
                  <td class="td"><span class="tag"></span>域名配置解析操作</td>
                  <td colspan="3">
                    <el-card class="box-card" style="margin-bottom: 10px">
                      <el-checkbox
                        :indeterminate="isIndeterminate"
                        style="margin-bottom: 10px"
                        @change="handleCheckAllChange"
                        v-model="form.isNsProviderAdded.value"
                        >{{ form.isNsProviderAdded.name }}
                      </el-checkbox>

                      <el-row :gutter="10" style="margin-bottom: 10px">
                        <el-col
                          :span="8"
                          style="text-align: end; line-height: 30px"
                        >
                          <el-checkbox
                            @change="handleCheckChange"
                            v-model="form.isProviderAdded.value"
                          >
                            {{ form.isProviderAdded.name }}
                          </el-checkbox>
                        </el-col>
                        <el-col :span="8">
                          <el-select
                            v-model="form.provider.value"
                            class="select-width"
                            size="small"
                            :placeholder="'请选择托管商'"
                          >
                            <el-option
                              v-for="item in domainHosters"
                              :key="item.id"
                              :label="item.vendor"
                              :value="item.vendor"
                            >
                            </el-option>
                          </el-select>
                        </el-col>
                        <el-col :span="8">
                          <el-select
                            v-model="form.account.value"
                            class="select-width"
                            size="small"
                            @change="getNS"
                            :placeholder="'请选择托管商账号'"
                          >
                            <el-option
                              v-for="item in hostersAccount"
                              :key="item.id"
                              :label="item.account"
                              :value="item.account"
                            >
                            </el-option>
                          </el-select>
                        </el-col>
                      </el-row>
                      <el-row :gutter="10" style="margin-bottom: 10px">
                        <el-col
                          :span="8"
                          style="text-align: end; line-height: 30px"
                        >
                          {{ form.domainLable.name }}
                        </el-col>
                        <el-col :span="16">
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
                        </el-col>
                      </el-row>
                      <el-row :gutter="10" style="margin-bottom: 10px">
                        <el-col
                          :span="8"
                          style="padding-right: 70px;text-align: end; line-height: 30px;"
                        ><!-- 视觉对其补位，如果要有文字内容变化，注意修改这里 padding-right 2022-02-22 -->
                          <el-checkbox
                            @change="handleCheckChange"
                            v-model="form.isNsAdded.value"
                          >
                            {{ form.isNsAdded.name }}
                          </el-checkbox>
                        </el-col>
                        <el-col :span="16">
                          <el-row
                            :gutter="12"
                            v-for="(item, index) of group"
                            :key="index"
                          >
                            <el-col :span="22" class="input-bottom">
                              <el-input
                                size="small"
                                v-model="item.value"
                                suffix-icon="el-icon-edit"
                                placeholder="请输入NS，结尾不需要加点！"
                              >
                              </el-input>
                            </el-col>
                            <el-col :span="2">
                              <el-tooltip
                                effect="dark"
                                content="删除此项"
                                placement="top"
                              >
                                <div
                                  v-if="index > 0"
                                  class="delete-icon"
                                  @click="handleDeleItem(index)"
                                >
                                  <i class="el-icon-circle-close"></i>
                                </div>
                              </el-tooltip>
                            </el-col>
                          </el-row>
                        </el-col>
                      </el-row>
                      <el-row>
                        <el-col :span="24" style="text-align: center">
                          <el-button
                            class="add-ns"
                            size="small"
                            type="primary"
                            icon="el-icon-circle-plus-outline"
                            @click="handleAddGroup"
                            >添加NS(最多4条)</el-button
                          >
                        </el-col>
                      </el-row>
                    </el-card>
                    <el-card>
                      <el-checkbox
                        style="margin-bottom: 10px"
                        v-model="form.isProxyTSAdded.value"
                        >{{ form.isProxyTSAdded.name }}
                      </el-checkbox>
                      <el-row :gutter="10">
                        <el-col
                          :span="4"
                          class="lable_name"
                          style="text-align: end; line-height: 30px"
                        >
                          <span class="tag">*</span>{{ form.template.name }}
                        </el-col>
                        <el-col :span="20">
                          <el-select
                            v-model="form.template.value"
                            size="small"
                            filterable
                            class="select-width"
                            :placeholder="'请选择模板'"
                          >
                            <el-option
                              v-for="item in parsingModelList"
                              :key="item.name"
                              :label="item.id + '-' + item.name"
                              :value="item.name"
                            >
                            </el-option>
                          </el-select>
                        </el-col>
                      </el-row>
                    </el-card>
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
      isIndeterminate: false,
      disabled: false,
      category: '',
      group: [{ id: "nsList", name: "添加NS", value: "" }],
      form: {
        domainFunction: { id: "domainFunction", name: "域名用途", value: "" },

        category: {
          id: "category",
          name: "所属项目",
          value: [],
        },

        isNsProviderAdded: {
          id: "isNsProviderAdded",
          name: "添加NS和托管商",
          value: false,
        },

        isProviderAdded: {
          id: "isProviderAdded",
          name: "选择托管商及账号",
          value: false,
        },

        isNsAdded: {
          id: "isNsAdded",
          name: "添加NS",
          value: false,
        },

        isProxyTSAdded: {
          id: "isProxyTSAdded",
          name: "添加代理TS",
          value: false,
        },

        domainLable: { id: "domainLable", name: "添加域名标签", value: "" },

        domainLableId: {
          id: "domainLableId",
          name: "域名标签id",
          type: "hide",
          value: "",
        },
        provider: {
          id: "provider",
          name: "选择托管商及账号",
          value: "",
        },
        providerId: {
          id: "providerId",
          type: "hide",
          name: "托管商id",
          value: "",
        },
        account: {
          id: "account",
          name: "托管商账号",
          value: "",
        },
        accountId: {
          id: "accountId",
          type: "hide",
          name: "托管商账号id",
          value: "",
        },
        nsList: { id: "nsList", name: "添加NS列表", value: [] },
        template: { id: "template", name: "模板选择", value: "" },

        templateId: {
          id: "templateId",
          type: "hide",
          name: "模板id",
          value: "",
        },

        domainList: { id: "domainList", name: "域名列表", value: "" },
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
      domainHosters: [], //获取托管商
      hostersAccount: [], //托管商账号
      isDraft: false,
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
    "form.isProxyTSAdded.value"(val) {
      if (!val) {
        this.form.template.value = "";
        this.form.templateId.value = "";
      }
    },
    "form.provider.value"(val) {
      if (val) {
        this.hostersrChange(val);
      }
    },
    "form.template.value"(val) {
      if (val) {
        this.form.isProxyTSAdded.value = true;
      }
    },
    group: {
      handler(newName, oldName) {
        if (newName.length > 0 && newName[0].value) {
          this.form.isNsAdded.value = true;
        }
      },
      immediate: true,
    },
  },
  async created() {
    // 获取项目
    // this.getDomainTagOptions();
    // 获取标签
    await this.getDomaintagTag();

    //获取托管商
    await this.getHosters();

    // 获取模板
    await this.getParsingModel();
    /** 从草稿箱进入 */
    if (this.detail) {
      this.isDraft = true;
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
      this.$getConfCode('domainConfigurationResolveProccess', this, 'domainProjectOptions');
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
    handleCheckChange() {
      if (this.form.isProviderAdded.value && this.form.isNsAdded.value) {
        this.isIndeterminate = false;
        this.form.isNsProviderAdded.value = true;
      } else if (this.form.isProviderAdded.value || this.form.isNsAdded.value) {
        this.form.isNsProviderAdded.value = true;
        this.isIndeterminate = true;
      } else {
        this.isIndeterminate = false;
        this.form.isNsProviderAdded.value = false;
      }
    },
    handleCheckAllChange(val) {
      this.form.isProviderAdded.value = val;
      //this.form.isNsAdded.value = val;
      this.isIndeterminate = true;
    },
    // 获取ns
    getNS(val) {
      let that = this;
      let row = this.hostersAccount.filter((it) => it.account == val);
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/hosters?id=" + row[0].id,
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          res_obj = res_obj.data.length > 0 ? res_obj.data[0] : [];
          if (res_obj.default_ns_list && res_obj.default_ns_list.length > 0) {
            this.form.isNsAdded.value = true;
            this.handleCheckChange();
            this.group = [];
            res_obj.default_ns_list.forEach((item) => {
              this.group.push({ id: "nsList", name: "NS", value: item });
            });
          } else {
            that.group = [{ id: "nsList", name: "添加NS", value: "" }];
          }
        });
    },
    //动态获取获取托管商账号
    hostersrChange(val) {
      let that = this;
      if (!this.isDraft) {
        that.form.account.value = "";
      }

      this.form.isNsAdded.value = false;
      that.group = [{ id: "nsList", name: "添加NS", value: "" }];

      this.form.isProviderAdded.value = true;
      this.handleCheckChange();
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/hosters/?all=1&vendor=" + val,
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          that.hostersAccount = res_obj.data || [];
          if (that.isDraft) {
            that.getNS(that.form.account.value);
          }
        });
    },
    deDuplication(arr, key) {
      var obj = {};
      arr = arr.reduce(function (item, next) {
        obj[next[key]] ? "" : (obj[next[key]] = true && item.push(next));
        return item;
      }, []);
      return arr;
    },
    /**新增ns */
    handleAddGroup() {
      if (this.group.length >= 4) {
        this.$message.warning("NS最多能添加4条");
        return;
      }
      let item = [{ id: "nsList", name: "NS", value: "" }];
      this.group.push(item);
    },

    /**删除ns */
    handleDeleItem(index) {
      if (index != 0) {
        this.group.splice(index, 1);
      }
    },
    // 获取托管商
    getHosters() {
      let that = this;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/hosters/?all=1",
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          res_obj.data = this.deDuplication(res_obj.data, "vendor");
          that.domainHosters = res_obj.data || [];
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
      if (!that.category) {
        that.$message.warning("请选择" + that.form.category.name);
        return;
      }

      if (!that.form.domainFunction.value) {
        that.$message.warning("请选择" + that.form.domainFunction.name);
        return;
      }

      // if (!that.form.domainLable.value) {
      //   that.$message.warning("请选择" + that.form.domainLable.name);
      //   return;
      // }

      if (!that.form.domainList.value) {
        that.$message.warning(
          "域名列表内的内容符合FQDN标准、禁止输入中文,一条域名对应一行。"
        );
        return;
      }

      that.form.nsList.value = [];
      that.group.forEach((e) => {
        if (e.value) {
          that.form.nsList.value.push(e.value.trim());
        }
      });
      if (that.form.nsList.value.length == 0) {
        that.form.nsList.value = [];
      }
      if (that.form.isNsAdded.value && that.form.nsList.value.length == 0) {
        that.$message.warning("添加NS不能为空");
        return;
      }

      if (that.form.isProviderAdded.value && !that.form.provider.value) {
        that.$message.warning("请选择托管商");
        return;
      }
      if (that.form.isProviderAdded.value && !that.form.account.value) {
        that.$message.warning("请选择托管商账号");
        return;
      }
      // if(that.form.isProviderAdded.value && !that.form.domainLable.value){
      //   that.$message.warning("请选择域名标签");
      //   return;
      // }
      if (!that.form.isNsProviderAdded.value && !that.form.isProxyTSAdded.value) {
        that.$message.warning("添加NS和托管商，添加代理TS 必须选择其中一项");
        return;
      }
      if (that.form.isNsProviderAdded.value && !that.form.isProviderAdded.value && !that.form.isNsAdded.value ) {
        that.$message.warning("选择托管商及账号，添加NS 必须选择其中一项");
        return;
      }
      if (
        that.form.nsList.value.length > 0 &&
        new Set(that.form.nsList.value).size !== that.form.nsList.value.length
      ) {
        that.$message.warning(`${that.form.nsList.name}重复`);
        return;
      }

      if (!that.form.template.value && that.form.isProxyTSAdded.value) {
        that.$message.warning("请选择模板");
        return;
      } else if (that.form.isProxyTSAdded.value || that.form.template.value) {
        const rowModel = that.parsingModelList.filter(
          (it) => it.name === that.form.template.value
        );
        that.form.templateId.value = rowModel[0].id;
      } else if (!that.form.isProxyTSAdded.value) {
        delete that.form["templateId"];
      }

      if (that.form.domainLable.value) {
        const rowTag = that.domainTag.filter(
          (it) => it.name === that.form.domainLable.value
        );
        that.form.domainLableId.value = rowTag[0].id;
      }

      if (that.form.provider.value) {
        const row = that.domainHosters.filter(
          (it) => it.vendor === that.form.provider.value
        );
        that.form.providerId.value = row[0].id;
      }

      if (that.form.account.value) {
        const row = that.hostersAccount.filter(
          (it) => it.account === that.form.account.value
        );
        that.form.accountId.value = row[0].id;
      }

      that.form.nsList.value = that.form.nsList.value.join(",");
      that.form.domainList.value = that.form.domainList.value
        .replace(/\n/g, ",")
        .replace(/\s+/g, "");
      if (that.form.domainList.value.split(",").length > 2000) {
        that.$message.warning("域名最大2000个");
        return;
      }
      that.form.category.value = [that.category]

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      that.disabled = true;
      that
        .$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
          detail: JSON.stringify([contValue]),
          keyWord: that.form.category.value.join('、'), // add 2022-05-18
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
.input-bottom {
  padding-bottom: 10px;
  // padding-left: 60px !important;
}
.delete-icon {
  position: relative;
  top: 2px;
  right: 0px;
  z-index: 9;
  cursor: pointer;
}
.td {
  width: 130px;
}
</style>