<template>
  <div class="chart-content">
    <div ref="multi" :style="{ height: height, width: width }"></div>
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
      default: "775px",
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
      date: "",
    };
  },
  mounted() {
    // this.initChart();
  },
  methods: {
    initChart() {
      this.chart = echarts.init(
        this.$refs.multi,
        "macarons"
      );
      // this.onSetOption();
    },

    onSetOption(data, date) {
      let that = this;
      let option = {
        legend: {},
        tooltip: {
          trigger: 'axis',
          showContent: false
        },
        dataset: {
          source: data
        },
        xAxis: { type: 'category' },
        yAxis: { gridIndex: 0 },
        grid: { top: '55%' },
        series: [
          { type: 'line', smooth: true, seriesLayoutBy: 'row' },
          { type: 'line', smooth: true, seriesLayoutBy: 'row' },
          { type: 'line', smooth: true, seriesLayoutBy: 'row' },
          { type: 'line', smooth: true, seriesLayoutBy: 'row' },
          { type: 'line', smooth: true, seriesLayoutBy: 'row' },
          {
            type: 'pie',
            id: 'pie',
            radius: '30%',
            center: ['50%', '25%'],
            label: {
              formatter: '{b}: {@' + date + '} ({d}%)'
            },
            encode: {
              itemName: '月份',
              value: date,
              tooltip: date
            }
          }
        ]
      };

      that.chart.on('updateAxisPointer', function (event) {
        var xAxisInfo = event.axesInfo[0];
        if (xAxisInfo) {
          var dimension = xAxisInfo.value + 1;
          that.chart.setOption({
            series: {
              id: 'pie',
              label: {
                formatter: '{b}: {@[' + dimension + ']} ({d}%)'
              },
              encode: {
                value: dimension,
                tooltip: dimension
              }
            }
          });
        }
      });

      that.chart.setOption(option);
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
    },

    onselectData(value) {
      let data = [];
      let data1 = ['月份']

      let insertStr = (soure, start, newStr) => {
        return soure.slice(0, start) + newStr + soure.slice(start)
      }

      /** 处理Y轴月份 */
      let obj = Object.values(value)[0]
      for (let key in obj) {
        let newKey = insertStr(key, 4, '-')
        data1.push(newKey)
      }
      let date = data1[data1.length - 1];

      for (let key in value) {
        data.push(
          { key: key, value: value[key] }
        )
      }

      let dataInfo = [];
      for (let i = 0; i < data.length; i++) {
        data[i].obj = [];
        for (let key in data[i].value) {
          data[i].obj.push(data[i].value[key])
        }

        dataInfo[i] = [];
        dataInfo[i].push(data[i].key)
        for (let j = 0; j < data[i].obj.length; j++) {
          dataInfo[i].push(data[i].obj[j])
        }
      }
      dataInfo.unshift(data1)
      let objInfo = { data: dataInfo, date: date }
      return objInfo;
    },

  },

  watch: {
    value(e) {
      this.initChart();
      let obj = this.onselectData(e);
      this.onSetOption(obj.data, obj.date);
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