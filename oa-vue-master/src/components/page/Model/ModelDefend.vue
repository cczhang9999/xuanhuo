<template>
  <main class="content-main">
    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入模型名称" v-model="temp.modelName" @change="onSearch('modelName')" clearable>
            <template slot="prepend">模型名称</template>
          </el-input>
        </el-col>
        <el-col :span="8">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入模型类型" v-model="temp.modelCategoryName" @change="onSearch('modelCategoryName')" clearable>
            <template slot="prepend">模型类型</template>
          </el-input>
        </el-col>
      </el-row>
    </div>
    <el-table v-loading="loading" :header-cell-style="tableBgColor" :data="tableData" border stripe align="center" size="medium">
      <el-table-column align="center" prop="modelId" label="模型id" width="">
      </el-table-column>
      <el-table-column align="center" prop="modelName" label="模型名称" width="">
      </el-table-column>
      <el-table-column align="center" prop="modelCategoryName" label="模型类型" width="">
      </el-table-column>
      <el-table-column align="center" prop="display" label="工单统计" width="100">
        <template slot-scope="scope">
          <el-switch v-model="scope.row.orderStatisticalSwitch" @change="handleChangeProcess(scope.row)" active-color="#13ce66" inactive-color="#ff4949" :active-value="1" :inactive-value="0"></el-switch>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="display" label="定时结束" width="100">
        <template slot-scope="scope">
          <el-switch v-model="scope.row.timedEndSwitch" @change="handleChangeProcess(scope.row)" active-color="#13ce66" inactive-color="#ff4949" :active-value="1" :inactive-value="0"></el-switch>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="display" label="开启/关闭" width="100">
        <template slot-scope="scope">
          <el-switch v-model="scope.row.display" @change="handleChangeProcess(scope.row)"  active-color="#13ce66" inactive-color="#ff4949" :active-value="1" :inactive-value="0"></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="角色" width="120"><!-- add 2023-04-21 -->
        <template slot-scope="scope">
          <div v-if="!scope.row.roles || !scope.row.roles.length">
            -
          </div>
          <div v-else-if="scope.row.roles.length === 1">
            <el-tag size="small" type="info">{{ scope.row.roles[0] }}</el-tag>
          </div>
          <div v-else>
            <el-popover placement="right" trigger="click" >
              <div v-for="(item, rInd) in scope.row.roles" style="margin-bottom:5px" :key="rInd">
                <el-tag type="info">{{ item }}</el-tag>
              </div>
              <el-tag size="small" type="info" style="cursor: pointer" slot="reference">
                {{ scope.row.roles.length }}
              </el-tag>
            </el-popover>
          </div>
        </template>
      </el-table-column>
      <el-table-column v-if="buttons.editDeploy_btn || buttons.deleteDeploy_btn" label="操作" align="center" width="150">
        <template slot-scope="scope">
          <el-button v-if="buttons.editDeploy_btn" type="primary" size="mini" icon="el-icon-edit" @click="editForm(scope.row)">修改类型
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page" layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </footer>

    <!-- 修改类型 -->
    <el-dialog title="修改模型类型" :visible.sync="dialogFormVisible" :close-on-click-modal="false" center width="30%">
      
      <el-form size="small" label-position="top">
        <el-form-item label="模型名称" prop="name">
          <el-input v-model="editData.modelName" placeholder="请输入模型名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="模型类型" prop="code">
          <el-select v-model="editData.modelCategoryId" placeholder="请选择模型类型" style="width:100%" size="small">
            <el-option v-for="item in typeList" :key="item.id" :label="item.categoryName" :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="dialogFormVisible = false" >关 闭
        </el-button>
        <el-button  size="small" type="primary" icon="el-icon-check" @click="addMenu('ruleForm')">提 交</el-button>
      </div>
    </el-dialog>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
