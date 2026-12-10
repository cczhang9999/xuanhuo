<template>
  <main class="content-main">
    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="24">
          <el-button v-if="buttons.addDeploy_btn" type="primary" size="small" icon="el-icon-circle-check"
                     @click="ingornAll()">全部已读
          </el-button>
          <el-button v-if="buttons.addDeploy_btn" type="danger" size="small" icon="el-icon-delete"
                     @click="deletBath()">批量删除
          </el-button>
          <el-button v-if="buttons.addDeploy_btn" type="danger" size="small" icon="el-icon-delete"
                     @click="deletAll()">删除全部
          </el-button>
        </el-col>
      </el-row>
    </div>
    <el-row style="margin-bottom:5px">
      <el-col :span="24">
        <el-radio-group v-model="approvalType">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="0">我的待办</el-radio-button>
          <el-radio-button label="1">我的经办</el-radio-button>
          <el-radio-button label="2">我的申请</el-radio-button>
        </el-radio-group>
        <span style="margin-left: 20px">
          <el-radio-group v-model="ignored">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="0">未读</el-radio-button>
            <el-radio-button label="1">已读</el-radio-button>
          </el-radio-group>
        </span>
      </el-col>
    </el-row>
    <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" stripe border align="center"
              @selection-change="handleSelectionChange"
              :row-key="getRowKeys"
              size="medium">
      <el-table-column
          type="selection"
          :reserve-selection="true"
          width="50">
      </el-table-column>
      <el-table-column align="center" prop="procInstId" label="流程编号" width="150">
        <template slot-scope="scope">
          <el-tooltip effect="dark" :content="scope.row.procInstId" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.procInstId.slice(-6)}}</el-button>
					</el-tooltip>
          <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy"
                     :data-clipboard-text="scope.row.procInstId" @click="copy">复制
          </el-button>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="procDefName" label="流程标题" show-overflow-tooltip>
      </el-table-column>
      <el-table-column align="center" prop="taskName" label="任务节点"  show-overflow-tooltip>
      </el-table-column>
<!--      <el-table-column align="center" prop="createUser" label="处理人"  show-overflow-tooltip width="150">-->
<!--      </el-table-column>-->
<!--      <el-table-column align="center" prop="createTime" label="处理时间"   >-->
<!--      </el-table-column>-->
      <el-table-column align="center" prop="ignored" label="申请人"  show-overflow-tooltip width="150">
        <template slot-scope="scope">
          {{ scope.row.applyEntity.userName }}
        </template>
      </el-table-column>
      <el-table-column align="center" prop="ignored" label="申请时间"  width="200">
        <template slot-scope="scope">
          {{ scope.row.applyEntity.applyTime }}
        </template>
      </el-table-column>
      <el-table-column align="center" prop="ignored" label="是否已读" width="80">
        <template slot-scope="scope">
          <div :style="{marginTop: '5px'}">
            <el-tag v-if="scope.row.ignored==0" type="danger" size="small">未读</el-tag>
            <el-tag v-else-if="scope.row.ignored==1" type="success" size="small">已读</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="approvalType" label="消息类型" width="80">
        <template slot-scope="scope">
          <div :style="{marginTop: '5px'}">
            <el-tag v-if="scope.row.approvalType==0" type="warning" size="small">待办</el-tag>
            <el-tag v-else-if="scope.row.approvalType==1" type="info" size="small">经办</el-tag>
            <el-tag v-else-if="scope.row.approvalType==2" type="primary" size="small">申请</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column v-if="buttons.editDeploy_btn || buttons.deleteDeploy_btn" label="操作" align="center" width="150">
        <template slot-scope="scope">
          <el-button v-if="buttons.editDeploy_btn && scope.row.approvalType==0" type="primary" icon="el-icon-finished"
                     @click="seeDetail(scope.row)"
                     size="mini">审批
          </el-button>
          <el-button v-if="buttons.editDeploy_btn && scope.row.approvalType==1 || scope.row.approvalType==2"
                     type="primary" icon="el-icon-view"
                     @click="seeDetail(scope.row)"
                     size="mini">查看详情
          </el-button>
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
  </main>
</template>

<script>
import Clipboard from "clipboard";
import {setTimeout} from "timers";
import style from "@/styles/variables.scss";
import {getSocket} from '@/utils/webSocket'
import {mapState} from 'vuex'

