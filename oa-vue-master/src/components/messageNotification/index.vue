<template>
  <div class="notification">
    <div v-if="tableData.length>0">
      <div v-for="(item,index) in tableData" :key="index">
        <div class="notification__row">
          <svg-icon icon-class="代办" v-if="item.approvalType==0" class="notification__row__icon"
                    style="margin-left:2px"></svg-icon>
          <svg-icon icon-class="经办" v-else-if="item.approvalType==1" class="notification__row__icon"
                    style="margin-left:2px"></svg-icon>
          <svg-icon icon-class="bulb" v-else-if="item.approvalType==2" class="notification__row__icon"
                    style="margin-left:2px"></svg-icon>
          <div class="notification__row__text">
            <div class="notification__row__text__title">
              <div v-if="item.approvalType==0">
                <span :style="{color:'#EB7347'}">{{ item.createUser }}</span> 创建了 <span
                  :style="{color:'#D24D57'}">{{ item.procDefName }}</span>-<span
                  :style="{color:'#00CCFF'}">{{ item.taskName }}</span>
                节点任务
                <span :style="{color:'#6495ed'}">待审批</span>
              </div>
              <div v-else>
                <span :style="{color:'#EB7347'}">{{ item.createUser }}</span> 处理了 您<span
                  :style="{color:item.approvalType==1?'#99CC66':'#AEDD81'}">{{
                  item.approvalType == 1 ? '经办' : '申请'
                }}的</span><span
                  :style="{color:'#D24D57'}">{{ item.procDefName }}</span>-<span
                  :style="{color:'#00CCFF'}">{{ item.taskName }}</span>节点任务
              </div>
            </div>
            <div class="notification__row__text__subtitle">
              {{ item.createTime }}
              <el-tag size="mini">{{ item.approvalType == 0 ? '待办' : item.approvalType == 1 ? '经办' : '申请' }}</el-tag>
            </div>
          </div>
        </div>

      </div>
    </div>
    <div v-else class="notification__nocontent">
      <svg-icon icon-class="nocontent"></svg-icon>
    </div>
    <div class="notification__btn">
      <el-button class="notification__btn__see-more" @click="ingornAll" type="primary" size="small" plain
                 icon="el-icon-check">全部已读
      </el-button>
      <el-button class="notification__btn__see-more" @click="seemore" type="success" size="small" icon="el-icon-view"
                 plain>查看更多
      </el-button>
    </div>
    <!--    <el-empty description="没有消息"></el-empty>-->
  </div>
</template>

<script>
import bulb from "@/icons/svg/bulb.svg"
import CusSvg from "@/components/Svg";
import SvgIcon from '@/components/SvgIcon'//
import {getSocket} from '@/utils/webSocket'
import {mapState} from 'vuex'

export default {
  name: "notification",
  components: {
    CusSvg,
    SvgIcon
  },
  computed: {
    ...mapState({//等价于上面的写法
      ishavemessage: state => state.ishavemessage,
      ishavemessage1: state => state.ishavemessage1
    })
  },
  watch: {
    ishavemessage(newVal, oldVal) {
      this.getSaerch()
    },
    ishavemessage1(newVal, oldVal) {
      this.getSaerch()
    },
  },
  data() {
    return {
      timeout: null,
      total: 0,
      page: 1,
      limit: 3,
      tableData: [],
    };
  },

  mounted() {
    this.getSaerch();
  },
  methods: {
    seemore() {
      this.$router.push({
        name: "aotification",
      });
      this.$store.commit('changeclosevisiblemessage') // 关闭消息盒子
    },
    ingornAll() {
      const self = this
      self.$post(self.baseURL + self.site.notificationIgnoreAll)
          .then((res) => {
            if (res.code == 0) {
              self.getSaerch();
              self.$store.commit('changemessagecount')
            } else {
              self.$message.error(res.msg);
            }
          });
      this.$store.commit('changeclosevisiblemessage') // 关闭消息盒子
    },
    getSaerch() {
      this.loading = true;
      this.$get(this.baseURL + this.site.notificationPageList, {
        page: this.page,
        size: this.limit,
        ignored: "0",
      }).then((res) => {
        if (res.code == 0) {
          this.tableData = res.object.content;
          console.log("this.tableData ", this.tableData)
          this.total = res.object.totalElements;
          this.loading = false;
          this.$emit('ishave', this.total)
          if (res.object.content.length==0){
            this.$store.commit('changeclosevisiblemessage') // 关闭消息盒子
          }else{
            this.$store.commit('changeisvisiblemessage') // 打开消息盒子
          }
        }
      });
    },
    handleClick(tab, event) {
      console.log(tab, event);
    },
    debounce(fn, wait) {
      const that = this
      if (this.timeout !== null) clearTimeout(that.timeout)
      this.timeout = setTimeout(fn, wait)
    },
  },
  beforeDestroy() {
    if (this.wsSocket) {
      if (this.wsSocket.close) {
        this.wsSocket.close();
      }
      this.wsSocket = null;
    }
  },
  created() {
    const that = this;
    this.wsSocket = getSocket(that.execWS, {}, (data, ws) => {
      if (data && data.data) {
        try {
          let obj = JSON.parse(data.data);
          // console.log("objobjobjobjobjobjobjobjobjobjobjobjobjobjobjobjobj222",obj)
          if (obj && (obj.bizType === 'WS_CHECK')) {
            console.log("ping")
          } else if (obj && (obj.bizType === 'OA_ACTIVIT_APPROVAL') && obj.data) {
            // console.log("OA_ACTIVIT_APPROVAL,OA_ACTIVIT_APPROVAL2222222222222")
            this.debounce(()=>{
              this.getSaerch()
            },1000)
          } else if (obj && (obj.bizType === 'OA_ACTIVIT_APPROVAL_MSG_UPDATE') && obj.data) {
            console.log("更新~~~~")
            this.debounce(()=>{
              this.getSaerch()
            },3000)
          } else {
            this.debounce(()=>{
              this.getSaerch()
            },1000)
          }
        } catch (e) {
          console.log(e)
        }
      }
    });
  },
};
</script>

<style lang="scss" scoped>

.notification {
  height: 100%;
  //background-color: #F0F8FF;

  &__tab {
    height: 40px;
    margin-bottom: 5px;
  }

  &__nocontent {
    font-size: 200px;
    width: 400px;
    height: 300px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__btn {
    display: flex;
    align-items: center;

    &__see-more {
      width: 100%;
    }
  }


  &__row {
    height: 45px;
    border-bottom: 1px solid #eee;
    margin-bottom: 5px;
    white-space: nowrap;
    text-overflow: ellipsis;
    display: flex;
    align-items: start;

    &__icon {
      font-size: 36px;
    }

    &__text {

      display: flex;
      flex-direction: column;
      align-items: start;
      margin-left: 10px;

      &__title {
        font-size: 14px;
        font-weight: 500;
      }

      &__subtitle {
        font-size: 12px;
        color: #999;
      }
    }
  }

}

</style>
