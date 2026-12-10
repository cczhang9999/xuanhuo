
<!--
 * @Author: bacchus
 * @Date: 2022-03-11 18:21:17
 * @LastEditors: bacchus
 * @LastEditTime: 2022-03-26 18:19:55
 * @Description: 日志解析
-->

<template>
  <div id="sub_domain_hg">
    <div class="sub_domain_header">
      <el-row>
        <el-col :span="6">
          <el-input
            v-model="temp.domain__icontains"
            placeholder="搜索域名"
            @keyup.enter.native="getRlogs"
            @clear="getRlogs"
            clearable
          >
            <label style="width: 64px; font-weight: 400" slot="prepend"
              >域名</label
            >
            <el-button
              style="width: 34px"
              slot="append"
              icon="el-icon-search"
              @click="getRlogs"
            ></el-button>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-input
            v-model="temp.record__icontains"
            placeholder="搜索主机记录"
            @keyup.enter.native="getRlogs"
            @clear="getRlogs"
            clearable
          >
            <label style="width: 64px; font-weight: 400" slot="prepend"
              >主机记录</label
            >
            <el-button
              style="width: 34px"
              slot="append"
              icon="el-icon-search"
              @click="getRlogs"
            ></el-button>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-input
            v-model="temp.value__icontains"
            placeholder="搜索记录值"
            @keyup.enter.native="getRlogs"
            @clear="getRlogs"
            clearable
          >
            <label style="width: 64px; font-weight: 400" slot="prepend"
              >记录值</label
            >
            <el-button
              style="width: 34px"
              slot="append"
              icon="el-icon-search"
              @click="getRlogs"
            ></el-button>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-input
            v-model="temp.operator__icontains"
            placeholder="搜索操作人"
            @keyup.enter.native="getRlogs"
            @clear="getRlogs"
            clearable
          >
            <label style="width: 64px; font-weight: 400" slot="prepend"
              >操作人</label
            >
            <el-button
              style="width: 34px"
              slot="append"
              icon="el-icon-search"
              @click="getRlogs"
            ></el-button>
          </el-input>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="6">
          <el-input
            v-model="temp.action__icontains"
            placeholder="搜索操作类型"
            @keyup.enter.native="getRlogs"
            @clear="getRlogs"
            clearable
          >
            <label style="width: 64px; font-weight: 400" slot="prepend"
              >操作类型</label
            >
            <el-button
              style="width: 34px"
              slot="append"
              icon="el-icon-search"
              @click="getRlogs"
            ></el-button>
          </el-input>
        </el-col>
        <el-col :span="6" style="margin: 0 5px 0 5px; width: 24.3%">
          <div>
            <el-date-picker
              style="width: 100%"
              @change="changeSelect"
              v-model="temp.dateTime"
              type="datetimerange"
              range-separator="-"
              value-format="yyyy-MM-dd HH:mm:ss"
              :default-time="['00:00:00', '23:59:59']"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            >
            </el-date-picker>
          </div>
        </el-col>
        <el-col :span="6">
          <el-select
            v-model="temp.typ"
            placeholder="筛选类型"
            @change="changeSelect"
            style="width: 100%"
            clearable
          >
            <el-option value="CNAME">CNAME</el-option>
            <el-option value="A">A</el-option>
            <el-option value="MX">MX</el-option>
            <el-option value="TXT">TXT</el-option>
            <el-option value="NS">NS</el-option>
            <el-option value="AAAA">AAAA</el-option>
            <el-option value="SRV">SRV</el-option>
            <el-option value="CAA">CAA</el-option>
          </el-select>
        </el-col>
        <el-col :span="6"> </el-col>
      </el-row>
    </div>
    <div class="sub_domain_list">
      <el-table
        v-loading="loading.list"
        :data="list.datas"
        stripe
        border
        :header-cell-style="tableBgColor"
        size="medium"
        :default-sort="{ prop: 'updated_at', order: 'ascending' }"
        @sort-change="sortChange"
      >
        <el-table-column label="操作类型" prop="action" align="center">
        </el-table-column>
        <el-table-column
          label="域名"
          prop="domain"
          align="center"
          width="160px"
        >
        </el-table-column>
        <el-table-column prop="operator" label="操作人" align="center">
        </el-table-column>
        <el-table-column prop="record" label="主机记录" align="center">
        </el-table-column>
        <el-table-column prop="typ" label="类型" align="center">
        </el-table-column>
        <el-table-column prop="value" label="记录值" align="center">
           <template slot-scope="scope">
            <el-tooltip
              v-if="scope.row.value && scope.row.value.length > 16"
              class="item"
              effect="dark"
              :content="scope.row.value"
              placement="top"
            >
              <span>{{ scope.row.value.slice(0, 16) + "..." }}</span>
            </el-tooltip>
            <span v-else-if="scope.row.value">{{ scope.row.value }}</span>
          </template>
        </el-table-column>
        <el-table-column
          sortable="custom"
          prop="updated_at"
          label="操作时间"
          align="center"
          width="160px"
        >
        </el-table-column>
      </el-table>
      <div class="sub_domain_pagination">
        <el-row>
          <el-col :span="6" class="pageZ">
            <span> 自定义分页：</span>
            <el-tooltip
              class="item"
              effect="dark"
              content="范围: 1 - 1000"
              placement="right"
            >
              <el-input
                v-model="pageZ"
                @change="changePaginationSizeZ"
                clearable
                type="number"
                size="mini"
              ></el-input>
            </el-tooltip>
          </el-col>
          <el-col :span="18" class="page"
            ><el-pagination
              background
              @size-change="changePaginationSize"
              @current-change="changePaginationPage"
              :page-sizes="pagination.pageSizes"
              :page-size="pagination.size"
              :current-page="pagination.page"
              layout="total, sizes, prev, pager, next, jumper"
              :total="pagination.total"
            >
            </el-pagination
          ></el-col>
        </el-row>
      </div>
      <div class="sub_domain_pagination_placeholder"></div>
    </div>
  </div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";

// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块

const pageName = "日志管理/解析操作日志";
const pagePath = "logs/domainlogs";

export default {
  name: "logsDomainlogs",
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  data() {
    return {
      tableBgColor: {
        // 通用列表样式
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      pageZ: null,
      pageName: pageName,
      temp: {
        action__icontains: "",
        operator__icontains: "",
        order_by: "-created_at",
        record__icontains: "",
        typ: "",
        value__icontains: "",
        domain__icontains: "",
        dateTime: [],
      },
      pagination: {
        // 列表分页
        size: 10,
        page: 1,
        total: 0,
        pageSizes: ["10", "20", "50", "100", "500", "1000"],
      },
      list: {
        // 页面列表数据
        datas: [], // 主数据列表
      },
      loading: {
        list: false,
      },
    };
  },
  created() {
    this.getRlogs();
  }, // created
  methods: {
    sortChange(val) {
      this.temp.order_by =
        val.order == "descending"
          ? "created_at"
          : val.order == "ascending"
          ? "-created_at"
          : "";
      this.getRlogs();
    },
    /**
     * 通用select变更触发
     */
    changeSelect() {
      this.getRlogs();
    },
    /**
     * 分页变更页数
     */
    changePaginationPage(page) {
      this.pagination.page = page;
      this.getRlogs();
    },
    //自定义分页
    changePaginationSizeZ(size) {
      if (size > 1000) {
        this.$message.warning(`自定义分页最大1000`);
        return;
      }
      this.pagination.size = size || 10;
      this.getRlogs();
    },
    /**
     * 分页变更页数据量
     */
    changePaginationSize(size) {
      this.pagination.size = size;
      this.pageZ = null;
      this.getRlogs();
    },
    /**
     * TODO: 得到日志解析列表
     * 2022-03-015
     */
    getRlogs() {
      let params = {
        limit: this.pagination.size,
        page: this.pagination.page,
      };
      //去掉空数据
      this.temp = Object.keys(this.temp)
        .filter((key) => this.temp[key] !== "")
        .reduce((acc, key) => ({ ...acc, [key]: this.temp[key] }), {});
      params = Object.assign({}, params, this.temp);
      if (this.temp.dateTime && this.temp.dateTime.length > 0) {
        params.created_at__gte = this.temp.dateTime[0];
        params.created_at__lte = this.temp.dateTime[1];
      }

      delete params.dateTime;
      const reqInfo = {
        pageName: this.pageName,
        urlName: "get_rlogs",
        own: this,
      };
      const that = this;
      this.loading.list = true;
      subReq(reqInfo, params)
        .then((res, apiInfo) => {
          this.loading.list = false;
          let bakArr = [];
          if (res.data && Array.isArray(res.data)) {
            bakArr = res.data;
            if (res && res.count) {
              that.pagination.total = res.count;
            } else {
              that.pagination.total = 0;
            }
            console.log(` bData ${reqInfo.urlName} ... `, bakArr);
            that.list.datas = res.data;
          } else {
            that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
          }
        })
        .catch((res) => {
          this.loading.list = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    }, // getRlogs
  }, // methods
};
</script>

<style lang="scss">
#sub_domain_hg {
  width: 100%;
  height: 100%;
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
    .el-radio-button__inner,
    .el-checkbox-button__inner {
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
    margin-top: 24px;
    .el-row {
      margin: 8px 8px;
      width: calc(100% - 16px);
      display: flex;
      justify-content: flex-end;
      .el-button {
        margin-left: 6px;
      }
    }
    .el-button--medium {
      margin-left: 8px;
      margin-right: 8px;
      margin-bottom: 8px;
      width: calc(100% - 16px) !important;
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
      .cert_pop_more {
        float: right;
        border: 1px solid #000000;
        border-radius: 50%;
      }
    }
    .sub_domain_pagination {
      margin-left: 8px;
      margin-right: 8px;
      width: calc(100% - 16px) !important;
      .page {
        text-align: right;
      }
      .pageZ {
        display: flex;
        line-height: 30px;
        span {
          width: 85px;
        }
        .el-input {
          width: 100px;
        }
      }
    }
  }
}
</style>
