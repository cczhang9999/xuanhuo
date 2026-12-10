<template>
  <div>
    <div class="container">
      <el-divider>审批详情</el-divider>
      <el-row>
        <div class="dialogCont">
          <div class="page-container" v-for="(item, key) in Details">
            <div class="tip">
              <div>
                <!-- <span>操作时间：</span>
                <span>{{item.operateTime}}</span> -->
                <div v-for="kItem in item.detail" v-if="kItem.status">
                  <div style="text-align:center">{{ kItem.status }}</div>
                </div>

                <div
                  class="contentBox"
                  v-else
                  :class="[kItem.children ? 'icon-kejian' : '']"
                >
                  <!-- <span>{{Kitem.name}}：</span><span class="text-wrapper">{{Kitem.value}}</span> -->
                  <span>{{ kItem.name }}:</span>
                  <span
                    v-if="!kItem.children && kItem.id != 'upload'"
                    class="text-wrapper"
                    >{{
                      typeof kItem.value == "boolean"
                        ? kItem.value
                          ? "是"
                          : "否"
                        : kItem.value
                    }}</span
                  >
                  <!-- 判断是否是下载 -->
                  <!-- <a  >{{kItem.value}}</a> -->
                  <el-tooltip
                    effect="dark"
                    content="点击下载"
                    placement="right"
                    v-else-if="!kItem.children && kItem.id == 'upload'"
                  >
                    <el-link
                      class="spanLink"
                      @click="onDownloadfile(kItem.link, kItem.value)"
                      type="danger"
                      >{{ kItem.value }}</el-link
                    >
                  </el-tooltip>

                  <span v-else>
                    <div
                      v-for="oneFloorItem in kItem.children"
                      class="child-wrapper"
                    >
                      <div v-for="twoFloorItem in oneFloorItem">
                        <pre>{{ twoFloorItem.name }}:</pre>
                        <pre>{{
                          typeof twoFloorItem.value == "boolean"
                            ? twoFloorItem.value
                              ? "是"
                              : "否"
                            : twoFloorItem.value
                        }}</pre>
                      </div>
                    </div>
                  </span>
                </div>
              </div>

              <p v-if="key != 0"><span>审批人：</span>{{ item.userName }}</p>
              <p v-else><span>申请人：</span>{{ item.userName }}</p>

              <!-- <div class="stepComponent">
              <div v-for="kItem in item.detail" v-if="!kItem.status" class="text">
                <span>{{kItem.name}}:</span>
                <span v-if="!kItem.children" class="text-wrapper">{{typeof kItem.value=="boolean"?kItem.value?"是":"否":kItem.value}}</span>
                <span v-else class="text-wrapper">
                  <div v-for="oneFloorItem in kItem.children" class="child-wrapper">
                    <div v-for="twoFloorItem in oneFloorItem">
                        <span>{{twoFloorItem.name}}:</span>
                        <span>{{typeof twoFloorItem.value=="boolean"?twoFloorItem.value?"是":"否":twoFloorItem.value}}</span>
                    </div>
                  </div>
                </span>
              </div> -->
            </div>
          </div>
        </div>
      </el-row>
      <el-divider>{{ nodeName }}</el-divider>
      <div>
        <dynamic-form
          v-if="descriptors"
          ref="dynamic-form"
          v-model="data"
          :descriptors="descriptors"
        >
          <template slot="operations">
            <el-button @click="clearValidate">清除</el-button>
            <el-button type="primary" :disabled="disabled" @click="processStart"
              >提交</el-button
            >
          </template>
        </dynamic-form>
      </div>
    </div>
  </div>
</template>

