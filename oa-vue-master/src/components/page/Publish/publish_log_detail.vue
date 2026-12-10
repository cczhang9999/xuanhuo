<template>
  <div class="app-container" style="margin:0px">
    <div style="display:flex">
      <div class="build-trace-container position-relative prepend-top-default" style="flex:auto;padding-right:290px">
        <div class="top-bar sidebar-expanded">
          <div class="controllers float-right">
            <div title="滚动到顶部" class="controllers-buttons">
              <el-button icon="el-icon-bottom" style="padding: 4px 7px;" @click="onbottom" size="mini"></el-button>
            </div>
            <div title="滚动到底部" class="controllers-buttons">
              <el-button style="padding: 4px 7px;" icon="el-icon-top" @click="ontop" size="mini"></el-button>
            </div>
          </div>
        </div>
        <code data-qa-selector="job_log_content" id="job_content" class="job-log d-block">

          <div class="js-line log-line" v-for="(item,ind) in list" :key="ind">
            <a class="gl-link d-inline-block text-right line-number flex-shrink-0">{{ind+1}}</a>
            <span class="ws-pre-wrap">{{item}}</span>
          </div>

          <!-- <div class="js-line log-line">
            <a id="L2" class="gl-link d-inline-block text-right line-number flex-shrink-0">53</a>
            <span class="ws-pre-wrap term-fg-yellow">WARN</span>
            <span class="ws-pre-wrap" v-html="mode_data.log"></span>
          </div>

          <div class="js-line log-line">
            <a id="L52" class="gl-link d-inline-block text-right line-number flex-shrink-0">54</a>
            <span class="ws-pre-wrap term-fg-cyan">INFO</span>
            <span class="ws-pre-wrap">[0026] Running: [/bin/sh -c npminstall] </span>
          </div> -->
          <el-tooltip v-if="sels.more" class="item" effect="light" content="点击尝试加载更多" placement="top">
            <div class="js-log-animation loader-animation pt-3 pl-3" v-if="sels.more" @click="getLogInfo">
              <div class="dot"></div>
              <div class="dot"></div>
              <div class="dot"></div>
            </div>
          </el-tooltip>
        </code>
      </div>
      <div>
        <div class="right_box">
          <div class="block d-flex flex-nowrap align-items-center">
            <h4 class="my-0 mr-2 text-break-word">{{job_name}}</h4>
            <div v-if="info.detail.environment" class="flex-grow-1 flex-shrink-0 text-right">
              <!-- <el-button type="primary" plain size="small" @click="handleUpdate()">重试</el-button> -->
            </div>
          </div>
          <div class="right_block">
            <p class="build-detail-row js-job-duration">
              <span class="font-weight-bold">操作时间:</span>
              {{info.detail.startTime}}</p>
            <p class="build-detail-row js-job-duration">
              <span class="font-weight-bold">耗时:</span>
              {{info.detail.useTime}}秒</p>
            <p class="build-detail-row js-job-duration">
              <span class="font-weight-bold">操作人:</span>
              {{info.detail.operator}}</p>
            <p class="build-detail-row js-job-duration">
              <span class="font-weight-bold">发布说明:</span>
              {{info.detail.remark ? info.detail.remark : '-'}}</p>
            <template v-for="(item,ind) in info.detail.params">
              <p class="build-detail-row js-job-duration" :key="ind">
                <span class="font-weight-bold">{{ind}}:</span>
                {{item}}
              </p>
            </template>
          </div>
          <div class="right_block">
            <p class="build-detail-row js-job-duration">
              <span class="font-weight-bold">状态:</span>
              <template v-if="info.detail.publishStatus === 'SUCCESS'">
                <el-tooltip class="item" effect="dark" content="成功" placement="top-start">
                  <el-button type="success" size="mini" icon="el-icon-check" circle></el-button>
                </el-tooltip>
              </template>
              <template v-else-if="info.detail.publishStatus === 'ABORTED'">
                <el-tooltip class="item" effect="dark" content="终止" placement="top-start">
                  <el-button type="warning" size="mini" icon="el-icon-minus" circle></el-button>
                </el-tooltip>
              </template>
              <template v-else-if="info.detail.publishStatus === 'FAILURE'">
                <el-tooltip class="item" effect="dark" content="失败" placement="top-start">
                  <el-button type="danger" size="mini" icon="el-icon-close" circle></el-button>
                </el-tooltip>
              </template>
              <template v-else>
                <el-tooltip class="item" effect="dark" content="发布中" placement="top-start">
                  <el-button type="primary" :loading="true" size="mini" circle></el-button>
                </el-tooltip>
              </template>
            </p>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script>

import { getSocket } from '@/utils/webSocket'

