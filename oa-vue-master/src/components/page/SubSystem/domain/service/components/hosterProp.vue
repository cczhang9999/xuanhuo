<!--
 * @Author: bacchus
 * @Date: 2022-03-15 16:02:59
 * @LastEditors: bacchus
 * @LastEditTime: 2022-03-31 17:37:05
 * @Description: 托管商管理新增和编辑弹窗
-->
<template>
  <el-dialog
    :visible.sync="dialogFormVisible"
    :title="dialogStatus === 'update' ? '编辑托管商' : '新增托管商'"
    :close-on-click-modal="false"
    width="30%"
  >
    <el-form
      ref="dataFormSites"
      :rules="rules"
      :model="addFormData"
      label-width="80px"
    >
      <el-form-item prop="account" label="账户名称">
        <el-input v-model="addFormData.account" placeholder="请输入账户名称">
        </el-input>
      </el-form-item>
      <el-form-item prop="vendor" label="托管商">
        <el-select
          v-model="addFormData.vendor"
          placeholder="请选择托管商"
          clearable
          style="width: 100%"
        >
          <el-option value="dns.com">dns.com</el-option>
          <el-option value="aliyun">aliyun</el-option>
          <el-option value="云盾">云盾</el-option>
          <el-option value="route53">route53</el-option>
          <el-option value="自建">自建</el-option>
          <el-option value="gcp">GCP</el-option>
          <el-option value="aliyun_private">阿里私有云</el-option>
        </el-select>
      </el-form-item>
      <el-form-item prop="url" label="URL">
        <el-input v-model="addFormData.url" placeholder="请输入URL"> </el-input>
      </el-form-item>
      <el-form-item
        v-if="addFormData.vendor == 'gcp'"
        prop="user_id"
        label="项目ID"
      >
        <el-input v-model="addFormData.user_id" placeholder="请输入项目ID">
        </el-input>
      </el-form-item>
      <el-form-item
        prop="user_id"
        v-if="addFormData.vendor == '云盾'"
        label="云盾ID"
      >
        <el-input v-model="addFormData.user_id" placeholder="请输入云盾ID">
        </el-input>
      </el-form-item>
      <el-form-item
        :prop="dialogStatus === 'update' ? '' : 'password'"
        label="密码"
      >
        <el-input
          type="password"
          v-model="addFormData.password"
          placeholder="请输入密码，编辑可不输入，默认为新建填写的内容"
        >
        </el-input>
      </el-form-item>
      <el-form-item :prop="dialogStatus === 'update' ? '' : 'key'" label="key">
        <el-input
          v-model="addFormData.key"
          placeholder="请输入key，编辑可不输入，默认为新建填写的内容"
        >
        </el-input>
      </el-form-item>
      <el-form-item
        v-if="addFormData.vendor != 'gcp'"
        :prop="dialogStatus === 'update' ? '' : 'secret'"
        label="secret"
      >
        <el-input
          v-model="addFormData.secret"
          placeholder="请输入secret，编辑可不输入，默认为新建填写的内容"
        >
        </el-input>
      </el-form-item>
      <el-form-item
        v-if="addFormData.vendor == 'gcp'"
        :prop="dialogStatus === 'update' ? '' : 'secret'"
        label="凭据"
      >
        <el-input
          type="textarea"
          :rows="5"
          v-model="addFormData.secret"
          placeholder="请输入凭据，编辑可不输入，默认为新建填写的内容"
        >
        </el-input>
      </el-form-item>
      <el-form-item label="NS特征值">
        <el-input
          type="textarea"
          :rows="2"
          v-model="addFormData.name_servers"
          placeholder="请输入NS特征值，多个用空格分隔"
        >
        </el-input>
      </el-form-item>
      <el-form-item prop="memo" label="备注">
        <el-input
          type="textarea"
          maxlength="200"
          :rows="4"
          show-word-limit
          v-model="addFormData.memo"
          placeholder="请输入备注，编辑可不输入(最多200字)，默认为新建填写的内容"
        >
        </el-input>
      </el-form-item>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <el-button size="small" @click="closeDialog">取消</el-button>
      <el-button
        size="small"
        type="primary"
        :disabled="disabled"
        @click="commitData"
      >
        确认</el-button
      >
    </div>
  </el-dialog>
</template>
<script>
// 子系统模块
import subReq from "../../subReqDomain"; // 通用请求模块

export default {
  props: {
    propInfo: {
      type: Object,
      default: () => {
        return {};
      },
    },
  },
  data() {
    const validUrl = (rule, value, callback) => {
      const a = /^[^\s]*$/;
      if (!value) {
        callback(new Error("请输入URL"));
      } else if (!a.test(value)) {
        callback(new Error("禁止输入空格"));
      } else {
        callback();
      }
    };
    return {
      dialogFormVisible: false,
      disabled: false,
      dialogStatus: "create",
      addFormData: {
        user_id: "",
        name_servers: "",
        account: "",
        key: "",
        memo: "",
        password: "",
        secret: "",
        url: "",
        vendor: "",
      },
      rules: {
        account: [
          {
            required: true,
            message: "请输入账户名称",
            trigger: ["change", "blur"],
          },
        ],
        vendor: [
          {
            required: true,
            message: "请选择托管商",
            trigger: ["change", "blur"],
          },
        ],
        url: [
          {
            required: true,
            trigger: ["change", "blur"],
            validator: validUrl,
          },
        ],
        password: [
          {
            required: true,
            message: "请输入密码",
            trigger: ["change", "blur"],
          },
        ],
        key: [
          {
            required: true,
            message: "请输入key",
            trigger: ["change", "blur"],
          },
        ],
        secret: [
          {
            required: true,
            message: "必填项不能为空",
            trigger: ["change", "blur"],
          },
        ],
        user_id: [
          {
            required: true,
            message: "必填项不能为空",
            trigger: ["change", "blur"],
          },
        ],
      },
      id: "",
      pageName: "",
    };
  },
  watch: {
    propInfo(res) {
      this.dialogStatus = res.dialogStatus;
      this.dialogFormVisible = res.dialogFormVisible;
      this.pageName = res.pageName;
      this.addFormData = {
        account: res.row.account,
        memo: res.row.memo,
        url: res.row.url,
        password: "",
        secret: "",
        key: "",
        vendor: res.row.vendor,
        user_id: res.row.user_id,
        name_servers: res.row.name_servers,
      };
      this.$nextTick(() => {
        this.$refs["dataFormSites"].clearValidate();
      });
      if (res.row.id) {
        this.id = res.row.id;
      }
    },
  },
  methods: {
    closeDialog() {
      this.dialogFormVisible = false;
      this.$nextTick(() => {
        this.$refs["dataFormSites"].clearValidate();
      });
    },

    //新增保存事件
    commitData() {
      this.$refs["dataFormSites"].validate((valid) => {
        if (valid) {
          this.disabled = true;
          const tempData = Object.assign({}, this.addFormData);
          let urlName = "";
          if (this.dialogStatus != "update") {
            urlName = "post_hoster";
          } else {
            urlName = "put_hoster_a";
          }
          const paramsDesc = Object.assign({}, this.addFormData);
          this.$emit("compreEvent", {
            id: this.id,
            urlName: urlName,
            tempData: tempData,
            paramsDesc: paramsDesc,
          });
        }
      });
    },
  },
};
</script>