<template>
  <div class="drawer-body">
    <el-row :gutter="10">
      <el-form ref="dynamic-form" :model="form" v-loading="loading">
        <el-col :span="24" class="head">
          <el-form-item>
            自动获取结果：{{ result ? "成功" : "失败" }}
          </el-form-item>
          <el-form-item>
            {{ form.endExecuteTime.name }}：{{ form.endExecuteTime.value }}
          </el-form-item>
        </el-col>
        <el-col :span="24" class="release">
          <el-form-item>
            <el-button
              size="small"
              type="primary"
              :disabled="loading"
              :loading="loading"
              @click="searchResult"
              >手动重新获取结果</el-button
            >
          </el-form-item>
          <el-form-item>
            <p>
              <span class="name">自动购买域名</span
              ><span class="result su"
                >成功：{{ form.domainBuySuccessNum.value || 0 }}个</span
              ><span class="result"
                >失败：{{ form.domainBuyErrorNum.value || 0 }}个</span
              ><span>失败域名如下：</span>
            </p>
            <el-input
              v-model="form.domainBuyErrorContent.value"
              type="textarea"
              disabled
              :autosize="{ minRows: 3 }"
              placeholder=""
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item>
            <p>
              <span class="name">自动添加托管商</span
              ><span class="result su"
                >成功：{{ form.domainHosterSuccessNum.value || 0 }}个</span
              ><span class="result"
                >失败：{{ form.domainHosterErrorNum.value || 0 }}个</span
              ><span>失败域名如下：</span>
            </p>
            <el-input
              v-model="form.domainHosterErrorContent.value"
              type="textarea"
              :autosize="{ minRows: 3 }"
              disabled
              placeholder=""
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item>
            <p>
              <span class="name">自动添加NS</span
              ><span class="result su"
                >成功：{{ form.domainNSSuccessNum.value || 0 }}个</span
              ><span class="result"
                >失败：{{ form.domainNSErrorNum.value || 0 }}个</span
              ><span>失败域名如下：</span>
            </p>
            <el-input
              v-model="form.domainNSErrorContent.value"
              type="textarea"
              :autosize="{ minRows: 3 }"
              disabled
              placeholder=""
              clearable
            >
            </el-input>
          </el-form-item>
           <el-form-item>
            <p>
              <span class="name">自动配置解析</span
              ><span class="result su"
                >成功：{{ form.domainParsingSuccessNum.value || 0 }}个</span
              ><span class="result"
                >失败：{{ form.domainParsingErrorNum.value || 0 }}个</span
              ><span>失败域名如下：</span>
            </p>
            <el-input
              v-model="form.domainParsingErrorContent.value"
              type="textarea"
              :autosize="{ minRows: 3 }"
              disabled
              placeholder=""
              clearable
            >
            </el-input>
          </el-form-item>
           <el-form-item>
            <p>
              <span class="name">自动添加代理TS</span
              ><span class="result su"
                >成功：{{ form.agentTSSuccessNum.value || 0 }}个</span
              ><span class="result"
                >失败：{{ form.agentTSErrorNum.value || 0 }}个</span
              ><span>失败域名如下：</span>
            </p>
            <el-input
              v-model="form.agentTSErrorContent.value"
              type="textarea"
              :autosize="{ minRows: 3 }"
              disabled
              placeholder=""
              clearable
            >
            </el-input>
          </el-form-item>
          <el-form-item>
            <p>
              <span class="name">{{ form.remarks.name }}</span>
              <span class="result"></span>
            </p>
            <el-input
              v-model="form.remarks.value"
              type="textarea"
              :autosize="{ minRows: 2 }"
              placeholder=""
              clearable
            />
          </el-form-item>
          <el-form-item>
            <el-button
              size="small"
              type="primary"
              :disabled="disabled"
              :loading="disabled"
              @click="release"
              >确认提交</el-button
            >
          </el-form-item>
        </el-col>
      </el-form>
    </el-row>
  </div>
</template>

