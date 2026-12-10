<template>
  <section> 
    <div class="card-sort card-bottom">
      <el-row :gutter="10">
        <el-col :span="24" style="height: 100%;">
          <Zoom :getThis="this" ref="zoom" :userList="userData"></Zoom>
        </el-col>
      </el-row>
      <el-row :gutter="10" style="margin-top: 10px;">
      <el-col :span="24" style="height: 100%;">
        <TableX  :getThis="this" :title="countPublic" @ajax="getList"  :charData="chartData"></TableX>
      </el-col>
    </el-row>
    </div>
  </section>
</template>

<script>
import chart from './chart.vue';
import Zoom from './zoom.vue';
import TableX from './table.vue';

export default {
  name: "dashboard",
  data() {
    return {
      firstDay:'',
      lastDay:'',
      countPublic:{text: '工作量统计', },
      chartData:[],
      userData:[],
      tableData:[],
      allList:[]
    };
  },
  components: {
    chart,
    Zoom,
    TableX
  },
 async mounted() {
      const month=this.$moment().month()
      const currentMonthDays= this.$moment().set('month',month).daysInMonth()
      const currentYear= this.$moment().get('year');
      const currentMonthFirstDay=((currentYear+'-'+(+(month)+1)+'-'+1+' '+'00:00:00'))
      const currentMonthLastDay=(currentYear+'-'+(+(month)+1)+'-'+currentMonthDays+' '+'23:59:59')
      this.firstDay=currentMonthFirstDay
      this.lastDay=currentMonthLastDay
      const data=await this.$get(this.baseURL + this.site.userAllList)
      this.userData = data.object;
      this.getList({firstDay: currentMonthFirstDay, lastDay: currentMonthLastDay})
  },
  methods: {
    async getList({firstDay,lastDay}){
      // 分组获取
      const nenwList=[]
      const groups= await this.$refs.zoom.query()
      for (const group of groups) {
       const user=  group.workloadUserEntityList.map(x=>({userName:x.userName,userId:x.userId}))
        const {object}=await this.$post(this.baseURL + this.site.static.workloadStatistics,{startDate:firstDay,endDate:lastDay,groupIdList:[group.groupId]
        },true)||{}
        const userJob=object[group.groupName]
        for (const ele of user) {
          const job=userJob[ele.userName]
          const resultJob=[]
          for (const key in job) {
            if (Object.prototype.hasOwnProperty.call(job, key)) {
              resultJob.push({name:key,num:job[key]})
            }
          }
          ele.jobChildren=resultJob
          ele.jobCount=resultJob.reduce((init,item)=>init+=item.num,0)
        }
        nenwList.push({name:group.groupName,user})
      }
      this.chartData =nenwList
    },
    async query(){
            const data=await this.$get(this.baseURL + this.site.static.workGetStatistics)
            this.tableData=data.object
        }
  },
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
<style lang="scss" scoped>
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

</style>