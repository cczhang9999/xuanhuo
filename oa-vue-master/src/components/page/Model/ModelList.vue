<template>
  <main>
    <div class="filter-container card-search">
      <el-button type="primary" icon="el-icon-circle-plus-outline" size="small" @click="dialogForm()">添加模型
      </el-button>
      <el-button type="primary" icon="el-icon-upload2" size="small" @click="leading()">导入模型</el-button>
      <!-- add 2021-10-25 -->
      <el-button type="primary" @click="showImportNode()" icon="el-icon-upload2" size="mini">导入节点</el-button>

      <el-input class="filter-item" style="margin-left: 10px;width: 360px;" v-model="sels.modelName" placeholder="可模糊搜索模型名称" size="small" @change="handleSearch('modelName')" clearable>
        <template slot="prepend">模型名称</template>
        <i class="el-icon-search el-input__icon" slot="suffix" @click="handleSearch('modelName')"></i>
      </el-input>

    </div>

    <el-row :gutter="20">
      <el-col :span="6" v-for="(item, index) in tableData" :key="item.id" style="padding-top:10px;padding-bottom:10px;">
        <el-card :body-style="{
            padding: '0',
          }">
          <header class="card-head">
            <div class="card-title">{{ item.name }}</div>
            <div class="card-time">{{ item.createTime }}</div>
          </header>

          <div>
            <el-image class="card-img" :src="'data:image/jpeg;base64,' + item.png" @click="openImg(item.png)">
            </el-image>
          </div>

          <div class="card-buttons">
            <el-button type="primary" @click="handleEdit(item)" icon="el-icon-edit" size="mini">编辑</el-button>
            <el-button type="primary" @click="handleEdit1(item)" icon="el-icon-s-operation" size="mini">节点
            </el-button>
            <el-button type="primary" @click="handleUpload(item)" icon="el-icon-finished" size="mini">部署
            </el-button>
            <el-button type="primary" @click="remove(item)" icon="el-icon-delete" size="mini">删除</el-button>
            <el-button type="primary" @click="exportModel(item)" icon="el-icon-download" size="mini">导出
            </el-button>
            <!-- add 2021-10-25 -->
            <el-button type="primary" @click="exportNode(item)" icon="el-icon-download" size="mini">导出节点</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

     <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="pages.sizes" :page-size="pages.size" :current-page="pages.page" layout="total, sizes, prev, pager, next, jumper"
          :total="pages.total">
        </el-pagination>
      </div>
    </footer>

    <el-dialog title="添加模型" :visible.sync="dialogFormVisible" width="30%" :close-on-click-modal="false" center
      @close="resetForm('ModelForm')">
      <el-form label-position="top" :model="ModelForm" :rules="Models" ref="ModelForm" size="small">
        <el-form-item label="模型名称" prop="name">
          <el-input v-model="ModelForm.name" placeholder="请输入模型名称" clearable></el-input>
        </el-form-item>

        <el-form-item label="模型key" prop="key">
          <el-input v-model="ModelForm.key" placeholder="请输入模型key" clearable></el-input>
        </el-form-item>

        <el-form-item label="模型类型" prop="categoryKey">
          <el-select v-model="ModelForm.modelCategoryId" placeholder="请选择模型类型" style="width:100%">
            <el-option v-for="item in typeList" :key="item.categoryKey" :label="item.categoryName" :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="模型描述">
          <el-input type="textarea" v-model="ModelForm.description" placeholder="请输入模型描述"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetForm('ModelForm')">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="addModel('ModelForm')">提 交</el-button>
      </div>
    </el-dialog>

    <el-dialog title="模型图预览" :visible.sync="dialogTableVisible" width="70%" center>
      <img style="width:100%;height:auto;" :src="alertimg" alt="" />
    </el-dialog>

    <el-dialog title="导入模型" :visible.sync="show" width="30%" center>
      <div class="align-center">
        <div class="inline-block">
          <el-upload class="upload-demo" drag ref="upload" :headers="token" :limit="1" :action="updateUrl"
            :on-success="successResave" :on-error="errorResave" :auto-upload="false">
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击选择文件</em>
            </div>
          </el-upload>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="cancel">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="submitUpload">上 传</el-button>
      </div>
    </el-dialog>
    <!-- 导入节点 2021-10-25 -->
    <el-dialog title="导入节点" :visible.sync="dialog.importNode" width="30%" center>
      <div class="align-center">
        <div class="inline-block">
          <el-upload class="upload-demo" drag ref="upload" :headers="token" :limit="1" :action="updateNodeUrl" :on-success="successResave" :on-error="errorResave" :auto-upload="false">
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击选择文件</em>
            </div>
          </el-upload>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="cancel">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="submitUpload">上 传</el-button>
      </div>
    </el-dialog>
  </main>
