<template>
  <div class="chart-content">
    <div class="chart-category" :style="{ height: height, width: width }"></div>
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
    };
  },
  mounted() {
    this.initChart();
  },
  methods: {
    initChart() {
      this.chart = echarts.init(
        document.querySelector(".chart-category"),
        "macarons"
      );
      this.onSetOption();
    },

    onSetOption(data) {
      this.chart.setOption({
        title: {
          text: '流程（分类）申请统计',
          left: 'center',
          textStyle: {
            color: this.color[3]
          }
        },
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b} : {c} ({d}%)'
        },
        series: [
          {
            name: '流程类别',
            type: 'pie',
            radius: '75%',
            center: ['50%', '50%'],
            data: data,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      })
    },

    onselectData(select) {
      let selectData = this.value[select];
      let data = [];
      for (let key in selectData) {
        data.push({ value: selectData[key], name: key })
      }
      return data;
    },
  },

  watch: {
    value(e) {
      let data = this.onselectData("statisticsProcessByCategory");
      this.onSetOption(data);
    }
  },
};
</script>

<style scoped>
.multipleColumn {
  height: 360px;
  width: 100%;
}
.chart-button {
  position: relative;
  z-index: 999;
}
</style>