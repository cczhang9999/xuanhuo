<template>
  <!-- 购买域名/批量购买任务管理 -->
  <div id="sub_domain_ddtl">
    <div class="sub_domain_list">
      <el-row style=""><!-- 按钮部分 -->
        <el-col :span="6">
          <el-input v-model="temp.task_id" placeholder="搜索任务id" @keyup.enter.native="changeSearchValue"
                    @clear="changeSearchValue" clearable>
            <label style="width:64px;font-weight:400;" slot="prepend">任务ID</label>
            <el-button slot="append" icon="el-icon-search" @click="changeSearchValue"></el-button>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-input v-model="temp.domains__contains" placeholder="搜索域名" @keyup.enter.native="changeSearchValue"
                    @clear="changeSearchValue" clearable>
            <label style="width:64px;font-weight:400;" slot="prepend">域名</label>
            <el-button slot="append" icon="el-icon-search" @click="changeSearchValue"></el-button>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-select v-model="temp.from_system" clearable placeholder="请选择系统" @change="changeSearchValue"
                     style="width: 100%">
            <el-option
                label="流程系统"
                value="1">
            </el-option>
            <el-option
                label="域名系统"
                value="2">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-date-picker
              format="yyyy-MM-dd HH:mm:ss"
              value-format="yyyy-MM-dd HH:mm:ss"
              v-model="temp.time"
              @change="changeSearchValue"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="20">
        </el-col>
        <el-col :span="4" class="sub_domain_list_button">
          <el-button type="primary" size="mini" plain @click="toImportDomain">导出任务</el-button>
        </el-col>
      </el-row>
      <el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor"
                size="medium" @selection-change="changeSelection"><!-- 数据表部分 -->
        <el-table-column type="selection" width="55" align="center"></el-table-column>
        <el-table-column prop="task_id" label="任务ID" align="center">
        </el-table-column>
        <el-table-column prop="from_system" label="任务来源" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.from_system==1">流程系统</span>
            <span v-else-if="scope.row.from_system==2">域名系统</span>
          </template>
        </el-table-column>
        <el-table-column prop="domains_count" label="域名数量" align="center">
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" align="center">
        </el-table-column>
        <el-table-column prop="end_time" label="结束时间" align="center">
        </el-table-column>
        <el-table-column prop="from_user" label="操作人" align="center"></el-table-column>
        <el-table-column prop="status" label="当前状态" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.status==0">未知</span>
            <span v-else-if="scope.row.status==1">进行中</span>
            <span v-else-if="scope.row.status==2">完成</span>
            <span v-else-if="scope.row.status==3">失败</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="sub_domain_pagination">
        <el-pagination background @size-change="changePaginationSize" @current-change="changePaginationPage"
                       :page-sizes="pagination.pageSizes" :page-size="pagination.size" :current-page="pagination.page"
                       layout="total, sizes, prev, pager, next, jumper" :total="pagination.total">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";
import {getSocket} from '@/utils/webSocket'
import moment from 'moment';
// 动态图片
import svgs from './../svgs';
import CusSvg from "@/components/Svg";

// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块
// import tempdata from "./../tempdata";

const pageName = '购买域名/批量购买任务管理';
const pagePath = 'buy/batch_buy_task';


