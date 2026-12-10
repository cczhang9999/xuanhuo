<template>
  <main class="content-main">

    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">

        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input v-model="applyUserName" placeholder="请输入申请用户" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="onsearch">
                <template slot="prepend">申请用户</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-select class="el-col-item" v-model="status" placeholder="请选择状态" size="small" clearable
                @change="onsearch">
                <el-option v-for="item in selectStatus" :key="item.value" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-col>
            <el-col :span="8">
              <el-button v-if="buttons.addPort_btn" type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="dialogForm()">添加通讯工具</el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border align="center"
          size="medium">
          <el-table-column align="center" prop="communicationTool" label="开通工具" width="">
          </el-table-column>
          <el-table-column align="center" prop="communicationPlateform" label="开通平台" width="">
          </el-table-column>
          <el-table-column align="center" prop="applyUserName" label="申请用户" width="">
            <template slot-scope="scope">
              <el-tag size="small" type="info">{{ scope.row.applyUserName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="applyTime" label="申请时间" width="">
            <!-- <template slot-scope="scope">
          {{ scope.row.applyTime | parseTime('{y}-{m}-{d} {h}:{i}:{s}') }}
        </template> -->
          </el-table-column>
          <el-table-column align="center" prop="status" label="状态">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status == 0" type="success" size="small" effect="dark">完成</el-tag>
              <el-tag v-if="scope.row.status == 1" type="primary" size="small" effect="dark">审批中</el-tag>
              <el-tag v-if="scope.row.status == 2" type="warning" size="small" effect="dark">终止</el-tag>
              <el-tag v-if="scope.row.status == 3" type="info" size="small" effect="dark">取消</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="remark" label="备注" width="">
            <template scope="scope">
              {{ scope.row.remark != 'null' ? scope.row.remark : '' }}
            </template>
          </el-table-column>
          <el-table-column align="center" prop="processInstanceId" label="流程编号" width="">
            <template scope="scope">
              <el-tooltip effect="dark" content="查看流程" placement="top">
                <el-link type="success" @click="jump(scope, tableData)">{{
                  scope.row.processInstanceId.slice(-6)
                  }}</el-link>
              </el-tooltip>
            </template>
          </el-table-column>

          <el-table-column v-if="buttons.editPort_btn || buttons.deletePort_btn" label="操作" align="center" width="200">
            <template slot-scope="scope">
              <el-button v-if="buttons.editPort_btn" type="primary" icon="el-icon-edit" @click="editForm(scope.row)"
                size="mini">编辑</el-button>
              <el-button v-if="buttons.deletePort_btn" type="primary" icon="el-icon-delete" @click="remove(scope.row)"
                size="mini">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper" :total=total>
            </el-pagination>
          </div>
        </footer>

        <!-- 添加配置 -->
        <el-drawer @close="resetForm('ruleForm')" :title="editBoolean ? '编辑通讯工具' : '添加通讯工具'" direction="rtl"
          :visible.sync="dialogFormVisible" size="30%">
          <div class="drawer-body">
            <el-form :model="ruleForm" :rules="rules" ref="ruleForm" size="small" label-position="top">
              <el-form-item label="流程编号" prop="processInstanceId">
                <el-input class="input-width" v-model="ruleForm.processInstanceId" placeholder="请输入流程编号" clearable>
                </el-input>
              </el-form-item>
              <el-form-item label="开通工具（多选）" prop="communicationTool">
                <el-checkbox-group v-model="ruleForm.communicationTool">
                  <el-checkbox v-for="tool in tools" :label="tool" :key="tool">{{ tool }}</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              <el-form-item label="开通平台（多选）" prop="communicationPlateform">
                <el-checkbox-group v-model="ruleForm.communicationPlateform">
                  <el-checkbox v-for="plate in plates" :label="plate" :key="plate">{{ plate }}</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              <el-form-item label="申请用户" prop="applyUserId">
                <el-select class="input-width" v-model="ruleForm.applyUserId" filterable remote reserve-keyword
                  placeholder="请输入关键词" :remote-method="remoteMethod" :loading="showloading" clearable>
                  <el-option v-for="item in userList" :key="item.id" :label="item.name" :value="item.id">
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="申请时间" prop="applyTime">
                <el-date-picker class="input-width" v-model="ruleForm.applyTime" type="datetime" :clearable="false"
                  placeholder="选择日期时间">
                </el-date-picker>
              </el-form-item>
              <div style="margin-top:30px"></div>
              <el-form-item label="状态选择（单选）" prop="status">
                <el-radio-group v-model="ruleForm.status">
                  <el-radio :label="0">完成</el-radio>
                  <el-radio :label="1">进行中</el-radio>
                  <el-radio :label="2">终止</el-radio>
                  <el-radio :label="3">取消</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input class="input-width" v-model="ruleForm.remark" placeholder="请输入备注" clearable></el-input>
              </el-form-item>
            </el-form>

            <div class="drawer-footer">
              <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
              <el-button size="small" type="primary" icon="el-icon-check" @click="addMenu('ruleForm')"
                :loading="btnLoading">提
                交</el-button>
            </div>

          </div>
        </el-drawer>
      </el-tab-pane>

      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe"
          src="https://flow-control-uat.zfit888.com/#/oa/communicationDetail"></iframe>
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
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/communicationDetail`,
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
      userList: [],
      btnLoading: false,
      showloading: false,
      tools: ['QQ', 'WebChat', 'Skype', 'Telegram'],
      selectTools: [
        {
          value: '0',
          label: 'QQ'
        },
        {
          value: '1',
          label: 'WebChat'
        },
        {
          value: '2',
          label: 'Skype'
        },
        {
          value: '3',
          label: 'Telegram'
        }
      ],
      plates: ['工作机', '办公电脑'],
      selectPlates: [
        {
          value: 0,
          label: '工作机'
        },
        {
          value: 1,
          label: '办公电脑'
        }
      ],
      selectStatus: [
        {
          value: "0",
          label: '完成'
        },
        {
          value: "1",
          label: '进行中'
        },
        {
          value: "2",
          label: '终止'
        },
        {
          value: "3",
          label: '取消'
        }
      ],
      dialogFormVisible: false,
      editBoolean: false,
      ruleForm: {
        id: '',
        processInstanceId: '',
        communicationTool: [],
        communicationPlateform: [],
        applyapplyUserId: '',
        applyTime: '',
        remark: '',
        status: ''
      },
      rules: {
        communicationTool: [{ required: true, message: '请选择开通工具', trigger: 'blur' }],
        communicationPlateform: [{ required: true, message: '请选择开通平台', trigger: 'blur' }],
        applyUserId: [{ required: true, message: '请输入申请用户名', trigger: 'blur' }],
        status: [{ required: true, message: '请选择状态', trigger: 'blur' }]
      },
      loading: true,
      buttons: [],
      applyUserName: '',
      status: ''
    }
  },
  computed: {},
  watch: {},
  methods: {
    onsearch() {
      this.page = 1
      this.getSaerch()
    },

    getSaerch() {
      let that = this
      that.loading = true
      that.$get(that.baseURL + that.site.communicationList, {
        page: that.page,
        size: that.limit,
        applyUserName: that.applyUserName,
        status: that.status
      }).then(res => {
        if (res.code == 0) {
          that.tableData = res.object.content
          that.total = res.object.totalElements
          that.loading = false
        }
      })
    },

    jump(e) {
      let pId = e.row.processInstanceId
      this.$router.push({ path: "/processParticipate", query: { id: pId } })
    },

    remoteMethod(query) {
      if (query !== '') {
        this.showloading = true
        setTimeout(() => {
          this.showloading = false
          this.$get(this.baseURL + this.site.userSearch, { search: query }).then(res => {
            this.userList = res.object
          })
        }, 200)
      } else {
        this.userList = []
      }

    },

    handleSizeChange(val) {
      this.limit = val
      this.getSaerch()
    },
    handleCurrentChange(val) {
      this.page = val
      this.getSaerch()
    },

    /** 新增通讯工具 */
    dialogForm() {
      this.ruleForm = {
        id: '',
        processInstanceId: '',
        communicationTool: [],
        communicationPlateform: [],
        applyUserId: '',
        applyTime: '',
        remark: '',
        status: ''
      }
      this.dialogFormVisible = true
    },

    /** 编辑通讯工具 */
    editForm(scope) {
      this.ruleForm.communicationTool = scope.communicationTool.split(",")
      this.ruleForm.communicationPlateform = scope.communicationPlateform.split(",")
      this.userList = [{
        id: parseInt(scope.applyUserId),
        name: scope.applyUserName
      }]
      this.ruleForm = {
        id: scope.id,
        processInstanceId: scope.processInstanceId,
        communicationTool: this.ruleForm.communicationTool,
        communicationPlateform: this.ruleForm.communicationPlateform,
        applyUserId: parseInt(scope.applyUserId),
        applyTime: scope.applyTime,
        remark: scope.remark,
        status: parseInt(scope.status)
      }
      this.dialogFormVisible = true
      this.editBoolean = true
    },

    /** 删除通讯工具 */
    remove(index) {
      this.$confirm('确定是否要删除' + index.applyUserName, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        this.$delete(this.baseURL + this.site.deleteCommunication, index.id).then(res => {
          if (res.code == 0) {
            this.$message.success('删除成功');
            this.dialogFormVisible = false;
            // this.tableData.splice(this.tableData.findIndex(e => e.id == index.id), 1)
            this.getSaerch()
          } else {
            this.$message.error(res.msg);
          }
        })
      })

    },

    /** 添加通讯工具 */
    addMenu(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self.btnLoading = true;
          // 判断是编辑 还是添加
          if (this.editBoolean) {
            // 编辑
            this.ruleForm.communicationTool = this.ruleForm.communicationTool.join(",")
            this.ruleForm.communicationPlateform = this.ruleForm.communicationPlateform.join(",")
            this.ruleForm.status = this.ruleForm.status.toString()
            self.$post(self.baseURL + self.site.editCommunication, this.ruleForm).then(res => {
              if (res.code == 0) {
                this.$message.success('修改成功');
                this.dialogFormVisible = false
                this.editBoolean = false
                this.getSaerch()
              } else {
                this.ruleForm.communicationTool = this.ruleForm.communicationTool.split(",")
                this.ruleForm.communicationPlateform = this.ruleForm.communicationPlateform.split(",")
                this.ruleForm.status = parseInt(this.ruleForm.status)
                this.$message.error(res.msg);
              }
            })
          } else {
            // 添加
            this.ruleForm.communicationTool = this.ruleForm.communicationTool.join(",")
            this.ruleForm.communicationPlateform = this.ruleForm.communicationPlateform.join(",")
            self.$put(self.baseURL + self.site.addCommunication, this.ruleForm).then(res => {
              if (res.code == 0) {
                this.$message.success('添加成功');
                this.dialogFormVisible = false
                this.getSaerch()
                this.$refs[formName].clearValidate()
              } else {
                this.ruleForm.communicationTool = this.ruleForm.communicationTool.split(",")
                this.ruleForm.communicationPlateform = this.ruleForm.communicationPlateform.split(",")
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
      this.btnLoading = false
      this.$refs[formName].clearValidate()
    }
  },
  mounted() {

    let userData = JSON.parse(sessionStorage.getItem('user'))
    let buttons = {}
    userData.buttons.forEach(e => {
      buttons[e.code] = true
    })
    this.buttons = buttons
    this.getSaerch()
  }
}
</script>
<style scoped>
.drawer-body {
  padding: 0 20px 20px 20px;
}

.iframe {
  width: 100%;
  height: 700px;
}
</style>