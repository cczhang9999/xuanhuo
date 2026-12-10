<template>
    <div class="box">

            <el-card v-if="!empty" v-loading="loading">
                <div slot="header" class="radios">
                    <div class="header">
                        <div class="icon-title">
                        <div>
                            <i></i>
                        </div>
                        <div>{{ title.text }}</div>
                        </div>
                        <div class="icon-year">
                            <el-date-picker
                                v-model="v"
                                type="daterange"
                                value-format="yyyy-MM-dd"
                                range-separator="至"
                                start-placeholder="开始日期"
                                end-placeholder="结束日期"
                                @change="changeSwitch"
                                :picker-options="pickerOptions"
                            >
                            </el-date-picker>
                            <el-button type="primary" @click="rest">重置</el-button>
                            <!-- <span  class="label-year">年份:</span>
                            <el-select v-model="year" placeholder="请选择年份" @change="changeYear">
                                <el-option v-for="y in yearOptions" :key="y.value" :value="y.value" :disabled="!y.value>yearReadonly" :label="y.label">{{ y.label }}</el-option>
                            </el-select> -->
                        </div>
                    </div>
                    <!-- <ul-list :selectYear="year" :ulData="month" :active="radio" @eventTouch="changeMonth"></ul-list> -->
                    <!-- <el-radio @input="changeMonth({month:i})" v-for="(m,i) in month.map(i=>getMonthIndex(i))" v-model="radio" :label="m" :key="m">{{getMonth(m)}}</el-radio> -->
                </div>
                <div  @click.stop
                class="chart-container" ref="chart"></div>
            </el-card>
            <el-card v-else v-loading="loading">
                <div v-if="monthVisible" slot="header" class="radios">
                    <div class="header">
                        <div class="icon-title">
                        <div>
                            <i></i>
                        </div>
                        <div>{{ title.text }}</div>
                        </div>
                        <div class="icon-year">
                            <el-date-picker
                                v-model="v"
                                type="daterange"
                                value-format="yyyy-MM-dd"
                                range-separator="至"
                                start-placeholder="开始日期"
                                end-placeholder="结束日期"
                                @change="changeSwitch"
                                :picker-options="pickerOptions"
                            >
                            </el-date-picker>
                            <el-button type="primary" @click="rest">重置</el-button>
                            <!-- <span  class="label-year">年份:</span>
                            <el-select v-model="year" placeholder="请选择年份" @change="changeYear">
                                <el-option v-for="y in yearOptions" :key="y.value" :value="y.value"  :label="y.value">{{ y.value }}</el-option>
                                <el-option v-for="y in yearOptions" :key="y.value" :value="y.value" :disabled="!y.value>yearReadonly" :label="y.label">{{ y.label }}</el-option>
                            </el-select> -->
                        </div>
                    </div>
                    <!-- <ul-list :selectYear="year" :ulData="month" :active="radio" @eventTouch="changeMonth"></ul-list> -->
                    <!-- <el-radio @input="changeMonth({month:i})" v-for="(m,i) in month.map(i=>getMonthIndex(i))" v-model="radio" :label="m" :key="m">{{getMonth(m)}}</el-radio> -->
                </div>
                <el-empty  :description="description"></el-empty>
            </el-card>

    </div>
</template>

