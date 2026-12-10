<template>

  <main class="content-main">

    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input v-model="code" size="small" suffix-icon="el-icon-search" class="filter-item" placeholder="请输入编码"
                clearable v-on:input="onsearch">
                <template slot="prepend">编码</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="value" size="small" suffix-icon="el-icon-search" class="filter-item"
                placeholder="请输入编码值" clearable v-on:input="onsearch">
                <template slot="prepend">编码值</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-button v-if="buttons.addDeploy_btn" type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="dialogForm()">添加配置</el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border align="center"
          size="medium">
          <el-table-column align="center" prop="code" label="编码" width="">
          </el-table-column>
          <el-table-column align="center" prop="value" label="值" width="">
          </el-table-column>
          <el-table-column align="center" prop="remark" label="描述" width="">
          </el-table-column>

          <el-table-column v-if="buttons.editDeploy_btn || buttons.deleteDeploy_btn" label="操作" align="center"
            width="200">
            <template slot-scope="scope">
              <el-button v-if="buttons.editDeploy_btn" type="primary" icon="el-icon-edit" @click="editForm(scope.row)"
                size="mini">编辑
              </el-button>
              <el-button v-if="buttons.deleteDeploy_btn" type="primary" icon="el-icon-delete" @click="remove(scope.row)"
                size="mini">删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper"
              :total="total">
            </el-pagination>
          </div>
        </footer>

        <!-- 添加配置 -->
        <el-dialog @close="resetForm('ruleForm')" :title="editBoolean ? '编辑配置' : '添加配置'"
          :visible.sync="dialogFormVisible" :close-on-click-modal="false" center width="30%">
          <el-form label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm" size="small">
            <el-form-item label="编码" prop="code">
              <el-input v-model="ruleForm.code" placeholder="请输入code码" clearable></el-input>
            </el-form-item>
            <el-form-item label="值" prop="value">
              <el-input v-model="ruleForm.value" placeholder="请输入变量值" clearable></el-input>
            </el-form-item>
            <el-form-item label="描述" prop="remark">
              <el-input v-model="ruleForm.remark" placeholder="请输入remark" type="textarea" autosize></el-input>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" @click="addMenu('ruleForm')">提 交</el-button>
          </div>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/deploy"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>

    </el-tabs>
  </main>
</template>

<script>
import { setTimeout } from "timers";
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  data: function () {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/deploy`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      code: "",
      value: "",
      dialogFormVisible: false,
      editBoolean: false,
      ruleForm: {
        id: "",
        code: "",
        remark: "",
        value: "",
      },
      rules: {
        code: [{ required: true, message: "请输入code码", trigger: "blur" }],
        // remark: [{ required: true, message: '请输入remark', trigger: 'blur' }],
        value: [{ required: true, message: "请输入变量值", trigger: "blur" }],
      },
      loading: true,
      buttons: [],
    };
  },
  computed: {},
  watch: {},
  methods: {

    onsearch() {
      this.page = 1
      this.getSaerch()
    },

    getSaerch() {
      this.loading = true;
      this.$get(this.baseURL + this.site.deployList, {
        page: this.page,
        size: this.limit,
        code: this.code,
        value: this.value,
      }).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object.content;
          this.total = res.object.totalElements;
          this.loading = false;
        }
      });
    },

    handleSizeChange(val) {
      this.limit = val;
      this.getSaerch();
    },
    handleCurrentChange(val) {
      this.page = val
      this.getSaerch()
    },
    // handleSearch() {},

    /** 新增配置 */
    dialogForm() {
      this.ruleForm = {
        id: "",
        code: "",
        remark: "",
        value: "",
      };
      this.dialogFormVisible = true;
    },

    /** 编辑配置 */
    editForm(scope) {
      this.ruleForm = {
        id: scope.id,
        code: scope.code,
        remark: scope.remark,
        value: scope.value,
      };
      this.dialogFormVisible = true;
      this.editBoolean = true;
    },

    /** 删除配置 */
    remove(index) {
      this.$confirm("确定是否要删除" + index.code, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        this.$delete(this.baseURL + this.site.deleteDeploy, index.id).then(
          (res) => {
            if (res.code == 0) {
              this.$message.success("删除成功");
              this.dialogFormVisible = false;
              // this.tableData.splice(this.tableData.findIndex(e => e.id == index.id), 1)
              this.getSaerch();
            } else {
              this.$message.error(res.msg);
            }
          }
        );
      });
    },

    /** 添加编辑配置 */
    addMenu(formName) {
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          // 判断是编辑 还是添加
          if (this.editBoolean) {
            // 编辑
            self
              .$post(self.baseURL + self.site.updateDeploy, this.ruleForm)
              .then((res) => {
                if (res.code == 0) {
                  this.$message.success("修改成功");
                  this.dialogFormVisible = false;
                  this.editBoolean = false;
                  this.getSaerch();
                } else {
                  this.$message.error(res.msg);
                }
              });
          } else {
            // 添加
            self
              .$put(self.baseURL + self.site.addDeploy, this.ruleForm)
              .then((res) => {
                if (res.code == 0) {
                  this.$message.success("添加成功");
                  this.dialogFormVisible = false;
                  this.getSaerch();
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
      this.$refs[formName].resetFields();
      this.editBoolean = false;
    },
  },

  mounted() {
    this.getSaerch();
    let userData = JSON.parse(sessionStorage.getItem('user'));
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;
  },
};
</script>
<style scoped>
.handle-box {
  margin-bottom: 20px;
}

.handle-select {
  width: 120px;
}

.handle-input {
  width: 300px;
  display: inline-block;
}

.del-dialog-cnt {
  font-size: 16px;
  text-align: center;
}

.table {
  width: 100%;
  font-size: 14px;
}

.red {
  color: #ff0000;
}

.mr10 {
  margin-right: 10px;
}

.iframe {
  width: 100%;
  height: 700px;
}

.content-main {
  overflow: auto;
}
</style>
