<template>
  <div>
    <!-- 查询条件 1 -->
    <el-row style="margin-top:32px;padding:24px;display:flex;align-items:center;justify-content:space-between;">
      <div style="width: 120px;"><b>查询起止时间：</b></div>
      <!-- 时间范围 -->
      <el-date-picker style="margin-left:24px;" type="daterange" class="select-width" range-separator="至" start-placeholder="起始日期" end-placeholder="截止日期" v-model="formInfo.rdate" size="small" align="right" :clearable="false" @change="(val)=>this.changeDateRange(val)"></el-date-picker>
      <!-- 固定时间范围 -->
      <el-radio-group style="margin-left:24px;" v-model="formInfo.dayrange" size="medium" @change="(val)=>this.changeDateRangeRadio(val)">
        <!-- <el-radio-button label="0">开发测试用</el-radio-button> -->
        <el-radio-button label="1">昨天</el-radio-button>
        <el-radio-button label="2">本周</el-radio-button>
        <el-radio-button label="3">上周</el-radio-button>
        <el-radio-button label="4">本月</el-radio-button>
        <el-radio-button label="5">上月</el-radio-button>
      </el-radio-group>
      <div style="flex: auto;"></div>
    </el-row>
    <!-- 查询条件 2 -->
    <el-row v-if="mode === 'project'" style="margin-top:32px;padding:24px;display:flex;align-items:center;justify-content:space-between;">
      <div style="width: 120px;"><b>项目选择：</b></div>
      <!-- 项目选择 -->
      <el-radio-group style="margin-left:24px;" v-model="formData.project" size="medium" @change="(val)=>this.changeProject(val)">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button v-for="(pName, pInd) in formInfo.projects" :key="pInd" :label="pName"></el-radio-button>
      </el-radio-group>
      <div style="flex: auto;"></div>
    </el-row>
    <el-row style="margin-top:32px;padding:24px;display:flex;align-items:center;justify-content:space-between;">
      <div style="width: 144px;"></div>
      <el-button type="primary" :plain="mode !== 'category'" size="medium" @click="()=>this.changeMode('category')">按分类查询</el-button>
      <div style="width:36px;"></div>
      <el-button type="primary" :plain="mode !== 'env'" size="medium" @click="()=>this.changeMode('env')">按环境查询</el-button>
      <div style="width:36px;"></div>
      <el-button type="primary" :plain="mode !== 'project'" size="medium" @click="()=>this.changeMode('project')">按项目查询</el-button>
      <div style="width:36px;"></div>
      <el-button type="success" size="medium" @click="()=>this.importDatas()">导出查询结果</el-button>
      <div style="flex: auto;"></div>
    </el-row>
    <div id="report_statistics">
      <el-row class="rs_datas">
        <!-- 分类表 -->
        <el-table key="tab1" v-if="mode === 'category'" :data="pageData.categoryDatas" :header-cell-style="tableBgColor" size="medium">
          <el-table-column prop="applicationType" label="应用分类" align="center">
            <!-- <template slot-scope="scope">
							<div class="">
								<span v-if="scope.row.applicationType=='FRONT'">前端</span>
								<span v-else-if="scope.row.applicationType=='BACK'">后端</span>
							</div>
						</template> -->
          </el-table-column>
          <!-- <el-table-column prop="total" label="操作总数" align="center">
					</el-table-column> -->
          <!-- <el-table-column prop="envPercent" label="发布数" align="center">
					</el-table-column> -->
          <el-table-column prop="deployTotal" label="发布操作数" align="center">
          </el-table-column>
          <!-- <el-table-column prop="deployPercent" label="发布占比" align="center">
					</el-table-column> -->
          <el-table-column prop="rollbackTotal" label="回滚操作数" align="center">
          </el-table-column>
          <el-table-column prop="rollbackPercent" label="回滚占比" align="center">
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <div class="">
                <a style="color: #13c2c2" @click="handleUpdetail(scope.row.applicationType)">回滚详情</a>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <!-- 环境表 -->

        <el-table key="tab2" v-else-if="mode === 'env'" :data="pageData.envDatas" :header-cell-style="tableBgColor" size="medium">
          <el-table-column prop="environment" label="环境类型" align="center">
            <template slot-scope="scope">
              <div class="">
                <span v-if="scope.row.environment==='UAT'">预发环境</span>
                <span v-else-if="scope.row.environment==='PRD'">生产环境</span>
                <span v-else-if="scope.row.environment==='UAT02'">压测环境</span>
                <span v-else-if="scope.row.environment==='PRODGAY'">生产灰度</span>
                <span v-else-if="scope.row.environment==='UATGAY'">预发灰度</span>
                <span v-else>未知:{{scope.row.environment}}</span>
              </div>
            </template>
          </el-table-column>
          <!-- <el-table-column prop="total" label="操作总数" align="center">
					</el-table-column> -->
          <!-- <el-table-column prop="envPercent" label="环境占比" align="center">
					</el-table-column> -->
          <el-table-column prop="deployTotal" label="发布操作数" align="center">
          </el-table-column>
          <!-- <el-table-column prop="deployPercent" label="发布占比" align="center">
					</el-table-column> -->
          <el-table-column prop="rollbackTotal" label="回滚操作数" align="center">
          </el-table-column>
          <el-table-column prop="rollbackPercent" label="回滚占比" align="center">
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <div class="">
                <a style="color: #13c2c2" @click="handleUpdetail(scope.row.environment)">回滚详情</a>
              </div>
            </template>
          </el-table-column>
        </el-table><!-- end 环境表 -->

        <!-- 项目表 -->
        <el-table key="tab3" v-else-if="mode === 'project'" :data="pageData.projectDatas" size="medium">
          <el-table-column prop="projectName" label="项目" align="center">
          </el-table-column>
          <!-- <el-table-column prop="total" label="操作总数" :formatter="colDefFun" align="center">
					</el-table-column> -->
          <el-table-column prop="deployTotal" label="发布操作数" align="center">
          </el-table-column>
          <el-table-column prop="uatTotal" label="预发环境" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="uatPercent" label="预发占比" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="prdTotal" label="生产环境" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="prdPercent" label="生产占比" :formatter="colDefFun" align="center">
          </el-table-column>
          <!-- <el-table-column prop="deployPercent" label="发布占比" :formatter="colDefFun" align="center">
					</el-table-column> -->
          <el-table-column prop="backTotal" label="后端总数" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="backPercent" label="后端占比" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="frontTotal" label="前端总数" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="frontPercent" label="前端占比" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="rollbackTotal" label="回滚操作数" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column prop="rollbackPercent" label="回滚占比" :formatter="colDefFun" align="center">
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template slot-scope="scope">
              <div class="">
                <a style="color: #13c2c2" @click="handleUpdetail(scope.row.projectName)">回滚详情</a>
              </div>
            </template>
          </el-table-column>
        </el-table><!-- end 项目表 -->
      </el-row>
    </div>

    <el-dialog title="详情" width="calc(100% - 480px)" style="max-height:98vh;" :visible.sync="logdetail.show">
      <el-table :data="logdetail.datas" height="66vh">
        <el-table-column prop="title" label="流程标题" align="center">
        </el-table-column>
        <el-table-column prop="pId" label="流程编号" align="center">
        </el-table-column>
        <!-- <el-table-column prop="operationType" label="操作类型" align="center">
					</el-table-column> -->
        <el-table-column prop="projectName" label="项目" align="center">
        </el-table-column>
        <el-table-column prop="environment" label="上线环境" align="center">
          <template slot-scope="scope">
            <div class="">
              <span v-if="scope.row.environment==='UAT'">预发环境</span>
              <span v-else-if="scope.row.environment==='PRD'">生产环境</span>
              <span v-else-if="scope.row.environment==='UAT02'">压测环境</span>
              <span v-else-if="scope.row.environment==='PRODGAY'">生产灰度</span>
              <span v-else-if="scope.row.environment==='UATGAY'">预发灰度</span>
              <span v-else>未知:{{scope.row.environment}}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="applicationType" label="应用分类" align="center">
          <template slot-scope="scope">
           <div class="">
              <span v-if="scope.row.applicationType==1">前端组</span>
              <span v-else-if="scope.row.applicationType==2">后端组</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="appName" label="回滚应用" align="center">
        </el-table-column>
        <el-table-column prop="rollBackTime" label="回滚时间" align="center">
        </el-table-column>
        <el-table-column prop="status" label="回滚状态" align="center">
          <template slot-scope="scope">
            <template v-if="scope.row.status + '' === '0'">
              <el-tooltip class="item" effect="dark" content="待处理" placement="top-start">
                <el-button type="primary" size="mini" :loading="true" circle></el-button>
              </el-tooltip>
            </template>
            <template v-else-if="scope.row.status + '' === '1'">
              <el-tooltip class="item" effect="dark" content="正在回滚" placement="top-start">
                <el-button type="primary" size="mini" :loading="true" circle></el-button>
              </el-tooltip>
            </template>
            <template v-else-if="scope.row.status + '' === '2'">
              <el-tooltip class="item" effect="dark" content="成功" placement="top-start">
                <el-button type="success" size="mini" icon="el-icon-check" circle></el-button>
              </el-tooltip>
            </template>
            <template v-else-if="scope.row.status + '' === '3'">
              <el-tooltip class="item" effect="dark" content="失败" placement="top-start">
                <el-button type="danger" size="mini" icon="el-icon-close" circle></el-button>
              </el-tooltip>
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="operationName" label="操作人" align="center">
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>


