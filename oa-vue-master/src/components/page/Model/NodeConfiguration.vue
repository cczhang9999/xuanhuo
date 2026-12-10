<!--  -->
<template>
  <main>
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="node-title">{{ progressName }}</div>
        <el-table v-loading="loading" :data="tableData1" stripe border :header-cell-style="tableBgColor" size="small">
          <el-table-column align="center" prop="node.id" label="id" width="">
          </el-table-column>
          <el-table-column align="center" prop="node.name" label="流程名称" width="">
          </el-table-column>
          <el-table-column label="操作" align="center" width="120">
            <template slot-scope="scope">
              <el-button icon="el-icon-edit" :type="scope.row.config ? 'text' : 'danger'"
                @click="processFormData1(scope)" size="mini">编辑表单
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-col>

      <el-col v-for="item in subtableData" :span="8">
        <div class="node-title">{{ item.title }}</div>
        <el-table v-loading="loading" :data="item.nodes" stripe border :header-cell-style="tableBgColor" size="small">
          <el-table-column align="center" prop="node.id" label="id" width="">
          </el-table-column>
          <el-table-column align="center" prop="node.name" label="子节点名称" width="">
          </el-table-column>
          <el-table-column label="操作" align="center" width="120">
            <template slot-scope="scope">
              <el-button icon="el-icon-edit" :type="scope.row.config ? 'text' : 'danger'"
                @click="processFormData1(scope)" size="mini">编辑表单
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-col>
    </el-row>

    <!-- 配置表单 -->
    <el-drawer title="动态表单属性" direction="rtl" :visible.sync="dialogTableVisible" size="50%">
      <div class="drawer-body">
        <div class="drawer-body-table">
          <el-table :data="gridData" ref="singleTable" size="mini" stripe border row-key="id" default-expand-all
            :tree-props="{ children: 'children' }" highlight-current-row :header-cell-style="tableBgColor"
            @current-change="tableRowClick">
            <el-table-column property="idField" label="变量名" width="100" align="center"></el-table-column>
            <el-table-column property="name" label="名称" width="150" align="center"></el-table-column>
            <el-table-column property="type" label="类型" align="center"></el-table-column>
            <el-table-column property="hidden" label="状态" align="center">
                <template slot-scope="scope">
                  <div>
                    {{scope.row.hidden?"隐藏":"显示"}}
                  </div>
              </template>
            </el-table-column>
            <el-table-column label="排序" align="center" width="70">
              <template slot-scope="scope">
                <el-button type="text" icon="el-icon-upload2" @click="tableUp(gridData, scope.row)"></el-button>
                <el-button type="text" icon="el-icon-download" @click="tableDown(gridData, scope.row)"></el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="177" align="center">
              <template slot="header" slot-scope="scope">
                <el-button type="text" size="mini" icon="el-icon-circle-plus-outline" @click="dialogForm()">添加
                </el-button>
              </template>
              <template slot-scope="scope">
                <el-button type="text" icon="el-icon-edit" @click="EitdFormData(scope)" size="mini">编辑
                </el-button>
                <el-button type="text" icon="el-icon-delete" @click="removeFormData(scope)" size="mini">删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <!-- <el-button
            type="primary"
            size="mini"
            icon="el-icon-upload2"
            @click="tableUp(gridData, fromRow)"
          ></el-button>
          <el-button
            type="primary"
            size="mini"
            icon="el-icon-download"
            @click="tableDown(gridData, fromRow)"
          >
          </el-button> -->
        </div>

        <div v-if="formVisible" class="drawer-body-form">
          <el-form label-width="80px" size="small">
            <el-form-item label="变量名">
              <el-input class="input-width" v-model="formLabelAlign.idField" clearable></el-input>
              <!-- <span style="color:#909399;font-size:12px" v-if="formLabelAlign.type=='array'">选择组合框，变量名只能固定为 config , config1 , config2 </span> -->
            </el-form-item>
            <el-form-item label="名称">
              <el-input class="input-width" v-model="formLabelAlign.name" clearable></el-input>
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="formLabelAlign.type" placeholder="请选择">
                <el-option value="string" label="文字输入框"></el-option>
                <el-option value="number" label="数字输入框"></el-option>
                <!-- <el-option key="string" value="textarea" label="富文本框"></el-option> -->
                <el-option key="boolean" value="boolean" label="开关键"></el-option>
                <el-option key="date" value="date" label="时间选择框"></el-option>
                <el-option key="enum" value="enum" label="下拉框"></el-option>
                <el-option key="array" value="array" label="组合框"></el-option>
                <el-option key="upload" value="upload" label="上传框"></el-option>
                <el-option key="hide" value="hide" label="隐藏框"></el-option>
                <!-- <el-option key="checkbox" value="checkbox" label="多选框"></el-option> -->
              </el-select>
            </el-form-item>

            <el-form-item v-if="formLabelAlign.type == 'string'" label="富文本">
              <el-switch class="input-width" active-text="开"
                inactive-text="关" v-model="formLabelAlign.textarea"></el-switch>
            </el-form-item>

            <el-form-item label="提示信息">
              <el-input style="width:50%" type="textarea" :rows="3" v-model="formLabelAlign.placeholder" clearable>
              </el-input>
            </el-form-item>
            <!-- <el-form-item label="默认值">
              <el-input v-model="formLabelAlign.value"></el-input>
            </el-form-item> -->
            <div class="form-table" v-if="formLabelAlign.type == 'enum'">
              <!-- 下拉框展开项 -->
              <el-row :gutter="20">
                <el-col :span="12">

                  <div class="form-table-title clearfix">
                    <div class="form-table-switch">
                      <el-switch active-text="开" inactive-text="关"
                        v-model="formLabelAlign.multiple"></el-switch>
                    </div>
                    <div class="form-table-button">
                      <el-button type="success" size="mini" icon="el-icon-circle-plus-outline"
                        @click="dialogFormEnum(formLabelAlign)">添加</el-button>
                    </div>
                  </div>

                  <el-table :data="formLabelAlign.options" stripe border ref="singleTable1" size="mini"
                    highlight-current-row :header-cell-style="tableBgColor" @current-change="tableRowClick">
                    <el-table-column property="value" label="名称" align="center"></el-table-column>
                    <el-table-column label="排序" align="center" width="70">
                      <template slot-scope="scope">
                        <el-button type="text" icon="el-icon-upload2"
                          @click="tableUp(formLabelAlign.options, scope.row)"></el-button>
                        <el-button type="text" icon="el-icon-download"
                          @click="tableDown(formLabelAlign.options, scope.row)"></el-button>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" align="center" width="119">
                      <template slot-scope="scope">
                        <el-tooltip effect="dark" content="编辑" placement="top">
                          <el-button type="primary" icon="el-icon-edit" @click="EitdFormData1(scope)" size="mini">
                          </el-button>
                        </el-tooltip>
                        <el-tooltip effect="dark" content="删除" placement="top">
                          <el-button type="danger" icon="el-icon-delete" @click="removeFormData1(scope)" size="mini"
                          >
                          </el-button>
                        </el-tooltip>
                      </template>
                    </el-table-column>
                  </el-table>
                  <!-- 下拉上下排序 -->
                  <!-- <el-button
                    type="primary"
                    size="mini"
                    icon="el-icon-upload2"
                    @click="tableUp(formLabelAlign.options, opfromRow)"
                  ></el-button>
                  <el-button
                    type="primary"
                    size="mini"
                    icon="el-icon-download"
                    @click="tableDown(formLabelAlign.options, opfromRow)"
                  ></el-button> -->
                </el-col>
                <el-col :span="12">
                  <!-- 下拉表单输入框 -->
                  <div v-if="formVisible1" class="form-table-form">
                    <el-form size="small">
                      <el-form-item label="名称">
                        <el-input class="input-width" v-model="formLabelAlign1.value"></el-input>
                      </el-form-item>
                    </el-form>
                  </div>
                </el-col>
              </el-row>

            </div>

            <div v-if="formLabelAlign.type == 'array' && !formLabelAlign.pid">
              <!-- 组合型 -->
              <el-button type="primary" size="mini" @click="dialogFormArray(formLabelAlign)" clearable>添加子项</el-button>
            </div>
            <!-- 默认值输入框 -->
            <el-form-item  v-if="formLabelAlign.type == 'string'" label="默认值">
              <el-input style="width:50%" v-if="formLabelAlign.textarea" type="textarea" :rows="3"  v-model="formLabelAlign.defaultValue" clearable>
              </el-input>
               <el-input style="width:50%" v-else  v-model="formLabelAlign.defaultValue" clearable>
              </el-input>
            </el-form-item>
            <el-form-item  v-if="formLabelAlign.type == 'number'" label="默认值">
               <el-input-number    v-model="formLabelAlign.defaultValue" >
              </el-input-number>
            </el-form-item>

            <el-form-item label="是否必填">
              <el-switch active-text="是" inactive-text="否"
                v-model="formLabelAlign.required"> </el-switch>
            </el-form-item>
            <el-form-item label="是否隐藏">
              <el-switch active-text="是" inactive-text="否"
                v-model="formLabelAlign.hidden"> </el-switch>
            </el-form-item>
          </el-form>
        </div>

     

        <div class="drawer-footer">
          <el-button size="small" icon="el-icon-close" type="info" @click="dialogTableVisible = false">关 闭
          </el-button>
          <el-button size="small" icon="el-icon-check" type="primary" @click="NodeformAdd">保 存</el-button>
        </div>

      </div>
    </el-drawer>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
