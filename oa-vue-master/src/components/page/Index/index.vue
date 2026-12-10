<template>
  <section>
    <div class="statistics-table">
      <el-card style="width: 660px;">
        <div class="card-body">
          <div class="card-head"><!-- 2022-05-04 -->
            <div style="width: 620px;display:flex;align-items:start;justify-content:space-around;">
              <h5 style="width:140px;text-align:center;">本月工单完成率</h5>
              <h5 style="width:140px;text-align:center;">上月工单完成率</h5>
              <h5 style="width:140px;text-align:center;">本季度工单完成率</h5>
              <h5 style="width:140px;text-align:center;">上季度工单完成率</h5>
            </div>
          </div>
          <div style="width: 620px;display:flex;align-items: center;justify-content:space-around;" class="progressBar">
            <echarts-container  :option="chart.month" style="width:140px;height:140px;" id="test-echarts"></echarts-container>
            <echarts-container  :option="chart.lastMonth" style="width:140px;height:140px" id="test-echarts"></echarts-container>
            <echarts-container  :option="chart.quarter" style="width:140px;height:140px;" id="test-echarts"></echarts-container>
            <echarts-container  :option="chart.lastQuarter" style=";width:140px;height:140px;" id="test-echarts"></echarts-container>
          </div>
        </div>
      </el-card>
      <el-card style="width: calc(100% - 660px);margin-left: 10px;">
        <div class="card-body">
          <div class="card-head">
            <h5>今日流程发起统计</h5>
          </div>
          <div v-if="report && report[0]" class="card-row">

            <div class="card-item" style="padding-left:0;width:154px;height: 115px;">
              <div class="inner-card-text">
                <span class="report-title">应用类</span>
                <h4>{{ report[0].应用类 ? report[0].应用类 : 0 }}</h4>
              </div>
              <div class="inner-card-icon bg-success">
                <i class="el-icon-s-promotion"></i>
              </div>
            </div>

            <div class="card-item">
              <div class="inner-card-text">
                <span class="report-title">DBA类</span>
                <h4>{{ report[0].DBA类 ? report[0].DBA类 : 0 }}</h4>
              </div>
              <div class="inner-card-icon bg-success">
                <i class="el-icon-pie-chart"></i>
              </div>
            </div>

            <div class="card-item">
              <div class="inner-card-text">
                <span class="report-title">域名类</span>
                <h4>{{ report[0].域名类 ? report[0].域名类 : 0 }}</h4>
              </div>
              <div class="inner-card-icon bg-success">
                <i class="el-icon-cloudy"></i>
              </div>
            </div>

            <div class="card-item">
              <div class="inner-card-text">
                <span class="report-title">办公类</span>
                <h4>{{ report[0].办公类 ? report[0].办公类 : 0 }}</h4>
              </div>
              <div class="inner-card-icon bg-success">
                <i class="el-icon-s-cooperation"></i>
              </div>
            </div>

            <div class="card-item">
              <div class="inner-card-text">
                <span class="report-title">安全类</span>
                <h4>{{ report[0].安全类 ? report[0].安全类 : 0 }}</h4>
              </div>
              <div class="inner-card-icon bg-success">
                <i class="el-icon-lock"></i>
              </div>
            </div>

            <div class="card-item">
              <div class="inner-card-text">
                <span class="report-title">主机类</span>
                <h4>{{ report[0].主机类 ? report[0].主机类 : 0 }}</h4>
              </div>
              <div class="inner-card-icon bg-success">
                <i class="el-icon-s-platform"></i>
              </div>
            </div>

          </div>
          <el-empty
            v-else-if="localDemoAuthEnabled"
            description="本地演示模式暂无统计数据"
            :image-size="60"
          ></el-empty>
        </div>
      </el-card>
    </div>
    <div class="card-sort">
      <el-row :gutter="10">
        <el-col :span="12">
          <el-card>
            <ve-line
              v-if="!localDemoAuthEnabled"
              :data="chartData"
              :settings="chartSettings"
            ></ve-line>
            <el-empty v-else description="本地演示模式暂无统计数据"></el-empty>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card style="height: 442px;">
            <table-offline v-if="!localDemoAuthEnabled" />
            <el-empty v-else description="本地演示模式暂无统计数据"></el-empty>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="card-sort card-bottom">
      <el-row :gutter="10">
        <el-col :span="12">
          <el-card>
            <ve-histogram v-if="!localDemoAuthEnabled" :data="serverData"></ve-histogram>
            <el-empty v-else description="本地演示模式暂无统计数据"></el-empty>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <ve-histogram v-if="!localDemoAuthEnabled" :data="domainData"></ve-histogram>
            <el-empty v-else description="本地演示模式暂无统计数据"></el-empty>
          </el-card>
        </el-col>
      </el-row>
    </div>

  </section>
</template>

