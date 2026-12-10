<template>
  <main class="content-main">
    <div class="filter-container card-search">
      <el-row :gutter="16">
        <el-col :span="8">
          <el-input
            v-model="keyword"
            size="small"
            clearable
            placeholder="搜索模板名称/关联流程"
            suffix-icon="el-icon-search"
            class="filter-item"
            @keyup.enter.native="onSearch"
          />
        </el-col>
        <el-col :span="8">
          <el-select
            v-model="modelKey"
            size="small"
            clearable
            filterable
            placeholder="选择关联流程"
            style="width: 100%"
            @change="onSearch"
          >
            <el-option
              v-for="item in models"
              :key="item.key"
              :label="item.name"
              :value="item.key"
            />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-button type="primary" size="small" icon="el-icon-search" @click="onSearch">搜索</el-button>
          <el-button size="small" icon="el-icon-refresh-left" @click="onReset">重置</el-button>
        </el-col>
      </el-row>
    </div>

    <div style="margin: 5px 0">
      <el-button type="primary" size="small" icon="el-icon-circle-plus-outline" @click="dialogForm()">
        新增模板
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :header-cell-style="tableBgColor"
      :data="tableData"
      stripe
      border
      size="medium"
    >
      <el-table-column type="index" label="序号" width="60" align="center" :index="indexMethod" />
      <el-table-column prop="name" label="模板名称" min-width="160" align="center" show-overflow-tooltip />
      <el-table-column label="关联流程" min-width="220" align="center">
        <template slot-scope="scope">
          <div class="process-cell">
            <el-tag
              v-for="(name, idx) in visibleProcessNames(scope.row)"
              :key="'p_' + idx"
              size="mini"
              type="info"
              class="process-tag"
            >{{ name }}</el-tag>
            <el-popover
              v-if="processExtraCount(scope.row) > 0"
              placement="top"
              width="280"
              trigger="click"
            >
              <div class="process-all-list">
                <div
                  v-for="(name, idx) in allProcessNames(scope.row)"
                  :key="'all_' + idx"
                  class="process-all-item"
                >{{ name }}</div>
              </div>
              <el-tag
                slot="reference"
                size="mini"
                type="warning"
                class="process-more"
                style="cursor: pointer"
              >+{{ processExtraCount(scope.row) }}</el-tag>
            </el-popover>
            <span v-if="!allProcessNames(scope.row).length">-</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="模板内容预览" min-width="240" align="center" show-overflow-tooltip />
      <el-table-column prop="isEnable" label="启用" width="80" align="center">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.isEnable"
            active-value="0"
            inactive-value="1"
            active-color="#F56C6C"
            inactive-color="#DCDFE6"
            @change="isEnableChange(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="170" align="center" />
      <el-table-column label="操作" width="260" align="center" fixed="right">
        <template slot-scope="scope">
          <el-button type="primary" icon="el-icon-edit" size="mini" @click="editForm(scope.row)">编辑</el-button>
          <el-button type="success" icon="el-icon-view" size="mini" @click="previewForm(scope.row)">预览</el-button>
          <el-button type="danger" icon="el-icon-delete" size="mini" @click="remove(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination
          background
          :page-sizes="[10, 15, 20, 25]"
          :page-size="limit"
          :current-page.sync="page"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </footer>

    <!-- 新增 / 编辑 -->
    <el-dialog
      :title="editBoolean ? '编辑模板' : '新增模板'"
      :visible.sync="dialogFormVisible"
      :close-on-click-modal="false"
      width="560px"
      @close="resetForm('ruleForm')"
    >
      <el-form ref="ruleForm" :model="ruleForm" :rules="rules" label-width="100px" size="small">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="ruleForm.name" clearable placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="关联流程" prop="modelKeys">
          <el-select
            v-model="ruleForm.modelKeys"
            multiple
            filterable
            clearable
            collapse-tags
            placeholder="请选择关联流程（可多选）"
            style="width: 100%"
          >
            <el-option
              v-for="item in models"
              :key="item.key"
              :label="item.name"
              :value="item.key"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="模板内容" prop="content">
          <el-input
            v-model="ruleForm.content"
            type="textarea"
            :rows="5"
            :placeholder="contentPlaceholder"
          />
          <div class="form-tip">{{ contentTip }}</div>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch
            v-model="ruleForm.isEnable"
            active-value="0"
            inactive-value="1"
            active-color="#F56C6C"
            inactive-color="#DCDFE6"
          />
          <span class="form-tip" style="margin-left: 8px">启用后消息按此模板格式化下发</span>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" @click="resetForm('ruleForm')">取消</el-button>
        <el-button type="primary" size="small" @click="submitForm('ruleForm')">确认</el-button>
      </div>
    </el-dialog>

    <!-- 预览 -->
    <el-dialog title="模板预览" :visible.sync="previewVisible" width="560px" :close-on-click-modal="false">
      <el-form label-width="100px" size="small">
        <el-form-item label="模板名称">{{ previewData.name }}</el-form-item>
        <el-form-item label="关联流程">
          <div class="process-cell">
            <el-tag
              v-for="(name, idx) in allProcessNames(previewData)"
              :key="'prev_' + idx"
              size="mini"
              type="info"
              class="process-tag"
            >{{ name }}</el-tag>
            <span v-if="!allProcessNames(previewData).length">-</span>
          </div>
        </el-form-item>
        <el-form-item v-if="previewVariables.length" label="变量填充">
          <div class="var-list">
            <div v-for="item in previewVariables" :key="item.key" class="var-item">
              <code>{{ formatVar(item.key) }}</code> → {{ item.value }}
            </div>
          </div>
        </el-form-item>
        <el-form-item label="原始内容">
          <div class="preview-box">{{ previewData.content }}</div>
        </el-form-item>
        <el-form-item label="预览效果">
          <div class="preview-box preview-result">{{ previewData.previewContent }}</div>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="primary" @click="previewVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";

