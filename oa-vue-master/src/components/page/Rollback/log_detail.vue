<template>
  <div class="app-container" style="margin:0px">
    <div style="display:flex">
      <div class="build-trace-container position-relative prepend-top-default" style="flex:auto;">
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

          <div class="js-line log-line" v-for="(item, index) in list" :key="index">
            <a class="gl-link d-inline-block text-right line-number flex-shrink-0">{{index+1}}</a>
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
          <div class="js-log-animation loader-animation pt-3 pl-3" v-if="show">
            <div class="dot"></div>
            <div class="dot"></div>
            <div class="dot"></div>
          </div>
        </code>
      </div>
    </div>

  </div>
</template>

<script>
// import req from '@/apinew/rollback';

export default {
props: {
    mode_id: Number,
  },
  data() {
    return {
      list: [],
      mode_data: {},
      job_name: '',
      show: true,
    }
  },
  created() {
        console.log('获取参数')
		// let path = this.$route.fullPath
    //     this.mode_id = this.getparam("id",path)
      console.log(this.mode_id)
        this.getLogInfo();
    // if (this.$route.query.id) {
    //   this.mode_id = this.$route.query.id
    //   // this.mode_data = JSON.parse(this.$route.query.data.id)
    //   // console.log('created >> ' + this.mode_id)
    //   const that = this;
    //   req.rollbackReq.logDetail({ id: this.mode_id }).then(res => {
    //     // console.log('bak rollbackReq ... ', res);
    //     if (res && res.data) {
    //       let data = res.data;
    //       let lines = data.split('\r\n');
    //       // console.log(lines.join('\n'));
    //       // let infos = info.split("\n")
    //       // if (infos[infos.length - 1] == '') {
    //       //   infos.pop()
    //       // }
    //       // console.log(infos)
    //       that.list = that.list.concat(lines)
    //       that.$nextTick(() => {
    //         let dom = document.getElementById('job_content')
    //         dom.scrollTop = dom.scrollHeight;
    //         that.show = false;
    //       })
    //     }
    //   });

    // } else {
      
      this.mode_data = null
    // }
  },
  methods: {
	getLogInfo() {
			const that = this;

			that.$get(that.baseURL + that.site.rollbackDetailLog,{id:this.mode_id}).then((res)=>{
				console.log(` res ... `, res);
				if (res && res.code === 0 && res.object) {
					let bakRes = JSON.parse(res.object);
					console.log(` bakRes ... `, bakRes);
					if (bakRes.code === 0 && bakRes.data) {
					
							let info = bakRes.data;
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
						 this.show = false;
						// if (this.sels.more) {
						// 	setTimeout(()=>{
						// 		that.getLogInfo();
						// 	},5000);
						// }
					} else {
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
    ontop() {
      let dom = document.getElementById('job_content')
      dom.scrollTop = 0
    },
    onbottom() {
      let dom = document.getElementById('job_content')
      dom.scrollTop = dom.scrollHeight;
    },
    // handleUpdate() {
    //   this.$router.push({
    //     name: 'publish3_operate',
    //     query: { data: JSON.stringify(this.mode_data) }
    //   })
    // },
    
    getparam(key,path) {
			var reg = new RegExp(key +'=([^&]*)')
            let obj = path.match(new RegExp(reg))[1]
			return obj
		},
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
  max-height: calc(100vh - 180px);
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