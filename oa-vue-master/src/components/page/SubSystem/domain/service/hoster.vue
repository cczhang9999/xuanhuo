
<!--
 * @Author: bacchus
 * @Date: 2022-03-11 18:21:17
 * @LastEditors: bacchus
 * @LastEditTime: 2022-03-31 18:03:38
 * @Description: 托管商管理
-->

<template>
  <div id="sub_domain_ht">
    <div class="sub_domain_header">
      <el-row>
        <el-col :span="8">
          <el-input
            v-model="temp.account__icontains"
            placeholder="搜索账户名"
            @keyup.enter.native="getHoster"
            @clear="getHoster"
            clearable
          >
            <label style="width: 64px; font-weight: 400" slot="prepend"
              >账户名</label
            >
            <el-button
              style="width: 34px"
              slot="append"
              icon="el-icon-search"
              @click="getHoster"
            ></el-button>
          </el-input>
        </el-col>
        <el-col :span="3">
          <el-select
            v-model="temp.vendor"
            placeholder="筛选托管商"
            @change="changeSelect"
            clearable
          >
            <el-option value="dns.com">dns.com</el-option>
            <el-option value="aliyun">aliyun</el-option>
            <el-option value="云盾">云盾</el-option>
            <el-option value="route53">route53</el-option>
            <el-option value="自建">自建</el-option>
            <el-option value="gcp">GCP</el-option>
            <el-option value="aliyun_private">阿里私有云</el-option>
          </el-select>
        </el-col>
      </el-row>
    </div>
    <div class="sub_domain_list">
      <el-row style=""
        ><!-- 按钮部分 -->

        <el-button
          type="primary"
          size="mini"
          :loading="loading.domain"
          plain
          @click="synchronize('domain')"
          >同步域名</el-button
        >
        <el-popover
          placement="bottom"
          width="400"
          trigger="click"
          v-model="formData.visible"
        >
          <el-input
            type="textarea"
            :rows="12"
            :placeholder="'请输入要同步的域名， 换行搜索多个， 可同步不在DNS系统的域名'"
            v-model="formData.domains"
          ></el-input>
          <span style="right: 12px; position: absolute; bottom: 45px">{{
            suffix
          }}</span>
          <el-button
            style="width: 100%; margin-top: 30px"
            @click="handleSubmitSync"
            type="primary"
            size="mini"
            plain
            >同步指定域名</el-button
          >
          <el-button slot="reference" type="primary" size="mini" plain
            >同步指定域名</el-button
          >
        </el-popover>
        <el-button
          type="primary"
          size="mini"
          :loading="loading.record"
          plain
          @click="synchronize('record')"
          >同步解析</el-button
        >
        <el-button
          type="primary"
          size="mini"
          :loading="loading.hgroup"
          plain
          @click="synchronize('hgroup')"
          >同步分组</el-button
        >
        <el-button
          type="primary"
          size="mini"
          :loading="loading.dns_instance"
          plain
          @click="synchronize('dns_instance')"
          >同步账号实例</el-button
        >

        <el-button
          type="primary"
          size="mini"
          :loading="loading.NS"
          plain
          @click="handleNSClick"
          >NS检测</el-button
        >
        <el-button
          type="primary"
          :loading="loading.reset"
          size="mini"
          plain
          @click="retweetOut"
          >重置状态</el-button
        >
        <el-button
          type="primary"
          size="mini"
          :loading="loading.importDomain"
          plain
          icon="el-icon-upload2"
          @click="toImportDomain"
          >导出域名</el-button
        >
      </el-row>
      <el-button type="primary" plain icon="el-icon-plus" @click="addPublic({})"
        >新建账户</el-button
      >
      <el-table
        v-loading="loading.list"
        :data="list.datas"
        stripe
        border
        :header-cell-style="tableBgColor"
        size="medium"
        @selection-change="changeSelection"
        ><!-- 数据表部分 -->
        <el-table-column
          type="selection"
          width="55"
          align="center"
        ></el-table-column>
        <el-table-column
          label="账户"
          prop="account"
          align="center"
          width="160px"
        >
        </el-table-column>
        <el-table-column prop="vendor" label="托管商" align="center">
          <template slot-scope="scope">
            <el-tooltip
              v-if="scope.row.vendor && scope.row.vendor.length > 8"
              class="item"
              effect="dark"
              :content="scope.row.vendor"
              placement="top"
            >
              <span>{{ scope.row.vendor.slice(0, 8) + "..." }}</span>
            </el-tooltip>
            <span v-else-if="scope.row.vendor">{{ scope.row.vendor }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="url" label="URL" align="center" width="160px">
          <template slot-scope="scope">
            <el-tooltip
              v-if="scope.row.url && scope.row.url.length > 16"
              class="item"
              effect="dark"
              :content="scope.row.url"
              placement="top"
            >
              <span>{{ scope.row.url.slice(0, 16) + "..." }}</span>
            </el-tooltip>
            <span v-else-if="scope.row.url">{{ scope.row.url }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="最后同步时间"
          align="center"
          width="160px"
          prop="updated_at"
        ></el-table-column>
        <el-table-column
          prop="count"
          label="总量"
          align="center"
        ></el-table-column>
        <el-table-column
          prop="name_servers"
          label="NS特征值"
          width="100px"
          align="center"
        >
          <template slot-scope="scope">
            <el-tooltip
              v-if="scope.row.name_servers && scope.row.name_servers.length > 8"
              class="item"
              effect="dark"
              :content="scope.row.name_servers"
              placement="top"
            >
              <span>{{ scope.row.name_servers.slice(0, 8) + "..." }}</span>
            </el-tooltip>
            <span v-else-if="scope.row.name_servers">{{
              scope.row.name_servers
            }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="memo" label="备注" align="center">
          <template slot-scope="scope">
            <el-tooltip
              v-if="scope.row.memo && scope.row.memo.length > 8"
              class="item"
              effect="dark"
              :content="scope.row.memo"
              placement="top"
            >
              <span>{{ scope.row.memo.slice(0, 8) + "..." }}</span>
            </el-tooltip>
            <span v-else-if="scope.row.memo">{{ scope.row.memo }}</span>
          </template>
        </el-table-column>
        <el-table-column
          prop="status"
          label="状态"
          align="center"
          width="160px"
        >
          <template slot-scope="scope">
            <el-tooltip
              v-if="scope.row.status && scope.row.status.length > 10"
              class="item"
              effect="dark"
              :content="scope.row.status"
              placement="top"
            >
              <el-tag
                :type="
                  scope.row.status == '正在同步域名' ||
                  scope.row.status == '正在同步解析' ||
                  scope.row.status == '正在同步账单'
                    ? 'processing'
                    : scope.row.status == '同步成功'
                    ? 'success'
                    : 'warning'
                "
                >{{ scope.row.status.slice(0, 10) + "..." }}</el-tag
              >
            </el-tooltip>
            <el-tag
              :type="
                scope.row.status == '正在同步域名' ||
                scope.row.status == '正在同步解析' ||
                scope.row.status == '正在同步账单'
                  ? 'processing'
                  : scope.row.status == '同步成功'
                  ? 'success'
                  : 'warning'
              "
              v-else-if="scope.row.status"
              >{{ scope.row.status }}</el-tag
            >
            <span v-else>-</span>
          </template>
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
      <hoster-prop
        ref="hoster"
        :propInfo="propInfo"
        @compreEvent="upCompreEvent"
      ></hoster-prop>
    </template>
  </div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";

// 新增编辑弹窗
import hosterProp from "./components/hosterProp";

// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块

const pageName = "服务商管理/托管商管理";
const pagePath = "service/hoster";

export default {
  components: {
    hosterProp,
  },
  name: "ServiceHoster",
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
        vendor: "",
        account__icontains: "",
      },
      propInfo: {
        dialogFormVisible: false,
        dialogStatus: "create",
        row: {},
      },
      formData: {
        visible: false,
        domains: "",
        nameDesc: "",
        selections: [], // 表单勾选列表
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
        importDomain: false,
        reset: false,
        NS: false,
        domain: false,
        record: false,
        hgroup: false,
        dns_instance: false,
      },
      num: 0,
      suffix: "0/500",
    };
  },
  watch: {
    "formData.domains"(res) {
      this.domainsData();
    },
  },
  created() {
    this.getHoster();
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
          that.$refs.hoster.disabled = false;
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(val.tempData)}] ... `,
            res
          );

          if (res.code == 0) {
            that.$refs.hoster.closeDialog();
            that.gethoster();
          }
        })
        .catch((res) => {
          that.$refs.hoster.disabled = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(
              val.tempData
            )}] ... `,
            res
          );
        });
    },
    //统计输入的个数
    domainsData() {
      const max = 500;
      const sep = "\n";
      const areValue = this.formData.domains;
      let arr = (areValue || "").split(sep);
      arr = arr.filter((s) => {
        return s && s.trim();
      });
      let len = areValue ? arr.length : (areValue || "").split(sep);
      len = len > max ? max : len;
      const val = arr.slice(0, len).join(sep);
      const n = val ? len : 0;
      this.num = n;
      const suffix = `${n}/${max}`;
      this.suffix = suffix;
      console.log(suffix);
    },
    //导出
    toImportDomain() {
      if (this.formData.selections.length == 0) {
        this.$message.warning(`至少勾选一条数据，才可进行导出...`);
        return;
      }
      let params = {
        resource: "Domain",
        fields: "name",
        hoster_id__in: this.formData.selections.join(",") + ",", // 为了python的当前问题处理 2022-03-25
      };
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        noJSON: true,
        urlName: "file_get_export_hoster",
      };
      let paramsDesc = {
        hoster_id__in: this.formData.nameDesc.join(",") + ",",
      };
      this.loading.importDomain = true;
      subReq(reqInfo, params, paramsDesc)
        .then((res, apiInfo) => {
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
          this.loading.importDomain = false;
          let d = new Date();
          let name = this.$moment(d).format("YYYYMMDDHHmmssSSS");
          this.downloadCode(
            res,
            "text/csv,charset=UTF-8",
            "托管商导出域名_" + name + ".csv"
          );
        })
        .catch((res) => {
          this.loading.importDomain = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },
    downloadCode(data, type, name) {
      let filename = name;
      let blob = new Blob(["\ufeff" + data], {
        type: type,
      });

      var eleLink = document.createElement("a");
      eleLink.download = filename;
      eleLink.style.display = "none";
      eleLink.href = window.URL.createObjectURL(blob);
      document.body.appendChild(eleLink);
      eleLink.click();
      document.body.removeChild(eleLink);
    }, // downloadCode
    //重置状态
    retweetOut() {
      const params = {
        id_list: this.formData.selections || [],
      };
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "patch_hoster",
      };
      let paramsDesc = {
        id_list: this.formData.nameDesc || [],
      };
      this.loading.reset = true;
      subReq(reqInfo, params, paramsDesc)
        .then((res, apiInfo) => {
          this.loading.reset = false;
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
          if (res.code == 0) {
            this.getHoster();
          }
        })
        .catch((res) => {
          this.loading.reset = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },
    //NS检测
    handleNSClick() {
      const params = {
        hoster_id_list: this.formData.selections || [],
      };
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "post_dig_domains_hoster",
      };
      this.loading.NS = true;
      let paramsDesc = {
        hoster_id_list: this.formData.nameDesc || [],
      };
      subReq(reqInfo, params, paramsDesc)
        .then((res, apiInfo) => {
          this.loading.NS = false;
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
          if (res.code == 0) {
            this.getHoster();
          }
        })
        .catch((res) => {
          this.loading.NS = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },
    //同步域名
    synchronize(type) {
      const apiName = {
        domain: "post_sync_hoster_domain",
        record: "post_sync_hoster_record",
        hgroup: "post_sync_hoster_hgroup",
        dns_instance: "post_sync_hoster_dns_instance",
      };
      if (this.formData.selections.length == 0) {
        this.$message.warning(`请选择托管商`);
        return;
      }
      this.$confirm("请再次确认需要同步的域名", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        const params = {
          hoster_id_list: this.formData.selections || [],
        };
        let reqInfo = {
          pageName: this.pageName,
          own: this,
          urlName: apiName[type],
        };
        this.loading[type] = true;
        let paramsDesc = {
          hoster_id_list: this.formData.nameDesc || [],
        };

        subReq(reqInfo, params, paramsDesc)
          .then((res, apiInfo) => {
            this.loading[type] = false;
            console.log(
              ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
              res
            );
            if (res.code == 0) {
              this.getHoster();
            }
          })
          .catch((res) => {
            this.loading[type] = false;
            console.log(
              ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
              res
            );
          });
      });
    },
    //处理换行
    parseString(params) {
      if (params == "") {
        return "";
      }

      let search = params.replace(/\n/g, ",");
      let arrData = search
        .split(",")
        .map((e) => e.trim())
        .filter((e) => e != "");
      return arrData;
    },
    //同步指定域名
    handleSubmitSync() {
      if (this.num > 500) {
        that.$message.error(`同步指定域名最大只能500个`);
        return;
      }
      let params = {
        domains: this.parseString(this.formData.domains),
        hoster_id_list: this.formData.selections || [],
      };
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "post_some_hoster",
      };
      let paramsDesc = {
        domains: this.parseString(this.formData.domains),
        hoster_id_list: this.formData.nameDesc || [],
      };
      subReq(reqInfo, params, paramsDesc)
        .then((res, apiInfo) => {
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
          if (res.code == 0) {
            this.formData.visible = false;
            this.getHoster();
          }
        })
        .catch((res) => {
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },

    //删除
    deleteRow(row) {
      this.$confirm("确定是否要删除账户：" + row.account, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
        center: true,
      }).then(() => {
        let params = undefined;
        let reqInfo = {
          pageName: this.pageName,
          own: this,
          urlName: "delete_hoster_a",
        };
        let paramsDesc = {
          id: row.account,
        };
        const that = this;
        subReq(reqInfo, {}, paramsDesc, row.id)
          .then((res, apiInfo) => {
            console.log(
              ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
              res
            );
            if (res.code == 0) {
              this.getHoster();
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
      };
    },

    /**
     * 通用select变更触发
     */
    changeSelect() {
      this.getHoster();
    },
    /**
     * 分页变更页数
     */
    changePaginationPage(page) {
      this.pagination.page = page;
      this.getHoster();
    },
    /**
     * 分页变更页数据量
     */
    changePaginationSize(size) {
      this.pagination.size = size;
      this.getHoster();
    },
    /**
     * TODO: 得到托管商列表
     * 2022-03-015
     */
    getHoster() {
      const params = {
        limit: this.pagination.size,
        page: this.pagination.page,
        account__icontains: this.temp.account__icontains,
        vendor: this.temp.vendor,
      };

      const reqInfo = {
        pageName: this.pageName,
        urlName: "get_hoster_list",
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
    }, // getHoster
    // TODO: 列表中操作
    /**
     * 勾选控制
     */
    changeSelection(val) {
      // 变更选项
      console.log(` changeSelection ... `, val);
      let selIds = [];
      let nameDesc = [];
      val.forEach((e) => {
        selIds.push(e.id);
        nameDesc.push(e.account);
      });
      this.formData.selections = selIds;
      this.formData.nameDesc = nameDesc;
    }, // changeSelection
  }, // methods
};
</script>

<style lang="scss">
#sub_domain_ht {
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
