<template>
  <main class="content-main">
    <div class="card-head">
      <h5 class="title">服务器资源下线满七天列表</h5>
    </div>
    <el-table
      v-loading="loading"
      :data="tableData"
      stripe
      border
      size="medium"
      height="310px"
      style="overflow-y: auto;"
    >
       <el-table-column
        align="left"
        label="IP详情"
        width="200"
      >
        <template slot-scope="scope">
          <p v-if="scope.row.serverInnerIp">内网IP：{{scope.row.serverInnerIp}}</p>
          <p  v-if="scope.row.serverOuterIp">外网IP：{{scope.row.serverOuterIp}}</p>
        </template>
      </el-table-column>

      <el-table-column
        align="center"
        prop="processInstanceId"
        label="流程编号"
        width="90"
      >
        <template slot-scope="scope">
          <el-tooltip effect="dark" :content="scope.row.processInstanceId" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.processInstanceId.slice(-6)}}</el-button>
					</el-tooltip>
          <el-tooltip effect="dark" content="复制编号" placement="top">
            <el-button
              class="tag-read"
              size="small"
              type="text"
              icon="el-icon-document-copy"
              :data-clipboard-text="
                '请审批我的流程，流程编号为：' + scope.row.processInstanceId
              "
              @click="copy"
            ></el-button>
          </el-tooltip>
        </template>
      </el-table-column>

      <el-table-column
        align="left"
        prop="serverName"
        label="流程标题"
      >
      <template slot-scope="scope">
        <el-popover
          placement="top-start"
          min-width="160"
          trigger="hover"
          :content="scope.row.serverName">
          <div class="code-text" slot="reference">{{scope.row.serverName}}</div>
      </el-popover>
      </template>
      </el-table-column>

      <el-table-column
        align="center"
        prop="applyTime"
        label="服务器下线时间"
        width="128"
      >
        <template slot-scope="scope">
          <p>{{scope.row.applyTime.substring(0, scope.row.applyTime.indexOf(' '))}}</p>
          <p>{{scope.row.applyTime.substring(scope.row.applyTime.indexOf(' ') + 1)}}</p>
        </template>
      </el-table-column>

      <el-table-column
        align="center"
        prop="resourceStatus"
        label="服务器资源"
        width="100"
      >
        <template slot-scope="scope">
          <span v-if="scope.row.resourceStatus == 1">处理完毕</span>
          <span style="color: #f5365c" v-if="scope.row.resourceStatus == 0"
            >等待处理</span
          >
        </template>
      </el-table-column>

      <el-table-column align="left" label="操作" width="80">
        <template slot-scope="scope">
          <el-button
            type="text"
            @click="ondialogDelegateUser(scope.row)"
            size="mini"
            icon="el-icon-edit"
          >
            修改
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]"
          :page-size="limit"
          :current-page="page"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </footer>

    <el-dialog
      center
      title="修改"
      width="30%"
      :visible.sync="agentVisible"
      center
    >
      <div class="align-center">
        <el-select
          style="width: 100%"
          size="small"
          v-model="resourceStatus"
          filterable
          clearable
          placeholder="服务器资源状态修改操作"
        >
          <el-option label="等待处理" :value="0" />
          <el-option label="处理完毕" :value="1" />
        </el-select>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button
          type="info"
          size="small"
          icon="el-icon-close"
          @click="agentVisible = false"
          >关 闭
        </el-button>
        <el-button
          type="primary"
          size="small"
          icon="el-icon-check"
          @click="onDelegateUser"
          >确 定</el-button
        >
      </div>
    </el-dialog>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
import Clipboard from "clipboard";
export default {
  data() {
    return {
      resourceStatus: "",
      taskID: "",

      total: 0,
      page: 1,
      limit: 10,

      tableData: [],

      agentVisible: false,
      loading: true,
    };
  },

  created() {
    this.getData();
  },

  methods: {
    /** 获取列表 */
    getData() {
      let that = this;
      that.loading = true;
      that
        .$get(that.baseURL + that.site.offlineSaven, {
          page: that.page,
          size: that.limit,
        })
        .then((res) => {
          if (res.code == 0) {
            that.tableData = res.object.content;
            that.total = res.object.totalElements;
          }
          setTimeout(() => {
            that.loading = false;
          }, 250);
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

    /** 打开弹窗 */
    ondialogDelegateUser(item) {
      this.taskID = item.id;
      this.agentVisible = true;
    },

    /** 修改 */
    onDelegateUser() {
      let self = this;
      self
        .$post(self.baseURL + self.site.updateOfflineResourceStatus, {
          id: self.taskID,
          resourceStatus: self.resourceStatus,
        })
        .then((res) => {
          if (res.code == 0) {
            self.agentVisible = false;
            self.$message.success(res.msg);
            self.resourceStatus = "";
            this.getData();
          } else {
            self.resourceStatus = "";
            self.$message.error(res.msg);
          }
        });
    },
    /** 复制 */
    copy() {
      let clipboard = new Clipboard(".tag-read");
      clipboard.on("success", (e) => {
        this.$message.success("复制成功");
        clipboard.destroy();
      });

      clipboard.on("error", (e) => {
        this.$message.warning("该浏览器不支持自动复制");
        clipboard.destroy();
      });
    },
  },

  watch: {},
};
</script>
<style lang="scss" scoped>
@import "../Process/process.scss";
.title {
  font-size: 16px;
  color: #343a40;
  margin: -10px 0px 8px 0px;
}
.card-head {
  border-bottom: solid 1px #e8ecf1;
}
.code-text {
  width: 100%;
  overflow:hidden;
  text-overflow:ellipsis;
  white-space:nowrap;
}
</style>
