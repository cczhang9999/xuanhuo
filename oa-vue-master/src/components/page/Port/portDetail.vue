<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input v-model="originIp" placeholder="请输入源IP" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="onsearch">
                <template slot="prepend">源IP</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="outerIp" placeholder="请输入NAT地址" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="onsearch">
                <template slot="prepend">NAT地址</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="processInstanceId" placeholder="请输入流程编号" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="onsearch">
                <template slot="prepend">流程编号</template>
              </el-input>
            </el-col>
          </el-row>

          <el-row :gutter="24" style="margin-top:10px;">
            <el-col :span="8">
              <el-date-picker v-model="applyTime" class="el-col-item" value-format="yyyy-MM-dd HH:mm:ss" type="datetime"
                @change="onsearch" size="small" placeholder="申请时间搜索"></el-date-picker>
            </el-col>
            <el-col :span="8">
              <el-button v-if="buttons.addPort_btn" type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="dialogForm()">添加端口映射</el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border size="meduim">
          <el-table-column align="center" prop="originIp" label="源IP" width="120">
          </el-table-column>
          <el-table-column align="center" prop="originPort" label="源端口" width="80">
          </el-table-column>
          <!-- <el-table-column align="center" prop="natType" label="NAT类型" width="">
        </el-table-column>
        <el-table-column align="center" prop="outerInterface" label="ISP1/出接口" width="">
        </el-table-column> -->
          <el-table-column align="center" prop="outerIp" label="NAT地址" width="">
          </el-table-column>
          <el-table-column align="center" prop="outerPort" label="端口" width="80">
          </el-table-column>
          <el-table-column align="center" prop="applyTime" label="申请时间" width="">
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
          <el-table-column align="center" label="状态" prop="status">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status == 0" type="success" size="small" effect="dark">完成</el-tag>
              <el-tag v-if="scope.row.status == 1" type="primary" size="small" effect="dark">审批中</el-tag>
              <el-tag v-if="scope.row.status == 2" type="warning" size="small" effect="dark">终止</el-tag>
              <el-tag v-if="scope.row.status == 3" type="info" size="small" effect="dark">取消</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="applyUserName" label="申请人" width="">
            <template slot-scope="scope">
              <el-tag size="small" type="info">{{ scope.row.applyUserName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="operateUserName" label="操作人" width="">
          </el-table-column>
          <el-table-column align="center" prop="remark" label="备注" width="">
            <template scope="scope">
              {{ scope.row.remark != 'null' ? scope.row.remark : '' }}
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
              :page-sizes="[10, 15, 20, 25]" :page-size="limit" layout="total, sizes, prev, pager, next, jumper"
              :total="total">
            </el-pagination>
          </div>
        </footer>

        <!-- 添加配置 -->
        <el-drawer @close="resetForm('ruleForm')" :title="editBoolean ? '编辑端口映射' : '添加端口映射'" direction="rtl"
          :visible.sync="dialogFormVisible" size="30%">
          <div class="drawer-body">
            <el-form label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm" size="small">
              <el-form-item label="流程编号" prop="processInstanceId">
                <el-input v-model="ruleForm.processInstanceId" placeholder="请输入流程编号" class="input-width" clearable>
                </el-input>
              </el-form-item>
              <el-form-item label="源IP" prop="originIp">
                <el-input v-model="ruleForm.originIp" placeholder="请输入源IP" class="input-width" clearable></el-input>
              </el-form-item>
              <el-form-item label="源端口" prop="originPort">
                <el-input v-model="ruleForm.originPort" placeholder="请输入源端口" class="input-width" clearable></el-input>
              </el-form-item>
              <el-form-item label="NAT地址" prop="outerIp">
                <el-input v-model="ruleForm.outerIp" placeholder="请输入NAT地址" class="input-width" clearable></el-input>
              </el-form-item>
              <el-form-item label="端口" prop="outerPort">
                <el-input v-model="ruleForm.outerPort" placeholder="请输入端口" class="input-width" clearable></el-input>
              </el-form-item>
              <div style="margin-top:30px"></div>
              <el-form-item label="流程申请状态选择：" prop="status">
                <el-radio-group v-model="ruleForm.status">
                  <el-radio :label="0">完成</el-radio>
                  <el-radio :label="1">进行中</el-radio>
                  <el-radio :label="2">终止</el-radio>
                  <el-radio :label="3">取消</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model="ruleForm.remark" placeholder="请输入备注" class="input-width" clearable></el-input>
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
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/portDetail"></iframe>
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
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/portDetail`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      btnLoading: false,
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      originIp: "",
      outerIp: "",
      applyTime: "",
      processInstanceId: "",
      dialogFormVisible: false,
      editBoolean: false,
      ruleForm: {
        id: "",
        processInstanceId: "",
        originIp: "",
        originPort: "",
        outerIp: "",
        outerPort: "",
        remark: "",
        status: "",
      },
      rules: {
        processInstanceId: [
          { required: true, message: "请输入流程编号", trigger: "blur" },
        ],
        originIp: [{ required: true, message: "请输入源IP", trigger: "blur" }],
        originPort: [
          { required: true, message: "请输入源端口", trigger: "blur" },
        ],
        outerIp: [
          { required: true, message: "请输入NAT地址", trigger: "blur" },
        ],
        outerPort: [{ required: true, message: "请输入端口", trigger: "blur" }],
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

    getSaerch(number) {
      this.loading = true;
      this.$get(this.baseURL + this.site.portList, {
        page: this.page,
        size: this.limit,
        originIp: this.originIp,
        outerIp: this.outerIp,
        applyTime: this.applyTime,
        processInstanceId: this.processInstanceId,
      }).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object.content;
          this.total = res.object.totalElements;
          this.loading = false;
        }
      });
    },

    jump(e) {
      let pId = e.row.processInstanceId;
      this.$router.push({ path: "/processParticipate", query: { id: pId } });
    },

    handleSizeChange(val) {
      this.limit = val;
      this.getSaerch();
    },
    handleCurrentChange(val) {
      this.page = val;
      this.getSaerch()
    },

    /** 新增端口 */
    dialogForm() {
      this.ruleForm = {
        id: "",
        processInstanceId: "",
        originIp: "",
        originPort: "",
        outerIp: "",
        outerPort: "",
        remark: "",
        status: "",
      };
      this.dialogFormVisible = true;
    },

    /** 编辑端口 */
    editForm(scope) {
      this.ruleForm = {
        id: scope.id,
        processInstanceId: scope.processInstanceId,
        originIp: scope.originIp,
        originPort: scope.originPort,
        outerIp: scope.outerIp,
        outerPort: scope.outerPort,
        remark: scope.remark,
        status: parseInt(scope.status),
      };
      this.dialogFormVisible = true;
      this.editBoolean = true;
    },

    /** 删除端口 */
    remove(index) {
      this.$confirm("确定是否要删除" + index.originIp, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        this.$delete(this.baseURL + this.site.deletePort, index.id).then(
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

    /** 添加编辑端口 */
    addMenu(formName) {
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          self.btnLoading = true;
          // 判断是编辑 还是添加
          if (this.editBoolean) {
            // 编辑
            this.ruleForm.status = this.ruleForm.status.toString();
            self
              .$post(self.baseURL + self.site.updatePort, this.ruleForm)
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
              .$put(self.baseURL + self.site.addPort, this.ruleForm)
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
      this.btnLoading = false;
    },
  },

  mounted() {
    let userData = JSON.parse(sessionStorage.getItem('user'));
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;
    this.getSaerch();
  },
};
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
