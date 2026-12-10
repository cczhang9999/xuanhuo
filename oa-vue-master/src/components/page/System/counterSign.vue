<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <!-- <div class="card-search">
          <div class="card-search-flex">
            <div class="card-search-first">
              <div class="card-search-first-all" @click="handleSearchAllType">全部</div>
            </div>
            <div class="card-search-left" :style="styleOption">
              <div class="card-search-type" v-for="(value, name, index) in modelList" :key="index">
                <div class="card-search-type-name">{{ name }}</div>
                <div class="card-search-type-link">
                  <div class="card-search-type-item" v-for="(item, i) in value" :key="i">
                    <div
                      :class="[currentD == i && currentI == index ? 'card-search-type-active' : '', 'card-search-type-text']"
                      @click="headleSearchTypeName(item.key, i, index)">{{ item.name }}</div>
                  </div>
                </div>
              </div>
            </div>
            <div class="card-search-right">
              <div class="card-search-unfold" @click="handleUnfold">{{ arrowText }}<i :class="arrowIcon"></i></div>
            </div>
          </div>
        </div> -->

        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input placeholder="请输入会签名称" size="small" v-model="search" suffix-icon="el-icon-search" clearable
                class="filter-item" v-on:input="onsearch">
                <template slot="prepend">会签名称</template>
              </el-input>
            </el-col>
            <el-col :span="4">
              <el-button v-if="buttons.addSign_btn" type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="dialogForm()">添加会签</el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border size="medium">

          <el-table-column align="center" prop="name" label="会签名称" width="">
          </el-table-column>
          <el-table-column align="center" prop="code" label="会签编码" width="">
          </el-table-column>
          <el-table-column align="center" prop="modelKey" label="模型" width="">
          </el-table-column>
          <el-table-column align="center" prop="nodeName" label="节点" width="">
          </el-table-column>
          <el-table-column align="center" prop="label" label="平台/项目" width="100">
          </el-table-column>
          <el-table-column align="center" prop="groupName" label="用户组" width="300">
            <template slot-scope="scope">
              <el-tag type="info" style="margin: 0 0 5px 5px;" size="small" v-for="(item, index) in scope.row.groups"
                :key=index>
                {{ item }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="createTime" label="创建时间" width="">
          </el-table-column>
          <el-table-column v-if="buttons.editSign_btn || buttons.distributeSign_btn || buttons.deleteSign_btn"
            label="操作" align="center" width="280">
            <template slot-scope="scope">
              <el-button v-if="buttons.editSign_btn" type="primary" icon="el-icon-edit" @click="dialogForm(scope)"
                size="mini">编辑</el-button>
              <el-button v-if="buttons.distributeSign_btn" type="primary" icon="el-icon-finished"
                @click="handleEdit(scope.row)" size="mini">分配
              </el-button>
              <el-button v-if="buttons.deleteSign_btn" type="primary" icon="el-icon-delete" @click="remove(scope.row)"
                size="mini">删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper"
              :total=total>
            </el-pagination>
          </div>
        </footer>

        <!-- 添加会签 -->
        <el-dialog @close="resetForm('ruleForm')" :title="ruleForm.name ? '编辑会签' : '添加会签'"
          :visible.sync="dialogFormVisible" :close-on-click-modal="false" center width="30%">
          <el-form size="small" label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm">
            <el-form-item label="会签名称" prop="name">
              <el-input v-model="ruleForm.name" placeholder="请输入会签名称" clearable></el-input>
            </el-form-item>
            <el-form-item label="会签编码" prop="code">
              <el-input v-model="ruleForm.code" placeholder="请输入会签code" clearable></el-input>
            </el-form-item>
            <!-- <el-form-item label="模型" prop="modelKey">
          <el-input v-model="ruleForm.modelKey" placeholder="请输入模型modelKey"></el-input>
        </el-form-item> -->
            <el-form-item label="模型" prop="modelKey">
              <el-select v-model="ruleForm.modelKey" placeholder="请选择模型" @change="select" filterable style="width:100%">
                <el-option v-for="item in models" :key="item.key" :label="item.name" :value="item.key">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="节点" prop="nodeId">
              <el-select v-model="ruleForm.nodeId" placeholder="请选择节点" style="width:100%">
                <template v-if="points.length != 0">
                  <el-option v-for="item in points" :label="item.node.name" :value="item.node.id" :key="item.node.id">
                  </el-option>
                </template>
                <template v-if="option.length != 0">
                  <el-option-group v-for="group in option" :label="group.label" :key="group.label">
                    <el-option v-for="item in group.options" :key="item.node.id" :label="item.node.name"
                      :value="item.node.id">
                    </el-option>
                  </el-option-group>
                </template>

              </el-select>
            </el-form-item>
            <el-form-item label="平台/项目">
              <el-input v-model="ruleForm.label" placeholder="请输入平台/项目" clearable></el-input>
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
            <el-button size="small" v-if="meth == 'put'" type="primary" icon="el-icon-check"
              @click="addUser('ruleForm')">提
              交</el-button>
            <el-button size="small" v-else type="primary" icon="el-icon-check" @click="editUser('ruleForm')">提 交
            </el-button>
          </div>
        </el-dialog>

        <!-- 分配用户组 -->
        <el-dialog title="分配用户组" :visible.sync="dialogFormVisible1" :close-on-click-modal="false" center width="30%">
          <el-button size="small" type="primary" @click="addgroup" icon="el-icon-circle-plus-outline">增加用户组
          </el-button>
          <table class="dialog-table">
            <tbody>
              <tr class="dialog-table-tr" v-for="(itemGp, index) in groups" :key="'g_' + index">
                <td class="dialog-table-td">
                  <el-select size="small" v-model='groups[index]' placeholder="请选择用户组" filterable style="width:100%;">
                    <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>
                </td>
                <td class="dialog-table-td">
                  <el-button size="small" type="text" icon="el-icon-delete" @click="removegroup(index)">删 除
                  </el-button>
                </td>
              </tr>
            </tbody>
          </table>

          <div slot="footer" class="dialog-footer">
            <el-button size="small" type="info" icon="el-icon-close" @click="dialogFormVisible1 = false">关 闭</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" @click="counterSignAllocateGroup('ruleForm')">
              提 交</el-button>
          </div>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/counterSign"></iframe>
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
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/counterSign`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },

      currentI: null,
      currentD: null,
      switch_arrow: false,
      arrowText: '展开',
      arrowIcon: 'el-icon-arrow-down',
      styleOption: {
        maxHeight: '82px',
      },

      search: '',
      modelKey: '',
      tableData: [],
      modelList: [],
      total: 0,
      page: 1,
      limit: 10,
      dialogFormVisible: false,
      dialogFormVisible1: false,
      ruleForm: {
        name: '',
        code: '',
        nodeId: '',
        modelKey: '',
        label: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入会签名称', trigger: 'blur' }
        ],
        code: [
          { required: true, message: '请输入会签code', trigger: 'blur' }
        ],
        modelKey: [
          { required: true, message: '请输入模型modelKey', trigger: 'blur' }
        ],
        nodeId: [
          { required: true, message: '请输入节点nodeId', trigger: 'blur' }
        ],
      },
      routes: [],
      routesID: '',
      loading: true,
      loption: true,
      meth: '',
      options: [],
      groups: [""],
      models: [],
      points: [],
      option: [],
      buttons: []
    }
  },
  computed: {

  },
  methods: {
    /** 查询全部分类 */
    // handleSearchAllType() {
    //   this.currentI = null;
    //   this.currentD = null;
    //   this.modelKey = '';
    //   this.getData();
    // },
    /** 展开关闭分类 */
    // handleUnfold() {
    //   if (this.switch_arrow) {
    //     this.arrowText = '展开'
    //     this.arrowIcon = 'el-icon-arrow-down'
    //     this.styleOption = {maxHeight:'82px'}
    //     this.switch_arrow = false;
    //   } else {
    //     this.arrowText = '收起'
    //     this.arrowIcon = 'el-icon-arrow-up'
    //     this.styleOption = {height:'auto'}
    //     this.switch_arrow = true;
    //   }
    // },
    /** 点击分类名称查询 */
    // headleSearchTypeName(key, i, index) {
    //   this.currentI = index;
    //   this.currentD = i;
    //   this.modelKey = key;
    //   this.getData();
    // },

    // getModelList() {
    //   let self = this;
    //   let options = [];
    //   self
    //     .$get(self.baseURL + self.site.processList + "/" + this.user_id)
    //     .then((res) => {
    //       if (res.code == 0) {
    //         self.modelList = res.object;
    //       }
    //     });
    // },

    onsearch() {
      this.page = 1
      this.getSaerch()
    },

    getSaerch() {
      let self = this
      self.loading = true
      self.$get(self.baseURL + self.site.counterSignOList, {
        page: self.page,
        size: self.limit,
        name: self.search,
        modelKey: self.modelKey
      }).then(res => {
        if (res.code == 0) {
          self.tableData = res.object.content
          self.total = res.object.totalElements
        } else {
          self.$message.error(res.msg)
        }
        self.loading = false
      }).catch(error => {

      })
    },

    // 翻页
    handleCurrentChange(val) {
      this.page = val;
      this.getSaerch()
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getSaerch();
    },

    /** 获取模型列表 */
    modelData() {
      this.$get(this.baseURL + this.site.modelListn).then(res => {
        if (res.code == 0) {
          this.models = res.object
        }
      })
    },

    select(e) {
      this.option = []
      this.points = []
      this.ruleForm.nodeId = ""
      this.models.find(item => {
        if (item.key == e) {
          this.nodeData(item.key)
        }
      })
    },

    nodeData(modelKey) {
      this.$get(this.baseURL + this.site.processFlow + "/" + modelKey).then(res => {
        if (res.code == 0) {
          let options = []
          if (res.object.sub.length != 0) {
            options = [
              { label: '一级流程', options: res.object.main }
            ];
            for (let i = 0; i < res.object.sub.length; i++) {
              options.push({
                label: res.object.sub[i].title,
                options: res.object.sub[i].nodes
              })
            }
            this.option = options
          } else {
            this.points = res.object.main
          }
        }
      })
    },

    /** 监控权限分配，实时生效 */
    handleChange(value, direction, movedKeys) {
      // console.log(movedKeys)
      // this.user = movedKeys
    },

    /** 新增会签(编辑会签) */
    dialogForm(scope) {
      this.dialogFormVisible = true
      if (scope) {
        this.nodeData(scope.row.modelKey)
        this.meth = 'post'
        this.ruleForm = {
          id: scope.row.id,
          name: scope.row.name,
          code: scope.row.code,
          modelKey: scope.row.modelKey,
          nodeId: scope.row.nodeId,
          label: scope.row.label
        }
      } else {
        this.ruleForm = {
          name: '',
          code: '',
          nodeId: '',
          modelKey: ''
        },
          this.meth = 'put'
      }
    },

    /** 删除会签 */
    remove(index) {
      this.$confirm('确定是否要删除' + index.name, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$delete(this.baseURL + this.site.counterSignDelete, index.id).then(res => {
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

    /** 添加会签 */
    addUser(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self
            .$put(self.baseURL + self.site.counterSignAdd, this.ruleForm)
            .then(res => {
              if (res.code == 0) {
                this.$message.success('添加成功')
                this.dialogFormVisible = false
                this.$refs[formName].resetFields()
                this.getSaerch()
              } else {
                this.$message.error(res.msg)
              }

            })
        } else {
          return false
        }
      })
    },

    /** 编辑会签 */
    editUser(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self
            .$post(self.baseURL + self.site.counterSignUpdate, this.ruleForm)
            .then(res => {
              if (res.code == 0) {
                this.$message.success('修改成功')
                this.dialogFormVisible = false
                this.$refs[formName].resetFields()
                this.getSaerch()
              } else {
                this.$message.error(res.msg)
              }

            })
        } else {
          return false
        }
      })
    },
    resetForm(formName) {
      this.option = []
      this.points = []
      this.dialogFormVisible = false
      this.$refs[formName].resetFields()
    },

    handleEdit(row) {
      let self = this
      self.routesID = row.id
      if (row.groupLine) {
        self.groups = row.groupLine.split(',')
      }
      // 根据当前会签模型获取用户组列表
      self.$get(self.baseURL + self.site.groupList, {
        modelKey: row.modelKey
      }).then(res => {
        if (res.code == 0) {
          let options = res.object
          self.options = []
          options.forEach(e => {
            self.options.push({
              label: e.groupName,
              value: e.id
            });
          });
          self.dialogFormVisible1 = true;
        }
      });
    },

    addgroup() {
      this.groups.push('')
    },

    removegroup(index) {
      this.groups.splice(index, 1);
    },

    counterSignAllocateGroup() {
      let arr2 = this.groups.slice(0);
      let data = {
        groupIds: arr2.join(',')
      }
      this.$post(this.baseURL + this.site.counterSignAllocateGroup + "/" + this.routesID, data)
        .then(res => {
          if (res.code == 0) {
            this.dialogFormVisible1 = false
            this.$message.success(res.msg)
            this.groups = ['']
            this.getSaerch()
          } else {
            this.$message.error(res.msg)
          }
        })
    }
  },
  mounted() {
    this.getSaerch()
    this.modelData()
    // this.getModelList()
    let userData = JSON.parse(sessionStorage.getItem('user'))
    this.user_id = userData.user.id;
    let buttons = {}
    userData.buttons.forEach(e => {
      buttons[e.code] = true
    })
    this.buttons = buttons
  }
}
</script>
<style lang="scss" scoped>
// @import "../Process/process.scss";
.dialog-table {
  width: 100%;
  margin-top: 10px;
  border-collapse: collapse;

  &-td {
    padding: 10px;
    text-align: center;
    border: 1px solid #dfe6ec;
  }
}

.iframe {
  width: 100%;
  height: 700px;
}

.content-main {
  overflow: auto;
}
</style>