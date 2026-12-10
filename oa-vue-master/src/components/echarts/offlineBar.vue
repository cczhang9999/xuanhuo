<template>
  <div class="chart-content">
    <!-- <el-radio-group class="chart-button fr" v-model="radio1" size="mini">
      <el-radio-button label="statisticsServerByDay">按天统计</el-radio-button>
      <el-radio-button label="statisticsServerByMonth">按月统计</el-radio-button>
      <el-radio-button label="statisticsServerByUser">按人统计</el-radio-button>
    </el-radio-group> -->
    <div class="chart-button fr">
      <el-button type="text" style="color:#5cadff" @click="handleRadio('statisticsServerByDay')">按天统计
      </el-button>
      <el-button type="text" style="color:#5cadff" @click="handleRadio('statisticsServerByMonth')">按月统计
      </el-button>
      <el-button type="text" style="color:#5cadff" @click="handleRadio('statisticsServerByUser')">按人统计
      </el-button>
    </div>
    <div class="chart-offine" :style="{ height: height, width: width }"></div>
  </div>
</template>

<script>
import echarts from "echarts";
require("echarts/theme/macarons");
import resize from "./mixins/resize";
export default {
  mixins: [resize],
  props: {
    value: Object,
    width: {
      type: String,
      default: "100%",
    },
    height: {
      type: String,
      default: "350px",
    },
  },
  data() {
    return {
      color: [
        "#5cadff",
        "rgba(25,190,107,0.57)",
        "#626c91",
        "#a0a7e6",
        "#c4ebad",
        "#f2debf",
        "rgba(100,76,128,0.68)",
      ],
      chart: {},
      allData: {},
      radio1: "statisticsServerByDay",
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.initChart();
    });
  },
  methods: {
    // resize() {
    //   this.dom.resize()
    // },
    initChart() {
      this.chart = echarts.init(
        document.querySelector(".chart-offine"),
        "macarons"
      );
      this.onSetOption();
      // this.$root.charts.push(this.chart)
      // window.addEventListener(
      //   "resize",
      //   function() {
      //     this.chart.resize();
      //   }.bind(this)
      // );
    },
    onSetOption(dateTime, data) {
      this.chart.setOption({
        title: {
          text: "服务器下线统计",
          x: "center",
        },
        toolbox: {
          feature: {
            magicType: { show: true, type: ["line", "bar"] },
          },
          left: "3%",
        },
        color: this.color,
        // legend: {
        //   data: this.legend,
        //   orient: 'vertical',
        //   x: 'right'
        // },
        grid: {
          left: "0%",
          right: "0%",
          bottom: "0%",
          containLabel: true,
        },
        tooltip: {
          trigger: "axis",
          // axisPointer: {
          //   type: 'cross',
          //   label: {
          //     backgroundColor: '#6a7985'
          //   }
          // }
        },
        //初始为柱状 不需要加,boundaryGap : false ,初始为折线 需要加
        // xAxis: { type: 'category', data: dateTime },
        xAxis: [
          {
            type: "category",
            data: dateTime,
            boundaryGap: true,
            axisLabel: {
              interval: 1, //代表显示所有x轴标签显示
              rotate: 0, //代表逆时针旋转45度
              textStyle: {
                fontSize: 10,
                color: this.color
              },
            },
            axisTick: { show: false },
          },
        ],
        yAxis: {
          type: "value",
          minInterval: 1,
        },
        // Declare several bar series, each will be mapped
        // to a column of dataset.source by default.
        series: [
          {
            name: "下线统计",
            type: "bar",
            // barWidth: "60%",
            areaStyle: {},
            data: data,
          },
        ],
      });
    },
    onselectData(select) {
      let selectData = this.value[select];

      let data = { XData: [], seriesData: [] };
      let step = 0;
      for (let i in selectData) {
        ++step;
        if (select == "statisticsServerByDay" && step == 31) {
          break;
        }
        data.XData.push(i);
        data.seriesData.push(selectData[i]);
      }
      return data;
    },

    handleRadio(key) {
      this.radio1 = key;
    },
  },
  watch: {
    value(e) {
      let data = this.onselectData("statisticsServerByDay");
      this.onSetOption(data.XData, data.seriesData);
    },
    radio1(e) {
      let data = this.onselectData(e);
      this.onSetOption(data.XData, data.seriesData);
    },
  },
};
</script>
<style scoped>
.chart-button {
  position: relative;
  z-index: 999;
}
</style>
