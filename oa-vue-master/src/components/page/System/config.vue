<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search clearfix">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-button type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="handleAddCategory">添加分类</el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="list" row-key="id" stripe border
          :tree-props="{ children: 'children', hasChildren: 'hasChildren' }" class="table" size="medium">
          <el-table-column align="left" prop="baseName" label="名称" width=""></el-table-column>
          <el-table-column align="center" prop="code" label="类别" width=""></el-table-column>
          <el-table-column align="center" prop="value" label="值" width=""></el-table-column>
          <el-table-column align="center" prop="seq" label="排序" width=""></el-table-column>
          <el-table-column align="center" prop="remark" label="备注" width=""></el-table-column>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <el-button type="primary" icon="el-icon-circle-plus-outline" @click="handleAddItem(scope.row)" size="mini"
                plain>添加</el-button>
              <el-button type="primary" icon="el-icon-edit" @click="handleEditItem(scope.row)" size="mini"
                plain>编辑</el-button>
              <el-button type="primary" icon="el-icon-delete" @click="handleRemoveItem(scope.row)" size="mini"
                plain>删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 添加子项 -->
        <el-dialog :title="editBoolean ? '编辑流程配置信息' : '添加流程配置信息'" :visible.sync="formVisible"
          @close="resetForm('ruleForm')" :close-on-click-modal="false" center width="30%">

          <el-form size="small" label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm">
            <el-form-item label="名称" prop="baseName">
              <el-input v-model="ruleForm.baseName" placeholder="请输入名称" clearable></el-input>
            </el-form-item>
            <el-form-item label="类别" prop="code">
              <el-input v-model="ruleForm.code" placeholder="请输入" clearable></el-input>
            </el-form-item>
            <el-form-item label="值">
              <el-input v-model="ruleForm.value" placeholder="请输入值" clearable></el-input>
            </el-form-item>
            <el-form-item label="排序">
              <el-input-number v-model="ruleForm.seq" :min="0" :max="100"></el-input-number>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="ruleForm.remark" placeholder="请输入备注" clearable></el-input>
            </el-form-item>
          </el-form>

          <div slot="footer" class="dialog-footer">
            <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" @click="submitAddCategory('ruleForm')">提
              交</el-button>
          </div>

        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/config"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  data: function () {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/config`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      list: [],
      loading: true,
      editBoolean: null,
      formVisible: false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      ruleForm: {
        baseName: '',
        code: '',
        value: '',
        seq: 0,
        remark: ''
      },
      rules: {
        baseName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        code: [{ required: true, message: '请输入类别', trigger: 'blur' }]
      },
    };
  },
  computed: {},
  watch: {},
  created() {
    this.getBasicConfigList();
  },
  methods: {
    getBasicConfigList() {
      let that = this;
      that.loading = true;
      that.$get(that.baseURL + that.site.basicConfigList, {}).then((res) => {
        if (res.code == 0) {
          // 只能添加三层，添加按钮显示
          res.object.forEach(elem => {
            elem.add = true;
            elem.children.forEach(item => {
              item.add = true;
            });
          });
          that.list = res.object;
          that.loading = false;
        }
      })
    },

    handleAddCategory() {
      let that = this;
      that.editBoolean = false;
      that.formVisible = true;
    },

    handleAddItem(item) {
      let that = this;
      that.editBoolean = false;
      that.formVisible = true;
      that.ruleForm.parentId = item.id;
    },

    handleEditItem(item) {
      let that = this;
      that.editBoolean = true;
      that.formVisible = true;
      that.ruleForm = {
        id: item.id,
        baseName: item.baseName,
        code: item.code,
        value: item.value,
        seq: item.seq,
        remark: item.remark
      }
    },

    submitAddCategory(formName) {
      let that = this
      that.$refs[formName].validate(valid => {
        if (valid) {
          if (that.editBoolean) {
            // 编辑
            that.$post(that.baseURL + that.site.basicConfigUpdate, that.ruleForm).then(res => {
              if (res.code == 0) {
                this.$message.success('编辑成功')
                this.formVisible = false
                this.$refs[formName].resetFields()
                this.getBasicConfigList()
              } else {
                this.$message.error(res.msg)
              }
            })
          } else {
            // 新增
            that.$put(that.baseURL + that.site.basicConfigAdd, that.ruleForm).then(res => {
              if (res.code == 0) {
                this.$message.success('添加成功')
                this.formVisible = false
                this.$refs[formName].resetFields()
                this.getBasicConfigList()
              } else {
                this.$message.error(res.msg)
              }
            })
          }
        } else {
          return false
        }
      })
    },

    handleRemoveItem(item) {
      let that = this
      that.$confirm('确定是否要删除：' + item.baseName + '？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        that.$delete(that.baseURL + that.site.basicConfigDelete, item.id).then(res => {
          if (res.code == 0) {
            that.$message.success('删除成功');
            that.getBasicConfigList();
          } else {
            that.$message.error(res.msg);
          }
        })
      })
    },

    resetForm(formName) {
      let that = this
      that.formVisible = false
      that.editBoolean = null
      that.ruleForm = {
        baseName: '',
        code: '',
        value: '',
        seq: 0,
        remark: ''
      }
      that.$refs[formName].resetFields()
    }
  }
};
</script>
<style lang="scss" scoped>
.item-row {
  // padding: 10px;
  display: flex;
  flex-flow: wrap;
  align-items: center;
}

.item-row-box {
  flex: 0 0 25%;
}

.iframe {
  width: 100%;
  height: 1400px;
}

.content-main {
  overflow: auto;
}
</style>