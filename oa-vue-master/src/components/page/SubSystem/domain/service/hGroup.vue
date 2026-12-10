
<!--
 * @Author: bacchus
 * @Date: 2022-03-11 18:21:17
 * @LastEditors: bacchus
 * @LastEditTime: 2022-04-01 15:45:25
 * @Description: 托管商分组
-->

<template>
  <div id="sub_domain_hg">
    <div class="sub_domain_header">
      <el-row>
        <el-col :span="8">
          <el-input
            v-model="temp.group_name__icontains"
            placeholder="搜索分组名"
            @keyup.enter.native="getHGroup"
            @clear="getHGroup"
            clearable
          >
            <label style="width: 64px; font-weight: 400" slot="prepend"
              >分组名</label
            >
            <el-button
              style="width: 34px"
              slot="append"
              icon="el-icon-search"
              @click="getHGroup"
            ></el-button>
          </el-input>
        </el-col>
        <el-col :span="3">
          <el-select
            v-model="temp.hoster__account__icontains"
            placeholder="关联账号"
            @change="changeSelect"
            clearable
          >
            <el-option label="godaddy" value="godaddy"></el-option>
            <el-option label="aliyun" value="aliyun"></el-option>
            <el-option label="name" value="name"></el-option>
            <el-option label="namecheap" value="namecheap"></el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-date-picker
            @change="changeSelect"
            v-model="temp.dateTime"
            type="datetimerange"
            range-separator="-"
            value-format="yyyy-MM-dd HH:mm:ss"
            :default-time="['00:00:00', '23:59:59']"
            start-placeholder="开始创建日期"
            end-placeholder="结束创建日期"
          >
          </el-date-picker>
        </el-col>
      </el-row>
    </div>
    <div class="sub_domain_list">
      <el-row style=""><!-- 按钮部分 --> </el-row>
      <el-button type="primary" plain icon="el-icon-plus" @click="addPublic({})"
        >新建分组</el-button
      >
      <el-table
        v-loading="loading.list"
        :data="list.datas"
        stripe
        border
        :header-cell-style="tableBgColor"
        size="medium"
      >
        <el-table-column
          label="排序"
          prop="display_order"
          align="center"
          width="80px"
        >
        </el-table-column>
        <el-table-column
          label="分组名"
          prop="group_name"
          align="center"
          width="160px"
        >
        </el-table-column>
        <el-table-column prop="account" label="关联账号" align="center">
        </el-table-column>
        <el-table-column
          prop="created_at"
          label="创建时间"
          align="center"
          width="160px"
        >
        </el-table-column>
        <el-table-column
          label="更新时间"
          align="center"
          width="160px"
          prop="updated_at"
        ></el-table-column>
        <el-table-column prop="memo" label="备注" align="center">
        </el-table-column>
        <el-table-column prop="" label="操作" align="center" width="150px">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="addPublic(scope.row)"
              >编辑</el-button
            >
            <el-button type="danger" size="mini" @click="deleteRow(scope.row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>
      <div class="sub_domain_pagination">
        <el-pagination
          background
          @size-change="changePaginationSize"
          @current-change="changePaginationPage"
          :page-sizes="pagination.pageSizes"
          :page-size="pagination.size"
          :current-page="pagination.page"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
        >
        </el-pagination>
      </div>
      <div class="sub_domain_pagination_placeholder"></div>
    </div>
    <!-- 新增 -->
    <template>
      <hGroup-prop
        ref="hGroup"
        :propInfo="propInfo"
        @compreEvent="upCompreEvent"
      ></hGroup-prop>
    </template>
  </div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";

// 新增编辑弹窗
import hGroupProp from "./components/hGroupProp";

// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块

const pageName = "服务商管理/托管商分组";
const pagePath = "service/hGroup";

export default {
  components: {
    hGroupProp,
  },
  name: "ServicehGroup",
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
      pageName: pageName,
      temp: {
        hoster__account__icontains: "",
        group_name__icontains: "",
        dateTime: [],
      },
      propInfo: {
        dialogFormVisible: false,
        dialogStatus: "create",
        row: {},
        hosterList: [],
      },
      hosterList: [],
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
    this.allHoster();
    this.getHGroup();
  }, // created
  methods: {
    //只能外部提交数据
    upCompreEvent(val) {
      let reqInfo = {
        pageName: this.pageName,
        urlName: val.urlName,
        own: this,
      };
      const that = this;
      subReq(reqInfo, val.tempData, val.paramsDesc, val.id)
        .then((res, apiInfo) => {
          that.$refs.hGroup.disabled = false;
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(val.tempData)}] ... `,
            res
          );
          if (res.code == 0) {
            that.$refs.hGroup.closeDialog();
            that.getHGroup();
          }
        })
        .catch((res) => {
          that.$refs.hGroup.disabled = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(
              val.tempData
            )}] ... `,
            res
          );
        });
    },
    //删除
    deleteRow(row) {
      this.$confirm("确定要删除吗?", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        let params = undefined;
        let reqInfo = {
          pageName: this.pageName,
          own: this,
          urlName: "delete_hgroup_a",
        };
        const that = this;
        let paramsDesc = {
          id: row.group_name,
        };
        subReq(reqInfo, {}, paramsDesc, row.id)
          .then((res, apiInfo) => {
            console.log(
              ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
              res
            );
            if (res.code == 0) {
              this.getHGroup();
            }
          })
          .catch((res) => {
            console.log(
              ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
              res
            );
          });
      });
    },
    //新增
    addPublic(row) {
      this.propInfo = {
        dialogFormVisible: true,
        dialogStatus: row.id ? "update" : "create",
        row: row,
        pageName: this.pageName,
        hosterList: this.hosterList,
      };
    },
    /**
     * 所有账户
     */
    allHoster() {
      console.log(` allHoster ... `);
      const params = {
        all: 1,
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: "get_hoster_list",
        own: this,
      };
      const that = this;
      subReq(reqInfo, params)
        .then((res) => {
          // console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
          let bakArr = [];
          if (res.data && Array.isArray(res.data)) {
            bakArr = res.data;
          }
          console.log(` bData ${reqInfo.urlName} ... `, bakArr);
          that.hosterList = bakArr;
        })
        .catch((res) => {
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },

    /**
     * 通用select变更触发
     */
    changeSelect() {
      this.getHGroup();
    },
    /**
     * 分页变更页数
     */
    changePaginationPage(page) {
      this.pagination.page = page;
      this.getHGroup();
    },
    /**
     * 分页变更页数据量
     */
    changePaginationSize(size) {
      this.pagination.size = size;
      this.getHGroup();
    },
    /**
     * TODO: 得到托管商分组列表
     * 2022-03-015
     */
    getHGroup() {
      let params = {
        limit: this.pagination.size,
        page: this.pagination.page,
        group_name__icontains: this.temp.group_name__icontains,
        hoster__account__icontains: this.temp.hoster__account__icontains,
      };
      if (this.temp.dateTime && this.temp.dateTime.length > 0) {
        params.created_at__gte = this.temp.dateTime[0];
        params.created_at__lte = this.temp.dateTime[1];
      }

      const reqInfo = {
        pageName: this.pageName,
        urlName: "get_hgroup_list",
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
    }, // getHGroup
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
    }
  }
}
</style>
