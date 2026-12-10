<template>
    <div class="container">
        <el-row :gutter="10">
            <el-col :span="24" style="height: 100%;">
                <div class="chart-box">
                    <div class="date-box">
                        <el-date-picker v-model="date" @change="getData" type="daterange" value-format="yyyy-MM-dd"
                            range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"
                            :picker-options="pickerOptions">
                        </el-date-picker>
                        <el-button style="margin-left: 10px;" type="primary" @click="rest">重置</el-button>
                    </div>

                    <div class="empty" v-show="!Object.keys(dataObj).length">
                        <el-empty></el-empty>
                    </div>
                    <div  v-show="Object.keys(dataObj).length">
                        <div id="chart-content"></div>
                    </div>
                </div>
            </el-col>
        </el-row>
    </div>
</template>

<script>
import * as echarts from 'echarts';
export default {
    data() {
        return {
            date: '',
            vRange: [],
            pickerOptions: {
                disabledDate: (picker) => {
                    const [start, end] = this.vRange;
                    const current = this.$moment(picker).format('YYYY-MM-DD')
                    return this.$moment(end).isBefore(current)
                },
            },
            dataObj: {},
            option: {
                title: {
                    text: '临时权限流程统计'
                },
                tooltip: {
                    trigger: 'axis',
                    axisPointer: {
                        type: 'shadow'
                    }
                },
                grid: {
                    left: '3%',
                    right: '4%',
                    bottom: '3%',
                    containLabel: true
                },
                xAxis: [
                    {
                        type: 'category',
                        data: [],
                        axisTick: {
                            alignWithLabel: true
                        }
                    }
                ],
                yAxis: [
                    {
                        type: 'value'
                    }
                ],
                series: [
                    {
                        type: 'bar',
                        barMinWidth: 10,   // 最小宽度
                        barMaxWidth: 100,
                        data: []
                    }
                ]
            }
        }
    },
    methods: {
        rest() {
            this.date = [...this.vRange]
            this.getData()
        },
        getData() {
            this.dataObj = {}
            this
                .$get(this.baseURL + this.site.appCountStatistics, {
                    startTime: this.date ? this.date[0] + " " + '00:00:00' : "",
                    endTime: this.date ? this.date[1] + " " + '23:59:59' : ""
                })
                .then((res) => {
                    if (res.code == 0) {
                        let xArr = []
                        let yArr = []
                        for (const key in res.object) {
                            xArr.push(key)
                            yArr.push(res.object[key])
                        }
                        this.dataObj = res.object
                        this.option.xAxis[0].data = xArr
                        this.option.series[0].data = yArr
                        this.$nextTick(() => {
                            let chartDom = document.getElementById('chart-content');
                            let myChart = echarts.init(chartDom);
                            this.option && myChart.setOption(this.option);
                        })
                    }
                })
        }
    },
    mounted() {
        this.now = this.$moment()
        const currentYear = this.now.get('year');
        const currentMonth = this.now.month() + 1
        const days = this.$moment(`${currentYear}-${currentMonth}-1`).daysInMonth()
        this.date = [`${currentYear}-${currentMonth}-1`, `${currentYear}-${currentMonth}-${days}`]
        this.vRange = [`${currentYear}-${currentMonth}-1`, `${currentYear}-${currentMonth}-${days}`]
        this.getData()
    },
}
</script>

<style lang="scss" scoped>
.chart-box {
    background-color: #fff;
    box-shadow: 0 0 10px #eee;
    padding: 10px;

    .date-box {
        display: flex;
        justify-content: flex-end;
    }

    #chart-content,
    .empty {
        width: 100%;
        height: 300px;
        margin-top: 40px;
    }
}
</style>