<script>
// import { reqReport } from '@/api/report'
import style from "@/styles/variables.scss";

export default {
  data() {
    return {
      tableBgColor: { // 表头颜色 2021-11-05
        background: style.black,
        color: style.white,
        fontWeight: 700
      },
      formData: {
        beginDate: '',
        endDate: '',
        project: '',

      },
      formInfo: {
        rdate: [], // 时间范围
        dayrange: '',
        projects: [], // 项目列表
      },
      pageData: {
        publishHistoryList: [],
        publishHistoryTotal: {},
        envDatas: [],
        projectDatas: [],
        categoryDatas: []
      },
      mode: 'env', // 当前模式：env，按环境；project，按项目
      logdetail: {
        show: false,
        id: '',
        datas: []
      }
    };
  }, // data
  created() {
  }, // created
  mounted() {
    this.initPage();
  },
  methods: {
    /**
     * 得到所有项目列表
     * add 2021-11-02
     */
    initPage() {
      const that = this;
      // reqReport.getProjects().then((res)=>{
      const url = this.baseURL + this.site.static.getProjects;
      that.$get(url).then((res) => {
        // console.log(' ... getProjects  ... ', res);
        if (res.code === 0 && res.data) {
          let bakData = res.data;
          bakData = JSON.stringify(bakData);
          bakData = bakData.replace(/".00%"/g, "0");
          that.formInfo.projects = JSON.parse(bakData);
          that.formInfo.dayrange = 4;
          that.changeDateRangeRadio('4');
        }
      });
    }, // initProjects
    /**
     * 变更日期范围
     * add 2021-10-31
     */
    changeDateRange(val) {
      // console.log(` in changeDateRange .. `, val);
      this.formData.beginDate = this.$moment(new Date(val[0])).format('YYYY-MM-DD');
      this.formData.endDate = this.$moment(new Date(val[1])).format('YYYY-MM-DD');
      // console.log(JSON.stringify(this.formData));
      this.formInfo.dayrange = '';
      this.getDatas();
    }, // changeDateRange
    /**
     * 变更日期范围单选
     * add 2021-10-31
     */
    changeDateRangeRadio(val) {
      // console.log(` in changeDateRangeRadio .. `, val);
      const day = new Date();
      let baseDay = this.$moment(day);
      let sdate = '';
      let edate = '';
      switch (val) {
        // case '0': // 默认
        // 	sdate = '2021-02-22';
        // 	edate = '2021-02-23';
        // 	break;
        case '1': // 昨天
          baseDay.add(-1, 'day');
          sdate = baseDay.format('YYYY-MM-DD');
          edate = baseDay.format('YYYY-MM-DD');
          break;
        case '2': // 本周
          edate = baseDay.format('YYYY-MM-DD');
          if (baseDay.day() === 0) {
            baseDay.add(-1, 'week');
          }
          baseDay.weekday(1);
          sdate = baseDay.format('YYYY-MM-DD');
          break;
        case '3': // 上周
          if (baseDay.day() === 0) {
            baseDay.add(-2, 'week');
          } else {
            baseDay.add(-1, 'week');
          }
          baseDay.weekday(1);
          sdate = baseDay.format('YYYY-MM-DD');
          baseDay.weekday(7);
          edate = baseDay.format('YYYY-MM-DD');
          break;
        case '4': // 本月
          edate = baseDay.format('YYYY-MM-DD');
          baseDay.date(1)
          sdate = baseDay.format('YYYY-MM-DD');
          break;
        case '5': // 上月
          baseDay.date(1);
          baseDay.add(-1, 'day');
          edate = baseDay.format('YYYY-MM-DD');
          baseDay.date(1);
          sdate = baseDay.format('YYYY-MM-DD');
          break;
      }
      this.formData.beginDate = sdate;
      this.formData.endDate = edate;
      this.formInfo.rdate = [sdate, edate];
      this.getDatas();
    }, // changeDateRangeRadio
    /**
     * 变更目标项目
     * add 2021-10-31
     */
    changeProject(val) {
      this.formData.project = val;
      if (this.mode === 'project') {
        this.getDatas();
      }
    }, // changeProject
    /**
     * 变更模式
     * add 2021-11-02
     */
    changeMode(type) {

      this.formData.project = '';
      if (this.mode !== type) {
        this.mode = type;
        this.getDatas();
      }
    }, // changeMode
    /**
     * 得到目标数据列表
     * add 2021-11-02
     */
    getDatas() {
      let params = { ...this.formData };
      const that = this;
      params.beginDate = params.beginDate + " 00:00:00"
      params.endDate = params.endDate + " 23:59:59"
      // console.log(' .. getDatas .. ', params);
      // reqReport[that.mode + 'Report'](params).then((res)=>{
      if (that.mode != "project") {
        delete params.project
      }
      const url = this.baseURL + this.site.static[that.mode + 'RollbackReport'];
      that.$get(url, params).then((res) => {
        // console.log(` ... ${that.mode}Report  ... `, res);
        if (res.code === 0 && res.object) {
          let bakData = res.object;
          bakData = JSON.parse(bakData);
          // bakData = bakData.replace(/".00%"/g, "0");
          if (bakData.code == 0 && bakData.data) {
            that.pageData[that.mode + 'Datas'] = bakData.data
          }

        }
      });
    }, // getDatas
    /**
     * 导出当前查询数据
     * add 2021-11-02
     */
    importDatas() {
      let params = { ...this.formData };
      const that = this;
      // console.log(' .. importDatas .. ', params);
      // reqReport[that.mode + 'ImportReport'](params).then((res)=>{
      let name = "环境_"
      if (that.mode === 'env') {
        name = "环境统计"
      } else if (that.mode === "project") {
        name = "项目统计"
      } else {
        name = "分类统计"
      }
      params.beginDate = params.beginDate + " 00:00:00"
      params.endDate = params.endDate + " 23:59:59"
      const url = this.baseURL + this.site.static[that.mode + 'RollbackImportReport'];
      that.$getdown(url, params).then((res) => {
        // console.log(` ... ${that.mode}ImportReport  ... `, res);
        let name1 = name + that.formData.beginDate + '-' + that.formData.endDate;
        that.downloadExcel(res, name);
      });
    }, // importDatas
    /**
     * 解析下载文件
     * add 2021-11-02
     */
    downloadExcel(res, name) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      elink.download = name + '.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    }, // downloadExcel
    /**
     * 数据基础格式化
     * add 2021-11-01
     */
    colDefFun(data, col, val, ind) {
      if (val) {
        return val;
      } else {
        return '0';
      }
    }, // colDefFun
    handleUpdetail(row) {
      let params = { ...this.formData };
      //  this.logdetail.id = row.id

      const that = this;
      params.groupBy = row
      if (this.mode == "category") {
        params.groupBy = row == '前端组' ? 1 : 2
      }
	if (params.hasOwnProperty("project")) {
        delete params.project
      }
      params.beginDate = params.beginDate + " 00:00:00"
      params.endDate = params.endDate + " 23:59:59"
      const url = this.baseURL + this.site.static.publishReportDetail;
      that.$get(url, params).then((res) => {
        // console.log(` ... ${that.mode}Report  ... `, res);

        if (res.code === 0 && res.object) {
          this.logdetail.datas = JSON.parse(res.object).data
          this.logdetail.show = true
        }
      });
    }
  }, // methods
}
</script>

<style lang="scss" scoped>
.el-button--primary {
  color: #fff;
  background-color: #409eff;
  border-color: #409eff;
}
.el-button--primary.is-plain {
  color: #409eff;
  background: #ecf5ff;
  border-color: #b3d8ff;
}
.rs_datas {
  padding: 24px;
}
</style>

