<template>
  <main class="content-main">

    <div class="filter-container card-search">
      <el-button v-if="buttons.addMenu_btn" type="primary" icon="el-icon-circle-plus-outline" size="small"
        @click="dialogForm()">添加菜单</el-button>
    </div>

    <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" row-key="id" stripe border
      :tree-props="{children: 'children', hasChildren: 'hasChildren'}" class="table" size="medium">
      <el-table-column align="center" prop="name" label="菜单名称" width="">
      </el-table-column>
      <el-table-column align="center" prop="url" label="菜单路径" width="">
      </el-table-column>
      <el-table-column align="center" prop="icon" label="菜单图标" width="">
      </el-table-column>
      <el-table-column v-if="buttons.editMenu_btn || buttons.deleteMenu_btn || buttons.addChildMenu_btn" label="操作"
        align="center" width="280">
        <template slot-scope="scope">
          <el-button v-if="buttons.addChildMenu_btn" type="primary" icon="el-icon-circle-plus-outline"
            @click="dialogForm(scope.row,true)" size="mini">
            添加</el-button>
          <el-button v-if="buttons.editMenu_btn" type="primary" icon="el-icon-edit" @click="editForm(scope.row)"
            size="mini">编辑
          </el-button>
          <el-button v-if="buttons.deleteMenu_btn" type="primary" icon="el-icon-delete" @click="remove(scope.row)"
            size="mini">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加菜单 -->
    <el-dialog :title="editBoolean?'编辑菜单':'添加菜单'" :visible.sync="dialogFormVisible" @close="resetForm('ruleForm')"
      :close-on-click-modal="false" center width="30%">
      <el-form size="small" label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm">
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请输入菜单名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="菜单路径" prop="url">
          <el-input v-model="ruleForm.url" placeholder="请输入菜单地址" clearable></el-input>
        </el-form-item>
        <el-form-item label="菜单图标" prop="icon">
          <el-input v-model="ruleForm.icon" placeholder="请输入菜单图标" clearable></el-input>
        </el-form-item>
        <el-form-item label="菜单编号">
          <el-input v-model="ruleForm.seq" placeholder="请输入菜单编号，用来排序菜单栏位置" clearable></el-input>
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
import { setTimeout } from 'timers'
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
        id: '',
        parentId: '',
        name: '',
        url: '',
        icon: '',
        seq: ''
      },
      rules: {
        name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
        url: [{ required: true, message: '请输入菜单地址', trigger: 'blur' }],
      },
      loading: true,
      buttons: []
    }
  },
  computed: {},
  methods: {
    // 获取菜单列表
    getData(data) {
      let self = this
      self.$get(self.baseURL + self.site.GetUsers, data).then(res => {
        if (res.code == 0) {
          this.tableData = res.object
          // this.total = res.totalPages
        }
        this.loading = false
      })
    },
    // 新增菜单
    dialogForm(parentId) {
      if (parentId) {
        this.ruleForm.parentId = parentId.id
      }
      this.dialogFormVisible = true
    },
    //编辑菜单
    editForm(scope) {
      console.log(scope)
      this.ruleForm = {
        id: scope.id,
        name: scope.name,
        url: scope.url,
        icon: scope.icon,
        seq: scope.seq
      }

      this.dialogFormVisible = true
      this.editBoolean = true
    },
    // 删除菜单
    remove(index) {
      console.log(index)
      this.$confirm('确定是否要删除' + index.name, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        this.$delete(this.baseURL + this.site.removeMenu, index.id).then(res => {
          if (res.code == 0) {
            this.$message.success('删除成功');
            this.dialogFormVisible = false;
            // this.tableData.splice(this.tableData.findIndex(e => e.id == index.id), 1)
            this.getData()
          } else {
            this.$message.error(res.msg);
          }
        })
      })

    },
    // 翻页
    // handleCurrentChange(val) {
    //   let self = this
    //   let data = {
    //     pageNumber: val
    //   }
    //   this.getData(data)
    //   this.$message.success(`第${val}页`)
    // },
    // 添加编辑菜单
    addMenu(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          // 判断是编辑 还是添加
          if (this.editBoolean) {
            // 编辑
            self.$post(self.baseURL + self.site.updateMenu, this.ruleForm).then(res => {
              if (res.code == 0) {
                this.$message.success('修改成功');
                this.dialogFormVisible = false
                this.editBoolean = false
                this.$refs[formName].resetFields()
                this.getData()
              } else {
                this.$message.error(res.msg);
              }
            })
          } else {
            let data = {
              name: this.ruleForm.name,
              url: this.ruleForm.url,
              icon: this.ruleForm.icon,
              seq: this.ruleForm.seq
            }
            if (this.ruleForm.parentId) {
              data.parentId = this.ruleForm.parentId
            }
            // 添加
            self.$put(self.baseURL + self.site.addMenu, data).then(res => {
              if (res.code == 0) {
                this.$message.success('添加成功');
                this.dialogFormVisible = false
                this.ruleForm.parentId = '';
                this.$refs[formName].resetFields()
                this.getData()
              } else {
                this.$message.error(res.msg);
              }
            })
          }

          this.ruleForm.id = ''
        } else {

          return false
        }
      })
    },
    resetForm(formName) {
      this.dialogFormVisible = false
      this.editBoolean = false
      Object.keys(this.ruleForm).forEach(key => this.ruleForm[key] = '');
      this.$refs[formName].resetFields()
    }
  },
  mounted() {
    this.getData()
    let userData = JSON.parse(sessionStorage.getItem('user'))
    let buttons = {}
    userData.buttons.forEach(e => {
      buttons[e.code] = true
    })
    this.buttons = buttons
  }
}
</script>
<style scoped>
</style>