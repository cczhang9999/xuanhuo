<template>
  <main>
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input placeholder="请输入按钮名称" v-model="search" size="small" suffix-icon="el-icon-search" clearable
                class="filter-item" v-on:input="onsearch">
                <template slot="prepend">按钮名称</template>
              </el-input>
            </el-col>
            <el-col :span="2">
              <el-button type="primary" size="small" icon="el-icon-circle-plus-outline" @click="dialogForm()">添加按钮
              </el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border size="small">

          <el-table-column align="center" prop="name" label="按钮名称" width="">
          </el-table-column>
          <el-table-column align="center" prop="code" label="按钮编码" width="">
          </el-table-column>
          <el-table-column align="center" prop="status" label="按钮状态" width="">
            <template slot-scope="scope">
              <el-switch :value='scope.row.status == "0" ? true : false' @change="onSwitch(scope.row)" active-text="开"
                inactive-text="关">
              </el-switch>
            </template>
          </el-table-column>

          <el-table-column label="操作" align="center" width="200">
            <template slot-scope="scope">
              <el-button type="text" @click="dialogForm(scope)" size="mini" icon="el-icon-edit">编辑</el-button>
              <el-button type="text" @click="remove(scope.row)" size="mini" icon="el-icon-delete">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @current-change="handleCurrentChange" layout="prev, pager, next"
              :page-count="this.total">
            </el-pagination>
          </div>
        </footer> -->

        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
              layout="total, sizes, prev, pager, next, jumper" :total="total">
            </el-pagination>
          </div>
        </footer>

        <!-- 添加按钮 -->
        <el-dialog @close="resetForm('ruleForm')" :title="ruleForm.username ? '编辑按钮' : '添加按钮'" :close-on-click-modal="false"
          center :visible.sync="dialogFormVisible" width="30%">
          <el-form size="small" label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm">
            <el-form-item label="按钮名称" prop="name">
              <el-input v-model="ruleForm.name" placeholder="请输入按钮名称" clearable></el-input>
            </el-form-item>
            <el-form-item label="按钮编码" prop="code">
              <el-input v-model="ruleForm.code" placeholder="请输入按钮code" clearable></el-input>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
            <el-button v-if="meth == 'put'" type="primary" size="small" icon="el-icon-check"
              @click="addUser('ruleForm')">提
              交</el-button>
            <el-button v-else type="primary" size="small" icon="el-icon-check" @click="editUser('ruleForm')">提 交
            </el-button>
          </div>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/buttom"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>
  </main>
</template>

<script>
import { setTimeout } from 'timers'
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  data: function () {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/buttom`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      search: '',

      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      dialogFormVisible: false,
      ruleForm: {
        name: '',
        code: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入按钮名称', trigger: 'blur' }
        ],
        code: [
          { required: true, message: '请输入按钮code', trigger: 'blur' }
        ],
      },
      routes: [],
      routesID: '',
      loading: true,
      meth: ''
    }
  },
  computed: {

  },
  methods: {
    // 获取按钮列表
    getData(page) {
      let self = this
      self.loading = true
      self.$get(self.baseURL + self.site.buttonPageList, { page: this.page, size: this.limit, name: this.search }).then(res => {
        if (res.code == 0) {
          self.total = res.object.totalElements;
          self.tableData = res.object.content;
          self.loading = false
        }
      })
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.getData();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getData();
    },

    //监控权限分配，实时生效
    handleChange(value, direction, movedKeys) {
      // console.log(movedKeys)
      // this.user = movedKeys
    },
    // 新增按钮
    dialogForm(scope) {
      this.dialogFormVisible = true
      if (scope) {
        this.meth = 'post'
        this.ruleForm = {
          id: scope.row.id,
          name: scope.row.name,
          code: scope.row.code,
        }
      } else {
        this.meth = 'put'
        this.ruleForm = {
          id: '',
          name: '',
          code: '',
        }
      }
    },
    // 删除按钮
    remove(index) {
      console.log(index)
      this.$confirm('确定是否要删除' + index.name, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        this.$delete(this.baseURL + this.site.buttonDelete, index.id).then(res => {
          if (res.code == 0) {
            this.$message.success('删除成功')
            this.dialogFormVisible = false
            this.tableData.splice(this.tableData.findIndex(e => e.id == index.id), 1)
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    },

    // 添加按钮
    addUser(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self
            .$put(self.baseURL + self.site.buttonAdd, this.ruleForm)
            .then(res => {
              console.log(res)
              if (res.code == 0) {
                this.$message.success('添加成功')
                this.dialogFormVisible = false
                this.$refs[formName].resetFields()
                this.getData(this.page)
              } else {
                this.$message.error(res.msg)
              }

            })
        } else {
          return false
        }
      })
    },
    // 编辑按钮
    editUser(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self
            .$post(self.baseURL + self.site.buttonUpdate, this.ruleForm)
            .then(res => {
              if (res.code == 0) {
                this.$message.success('修改成功')
                this.dialogFormVisible = false
                this.$refs[formName].resetFields()
                this.getData(this.page)
              } else {
                this.$message.error(res.msg)
              }

            })
        } else {
          return false
        }
      })
    },
    onSwitch(row) {
      this.$post(this.baseURL + this.site.buttonUpdate, {
        id: row.id,
        name: row.name,
        code: row.code,
        status: row.status == '0' ? "1" : "0"
      })
        .then(res => {
          if (res.code == 0) {
            this.$message.success('修改成功')
            this.getData(this.page)
          } else {
            this.$message.error(res.msg)
          }

        })

    },
    resetForm(formName) {
      this.dialogFormVisible = false
      this.$refs[formName].resetFields()
    },

    onsearch() {
      this.getData()
    }
  },
  mounted() {
    this.getData()
  }
}
</script>
<style scoped>
.iframe {
  width: 100%;
  height: 700px;
}

.content-main {
  overflow: auto;
}
</style>