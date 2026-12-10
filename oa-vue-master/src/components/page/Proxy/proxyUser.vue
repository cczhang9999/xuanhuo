<template>
  <main class="content-main">

    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange" @change="onsearch"
            range-separator="至" start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss" end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
        <el-col :span="6">
          <el-select class="el-col-item" size="small" filterable placeholder="委托人筛选" v-model="taskUserID" @change="onsearch"
            clearable>
            <el-option v-for="item in optionsUse" :key="item.id" :label="item.name" :value="item.name">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select class="el-col-item" size="small" filterable placeholder="代理人筛选" v-model="userID" @change="onsearch"
            clearable>
            <el-option v-for="item in optionsUse" :key="item.id" :label="item.name" :value="item.name">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="2">
          <el-button type="primary" icon="el-icon-circle-plus-outline" size="small" @click="newProxyPser">新增代理人
          </el-button>
        </el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="taskUserName" label="委托人" width="">
        <template slot-scope="scope">
          <el-tag size="small">{{scope.row.taskUserName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="delegateUserName" label="代理人" width="">
        <template slot-scope="scope">
          <el-tag type="info" size="small">{{scope.row.delegateUserName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="delegateLastTime" label="委托终止时间" width=""></el-table-column>
      <el-table-column align="center" label="操作" width="200">
        <template slot-scope="scope">
          <el-button type="primary" @click="updateProxy(scope.row)" size="mini" icon="el-icon-edit">编辑
          </el-button>
          <el-button type="primary" @click="deleteProxy(scope.row)" size="mini" icon="el-icon-delete">删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page" layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </footer>

    <el-dialog :title="editBoolean ? '更新代理用户' : '新增代理用户'" :visible.sync="newDialog" width="30%"
      :close-on-click-modal="false" center @close="resetForm('ruleForm')">
      <el-form label-position="top" :model="form" :rules="rules" ref="ruleForm" size="small">
        <el-form-item label="委托人">
          <el-input v-model="userName" disabled placeholder="请选择委托人" clearable></el-input>
        </el-form-item>
        <el-form-item label="代理人" prop="delegateUserId">
          <el-select size="small" v-model="form.delegateUserId" filterable placeholder="请选择代理人" style="width:100%">
            <el-option v-for="item in optionsUse" :key="item.id" :label="item.name" :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="委托终止时间" prop="delegateLastTime">
          <el-date-picker v-model="form.delegateLastTime" :clearable="false" :editable="false"
            :picker-options="expireTimeOption" @change="handleDate(form.delegateLastTime)" size="small" type="datetime"
            placeholder="请设置委托终止时间" style="width:100%">
          </el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ruleForm')">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="submitProxyChange('ruleForm')">提 交
        </el-button>
      </div>
    </el-dialog>

  </main>
</template>

<script>
import { parseTime } from "@/utils/validate";
import style from "@/styles/variables.scss";
export default {
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      taskUserID: '', // 委托人 2022-02-15
      userID: '',
      dateValue: '',
      userName: '',
      tableData: [],
      optionsUse: [],
      form: {
        taskUserId: '',
        delegateUserId: '',
        delegateLastTime: '',
      },
      page: 1,
      limit: 10,
      total: 0,
      loading: true,
      editBoolean: false,
      newDialog: false,
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      },
      rules: {
        delegateUserId: [
          { required: true, message: "请选择代理人", trigger: "blur" },
        ],
        delegateLastTime: [
          { required: true, message: "请设置委托终止时间", trigger: "blur" },
        ],
      },
    }
  },
  computed: {},
  watch: {},
  created() {
    this.getUse();
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.userName = userData.user.name;
    this.form.taskUserId = userData.user.id;
    this.getData();
  },

  methods: {
    /** 检索 */
    onsearch() {
      this.page = 1;
      this.getData();
    },

    /** 代理用户列表 */
    getData() {
      let self = this
      self.loading = true
      self.$get(self.baseURL + self.site.proxyList, {
        page: self.page,
        size: self.limit,
        taskUserName: self.taskUserID,
        delegateUserName: self.userID,
        startTime: self.dateValue ? self.dateValue[0] : '',
        endTime: self.dateValue ? self.dateValue[1] : '',
      }).then(res => {
        if (res.code == 0) {
          self.tableData = res.object.content
          self.total = res.object.totalElements
        }
        self.loading = false
      })
    },

    /** 新增代理用户 */
    newProxyPser() {
      this.form = {
        taskUserId: '',
        delegateUserId: '',
        delegateLastTime: '',
      };
      let userData = JSON.parse(sessionStorage.getItem('user'));
      this.form.taskUserId = userData.user.id;
      this.newDialog = true;
    },

    /** 更新委托代理记录 */
    updateProxy(row) {
      this.form = {
        id: row.id,
        taskUserId: row.taskUserId,
        delegateUserId: row.delegateUserId,
        delegateLastTime: row.delegateLastTime
      }
      this.editBoolean = true
      this.newDialog = true
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.delegateLastTime = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 提交新增更新代理 */
    submitProxyChange(formName) {
      let that = this;
      that.$refs[formName].validate((valid) => {
        if (valid) {
          if (!that.editBoolean) {
            // 新增
            that.$put(that.baseURL + that.site.proxyAdd, that.form).then(res => {
              if (res.code == 0) {
                that.newDialog = false;
                that.$message.success("新增代理人成功");
                that.getData();
              } else {
                this.$message.error(res.msg);
              }
            })
          } else {
            // 更新
            that.$post(that.baseURL + that.site.proxyUpdate, that.form).then(res => {
              if (res.code == 0) {
                that.newDialog = false;
                that.$message.success("更新代理人成功");
                that.getData();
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

    /** 删除委托代理 */
    deleteProxy(row) {
      let that = this
      that.$confirm("确定是否要删除", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        that.$delete(that.baseURL + that.site.proxyDelete, row.id).then(
          (res) => {
            if (res.code == 0) {
              that.newDialog = false;
              that.$message.success("删除代理人成功");
              that.onsearch();
            } else {
              that.$message.error(res.msg);
            }
          }
        );
      });
    },

    /** 获取代理人列表 */
    getUse() {
      let self = this
      self.$get(self.baseURL + self.site.userAllList).then(res => {
        if (res.code == 0) {
          self.optionsUse = res.object;
        }
      })
    },

    /** 关闭弹窗 */
    resetForm(formName) {
      this.newDialog = false;
      this.editBoolean = false;
      this.$refs[formName].clearValidate();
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

  }
}
</script>
<style scoped></style>