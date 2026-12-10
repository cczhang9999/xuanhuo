<!--
 * @Author: bacchus
 * @Date: 2022-03-11 18:21:17
 * @LastEditors: bacchus
 * @LastEditTime: 2022-04-01 17:13:09
 * @Description: 请填写简介
-->


<template>
  <div id="sub_domain_iv">
    <div class="sub_domain_header">
      <el-row>
        <el-col :span="24">
          <el-alert
            title="支持拖拽与右键设置层级"
            type="warning"
            show-icon
            :closable="false"
          >
          </el-alert>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
          <el-button
            type="primary"
            size="mini"
            :disabled="true"
            plain
            :loading="loading.isp"
            @click="onPostIsp"
            >同步线路</el-button
          >
        </el-col>
      </el-row>
    </div>

    <div>
      <el-row>
        <el-col :span="24">
          <el-card class="box-card">
            <el-tree
              :data="list.data"
              :loading="loading.list"
              node-key="id"
              :props="defaultProps"
              :highlight-current="true"
              :default-expand-all="false"
              @node-contextmenu="handleContextmenu"
              @node-drop="handleDrop"
              draggable
            >
            </el-tree>
          </el-card>
        </el-col>
      </el-row>
    </div>
    <el-dialog
      :visible.sync="dialogFormVisible"
      :title="'设置分组'"
      :close-on-click-modal="false"
      width="30%"
    >
      <el-form
        ref="dataFormSites"
        :rules="rules"
        :model="addFormData"
        label-width="80px"
      >
        <el-form-item prop="parent_id" label="层级">
          <el-select
            v-model="addFormData.parent_id"
            placeholder="请选择层级"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="item in list.selectData"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" @click="closeDialog">取消</el-button>
        <el-button
          size="small"
          type="primary"
          :disabled="disabled"
          @click="commitData"
        >
          确认</el-button
        >
      </div>
    </el-dialog>
  </div>
</template>

<script>
const pageName = "服务商管理/线路管理";
const pagePath = "service/ispView";
// 子系统模块
import subReq from "./../subReqDomain"; // 通用请求模块

export default {
  name: "ServiceIspView",
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  data() {
    return {
      pageName: pageName,
      dialogFormVisible: false,
      disabled: false,
      addFormData: {
        parent_id: "",
      },
      rules: {
        parent_id: [
          {
            required: true,
            message: "请选择层级",
            trigger: ["change", "blur"],
          },
        ],
      },
      loading: {
        list: false,
        isp: false,
      },
      list: {
        data: [],
        selectData: [],
      },
      defaultProps: {
        children: "children",
        label: "name",
      },
      oldList: [],
    };
  },
  created() {
    this.getIsp();
  }, // created
  methods: {
    closeDialog() {
      this.dialogFormVisible = false;
      this.$nextTick(() => {
        this.$refs["dataFormSites"].clearValidate();
      });
    },
    // 树结构
    functionarrayToJson(treeArray) {
      var r = [];
      var tmpMap = {};

      for (var i = 0, l = treeArray.length; i < l; i++) {
        treeArray[i].key = treeArray[i].id;
        treeArray[i].title = treeArray[i].display_name;
        // 以每条数据的id作为obj的key值，数据作为value值存入到一个临时对象里面
        tmpMap[treeArray[i]["id"]] = treeArray[i];
      }
      console.log(tmpMap);
      for (i = 0, l = treeArray.length; i < l; i++) {
        var key = tmpMap[treeArray[i]["parent_id"]];

        //循环每一条数据的parent_id，假如这个临时对象有这个key值，就代表这个key对应的数据有lists，需要Push进去
        if (key) {
          if (!key["children"]) {
            key["children"] = [];
            key["children"].push(treeArray[i]);
          } else {
            key["children"].push(treeArray[i]);
          }
        } else {
          //如果没有这个Key值，那就代表没有父级,直接放在最外层
          r.push(treeArray[i]);
        }
      }
      return r;
    },
    /**
     * 获取线路
     */
    getIsp() {
      console.log(` allSuppliers ... `);
      const params = {
        all: 1,
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: "get_ispview",
        own: this,
      };
      const that = this;
      that.loading.list = true;
      subReq(reqInfo, params)
        .then((res) => {
          that.loading.list = false;
          // console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
          let bakArr = [];
          if (res.data && Array.isArray(res.data)) {
            bakArr = res.data;
          }
          that.oldList = bakArr;
          console.log(` bData ${reqInfo.urlName} ... `, bakArr);
          that.list = {
            data: this.functionarrayToJson(bakArr),
            selectData: bakArr,
          };
        })
        .catch((res) => {
          that.loading.list = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },
    commitData() {
      this.$refs["dataFormSites"].validate((valid) => {
        if (valid) {
          const params = {
            ispview_id: this.addFormData.ispview_id,
            parent_id: this.addFormData.parent_id,
          };
          let reqInfo = {
            pageName: this.pageName,
            own: this,
            urlName: "put_ispview",
          };

          const data = this.oldList.filter((it) => {
            return it.id == this.addFormData.ispview_id;
          });
          const data1 = this.oldList.filter((it) => {
            return it.id == this.addFormData.parent_id;
          });
          let paramsDesc = {
            ispview_id: data[0] ? data[0].name : "",
            parent_id: data1[0] ? data1[0].name : "",
          };
          this.disabled = true;
          subReq(reqInfo, params, paramsDesc)
            .then((res, apiInfo) => {
              this.disabled = false;
              console.log(
                ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
                res
              );
              if (res.code == 0) {
                this.getIsp();
                this.dialogFormVisible = false;
              }
            })
            .catch((res) => {
              this.disabled = false;
              console.log(
                ` >> err bak ${reqInfo.urlName} [${JSON.stringify(
                  params
                )}] ... `,
                res
              );
            });
        }
      });
    },
    //同步线路
    onPostIsp() {
      const params = {};
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "post_ispview",
      };
      this.loading.isp = true;
      subReq(reqInfo, params)
        .then((res, apiInfo) => {
          this.loading.isp = false;
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
          if (res.code == 0) {
            this.getIsp();
          }
        })
        .catch((res) => {
          this.loading.isp = false;
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },
    //右键事件处理
    handleContextmenu(info, ev) {
      this.dialogFormVisible = true;
      this.addFormData.ispview_id = ev.id;
      //this.addFormData.parent_id = ev.parent_id;
    },
    //托拽事件处理
    handleDrop(draggingNode, dropNode, dropType, ev) {
      console.log("drag start", draggingNode, dropNode, dropType, ev);
      let params = {
        ispview_id: draggingNode.data.id,
      };
      // info.dropToGap false为移动到里面  true 为外面
      if (dropType == "before") {
        params.parent_id = dropNode.data.parent_id;
      } else {
        params.parent_id = dropNode.data.id;
      }
      console.log(dropNode);
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "put_ispview",
      };
      const data = this.oldList.filter((it) => {
        return it.id == params.ispview_id;
      });
      const data1 = this.oldList.filter((it) => {
        return it.id == params.parent_id;
      });
      let paramsDesc = {
        ispview_id: data[0] ? data[0].name : "",
        parent_id: data1[0] ? data1[0].name : "",
      };
      subReq(reqInfo, params, paramsDesc)
        .then((res, apiInfo) => {
          console.log(
            ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
          if (res.code == 0) {
            this.getIsp();
          }
        })
        .catch((res) => {
          console.log(
            ` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `,
            res
          );
        });
    },
  },
};
</script>

<style lang="scss">
#sub_domain_iv {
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