export default {
  components: {},
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      loading: true,
      tableData1: [],
      subtableData: [],
      gridData: [],

      dialogTableVisible: false,
      formVisible: false,
      formVisible1: false,
      fromIndex: "",
      fromRow: "",
      opfromRow: "",
      formLabelAlign: {},
      formLabelAlign1: {},
      nodeId: "",
      modelKey: "",
      progressName: "",
    };
  },
  computed: {},
  watch: {},

  created() {
    this.modelKey = this.$route.query.modelId;
    this.progressName = this.$route.query.name;
    this.getData(this.modelKey);
  },

  methods: {

    getData(id) {
      let self = this;
      self.$get(self.baseURL + self.site.processFlow + "/" + id).then((res) => {
        if (res.code == 0) {
          this.tableData1 = res.object.main;
          this.subtableData = res.object.sub;
          this.loading = false;
        }
      });
    },

    processFormData(scope) {
      this.modelKey = scope.row.id;
      this.getData(scope.row.id);
    },

    processFormData1(scope) {
      // 抽取之前模型里面配置的数据
      let oldData = [];
      if (!scope.row.config) {
      console.log(scope.row.node.formProperties)

        scope.row.node.formProperties.forEach((e, i) => {
          let b = {
            id: i,
            name: e.name,
            idField: e.id,
            type: e.type == "textarea" ? "string" : e.type,
            multiple: false,
            required: e.required,
            textarea: e.type == "textarea" ? true : false,
            placeholder: "",
            value: "",
            options: e.formValues,
            children: [],
            hidden:e.hidden
          };
          oldData.push(b);
        });
      }
      this.nodeId = scope.row.node.id;
      let self = this;
      self
        .$get(
          self.baseURL +
          self.site.formPageList +
          "/" +
          this.modelKey +
          "/" +
          scope.row.node.id
        )
        .then((res) => {
          if (res.code == 0) {
            console.log(res)
            this.dialogTableVisible = true;
            this.formLabelAlign = {};
            this.formVisible = false;
            this.formVisible1 = false;
            if (res.object) {
              let newData = JSON.parse(res.object);
              let json = newData.concat(oldData); //两个数组对象合并
              let newJson = []; //盛放去重后数据的新数组
              for (let item1 of json) {
                //循环json数组对象的内容
                let flag = true; //建立标记，判断数据是否重复，true为不重复
                for (let item2 of newJson) {
                  //循环新数组的内容
                  if (item1.id == item2.id) {
                    //让json数组对象的内容与新数组的内容作比较，相同的话，改变标记为false
                    flag = false;
                  }
                }
                if (flag) {
                  //判断是否重复
                  newJson.push(item1); //不重复的放入新数组。  新数组的内容会继续进行上边的循环。
                }
              }
              this.gridData = newJson;
            } else {
              this.gridData = oldData;
            }
          }
        });
    },

    dialogForm() {
      let ids = 0;
      if (this.gridData.length != 0) {
        // ids = this.gridData[this.gridData.length - 1].id + 1
        // if (ids < this.gridData.length) {
        //   ids = this.gridData.length
        // }
        let max = this.gridData[0].id;
        this.gridData.forEach((item, index) => {
          if (max <= item.id) {
            max = item.id;
          }
        });
        ids = max + 1;
      }
      this.gridData.push({
        id: ids,
        name: ids,
        idField: "idField" + ids,
        type: "string",
        required: false,
        multiple: false,
        textarea: false,
        placeholder: "",
        value: "",
        options: [],
        children: [],
        hidden:false
      });
    },

    dialogFormEnum(scope) {
      let ids = 0;
      if (scope.options.length != 0) {
        let max = scope.options[0].id;
        scope.options.forEach((item, index) => {
          if (max <= item.id) {
            max = item.id;
          }
        });
        ids = max + 1;
        // ids = scope.options[scope.options.length - 1].id + 1
        if (ids < scope.options.length) {
          ids = scope.options.length;
        }
      }

      // let deparmentListArray =  this.formLabelAlign.options
      // deparmentListArray.push({ value:'asdf',label:"asdfasd" })
      this.$set(
        this.formLabelAlign.options,
        this.formLabelAlign.options.length,
        { id: ids, value: "", name: "" }
      );
      // this.formLabelAlign.options.push({ value:'asdf',label:"asdfasd" })
    },

    removeFormData(scope) {
      if (scope.row.pid || scope.row.pid == 0) {
        // 如果有父级找到父级，删除父级下的子元素
        for (let j = 0; j < this.gridData.length; j++) {
          if (scope.row.pid == this.gridData[j].id) {
            let index = this.gridData[j].children.findIndex((x) => {
              return x.id == scope.row.id;
            });
            this.gridData[j].children.splice(index, 1);
          }
        }
      } else {
        let index = this.gridData.findIndex((x) => {
          return x.id == scope.row.id;
        });
        this.gridData.splice(index, 1);
      }
      this.$refs.singleTable.clearSelection();
      this.formLabelAlign = {};
      this.formVisible = false;
    },

    removeFormData1(scope) {
      this.$refs.singleTable1.clearSelection();
      // this.formVisible = false
      this.formLabelAlign.options.splice(scope.$index, 1);
    },

    EitdFormData(scope) {
      this.formVisible = true;
      this.fromRow = scope.row;
      this.formLabelAlign = scope.row;
    },

    EitdFormData1(scope) {
      this.formVisible1 = true;
      this.opfromRow = scope.row;
      this.formLabelAlign1 = scope.row;
    },

    tableRowClick(row) {
      // this.fromRow = row
    },

    tableUp(data, fromRow) {
      let index = "";
      data.forEach((e, i) => {
        if (e.id == fromRow.id) {
          index = i;
          return;
        }
      });
      if (fromRow && index != 0) {
        this.swapItem(data, index, "up");
      }
    },

    tableDown(data, fromRow) {
      let index = "";
      data.forEach((e, i) => {
        if (e.id == fromRow.id) {
          index = i;
          return;
        }
      });
      if (fromRow && index != data.length) {
        this.swapItem(data, index, "down");
      }
    },

    swapItem(arr, fromIndex, type) {
      if (type == "up") {
        arr[fromIndex - 1] = arr.splice(fromIndex, 1, arr[fromIndex - 1])[0];
      }
      if (type == "down") {
        arr[fromIndex + 1] = arr.splice(fromIndex, 1, arr[fromIndex + 1])[0];
      }
    },

    dialogFormArray() {
      let max = 100 * this.formLabelAlign.id;
      if (this.formLabelAlign.children.length > 0) {
        let max = this.formLabelAlign.children[0].id;
        this.formLabelAlign.children.forEach((item, index) => {
          if (max <= item.id) {
            max = item.id;
          }
        });
        max = max + 1;
        this.$set(
          this.formLabelAlign.children,
          this.formLabelAlign.children.length,
          {
            id: max,
            pid: this.fromRow.id,
            name: max,
            idField: "idField" + this.gridData.length,
            type: "string",
            multiple: false,
            required: false,
            textarea: false,
            placeholder: "",
            value: "",
            options: [],
            children: [],
          }
        );
      } else {
        this.$set(
          this.formLabelAlign.children,
          this.formLabelAlign.children.length,
          {
            id: max,
            pid: this.fromRow.id,
            name: max,
            idField: "idField" + this.gridData.length,
            type: "string",
            multiple: false,
            required: false,
            textarea: false,
            placeholder: "",
            value: "",
            options: [],
            children: [],
          }
        );
      }
    },

    NodeformAdd() {
      console.log(this.gridData);
      let data = {
        nodeId: this.nodeId,
        modelKey: this.modelKey,
        configuration: JSON.stringify(this.gridData),
      };
      let self = this;
      self.$put(self.baseURL + self.site.formadd, data).then((res) => {
        if (res.code == 0) {
          this.$message.success(res.msg);
          this.dialogTableVisible = false;
          this.formLabelAlign = {};
          this.formVisible = false;
          this.formVisible1 = false;
          this.formLabelAlign = {};
          this.gridData = [];
        } else {
          this.$message.error(res.msg);
        }
      });
    },
  }
};
</script>
<style lang="scss" scoped>
@import "@/styles/variables.scss";
.node-title {
  color: $white;
  font-size: 18px;
  background-color: $black;
  margin: 0 1px;
  height: 44px;
  line-height: 44px;
  text-align: center;
}
.drawer-body {
  padding: 0 18px 18px 18px;
  &-table {
    margin-bottom: 18px;
  }
  &-form {
    margin-bottom: 18px;
    border: 1px solid #dfe6ec;
    padding: 18px 18px 0 18px;
    background-color: #eee;
  }
}
.form-table {
  background-color: #ffffff;
  border: 1px solid #dfe6ec;
  padding: 18px;
  margin-bottom: 18px;
  &-form {
    padding: 18px;
    border: 1px solid #dfe6ec;
    background-color: #eee;
  }
  &-title {
    width: 100%;
    background-color: #eee;
    margin-bottom: 5px;
    border-radius: 2px;
  }
  &-switch {
    float: left;
    width: auto;
    padding: 12px;
  }
  &-button {
    width: 119px;
    float: right;
    text-align: center;
    padding: 8px 0;
  }
}
</style>
