<template>
  <main>
    <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" border stripe align="center" size="medium">
      <el-table-column align="left" prop="title" label="流程名称" width="">
      </el-table-column>

      <el-table-column align="center" prop="processName" label="流程类型" width="200">
      </el-table-column>

      <el-table-column align="center" prop="userName" label="申请人" width="150">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.userName}}</el-tag>
        </template>
      </el-table-column>

      <el-table-column align="center" prop="createTime" label="保存时间" width="200">
      </el-table-column>

      <el-table-column label="操作" align="center" width="200">
        <template slot-scope="scope">
          <el-button type="primary" @click="editForm(scope.row)" size="mini" icon="el-icon-edit">编辑</el-button>
          <el-button type="primary" @click="remove(scope.row)" size="mini" icon="el-icon-delete">删除</el-button>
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
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
export default {
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      page: 1,
      limit: 10,
      total: 0,
    };
  },
  created() {
    this.getData();
  },

  methods: {
    /** 获取草稿列表 */
    getData() {
      let that = this;
      that.loading = true;
      that.$get(that.baseURL + that.site.pageListDraftProcess, {
        page: that.page,
        size: that.limit
      }).then((res) => {
        if (res.code == 0) {
          // 根据保存时间升序排列
          res.object.content = res.object.content.sort(function (a, b) {
            return a.createTime < b.createTime ? 1 : -1;
          });
          that.total = res.object.totalElements;
          that.tableData = res.object.content;
          that.loading = false;
        } else {
          that.$message.error(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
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

    /** 编辑草稿 */
    editForm(row) {
      let params = { 
          header: row.processName, 
          title: row.title, 
          modelKey: row.modelKey, 
          modelId: row.processDefinitionId, 
          draftId: row.id, 
          detail: row.detail, 
          formKey: row.formKey, 
          type: 'draft' };
      sessionStorage.setItem('params', JSON.stringify(params))
      this.$router.push({
        name: "drawer",
        // params: { 
        //   header: row.processName, 
        //   title: row.title, 
        //   modelKey: row.modelKey, 
        //   modelId: row.processDefinitionId, 
        //   draftId: row.id, 
        //   detail: row.detail, 
        //   formKey: row.formKey, 
        //   type: 'draft' },
      });
    },

    /** 删除草稿 */
    remove(rwo) {
      let that = this;
      that.$confirm("确定是否要删除", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        that.$delete(that.baseURL + that.site.deleteDraftProcess, rwo.id).then((res) => {
          if (res.code == 0) {
            that.$message.success(res.msg);
            this.getData();
          } else {
            that.$message.error(res.msg);
          }
        }).catch((err) => {
          that.$message.error(err);
        });
      });
    }
  }
};
</script>
<style scoped></style>