<template>
  <section> 
    <div class="card-sort card-bottom">
      <h2 class="biao_ti">ZF图表看板</h2>
      <el-row :gutter="10">
        <el-col :span="12" style="height: 100%;">
          <!-- 每月发版次数 -->
          <chart :title="countPublic" @ajax="publicAjax"  :charData="countData"  :loading="countLoading" :empty="countEmpty" description="暂无数据"></chart>
        </el-col>
        <el-col :span="12" style="height: 100%;">
          <!-- 每月上下线域名展示 -->
          <chart :title="domainPublic" @ajax="domainAjax" :charData="domainData"  :loading="domainLoading" :empty="domainEmpty" description="暂无数据"></chart>
        </el-col>
      </el-row>
    </div>

    <div class="card-sort card-bottom last">
      <el-row :gutter="10" style="margin-bottom: 10px;">
        <el-col :span="12" style="height: 100%;">
          <!-- 每月服务器上下线展示 -->
            <chart :title="serverOn" :charData="serverOnData" @ajax="serverOnAjax" :loading="serverOnLoading" :empty="serverOnEmpty" description="暂无数据">
            </chart>
        </el-col>
        <el-col :span="12" style="height: 100%;">
          <chart :title="serverOff" :charData="serverOffData" @ajax="serverOffAjax" :loading="serverOffLoading" :empty="serverOffEmpty" description="暂无数据">
          </chart>
        </el-col>
      </el-row>
    </div>

  </section>
</template>

