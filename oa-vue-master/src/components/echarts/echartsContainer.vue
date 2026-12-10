<template>
  <div :ref="id" />
</template>
<script>
import echarts from 'echarts'
// 监听元素大小（尺寸）变化
import { addListener, removeListener } from 'resize-detector'
// 防抖
import debounce from 'lodash/debounce'
export default {
  props: {
    option: {
      type: Object,
      default: () => {}
    },
    id: {
      type: String,
      default: 'chartDom'
    }
  },
  data() {
    return {
    }
  },
  watch: {
    option: {
      handler(val) {
        this.chart.setOption(this.option)
      },
      deep: true
    }
  },
  created() {
    // 防抖，性能优化
    this.resizefn = debounce(this.resize, 300)
  },
  mounted() {
    this.renderCharts()
    // 监听元素尺寸变化
    addListener(this.$refs[this.id], this.resizefn)
  },
  beforeDestroy() {
    // 销毁echarts实例
    if (this.chart) {
      if (this.chart.dispose) {
        this.chart.dispose();
      }
      this.chart = null
    }
    // 移除监听器
    removeListener(this.$refs[this.id], this.resizefn)
  },
  methods: {
    resize() {
      this.chart.resize()
    },
    // 初始化
    renderCharts() {
      this.chart = echarts.init(this.$refs[this.id])
      if (this.option) {
        this.chart.setOption(this.option)
      }
      const _this = this
      // 注册点击事件
      this.chart.on('click', function(params) {
        _this.$emit('onClick', params)
      })
    }
  }
}
</script>
 