</template>

<script>
import { getToken } from "js/auth";

export default {
  data() {
    return {
      tableData: [],
      nodeViewData: null,
      nodeViewDrawer: false,
      dialogFormVisible: false,
      dialogTableVisible: false,
      dialogVisible: false,
      show: false,
      checkStrictly: false,
      dialog: { // 弹窗控制 2021-10-25
        importNode: false, // 导入节点 2021-10-25
      },
      sels: {
        modelName: '', // 2023-03-15
      },
      fData: {
        modelName: '', // 2023-03-15
      },
      ModelForm: {
        name: "",
        description: "",
        modelCategoryId: "",
        key: "",
      },
      Models: {
        name: [{ required: true, message: "请输入模型名称", trigger: "blur" }],
        key: [{ required: true, message: "请输入模型key", trigger: "blur" }],
        modelCategoryId: [
          { required: true, message: "请选择模型类型", trigger: "change" },
        ],
      },
      user: [],
      routesID: "",
      loading: true,
      srcList: [
        "https://fuss10.elemecdn.com/8/27/f01c15bb73e1ef3793e64e6b7bbccjpeg.jpeg",
        "https://fuss10.elemecdn.com/1/8e/aeffeb4de74e2fde4bd74fc7b4486jpeg.jpeg",
      ],
      alertimg: "",
      updateUrl: this.baseURL + this.site.importModel,
      updateNodeUrl: this.baseURL + this.site.model.importNode, // add 2021-10-25
      token: {},
      typeList: [],
      pages: { // 打包分页信息 2023-03-15
        sizes: [8, 12, 20, 28,100],
        size:12,
        page:1,
        total: 0,
      }, 
    };
  },

  created() {
    let keyValue = getToken();
    // this.token["Authorization"] = "bearer" + " " + keyValue;
    this.$set(this.token, 'Authorization', "bearer" + " " + keyValue);
    this.$set(this.token, 'Auth-Token', keyValue);
  },

  methods: {
    // 获取模型列表
    getData(params) {
      const data = {
        size: this.pages.size,
        page: this.pages.page,
      };
      let self = this;
      for (let fKey in self.fData) {
        let fVal = self.fData[fKey];
        // console.log(` in for [${fKey}]-> [${fVal}] ... `);
        if (fVal) {
          data[fKey] = fVal;
          // console.log(` in for change [${fKey}]-> [${data[fKey]}] ... `);
        }
      }
      // console.log(` getData req ... `, data, self.fData);
      // setTimeout(() => {
      self.$get(self.baseURL + self.site.modelList, data).then((res) => {
        if (res.code == 0) {
          // JSON.pase(scope.row.metaInfo).description
          res.object.content.map((e) => {
            e.metaInfo = JSON.parse(e.metaInfo);
            e.createTime = this.$moment(new Date(e.createTime)).format(
              "YYYY-MM-DD HH:mm:ss"
            );
          });
          this.tableData = res.object.content;
          this.pages.total = res.object.totalElements;
        }
        this.loading = false;
      });
      // }, 500);
    },

    // 获取模型类型列表
    getTypeList() {
      this.$get(this.baseURL + this.site.modalTypeList).then((res) => {
        if (res.code == 0) {
          this.typeList = res.object;
        }
      });
    },

    exportModel(index) {
      this.$get(this.baseURL + this.site.exportModel + '/' + index.id).then(
        (res) => {
          this.downloadCode(res, "application/xml");
        }
      );
    },
    /**
     * 导出节点
     * add 2021-10-25
     */
    exportNode(item) {
      // console.log('exportNode ... ', item);
      // return;
      this.$get(this.baseURL + this.site.model.exportNode + item.key).then((res) => {
          // console.log(' bak exportNode ... ', res);
          this.downloadCode(JSON.stringify(res), "application/json", '节点' + item.key);
      });
    }, // exportNode
    /**
     * 打开导入节点弹窗
     * add 2021-10-25
     */
    showImportNode(){
      this.dialog.importNode = true;
    }, // importNode
    downloadCode(data, type, name) {
      let filename = name ? name : "模型模板";
      let blob = new Blob([data], {
        type: type,
      });
      var eleLink = document.createElement("a");
      eleLink.download = filename;
      eleLink.style.display = "none";
      eleLink.href = window.URL.createObjectURL(blob);
      document.body.appendChild(eleLink);
      eleLink.click();
      document.body.removeChild(eleLink);
    },

    leading() {
      this.show = true;
    },

    cancel() {
      this.show = false;
      this.dialog.importNode = false;
      this.$refs.upload.clearFiles();
    },

    submitUpload() {
      this.$refs.upload.submit();
    },

    successResave(res, file, fileList) {
      console.log(res);
      if (res.code == 0) {
        this.success(res.msg);
        this.show = false;
        this.getData();
        this.$refs.upload.clearFiles();
      } else {
        this.error(res.msg);
        this.$refs.upload.clearFiles();
      }
      this.dialogFormVisible2 = false;
    },
    errorResave(res, file, fileList) {
      this.$refs.upload.clearFiles();
    },
    error(msg) {
      this.$notify({
        title: "失败",
        message: msg,
        type: "error",
        duration: 2000,
      });
    },
    success(msg) {
      this.$notify({
        title: "成功",
        message: msg,
        type: "success",
        duration: 2000,
      });
    },

    //监控权限分配，实时生效
    handleChange(value, direction, movedKeys) {
      // console.log(movedKeys)
      // this.user = movedKeys
    },
    // 新增模型
    dialogForm() {
      this.dialogFormVisible = true;
    },
    // 部署模型
    handleUpload(index) {
      this.$confirm("是否确认发布到流程?", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        this.$post(this.baseURL + this.site.modelDeploy + "/" + index.id).then(
          (res) => {
            if (res.code == 0) {
              this.$message.success("部署成功");
            } else {
              this.$message.error(res.msg);
            }
          }
        );
      });
    },
    // 删除模型
    remove(index) {
      this.$confirm("是否删除模型?", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        this.$delete(this.baseURL + this.site.modelDelete, index.id).then(
          (res) => {
            if (res.code == 0) {
              this.$message.success("删除成功");
              this.dialogFormVisible = false;
              this.tableData.splice(
                this.tableData.findIndex((e) => e.id == index.id),
                1
              );
            } else {
              this.$message.error(res.msg);
            }
          }
        );
      });
    },

    // //打开图片
    openImg(scope) {
      this.dialogTableVisible = true;
      this.alertimg = "data:image/jpeg;base64," + scope;
    },
    // 翻页
    // handleCurrentChange(val) {
    //   let self = this;
    //   let data = {
    //     page: val - 1,
    //   };
    //   this.getData(data);
    //   this.$message.success(`第${val}页`);
    // },
    // 添加模型
    addModel(formName) {
      let self = this;
      this.$refs[formName].validate((valid) => {
        if (valid) {
          self
            .$get(self.baseURL + self.site.modelCreate, this.ModelForm)
            .then((res) => {
              if (res.code == 0) {
                // this.$message.success('添加成功')
                this.dialogFormVisible = false;
                this.$refs[formName].resetFields();
                // this.getData()
                window.location.href = this.angularUrl + res.object;
              } else {
                this.$message.error(res.msg);
              }
            });
        } else {
          return false;
        }
      });
    },
    // 编辑模型
    handleEdit(scope) {
      this.dialogVisible = true;
      this.checkStrictly = true;
      //存储模型ID  分配模型提交使用
      window.location.href =
        this.angularUrl + "modeler.html?modelId=" + scope.id;
    },
    handleEdit1(scope) {
      this.$router.push({
        path: "/NodeConfiguration",
        params: { modelId: scope.key },
        query: { modelId: scope.key, name: scope.name },
      });
    },
    resetForm(formName) {
      this.dialogFormVisible = false;
      this.$refs[formName].resetFields();
    },
        // 翻页
    handleCurrentChange(val) {
      this.pages.page = val;
      // this.getData({size:this.size,page:val});
      this.getData();
    },
    handleSizeChange(val) {
      this.pages.size = val;
      this.pages.page = 1; // 页数量变更，page归1
      // this.getData({size:val,page:1});
      this.getData();
    },
    handleSearch(key) {
      // console.log(` handleSearch [${key}] ...`);
      this.fData[key] = this.sels[key];
      // console.log(` handleSearch  ...`, this.fData);
      this.pages.page = 1; // 查询内容变更，page归1
      this.getData();
    }, // handleSearch
  },
  mounted() {
    this.getData();
    this.getTypeList();
  },
};
</script>
<style lang="scss" scoped>
@import "@/styles/variables.scss";
.card-head {
  color: $white;
  text-align: center;
  background-color: $black;
  padding: 5px 0;
}
.card-title {
  font-size: 18px;
  margin-bottom: 5px;
}
.card-time {
  font-size: 12px;
}
.card-img {
  height: 240px;
}
.card-buttons {
  display: flex;
  flex-flow: row wrap;
  justify-content: space-around;
  justify-content: space-between;
  border-top: 1px solid #e6ebf5;
  padding: 10px 10px 0 10px;
  .el-button + .el-button {
    margin-left: 0;
  }
  button {
    margin-bottom: 10px;
  }
}
</style>
