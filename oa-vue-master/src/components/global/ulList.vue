<template>
    <div>
        <ul class="ul-list">
            <li v-for="(li,i) in ulData" :key="li" :class="i===active?'active':''" @click="click(i)">{{ li }}</li>
        </ul>
        <div class="ul-day">
            <el-slider
                v-model="days"
                :min="min"
                :max="max"
                range
                @change="changeSlider"
                show-stops
                >
            </el-slider>
        </div>
    </div>
</template>

<script>
import moment from 'moment'
export default {
    props:{
        ulData:{
            default:()=>[]
        },
        active:{
            type:Number,
            required:true
        },
        selectYear:{
            type:Number,
        }
    },
    data(){
        return {
            days:[],
            max:0,
            min:0,
        }
    },
    methods:{
        changeSlider(x){
            const [min,max]=x
            // this.$emit('eventTouch',{min,max})     
        },
        click(month){
            this.$emit('eventTouch',{month})
        },
    },
    watch:{
        selectYear(v){
            const time=v+'-'+(this.active+1)
            const days=moment(time).daysInMonth()
            this.min=1;
            this.max=days
            this.days=[1,days]
        },
        active(v){
            const time=this.selectYear+'-'+(v+1)
            const days=moment(time).daysInMonth()
            this.min=1;
            this.max=days
            this.days=[1,days]
        },
    },
    mounted(){
        const selectTime=this.selectYear+''+(this.active+1)
        const days=moment(selectTime).daysInMonth()
        this.min=1;
        this.max=days
        this.days=[1,days]
    }

}
</script>

<style lang="scss" scoped>
    .ul-list{
        display: grid;
        grid-template-columns: repeat(12,auto);
        li{
            cursor: pointer;
            text-align: center;
            border-bottom: 1px solid #E7E7E7;
        }
        .active{
            &::after{
                display: flex;
                content:'';
                width:80%;
                height: 2px;
                background: #0052D9;
                margin: auto;
            }
        }
    }
    .ul-day{
        height: 20px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        &>div{
            margin-left: 20px;
            flex: 1;
        }
        ::v-deep{
            // .el-slider__button-wrapper{
            //     height: 10px;
            // }
            // .el-slider__runway{
            //     height: 10px;
            //     width: 100%;
            // }
            // .el-slider__stop{
            //     height: 10px;
            //     width: 10px;
            // }
            // .el-slider__button{
            //     height: 10px;
            //     width: 10px;
            // }
        }
    }

</style>
