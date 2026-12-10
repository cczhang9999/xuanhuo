<template>
  <div class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input v-model="roleName" placeholder="请输入角色名称" size="small" suffix-icon="el-icon-search" clearable
                class="filter-item" v-on:input="onsearch">
                <template slot="prepend">角色名称</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="userName" placeholder="请输入用户名称，按回车搜索。" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable @keyup.enter.native="onsearch">
                <template slot="prepend">用户名称</template>
              </el-input>
            </el-col>
            <el-col :span="2">
              <el-button type="primary" size="small" icon="el-icon-circle-plus-outline" @click="dialogForm()">添加角色
              </el-button>
            </el-col>
            <el-col :span="2">
              <el-button type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="dialogClone()">角色权限克隆</el-button>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border size="medium">
          <el-table-column align="center" prop="roleName" label="角色名称" width="200">
          </el-table-column>
          <el-table-column align="center" label="所属用户">
            <template slot-scope="scope">
              <el-tag type="info" style="margin: 0 0 5px 5px;" size="" v-for="(item, index) in scope.row.users"
                :key="index">{{ item.name }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" label="所属角色组" width="200">
            <template slot-scope="scope">
              <el-tag type="info" style="margin: 0 0 5px 5px;" size="" v-for="(item, index) in scope.row.roleGroups"
                :key="index">{{ item.groupName }}</el-tag>
            </template>
          </el-table-column>
          <template v-if="buttons.change_defRole_btn">
            <el-table-column align="center" prop="isDefault" label="默认角色" width="120">
              <template slot-scope="scope">
                <el-switch v-model="scope.row.isDefault" @change="onSwitch(scope.row)" active-value="1"
                  inactive-value="0" active-text="开" inactive-text="关">
                </el-switch>
              </template>
            </el-table-column>
          </template>
          <el-table-column align="center" prop="description" label="备注" width="200">
          </el-table-column>

          <el-table-column align="center" label="操作" width="350">
            <template slot-scope="scope">
              <el-button class="scope-botton" @click="dialogUserForm(scope)" type="text" size="mini"
                icon="el-icon-circle-plus-outline">添加用户</el-button>
              <el-button v-if="buttons.editRole_btn" class="scope-botton" @click="dialogForm(scope)" type="text"
                size="mini" icon="el-icon-edit">编辑角色</el-button>
              <br />
              <el-button v-if="buttons.deleteRole_btn" @click="remove(scope.row)" type="text" size="mini"
                icon="el-icon-delete">删除角色</el-button>
              <el-button v-if="buttons.distributeProgress_btn" @click="distribute(scope.row)" type="text" size="mini"
                icon="el-icon-finished">流程权限</el-button>
              <br />
              <el-button v-if="buttons.addUserGroup_btn" class="scope-botton" @click="handleAddRoleGroup(scope)"
                type="text" size="mini" icon="el-icon-circle-plus-outline">添加角色组</el-button>
              <el-button v-if="buttons.addUserGroup_btn" class="scope-botton" @click="handleRoleCopy(scope.row)"
                type="text" size="mini" icon="el-icon-document-copy">克隆角色</el-button>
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
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/Role"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>



    <!-- 添加角色 -->
    <el-dialog :title="group_name" :visible.sync="dialogFormVisible" @close="resetForm('ruleForm')"
      :close-on-click-modal="false" center width="30%">
      <el-form label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm" size="small">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="ruleForm.roleName" placeholder="请输入角色名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="备注" prop="description">
          <el-input type="textarea" v-model="ruleForm.description"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
        <el-button size="small" v-if="meth == 'put'" type="primary" @click="addrole('ruleForm')" icon="el-icon-check">提
          交</el-button>
        <el-button v-else type="primary" size="small" @click="editRole('ruleForm')" icon="el-icon-check">提 交
        </el-button>
      </div>
    </el-dialog>

    <!-- 克隆角色，角色名称 -->
    <el-dialog title="克隆角色" :visible.sync="copyDialogVisible" @close="resetCopyForm('copyForm')"
      :close-on-click-modal="false" center width="30%">
      <el-form label-position="top" :model="copy_data" :rules="copy_rules" ref="copyForm" size="small">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="copy_data.roleName" placeholder="请输入角色名称" clearable></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetCopyForm('copyForm')">关 闭</el-button>
        <el-button type="primary" size="small" @click="copyRole('copyForm')" icon="el-icon-check">提 交</el-button>
      </div>
    </el-dialog>

    <!-- 批量导入用户 2021-10-09 -->
    <el-dialog title="批量用户导入" :visible.sync="batchImport" @close="closeBatchImport()" :close-on-click-modal="false"
      center width="30%">
      <el-input type="textarea" v-model="batch.userIds" placeholder="把需要导入的用户粘贴到该文本框，每个用户名用英文逗号隔开。
例如:jstom,jsywtom,jstony..." rows="6" clearable></el-input>
      <div v-if="batchImportMsg" class="trigger-tag" style="margin-top:16px;">
        <el-alert :title="batchImportMsg" type="warning" show-icon :closable="false"></el-alert>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="clearBatchImport()">清 空</el-button>
        <el-button type="primary" size="small" :disabled="(batch.userIds.length === 0) ? true : false"
          @click="toBatchImport()" icon="el-icon-check">提 交</el-button>
      </div>
    </el-dialog>

    <!-- 分配菜单 -->
    <el-dialog :visible.sync="dialogVisible" title="分配菜单" :close-on-click-modal="false" center width="30%">
      <el-form :model="role" label-position="left">
        <el-form-item>
          <el-tree ref="tree" :check-strictly="checkStrictly" :data="routesData" :props="defaultProps" show-checkbox
            node-key="id" class="permission-tree" @check="clickDeal" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="dialogVisible = false">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="confirmRole">
          提 交
        </el-button>
      </div>
    </el-dialog>

    <!-- 分配流程权限 -->
    <el-dialog :visible.sync="disShow" title="分配流程权限" :close-on-click-modal="false" center width="30%">
      <el-form :model="progress_role" label-position="left">
        <el-form-item>
          <el-tree ref="four" :check-strictly="checkStrictly_dis" :data="progressList" :props="defaultProps"
            show-checkbox node-key="key" class="permission-tree" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="disShow = false">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="ok">
          提 交
        </el-button>
      </div>
    </el-dialog>

    <!-- 分配按钮  添加角色 公用弹窗 public -->
    <!-- 优化大列表穿梭框 2021-11-09 -->
    <new-dialog :visible.sync="dialogVisible1" :title="title" :close-on-click-modal="false" center width="600px">
      <new-transfer filterable v-model="publicId" :titles="titles" :data="publicData" :props="defaultbuttonProps"
        width="30%">
        <span slot-scope="{ option }">{{ option.name }}</span>
      </new-transfer>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="dialogVisible1 = false">关 闭</el-button>
        <el-button type="primary" icon="el-icon-check" size="small" @click="confirmRole1">
          提 交
        </el-button>
      </div>
    </new-dialog>

    <!-- 分配角色组 -->
    <el-dialog :visible.sync="roleGroupVisible" title="分配角色组" :close-on-click-modal="false" center width="546px">
      <el-transfer filterable v-model="roleGroupId" :titles="['所有角色组', '已有角色组']" :data="roleGroup"
        :props="defaultRoleProps" width="30%">
        <span slot-scope="{ option }">{{ option.groupName }}</span>
      </el-transfer>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="roleGroupVisible = false">关 闭</el-button>
        <el-button type="primary" icon="el-icon-check" size="small" @click="confirmRoleGroup">
          提 交
        </el-button>
      </div>
    </el-dialog>

    <!-- 克隆人员 add 2021-12-04 -->
    <el-dialog @close="closeClone()" title="克隆人员" :visible.sync="clone.visible" :close-on-click-modal="false" center
      width="40%">

      <new-transfer filterable v-model="clone.beClones" :max="1" :titles="['所有账号', '被克隆人员']" :data="userData"
        :props="defaultbuttonProps" style="display: flex;justify-content:center;">
        <span slot-scope="{ option }">{{ option.name }}</span>
      </new-transfer>
      <div style="width: 100%; height: 24px;"></div>
      <new-transfer filterable v-model="clone.toClones" :max="1" :titles="['所有账号', '克隆人员']" :data="userData"
        :props="defaultbuttonProps" style="display: flex;justify-content:center;">
        <span slot-scope="{ option }">{{ option.name }}</span>
      </new-transfer>

      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="closeClone">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="subClone">提 交</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import style from "@/styles/variables.scss";
import NewTransfer from '@/components/transfer/index'; // 优化大列表穿梭框 2021-11-09
import NewDialog from '@/components/dialog/index'; // 优化大列表穿梭框 2021-11-09

import loginTools from "@/utils/newLogin.js"; // 2022-06-30
import { getHost } from '@/utils/host'

export default {
  components: { NewDialog, NewTransfer },
  inject: ["reload"],
  data: function () {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/Role`,
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      activeName: 'b',
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      total: 0,
      dialogFormVisible: false,
      dialogVisible: false,
      checkStrictly: true,
      checkStrictly_dis: true,
      page: 1,
      limit: 10,
      ruleForm: {
        roleName: "",
        description: "",
      },
      batch: { // 批量用户导入相关 2021-10-09
        rid: '', // 操作的角色ID 
        userIds: '', // 要导入的用户ID，string拼接内容，直接传内容，不需要独立处理 2021-10-09
      }, //
      batchImport: false, // 批量用户导入相关 2021-10-09
      batchImportMsg: '', // 
      rules: {
        roleName: [
          { required: true, message: "请输入角色名称", trigger: "blur" },
        ],
      },
      copy_rules: {
        roleName: [
          { required: true, message: "请输入角色名称", trigger: "blur" },
        ],
      },
      routes: [],
      defaultProps: {
        label: "name",
      },
      role: {},
      progress_role: {},
      routesID: "",
      loading: true,
      meth: "",
      defaultbuttonProps: {
        key: "id",
        label: "name",
      },
      dialogVisible1: false,
      publicId: [],
      public: [],
      buttonList: [],
      title: "分配按钮",
      titles: ["所有按钮", "已有按钮"],
      falg: 1,
      disShow: false,
      progressList: [],
      checkedProgress: [],
      checkAll: false,
      buttonType: false,
      roleName: "",
      userName: "",
      user_name: "",
      current_user: false,
      roleGroup: [],
      roleGroupId: [],
      roleGroupVisible: false,
      defaultRoleProps: {
        key: "id",
        label: "groupName",
      },
      buttons: null,
      group_name: '',
      copyDialogVisible: false,
      copy_data: {
        id: '',
        roleName: ''
      },
      clone: { // 人员克隆 add 2021-12-04
        visible: false, // 弹窗控制
        beClones: [], // 被克隆列表
        toClones: [], // 克隆列表
      }, // clone
    };
  },
  computed: {
    routesData() {
      return this.routes;
    },
    publicData() {
      return this.buttonType ? this.public : this.buttonList;
    },
    userData() {
      return this.public
    },
  },

  watch: {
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

    handleRoleCopy(row) {
      this.copyDialogVisible = true
      this.copy_data.id = row.id
    },

    copyRole(formName) {
      let _this = this;
      _this.$refs[formName].validate((valid) => {
        if (valid) {
          _this.$post(_this.baseURL + _this.site.roleCopy, _this.copy_data).then(res => {
            if (res.code == 0) {
              _this.$message.success('克隆成功')
              _this.copyDialogVisible = false
              _this.getData()
            } else {
              _this.$message.error(res.msg)
            }
          })
        } else {
          return false;
        }
      });
    },

    // 批量导入用户相关
    /**
     * 开启批量导入弹窗 2021-10-09
     */
    handleBatchImport(row) {
      console.log('handleBatchImport ... ', row);
      this.batchImport = true
      this.batch.rid = row.id
    },
    /**
     * 关闭批量导入弹窗 2021-10-09
     */
    closeBatchImport() {
      this.batchImport = false;
      this.clearBatchImport();
      this.batch.rid = '';
      this.batchImportMsg = '';
    },
    /**
     * 清理批量导入内容 2021-10-09
     */
    clearBatchImport() {
      this.batch.userIds = '';
    },
    /**
     * 进行批量导入请求 2021-10-09
     */
    toBatchImport() {
      let that = this;
      let data = this.batch;
      // console.log('toBatchImport ... ', data);
      this.$post(
        this.baseURL + this.site.role.batchImport + data.rid,
        data
      ).then((res) => {
        // console.log(res);
        if (res.msg) {
          // that.$message.success(res.msg);
          that.batchImportMsg = res.msg;
        }
      });
    },

    onSwitch(row) {
      if (!this.buttons || !this.buttons.change_defRole_btn) { // add 2024-02-20
        this.$message.error('您没有该操作权限');
        return;
      }
      this.$post(this.baseURL + this.site.roleupdate, {
        id: row.id,
        isDefault: row.isDefault
      })
        .then(res => {
          if (res.code == 0) {
            this.$message.success('修改成功')
            this.getData()
          } else {
            this.$message.error(res.msg)
          }
        })
    },

    onsearch() {
      let self = this;
      // self.loading = true;
      // if (self.roleName || self.userName) {
      //   self.$get(self.baseURL + self.site.roleList, {
      //     roleName: self.roleName,
      //     userName: self.userName
      //   }).then((res) => {
      //     if (res.code == 0) {
      //       self.tableData = res.object.content;
      //       self.total = res.object.totalElements;
      //     }
      //     self.loading = false;
      //   });
      // } else {
      //   self.$get(self.baseURL + self.site.roleList, {
      //     page: self.page,
      //     size: self.limit
      //   }).then((res) => {
      //     if (res.code == 0) {
      //       self.tableData = res.object.content;
      //       self.total = res.object.totalElements;
      //     }
      //     self.loading = false;
      //   });
      // }
      self.page = 1
      self.getData()
    },

    /** 获取角色列表 */
    getData() {
      let self = this;
      self.loading = true;
      self.$get(self.baseURL + self.site.roleList, {
        roleName: self.roleName,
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

    /** 获取菜单列表 */
    getRoutes(data) {
      let self = this;
      self.$get(self.baseURL + self.site.GetUsers, data).then((res) => {
        if (res.code == 0) {
          this.routes = res.object;
        }
      });

      //   this.serviceRoutes = res
      //   const routes = this.generateRoutes(res)
      //   this.routes = this.i18n(routes)
    },

    /** 获取用户组列表 */
    getButtonList(data) {
      let self = this;
      self.$get(self.baseURL + self.site.buttonList, data).then((res) => {
        if (res.code == 0) {
          this.buttonList = res.object;
        }
      });
    },

    getUserAllList() {
      let self = this;
      self.$get(self.baseURL + self.site.userAllList).then((res) => {
        if (res.code == 0) {
          this.public = res.object;
        }
      });
    },

    getUserGroupAllList() {
      let self = this;
      self.$get(self.baseURL + self.site.roleGroupList).then((res) => {
        if (res.code == 0) {
          this.roleGroup = res.object.content;
        }
      });
    },

    /** 新增角色 */
    dialogForm(scope) {
      this.dialogFormVisible = true;
      if (scope) {
        this.group_name = '编辑角色'
        this.meth = "post";
        this.ruleForm = {
          id: scope.row.id,
          roleName: scope.row.roleName,
          description: scope.row.description,
        };
      } else {
        this.group_name = '添加角色'
        this.meth = "put";
        this.ruleForm = {
          id: "",
          description: "",
          roleName: "",
        };
      }
    },

    /** 删除角色 */
    remove(index) {
      this.$confirm("确定是否要删除" + index.roleName, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        this.$delete(this.baseURL + this.site.roleDelete, index.id).then(
          (res) => {
            if (res.code == 0) {
              this.$message.success("删除成功");
              this.dialogFormVisible = false;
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

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.getData();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getData();
    },

    /** 添加角色 */
    addrole(formName) {
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          self
            .$put(self.baseURL + self.site.roleAdd, this.ruleForm)
            .then((res) => {
              if (res.code == 0) {
                this.$message.success("添加成功");
                this.dialogFormVisible = false;
                this.$refs[formName].resetFields();
                this.getData();
              } else {
                this.$message.error(res.msg);
              }
            });
        } else {
          return false;
        }
      });
    },

    /** 编辑角色 */
    editRole(formName) {
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          self
            .$post(self.baseURL + self.site.roleupdate, this.ruleForm)
            .then((res) => {
              if (res.code == 0) {
                this.$message.success("修改成功");
                this.dialogFormVisible = false;
                this.$refs[formName].resetFields();
                this.getData();
              } else {
                this.$message.error(res.msg);
              }
            });
        } else {
          return false;
        }
      });
    },

    handleCheckAllChange(val) {
      this.checkedProgress = val ? this.progressList : [];
      this.isIndeterminate = false;
    },

    handleCheckedCitiesChange(value) {
      let checkedCount = value.length;
      this.checkAll = checkedCount === this.progressList.length;
      this.isIndeterminate =
        checkedCount > 0 && checkedCount < this.progressList.length;
    },

    progressChecked(rid) {
      // this.$get(this.baseURL + this.site.roleProgress + "/" + rid).then(
      this.$get(this.baseURL + this.site.keyList + "/" + rid).then(
        (res) => {
          if (res.code == 0) {
            this.checkedProgress = res.object;
            this.$nextTick(() => {
              this.$refs.four.setCheckedNodes(res.object);
            });
          }
        }
      );
    },

    distribute(scope) {
      let nodeId = [];
      this.disShow = true;
      this.progressChecked(scope.id);
      //存储角色ID  分配角色提交使用
      this.routesID = scope.id;
      // this.$nextTick(() => {
      //   this.$refs.four.setCheckedNodes(this.checkedProgress)
      // })
    },

    /** 分配菜单 */
    handleEdit(scope) {
      this.dialogVisible = true;
      // 角色中是否存在当前用户
      scope.row.users.forEach(elem => {
        if (elem.name == this.user_name) {
          this.current_user = true;
        }
      });
      // 存储角色ID  分配角色提交使用
      this.routesID = scope.row.id;
      this.$nextTick(() => {
        this.$refs.tree.setCheckedNodes(
          this.generateArr(scope.row.permissions)
        );
      });
    },

    generateArr(routes) {
      let data = [];
      routes.forEach((route) => {
        data.push(route);
        if (route.childrens) {
          const temp = this.generateArr(route.childrens);
          if (temp.length > 0) {
            data = [...data, ...temp];
          }
        }
      });
      return data;
    },

    clickDeal(currentObj, treeStatus) {
      this.clickCheck(currentObj, treeStatus, this.$refs.tree)
    },

    /**
     * 树形菜单复选框父子节点不关联实现父子节点联动回显
     *
     * @see selectedParent - 处理父节点为选中
     * @see uniteChildSame - 处理子节点为相同的勾选状态
     * @see removeParent   - 子节点全没选中取消父级的选中状态
     *
     * @param {Object} currentObj - 当前勾选节点的对象
     * @param {Object} treeStatus - 树目前的选中状态对象
     * @param {Object} ref - this.$refs.xxx
     **/
    clickCheck(currentObj, treeStatus, ref) {
      // 用于：父子节点严格互不关联时，父节点勾选变化时通知子节点同步变化，实现单向关联。
      let selected = treeStatus.checkedKeys.indexOf(currentObj.id); // -1未选中

      // 选中
      if (selected !== -1) {
        // 子节点只要被选中父节点就被选中
        this.selectedParent(currentObj, ref);
        // 统一处理子节点为相同的勾选状态
        this.uniteChildSame(currentObj, true, ref);
      } else {
        // 取消子节点的选中状态触发
        if (currentObj.parentId !== -1) {
          this.removeParent(currentObj, ref);
        }

        // 未选中 处理子节点全部未选中
        if (currentObj.children.length !== 0) {
          this.uniteChildSame(currentObj, false, ref);
        }
      }
    },

    /**   统一处理子节点为相同的勾选状态  **/
    uniteChildSame(treeList, isSelected, ref) {
      let treeListData = treeList.children;
      let len = treeListData.length;

      ref.setChecked(treeList.id, isSelected);

      for (let i = 0; i < len; i++) {
        this.uniteChildSame(treeListData[i], isSelected, ref);
      }
    },

    /**    统一处理父节点为选中    **/
    selectedParent(currentObj, ref) {
      let currentNode = ref.getNode(currentObj);
      if (currentNode.parent.key !== undefined) {
        ref.setChecked(currentNode.parent, true);
        return this.selectedParent(currentNode.parent, ref);
      }
    },

    /**    子节点全没选中取消父级的选中状态   **/
    removeParent(currentObj, ref) {
      let a = 0;
      let b = 0;
      let currentNode = ref.getNode(currentObj);
      if (currentNode.parent !== null) {
        if (currentNode.parent.key !== undefined) {
          ref.setChecked(currentNode.parent, true); //根节点
          this.removeParent(currentNode.parent, ref); //递归判断子节点
        }
      }

      //不为0表示为父节点
      if (currentNode.childNodes.length !== 0) {

        //循环判断父节点下的子节点
        for (let i = 0; i < currentNode.childNodes.length; i++) {

          //判断父节点下的子节点是否全为false
          if (currentNode.childNodes[i].checked === false) {
            ++a;

            //a === currentNode.childNodes.length 表明子节点全为false
            if (a === currentNode.childNodes.length) {

              //等于 undefined 跳过,不等于继续执行
              if (currentNode.childNodes[i].parent.key !== undefined) {
                ref.setChecked(currentNode.childNodes[i].parent, false); //父元素设置为false
                //循环上级父节点下的子节点
                for (let i = 0; i < currentNode.parent.childNodes.length; i++) {

                  //判断父节点下的子节点是否全为false
                  if (currentNode.parent.childNodes[i].checked === false) {
                    ++b;

                    //b === currentNode.parent.childNodes.length 表明子节点全为false
                    if (b === currentNode.parent.childNodes.length) {
                      ref.setChecked(currentNode.parent.key, false); //父元素设置为false
                      return this.removeParent(currentNode.parent, ref); //继续递归循环判断
                    }
                  }
                }
              }
            }
          }
        }
      }
    },

    /** 刷新页面,更新当前用户菜单按钮数据 */
    handleReload() {
      // this.$get(this.baseURL + this.site.index).then((res) => {
      //   sessionStorage.removeItem("user");
      //   sessionStorage.setItem("user", JSON.stringify(res.object));
      //   this.reload();
      // });
      const self = this;
      // 变更授权方式 200-06-30
      loginTools.getLoginData(this, (loginData) => {
        sessionStorage.removeItem("ms_username");
        sessionStorage.removeItem("user");
        sessionStorage.setItem("ms_username", loginData.user.name);
        sessionStorage.setItem("user", JSON.stringify(loginData));
        self.reload();
      });
    },

    /** 确认分配 */
    confirmRole() {
      const checkedKeys = this.$refs.tree.getCheckedKeys();
      let data = {
        permissionIds: checkedKeys.join(","),
      };
      this.$post(
        this.baseURL + this.site.allocatePermission + "/" + this.routesID,
        data
      ).then((res) => {
        if (res.code == 0) {
          this.$message.success("分配成功");
          if (this.current_user) {
            this.handleReload();
          } else {
            this.dialogVisible = false;
            this.getData();
          }
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    ok() {
      const checkedKeys = this.$refs.four.getCheckedKeys();
      let data = {
        processIDs: checkedKeys.join(","),
      };
      this.$post(
        this.baseURL + this.site.progressPermission + "/" + this.routesID,
        data
      ).then((res) => {
        if (res.code == 0) {
          this.$message.success("分配成功");
          this.disShow = false;
          this.getData();
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    resetForm(formName) {
      this.dialogFormVisible = false;
      this.$refs[formName].resetFields();
    },

    resetCopyForm(formName) {
      this.copyDialogVisible = false;
      this.$refs[formName].resetFields();
    },

    handleAddRoleGroup(scope) {
      this.roleGroupVisible = true;
      this.routesID = scope.row.id;
      let data = [];
      for (let i = 0; i <= scope.row.roleGroups.length - 1; i++) {
        data.push(scope.row.roleGroups[i].id);
      }
      this.roleGroupId = data;
    },

    confirmRoleGroup() {
      this.$post(
        this.baseURL + this.site.addRoleGroup + "/" + this.routesID,
        { groupIds: this.roleGroupId.join(",") }
      ).then((res) => {
        if (res.code == 0) {
          this.$message.success("分配成功");
          if (this.current_user) {
            this.handleReload();
          } else {
            this.roleGroupVisible = false;
            this.getData();
          }
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    handleButtom(scope) {
      // 角色中是否存在当前用户
      scope.row.users.forEach(elem => {
        if (elem.name == this.user_name) {
          this.current_user = true;
        }
      });
      this.dialogVisible1 = true;
      this.buttonType = false;
      this.title = "分配按钮";
      this.titles = ["所有按钮", "已有按钮"];
      this.falg = 1;
      //存储账号ID  分配账号提交使用
      this.routesID = scope.row.id;
      let data = [];
      for (let i = 0; i <= scope.row.buttons.length - 1; i++) {
        data.push(scope.row.buttons[i].id);
      }
      this.publicId = data;
    },

    confirmRole1() {
      if (this.falg == 1) {
        this.$post(
          this.baseURL + this.site.allocateButton + "/" + this.routesID,
          { buttonIds: this.publicId.join(",") }
        ).then((res) => {
          if (res.code == 0) {
            this.$message.success("分配成功");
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
      } else {
        this.$post(
          this.baseURL + this.site.allocateUser + "/" + this.routesID,
          { userIds: this.publicId.join(",") }
        ).then((res) => {
          if (res.code == 0) {
            this.$message.success("分配成功");
            this.dialogVisible1 = false;
            this.getData();
          } else {
            this.$message.error(res.msg);
          }
        });
      }
    },

    dialogUserForm(scope) {
      this.dialogVisible1 = true;
      this.title = "添加用户";
      this.buttonType = true;
      this.titles = ["所有用户", "已有用户"];
      this.falg = 2;
      //存储账号ID  分配账号提交使用
      this.routesID = scope.row.id;
      let data = [];
      for (let i = 0; i <= scope.row.users.length - 1; i++) {
        data.push(scope.row.users[i].id);
      }
      this.publicId = data;
    },

    /**
     * 打开用户克隆窗体
     * 2021-12-04
     */
    dialogClone() {
      this.clone.visible = true;
    }, // dialogClone
    /**
     * 关闭用户克隆窗体
     * 2021-12-04
     */
    closeClone() {
      this.clone.visible = false;
      this.clone.beClones = [];
      this.clone.toClones = [];
    }, // closeClone
    /**
 * 提交用户克隆数据
 * 2021-12-04
 */
    subClone() {
      // console.log(`  subClone [${this.clone.beClones.length}] -> [${this.clone.toClones.length}] ... `);
      const that = this;
      // console.log(JSON.stringify(this.clone.beClones));
      // console.log(JSON.stringify(this.clone.toClones));
      if (!that.clone.beClones.length) {
        that.$message.error('请选择被克隆人员');
        return;
      }
      if (!that.clone.toClones.length) {
        that.$message.error('请选择克隆人员')
        return;
      }
      let params = {
        copyUserId: this.clone.beClones.join(','), // 被克隆人员id
        userId: this.clone.toClones.join(','), // 克隆人员id
      };
      // console.log('params ... ', params);
      that.$put(that.baseURL + that.site.role.copyUserRole, params)
        .then(res => {
          // console.log(` bak cloneUserGroup ... `, res);
          if (res.code == 0) {
            that.$message.success('克隆成功 ... ');
            that.closeClone();
            that.getData()
          }
        })
    }, // subClone
  },
  mounted() {
    this.getData();
    this.getRoutes();
    this.getButtonList();
    this.getUserAllList();
    this.getUserGroupAllList();
    this.keyList();
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.user_name = userData.user.name;
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;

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
