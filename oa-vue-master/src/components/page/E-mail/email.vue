<template>
  <div class="content-main">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
        <div class="filter-container card-search">
          <el-row :gutter="24">
            <el-col :span="8">
              <el-input v-model="param.email" placeholder="请输入邮件地址" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="getData">
                <template slot="prepend">邮件地址</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="param.sendTo" placeholder="请输入目标邮件" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="getData">
                <template slot="prepend">目标邮件</template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-input v-model="param.reason" placeholder="请输入外发原因" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="getData">
                <template slot="prepend">外发原因</template>
              </el-input>
            </el-col>
          </el-row>
          <el-row :gutter="24" style="margin-top:10px;">
            <el-col :span="8">
              <el-input v-model="param.applyUserName" placeholder="请输入申请用户" size="small" suffix-icon="el-icon-search"
                class="filter-item" clearable v-on:input="getData">
                <template slot="prepend">申请用户</template>
              </el-input>
            </el-col>
          </el-row>
        </div>

        <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border align="center"
          size="medium">
          <el-table-column align="center" prop="email" label="邮件地址">
          </el-table-column>

          <el-table-column align="center" prop="sendTo" label="目标邮件">
          </el-table-column>

          <el-table-column align="center" prop="reason" label="外发原因">
          </el-table-column>

          <el-table-column align="center" prop="deadLine" label="使用周期" width="80">
          </el-table-column>

          <el-table-column align="center" prop="applyUserName" label="申请用户" width="100">
            <template slot-scope="scope">
              <el-tag size="small" type="info">{{ scope.row.applyUserName }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column align="center" prop="applyTime" label="申请时间" width="110">
          </el-table-column>

          <el-table-column align="center" prop="status" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.processStatus == 0" type="success" size="small" effect="dark">完成</el-tag>
              <el-tag v-if="scope.row.processStatus == 1" type="primary" size="small" effect="dark">审批中</el-tag>
              <el-tag v-if="scope.row.processStatus == 2" type="warning" size="small" effect="dark">终止</el-tag>
              <el-tag v-if="scope.row.processStatus == 3" type="info" size="small" effect="dark">取消</el-tag>
            </template>
          </el-table-column>

          <el-table-column align="center" prop="startDate" label="开始时间" width="110">
          </el-table-column>

          <el-table-column align="center" prop="endDate" label="结束时间" width="110">
          </el-table-column>

          <el-table-column align="center" prop="processComment" label="其他需求">
          </el-table-column>

          <el-table-column align="center" prop="processInstanceId" label="流程编号">
            <template scope="scope">
              <el-tooltip effect="dark" content="查看流程" placement="top">
                <el-link type="success" @click="jump(scope, tableData)">{{
                  scope.row.processInstanceId.slice(-6)
                  }}</el-link>
              </el-tooltip>
            </template>
          </el-table-column>

          <el-table-column align="center" prop="operateUser" label="操作人" width="100">
            <template slot-scope="scope">
              <el-tag size="small">{{ scope.row.operateUser }}</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <footer class="footer clearfix">
          <div class="pagination">
            <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 15, 20, 25]" :page-size="param.size" layout="total, sizes, prev, pager, next, jumper"
              :total="total">
            </el-pagination>
          </div>
        </footer>

      </el-tab-pane>
      <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/email"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  data: function () {
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/activityTask`,
      activeName: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      total: 0,
      loading: true,
      applyUserName: "",
      param: {
        page: 1,
        size: 10,
        applyUserName: "",
        email: "",
        sendTo: "",
        reason: "",
      },
    };
  },
  computed: {},
  watch: {},
  created() {
    this.getData();
  },

  methods: {
    getData(param) {
      this.loading = true;
      this.$get(this.baseURL + this.site.emailList, this.param).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object.content;
          this.total = res.object.totalElements;
        } else {
          this.$message.error(res.msg);
        }
        this.loading = false;
      });
    },

    jump(e) {
      let pId = e.row.processInstanceId;
      this.$router.push({ path: "/processParticipate", query: { id: pId } });
    },

    handleSizeChange(val) {
      this.param.size = val;
      this.getData();
    },

    handleCurrentChange(val) {
      this.param.page = val;
      this.getData();
    },
  },
};
</script>

<style scoped>
.handle-box {
  margin-bottom: 20px;
}

.iframe {
  width: 100%;
  height: 700px;
}
</style>
