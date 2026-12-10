<template>
  <div class="drawer" v-loading="loading" element-loading-text="加载中" element-loading-spinner="el-icon-loading">
    <div v-if="detailId == 'environment'" class="row-detail-seal position-r">
      <img v-if="detailName == '生产灰度'" src="../../../assets/img/PRODGAY.png" />
      <img v-else-if="detailName == '预发灰度'" src="../../../assets/img/UATGAY.png" />
      <img v-else-if="detailName == '生产环境' || detailName == '生产'" src="../../../assets/img/PRO.png" />
      <img v-else-if="detailName == '预发环境' || detailName == '预发'" src="../../../assets/img/UAT.png" />
      <img v-else-if="detailName == '压测环境' || detailName == '压测'" src="../../../assets/img/UAT02.png" />
    </div>
    <table class="row-detail" v-for="(elem, index) in reviewData" :key="index">
      <tbody>
        <template v-if="kItem.status">
          <tr class="row-detail-title" v-for="(kItem, index) in elem.detail" :key="index">
            <td colspan="2">
              <el-divider content-position="left">{{ kItem.status }}</el-divider>
            </td>
          </tr>
        </template>

        <tr v-else class="row-item" :class="[kItem.children ? 'children' : '']">
          <td v-if="kItem.status">{{ kItem.status }}</td>

          <td v-if="!kItem.status" class="row-item-title">{{ kItem.name }}</td>

          <td class="row-item-info" v-if="!kItem.children && kItem.id != 'upload' && kItem.type != 'upload'">
            <div v-if="typeof kItem.value == 'boolean'">
              <el-tag v-if="kItem.value" type="success" size="small">是</el-tag>
              <el-tag v-else type="danger" size="small">否</el-tag>
              <span v-if="kItem.addi" style="margin-left: 18px;"><!-- 是否存在附加信息 2021-12-08 -->
                {{kItem.addi}}
              </span>
            </div>
            <div v-else-if="kItem.label">{{kItem.label}}</div>
            <div v-else-if="kItem.other">{{kItem.other}}</div>
            <div v-else-if="kItem.password">******</div>
            <div v-else class="row-item-html" v-html="kItem.value"></div>
          </td>

          <td class="row-item-info" v-else-if="!kItem.children && kItem.id == 'upload' || kItem.type == 'upload' || kItem.tp == 'upload'">
            <div class="single-file" v-if="!kItem.files">
              <el-tooltip effect="dark" content="点击下载" placement="right-end">
                <el-link @click="onDownloadfile(kItem.link, kItem.value)" type="success">{{ kItem.value }}
                </el-link>
              </el-tooltip>
            </div>

            <div class="multiple-files" v-else v-for="file in kItem.files">
              <el-tooltip effect="dark" content="点击下载" placement="right-end">
                <el-link @click="onDownloadfile(file.link, file.value)" type="success">{{ file.value }}
                </el-link>
              </el-tooltip>
            </div>
          </td>

          <td class="row-item-info" v-else>
            <table class="row-item-children" v-for="oneFloorItem in kItem.children">
              <tbody>
                <tr v-for="twoFloorItem in oneFloorItem">
                  <td class="row-item-children-name">{{twoFloorItem.name}}</td>
                  <td class="row-item-children-info">
                    <div v-if="typeof twoFloorItem.value == 'boolean'">
                      <el-tag v-if="twoFloorItem.value" type="success" size="mini">是</el-tag>
                      <el-tag v-else type="danger" size="mini">否</el-tag>
                      <span v-if="twoFloorItem.addi" style="margin-left: 18px;"><!-- 是否存在附加信息 2021-12-08 -->
                        {{twoFloorItem.addi}}
                      </span>
                    </div>
                    <div v-else-if="twoFloorItem.label">{{twoFloorItem.label}}</div>
                    <div v-else class="row-item-html" v-html="twoFloorItem.value"></div>
                    <!-- {{typeof twoFloorItem.value == "boolean" ? twoFloorItem.value ? "是" : "否" : twoFloorItem.value}} -->
                  </td>
                </tr>
              </tbody>
            </table>
          </td>
        </tr>

        <tr class="row-item" v-if="index != 0">
          <td class="row-item-title">审批人</td>
          <td class="row-item-info">
            <el-tag>{{ elem.userName }}</el-tag>
          </td>
        </tr>

        <tr class="row-item" v-else>
          <td class="row-item-title">申请人</td>
          <td class="row-item-info">
            <el-tag>{{ elem.userName }}</el-tag>
          </td>
        </tr>

        <tr class="row-item">
          <td class="row-item-title">操作时间</td>
          <td class="row-item-info">{{ elem.operateTime }}</td>
        </tr>

      </tbody>
    </table>

    <!-- 当前审批节点名称 -->
    <el-divider content-position="left">{{ nodeName }}</el-divider>

    <!-- 自动生成表单 -->
    <section v-if="!formKey && !modelKey">
      <dynamic-form @listenChild="_drop" v-if="descriptors" ref="dynamic-form" v-model="data" :descriptors="descriptors" @specialChange="specialChange">
        <template slot="operations">
          <el-button size="small" type="info" icon="el-icon-refresh-right" :disabled="disabled"
            @click="clearValidate">清 除
          </el-button>
          <el-button size="small" type="primary" icon="el-icon-check" :loading="disabled" :disabled="disable"
            @click="processStart">提 交</el-button>
        </template>
      </dynamic-form>
    </section>

    <!-- 定制化表单 -->
    <section v-else>
      <!-- 服务器上线——（服务器创建、初始化、网络加白云锁端口） -->
      <fwqsxForm :userId="user_id + ''" :modelId="modelId" :nodeName="nodeName" @operating="transfer"></fwqsxForm>
    </section>

  </div>