export default {

  data() {
    return {
      wsid: 0, // 对应ws请求id标识 add 2022-02-21
      list: [],
      mode_data: {},
      job_name: '',
      show: true,
      sels: {
        id: '',
        uid: 0,
        buffInd: 0, // 再次获取，开始的位置
        more: false, // 是否还有更多
      },
      info: { // 页面非列表显示数据 
        detail: {},
      },
      list: [],
    }
  },
  created() {
    const that = this;
    that.wsid = new Date().getTime(); // add 2022-02-21
    this.sels.uid = JSON.parse(sessionStorage.getItem("user")).user.id; 
    this.wsSocket = getSocket(that.publish3execWS, {wsid:that.wsid}, (data, ws) => {
      // let info = data.data
      // console.log(`getSocket`, data);
      if (data && data.data) {
        if (data.wsId && data.ts && (data.wsId === data.ts + '')) {

        } else {
          // 非有效数据不处理
          return ;
        }
        try {
          let obj = JSON.parse(data.data);
          if (obj && obj.bizType === 'JENKINS_PUBLISH_LOG' && obj.data) {
            if (obj.toUser === this.sels.uid && obj.bizKey === this.sels.id + '') {
// consoleLog: "[2022-02-18T13:11:55.945Z] to_cmdb 没有再打包端自定义application_name 尝试从apollo中读取application_name\r\n[2022-02-18T13:11:56.221Z] to_cmdb 未获取到 application_name 设置application_name为job_name\r\n[2022-02-18T13:11:56.497Z] to_cmdb 未获取到 ServicePort 不监测Consul 发布\r\n[2022-02-18T13:11:56.515Z] to_cmdb 开始更新 zy-nph-bmh-fat-app-all-01\r\n[2022-02-18T13:13:22.609Z] to_cmdb  发布完成\r\n"
// currentBufferSize: 55915
// hasMoreData: false
              if (obj.data.consoleLog) {
                // if (obj.data.currentBufferSize === that.sels.buffInd) {
                //   // TODO: 为了后端容错，暂定认为是与之前同一数据
                //   return;
                // }
                let info = obj.data.consoleLog;
                let infos = info.split("\n")
                if (infos[infos.length - 1] == '') {
                  infos.pop()
                }
                // console.log(infos)
                that.list = that.list.concat(infos)
                that.$nextTick(() => {
                  let dom = document.getElementById('job_content')
                  dom.scrollTop = dom.scrollHeight;
                })
                that.sels.more = obj.data.hasMoreData;
                that.sels.buffInd = obj.data.currentBufferSize;
              }
            }
          }
        } catch (e) {
          console.log(`err getSocket bak ... `, e);
        }
      }
    });
      if (this.$route.query.id) {
      this.sels.id = this.$route.query.id;
      this.getLogInfo();
      this.getLogDetail();
    } else {
      this.mode_data = null
    }
  },
  methods: {
    /**
     * 得到日志信息
     * 2022-01-17
     */
    getLogInfo() {
      let params = {
        id: this.sels.id,
        bufferSize: this.sels.buffInd
      };
      const that = this;
      // params.bufferSize = parseInt(params.bufferSize / 2);publishDetail
        this.$get(this.baseURL + this.site.publish.publishDetailLog , params).then((res)=>{
        console.log(` bak getLogInfo res ... `, res);
        if (res && res.data) {
          if (res.data.consoleLog) {
            let info = res.data.consoleLog;
            let infos = info.split("\n")
            if (infos[infos.length - 1] == '') {
              infos.pop()
            }
            // console.log(infos)
            this.list = this.list.concat(infos)
            this.$nextTick(() => {
              let dom = document.getElementById('job_content')
              dom.scrollTop = dom.scrollHeight;
            })
          }
          this.sels.more = res.data.hasMoreData;
          this.sels.buffInd = res.data.currentBufferSize;
          if (this.sels.more) {
            setTimeout(()=>{
              that.getLogInfo();
            },5000);
          }
        } else {
          setTimeout(()=>{
            that.getLogInfo();
          },5000);
        }
      });
    }, // getLogInfo
    /**
     * 得到日志详情
     * 2022-01-17
     */
    getLogDetail() {
       let params = {
        id: this.sels.id,
      };
      // params.bufferSize = parseInt(params.bufferSize / 2);
     this.$get(this.baseURL + this.site.publish.publishDetail,params).then((res)=>{
        console.log(` bak getLogDetail res ... `, res);
        if (res.data) {
          let params = {};
          if (res.data.buildParam) {
            params = JSON.parse(res.data.buildParam);
          }
          res.data.params = params;
          this.info.detail = res.data;
        }
      });
    }, // getLogInfo

    ontop() {
      let dom = document.getElementById('job_content')
      dom.scrollTop = 0
    },
    onbottom() {
      let dom = document.getElementById('job_content')
      dom.scrollTop = dom.scrollHeight;
    },
    // handleUpdate() {
    //   if (this.info.detail.environment === 'UAT') {
    //     this.$router.push({
    //       name: 'publish3_advance_operate',
    //       query: { data: JSON.stringify(this.info.detail) }
    //     })
    //   } else {
    //     this.$router.push({
    //       name: 'publish3_operate',
    //       query: { data: JSON.stringify(this.info.detail) }
    //     })
    //   }
    // }
  },
  mounted() {

  }
}
</script>
<style scoped>
.position-relative {
  position: relative !important;
}
.prepend-top-default {
  margin-top: 16px !important;
}
.top-bar {
  height: 35px;
  min-height: 35px;
  background: #fafafa;
  border: 1px solid #e5e5e5;
  color: #2e2e2e;
  padding: 0.5rem;
  position: -webkit-sticky;
  position: sticky;
  top: 50px;
}
.job-log {
  font-family: "Menlo", "DejaVu Sans Mono", "Liberation Mono", "Consolas",
    "Ubuntu Mono", "Courier New", "andale mono", "lucida console", monospace;
  padding: 8px 12px;
  margin: 0 0 8px;
  font-size: 13px;
  word-break: break-all;
  word-wrap: break-word;
  color: #fff;
  border-radius: 2px;
  min-height: 42px;
  max-height: 787px;
  overflow-y: auto;
  background-color: #111;
}
.d-block {
  display: block !important;
}
.log-line {
  padding: 1px 8px 1px 55px;
  min-height: 1.25rem;
}
.line-number {
  color: #777;
  padding: 0 8px;
  min-width: 50px;
  margin-left: -43px;
  padding-right: 1em;
  user-select: none;
}
.gl-link {
  font-size: 0.875rem;
  color: #1b69b6;
}
.text-right {
  text-align: right !important;
}
.flex-shrink-0 {
  flex-shrink: 0 !important;
}
.d-inline-block {
  display: inline-block !important;
}
.ws-pre-wrap {
  white-space: pre-wrap;
}
.log-line {
  padding: 1px 8px 1px 55px;
  min-height: 1.25rem;
}
.justify-content-between {
  justify-content: space-between !important;
}
.d-flex {
  display: flex !important;
}
.term-fg-l-cyan {
  color: #00bdbd;
}
.float-left {
  float: left !important;
}
.float-right {
  float: right !important;
}
.top-bar .controllers {
  display: flex;
  font-size: 15px;
  justify-content: center;
  align-items: center;
  align-self: baseline;
}
.top-bar .controllers .controllers-buttons {
  color: #2e2e2e;
  margin: 0 0.5rem;
}
.line-number:hover,
.line-number:active,
.line-number:visited {
  text-decoration: underline;
  color: #777;
}
.line-number {
  color: #777;
  padding: 0 8px;
  min-width: 50px;
  margin-left: -43px;
  padding-right: 1em;
  user-select: none;
}
.term-fg-cyan {
  color: #099;
}
.term-fg-yellow {
  color: #990;
}
.right_box {
  border-left: 1px solid #ccc;
  height: 100%;
  padding: 10px;
  position: fixed;
  top: 40px;
  bottom: 0;
  right: 0;
  background: #fafafa;
  overflow-y: auto;
  width: 290px;
}
.right-sidebar.build-sidebar .block {
  width: 100%;
  word-break: break-word;
}
.right-sidebar .block {
  padding: 16px 0;
  border-bottom: 1px solid #e8e8e8;
}
.align-items-center {
  align-items: center !important;
}
.flex-nowrap {
  flex-wrap: nowrap !important;
}
.text-break-word {
  word-break: break-all;
}
.text-right {
  text-align: right !important;
}
.flex-grow-1 {
  flex-grow: 1 !important;
}
.flex-shrink-0 {
  flex-shrink: 0 !important;
}
.mr-2,
.mx-2 {
  margin-right: 0.5rem !important;
}
.block {
  border-bottom: 1px solid #e8e8e8;
}
.loader-animation {
  position: relative;
  white-space: initial;
}
@keyframes blinking-dot {
  from {
    background: #fff;
  }

  to {
    background: #ccc;
  }
}
.loader-animation .dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin: auto auto 12px;
  border-radius: 50%;
  animation: blinking-dot 1s linear infinite;
  background: #fff;
}
.pt-3,
.py-3 {
  padding-top: 1rem !important;
}
.pl-3,
.px-3 {
  padding-left: 1rem !important;
}
.loader-animation .dot:nth-child(2) {
  animation-delay: 0.33s;
}
.loader-animation .dot:nth-child(3) {
  animation-delay: 0.66s;
}
.build-detail-row {
  margin: 0;
  margin-bottom: 5px;
}
.right_block {
  padding: 16px 0;
  border-bottom: 1px solid #e8e8e8;
  width: 250px;
  width: 100%;
  word-break: break-word;
  font-size: 14px;
}
.font-weight-bold {
  font-weight: 700 !important;
}
</style>