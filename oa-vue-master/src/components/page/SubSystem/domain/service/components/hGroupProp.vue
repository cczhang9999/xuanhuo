<!--
 * @Author: bacchus
 * @Date: 2022-03-15 16:02:59
 * @LastEditors: bacchus
 * @LastEditTime: 2022-04-01 15:58:08
 * @Description: 托管商分组管理新增和编辑弹窗
-->
<template>
  <el-dialog
    :visible.sync="dialogFormVisible"
    :title="dialogStatus === 'update' ? '编辑分组' : '新建分组'"
    :close-on-click-modal="false"
    width="30%"
  >
    <el-form
      ref="dataFormSites"
      :rules="rules"
      :model="addFormData"
      label-width="80px"
    >
      <el-form-item prop="group_name" label="分组名称">
        <el-input v-model="addFormData.group_name" placeholder="请输入分组名称">
        </el-input>
      </el-form-item>
      <el-form-item prop="hoster_id" label="关联账号">
        <el-select
          v-model="addFormData.hoster_id"
          placeholder="请选择关联账号"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="item in hosterList"
            :key="item.account"
            :label="item.account"
            :value="item.id"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item prop="display_order" label="标签排序">
        <el-input
          type="number"
          v-model="addFormData.display_order"
          placeholder="请输入标签排序"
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
    return {
      dialogFormVisible: false,
      disabled: false,
      dialogStatus: "create",
      addFormData: {
        group_name: "",
        memo: "",
        hoster_id: "",
        display_order: "",
      },
      hosterList: [],
      rules: {
        group_name: [
          {
            required: true,
            message: "请输入分组名称",
            trigger: ["change", "blur"],
          },
        ],
        hoster_id: [
          {
            required: true,
            message: "请选择关联账号",
            trigger: ["change", "blur"],
          },
        ],
        display_order: [
          {
            required: true,
            message: "请输入标签排序",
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
      this.hosterList = res.hosterList;
      this.addFormData = {
        group_name: res.row.group_name,
        memo: res.row.memo,
        hoster_id: res.row.hoster_id,
        display_order: res.row.display_order,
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
            urlName = "post_hgroup";
          } else {
            urlName = "put_hgroup_a";
          }
          const data = this.hosterList.filter((it) => {
            return it.id == this.addFormData.hoster_id;
          });
          let paramsDesc = Object.assign({}, this.addFormData);
          paramsDesc.hoster_id = data[0] ? data[0].account : "";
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