<script>
export default {
  props: {
    detail: Array,
    nodeName: String,
    modelKey: String,
    modelId: String,
    userId: String,
  },
  data() {
    return {
      disabled: false,
      loading: false,
      result: false,
      form: {
        endExecuteTime: {
          id: "endExecuteTime",
          name: "最后一次获取时间",
          value: "",
        },
        domainBuySuccessNum: {
          id: "domainBuySuccessNum",
          name: "域名购买成功个数",
          value: "",
        },
        domainBuyErrorNum: {
          id: "domainBuyErrorNum",
          name: "域名购买失败个数",
          value: "",
        },
        domainBuyErrorContent: {
          id: "domainBuyErrorContent",
          name: "购买失败的域名",
          value: "",
        },
        domainHosterSuccessNum: {
          id: "domainHosterSuccessNum",
          name: "添加托管商成功个数",
          value: "",
        },
        domainHosterErrorNum: {
          id: "domainHosterErrorNum",
          name: "添加托管商失败个数",
          value: "",
        },
        domainHosterErrorContent: {
          id: "domainHosterErrorContent",
          name: "添加托管商失败的域名",
          value: "",
        },
        domainNSSuccessNum: {
          id: "domainNSSuccessNum",
          name: "添加NS成功个数",
          value: "",
        },
        domainNSErrorNum: {
          id: "domainNSErrorNum",
          name: "添加NS失败个数",
          value: "",
        },
        domainNSErrorContent: {
          id: "domainNSErrorContent",
          name: "添加NS失败的域名",
          value: "",
        },
        remarks: { id: "remarks", name: "备注", value: "" },
        domainParsingSuccessNum: { id: "domainParsingSuccessNum", name: "成功个数", value: "" },
        domainParsingErrorNum: { id: "domainParsingErrorNum", name: "失败个数", value: "" },
        domainParsingErrorContent: { id: "domainParsingErrorContent", name: "失败内容", value: "" },
        agentTSSuccessNum: { id: "agentTSSuccessNum", name: "成功个数", value: "" },
        agentTSErrorNum: { id: "agentTSErrorNum", name: "失败个数", value: "" },
        agentTSErrorContent: { id: "agentTSErrorContent", name: "失败内容", value: "" },
      },
    };
  },
  created() {
    // 获取审核结果
    this.searchResult();
  },

  methods: {
    //获取审核结果
    searchResult(val) {
      let that = this;
      that.loading = true;
      that
        .$get(that.baseURL + `/domainAutoBuyProcess/result/${that.modelId}`)
        .then((res) => {
          that.loading = false;
          if (res.code == 0) {
            that.result = true;
            const data = res.object;
            for (var key in data) {
              if (key === "endExecuteTime") {
                data[key] = this.$moment(new Date(data[key])).format(
                  "YYYY-MM-DD HH:mm:ss"
                );
              }
              that.form[key].value = data[key];
            }
            if (!form.domainBuySuccessNum.value && !domainBuyErrorNum) {
              that.disabled = true;
            }
          } else {
            that.result = false;
          }
        })
        .catch((err) => {
          that.loading = false;
        });
    },

    /** 提交审核 */
    release() {
      let that = this;

      that.disabled = true;
      let contValue = [];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }
      that
        .$post(that.baseURL + that.site.taskExecute + "/" + that.modelId, {
          params: JSON.stringify(contValue),
          uid: that.userId,
        })
        .then((res) => {
          if (res.code == 0) {
            that.$message.success(res.msg);
            that.disabled = false;
            that.$emit("operating");
          } else {
            that.disabled = false;
            that.$message.error(res.msg);
          }
        })
        .catch((err) => {
          that.$message.error(err);
        });
    },
  },
};
</script>

<style lang="scss" scoped>
.drawer-body {
  .release {
    text-align: center;
  }
  .head {
    margin-left: 138px;
  }
  .name {
    position: absolute;
    left: 0;
  }
  .result {
    margin-right: 50px;
  }
  .su {
    margin-left: 80px;
  }

  .el-form-item {
    margin-bottom: 5px;
  }
}
</style>