export default {
  data: function () {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      temp: {
        modelCategoryName: '', // 分类名称 2022-05-02
        modelName: '', // 模型名称 2022-05-02
      }, //
      sels: {
        modelCategoryName: '', // 分类名称 2022-05-02
        modelName: '', // 模型名称 2022-05-02
      }, //
      tableData: [],
      dialogFormVisible: false,
      loading: true,
      typeList: [],
      editData: { // 编辑相关对象数据 2023-03-16
        modelName: '',
        modelCategoryId: '',
        modelId: '',
        display: '',
        orderStatisticalSwitch: '',
        timedEndSwitch: '',
      }, // editData
      modelName: "",
      modelCategoryId: "",
      modelId: "",
      display: "",
      buttons: [],
      total: 0,
      page: 1,
      limit: 15
    };
  },
  computed: {},

  methods: {
    /**
     * 搜索
     * 2022-05-02
     */
    onSearch(name) {
      if (this.temp[name]) {
        this.sels[name] = this.temp[name].trim();
      } else {
        this.sels[name] = '';
      }
      this.getData();
    }, // onSearch
    // 获取流程模型列表
    getData() {
      this.loading = true;
      const params = {
        size: this.limit,
        page: this.page,
      };
      if (this.sels.modelCategoryName) {
        params['modelCategoryName'] = this.sels.modelCategoryName;
      }
      if (this.sels.modelName) {
        params['modelName'] = this.sels.modelName;
      }
      this.$get(this.baseURL + this.site.modalList, params).then((res) => {
        if (res.code == 0) {
          this.total = res.object.totalElements
          let datas = res.object.content;
          if (datas && datas.forEach) { // add 2023-04-21
            datas.forEach((e)=>{
              let rn = e.roleName;
              if (rn) {
                rn = rn.trim();
                let rns = rn.split(',');
                e.roles = rns;
              }
            });
          }
          this.tableData = datas;
          this.loading = false;
        }
      });
    }, // getData

    // 翻页
    handleCurrentChange(val) {
      this.page = val;
      this.getData();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getData();
    },

    // 获取模型类型列表
    getTypeList() {
      this.$get(this.baseURL + this.site.modalTypeList).then((res) => {
        console.log(res);
        if (res.code == 0) {
          this.typeList = res.object;
        }
      });
    },

    //编辑模型类型
    editForm(scope) {
      this.editData.modelName = scope.modelName;
      this.editData.modelCategoryId = scope.modelCategoryId;
      this.editData.modelId = scope.modelId;
      this.editData.display = scope.display;
      this.editData.orderStatisticalSwitch = scope.orderStatisticalSwitch;
      this.editData.timedEndSwitch = scope.timedEndSwitch;
      this.dialogFormVisible = true;
    },

    // 添加编辑模型类型
    addMenu(formName) {
      let self = this;
      // 编辑
      this.$post(self.baseURL + this.site.editModal, {
        modelName: this.editData.modelName,
        modelCategoryId: this.editData.modelCategoryId,
        modelId: this.editData.modelId,
        display: this.editData.display,
        orderStatisticalSwitch: this.editData.orderStatisticalSwitch,
        timedEndSwitch: this.editData.timedEndSwitch,
      }).then((res) => {
        if (res.code == 0) {
          this.$message.success("修改成功");
          this.dialogFormVisible = false;
          this.editBoolean = false;
          this.getData();
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    handleChangeProcess(data) {
      let self = this;
      let params = {
        modelName: data.modelName,
        modelCategoryId: data.modelCategoryId,
        modelId: data.modelId,
        display: data.display,
        orderStatisticalSwitch: data.orderStatisticalSwitch,
        timedEndSwitch: data.timedEndSwitch,
      };
      this.$post(self.baseURL + this.site.editModal, params).then((res) => {
        if (res.code == 0) {
          this.$message.success("修改成功");
        } else {
          this.$message.error(res.msg);
          this.getData();
        }
      });
    },

    resetForm(formName) {
      this.dialogFormVisible = false;
      this.editBoolean = false;
      this.$refs[formName].clearValidate();
    },
  },
  mounted() {
    let userData = JSON.parse(sessionStorage.getItem('user'));
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;
    this.getData();
    this.getTypeList();
  },
};
</script>
<style scoped></style>
