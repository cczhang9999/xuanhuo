<template>
  <div class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input v-model="groupName" placeholder="请输入角色组名称" size="small" suffix-icon="el-icon-search" clearable
                class="filter-item" v-on:input="onsearch">
                <template slot="prepend">角色组名称</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="userName" placeholder="请输入用户名称，按回车搜索。" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable @keyup.enter.native="onsearch">
                <template slot="prepend">用户名称</template>
              </el-input>
            </el-col>
            <el-col :span="2">
              <el-button type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="handleAddroleGroup()">添加角色组
              </el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border size="medium">
          <el-table-column align="center" prop="groupName" label="角色组名称" width="200">
          </el-table-column>
          <el-table-column align="center" label="所属用户">
            <template slot-scope="scope">
              <el-tag type="info" style="margin: 0 0 5px 5px;" size="" v-for="(item, index) in scope.row.users"
                :key="index">{{ item.name }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="description" label="备注" width="200">
          </el-table-column>

          <el-table-column align="center" label="操作" width="350">
            <template slot-scope="scope">
              <el-button class="scope-botton" @click="dialogUserForm(scope)" type="primary" size="mini"
                icon="el-icon-circle-plus-outline">新增</el-button>
              <el-button class="scope-botton" @click="dialogForm(scope)" type="primary" size="mini"
                icon="el-icon-edit">编辑</el-button>
              <el-button @click="remove(scope.row)" type="primary" size="mini" icon="el-icon-delete">删除</el-button>
              <el-button @click="handleBatchImport(scope.row)" type="primary" size="mini"
                icon="el-icon-tickets">批量导入用户</el-button>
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
      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/roleGroup"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>

    <el-dialog :title="addTitle" :visible.sync="formVisible" @close="resetForm('ruleForm')"
      :close-on-click-modal="false" center width="30%">
      <el-form label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm" size="small">
        <el-form-item label="角色组名称" prop="groupName">
          <el-input v-model="ruleForm.groupName" placeholder="请输入角色组名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="备注" prop="description">
          <el-input type="textarea" v-model="ruleForm.description"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="info" size="small" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
        <el-button type="primary" size="small" @click="handleSubmit('ruleForm')" icon="el-icon-check">提 交
        </el-button>
      </div>
    </el-dialog>

    <new-dialog :visible.sync="dialogVisible1" :title="title" :close-on-click-modal="false" center width="600px">
      <new-transfer filterable v-model="publicId" :titles="titles" :data="publicData" :props="defaultbuttonProps"
        width="40%">
        <span slot-scope="{ option }">{{ option.name }}</span>
      </new-transfer>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="dialogVisible1 = false">关 闭</el-button>
        <el-button type="primary" icon="el-icon-check" size="small" @click="confirmRole1">
          提 交
        </el-button>
      </div>
    </new-dialog>

    <el-dialog title="批量用户导入" :visible.sync="batchImport" @close="closeBatchImport()" :close-on-click-modal="false"
      center width="30%">
      <el-input type="textarea" v-model="batch.userNames" placeholder="把需要导入的用户粘贴到该文本框，每个用户名用英文逗号隔开。
例如:jstom,jsywtom,jstony..." rows="6" clearable></el-input>
      <div v-if="batchImportMsg" class="trigger-tag" style="margin-top:16px;">
        <el-alert :title="batchImportMsg" type="warning" show-icon :closable="false"></el-alert>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="clearBatchImport()">清 空</el-button>
        <el-button type="primary" size="small" :disabled="(batch.userNames.length === 0) ? true : false"
          @click="toBatchImport()" icon="el-icon-check">提 交</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import { setTimeout } from "timers";
import style from "@/styles/variables.scss";
import NewTransfer from '@/components/transfer/index'; // 优化大列表穿梭框 2021-11-09
import NewDialog from '@/components/dialog/index'; // 优化大列表穿梭框 2021-11-09
import { getHost } from '@/utils/host'

export default {
  components: { NewDialog, NewTransfer },
  inject: ["reload"],
  data: function () {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/roleGroup`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      loading: true,
      groupName: '',
      userName: '',
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      formVisible: false,
      ruleForm: {
        groupName: '',
        description: ''
      },
      batch: { // 批量用户导入相关 2021-10-10
        rid: '', // 操作的角色ID 
        userNames: '', // 要导入的用户ID，string拼接内容，直接传内容，不需要独立处理 2021-10-10
      }, //
      batchImport: false, // 批量用户导入相关 2021-10-10
      batchImportMsg: '', // 
      defaultbuttonProps: {
        key: "id",
        label: "name",
      },
      addTitle: "",
      routesID: "",
      title: "添加用户",
      titles: ["所有用户", "已有用户"],
      publicId: [],
      publicData: [],
      rules: {
        groupName: [
          { required: true, message: "请输入角色组名称", trigger: "blur" },
        ],
      },
      dialogVisible1: false
    };
  },
  computed: {},
  watch: {},
  created() {
    this.getData();
    this.getUserAllList();
  },

  methods: {
    /** 流程类型列表 */
    keyList() {
      this.$get(this.baseURL + this.site.keyList).then((res) => {
        if (res.code == 0) {
          this.progressList = res.object;
        }
      });
    },

    getUserAllList() {
      let self = this;
      self.$get(self.baseURL + self.site.userAllList).then((res) => {
        if (res.code == 0) {
          this.publicData = res.object;
        }
      });
    },

    /** 查询 */
    onsearch() {
      this.getData();
    },

    /** 获取角色列表 */
    getData() {
      let self = this;
      self.loading = true;
      self.$get(self.baseURL + self.site.roleGroupPageList, {
        groupName: self.groupName,
        userName: self.userName,
        page: self.page,
        size: self.limit
      }).then((res) => {
        if (res.code == 0) {
          self.tableData = res.object.content;
          self.total = res.object.totalElements;
          self.loading = false;
        }
      });
    },

    /** 添加角色组 */
    handleAddroleGroup() {
      this.addTitle = "新建角色组";
      this.formVisible = true;
      this.ruleForm = {
        groupName: '',
        description: ''
      }
    },

    /** 提交添加 */
    handleSubmit(formName) {
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          if (this.addTitle == "新建角色组") {



            self.$put(self.baseURL + self.site.roleGroupAdd, this.ruleForm)
              .then((res) => {
                if (res.code == 0) {
                  this.$message.success("添加成功");
                  this.formVisible = false;
                  this.$refs[formName].resetFields();
                  this.getData();
                } else {
                  this.$message.error(res.msg);
                }
              });

          } else {
            self.$post(self.baseURL + self.site.roleGroupUpdate, this.ruleForm)
              .then((res) => {
                if (res.code == 0) {
                  this.$message.success("编辑成功");
                  this.formVisible = false;
                  this.$refs[formName].resetFields();
                  this.getData();
                } else {
                  this.$message.error(res.msg);
                }
              })
          }
        } else {
          return false;
        }
      });
    },

    /** 关闭窗口 */
    resetForm(formName) {
      this.formVisible = false;
      this.$refs[formName].resetFields();
    },

    /** 新增 */
    dialogUserForm(scope) {
      this.dialogVisible1 = true;
      //存储账号ID  分配账号提交使用
      this.routesID = scope.row.id;
      let data = [];
      for (let i = 0; i <= scope.row.users.length - 1; i++) {
        data.push(scope.row.users[i].id);
      }
      this.publicId = data;
    },

    confirmRole1() {
      this.$post(
        this.baseURL + this.site.roleGroupAddUser + "/" + this.routesID,
        {
          //   gid: this.routesID,
          userIds: this.publicId.join(",")
        }
      ).then((res) => {
        if (res.code == 0) {
          this.$message.success("添加成功");
          if (this.current_user) {
            this.handleReload();
          } else {
            this.dialogVisible1 = false;
            this.getData();
          }
        } else {
          this.$message.error(res.msg);
        }
      });

    },

    /** 编辑 */
    dialogForm(scope) {
      this.addTitle = "编辑角色组";
      this.formVisible = true;
      this.ruleForm = {
        id: scope.row.id,
        groupName: scope.row.groupName,
        description: scope.row.description
      }
    },

    /** 删除 */
    remove(index) {
      this.$confirm("确定是否要删除" + index.groupName, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        this.$delete(this.baseURL + this.site.roleGroupDelete, index.id).then(
          (res) => {
            if (res.code == 0) {
              this.$message.success("删除成功");
              this.tableData.splice(
                this.tableData.findIndex((e) => e.id == index.id),
                1
              );
            } else {
              this.$message.error(res.msg);
            }
          }
        );
      });
    },

    // 批量导入用户相关
    /**
     * 开启批量导入弹窗 2021-10-10
     */
    handleBatchImport(row) {
      console.log('handleBatchImport ... ', row);
      this.batchImport = true
      this.batch.rid = row.id
    },
    /**
     * 关闭批量导入弹窗 2021-10-10
     */
    closeBatchImport() {
      this.batchImport = false;
      this.clearBatchImport();
      this.batch.rid = '';
      this.batchImportMsg = '';
    },
    /**
     * 清理批量导入内容 2021-10-10
     */
    clearBatchImport() {
      this.batch.userNames = '';
    },
    /**
     * 进行批量导入请求 2021-10-10
     */
    toBatchImport() {
      let that = this;
      let data = this.batch;
      // console.log('toBatchImport ... ', data);
      this.$post(
        this.baseURL + this.site.role.groupBatchImport + data.rid,
        data
      ).then((res) => {
        // console.log(res);
        if (res.msg) {
          // that.$message.success(res.msg);
          that.batchImportMsg = res.msg;
        }
      });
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

  },
};
</script>
<style scoped>
.scope-botton {
  margin-bottom: 10px;
}

.iframe {
  width: 100%;
  height: 700px;
}

.content-main {
  overflow: auto;
}
</style>
