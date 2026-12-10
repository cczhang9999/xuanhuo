<template>
  <main class="content-main">

    <div class="card-search">
      <div class="card-search-flex">
        <div class="card-search-first">
          <div class="card-search-first-all" @click="handleSearchAllType">全部</div>
        </div>
        <div class="card-search-left" :style="styleOption">
          <div class="card-search-type" v-for="(value, name, index) in options2" :key="index">
            <div class="card-search-type-name">{{name}}</div>
            <div class="card-search-type-link">
              <div class="card-search-type-item" v-for="(item, i) in value" :key="i">
                <div :class="[currentD==i && currentI==index?'card-search-type-active':'','card-search-type-text']" @click="headleSearchTypeName(item.key, i, index)">{{item.name}}</div>
              </div>
            </div>
          </div>
        </div>
        <div class="card-search-right">
          <div class="card-search-unfold" @click="handleUnfold">{{arrowText}}<i :class="arrowIcon"></i></div>
        </div>
      </div>
    </div>

    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程编号"
        v-model="search" v-on:input="onsearch" clearable>
        <template slot="prepend">流程编号</template>
      </el-input>
        </el-col>
        <el-col :span="8">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程名称"
        v-model="value3" v-on:input="onsearch" clearable>
        <template slot="prepend">流程名称</template>
      </el-input>
        </el-col>
        <el-col :span="8">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程内容(若不选时间,默认查询三个月)"
        v-model="value4" v-on:input="onsearch" clearable>
        <template slot="prepend">流程内容</template>
      </el-input>
        </el-col>
      </el-row>
      <el-row :gutter="24" style="margin-top:10px;">
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange" @change="onsearch"
            range-separator="至" start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss" end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
        <el-col :span="8">
          <!-- <el-select class="el-col-item" size="small" placeholder="请选择申请类型" v-model="value2" @change="onsearch" filterable
            clearable>
            <el-option v-for="item in options2" :key="item.key" :label="item.name" :value="item.key">
            </el-option>
          </el-select> -->
          <!-- <el-cascader
            class="el-col-item"
            placeholder="请选择申请类型"
            v-model="value2"
            :options="options2"
            :props="{ expandTrigger: 'hover' }"
            @change="onsearch" clearable></el-cascader> -->
        </el-col>
        <el-col :span="8">
          <el-select class="el-col-item" size="small"  placeholder="请选择流程状态" v-model="value1" @change="onsearch" clearable>
            <el-option v-for="item in options1" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="executionid" label="编号" width="100">
        <template slot-scope="scope">
          <el-tooltip effect="dark" :content="scope.row.executionid" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.executionid.slice(-6)}}</el-button>
					</el-tooltip>
          <el-tooltip effect="dark" content="复制编号" placement="top">
          <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy" :data-clipboard-text="'请审批我的流程，流程编号为：' + scope.row.executionid" @click="copy"></el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column align="left" prop="processTitle" label="流程标题" width="">
      </el-table-column>
      <el-table-column align="center" prop="processDefinitionName" label="申请类型" width="150">
      </el-table-column>

      <el-table-column align="center" label="上线环境" width="100">
        <template slot-scope="scope">
          <div class="project-Cycle" v-if="scope.row.contition">
            <el-tag v-if="scope.row.contition == '压测环境'" size="small" type="info" effect="dark">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '生产灰度'" size="small" type="success">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '预发灰度'" size="small" type="primary">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '生产环境' || scope.row.contition == '生产'" size="small" type="success" effect="dark">{{scope.row.contition}}</el-tag>
            <el-tag v-else-if="scope.row.contition == '预发环境' || scope.row.contition == '预发'" size="small" type="primary" effect="dark">{{scope.row.contition}}</el-tag>
            <el-tag v-else size="small" type="info">{{scope.row.contition}}</el-tag>
          </div>
        </template>
      </el-table-column>

      <el-table-column align="center" label="项目" width="100">
        <template slot-scope="scope">
          <div class="project-Cycle" v-for="(item, index) in projectLabels(scope.row)" :key="index"><!-- change project_Cycle->keyWords 2023-03-04 -->
            <el-tag v-if="item" size="small" type="primary">{{item}}</el-tag>
          </div>
          <!-- <div class="project-Cycle" v-for="(item, index) in scope.row.project_Cycle" :key="index">
            <el-tag v-if="item" size="small" type="primary">{{item}}</el-tag>
          </div> -->
        </template>
      </el-table-column>

      <el-table-column align="center" prop="startTime" label="开始时间" width="170">
      </el-table-column>
      <el-table-column align="center" prop="currentTaskName" label="审批节点" width="150">
      </el-table-column>
      <el-table-column align="center" prop="processApplyEntity.userName" label="申请人" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.processApplyEntity.userName}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="processApplyEntity.userName" label="状态" width="100">
        <template slot-scope="scope">
          <!-- <el-tag v-if="scope.row.finished" size="small" type="info" effect="dark">已结束</el-tag> -->
          <div v-if="scope.row.finished">
            <el-tag v-if="scope.row.processApplyEntity.endType == '0'" type="info" size="small" effect="dark">人工结束</el-tag>
            <el-tag v-if="scope.row.processApplyEntity.endType == '1'" type="info" size="small" effect="dark">自动结束</el-tag>
            <el-tag v-if="scope.row.processApplyEntity.endType == '2'" type="info" size="small" effect="dark">强制结束</el-tag>
          </div>
          <el-tag v-else type="" size="small" effect="dark">审批中</el-tag>
        </template>
      </el-table-column>
      <!-- <el-table-column label="流程图" align="center" width="120" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" @click="openImg(scope.row)" size="mini" icon="el-icon-picture-outline">流程图
          </el-button>
        </template>
      </el-table-column> -->
      <el-table-column label="流程详情" align="center" width="125" fixed="right">
        <template slot-scope="scope">
          <div class="myProcess">
          <el-button type="primary" @click="openDetails(scope.row)" size="mini" icon="el-icon-info">查看详情</el-button>
          <el-button type="primary" v-if="scope.row.formkey =='appPermissionForm'" @click="handleRestartTheProcess(scope.row)" size="mini" icon="el-icon-document-copy">复制流程</el-button>
          </div>
        </template>
      </el-table-column>
      <!-- <el-table-column label="审批人" align="center" width="120" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" v-if="!scope.row.finished" @click="openDlog(scope.row)" size="mini"
            icon="el-icon-user">
            审批人
          </el-button>
        </template>
      </el-table-column> -->
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page" layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </footer>

    <!-- <el-drawer :title="drawerTitle + '：' + openDetailTitle" :visible.sync="drawer" direction="rtl" size="50%">
      <processDrawer :scope="scope" :buttons="buttons" @refresh="onterminate"></processDrawer>
    </el-drawer> -->

    <!-- <el-dialog center title="当前流转节点 / 审批人" :visible.sync="dialogVisible" width="30%">
      <table class="row-detail">
        <tbody v-for="item in undertakeData">
          <tr class="row-item">
            <td class="row-item-title">审批事项</td>
            <td class="row-item-info">{{item.content}}</td>
          </tr>
          <tr class="row-item">
            <td class="row-item-title">审批人</td>
            <td class="row-item-info">
              <div class="row-item-tag" v-for="key in item.users" :key="key">
                <el-tag type="info" size="small">{{key}}</el-tag>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </el-dialog> -->

    <!-- <el-dialog @close="closeImgDialog" center title="查看模型图" width="70%" :visible.sync="dialogTableVisible">
      <img style="width:100%" :src="alertimg" alt="" />
    </el-dialog> -->

    <!-- <el-dialog @close="visiableClose" center title="终止流程" width="30%" :visible.sync="visiableShow">
      <el-form size="small" label-position="top">
        <el-form-item label="终止原因" prop="reason">
          <el-input size="small" v-model="reason" placeholder="请输入终止流程原因" clearable></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="info" size="small" icon="el-icon-close" :disabled="disabled" @click="visiableClose">关 闭
        </el-button>
        <el-button type="primary" size="small" icon="el-icon-check" :loading="loadingBTN" @click="ok">提 交
        </el-button>
      </div>
    </el-dialog> -->
  </main>