<script>
// import { fromDataRendering } from '../Process/process.js'
// reapply 根据reapply字段 判断页面是否是重新申请
export default {
  data: function() {
    return {
      user_id: "",
      descriptors: null,
      data: {},
      cont: [],
      nodeName: "",
      Details: [],
      username: "",
      disabled: false,
    };
  },
  methods: {
    taskHistory(id) {
      let self = this;
      self.$get(self.baseURL + self.site.taskHistory + "/" + id).then((res) => {
        console.log(res);
        if (res.code == 0) {
          res.object.actLog.forEach((e) => {
            console.log(e);
	    if (e.detail) {
              e.detail = JSON.parse(e.detail.replace(/\n/g,'\\\\n'));
	    }
            // e.detail = e.detail
          });
          this.Details = res.object.actLog;
        }
      });
    },

    // 启动流程，填写表单
    taskForm(id, nodeName, detail) {
      // 详情内容渲染
      let details = detail;
      console.log(details);
      let self = this;
      self.$get(self.baseURL + self.site.taskForm + "/" + id).then((res) => {
        console.log(res);
        if (res.code == 0) {
          //reapply判断是否是重新申请 ,再弹框
          let descriptors = {};
          let reapplyData = {};
          let properties = [];
          let defaultValue = [];
          if (res.object.form) {
            properties = JSON.parse(res.object.form);
          }
          if (res.object.defaultValue) {
            defaultValue = res.object.defaultValue;
          }
          let flag = false; //默认不是重新申请

          this.modelId = id;
          // 记录节点名字
          this.nodeName = nodeName;
          //  构建表单类型：
          properties.forEach((e, i) => {
            // if (flag) {
            //   let eVal = details.filter(k => k.id == e.id)
            //   if (eVal.length > 0) {
            //     e.default = eVal[0].value
            //   }
            // }
            if (e.idField == "reapply") {
              // reapply必定在前面
              flag = true;
            }
            if (flag) {
              // 重新渲染，赋值
              let eVal = details.forEach((k) => {
                if (k.id == e.idField) {
                  if (k.children) {
                    let KchildArr = [];
                    k.children.forEach((j) => {
                      let JchildArr = {};
                      j.forEach((g) => {
                        JchildArr[g.id] = g.value;
                      });
                      KchildArr.push(JchildArr);
                    });
                    reapplyData[k.id] = KchildArr;
                  } else {
                    reapplyData[k.id] = k.value;
                    if (e.type == "date") {
                      reapplyData[k.id] = new Date(k.value);
                    }
                  }
                }
              });
            } else {
              // defaultValue
              defaultValue.forEach((j) => {
                if (e.idField == j.variableName) {
                  reapplyData[j.variableName] = j.variableValue;
                }
              });
            }
            let type = e.type;
            if (e.type == "long") {
              type = "number";
            }
            descriptors[e.idField] = {
              type: type,
              label: e.name,
              required: e.required,
              message: e.placeholder,
              textarea: e.textarea,
              placeholder: e.placeholder,
            };
            if (e.type == "enum" && e.multiple) {
              // 适配多选
              descriptors[e.idField].type = "array";
              descriptors[e.idField]["defaultField"] = {
                type: "enum",
                multiple: true,
                enum: e.options.map((obj) => {
                  return obj.value;
                }),
                options: e.options,
              };
            } else if (e.type == "enum" && !e.multiple) {
              descriptors[e.idField]["enum"] = e.options.map((obj) => {
                return obj.value;
              });
              descriptors[e.idField]["options"] = e.options;
            }
            if (e.type == "array") {
              descriptors[e.idField].defaultField = {
                type: "object",
                fields: {},
              };
              descriptors[e.idField].defaultField = {
                type: "object",
                fields: {},
              };
              let ArrayChildren = {};
              e.children.forEach((j) => {
                ArrayChildren[j.idField] = {
                  type: j.type,
                  label: j.name,
                  required: j.required,
                  message: j.placeholder,
                  textarea: j.textarea,
                  placeholder: j.placeholder,
                };
                if (j.type == "enum" && j.multiple) {
                  // 适配多选
                  ArrayChildren[j.idField].type = "array";
                  ArrayChildren[j.idField]["defaultField"] = {
                    type: "enum",
                    multiple: true,
                    enum: j.options.map((obj) => {
                      return obj.value;
                    }),
                    options: j.options,
                  };
                } else if (j.type == "enum" && !j.multiple) {
                  ArrayChildren[j.idField]["enum"] = j.options.map((obj) => {
                    return obj.value;
                  });
                  ArrayChildren[j.idField]["options"] = j.options;
                }
              });
              descriptors[e.idField].defaultField.fields = ArrayChildren;
            }
          });
          console.log(reapplyData);
          this.descriptors = descriptors;
          this.$set(this, "data", reapplyData);
          this.cont = properties;
        }
      });
    },

    // 提交审核
    async processStart() {
      const valid = await this.$refs["dynamic-form"].validate();
      if (valid) {
        this.disabled = true;
        let self = this;
        // 处理提交数据方便前端取出来
        let contValue = [{ status: this.nodeName }];
        for (let j in this.data) {
          //找出对应字段
          console.log(this.cont);
          let iconData = this.cont.filter((e) => e.idField == j)[0];
          let a = {
            id: iconData.idField,
            name: iconData.name,
            value: this.data[j],
          };
          // 时间戳转换
          if (iconData.type == "date") {
            a.value = this.$moment(new Date(this.data[j])).format(
              "YYYY-MM-DD HH:mm:ss"
            );
          } else if (iconData.type == "array") {
            // 嵌套表格数据组合
            a.value = "";
            a["children"] = this._isFordataFliter(
              iconData.children,
              this.data[j]
            );
          }
          contValue.push(a);
        }
        console.log(contValue);
        self
          .$post(self.baseURL + self.site.taskExecute + "/" + this.modelId, {
            params: JSON.stringify(contValue),
            uid: this.user_id,
          })
          .then((res) => {
            this.disabled = false;
            if (res.code == 0) {
              this.$refs["dynamic-form"].clearValidate();
              this.$message.success(res.msg);
              // this.$router.push({ path: "/api/processMy" })
              this.$router.push({ path: "/myTaskList" });
            } else {
              this.$message.error(res.msg);
            }
          })
          .catch((err) => {
            this.disabled = false;
          });
      }
    },

    clearValidate() {
      this.$refs["dynamic-form"].resetFields();
    },

    _isFordataFliter(ajaxContChild, fromDataChild) {
      let childrenArray = [];
      fromDataChild.forEach((e) => {
        // 构建二维数组
        let mainFromData = [];
        for (let k in e) {
          // 逻辑与上面相同
          let iconData = ajaxContChild.filter((g) => g.idField == k)[0];
          let a = { id: iconData.idField, name: iconData.name, value: e[k] };
          if (iconData.type == "date") {
            a.value = this.$moment(new Date(e[k])).format(
              "YYYY-MM-DD HH:mm:ss"
            );
          }
          mainFromData.push(a);
        }
        childrenArray.push(mainFromData);
      });
      return childrenArray;
    },

    onDownloadfile(link, name) {
      this.$getdown(this.baseURL + this.site.filedownload, {
        filePath: link,
      }).then((res) => {
        this.downloadCode(res, "application/vnd.ms-excel", name);
      });
    },

    downloadCode(data, type, name) {
      let filename = name;
      let blob = new Blob([data]);

      var eleLink = document.createElement("a");
      eleLink.download = filename;
      eleLink.style.display = "none";
      eleLink.href = window.URL.createObjectURL(blob);
      document.body.appendChild(eleLink);
      eleLink.click();
      document.body.removeChild(eleLink);
    },
  },
  watch: {
    // '$route'(to, from) {
    //   if (to.path == "/api/taskForm") {
    //     let routerParams = this.$route.query
    //     this.taskHistory(routerParams.id)
    //     this.taskForm(routerParams.id, routerParams.nodeName, routerParams.detail)
    //   } else {
    //     this.rule = []
    //   }
    // },
  },
  mounted() {
    this.user_id = JSON.parse(sessionStorage.getItem('user')).user.id;
    let routerParams = this.$route.query;
    console.log(routerParams);
    this.taskHistory(routerParams.id);
    this.taskForm(routerParams.id, routerParams.nodeName, routerParams.detail);
  },
};
</script>
<style scoped>
.text-wrapper {
  white-space: pre-wrap;
}
.page-container {
  margin-bottom: 5px;
}
.page-container .tip {
  padding: 8px 16px;
  background-color: #ecf8ff;
  border-radius: 4px;
  border-left: 5px solid #008b8b;
  margin: 20px 0;
}
.page-container p {
  font-size: 14px;
  color: #5e6d82;
  line-height: 1.5em;
}
.page-container p span:first-child {
  display: inline-block;
  width: 160px;
  text-align: right;
}
.contentBox {
  font-size: 14px;
  color: #5e6d82;
  line-height: 1.5em;
  width: 50%;
  position: relative;
  display: inline-block;
  margin-top: 5px;
}
.contentBox span:first-child {
  position: absolute;
  width: 160px;
  text-align: right;
}
.contentBox span:last-child {
  display: inline-block;
  margin-left: 161px;
  font-weight: 600;
}