<script>
import bus from "common/bus";
import FlipClock from "../../clock/FlipClock.vue";
import tableOffline from "./table.vue"
import echartsContainer from "../../echarts/echartsContainer";
import {onlineBar, offlineBar, applyBar, categoryBar} from "echart";
import { localDemoAuthEnabled } from "@/utils/localDemoAuth";
// import CusSvg from '@/components/Svg/index'; // add 2021-12-03
export default {
  name: "dashboard",
  data() {
    this.chartSettings = {
      area: true
    }
    return {
      chartOption: null,
      chart: { // 2022-05-04
        month: undefined, // 当前月
        lastMonth: undefined, // 上个月
        quarter: undefined, // 当前季度
        lastQuarter: undefined, // 上个季度
        percent: { // 百分比率
          month: 0,
          lastMonth: 0,
          quarter: 0,
          lastQuarter: 0,
        },
      },
      activeIndex: '1',
      dateTag: 1,
      quarterlyPercent: 0,
      localDemoAuthEnabled,
      chartData: {
        columns: ["日期", "应用类", "DBA类", "域名类", "安全类", "办公类", "主机类"],
        rows: [],
      },
      report: [],
      serverData: {
        columns: ["日期", "服务器上线", "服务器下线"],
        rows: [],
      },
      domainData: {
        columns: ["日期", "域名上线", "域名下线"],
        rows: [],
      },
    };
  },
  components: {
    FlipClock,
    tableOffline,
    echartsContainer
  },
  computed: {},
  created() {
    // this.getUserData();
    if (!localDemoAuthEnabled) {
      this.getSortData();
      this.getServertData();
      this.getDomaintData();
    }
  },
  mounted() {
    this.dateTag = this.getQuarterByMonth()
    if (localDemoAuthEnabled) {
      this.getChartsData();
    } else {
      this.getQuarterlyStatistics();
    }
    // this.getChartsData();

  },
  methods: {
    getChartsData() {
      const that = this
      setTimeout(() => {
        this.chartOption =  {
          series: [
            {
              name: "季度工单完成率",
              type: "pie",
              // clockWise: false,
              radius: ["45%", "90%"],   //大小
              center: ["50%", "55%"],  // 位置
              itemStyle: {
                normal: {
                  color: "#00adb5",   // 实线的颜色
                  shadowColor: "#00adb5",  // 阴影颜色
                  shadowBlur: 0,
                  label: {
                    show: false,
                  },
                  labelLine: {
                    show: false,
                  },
                },
              },
              hoverAnimation: false,
              data: [
                {
                  value: that.quarterlyPercent,
                  name: "完成率",
                  label: {
                    normal: {
                      formatter: function (params) {
                        return `{a|${params.value}}{b|%}`;
                      },
                      rich: {
                        a: {
                          fontSize: 20,
                          fontFamily: "DINPro-Medium, DINPro",
                          fontWeight: 500,
                          color: "black",
                        },
                        b: {
                          fontSize: 12,
                          fontFamily: "MicrosoftYaHei",
                          color: "black",
                        },
                      },
                      position: "center",
                      show: true,
                    },
                  },
                },
                {
                  value: 100 - that.quarterlyPercent,  // 计算剩下没加载的进度
                  name: "总数",
                  // 自定义剩下没加载的颜色
                  itemStyle: {
                    normal: {
                      color: "rgb(176, 235,255,0.4)",
                    },
                    emphasis: {
                      color: "rgb(176, 235,255,0.4)",
                    },
                  },
                },
              ],
            },
          ],
        };
      }, 1000);
      this.setChartsData('month');
      this.setChartsData('lastMonth');
      this.setChartsData('quarter');
      this.setChartsData('lastQuarter');
    },
    /**
     * 设置图表数据
     * 2022-05-04
     */
    setChartsData(key) {
      console.log(` setChartsData [${key}] ...`);
      let cName = '';
      switch(key) {
        case 'month': // 当前月
          cName = '月度工单完成率';
          break;
        case 'lastMonth': // 上个月
          cName = '上月度工单完成率';
          break;
        case 'quarter': // 当前季度
          cName = '季度工单完成率';
          break;
        case 'lastQuarter': // 上个季度
          cName = '上季度工单完成率';
          break;
      }
      this.chart[key] =  {
        series: [
          {
            name: cName,
            type: 'pie',
            // clockWise: false,
            radius: ['45%', '90%'],   //大小
            center: ['50%', '55%'],  // 位置
            itemStyle: {
              normal: {
                color: '#00adb5',   // 实线的颜色
                shadowColor: '#00adb5',  // 阴影颜色
                shadowBlur: 0,
                label: {
                  show: false,
                },
                labelLine: {
                  show: false,
                },
              },
            },
            hoverAnimation: false,
            data: [
              {
                value: this.chart.percent[key],
                name: '完成率',
                label: {
                  normal: {
                    formatter: function (params) {
                      return `{a|${params.value}}{b|%}`;
                    },
                    rich: {
                      a: {
                        fontSize: 20,
                        fontFamily: 'DINPro-Medium, DINPro',
                        fontWeight: 500,
                        color: 'black',
                      },
                      b: {
                        fontSize: 12,
                        fontFamily: 'MicrosoftYaHei',
                        color: 'black',
                      },
                    },
                    position: 'center',
                    show: true,
                  },
                },
              },
              {
                value: 100 - this.chart.percent[key],  // 计算剩下没加载的进度
                name: '总数',
                // 自定义剩下没加载的颜色
                itemStyle: {
                  normal: {
                    color: 'rgb(176, 235,255,0.4)',
                  },
                  emphasis: {
                    color: 'rgb(176, 235,255,0.4)',
                  },
                },
              },
            ],
          },
        ],
      };
    }, // setChartsData

    format() {
      return `123`;
    },
    // 获取季度对应数字
    getQuarterByMonth() {
      var today = new Date();
      var month = today.getMonth() + 1;
      if (month >= 1 && month <= 3) {
        return 1;
      } else if (month >= 4 && month <= 6) {
        return 2;
      } else if (month >= 7 && month <= 9) {
        return 3;
      } else {
        return 4;
      }
    },
    handleCommand(command) {
      this.dateTag = command
      this.getQuarterlyStatistics()
      // this.getChartsData()
    },
    // 获取季度工单完成率
    getQuarterlyStatistics() {
      let self = this;
      const params = {
        dateTag: this.dateTag
      }
      this.$get(self.baseURL + self.site.quarterlyStatistics, params).then((res) => {
        if (res.code == 0) {
          // this.quarterlyPercent = (Math.round(res.object * 10000)) / 100 + '%';
          let mValue = 0;
          let lmValue = 0;
          let qValue = 0;
          let lqValue = 0;
          if (typeof(res.object) === 'object') {
            // "thisQuarter": "0",
            // "lastQuarter": "0.9566",
            // "lastMonth": "0.7522",
            // "thisMonth": "0.0000"
            mValue = res.object.thisMonth;
            lmValue = res.object.lastMonth;
            qValue = res.object.thisQuarter;
            lqValue = res.object.lastQuarter;
          } else {
            mValue = res.object;
            lmValue = res.object;
            qValue = res.object;
            lqValue = res.object;
          }
          self.quarterlyPercent = (Math.round(qValue * 10000)) / 100;
          self.chart.percent.month = (Math.round(mValue * 10000)) / 100;
          self.chart.percent.lastMonth = (Math.round(lmValue * 10000)) / 100;
          self.chart.percent.quarter = (Math.round(qValue * 10000)) / 100;
          self.chart.percent.lastQuarter = (Math.round(lqValue * 10000)) / 100;
          self.getChartsData();
        } else {
          this.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    getUserData() {
      let self = this;
      this.$get(self.baseURL + self.site.processStatistics).then((res) => {
        if (res.code == 0) {
          console.log(res)
        } else {
          this.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    getSortData() {
      let self = this;
      this.$get(self.baseURL + self.site.monthdayStatistics).then((res) => {
        if (res.code == 0) {
          this.chartData.rows = [];
          let byday = res.object.statisticsProcessByDay;
          for (let item in byday) {
            this.chartData.rows.push(byday[item])
          }
          this.report.push(this.chartData.rows[this.chartData.rows.length - 1])
        } else {
          this.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    getServertData() {
      let self = this;
      this.$get(self.baseURL + self.site.serverStatistics).then((res) => {
        if (res.code == 0) {
          this.serverData.rows = [];
          let byday = res.object.statisticsServerByDay;
          for (let item in byday) {
            this.serverData.rows.push(byday[item])
          }
        } else {
          this.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    getDomaintData() {
      let self = this;
      this.$get(self.baseURL + self.site.domainStatistics).then((res) => {
        if (res.code == 0) {
          this.domainData.rows = [];
          let byday = res.object.statisticsServerByDay;
          for (let item in byday) {
            this.domainData.rows.push(byday[item])
          }
        } else {
          this.$message({
            message: res.msg,
            type: "erro",
          });
        }
      });
    },

    /** 处理按天数据中时间字符串 */
    handleString(data) {
      let insertStr = (soure, start, newStr) => {
        return soure.slice(0, start) + newStr + soure.slice(start)
      }
      data = Object.keys(data).reduce((newData, key) => {
        let newKey = insertStr(key.slice(-4), 2, '-')
        newData[newKey] = data[key]
        return newData
      }, {});
      return data;
    }
  },
  watch: {},
};
</script>

<style lang="scss" scoped>
/* 当前状态颜色 */
.progressBar > > > .el-progress-bar__outer {
  background-color: rgba(255, 255, 255, 0.2);
}

/* 进度条的背景色 */
.progressBar > > > .el-progress-bar__inner {
  background-color: black;
}

@import "./index.scss";
</style>