export default {
  name: "messageTemplate",
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      contentPlaceholder:
        "固定文字 + {{参数名}} 占位符，例如：流程申请人：{{applyUser}} 流程名称：{{flowName}}（参数名需与流程里的参数一致）",
      contentTip:
        "支持变量占位符，例如 {{applyUser}}、{{flowName}}，预览时会自动填充示例值",
      models: [],
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      keyword: "",
      modelKey: "",
      loading: false,
      dialogFormVisible: false,
      editBoolean: false,
      previewVisible: false,
      previewData: {},
      ruleForm: {
        id: "",
        name: "",
        modelKeys: [],
        content: "",
        isEnable: "0",
      },
      rules: {
        name: [{ required: true, message: "请输入模板名称", trigger: "blur" }],
        content: [{ required: true, message: "请输入模板内容", trigger: "blur" }],
      },
    };
  },
  computed: {
    previewVariables() {
      const vars = this.previewData.variables || {};
      return Object.keys(vars).map((key) => ({ key, value: vars[key] }));
    },
  },
  created() {
    this.loadModels();
    this.getSaerch();
  },
  methods: {
    indexMethod(index) {
      return (this.page - 1) * this.limit + index + 1;
    },
    formatVar(key) {
      return "{{" + key + "}}";
    },
    splitNames(row) {
      const text = (row && (row.modelName || row.modelKey)) || "";
      if (!text) return [];
      return text.split(/[,;|]/).map((s) => s.trim()).filter(Boolean);
    },
    allProcessNames(row) {
      return this.splitNames(row);
    },
    visibleProcessNames(row) {
      const names = this.allProcessNames(row);
      return names.length > 2 ? names.slice(0, 2) : names;
    },
    processExtraCount(row) {
      const names = this.allProcessNames(row);
      return names.length > 2 ? names.length - 2 : 0;
    },
    loadModels() {
      this.$get(this.baseURL + this.site.modelListn).then((res) => {
        if (res.code == 0) {
          this.models = res.object || [];
        }
      });
    },
    onSearch() {
      this.page = 1;
      this.getSaerch();
    },
    onReset() {
      this.keyword = "";
      this.modelKey = "";
      this.onSearch();
    },
    getSaerch() {
      this.loading = true;
      this.$get(this.baseURL + this.site.msgTemplate.list, {
        page: this.page,
        size: this.limit,
        keyword: this.keyword,
        modelKey: this.modelKey,
      }).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object.content || [];
          this.total = res.object.totalElements || 0;
          this.loading = false;
        } else {
          this.loading = false;
          this.$message.error(res.msg || "查询失败");
        }
      }).catch(() => {
        this.loading = false;
      });
    },
    handleSizeChange(val) {
      this.limit = val;
      this.page = 1;
      this.getSaerch();
    },
    handleCurrentChange(val) {
      this.page = val;
      this.getSaerch();
    },
    dialogForm() {
      this.ruleForm = {
        id: "",
        name: "",
        modelKeys: [],
        content: "",
        isEnable: "0",
      };
      this.editBoolean = false;
      this.dialogFormVisible = true;
    },
    editForm(row) {
      const keys = row.modelKey
        ? row.modelKey.split(/[,;|]/).map((s) => s.trim()).filter(Boolean)
        : [];
      this.ruleForm = {
        id: row.id,
        name: row.name,
        modelKeys: keys,
        content: row.content,
        isEnable: row.isEnable,
      };
      this.editBoolean = true;
      this.dialogFormVisible = true;
    },
    buildSubmitPayload() {
      const keys = this.ruleForm.modelKeys || [];
      const names = keys.map((key) => {
        const hit = this.models.find((m) => m.key === key);
        return hit ? hit.name : key;
      });
      return {
        id: this.ruleForm.id,
        name: this.ruleForm.name,
        messageSource: "审批系统",
        modelKey: keys.join(","),
        modelName: names.join(","),
        content: this.ruleForm.content,
        isEnable: this.ruleForm.isEnable,
      };
    },
    submitForm(formName) {
      this.$refs[formName].validate((valid) => {
        if (!valid) return;
        const payload = this.buildSubmitPayload();
        if (this.editBoolean) {
          this.$post(this.baseURL + this.site.msgTemplate.upd, payload).then((res) => {
            if (res.code == 0) {
              this.$message.success("修改成功");
              this.dialogFormVisible = false;
              this.getSaerch();
            } else {
              this.$message.error(res.msg);
            }
          });
        } else {
          this.$put(this.baseURL + this.site.msgTemplate.add, payload).then((res) => {
            if (res.code == 0) {
              this.$message.success("添加成功");
              this.dialogFormVisible = false;
              this.getSaerch();
            } else {
              this.$message.error(res.msg);
            }
          });
        }
      });
    },
    resetForm(formName) {
      this.dialogFormVisible = false;
      this.editBoolean = false;
      if (this.$refs[formName]) {
        this.$refs[formName].resetFields();
      }
    },
    isEnableChange(row) {
      this.$post(this.baseURL + this.site.msgTemplate.upd, {
        id: row.id,
        isEnable: row.isEnable,
      }).then((res) => {
        if (res.code == 0) {
          this.$message.success(row.isEnable === "0" ? "已启用" : "已停用");
        } else {
          this.$message.error(res.msg);
          row.isEnable = row.isEnable === "0" ? "1" : "0";
        }
      }).catch(() => {
        row.isEnable = row.isEnable === "0" ? "1" : "0";
      });
    },
    previewForm(row) {
      this.$get(this.baseURL + this.site.msgTemplate.preview + row.id).then((res) => {
        if (res.code == 0) {
          this.previewData = res.object || {};
          this.previewVisible = true;
        } else {
          this.$message.error(res.msg || "预览失败");
        }
      });
    },
    remove(row) {
      const source = row.messageSource || "审批系统";
      const sameSourceCount = (this.tableData || []).filter(
        (item) => (item.messageSource || "审批系统") === source
      ).length;
      let msg = "确认删除模板「" + row.name + "」？";
      if (sameSourceCount <= 1) {
        msg += "删除后该来源将无可用模板。";
      }
      this.$confirm(msg, "删除模板", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          this.$delete(this.baseURL + this.site.msgTemplate.del, row.id).then((res) => {
            if (res.code == 0) {
              this.$message.success("删除成功");
              this.getSaerch();
            } else {
              this.$message.error(res.msg);
            }
          });
        })
        .catch(() => {});
    },
  },
};
</script>

<style scoped>
.form-tip {
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
  margin-top: 4px;
}
.preview-box {
  white-space: pre-wrap;
  word-break: break-all;
  background: #f5f7fa;
  border-radius: 4px;
  padding: 10px 12px;
  line-height: 1.6;
  color: #606266;
}
.preview-result {
  background: #ecf5ff;
  color: #303133;
}
.process-cell {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 4px;
}
.process-tag {
  margin: 0;
}
.process-more {
  margin: 0;
}
.process-all-list {
  max-height: 240px;
  overflow-y: auto;
}
.process-all-item {
  padding: 4px 0;
  border-bottom: 1px solid #ebeef5;
  line-height: 1.5;
}
.process-all-item:last-child {
  border-bottom: none;
}
.var-list {
  background: #fafafa;
  border-radius: 4px;
  padding: 8px 10px;
}
.var-item {
  line-height: 1.8;
  color: #606266;
}
.var-item code {
  color: #e6a23c;
}
</style>
