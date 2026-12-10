<template>
  <main class="content-main">
    <div class="card-search">
      <div class="card-search-flex">
        <div class="card-search-first">
          <div class="card-search-first-all" @click="handleSearchAllType">全部</div>
        </div>
        <div class="card-search-left" :style="styleOption">
          <div class="card-search-type" v-for="(value, name, index) in options2" :key="index">
            <div class="card-search-type-name">{{ name }}</div>
            <div class="card-search-type-link">
              <div class="card-search-type-item" v-for="(item, i) in value" :key="i">
                <div :class="[currentD==i && currentI==index?'card-search-type-active':'','card-search-type-text']"
                     @click="headleSearchTypeName(item.key, i, index)">{{ item.name }}
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="card-search-right">
          <div class="card-search-unfold" @click="handleUnfold">{{ arrowText }}<i :class="arrowIcon"></i></div>
        </div>
      </div>
    </div>

    <div class="filter-container card-search">
      <el-row :gutter="5">
        <el-col :span="8">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程编号"
                    v-model="search" v-on:input="onsearch" clearable>
            <template slot="prepend">编号</template>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入流程名称"
                    v-model="value3" v-on:input="onsearch" clearable>
            <template slot="prepend">流程标题</template>
          </el-input>
        </el-col>
        <el-col :span="5">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入分配人"
                    v-model="value1" v-on:input="onsearch" clearable>
            <template slot="prepend">分配人</template>
          </el-input>
        </el-col>
        <el-col :span="5">
          <el-input class="filter-item" size="small" suffix-icon="el-icon-search" placeholder="请输入处理人"
                    v-model="value4" v-on:input="onsearch" clearable>
            <template slot="prepend">操作人</template>
          </el-input>
        </el-col>
      </el-row>
      <el-row :gutter="5" style="margin-top: 8px">
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="searchTime" type="datetimerange" @change="onsearch"
                          range-separator="至" start-placeholder="分配开始时间" value-format="yyyy-MM-dd HH:mm:ss"
                          end-placeholder="分配结束时间">
          </el-date-picker>
        </el-col>
        <el-col :span="8">
          <el-button class="tag-read" size="small" type="primary" icon="el-icon-download"
                     @click="exportSearchExcel">导出查询结果
          </el-button>
        </el-col>
      </el-row>
    </div>
    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="processInstanceid" label="编号" width="100">
        <template slot-scope="scope">
          <!-- <span>{{ scope.row.processInstanceid && scope.row.processInstanceid.slice(-6) }}</span> -->
          <el-tooltip effect="dark" :content="scope.row.processInstanceid" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.processInstanceid.slice(-6)}}</el-button>
					</el-tooltip>
          <el-tooltip effect="dark" content="复制编号" placement="top">
            <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy"
                       :data-clipboard-text="scope.row.processInstanceid" @click="copy"></el-button>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column align="left" prop="processTitle" label="流程标题">
      </el-table-column>
      <el-table-column align="center" prop="processDefinitionName" label="申请类型">
      </el-table-column>
      <el-table-column align="center" prop="currentTaskName" label="审批节点">
      </el-table-column>
      <el-table-column align="center" prop="definitionKeyStatus" label="节点状态" width="150">
        <template slot-scope="scope">
          <div v-if="scope.row.definitionKeyStatus">
            <el-tag v-if="scope.row.definitionKeyStatus==0" size="small" type="danger"
                    effect="dark"> 未处理
            </el-tag>
            <el-tag v-if="scope.row.definitionKeyStatus==1" size="small" type="primary"
                    effect="dark"> 已处理
            </el-tag>
            <el-tag v-if="scope.row.definitionKeyStatus==2" size="small" type="warning"
                    effect="dark">终止
            </el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column align="center" prop="userName" label="分配人" width="150">
      </el-table-column>
      <el-table-column align="center" prop="allocateTime" label="分配时间" width="200">
      </el-table-column>
      <el-table-column align="center" prop="handlerName" label="操作人" width="150">
      </el-table-column>
      <el-table-column align="center" prop="handlerTime" label="操作时间" width="200">
      </el-table-column>
    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
                       :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
                       layout="total, sizes, prev, pager, next, jumper"
                       :total="total">
        </el-pagination>
      </div>
    </footer>
  </main>
</template>