<script>
import echarts from 'echarts'
import {getMonth,getMonthIndex,getYearMonthFirstAndLastDay} from '@/utils'
export default {
    props: {
        charData: {
            type: Object,
            default:()=> {}
        },
        title:{
            type: Object,
            default:()=> {}
        },
        empty:{
            type: Boolean,
            default:false
        },
        description:{
            type:String,
            default:'敬请期待...'
        },
        ajax:{
            type:()=>{},
        },
        loading:{
            type: Boolean,
            default:false
        },
        monthVisible:{
            type: Boolean,
            default:true
        }
    },
    data(){
        return {
            v:'',
            vRange:[],
            year:0,
            yearReadonly:0,
            radio:0,
            month:[],
            pickerOptions:{
                disabledDate:(picker)=> {
                    const [start,end]=this.vRange;
                    const current=this.$moment(picker).format('YYYY-MM-DD')
                    return this.$moment(end).isBefore(current)
                },
            },
            yearOptions:[
            {
                value: 2024,
                label: '2024年'
            },
            {
                value: 2023,
                label: '2023年'
            },
            {
                value: 2022,
                label: '2022年'
            },
            {
                value: 2000,
                label: '2000年'
            },
            ]
        }
    },
    mounted() {
        this.now= this.$moment()
        const currentYear= this.now.get('year');
        this.year=currentYear;
        this.yearReadonly=currentYear
        const currentMonth=this.now.month()+1
        const days=this.$moment(`${currentYear}-${currentMonth}-1`).daysInMonth()
        this.radio=currentMonth-1
        this.v=[`${currentYear}-${currentMonth}-1`,`${currentYear}-${currentMonth}-${days}`]
        this.vRange=[`${currentYear}-${currentMonth}-1`,`${currentYear}-${currentMonth}-${days}`]
        this.month=Array(currentMonth).fill(currentMonth).map((_,i)=>i).map(i=>getMonth(i))
        this.initChart();
    },
    beforeDestroy() {
        // 销毁图表
        this.chart?.dispose();
    },
    watch: {
        charData(){
            this.chart?.dispose();
            this.$nextTick(()=>{
                this.initChart();
            })
        },
    },
    methods: {
        changeSwitch(v){
            const [start,end]=v
            this.$emit('ajax',{selectMonthFirstDay:start+' '+'00:00:00',selectMonthLastDay:end+' '+'23:59:59'})
        },
        rest(){
            this.v=[...this.vRange]
            const [start,end]=this.vRange
            this.$emit('ajax',{selectMonthFirstDay:start+' '+'00:00:00',selectMonthLastDay:end+' '+'23:59:59'})
        },
        getMonth,
        getMonthIndex,
        changeMonth({month}){
            const {selectMonthFirstDay,selectMonthLastDay,activeMonth}=getYearMonthFirstAndLastDay({now:this.now,year:this.year,month})
            this.radio=activeMonth
            this.$emit('ajax',{selectMonthFirstDay,selectMonthLastDay,month})

        },
        changeYear(year){
            const {selectMonthFirstDay,selectMonthLastDay,monthList,activeMonth}=getYearMonthFirstAndLastDay({now:this.now,year,month:this.radio})
            this.month=monthList
            this.radio=activeMonth
            this.$emit('ajax',{selectMonthFirstDay,selectMonthLastDay,month:this.radio})
        },
        initChart() {
            const chartContainer = this.$refs['chart']||document.createElement('div');
            this.chart = echarts.init(chartContainer);
            // 设置图表配置项
            const options = {
                tooltip: {
                    trigger: 'axis'
                },
                legend: {
                    data:this.charData?.legendData
                },
                toolbox: {
                    show: true,
                    feature: {
                        dataView: {show: true, readOnly: true},
                        magicType: {show: true, type: ['stack', 'tiled']},
                        restore: {show: true},
                        saveAsImage: {show: true,pixelRatio:2},
                    }
                },
                calculable: true,
                xAxis: [
                    {
                        type: 'category',
                        data:this.charData?.xAxis
                    }
                ],
                yAxis: [
                    {
                        type: 'value',
                    },
                ],
                yAxis:{
                    axisLine: {
                        show: false
                    },
                    axisTick: {
                        show: false
                    },
                    axisLabel: {
                        textStyle: {
                            color: '#999'
                        }
                    }
                },
                xAxis:{
                    axisLine: {
                        show: false
                    },
                    axisTick: {
                        show: false
                    },
                    data:this.charData?.xAxis
                },
                color:['#0052D9','#0594FA', '#2BA471','#8A6DF9'],
                series: this.charData?.seriesData
            };;
            // 渲染图表
            this.chart.setOption(options);
        },
    }
}
</script>

<style lang="scss" scoped>
.radios{
    .header{
        margin-bottom: 30px;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    .icon-title{
        display: flex;
        justify-content: flex-start;
        align-items: center;
        &>div:first-child{
            display: flex;
            justify-content: center;
            align-items: center;
            width: 32px;
            height: 32px;
            background: #F2F3FF;
            border-radius: 50%;
            i{
                display: flex;
                height: 15px;
                width: 15px;
                // border-radius: 50%;
                background: url('~@/assets/img/icon.png') no-repeat center center
            }
        }
        &>div:last-child{
            display: flex;
            justify-content: center;
            align-items: center;
            color: #000000;
            font-size: 18px;
            margin-left: 10px;
        }
    }
    .icon-year{
        .label-year{
            margin-right: 10px;
            font-size: 18px;
        }
        // width: 100%;
    }
    h3{
        text-align: center;
        margin-bottom: 5px;
    }
    ::v-deep{
        .el-radio{
            margin-right: 17px !important;
        }
 
        .is-active{
            &::after{
               width: 100%;
               border: 1px solid red;
            }
        }
  }
}
.box {
    height: 100%;
    .chart-container {
        width: 100%;
        height: 400px;
    }
    ::v-deep{
            .el-card{
                height: 100% !important;
            }

  }
}
::v-deep{
        .el-card{
            .el-card__header{
                border-bottom: none !important;
            }
        }
  }

</style>