</template>

<script>
import fwqsxForm from "./Renew/fwqsxForm";
export default {
  props: {
    datas: Object,
    visible: Boolean,
  },
  components: {
    fwqsxForm
  },
  data() {
    return {
      list: null,
      nodeName: null,
      reviewData: null,
      user_id: null,
      descriptors: null,
      data: {},
      cont: [],
      nodeName: "",
      username: "",
      disabled: false,
      loading: true,
      detailId: null,
      detailName: null,
      cycleId: null,
      cycleName: null,
      files: [],
      disable: false,
      /** 定制化表单 */
      formKey: null,
      modelKey: null,
    };
  },

  watch: {
    datas(value) {
      this.list = value;
      this.getData(this.list.id);
      this.taskForm(
        this.list.id,
        this.list.name,
        this.list.processApply.detail
      );
    },
  },

  created() {
    this.getData(this.datas.id);
    this.user_id = JSON.parse(sessionStorage.getItem('user')).user.id;
    this.taskForm(
      this.datas.id,
      this.datas.name,
      this.datas.processApply.detail
    );
  },

  methods: {
    getData(id) {
      let that = this;
      that.loading = true;
      that.$get(that.baseURL + that.site.taskHistory + "/" + id).then((res) => {
        if (res.code == 0) {
          res.object.actLog.forEach((e) => {
            if (e.detail) {
              e.detail = JSON.parse(e.detail.replace(/\n/g,'\\\\n'));
              if (e.detail.forEach) { // 容错 add 2021-10-26
                e.detail.forEach(item => {
                  if (item.id == 'environment') {
                    this.detailId = item.id;
                    this.detailName = item.value;
                  }
                  if (item.id == 'projectCycle') {
                    this.cycleId = item.id;
                    this.cycleName = item.value;
                  }
                  if (item.value instanceof Array) {
                    if (item.value[0] && typeof(item.value[0]) === 'object') {
                      // 该种条件不处理 2021-11-20
                    } else {
                      item.value = item.value.join(",");
                    }
                  }
                })
              } else { // add 2021-10-26
              }
            }
          });
          this.reviewData = res.object.actLog;
          that.loading = false;
        }
      });
    },

    /** 启动流程，填写表单 */
    taskForm(id, nodeName, detail) {
      let details = detail;
      let self = this;
      self.$get(self.baseURL + self.site.taskForm + "/" + id).then((res) => {
        if (res.code == 0) {

          /** 显示定制化表单条件 */
          this.formKey = res.object.formKey;
          this.modelKey = res.object.modelKey;

          /** reapply判断是否是重新申请 ,再弹框 */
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
          /** 默认不是重新申请 */
          let flag = false;
          this.modelId = id;
          /** 记录节点名字 */
          this.nodeName = nodeName;
          /** 构建表单类型 */
          properties.forEach((e, i) => {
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
          this.descriptors = descriptors;
          this.$set(this, "data", reapplyData);
          this.cont = properties;
        }
      });
    },

    /** 接收上传得文件 */
    _drop(obj) {
      if (obj.code == 0) {
        this.disable = false;
        this.$message.success("上传成功");
        this.files = obj.object;
      } else {
        this.disable = true;
        this.$message.error(obj.msg);
      }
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
          let iconData = this.cont.filter((e) => e.idField == j)[0];
          let a = {
            id: iconData.idField,
            name: iconData.name,
            value: this.data[j],
          };
          // 时间戳转换
          if (iconData.type == "date") {
            if (a.value) {
              a.value = this.$moment(new Date(this.data[j])).format(
                "YYYY-MM-DD HH:mm:ss"
              );
            }
          } else if (iconData.type == "array") {
            // 嵌套表格数据组合
            a.value = "";
            a["children"] = this._isFordataFliter(
              iconData.children,
              this.data[j]
            );
          } else if (iconData.type == "upload") {
            // 嵌套表格数据组合
            a.files = [];
            a.type = 'upload';
            if (this.files.length != 0) {
              this.files.forEach(item => {
                a.files.push({ value: item.fileName, link: item.filePath })
              });
            }
          }
          contValue.push(a);
        }

        self
          .$post(self.baseURL + self.site.taskExecute + "/" + self.modelId, {
            params: JSON.stringify(contValue),
            uid: self.user_id,
          })
          .then((res) => {
            if (res.code == 0) {
              self.$refs["dynamic-form"].clearValidate();
              self.$emit("refresh");
              self.$parent.closeDrawer();
              self.$message.success(res.msg);
              self.disabled = false;
            } else {
              self.$message.error(res.msg);
            }
          })
          .catch((err) => {
            self.disabled = false;
          });
      }
    },

    transfer() {
      this.$emit("refresh");
      this.$parent.closeDrawer();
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
    /**
     * 特殊的改变控制，实际处理部分
     * 2022-06-26
     */
    specialChange(key, val) {
      console.log(` review specialChange ... `, key, val);
    }, // specialChange
  },
};
</script>

<style lang="scss" scoped>

</style>