<script>
import Clipboard from "clipboard";
import style from "@/styles/variables.scss";
import moment from 'moment';

export default {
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
      dialogDelegateUserVisible: false,
      dialogTableVisible: false,
      dialogVisible: false,
      alertimg: "",
      drawer: false,
      drawerTitle: '',
      options: [
        {
          value: '',
          label: '全部'
        },
        {
          value: 1,
          label: '我参与的'
        },
        {
          value: 0,
          label: '我发起的'
        }
      ],
      options1: [
        {
          value: '',
          label: '全部状态'
        },
        {
          value: 0,
          label: '审批中'
        },
        {
          value: 1,
          label: '已结束'
        }
      ],
      options2: [],
      optionsUse: [],
      UseIDvalue: '',

      /** 搜索字段 */
      search: '',
      searchTime: '',
      value1: '',
      value2: '',
      value3: '',
      value4: '',
      dateValue: [],
      search_data: {},
      start: "",
      end: "",
      loading: false,
      procInstId: '',
      page: 1,
      limit: 10,
      processTitle: '',
      openDetailTitle: '',

      scope: null,
      visiableShow: false,
      reason: '',
      roles: 'my',
      disabled: false,
      loadingBTN: false,
    }
  },
  computed: {},
  watch: {},
  created() {
    // let id = this.$route.query.id
    let userData = JSON.parse(sessionStorage.getItem('user'))
    this.user_id = userData.user.id
    let buttons = {}
    userData.buttons.forEach(e => {
      buttons[e.code] = true
    })
    this.buttons = buttons
    this.keyList()

    // 从详情页返回
    if (this.$route.params.cache) {

      // 复原搜索栏参数
      let cache_data = localStorage.getItem('search_data')
      cache_data = JSON.parse(cache_data)

      this.value1 = cache_data.userName
      this.value2 = cache_data.processDefinitionKey
      this.search = cache_data.processInstanceId
      this.value3 = cache_data.title
      this.value4 = cache_data.handlerName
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
    /**
     *  解析下载文件
     */
    downloadExcel(res, name) {
      const blob = new Blob([res], {type: "blob"});
      const elink = document.createElement("a");
      elink.download = name + '.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    }, // downloadExcel
    /**  导出查询结果 */
    exportSearchExcel() {
      let self = this
      if (this.searchTime.length < 1) {
        self.$message.warning('请先选择分配开始时间与结束时间');
        return
      }
      const data = {
        userName: self.value1,
        processDefinitionKey: self.value2,
        processInstanceId: self.search,
        title: self.value3,
        handlerName: self.value4,
        page: self.page,
        size: self.limit,
        start: self.searchTime ? self.searchTime[0] : '',
        end: self.searchTime ? self.searchTime[1] : '',
      }
      self
          .$getdown(self.baseURL + self.site.process.processRecordExcelExport, data)
          .then(res => {
            let d = new Date();
            let name = '分配记录-' + moment(d).format('YYYYMMDDHHmmssSSS');
            self.downloadExcel(res, name)
          }).catch((err) => {
        self.$message.warning(err);
      });
    },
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
        this.styleOption = {maxHeight: '82px'}
        this.switch_arrow = false;
      } else {
        this.arrowText = '收起'
        this.arrowIcon = 'el-icon-arrow-up'
        this.styleOption = {height: 'auto'}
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
    /** 获取申请类型列表 */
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
    /** 列表数据 */
    getdata(cache) {
      let self = this
      self.loading = true
      let data = {}

      // 是否调用缓存参数
      if (cache) {
        data = cache
      } else {
        data = {
          userName: self.value1,
          processDefinitionKey: self.value2,
          processInstanceId: self.search,
          title: self.value3,
          handlerName: self.value4,
          page: self.page,
          size: self.limit,
          start: self.searchTime ? self.searchTime[0] : '',
          end: self.searchTime ? self.searchTime[1] : '',
        }
      }

      // 缓存查询参数
      localStorage.setItem('search_data', JSON.stringify(data))

      self
          .$get(self.baseURL + self.site.process.processRecord, data)
          .then(res => {
            if (res.code == 0) {
              self.total = res.object.totalElements
              self.tableData = res.object.content
              self.loading = false
            }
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
      this.page = 1
      this.getdata()
    },
  }
}
</script>
<style lang="scss" scoped>
@import "./process.scss";
</style>