</template>

<script>
import Clipboard from "clipboard";
import { resultAnalysis, projectLabels } from '@/utils/resultReduction'
import style from "@/styles/variables.scss";
// import processDrawer from "./processDrawer";
export default {
  // components: { processDrawer },
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },

      currentI: null,
      currentD: null,
      switch_arrow: false,
      arrowText: '展开',
      arrowIcon: 'el-icon-arrow-down',
      styleOption: {
        maxHeight: '82px',
      },

      buttons: {},
      undertakeData: [],
      tableData: [],
      total: 0,
      dialogTableVisible: false,
      dialogVisible: false,
      alertimg: "",
      modelId: "",
      user_id: "",
      drawer: false,
      drawerTitle: "",
      title: "我参与的正在运行的流程",
      options: [
        {
          value: "",
          label: "全部",
        },
        {
          value: 1,
          label: "我参与的",
        },
        {
          value: 0,
          label: "我发起的",
        },
      ],
      options1: [
        {
          value: "",
          label: "全部状态",
        },
        {
          value: 0,
          label: "审批中",
        },
        {
          value: 1,
          label: "已结束",
        },
      ],
      options2: [],
      value1: "",
      value2: "",
      value3: "",
      value4: "",
      dateValue: [],
      modeStyle: "card",
      loading: false,
      terminateVb: false,
      procInstId: "",
      page: 1,
      limit: 10,
      processTitle: "",
      openDetailTitle: "",
      search: "",
      scope: null,
      visiableShow: false,
      reason: "",
      disabled: false,
      loadingBTN: false
    };
  },

  created() {
    let id = this.$route.query.id;
    let userData = JSON.parse(sessionStorage.getItem('user'));
    this.user_id = userData.user.id;
    let buttons = {};
    userData.buttons.forEach((e) => {
      buttons[e.code] = true;
    });
    this.buttons = buttons;

    this.keyList();

    if (id) {
      this.search = id;
      this.onsearch();
    } else if (this.$route.params.cache) {

      // 复原搜索栏参数
      let cache_data = localStorage.getItem('search_data')
      cache_data = JSON.parse(cache_data)

      this.value1 = cache_data.finished
      this.value2 = cache_data.processDefinitionKey
      this.search = cache_data.processInstanceId
      this.value3 = cache_data.title
      this.value4 = cache_data.text
      cache_data.startTime ? this.dateValue[0] = cache_data.startTime : this.dateValue = []
      cache_data.endTime ? this.dateValue[1] = cache_data.endTime : this.dateValue = []
      this.page = cache_data.page
      this.limit = cache_data.size

      // 复原分类搜索激活状态
      if (this.value2) {
        this.handleUnfold();
        this.currentI = Number(localStorage.getItem('currentI'))
        this.currentD = Number(localStorage.getItem('currentD'))
      }

      this.getdata(cache_data)

    } else {
      this.getdata()
    }

  },

  methods: {
    projectLabels,
    /** 查询全部分类 */
    handleSearchAllType() {
      this.currentI = null;
      this.currentD = null;
      this.value2 = '';
      this.onsearch();
    },
    /** 展开关闭分类 */
    handleUnfold() {
      if (this.switch_arrow) {
        this.arrowText = '展开'
        this.arrowIcon = 'el-icon-arrow-down'
        this.styleOption = {maxHeight:'82px'}
        this.switch_arrow = false;
      } else {
        this.arrowText = '收起'
        this.arrowIcon = 'el-icon-arrow-up'
        this.styleOption = {height:'auto'}
        this.switch_arrow = true;
      }
    },
    /** 点击分类名称查询 */
    headleSearchTypeName(key, i, index) {
      this.currentI = index;
      this.currentD = i;

      // 缓存分类查询激活状态
      localStorage.setItem('currentI', index)
      localStorage.setItem('currentD', i)

      this.value2 = key;
      this.onsearch();
    },

    /** 条件帅选列表 */
    keyList() {
      let self = this;
      let options = [];
      self
        .$get(self.baseURL + self.site.processList + "/" + this.user_id)
        .then((res) => {
          if (res.code == 0) {
            self.options2 = res.object;
          }
        });
    },

    /** 获取我参与的已结束的流程 */
    getdata(cache) {
      let self = this;
      self.loading = true;
      let data = {}

      if (cache) {
        data = cache
      } else {
        data = {
          finished: self.value1,
          processDefinitionKey: self.value2,
          processInstanceId: self.search ? self.search.trim() : '',
          title: self.value3 ? self.value3.trim() : '',
          text: self.value4 ? self.value4.trim() : '',
          startTime: self.dateValue ? self.dateValue[0] : '',
          endTime: self.dateValue ? self.dateValue[1] : '',
          page: self.page,
          size: self.limit
        }
      }

      // 缓存查询参数
      localStorage.setItem('search_data', JSON.stringify(data))

      self.$get(self.baseURL + self.site.involved, data).then((res) => {
        if (res.code == 0) {
          res.object.content.forEach((e) => {
            e.processApplyEntity.detail = JSON.parse(e.processApplyEntity.detail)[0];
            if (e.processApplyEntity.keyWord) { // add 2023-03-04
              let kws = e.processApplyEntity.keyWord.split('、');
              e.keyWords = kws;
            }
          });
          res.object.content.forEach(item => {
            if (item.processApplyEntity.detail.forEach) {
              item.processApplyEntity.detail.forEach(elem => {
                item = resultAnalysis(elem, item)
              });
            } else { // add 2021-10-26
            }
          });
          self.total = res.object.totalElements;
          self.tableData = res.object.content;
          self.loading = false;
        }
      });
    },

    /** 查看详情 */
    openDetails(scope) {
      // this.scope = scope;
      // this.procInstId = scope.processInstanceid;
      // this.openDetailTitle = scope.processTitle;
      // this.drawerTitle = scope.processDefinitionName;
      // this.drawer = true;
      let details = { scope: scope, buttons: this.buttons, type: 'join' };
      sessionStorage.setItem('details', JSON.stringify(details))
      this.$router.push({
        name: "processDrawer",
        // params: { scope: scope, buttons: this.buttons, type: 'join' },
      });
    },

    /** 重启&复制流程 */
    handleRestartTheProcess(row) {
      if(row.processDefinitionName==='ip加白审批流程') return  this.$message.warning('ip加白审批流程暂不支持');
      let that = this;
      that.heade = row.processDefinitionName;
      that.title = row.processTitle;
      that.modelId = row.processDefinitionId;
      that.$get(that.baseURL + that.site.processFormData + "/" + row.processDefinitionId, {
        processInstanceId: row.processInstanceid
      }).then((res) => {
        if (res.code != 0) {
          that.$message.warning(res.msg);
          return;
        }
        if (!res.object.formKey) {
          that.$message.warning('不支持非定制流程表单');
          return;
        }
        // that.modeVisible = true;
        that.modelKey = res.object.modelKey;

        // 处理回溯数组对象
        let objArr = [];
        let data = JSON.parse(res.object.formValue);
        data.forEach(elem => {
          elem.forEach(item => {
            // 删除原有上传文件
            for (let key in item) {
              delete item.files;
            }
            objArr.push(item);
          })
        });
        objArr.shift(); // 删除第一个对象"status"
        that.detail = JSON.stringify(objArr);

        let params = { header: that.heade, 
                    title: that.title, 
                    modelKey: that.modelKey, 
                    modelId: that.modelId, 
                    reboot: that.reboot, 
                    detail: that.detail, 
                    formKey: res.object.formKey, 
                    type: 'join' };
        sessionStorage.setItem('params', JSON.stringify(params))
        this.$router.push({
          name: "drawer",
          // params: { header: that.heade, 
          //           title: that.title, 
          //           modelKey: that.modelKey, 
          //           modelId: that.modelId, 
          //           reboot: that.reboot, 
          //           detail: that.detail, 
          //           formKey: res.object.formKey, 
          //           type: 'join' },
        });

      })
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.getdata();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getdata();
    },

    /** 复制 */
    copy() {
      let clipboard = new Clipboard(".tag-read");
      clipboard.on("success", (e) => {
        this.$message.success("复制成功");
        clipboard.destroy();
      });

      clipboard.on("error", (e) => {
        this.$message.warning("该浏览器不支持自动复制");
        clipboard.destroy();
      });
    },

    /** 搜索 */
    onsearch() {
      this.page = 1;
      this.getdata();
    }
  },

  watch: {

  },
};
</script>

<style lang="scss" scoped>
@import "./process.scss";
</style>
