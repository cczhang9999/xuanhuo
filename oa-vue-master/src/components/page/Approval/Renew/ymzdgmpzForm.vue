<template>
  <!-- 域名自动购买及自动配置流程:运维域名组审批 -->
  <div class="drawer-body">
    <table class="table tr-bg">
      <tbody>
        <tr class="tr">
          <td class="td"><span class="tag">*</span>{{ form.approve.name }}</td>
          <td colspan="3">
            <el-switch
              v-model="form.approve.value"
              active-text="是"
              inactive-text="否"
            >
            </el-switch>
          </td>
        </tr>

        <tr class="tr">
          <td class="td"><span class="tag">*</span>{{ form.vendors.name }}</td>
          <td colspan="3">
            <el-row :gutter="10">
              <el-col :span="8">
                <el-select
                  v-model="form.vendors.value"
                  class="select-width"
                  size="small"
                  :placeholder="'请选择供应商'"
                  @change="supplierChange"
                  filterable
                >
                  <el-option
                    v-for="item in domainSuppliers"
                    :key="item.id"
                    :label="item.vendor"
                    :value="item.vendor"
                  >
                  </el-option>
                </el-select>
              </el-col>
              <el-col :span="16">
                <el-select
                  v-model="form.vendorsAccount.value"
                  class="select-width"
                  size="small"
                  :placeholder="'请选择供应商账号'"
                  filterable
                >
                  <el-option
                    v-for="item in supplierAccount"
                    :key="item.id"
                    :label="item.account"
                    :value="item.account"
                  >
                  </el-option>
                </el-select>
              </el-col>
            </el-row>
          </td>
        </tr>

        <tr class="tr">
          <td class="td"><span class="tag">*</span>{{ form.hoster.name }}</td>
          <td colspan="3">
            <el-row :gutter="10">
              <el-col :span="8">
                <el-select
                  v-model="form.hoster.value"
                  class="select-width"
                  size="small"
                  :placeholder="'请选择托管商'"
                  @change="hostersrChange"
                  filterable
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
              <el-col :span="16">
                <el-select
                  v-model="form.hosterAccount.value"
                  class="select-width"
                  size="small"
                  :placeholder="'请选择托管商账号'"
                  filterable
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
          </td>
        </tr>

        <!-- <tr>
          <td class="td">{{ form.domainLable.name }}</td>
          <td colspan="3">
            <el-select
              v-model="form.domainLable.value"
              size="small"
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
        </tr> -->

        <tr class="tr">
          <td class="td">{{ form.domainNS.name }}</td>
          <td>
            <el-row :gutter="10" v-for="(item, index) of group" :key="index">
              <el-col :span="23" class="input-bottom">
                <el-input
                  size="small"
                  v-model="item.value"
                  suffix-icon="el-icon-edit"
                  placeholder="请输入NS，结尾不需要加点！"
                >
                </el-input>
              </el-col>
              <el-col :span="1">
                <el-tooltip effect="dark" content="删除此项" placement="top">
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

            <el-button
              class="add-ns"
              size="small"
              type="primary"
              icon="el-icon-circle-plus-outline"
              @click="handleAddGroup"
              >添加NS(最多4条)</el-button
            >
          </td>
        </tr>

        <tr class="tr">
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
    <div class="domain-footer">
      <el-button
        size="small"
        type="primary"
        icon="el-icon-check"
        :disabled="disabled"
        :loading="disabled"
        @click="release"
        >提 交</el-button
      >
    </div>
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
      domainTag: [], //标签
      domainSuppliers: [], //获取供应商\
      domainHosters: [], //获取托管商
      supplierAccount: [], //供应商账号
      hostersAccount: [], //托管商账号
      disabled: false,
      form: {
        vendors: {
          id: "vendors",
          name: "选择供应商及账号",
          value: "",
        },
        vendorsAccount: {
          id: "vendorsAccount",
          name: "供应商账号",
          value: "",
        },
        vendorsAccountId: {
          id: "vendorsAccountId",
          type: "hide",
          name: "供应商账号id",
          value: "",
        },
        hoster: {
          id: "hoster",
          name: "选择托管商及账号",
          value: "",
        },
        hosterAccount: {
          id: "hosterAccount",
          name: "托管商账号",
          value: "",
        },
        hosterAccountId: {
          id: "hosterAccountId",
          type: "hide",
          name: "托管商账号id",
          value: "",
        },
        remarks: { id: "remarks", name: "备注", value: "" },
        domainNS: { id: "domainNS", name: "添加NS", value: [] },
        approve: { id: "approve", name: "是否同意", value: false },
        // domainLable: { id: "domainLable", name: "域名标签", value: "" },
      },
      group: [{ id: "domainNS", name: "添加NS", value: "" }],
    };
  },
  created() {
    // 获取标签
    //this.getDomaintagTag();
    //获取供应商
    this.getSuppliers();
    //获取托管商
    this.getHosters();
  },

  methods: {
    //动态获取供应商账号
    supplierChange(val) {
      let that = this;
      that.form.vendorsAccount.value = "";
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/suppliers/?all=1&vendor=" + val,
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          that.supplierAccount = res_obj.data || [];
        });
    },

    //动态获取获取托管商账号
    hostersrChange(val) {
      let that = this;
      that.form.hosterAccount.value = "";
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/hosters/?all=1&vendor=" + val,
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          that.hostersAccount = res_obj.data || [];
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
    // 获取供应商
    getSuppliers() {
      let that = this;
      that
        .$get(that.baseURL + that.site.getConfiguration, {
          code: "domain2",
          url: "/v2/suppliers/?all=1",
        })
        .then((res) => {
          let res_obj = JSON.parse(res.object);
          res_obj.data = this.deDuplication(res_obj.data, 'vendor')
          that.domainSuppliers = res_obj.data || [];
        });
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
          res_obj.data = this.deDuplication(res_obj.data, 'vendor')
          that.domainHosters = res_obj.data || [];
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

    /**新增ns */
    handleAddGroup() {
      if (this.group.length >= 4) {
        this.$message.warning("NS最多能添加4条");
        return;
      }
      let item = [{ id: "domainNS", name: "NS", value: [] }];
      this.group.push(item);
    },

    /**删除ns */
    handleDeleItem(index) {
      if (index != 0) {
        this.group.splice(index, 1);
      }
    },

    /** 提交审核 */
    release() {
      let that = this;
      if (!that.form.vendors.value) {
        that.$message.warning("请选择" + that.form.vendors.name);
        return;
      }
      if (!that.form.vendorsAccount.value) {
        that.$message.warning("请选择" + that.form.vendorsAccount.name);
        return;
      }
      if (!that.form.hoster.value) {
        that.$message.warning("请选择" + that.form.hoster.name);
        return;
      }

      if (!that.form.hosterAccount.value) {
        that.$message.warning("请选择" + that.form.hosterAccount.name);
        return;
      }
      that.form.domainNS.value = [];
      that.group.forEach((e) => {
        if (e.value) {
          that.form.domainNS.value.push(e.value.trim());
        }
      });
      if (that.form.domainNS.value.length == 0) {
        that.form.domainNS.value = [];
      }

      if (
        that.form.domainNS.value.length > 0 &&
        new Set(that.form.domainNS.value).size !==
          that.form.domainNS.value.length
      ) {
        that.$message.warning(`${that.form.domainNS.name}重复`);
        return;
      }

      const rowVendors = that.supplierAccount.filter(
        (it) => it.account === that.form.vendorsAccount.value
      );
      const rowHoster = that.hostersAccount.filter(
        (it) => it.account === that.form.hosterAccount.value
      );

      that.form.vendorsAccountId.value = rowVendors[0].id;
      that.form.hosterAccountId.value = rowHoster[0].id;

      that.disabled = true;

      let contValue = [{ status: this.nodeName }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      if (!that.form.approve.value) {
        that
          .$confirm(
            "当前审批节点，您选择不同意，即审批不通过。",
            "请再次确认：",
            {
              confirmButtonText: "不同意",
              cancelButtonText: "再看看",
              type: "warning",
            }
          )
          .then(() => {
            this.submit(contValue);
          })
          .catch(() => {
            that.disabled = false;
          });
      } else {
        this.submit(contValue);
      }
    },
    submit(contValue) {
      let that = this;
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
@import "../../Drawer/drawer.scss";
.td-width {
  width: 170px;
}
.domain-footer {
  margin-top: 10px;
}
.delete-icon {
  position: relative;
  top: -10px;
  right: 17px;
  z-index: 9;
  cursor: pointer;
  float: right;
}
.add-ns {
  width: 95.8%;
}
.input-bottom {
  padding-bottom: 10px;
}
.domain-footer {
  text-align: center;
}
</style>