export default {
  name: 'BuyBatchbuytask',
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  components: {CusSvg},
  data() {
    return {
      pageName: pageName,
      visiblepopover: false,
      tableBgColor: { // 通用列表样式
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      temp: { // 对应sels的临时内容
        task_id: "",
        domains__contains: "",
        from_system: "",
        time: "",
      },

      sels: { // TODO: 选项数据
        task_id: "",
        domains__contains: "",
        from_system: "",
        created_at: "",
        end_time: "",
      },
      formData: {
        selections: [], // 表单勾选列表
      },
      pagination: { // 列表分页
        size: 10,
        page: 1,
        total: 0,
        pageSizes: ['10', '20', '50', '100', '500', '1000'],
      },
      list: { // 页面列表数据
        datas: [], // 主数据列表,
        templateListDatas: [], // 模板数据列表,
      },
      show: {
        isBatchRelationTemplate: false, // 批量备注操作
      },
      loading: {
        list: false,
      },
      rules: {
        template_id: [
          {
            required: true,
            message: "请选择模板",
            trigger: ["change", "blur"],
          },
        ],
      }
    };
  },
  created() {
    this.getDomains();
  }, // created
  methods: {
    //导出
    toImportDomain() {
      if (this.formData.selections.length == 0) {
        this.$message.warning(`至少勾选一条数据，才可进行导出...`);
        return;
      }
      this.loading.importDomain = true;
      let d = new Date();
      let name = moment(d).format('YYYY-MM-DD HH:mm:ss');
      const statusName = ['未知', '进行中', '完成', '失败']
      const data = this.formData.selections.map(item => {
        item.from_system_name = item.from_system == 1 ? "流程系统" : item.from_system == 2 ? "域名系统" : ""
        item.status_name = statusName[item.status]
        item.task_id = item.task_id + "\t"
        item.created_at = item.created_at + "\t"
        item.end_time = (item.end_time || "-") + "\t"
        return item
      })
      let head = [
        {
          key: "task_id",
          title: "任务ID"
        },
        {
          key: "from_system_name",
          title: "任务来源"
        },
        {
          key: "domains_count",
          title: "域名数量"
        },
        {
          key: "created_at",
          title: "创建时间"
        },
        {
          key: "end_time",
          title: "结束时间"
        },
        {
          key: "from_user",
          title: "操作人"
        },
        {
          key: "status_name",
          title: "当前状态"
        }
      ]
      this.saveCSV('批量购买域名导出任务_' + name + '.csv', head, data).then(() => {
        console.log('success')
      })
    },
    isMSbrowser() {
      const userAgent = window.navigator.userAgent
      return userAgent.indexOf('Edge') !== -1 || userAgent.indexOf('Trident') !== -1
    },
    format (data)  {
      return String(data).replace(/"/g, '""').replace(/(^[\s\S]*$)/, '"$1"')
    },
    // 下载CSV格式文件
    saveCSV(title, head, data) {
      let wordSeparator = ','
      let lineSeparator = '\n'

      let reTitle = title + '.csv'
      let headBOM = '\ufeff'
      let headStr = head ? head.map(item => this.format(item.title)).join(wordSeparator) + lineSeparator : ''
      let keys = head ? head.map(item => item.key) : ''
      let dataStr = ""
      data.forEach((item, index) => {
        let dataString = '';
        for (let i = 0; i < keys.length; i++) {
          dataString += item[keys[i]] + ',';
        }
        dataStr += index < data.length ? dataString.replace(/,$/, '\n') : dataString.replace(/,$/, '');
      });
      return this.isMSbrowser()
          ? new Promise(resolve => { // Edge、IE11
            let blob = new Blob([headBOM + headStr + dataStr], {type: 'text/plain;charset=utf-8'})
            window.navigator.msSaveBlob(blob, reTitle)
            resolve()
          })
          : new Promise(resolve => { // Chrome、Firefox
            let a = document.createElement('a')
            a.href = 'data:text/csv;charset=utf-8,' + headBOM + encodeURIComponent(headStr + dataStr)
            a.download = reTitle
            a.click()
            resolve()
          })
    },
    changeSearchValue() {
      this.sels.domains__contains = this.temp.domains__contains.trim() || '';
      this.sels.task_id = this.temp.task_id.trim() || '';
      this.sels.from_system = this.temp.from_system;
      if (this.temp.time) {
        this.sels.end_time = this.temp.time[1] || '';
        this.sels.created_at = this.temp.time[0] || '';
      } else {
        this.sels.end_time = '';
        this.sels.created_at = '';
      }
      this.pagination.page = 1 // 重置页数
      this.getDomains();
    },
    /**
     * 分页变更页数
     */
    changePaginationPage(page) {
      this.pagination.page = page;
      this.getDomains();
    }, // changePaginationPage
    /**
     * 分页变更页数据量
     */
    changePaginationSize(size) {
      this.pagination.size = size;
      this.pagination.page = 1 // 重置页数
      this.getDomains();
    }, // changePaginationSize
    /**
     *   得到域名列表
     */
    getDomains() {
      // console.log("this.sels", this.sels)
      // console.log("this.temp", this.temp)
      const params = {
        limit: this.pagination.size,
        page: this.pagination.page,
        task_id: this.sels.task_id,
        domains__contains: this.sels.domains__contains,
        from_system: this.sels.from_system,
        created_at__gte: this.sels.created_at,
        created_at__lte: this.sels.end_time,
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_buy_task_list',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        // console.log('res', res)
        let bakArr = [];
        if (res.data && Array.isArray(res.data)) {
          bakArr = res.data;
          if (res && res.count) {
            that.pagination.total = res.count;
          } else {
            that.pagination.total = 0;
          }
          that.list.datas = bakArr;
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    }, // getDomains
    /**
     * 勾选控制
     */
    changeSelection(val) {
      this.formData.selections = val;
    },
  }, // methods
}
</script>

<style lang="scss" scoped>
#sub_domain_ddtl {
  width: 100%;
  height: 100%;

  .font-cyan {
    color: #13C2C2;
  }

  .el-row {
    margin: 8px 8px;
    width: calc(100% - 16px);
    overflow: hidden;

    .el-radio-button {
      margin: 0 6px;
      overflow: hidden;
      background: aliceblue !important;
      border: 0 !important;
    }

    .el-radio-button__inner, .el-checkbox-button__inner {
      background: aliceblue !important;
      border: 0 !important;
    }

    .is-active {
      .el-radio-button__inner {
        color: #00adb5 !important;
        border-bottom: 1px solid #00adb5 !important;
      }
    }

    .is-checked {
      .el-checkbox-button__inner {
        color: #00adb5 !important;
        // border-bottom: 1px solid #00adb5 !important;
        box-shadow: 0 0 0 0 !important;
      }
    }

    .el-input {
      margin: 0 4px;
      max-width: calc(100% - 8px);

      .el-button {
        padding: 10px !important;
      }
    }
  }

  .sub_domain_list {
    &_add {
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 5px;

      .el-button {
        width: calc(100% - 16px);
      }
    }

    &_button {
      display: flex;
      justify-content: flex-end;
    }

    .el-row {
      padding: 0px 8px;
      width: calc(100% - 16px);
      display: flex;
      align-items: center;

      .el-col {

      }
    }

    .el-table {
      margin-left: 8px;
      margin-right: 8px;
      width: calc(100% - 16px);
    }

    .el-table__row {
      .col_svg {
        display: inline-block;
        margin-right: 4px;
        width: 16px;
        height: 16px;
        overflow: hidden;
        background-size: 100% 100%;
        background-position: 50% 50%;
      }
    }

    .sub_domain_pagination {
      margin-left: 8px;
      margin-right: 8px;
      width: calc(100% - 16px) !important;
    }
  }
}

.domain_dialog .el-dialog {
  width: 600px;
  display: flex;
  flex-direction: column;
  align-items: center; /*垂直居中*/
  justify-content: center; /*水平居中*/
  .el-dialog__header, .el-dialog__body, .el-dialog__footer {
    width: 100%;
  }

  .el-textarea {
    margin-top: 8px;
  }

  .el-dialog__title {
    margin-left: calc(50% - 36px);
  }
}

.messagetext {
  word-wrap: break-word;
  word-break: break-all;
}
</style>

