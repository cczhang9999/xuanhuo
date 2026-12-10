<!--  -->
<template>
  <main class="content-main">
    <el-tabs v-model="activeNames" class="demo-tabs">
      <el-tab-pane label="旧版" :name="'a'">
    <el-tabs v-model="activeName" type="border-card">
    <el-tab-pane name="chart">
    <span slot="label"><i class="el-icon-s-data"></i> 域名下线明细图表</span>

    <div class="filter-container card-search">
      <el-row :gutter="24">
        <el-col :span="8">
          <el-select v-model="domain_project_seclect" filterable multiple size="small" class="el-col-item" placeholder="按项目查询（多选）" @change="handeleSearchProject">
            <el-option
              v-for="item in domain_project"
              :key="item.id"
              :label="item.name"
              :value="item.name">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-select v-model="domain_tagGroup_seclect" filterable multiple size="small" class="el-col-item" placeholder="标签分组查询（多选）" @change="handeleSearchTagGroup">
            <el-option
              v-for="item in domain_tagGroup"
              :key="item.id"
              :label="item.name"
              :value="item.name">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="chart_date" type="daterange" @change="onChangeChartDate" range-separator="至"
            start-placeholder="开始日期" value-format="yyyy-MM-dd" end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
      </el-row>

      <el-row :gutter="24" style="margin-top:10px;">
        <el-col :span="4">
          <el-select v-model="domain_project_item" filterable size="small" class="el-col-item" placeholder="选择项目（单选）" @change="handeleSearchProjectItem">
            <el-option
              v-for="item in domain_project"
              :key="item.id"
              :label="item.name"
              :value="item.id">
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="domain_tag_seclect" filterable multiple collapse-tags size="small" class="el-col-item" placeholder="对应项目下的标签（多选）" @change="handeleSearchTag">
            <el-option
              v-for="item in domain_tag"
              :key="item.id"
              :label="item.name"
              :value="item.name">
            </el-option>
          </el-select>
        </el-col>
      </el-row>
    </div>


      <el-card v-if="chartData.columns.length > 0 && chartData.rows.length > 0">
        <ve-histogram :data="chartData" :settings="chartSettings"></ve-histogram>
      </el-card>

    </el-tab-pane>

    <el-tab-pane name="list">
    <span slot="label"><i class="el-icon-s-order"></i> 域名下线明细列表</span>
    <div class="filter-container card-search">
      <el-row :gutter="24">

        <el-col :span="8">
          <el-input v-model="form.domain" placeholder="请输入域名" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="getData">
            <template slot="prepend">域名</template>
          </el-input>
        </el-col>

        <el-col :span="8">
          <el-input v-model="form.tagGroup" placeholder="请输入域名标签分组" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="getData">
            <template slot="prepend">标签分组</template>
          </el-input>
        </el-col>

        <el-col :span="8">
          <el-input v-model="form.tag" placeholder="请输入域名标签" size="small" suffix-icon="el-icon-search"
            class="filter-item" clearable v-on:input="getData">
            <template slot="prepend">域名标签</template>
          </el-input>
        </el-col>
      </el-row>

      <el-row :gutter="24" style="margin-top:10px;">
        <el-col :span="8">
          <el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange" @change="onChangeDate" range-separator="至"
            start-placeholder="开始日期" value-format="yyyy-MM-dd HH:mm:ss" end-placeholder="结束日期">
          </el-date-picker>
        </el-col>
        <el-col :span="8">
            <el-button  size="small" type="primary" icon="el-icon-download" :loading="dowLoading" @click="handleDownloadExcel">导 出</el-button>
        </el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">

      <el-table-column prop="domain" label="域名" align="center"></el-table-column>

      <el-table-column prop="domainType" label="域名类型" align="center" width="100"></el-table-column>

      <el-table-column prop="project" label="关联项目" align="center">
          <template slot-scope="scope">
              <el-tag size="small" type="info" style="margin: 0 0 5px 5px;" v-for="(item, index) in scope.row.project.split(',')" :key="index">{{item}}</el-tag>
          </template>
      </el-table-column>

      <el-table-column prop="tagGroup" label="关联标签分组" align="center">
          <template slot-scope="scope">
              <el-tag size="small" type="info" style="margin: 0 0 5px 5px;" v-for="(item, index) in scope.row.tagGroup.split(',')" :key="index">{{item}}</el-tag>
          </template>
      </el-table-column>

      <el-table-column prop="tag" label="标签名称" align="center">
        <template slot-scope="scope">
          <el-tag size="small" type="primary" style="margin: 0 0 5px 5px;" v-for="(item, index) in scope.row.tag.split(',')" :key="index">{{item}}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="userName" label="申请人" align="center" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="info">{{scope.row.userName}}</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="offlineTime" label="申请时间" align="center" width="100"></el-table-column>

      <el-table-column prop="processInstanceId" label="流程编号" align="center" width="80">
        <template scope="scope">
          <el-tooltip effect="dark" content="查看流程" placement="top">
            <el-link type="success" @click="jump(scope, tableData)">{{
              scope.row.processInstanceId.slice(-6)
            }}</el-link>
          </el-tooltip>
        </template>
      </el-table-column>

      <el-table-column label="状态" prop="status" align="center" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status == 0" type="success" size="small" effect="dark">完成</el-tag>
          <el-tag v-if="scope.row.status == 1" type="primary" size="small" effect="dark">审批中</el-tag>
          <el-tag v-if="scope.row.status == 2" type="warning" size="small" effect="dark">终止</el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="remark" label="下线原因" align="center"></el-table-column>

    </el-table>

    <footer class="footer clearfix">
      <div class="pagination">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10,15,20,25]" :page-size="10" layout="total, sizes, prev, pager, next, jumper" :total=total>
        </el-pagination>
      </div>
    </footer>
    </el-tab-pane>

    </el-tabs>

  </el-tab-pane>

  <el-tab-pane label="新版" :name="'b'">
        <iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/domainOffineDetail"></iframe>
        <iframe v-else class="iframe" :src="urlSrc"></iframe>
      </el-tab-pane>