.step-text {
  padding: 5px 0;
  display: inline-block;
  width: 45%;
  border-bottom: 1px dashed #ccc;
}
.icon-kejian {
  width: 100%;
  display: block;
}
.child-wrapper {
  border: 1px solid #ccc;
  padding: 2px;
  margin: 2px;
  display: inline-block;
  border-radius: 5px;
}
.child-wrapper > div {
  display: flex;
  color: #606266;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 12px;
}
.child-wrapper span:first-of-type {
  flex: 1;
  width: 80px;
  font-weight: 500;
  text-align: left;
}
.child-wrapper span:last-child {
  flex: 1;
  font-weight: 600;
  line-height: 18px;
  margin-left: 85px;
  height: 18px;
}
.child-wrapper pre:first-of-type {
  flex: 1;
  width: 80px;
  font-weight: 500;
  text-align: left;
}
.child-wrapper pre:last-child {
  flex: 1;
  font-weight: 600;
  line-height: 18px;
  margin-left: 85px;
  min-height: 18px;
}
.text > span:first-of-type {
  position: absolute;
  color: #606266;
  width: 190px;
  font-weight: 700;
  display: inline-block;
  text-align: right;
  /* margin-right: 10px; */
}
.text > span:last-child {
  margin-left: 200px;
  display: inline-block;
}
.dialogCont {
  border-bottom: 1px solid #ddd;
  margin-bottom: 10px;
}
.text-wrapper {
  white-space: pre-wrap;
}
.spanLink {
  display: inline-block;
  margin-left: 161px;
  font-weight: 600;
}
</style>
