<template>
  <main class="content-main">
    <div class="filter-container card-search">
      <el-button v-if="buttons.addDeploy_btn" type="primary" icon="el-icon-circle-plus-outline" size="small"
        @click="dialogForm()">添加类型</el-button>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="categoryName" label="模型类型"></el-table-column>
      <el-table-column align="center" prop="categoryKey" label="模型key"></el-table-column>
      <el-table-column align="center" prop="description" label="描述"></el-table-column>
      <el-table-column align="center" prop="rangId" label="排序ID" width="80"></el-table-column>

      <el-table-column v-if="buttons.editDeploy_btn || buttons.deleteDeploy_btn" label="操作" align="center" width="200">
        <template slot-scope="scope">
          <el-button v-if="buttons.editDeploy_btn" type="primary" @click="editForm(scope.row)" size="mini"
            icon="el-icon-edit">编辑
          </el-button>
          <el-button v-if="buttons.deleteDeploy_btn" type="primary" @click="remove(scope.row)" size="mini"
            icon="el-icon-delete">删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加类型 -->
    <el-dialog :title="editBoolean ? '编辑模型类型' : '添加模型类型'" :visible.sync="dialogFormVisible" width="30%"
      :close-on-click-modal="false" center @close="resetForm('ruleForm')">
      <el-form label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm" size="small">
        <el-form-item label="模型类型" prop="categoryName">
          <el-input v-model="ruleForm.categoryName" placeholder="请输入模型类型" clearable></el-input>
        </el-form-item>
        <el-form-item label="模型key" prop="categoryKey">
          <el-input v-model="ruleForm.categoryKey" placeholder="请输入模型Key" clearable></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="ruleForm.description" placeholder="请输入描述" clearable></el-input>
        </el-form-item>
        <el-form-item label="排序ID" prop="rangId"><!-- 2022-05-02 -->
          <el-input-number v-model="ruleForm.rangId" placeholder="请输入排序ID(0~255)" :min="0" :max="255"></el-input-number>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="addMenu('ruleForm')">提 交</el-button>
      </div>
    </el-dialog>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
export default {
  data: function () {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      dialogFormVisible: false,
      editBoolean: false,
      ruleForm: {
        id: "",
        categoryName: "",
        categoryKey: "",
        description: "",
        rangId: 0,
      },
      rules: {
        categoryName: [
          { required: true, message: "请输入模型类型名称", trigger: "blur" },
        ],
        categoryKey: [
          { required: true, message: "请输入模型key", trigger: "blur" },
        ],
        description: [
          { required: true, message: "请输入模型描述", trigger: "blur" },
        ],
      },
      loading: true,
      buttons: [],
    };
  },
  computed: {},

  methods: {
    // 获取模型类型列表
    getData() {
      this.$get(this.baseURL + this.site.modalTypeList).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object;
        }
        this.loading = false;
      });
    },

    // 新增模型类型
    dialogForm() {
      this.ruleForm = {
        id: "",
        categoryName: "",
        categoryKey: "",
        description: "",
        rangId: 0,
      };
      this.dialogFormVisible = true;
    },

    //编辑模型类型
    editForm(scope) {
      this.ruleForm = {
        id: scope.id,
        categoryName: scope.categoryName,
        categoryKey: scope.categoryKey,
        description: scope.description,
        rangId: scope.rangId ? scope.rangId : 0,
      };
      this.dialogFormVisible = true;
      this.editBoolean = true;
    },

    // 删除模型类型
    remove(index) {
      this.$confirm("确定是否要删除" + index.categoryName, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        this.$delete(this.baseURL + this.site.deleteModalType, index.id).then(
          (res) => {
            if (res.code == 0) {
              this.$message.success("删除成功");
              this.dialogFormVisible = false;
              // this.tableData.splice(this.tableData.findIndex(e => e.id == index.id), 1)
              this.getData();
            } else {
              this.$message.error(res.msg);
            }
          }
        );
      });
    },

    // 添加编辑模型类型
    addMenu(formName) {
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          // 判断是编辑 还是添加
          if (this.editBoolean) {
            // 编辑
            self
              .$post(self.baseURL + self.site.editModalType, this.ruleForm)
              .then((res) => {
                console.log(res);
                if (res.code == 0) {
                  this.$message.success("修改成功");
                  this.dialogFormVisible = false;
                  this.editBoolean = false;
                  this.getData();
                } else {
                  this.$message.error(res.msg);
                }
              });
          } else {
            // 添加
            self
              .$put(self.baseURL + self.site.addModalType, this.ruleForm)
              .then((res) => {
                if (res.code == 0) {
                  this.$message.success("添加成功");
                  this.dialogFormVisible = false;
                  this.getData();
                  this.$refs[formName].clearValidate();
                } else {
                  this.$message.error(res.msg);
                }
              });
          }
        } else {
          return false;
        }
      });
    },

    resetForm(formName) {
      this.dialogFormVisible = false;
      this.editBoolean = false;
      this.$refs[formName].clearValidate();
    },
  },
  mounted() {
    this.getData();
    let userData = JSON.parse(sessionStorage.getItem('user'));
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;
  },
};
</script>
<style scoped></style>