</el-tabs>
  </main>
</template>

<script>
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
  data() {
    this.chartSettings = {
      area: true
    }
    return {
      urlSrc: `https://flow-control.${getHost()}.com/#/oa/domainOffineDetail`,
      activeNames: 'b',
      NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
      activeName: 'list',

      domain_project: [],
      domain_project_item: '',
      domain_project_seclect: [],

      domain_tagGroup: [],
      domain_tagGroup_seclect: [],

      domain_tag: [],
      domain_tag_seclect: [],

      chart_date: [],

      chartData: {
        columns: [],
        rows: [],
      },
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      form: {
        tagGroup: '',
        domain: '',
        tag: '',
        startTime: '',
        endTime: '',
        page: 1,
        size: 10
      },
      dowLoading: false,
      loading: true,
      tableData: [],
      total: 0,
      dateValue: []
    };
  },

  watch: {

  },

  created() {
    this.getData();
    this.getDomainProjects();
    this.getDomaintagGroups();
    
    // this.getDomainOffMonthdayPoject();
  },

  methods: {

    // 项目列表
    getDomainProjects() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/projects/?all=1&order_by=name'
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.domain_project = res_obj.data;
      });
    },

    // 标签组列表
    getDomaintagGroups() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/tag_groups/?all=1'
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.domain_tagGroup = res_obj.data;
      });
    },

    // 对应项目下标签列表
    getDomaintagTag(id) {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/tags/?all=1&project_id=' + id
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.domain_tag = res_obj.data;
      });
    },

    // 查询项目
    handeleSearchProject(value) {
      this.domain_tagGroup_seclect = [];
      this.domain_project_item = '';
      this.domain_tag_seclect = [];

      if (value.length <= 0) return;
      let data = value.join(',')
      this.getDomainOffMonthdayPoject(data)
    },

    // 查询项目组
    handeleSearchTagGroup(value) {
      this.domain_project_seclect = [];
      this.domain_project_item = '';
      this.domain_tag_seclect = [];

      if (value.length <= 0) return;
      let data = value.join(',')
      this.getDomainOffMonthdayTagGroup(data)
    },

    // 查询项目（单选）
    handeleSearchProjectItem(value) {
      this.domain_project_seclect = [];
      this.domain_tagGroup_seclect = [];
      this.domain_tag_seclect = [];

      this.getDomaintagTag(value);
    },

    // 查询对应项目下的标签
    handeleSearchTag(value) {
      this.domain_project_seclect = [];
      this.domain_tagGroup_seclect = [];

      if (value.length <= 0) return;
      let data = value.join(',')
      this.getDomainOffMonthdayTag(data)
    },

    // 查询时间
    onChangeChartDate(date) {
      if (this.domain_project_seclect.length != 0) {
        this.getDomainOffMonthdayPoject(this.domain_project_seclect.join(','))
      }

      if (this.domain_tagGroup_seclect.length != 0) {
        this.getDomainOffMonthdayTagGroup(this.domain_tagGroup_seclect.join(','))
      }

      if (this.domain_tag_seclect.length != 0) {
        this.getDomainOffMonthdayTag(this.domain_tag_seclect.join(','))
      }
    },

    getDomainOffMonthdayPoject(project) {
      let self = this;
      self.$get(self.baseURL + self.site.domainOffMonthday_P, {
        projects: project,
        startTime: self.chart_date ? self.chart_date[0] : '',
        endTime: self.chart_date ? self.chart_date[1] : ''
      }).then((res) => {
        if (res.code == 0) {
          self.chartData.rows = [];
          self.chartData.columns = res.object.projectColumn;
          let byday = res.object.domainProjectByDay;
          for (let item in byday) {
            self.chartData.rows.push(byday[item])
          }
          console.log(self.chartData)
        } else {
          self.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    getDomainOffMonthdayTagGroup(tagGroup) {
      let self = this;
      self.$get(self.baseURL + self.site.domainOffMonthday_T, {
        tagGroups: tagGroup,
        startTime: self.chart_date ? self.chart_date[0] : '',
        endTime: self.chart_date ? self.chart_date[1] : ''
      }).then((res) => {
        if (res.code == 0) {
          self.chartData.rows = [];
          self.chartData.columns = res.object.tagGroupColumn;
          let byday = res.object.domainTagGroupByDay;
          for (let item in byday) {
            self.chartData.rows.push(byday[item])
          }
        } else {
          self.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    getDomainOffMonthdayTag(tag) {
      let self = this;
      self.$get(self.baseURL + self.site.domainOffMonthday_Tag, {
        tags: tag,
        startTime: self.chart_date ? self.chart_date[0] : '',
        endTime: self.chart_date ? self.chart_date[1] : ''
      }).then((res) => {
        if (res.code == 0) {
          self.chartData.rows = [];
          self.chartData.columns = res.object.tagColumn;
          let byday = res.object.domainTagByDay;
          for (let item in byday) {
            self.chartData.rows.push(byday[item])
          }
        } else {
          self.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    handleDownloadExcel() {
      let self = this;
      if (!self.dateValue || self.dateValue.length <= 0) {
        self.$message.warning('请选择开始日期与结束日期');
        return;
      }
      self.dowLoading = true;
      self.$getdown(self.baseURL + self.site.dowDomOnlExcel, {
          tagGroup: self.form.tagGroup,
          domain: self.form.domain,
          tag: self.form.tag,
          startTime: self.dateValue[0],
          endTime: self.dateValue[1],
        })
        .then((res) => {
          self.downloadCode(res, "application/vnd.ms-excel");
          self.dowLoading = false;
        });
    },

    /** 解析下载文件 */
    downloadCode(res, type) {
      const blob = new Blob([res], { type: "blob" });
      const elink = document.createElement("a");
      elink.download = '域名下线明细.xlsx';
      elink.style.display = "none";
      elink.href = URL.createObjectURL(blob);
      document.body.appendChild(elink);
      elink.click();
      URL.revokeObjectURL(elink.href);
      document.body.removeChild(elink);
    },

    getData() {
      let self = this;
      self.loading = true;
      self
        // .$get(self.baseURL + self.site.domainOnlExcel, self.form)
        .$get(self.baseURL + self.site.domainOfflineDetail, self.form)
        .then((res) => {
          if (res.code == 0) {
            self.tableData = res.object.content;
            self.total = res.object.totalElements;
            self.loading = false;
          } else {
            self.$message.error(res.msg);
          }
        });
    },

    jump(e) {
      let pId = e.row.processInstanceId.slice(-6);
      this.$router.push({ path: "/processParticipate", query: { id: pId } });
    },

    // handleProject() {
    //   this.form.category = '';
    //   this.getData();
    // },

    // 翻页
    handleCurrentChange(val) {
      this.form.page = val;
      this.getData();
    },
    handleSizeChange(val) {
      this.form.size = val;
      this.getData();
    },

    onChangeDate(value) {
      if (this.dateValue) {
        this.form.startTime = this.dateValue[0];
        this.form.endTime = this.dateValue[1];
        this.getData();
      } else {
        this.form.startTime = '';
        this.form.endTime = '';
        this.getData();
      }
    },
  }
};
</script>
<style scoped>
.card-sort {
  margin-bottom: 10px;
}
.card-checkbox {
  padding-bottom: 20px;
  border-bottom: 1px solid #DCDFE6;
}
.card-checkbox + .card-checkbox {
  margin-top: 20px;
  margin-bottom: 20px;
}
.iframe {
  width: 100%;
  height: 700px;
}
</style>