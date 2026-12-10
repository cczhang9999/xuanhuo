<template>
  <main>

    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input v-model="name" placeholder="请输入平台/项目" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="onsearch">
            <template slot="prepend">平台/项目</template>
          </el-input>
        </el-col>
        <el-col :span="8">
          <el-input v-model="groupName" placeholder="请输入审批组" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="onsearch">
            <template slot="prepend">审批组</template>
          </el-input>
        </el-col>
        <el-col :span="8">
          <!-- <el-select v-model="processKey" placeholder="请选择模型" size="small" class="el-col-item" clearable
            @change="onsearch" filterable>
            <el-option v-for="item in modelList" :key="item.key" :label="item.name" :value="item.key">
            </el-option>
          </el-select> -->
          <el-cascader
            class="el-col-item"
            placeholder="请选择流程类型"
            v-model="processKey"
            :options="modelList"
            :props="{ expandTrigger: 'hover' }"
            @change="onsearch" clearable></el-cascader>
        </el-col>
      </el-row>

      <el-row :gutter="24" style="margin-top:10px;">
        <el-col :span="8">
          <el-button v-if="buttons.addPort_btn" type="primary" size="small" icon="el-icon-circle-plus-outline"
        @click="dialogForm()">添加用户组</el-button>
        </el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border align="center" size="small">
      <el-table-column align="center" prop="name" label="平台/项目" width="150">
      </el-table-column>
      <el-table-column align="center" prop="groupName" label="审批组" width="">
      </el-table-column>
      <el-table-column align="center" prop="processKey" label="模型" width="">
      </el-table-column>
      <el-table-column align="center" prop="createTime" label="创建时间" width="">
      </el-table-column>
      <el-table-column v-if="buttons.editPort_btn || buttons.deletePort_btn" label="操作" align="center" width="200">
        <template slot-scope="scope">
          <el-button v-if="buttons.editPort_btn" type="text" icon="el-icon-edit" @click="editForm(scope.row)"
            size="mini" >编辑</el-button>
          <el-button v-if="buttons.deletePort_btn" type="text" icon="el-icon-delete" @click="remove(scope.row)"
            size="mini" >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <!-- <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10,15,20,30]" :page-size="10" :current-page.sync="page"
          layout="total, sizes, prev, pager, next, jumper" :total=total>
        </el-pagination> -->
        <el-pagination background :current-page.sync="page" @current-change="handleCurrentChange"
          layout="total, prev, pager, next" :page-count="total" :total="totals">
        </el-pagination>
      </div>
    </footer>

    <!-- 添加定制 -->
    <el-dialog @close="resetForm('ruleForm')" :title="editBoolean?'编辑用户组':'添加用户组'" :visible.sync="dialogFormVisible"
      :close-on-click-modal="false" center width="30%">
      <el-form size="small" :model="ruleForm" :rules="rules" ref="ruleForm" label-position="top">
        <el-form-item label="平台/项目" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请输入平台或项目名字"></el-input>
        </el-form-item>
        <el-form-item label="模型" prop="processKey">
          <el-select v-model="ruleForm.processKey" placeholder="请选择模型" style="width:100%">
            <el-option v-for="item in modelList" :key="item.key" :label="item.name" :value="item.key">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="用户组" prop="groupId">
          <el-select v-model="ruleForm.groupId" placeholder="请选择用户组" style="width:100%">
            <el-option v-for="item in userList" :key="item.id" :label="item.groupName" :value="item.id">
            </el-option>
          </el-select>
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
      total: 0,
      totals: 0,
      page: 1,
      limit: 10,
      dialogFormVisible: false,
      editBoolean: false,
      processKey: '',
      name: '',
      groupName: '',
      ruleForm: {
        id: '',
        processKey: '',
        name: '',
        groupId: '',
      },
      rules: {
        name: [{ required: true, message: '请输入平台或项目名', trigger: 'blur' }],
        processKey: [{ required: true, message: '请选择模型', trigger: 'blur' }],
        groupId: [{ required: true, message: '请选择用户组', trigger: 'blur' }]
      },
      loading: true,
      buttons: [],
      userList: [],
      modelList: [],
    }
  },
  computed: {},
  watch: {},
  methods: {
    onsearch() {
      if (this.name || this.processKey || this.groupName) {
        this.getSaerch()
      } else {
        this.getData()
      }
    },

    getSaerch(number) {
      let that = this;
      that.loading = true
      that.$get(that.baseURL + that.site.customAssigneeList, {
        page: number ? number : that.page = 0,
        size: that.limit,
        name: that.name,
        processKey: that.processKey[1],
        groupName: that.groupName
      }).then(res => {
        if (res.code == 0) {
          that.tableData = res.object.content
          that.total = res.object.totalPages
          that.totals = res.object.totalElements
        }
        that.loading = false
      })
    },

    /** 获取端口列表 */
    getData() {
      let that = this
      that.loading = true
      that.$get(that.baseURL + that.site.customAssigneeList, {
        page: that.page - 1,
        size: that.limit,
      }).then(res => {
        if (res.code == 0) {
          that.tableData = res.object.content
          that.total = res.object.totalPages
          that.totals = res.object.totalElements
        }
        that.loading = false
      })
    },

    getUserList() {
      this.$get(this.baseURL + this.site.groupList).then(res => {
        this.userList = res.object
      })
    },

    getModelList() {
      // this.$get(this.baseURL + this.site.modelListn).then(res => {
      //   this.modelList = res.object
      // })
      let self = this;
      let options = [];
      self
        .$get(self.baseURL + self.site.processList + "/" + this.user_id)
        .then((res) => {
          if (res.code == 0) {
            for (let key in res.object) {
              options.push({value: '', label: key, children: res.object[key]})
            }
            options.forEach(elem => {
              elem.children.forEach(item => {
                item.value = item.key;
                item.label = item.name;
              });
            });
          }
        });
      self.modelList = options;
    },

    // handleSizeChange(val) {
    //   this.limit = val
    //   this.onsearch()
    // },
    handleCurrentChange() {
      if (this.name || this.processKey || this.groupName) {
        this.getSaerch(this.page - 1)
      } else {
        this.getData()
      }
    },

    /** 新增定制 */
    dialogForm() {
      this.ruleForm = {
        id: '',
        processKey: '',
        name: '',
        groupId: '',
      }
      this.dialogFormVisible = true
    },

    /** 编辑定制 */
    editForm(scope) {
      this.ruleForm = {
        id: scope.id,
        processKey: scope.processKey,
        name: scope.name,
        groupId: scope.groupId
      }
      this.dialogFormVisible = true
      this.editBoolean = true
    },

    /** 删除定制 */
    remove(index) {
      this.$confirm('确定是否要删除' + index.name, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        this.$delete(this.baseURL + this.site.deleteCustomAssignee, index.id).then(res => {
          if (res.code == 0) {
            this.$message.success('删除成功');
            this.dialogFormVisible = false;
            // this.tableData.splice(this.tableData.findIndex(e => e.id == index.id), 1)
            this.handleCurrentChange();
          } else {
            this.$message.error(res.msg);
          }
        })
      })
    },

    /** 添加编辑定制 */
    addMenu(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          // 判断是编辑 还是添加
          if (this.editBoolean) {
            // 编辑
            self.$post(self.baseURL + self.site.updateCustomAssignee, this.ruleForm).then(res => {
              if (res.code == 0) {
                this.$message.success('修改成功');
                this.dialogFormVisible = false
                this.editBoolean = false
                this.handleCurrentChange();
              } else {
                this.$message.error(res.msg);
              }
            })
          } else {
            // 添加
            self.$put(self.baseURL + self.site.addCustomAssignee, this.ruleForm).then(res => {
              if (res.code == 0) {
                this.$message.success('添加成功');
                this.dialogFormVisible = false
                this.handleCurrentChange();
              } else {
                this.$message.error(res.msg);
              }
            })
          }
        } else {
          return false
        }
      })
    },
    resetForm(formName) {
      this.dialogFormVisible = false
      this.editBoolean = false
      this.$refs[formName].clearValidate()
    }
  },

  created() {
    this.getUserList()
    this.getModelList();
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
</style>