<script>
import chart from './chart.vue';
import {getMonth} from '@/utils'
import {data} from './data'
export default {
  name: "dashboard",
  data() {
    return {
      year:0,
      countPublic:{text: '发版次数', },
      countLoading:true,
      countEmpty:true,
      countData:{},

      domainPublic:{text: '上下线域名展示',},
      domainLoading:true,
      domainEmpty:true,
      domainData:{},

      serverOn:{text: '服务器上线展示', },
      serverOnLoading:true,
      serverOnEmpty:true,
      serverOnData:{},

      serverOff:{text: '服务器下线展示', },
      serverOffLoading:true,
      serverOffEmpty:true,
      serverOffData:{},
    };
  },
  components: {
    chart,
  },
 mounted() {
      const month=this.$moment().month()
      const currentMonthDays= this.$moment().set('month',month).daysInMonth()
      const currentYear= this.$moment().get('year');
      this.year=currentYear;
      const currentMonthFirstDay=((currentYear+'-'+(+(month)+1)+'-'+1+' '+'00:00:00'))
      const currentMonthLastDay=(currentYear+'-'+(+(month)+1)+'-'+currentMonthDays+' '+'23:59:59')
      this.domainAjax({selectMonthFirstDay: currentMonthFirstDay, selectMonthLastDay: currentMonthLastDay,})
      this.serverOnAjax({selectMonthFirstDay: currentMonthFirstDay, selectMonthLastDay: currentMonthLastDay})
      this.serverOffAjax({selectMonthFirstDay: currentMonthFirstDay, selectMonthLastDay: currentMonthLastDay})
      this.publicAjax({selectMonthFirstDay: currentMonthFirstDay, selectMonthLastDay: currentMonthLastDay,})
      
  },
  methods: {
    domainAjax(v){
      const selectMonthFirstDay=this.$moment(v.selectMonthFirstDay).format('YYYY-MM-DD HH:mm:ss')
      const selectMonthLastDay=this.$moment(v.selectMonthLastDay).format('YYYY-MM-DD HH:mm:ss')
      this.domainLoading=true
      Promise.all([this.$post(this.baseURL + this.site.domainOnline,{
        startTime:selectMonthFirstDay,
        endTime:selectMonthLastDay
      },true),this.$post(this.baseURL + this.site.domainOffline,{
        startTime:selectMonthFirstDay,
        endTime:selectMonthLastDay
      },true)])
     .then((arr)=>{
        const countBIB=arr.map(i=>i.object?.BIB).map(x=>x?x:0)
        const countDC=arr.map(i=>i.object?.DC).map(x=>x?x:0)
        const countZF=arr.map(i=>i.object?.ZF).map(x=>x?x:0)
        const countCW=arr.map(i=>i.object?.CW).map(x=>x?x:0)

        const noData=countBIB.every(i=>!i)&&countDC.every(i=>!i)&&countZF.every(i=>!i)&&countCW.every(i=>!i)
        this.domainEmpty=noData
        this.domainData={       
          legendData:['DC组', 'ZF组','BIB组','CW组'],
          seriesData:[
          {
            name: 'DC组',
            type: 'bar',
            data: countDC,
            barWidth:20,
          },
          {
              name: 'ZF组',
              type: 'bar',
              data: countZF,
              barWidth:20,
          },
          {
              name: 'BIB组',
              type: 'bar',
              data:countBIB,
              barWidth:20,
          },
          {
              name: 'CW组',
              type: 'bar',
              data:countCW,
              barWidth:20,
          },
          ],
          xAxis:['上线','下线']}
        this.domainLoading=false
      })
    },
    serverOnAjax(v){
      const selectMonthFirstDay=this.$moment(v.selectMonthFirstDay).format('YYYY-MM-DD HH:mm:ss')
      const selectMonthLastDay=this.$moment(v.selectMonthLastDay).format('YYYY-MM-DD HH:mm:ss')
      this.serverOnLoading=true

      Promise.all([this.$post(this.baseURL + this.site.serverOnline,{
        startTime:selectMonthFirstDay,
        endTime:selectMonthLastDay
      },true)]).then((arr)=>{
        const object=arr[0]?.object||{}
        //  测试，开发 预发 生产
      const countDC=[0,0,0,0]
      const countZF=[0,0,0,0]
      const countBIB=[0,0,0,0]
      const countCW=[0,0,0,0]
      const env={
        测试:0,
        开发:1,
        预发:2,
        生产:3,
        公共:1,
      }
      const envTemp={
        测试环境:0,
        开发环境:1,
        预发环境:2,
        生产环境:3,
        公共环境:1,
      }
      function zoomData([k,v],entryV){
        const index=env[v]??envTemp[v];
        console.warn('服务器上线',{k,v,entryV:'值是：'+entryV,index:'环境是'+v+'位置是   '+index},'-------------')
        switch (k) {
          case 'DC':
          if(index>=0){
            countDC[index]=entryV
            }
          break;
          case 'ZF':
          if(index>=0){
              countZF[index]=entryV
            }
          break; 
          case 'CW':
            if(index>=0){
              countCW[index]=entryV
            }
          break;
          case 'BIB':
          // case 'BIB/chainup':
          // case 'chainup':
            if(index>=0){
            countBIB[index]=entryV
            }
            break;
          default:
            break;
        }
      }
      const entries=Object.entries(object||{})
        entries.forEach(([entryK,entryV])=>{
        const key=entryK.split('-')
          zoomData(key,entryV)
        })
        const noData=countBIB.every(i=>!i)&&countDC.every(i=>!i)&&countZF.every(i=>!i)&&countCW.every(i=>!i)
        // console.log('OnOnOnOnOnOn',{noData,countBIB,countDC,countZF})
        this.serverOnEmpty=noData
        this.serverOnData={ 
          legendData:['DC组', 'ZF组','BIB组','CW组'],
          seriesData:[
          {
            name: 'DC组',
            type: 'bar',
            data: countDC,
            barWidth:20,
          },
          {
              name: 'ZF组',
              type: 'bar',
              data: countZF,
              barWidth:20,
          },
          {
              name: 'BIB组',
              type: 'bar',
              data:countBIB,
              barWidth:20,
          },
          {
              name: 'CW组',
              type: 'bar',
              data:countCW,
              barWidth:20,
          }
          ],
          xAxis:['测试','开发','预发','生产']
        }
        this.serverOnLoading=false
      })
    },
    serverOffAjax(v){
      const selectMonthFirstDay=this.$moment(v.selectMonthFirstDay).format('YYYY-MM-DD HH:mm:ss')
      const selectMonthLastDay=this.$moment(v.selectMonthLastDay).format('YYYY-MM-DD HH:mm:ss')
      this.serverOffLoading=true
      Promise.all([this.$post(this.baseURL + this.site.serverOffline,{
        startTime:selectMonthFirstDay,
        endTime:selectMonthLastDay
      },true)]).then((arr)=>{
      //  测试，开发 预发 生产
        const object=arr[0]?.object||{}
        // const object=arr[0]?.object||{}
        //  测试，开发 预发 生产
      const countDC=[0,0,0,0]
      const countZF=[0,0,0,0]
      const countBIB=[0,0,0,0]
      const countCW=[0,0,0,0]
      const env={
        测试:0,
        开发:1,
        预发:2,
        生产:3,
        公共:1,
      }
      const envTemp={
        测试环境:0,
        开发环境:1,
        预发环境:2,
        生产环境:3,
        公共环境:1,
      }
      function zoomData([k,v],entryV){
        const index=env[v]??envTemp[v];
        console.warn('服务器下线',{k,v,entryV:'值是：'+entryV,index:'环境是'+v+'位置是   '+index},'-------------')
        switch (k) {
          case 'DC':
          if(index>=0){
            countDC[index]=entryV
            }
          break;
          case 'ZF':
          if(index>=0){
              countZF[index]=entryV
            }
          break; 
          case 'CW':
            if(index>=0){
              countCW[index]=entryV
            }
            // console.warn({index,countCW},entryV[count+k],[k,v])
          break;
          case 'BIB':
          // case 'BIB/chainup':
            if(index>=0){
            countBIB[index]=entryV
            }
            break;
          default:
            break;
        }
      }
      const entries=Object.entries(object||{})
        entries.forEach(([entryK,entryV])=>{
        const key=entryK.split('-')
          zoomData(key,entryV)
        })
        const noData=countBIB.every(i=>!i)&&countDC.every(i=>!i)&&countZF.every(i=>!i)&&countCW.every(i=>!i)
        this.serverOffEmpty=noData
        this.serverOffData={         
          legendData:['DC组', 'ZF组','BIB组','CW组'],
          seriesData:[
          {
            name: 'DC组',
            type: 'bar',
            data: countDC,
            barWidth:20,
          },
          {
              name: 'ZF组',
              type: 'bar',
              data: countZF,
              barWidth:20,
          },
          {
              name: 'BIB组',
              type: 'bar',
              data:countBIB,
              barWidth:20,
          },
          {
              name: 'CW组',
              type: 'bar',
              data:countCW,
              barWidth:20,
          }
          ],
          xAxis:['测试','开发','预发','生产']}
        this.serverOffLoading=false
      })
    },
    publicAjax(v){
      const {selectMonthFirstDay,selectMonthLastDay,month}=v;
      this.countLoading=true
      const firstDay=this.$moment(selectMonthFirstDay).format('YYYY-MM-DD HH:mm:ss')
      const lastDay=this.$moment(selectMonthLastDay).format('YYYY-MM-DD HH:mm:ss')
      Promise.all([this.$post((this.baseURL + this.site.releaseTimesCount),{
        startTime:firstDay,
        endTime:lastDay
      },true)]).then(res=>{
        this.countLoading=false
        const allList=res.map(i=>Object.entries(i.object).filter(([,num])=>typeof num==='number'))?.[0]||[]
        const pro=allList.filter(([k])=>k.includes('pro')) // 生产数据集合
        const uat=allList.filter(([k])=>k.includes('uat')) // 预发数据集合
        const countBIBPro=pro.find(([k])=>k.includes('BIB'))[1]||0// 生产数据集合
        const countDCPro=pro.find(([k])=>k.includes('DC'))[1]||0// 生产数据集合
        const countZFPro=pro.find(([k])=>k.includes('ZF'))[1]||0// 生产数据集合
        const countBIBUat=uat.find(([k])=>k.includes('BIB'))[1]||0// 预发数据集合
        const countDCUat=uat.find(([k])=>k.includes('DC'))[1]||0// 预发数据集合
        const countZFUat=uat.find(([k])=>k.includes('ZF'))[1]||0// 预发数据集合

        const countCWUat=uat.find(([k])=>k.includes('CW'))[1]||0// 预发数据集合
        const countCWPro=pro.find(([k])=>k.includes('CW'))[1]||0// 生产数据集合

        const countBIB=[countBIBUat,countBIBPro]
        const countDC=[countDCUat,countDCPro]
        const countZF=[countZFUat,countZFPro]
        const countCW=[countCWUat,countCWPro]

        const noData=countBIB.every(i=>!i)&&countDC.every(i=>!i)&&countZF.every(i=>!i)&&countCW.every(i=>!i)
        this.countEmpty=noData
        this.countData={   
          legendData:['DC组', 'ZF组','BIB组','CW组'],
          seriesData:[
          {
            name: 'DC组',
            type: 'bar',
            data: countDC,
            barWidth:20,
          },
          {
              name: 'ZF组',
              type: 'bar',
              data: countZF,
              barWidth:20,
          },
          {
              name: 'BIB组',
              type: 'bar',
              data:countBIB,
              barWidth:20,
          },
          {
              name: 'CW组',
              type: 'bar',
              data:countCW,
              barWidth:20,
          },
          ],xAxis:['预发','生产']}
        this.countLoading=false
      })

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
<style lang="scss">
.biao_ti{
  // background: white;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #606266;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
}
.card-bottom{
  display: grid;
  padding-bottom: 0 !important;

  ::v-deep{
    .el-row{
      height: 100%;
      .el-col-12{
       height: 100% !important;  
      }
    }
  }
}
.last{
  margin-bottom: 10px;
}
</style>