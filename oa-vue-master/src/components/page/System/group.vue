<template>
  <main class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="card-search">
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
        </div>
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input v-model="label" placeholder="请输入平台/项目" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="onsearch">
                <template slot="prepend">平台/项目</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="groupName" placeholder="请输入用户组名称" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="onsearch">
                <template slot="prepend">用户组名称</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="userName" placeholder="请输入用户名称，按回车搜索。" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable @keyup.enter.native="onsearch">
                <template slot="prepend">用户名称</template>
              </el-input>
            </el-col>
          </el-row>
          <el-row :gutter="24" style="margin-top:10px;">
            <el-col :span="12" v-if="buttons.addUserGroup_btn">
              <el-button type="primary" size="small" icon="el-icon-circle-plus-outline"
                @click="dialogForm()">添加用户组</el-button>
              <el-button type="primary" size="small" icon="el-icon-circle-plus-outline" style="margin-left: 36px;"
                @click="dialogClone()">节点权限克隆</el-button>
            </el-col>
          </el-row>
        </div>
        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border size="medium">
          <el-table-column align="center" prop="label" label="平台/项目" width="120">
          </el-table-column>
          <el-table-column align="center" prop="groupName" label="用户组名称" width="">
          </el-table-column>
          <el-table-column align="center" prop="nodeName" label="节点" width="120">
          </el-table-column>
          <el-table-column align="center" label="审批用户">
            <template slot-scope="scope">
              <el-tag type="info" style="margin: 0 0 5px 5px;" size="small" v-for="(item, index) in scope.row.users"
                :key=index>{{ item.name }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column align="center" prop="modelName" label="模型" width="180">
          </el-table-column>
          <el-table-column align="center" prop="description" label="备注" width="180">
          </el-table-column>
          <el-table-column v-if="buttons.editUserGroup_btn || buttons.deleteUserGroup_btn || buttons.distributeUser_btn"
            label="操作" align="center" width="200">
            <template slot-scope="scope">
              <el-button v-if="buttons.editUserGroup_btn" type="primary" icon="el-icon-edit" @click="dialogForm(scope)"
                size="mini">编辑
              </el-button>
              <el-button v-if="buttons.distributeUser_btn" type="primary" icon="el-icon-finished"
                @click="handleEdit(scope)" size="mini">分配
              </el-button>
              <br>
              <div style="margin-top:10px;">
                <el-tooltip effect="dark" placement="left">
                  <div slot="content">复制该用户组，包括审批用户，用于创建相同审批用户的新用户组。</div>
                  <el-button v-if="buttons.editUserGroup_btn" type="primary" icon="el-icon-document-copy"
                    @click="handleCopyUsersGroup(scope.row)" size="mini">复制
                  </el-button>
                </el-tooltip>
                <el-button v-if="buttons.deleteUserGroup_btn" type="primary" icon="el-icon-delete"
                  @click="remove(scope.row)" size="mini">删除
                </el-button>
              </div>
              <el-button type="primary" style="margin-top:10px;" icon="el-icon-tickets" size="mini"
                @click="handleBatchImport(scope.row)">批量导入用户</el-button>
              <el-button type="primary" style="margin-top:10px;" icon="el-icon-edit"
                @click="handleImportGroup(scope.row)" size="mini">导入角色组</el-button>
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

      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/userGroup"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加用户组 -->
    <el-dialog @close="resetForm('ruleForm')" :title="editBoolean ? '编辑用户组' : '添加用户组'" :visible.sync="dialogFormVisible"
      :close-on-click-modal="false" center width="30%">
      <el-form size="small" label-position="top" :model="ruleForm" :rules="rules" ref="ruleForm">

        <el-form-item label="用户组名称" prop="groupName">
          <el-input v-model="ruleForm.groupName" placeholder="请输入用户组名称" clearable></el-input>
        </el-form-item>

        <el-form-item label="模型" prop="modelKey">
          <el-select v-model="ruleForm.modelKey" filterable placeholder="请选择模型" @change="select" style="width:100%">
            <el-option v-for="item in model_List" :key="item.key" :label="item.name" :value="item.key">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="节点">
          <el-select v-model="ruleForm.nodeId" placeholder="请选择节点" clearable style="width:100%">
            <template v-for="item in points">
              <el-option v-if="points.length != 0" :key="item.node.id" :label="item.node.name" :value="item.node.id">
              </el-option>
            </template>
            <template v-for="group in option">
              <el-option-group v-if="option.length != 0" :key="group.label" :label="group.label">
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

        <el-form-item label="备注" prop="description">
          <el-input type="textarea" v-model="ruleForm.description"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
        <el-button size="small" v-if="meth == 'put'" type="primary" icon="el-icon-check" @click="addrole('ruleForm')">提
          交</el-button>
        <el-button size="small" v-else-if="meth == 'post'" type="primary" icon="el-icon-check"
          @click="editRole('ruleForm')">提
          交
        </el-button>
        <el-button size="small" v-else type="primary" icon="el-icon-check" @click="handleSubmitCopy('ruleForm')">提 交
        </el-button>
      </div>
    </el-dialog>

    <!-- 优化大列表穿梭框 2021-11-09 -->
    <new-dialog :visible.sync="dialogVisible" title="分配账号" :close-on-click-modal="false" center width="600px">
      <new-transfer filterable v-model="user" :titles="['所有账号', '已有账号']" :data="userData" :props="defaultProps">
        <span slot-scope="{ option }">{{ option.name }}</span>
      </new-transfer>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="dialogVisible = false">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="confirmRole">提 交</el-button>
      </div>
    </new-dialog>


    <!-- 克隆人员 add 2021-12-04 -->
    <el-dialog @close="closeClone()" title="克隆人员" :visible.sync="clone.visible" :close-on-click-modal="false" center
      width="40%">

      <new-transfer filterable v-model="clone.beClones" :max="1" :titles="['所有账号', '被克隆人员']" :data="userData"
        :props="defaultProps" style="display: flex;justify-content:center;">
        <span slot-scope="{ option }">{{ option.name }}</span>
      </new-transfer>
      <div style="width: 100%; height: 24px;"></div>
      <new-transfer filterable v-model="clone.toClones" :max="1" :titles="['所有账号', '克隆人员']" :data="userData"
        :props="defaultProps" style="display: flex;justify-content:center;">
        <span slot-scope="{ option }">{{ option.name }}</span>
      </new-transfer>

      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="closeClone">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="subClone">提 交</el-button>
      </div>
    </el-dialog>


    <!-- 导入用户组 add 2021-10-10 -->
    <el-dialog @close="closeImportGroup()" title="导入用户组" :visible.sync="importGroupVisible"
      :close-on-click-modal="false" center width="30%">
      <el-form size="small" label-position="top" :model="importGroupForm">
        <el-form-item label="选择角色组" prop="rGid">
          <el-select v-model="importGroupForm.rGid" filterable placeholder="请选择角色组" style="width:100%">
            <el-option v-for="(item, rk) in allRuleGroup" :key="rk" :label="item" :value="rk">
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="closeImportGroup()">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="toImportGroup()">提 交</el-button>
      </div>
    </el-dialog>

    <!-- 批量导入用户 2021-11-02 -->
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

  </main>
</template>

<script>
import style from "@/styles/variables.scss";
import Pagination from 'common/Pagination'
import NewTransfer from '@/components/transfer/index'; // 优化大列表穿梭框 2021-11-09
import NewDialog from '@/components/dialog/index'; // 优化大列表穿梭框 2021-11-09
import { getHost } from '@/utils/host'

export default {
  components: { Pagination, NewDialog, NewTransfer },
  data() {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/userGroup`,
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

      label: '',
      modelKey: '',
      userName: '',
      groupName: '',
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      editBoolean: false,
      dialogFormVisible: false,
      dialogVisible: false,
      checkStrictly: true,
      importGroupVisible: false, // 显示角色组导入
      user: [],
      modelList: [],
      model_List: [],
      ruleForm: {
        label: '',
        nodeId: '',
        groupName: '',
        modelKey: '',
        description: ''
      },
      importGroupForm: { // 导入角色组 2021-10-10
        gid: '', // 用户组id
        rGid: '', // 角色组id
      },
      rules: {
        groupName: [
          { required: true, message: '请输入用户组名称', trigger: 'blur' }
        ],
        modelKey: [{ required: true, message: '请选择模型', trigger: 'blur' }],
      },
      batch: { // 批量用户导入相关 2021-11-02
        gid: '', // 操作的用户组ID 
        userNames: '', // 要导入的用户ID，string拼接内容，直接传内容，不需要独立处理
      }, //
      batchImport: false, // 批量用户导入相关 2021-11-02
      batchImportMsg: '', // 批量用户导入相关 2021-11-02
      allRuleGroup: undefined, // 所有角色组 2021-10-10
      userAll: [],
      defaultProps: {
        key: 'id',
        label: 'name',
      },
      clone: { // 人员克隆 add 2021-12-04
        visible: false, // 弹窗控制
        beClones: [], // 被克隆列表
        toClones: [], // 克隆列表
      }, // clone
      role: {},
      routesID: '',
      loading: true,
      meth: '',
      buttons: [],
      points: [],
      option: [],
    }
  },
  computed: {
    userData() {
      return this.userAll
    }
  },
  watch: {},
  created() {
    let userData = JSON.parse(sessionStorage.getItem('user'))
    this.user_id = userData.user.id
    let buttons = {}
    userData.buttons.forEach(e => {
      buttons[e.code] = true
    })
    this.buttons = buttons
    this.getSaerch()
    this.getUser()
    this.getModelList()
  },
  methods: {
    /** 查询全部分类 */
    handleSearchAllType() {
      this.currentI = null;
      this.currentD = null;
      this.modelKey = '';
      this.onsearch();
    },
    /** 展开关闭分类 */
    handleUnfold() {
      if (this.switch_arrow) {
        this.arrowText = '展开'
        this.arrowIcon = 'el-icon-arrow-down'
        this.styleOption = { maxHeight: '82px' }
        this.switch_arrow = false;
      } else {
        this.arrowText = '收起'
        this.arrowIcon = 'el-icon-arrow-up'
        this.styleOption = { height: 'auto' }
        this.switch_arrow = true;
      }
    },
    /** 点击分类名称查询 */
    headleSearchTypeName(key, i, index) {
      this.currentI = index;
      this.currentD = i;
      this.modelKey = key;
      this.onsearch();
    },
    /** 获取模型列表 */
    getModelList() {
      let self = this;
      let options = [];
      self.$get(self.baseURL + self.site.modelListn).then(res => {
        self.model_List = res.object
      })
      self.$get(self.baseURL + self.site.processList + "/" + this.user_id)
        .then((res) => {
          if (res.code == 0) {
            self.modelList = res.object;
          }
        });
    },

    onsearch() {
      this.page = 1
      this.getSaerch()
    },

    getSaerch() {
      let self = this
      self.loading = true;
      self.$get(self.baseURL + self.site.groupPageList, {
        page: self.page,
        size: self.limit,
        modelKey: self.modelKey,
        groupName: self.groupName,
        label: self.label,
        userName: self.userName
      }).then(res => {
        if (res.code == 0) {
          self.tableData = res.object.content
          self.total = res.object.totalElements
          self.loading = false
        }
      })
    },

    /** 翻页 */
    handleSizeChange(val) {
      this.limit = val;
      this.getSaerch()
    },
    handleCurrentChange(val) {
      this.page = val
      this.getSaerch()
    },
    // handleSearch() {},

    /** 新增用户组&&编辑用户组 */
    dialogForm(scope) {
      this.dialogFormVisible = true
      if (scope) {
        this.editBoolean = true
        this.nodeData(scope.row.modelKey)
        this.meth = 'post'
        this.ruleForm = {
          id: scope.row.id,
          label: scope.row.label,
          nodeId: scope.row.nodeId,
          groupName: scope.row.groupName,
          modelKey: scope.row.modelKey,
          description: scope.row.description,
        }
      } else {
        this.meth = 'put'
        this.ruleForm = {
          id: '',
          label: '',
          nodeId: '',
          description: '',
          modelKey: '',
          groupName: '',
        }
      }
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
      that.$put(that.baseURL + that.site.role.cloneUserGroup, params)
        .then(res => {
          // console.log(` bak cloneUserGroup ... `, res);
          if (res.code == 0) {
            that.$message.success('克隆成功 ... ');
            that.closeClone();
          }
        })
    }, // subClone

    /** 复制用户组 */
    handleCopyUsersGroup(data) {
      this.meth = 'copy';
      this.dialogFormVisible = true;
      this.nodeData(data.modelKey)
      this.ruleForm = {
        cloneGroupId: data.id,
        label: data.label,
        nodeId: data.nodeId,
        groupName: data.groupName,
        modelKey: data.modelKey,
        description: data.description,
      }
    },

    /** 提交复制数据 */
    handleSubmitCopy(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self
            .$put(self.baseURL + self.site.groupAddClone, this.ruleForm)
            .then(res => {
              if (res.code == 0) {
                this.dialogFormVisible = false
                this.$message.success('复制成功')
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

    /**
     * 准备显示角色组导入 
     * add 2021-10-10
     */
    handleImportGroup(data) {
      // console.log('handleImportGroup >> ', data);
      let that = this;
      that.importGroupForm.gid = data.id;
      if (!that.allRuleGroup) {
        // 进行数据请求
        let url = that.baseURL + that.site.role.allGroup;
        // console.log(`ready get[${url}] `);
        that.$get(url, {})
          .then(res => {
            if (res.object) {
              that.allRuleGroup = res.object;
              that.showImportGroup();
            } else {
              this.$message.error(res.msg)
            }
          })
      } else {
        that.showImportGroup();
      }
    }, // handleImportGroup
    /**
     * 显示角色组导入弹窗
     * add 2021-10-10
     */
    showImportGroup() {
      // console.log('showImportGroup >> ');
      this.importGroupVisible = true;
    }, // showImportGroup
    /**
     * 关闭角色组导入弹窗
     * add 2021-10-10
     */
    closeImportGroup() {
      // console.log('closeImportGroup >> ');
      this.importGroupVisible = false;
    }, // closeImportGroup
    /**
     * 进行角色组导入请求
     * add 2021-10-10
     */
    toImportGroup() {
      // console.log('toImportGroup >> ', this.importGroupForm);
      let that = this;
      let url = that.baseURL + that.site.role.importGroupPre + this.importGroupForm.gid + '/' + this.importGroupForm.rGid;
      // console.log(`ready post [${url}] `);
      that.$post(url, {})
        .then(res => {
          if (res.code === 0) {
            that.closeImportGroup();
            that.$message.success(res.msg);
            that.getSaerch();
          } else {
            that.$message.error(res.msg);
          }
        })
    }, // toImportGroup


    /** 选择模型 */
    select(e) {
      this.option = []
      this.points = []
      this.ruleForm.nodeId = ""
      this.model_List.find(item => {
        if (item.key == e) {
          this.nodeData(item.key)
        }
      })
    },

    /** 根据选择的模型列出子节点 */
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

    /** 删除用户组 */
    remove(index) {
      this.$confirm('确定是否要删除' + index.groupName, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        this.$delete(this.baseURL + this.site.groupDelete, index.id).then(res => {
          if (res.code == 0) {
            this.$message.success('删除成功')
            this.dialogFormVisible = false
            this.tableData.splice(
              this.tableData.findIndex(e => e.id == index.id),
              1
            )
            this.getSaerch()
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    },

    /** 添加用户组 */
    addrole(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self
            .$put(self.baseURL + self.site.groupAdd, this.ruleForm)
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

    /** 编辑用户组 */
    editRole(formName) {
      let self = this
      this.$refs[formName].validate(valid => {
        if (valid) {
          self
            .$post(self.baseURL + self.site.groupUpdate, this.ruleForm)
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
    /** 关闭模态框 */
    resetForm(formName) {
      this.option = []
      this.points = []
      this.dialogFormVisible = false
      this.$refs[formName].resetFields()
      this.editBoolean = false
    },

    /** 获取账号列表 */
    getUser(data) {
      let self = this
      self.$get(self.baseURL + self.site.userAllList, data).then(res => {
        if (res.code == 0) {
          this.userAll = res.object
        }
      })
    },

    /** 分配权限 */
    handleEdit(scope) {
      /**存储账号ID  分配账号提交使用 */
      this.routesID = scope.row.id
      let data = [];
      for (let i = 0; i <= scope.row.users.length - 1; i++) {
        data.push(scope.row.users[i].id)
      }
      this.user = data;
      const that = this;
      setTimeout(() => {
        that.dialogVisible = true;
        that.checkStrictly = true;
      }, 1);
    },

    /** 确认分配权限 */
    confirmRole() {
      this.$post(this.baseURL + this.site.groupallocateUser + "/" + this.routesID, { userIds: this.user.join(',') }).then(res => {
        if (res.code == 0) {
          this.$message.success('分配成功');
          this.dialogVisible = false
          this.getSaerch()
        } else {
          this.$message.error(res.msg);
        }

      })
    },
    // 批量导入用户相关
    /**
     * add 2021-11-02
     */
    handleBatchImport(row) {
      // console.log('handleBatchImport ... ', row);
      this.batchImport = true
      this.batch.gid = row.id
    },
    /**
     * 关闭批量导入弹窗
     * add 2021-11-02
     */
    closeBatchImport() {
      this.batchImport = false;
      this.clearBatchImport();
      this.batch.gid = '';
      this.batchImportMsg = '';
    },
    /**
     * 清理批量导入内容
     * add 2021-11-02
     */
    clearBatchImport() {
      this.batch.userNames = '';
    },
    /**
     * 进行批量导入请求
     * add 2021-11-02
     */
    toBatchImport() {
      let that = this;
      let data = this.batch;
      this.$post(
        this.baseURL + this.site.role.usersgroupBatchImport,
        data
      ).then((res) => {
        // console.log(res);
        if (res.msg) {
          // that.$message.success(res.msg);
          that.batchImportMsg = res.msg;
          that.getSaerch();
        }
      });
    },
  }
}
</script>
<style scoped>
@import "../Process/process.scss";

.iframe {
  width: 100%;
  height: 1300px;
}

.content-main {
  overflow: auto;
}
</style>