export default {
  data: function () {
    return {
      multipleSelection: [],
      projectCode: "",
      menuCode: "",
      actionCode: "",
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      total: 0,
      page: 1,
      limit: 10,
      activeName: "",
      code: "",
      value: "",
      dialogFormVisible: false,
      timeout: null,
      editBoolean: false,
      approvalType: "",
      ignored: "",
      ruleForm: {
        id: "",
        projectId: "",
        remark: "",
        projectName: "",
        operatePage: "",
        operateAction: "",
        actionCode: "",
        isApproval: "0",
        zzApproval: "0",
        zgApproval: "0",
        zjApproval: "0",
        isEnable: "0",
        isDel: "0",
        projectCode: "",
        interfaceParam: "",
        menuCode: "",
        reqMothed: "",
      },
      loading: true,
      buttons: [],
    };
  },
  computed: {
    ...mapState({//等价于上面的写法
      ishavemessage: state => state.ishavemessage
    })
  },
  watch: {
    approvalType: function (oldV, newV) {
      this.getSaerch();
    },
    ignored: function (oldV, newV) {
      this.getSaerch()
    },
    ishavemessage(newVal, oldVal) {
      this.getSaerch()
    },
  },
  methods: {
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
    seeDetail(row) {
      const self = this
      self.$postNoQS(self.baseURL + self.site.notificationIgnoreBath, [row.id])
          .then((res) => {
            if (res.code == 0) {
              this.$store.commit('changemessagecount1')
            } else {
              this.$message.error(res.msg);
            }
          });

      // 兼容
      // row.processInstanceid = row.procInstId
      row.processInstanceId = row.procInstId
      row.processApplyEntity = row.applyEntity
      row.type = row.procDefName
      row.name = row.taskName
      row.currentTaskName = row.taskName
      row.processApply = row.applyEntity
      row.executionid = row.procInstId
      row.id = row.taskId

      let that = this;
      this.lockProcess(row, () => {
        const url = that.baseURL + that.site.taskForm + "/" + row.taskId;   // /task/form
        that.$get(url).then((res) => {
          let approve = {scope: row, type: 'aotification'};
          sessionStorage.removeItem('details')
          sessionStorage.removeItem('approve')
          // 兼容
          sessionStorage.setItem('details', JSON.stringify(approve))
          sessionStorage.setItem('approve', JSON.stringify(approve))
          // console.log("这里是aotification页面，准备跳转,approve", JSON.parse(sessionStorage.getItem("approve")));
          // console.log("这里是aotification页面，准备跳转,details", JSON.parse(sessionStorage.getItem("details")));
          // 我的申请，我的经办
          if (row.approvalType == 1 || row.approvalType == 2) {
            that.$router.push({
              name: "processDrawer", // 详情
            });
            return
          }
          if (res.code == 0) {
            // 跳转页面s
            if (row.approvalType == 0) {
              that.$router.push({
                name: "processApprove", // 审批
              });
            }
          } else if (res.code == 114) {
            that.$message.warning(res.msg);
          } else {
            self.$message.error("该消息已经被审批，只能查看详情页")
            that.$router.push({
              name: "processDrawer",
            });
          }
        })
      });
    },
    lockProcess(row, bakFun) {
      let that = this;
      // console.log(` lockProcess ... `, row);
      const processInstanceid = row.processInstanceid;
      const url = that.baseURL + that.site.process.lockProcess + processInstanceid;
      // console.log(` lockProcess [${url}] ... `);
      this.$get(url).then((res) => {
        // console.log(` lockProcess bak ..`, res);
        if (res.code == 0) {
          bakFun();
        } else {
          that.$message.warning(res.msg + row.processInstanceid);
          that.getSaerch();
        }
      })
    }, // lockProcess
    handleClick(tab, event) {
      console.log(tab, event);
    },
    deletBath() {
      const self = this
      if (this.multipleSelection.length === 0) {
        this.$message.error("请勾选至少一条数据.");
        return
      }
      const idList = this.multipleSelection.map(m => m.id)
      this.$confirm("确定是否要删除所勾选的数据？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        self.$postNoQS(self.baseURL + self.site.notificationDeleteBath, idList)
            .then((res) => {
              if (res.code == 0) {
                this.$message.success("删除成功");
                this.$store.commit('changemessagecount')

              } else {
                this.$message.error(res.msg);
              }
            });
      });

    },
    deletAll() {
      const self = this
      this.$confirm("确定是否要全部删除？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        self.$post(self.baseURL + self.site.notificationDeleteAll)
            .then((res) => {
              if (res.code == 0) {
                this.$message.success("删除成功");
                this.$store.commit('changemessagecount')

              } else {
                this.$message.error(res.msg);
              }
            });
      });

    },
    ingornAll() {
      const self = this
      self.$post(self.baseURL + self.site.notificationIgnoreAll)
          .then((res) => {
            if (res.code == 0) {
              this.$message.success("全部已读成功！");
              this.$store.commit('changemessagecount')

            } else {
              this.$message.error(res.msg);
            }
          });
    },
    getRowKeys(row) {
      return row.id
    },
    handleSelectionChange(val) {
      this.multipleSelection = val;
    },
    onsearch() {
      this.page = 1
      this.getSaerch()
    },
    getSaerch() {
      this.loading = true;
      this.$get(this.baseURL + this.site.notificationPageList, {
        page: this.page,
        size: this.limit,
        approvalType: this.approvalType,
        ignored: this.ignored,
      }).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object.content;
          this.total = res.object.totalElements;
          this.loading = false;
          // this.$store.commit('changemessagecount1') // 更新消息盒子
        }
      });
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getSaerch();
    },
    handleCurrentChange(val) {
      this.page = val
      this.getSaerch()
    },
    /** 编辑配置 */
    editForm(scope) {
      this.ruleForm = {
        id: scope.id,
        projectId: scope.projectId,
        projectName: scope.projectName,
        operatePage: scope.operatePage,
        operateAction: scope.operateAction,
        actionCode: scope.actionCode,
        isApproval: scope.isApproval,
        zzApproval: scope.zzApproval,
        zgApproval: scope.zgApproval,
        zjApproval: scope.zjApproval,
        isEnable: scope.isEnable,
        isDel: scope.isDel,
        projectCode: scope.projectCode,
        interfaceParam: scope.interfaceParam,
        menuCode: scope.menuCode,
        remark: scope.remark,
        reqMothed: scope.reqMothed,
        creater: scope.creater,
        createTime: scope.createTime,
      };
      this.dialogFormVisible = true;
      this.editBoolean = true;
    },
    debounce(fn, wait) {
      const that = this
      if (this.timeout !== null) clearTimeout(that.timeout)
      this.timeout = setTimeout(fn, wait)
    },
  },
  created() {
    const that = this;
    this.wsSocket = getSocket(that.execWS, {}, (data, ws) => {
      if (data && data.data) {
        try {
          let obj = JSON.parse(data.data);
          if (obj && (obj.bizType === 'WS_CHECK')) {
            console.log("ping")
          } else if (obj && (obj.bizType === 'OA_ACTIVIT_APPROVAL') && obj.data) {
            const {approvalType, ignored, createUser, procDefName, taskName} = obj.data
            const message0 = `${createUser} 创建了${procDefName}-${taskName}节点任务待审批`
            const message1 = `${createUser} 处理了您经办${procDefName}-${taskName}节点任务`
            const message2 = `${createUser} 处理了您申请${procDefName}-${taskName}节点任务`
            const message = approvalType == 0 ? message0 : approvalType == 1 ? message1 : message2
            this.$message.success(message);
            this.debounce(()=>{
              this.getSaerch()
            },1000)
          }else if (obj && (obj.bizType === 'OA_ACTIVIT_APPROVAL_MSG_UPDATE') && obj.data) {
            this.debounce(()=>{
              this.getSaerch()
            },3000)
          }else{
            this.debounce(()=>{
              this.getSaerch()
            },1000)
          }
        } catch (e) {
          console.log(e)
        }
      }

    });
  },
  beforeDestroy() {
    if (this.wsSocket) {
      if (this.wsSocket.close) {
        this.wsSocket.close();
      }
      this.wsSocket = null;
    }
  },
  mounted() {
    this.getSaerch();
    let userData = JSON.parse(sessionStorage.getItem('user'));
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;
  },
};
</script>
<style scoped>
.handle-box {
  margin-bottom: 20px;
}

.handle-select {
  width: 120px;
}

.handle-input {
  width: 300px;
  display: inline-block;
}

.del-dialog-cnt {
  font-size: 16px;
  text-align: center;
}

.table {
  width: 100%;
  font-size: 14px;
}

.red {
  color: #ff0000;
}

.mr10 {
  margin-right: 10px;
}

/deep/ .el-select {
  width: 100% !important;
}
</style>
