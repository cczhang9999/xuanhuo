<template>
    <div class="box">
            <el-card>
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
                            <el-button type="primary" @click="rest" style="margin-left: 10px;">重置</el-button>
                            <el-tooltip  effect="dark" content="请先批量勾选组，然后导出" placement="top">
                                <el-button type="primary" @click="exportExcel">导出</el-button>
                            </el-tooltip>

                        </div>
                    </div>
                </div>
                <el-table
                v-loading="loading"
                border
                :header-cell-style="tableBgColor"
                :data="tableData"
                style="width: 100%">
                    <el-table-column
                        width="250px"
                        prop="name"
                        label="组名"
                        >
                    </el-table-column>
                    <el-table-column
                        prop="user"
                        label="用户名">
                        <template slot-scope="{row}">
                            <el-tooltip :key="b.userName" v-for="b in row.user" effect="dark" content="点击查看具体工作量" placement="top">
                                <el-badge :value="b.jobCount" class="item">
                                <el-tag @click="onClick(b)"  size="mini">{{b.userName}}</el-tag>
                            </el-badge>
                            </el-tooltip>
                            
                        </template>
                    </el-table-column>
                </el-table>
                <el-dialog
                    :title="displayInfo.name"
                    :visible.sync="dialogVisible"
                    width="30%"
                    >
                    <el-table
                        :data="displayInfo.data"
                        style="width: 100%"
                        show-summary
                        height="500"
                        >
                        <el-table-column
                            prop="name"
                            label="流程名称"
                            >
                        </el-table-column>
                        <el-table-column
                            prop="num"
                            label="数量">
                        </el-table-column>
                        </el-table>

                    <span slot="footer" class="dialog-footer">
                        <el-button @click="dialogVisible = false">取 消</el-button>
                        <el-button type="primary" @click="dialogVisible = false">确 定</el-button>
                    </span>
                </el-dialog>
            </el-card>
    </div>
</template>

<script>
import style from "@/styles/variables.scss";
export default {
    props: {
        charData: {
            type: Array,
            default:()=> []
        },
        title:{
            type: Object,
            default:()=> {}
        },
        ajax:{
            type:()=>{},
        },
        getThis:{

        }
    },
    methods: {
       async exportExcel(){
            const list=this.getThis.$refs.zoom.checkedNames||[]
            const names=this.getThis.$refs.zoom.groupNames||[]
            if(!list.length) return this.$message.error('请先勾选组，然后批量导出');
            for (const element of list) {
                const name=names.find(nameX=>nameX.groupId===element)?.groupName
                const data=  await this.$getdown(this.baseURL + this.site.static.workexportStatistics,
                {startDate:this.getThis.firstDay,endDate:this.getThis.lastDay,groupId:element})
                this.downloadExcel(data,name+'工作量统计')
            }
        },
        downloadExcel(res, name='工作量统计') {
            const blob = new Blob([res], { type: "blob" });
            const elink = document.createElement("a");
            elink.download = name + '.xlsx';
            elink.style.display = "none";
            elink.href = URL.createObjectURL(blob);
            document.body.appendChild(elink);
            elink.click();
            URL.revokeObjectURL(elink.href);
            document.body.removeChild(elink);
        },
        onClick(b){
            this.dialogVisible=true
            this.displayInfo.name=b.userName
            this.displayInfo.data=b.jobChildren
        },
        changeSwitch(v){
            const [start,end]=v
            this.getThis.firstDay=start+' '+'00:00:00';
            this.getThis.lastDay=end+' '+'23:59:59';
            this.$emit('ajax',{firstDay:start+' '+'00:00:00',lastDay:end+' '+'23:59:59'})
        },
        rest(){
            this.v=[...this.vRange]
            const [start,end]=this.vRange
            this.getThis.firstDay=start+' '+'00:00:00';
            this.getThis.lastDay=end+' '+'23:59:59';
            this.$emit('ajax',{firstDay:start+' '+'00:00:00',lastDay:end+' '+'23:59:59'})
        },
        initChart() {
            this.tableData=this.charData
        },
    },
    data(){
        return {
            displayInfo:{
                name:'',
                data:[]
            },
            dialogVisible:false,
            loading:true,
            tableBgColor: { 
                background: style.black,
                color: style.white,
                fontWeight: 700
            },
            v:'',
            vRange:[],
            pickerOptions:{
                disabledDate:(picker)=> {
                    const [start,end]=this.vRange;
                    const current=this.$moment(picker).format('YYYY-MM-DD')
                    return this.$moment(end).isBefore(current)
                },
            },
            tableData: []
        }
    },
    mounted() {
        this.now= this.$moment()
        const currentYear= this.now.get('year');
        const currentMonth=this.now.month()+1
        const days=this.$moment(`${currentYear}-${currentMonth}-1`).daysInMonth()
        this.v=[`${currentYear}-${currentMonth}-1`,`${currentYear}-${currentMonth}-${days}`]
        this.vRange=[`${currentYear}-${currentMonth}-1`,`${currentYear}-${currentMonth}-${days}`]
        this.initChart();
    },
    watch: {
        charData(v){
            if(!v.length){
                this.loading=false
                this.tableData=v
            }else{
                this.loading=!v.length
                this.tableData=v
            }
        },
    },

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
        height:  800px;
    }
    ::v-deep{
            .el-card{
                height: 100% !important;
            }

  }
}
.item {
  margin-top: 10px;
  margin-right: 30px;
}
::v-deep{
        .el-card{
            .el-card__header{
                border-bottom: none !important;
            }
        }
        .el-table__row{
            height: 50px;
        }
  }

</style>
