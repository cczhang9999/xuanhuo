<template>
	<div id="stat_proc_node">
		<div class="filter-container card-search">
			<el-row :gutter="24">
				<el-col :span="14">
					<!-- 时间范围 -->
					<el-date-picker style="margin-left:24px;" type="daterange" class="select-width" range-separator="至" start-placeholder="起始日期" end-placeholder="截止日期" v-model="sels.rdate" size="small" align="right" :clearable="false" @change="(val)=>this.changeDateRange(val)"></el-date-picker>
					<!-- 固定时间范围 -->
					<el-radio-group style="margin-left:24px;" v-model="sels.dayrange" size="medium" @change="(val)=>this.changeDateRangeRadio(val)">
						<!-- <el-radio-button label="0">开发测试用</el-radio-button> -->
						<!-- <el-radio-button label="1">昨天</el-radio-button> -->
						<el-radio-button label="6">今日</el-radio-button>
						<el-radio-button label="2">本周</el-radio-button>
						<el-radio-button label="4">本月</el-radio-button>
						<el-radio-button label="5">上月</el-radio-button>
					</el-radio-group>
				</el-col>
				<el-col :span="7">
					<el-select class="el-col-item" size="small" v-model="sels.modelKeys" filterable clearable placeholder="选择单一流程查看" @change="changeModel">
						<el-option v-for="item in data.procs" :key="item.value" :label="item.label" :value="item.value"></el-option>
					</el-select>
					<!-- <div style="width:10px;height:10px;overflow:hidden;"></div> -->
				</el-col>
				<el-col :span="3">
					<!-- process_node_conf_btn -->
					<el-button v-if="this.authButtons.process_node_conf_btn" style="float:right;" type="primary" plain size="small" @click="showConf()">节点访问配置</el-button>
				</el-col>
			</el-row>
		</div>
		
		<el-table v-loading="loading.list" :data="data.list" stripe border :header-cell-style="tableBgColor" size="medium">
			<!-- <el-table-column align="center" prop="modelName" label="流程"  >
			</el-table-column>
			<el-table-column align="center" prop="taskName" label="节点"  >
			</el-table-column> -->
			<el-table-column align="center" prop="userName" label="人员">
			</el-table-column>
			<el-table-column align="center" prop="approvalCount" label="次数">
			</el-table-column>
			<el-table-column align="center" label="详情">
				<template slot-scope="scope">
					<el-link type="info" @click="showDetail(scope.row)">查看详情</el-link>
				</template>
			</el-table-column>
		</el-table>
		<footer class="footer clearfix">
			<el-pagination background @size-change="changeListSize" @current-change="changeListPage" :page-sizes="pager.list.sizes" :page-size="pager.list.size" :current-page="pager.list.page" :total="pager.list.total" layout="total, sizes, prev, pager, next, jumper">
			</el-pagination>
		</footer>
		<el-drawer :title="sels.detUser + '操作节点列表'" :visible.sync="show.detail" size="55%" direction="rtl">
			<el-table v-loading="loading.details" :data="data.details" stripe border :header-cell-style="tableBgColor" size="medium">
				<el-table-column align="center" prop="processTitle" label="流程标题">
					<template slot-scope="scope">
						<el-popover placement="top-start" width="360" trigger="hover" :content="scope.row.processTitle">
							<div slot="reference" class="proc_tit">{{scope.row.processTitle}}</div>
						</el-popover>
					</template>
				</el-table-column>
				<el-table-column align="center" prop="modelName" label="流程类型">
				</el-table-column>
				<el-table-column align="center" prop="taskName" label="节点">
				</el-table-column>
				<el-table-column align="center" prop="operateTime" label="操作时间">
				</el-table-column>
			</el-table>
			<footer class="footer clearfix">
				<el-pagination background @size-change="changeDetailSize" @current-change="changeDetailPage" :page-sizes="pager.detail.sizes" :page-size="pager.detail.size" :current-page="pager.detail.page" :total="pager.detail.total" layout="total, sizes, prev, pager, next, jumper">
				</el-pagination>
			</footer>
		</el-drawer>
		<!-- 权限配置弹窗 -->
		<el-dialog title="访问统计流程节点配置" class="domain_dialog" :visible.sync="show.conf">
			<el-tree style="height:460px;overflow-y:scroll;" :data="data.nodes" ref="nodeTree" show-checkbox node-key="id" :current-node-key="sels.nodes" :default-checked-keys="data.initNodes" :default-expand-all="true"></el-tree>
			<div slot="footer" class="dialog-footer">
				<el-button size="small" type="info" icon="el-icon-close" @click="show.conf = false;">取 消</el-button>
				<el-button size="small" type="primary" icon="el-icon-check" @click="submitConf()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
import style from "@/styles/variables.scss";

export default {
	data() {
		return {
			tableBgColor: {
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			sels: { // 请求参数
				rdate: [], // 时间范围
				modelKeys: '', // 被选择节点
				dayrange: '', // 时间范围radio
				startTime: '',
				endTime: '',
				nodes: '', // 被选中的节点
				detUser: '', // 谁的详情
				detUserId: '', // 谁（ID）的详情
			},
			pager: { // 分页信息
				list: {
					sizes: [15, 30, 50, 100],
					page: 1,
					size: 15,
					total: 0,
				},
				detail: {
					sizes: [15, 30, 50, 100],
					page: 1,
					size: 15,
					total: 0,
				},
			},
			data: { // 全局数据相关
				procs: [],
				list: [], // 主列表数据
				details: [], // 用户详情列表数据
				nodes: [], // 节点列表
				initNodes: [], // 初始化选中节点
				loading: false,
			},
			loading: { // 加载状态相关
				list: true,
				details: true,
			},
			show: { // 弹窗等相关
				conf: false,
				detail: false,
			},
			authButtons: { // 按钮权限集合
			},
		};
	},
	created() {
		let userData = JSON.parse(sessionStorage.getItem('user'))
		let buttons = {};
		userData.buttons.forEach(e => {
			buttons[e.code] = true;
		})
		this.authButtons = buttons;
	},
	mounted() {
		this.initProc();
		// this.getList();
		this.sels.dayrange = '4';
		this.changeDateRangeRadio('4'); // 默认本月
	}, // mounted
	methods: {
		initProc() {
			const that = this;
			const url = this.baseURL + this.site.modelListn;
			const nodes = [];
			that.$get(url).then((res) => {
				console.log(` ... showConf [${url}] ... `, res);
				if (res.code === 0 && res.object) {
					const procs = [];
					res.object.forEach((d)=>{
						let proc = {
							value: d.key,
							label: d.name,
						};
						procs.push(proc);
					});
					that.data.procs = procs;
				}
			});
		}, // initProc
		/**
		 * 变更日期范围
		 * add 2021-10-31
		 */
		changeDateRange(val) {
			// console.log(` in changeDateRange .. `, val);
			this.sels.startTime = this.$moment(new Date(val[0])).format('YYYY-MM-DD');
			this.sels.endTime = this.$moment(new Date(val[1])).format('YYYY-MM-DD');
			// console.log(JSON.stringify(this.formData));
			this.sels.dayrange = '';
			this.getList();
		}, // changeDateRange
		/**
		 * 变更日期范围单选
		 * add 2021-10-31
		 */
		changeDateRangeRadio(val) {
			// console.log(` in changeDateRangeRadio .. `, val);
			const day = new Date();
			let baseDay = this.$moment(day);
			let sdate = '';
			let edate = '';
			switch(val) {
				case '1': // 昨天
					baseDay.add(-1, 'day');
					sdate = baseDay.format('YYYY-MM-DD');
					edate = baseDay.format('YYYY-MM-DD');
					break;
				case '2': // 本周
					edate = baseDay.format('YYYY-MM-DD');
					if (baseDay.day() === 0) {
						baseDay.add(-1, 'week');
					}
					baseDay.weekday(1);
					sdate = baseDay.format('YYYY-MM-DD');
					break;
				case '3': // 上周
					if (baseDay.day() === 0) {
						baseDay.add(-2, 'week');
					} else {
						baseDay.add(-1, 'week');
					}
					baseDay.weekday(1);
					sdate = baseDay.format('YYYY-MM-DD');
					baseDay.weekday(7);
					edate = baseDay.format('YYYY-MM-DD');
					break;
				case '4': // 本月
					edate = baseDay.format('YYYY-MM-DD');
					baseDay.date(1)
					sdate = baseDay.format('YYYY-MM-DD');
					break;
				case '5': // 上月
					baseDay.date(1);
					baseDay.add(-1, 'day');
					edate = baseDay.format('YYYY-MM-DD');
					baseDay.date(1);
					sdate = baseDay.format('YYYY-MM-DD');
					break;
				case '6': // 今日
					sdate = baseDay.format('YYYY-MM-DD');
					edate = baseDay.format('YYYY-MM-DD');
					break;
			}
			this.sels.startTime = sdate;
			this.sels.endTime = edate;
			this.sels.rdate = [sdate, edate];
			this.getList();
		}, // changeDateRangeRadio
		changeModel() {
			this.getList();
		}, // changeModel
		getList() {
			console.log(` getList ... `);
			const that = this;
			const url = this.baseURL + this.site.static.processOperator;
			const params = {
			};
			// 设置条件
			// let req = {};
			if (this.sels.startTime && this.sels.endTime) {
				params.startTime = this.sels.startTime + ' 00:00:00';
				params.endTime = this.sels.endTime + ' 23:59:59';
			}
			if (this.sels.modelKeys) {
				params.modelKey = this.sels.modelKeys;
			}
			// if (Object.keys(req).length) {
			// 	params.req = req;
			// }
			// 设置分页
			// params.pageNumber = this.pager.page;
			// params.pageSize = this.pager.size;
			params.page = this.pager.list.page;
			params.size = this.pager.list.size;
			that.loading.list = true;
			that.$get(url, params).then((res) => {
				console.log(` ... getList [${url}] ... `, res);
				if (res.code === 0 && res.object && res.object.content) {
					that.data.list = res.object.content;
					that.pager.list.total = res.object.totalElements;
				} else {
					that.pager.list.total = 0;
					that.pager.list.page = 1;
				}
				that.loading.list = false;
			});
		}, // getList
		// changeListPager(pager) {
		// 	console.log(` changeListPager [${pager}] ... `);
		// 	this.getList();
		// }, // changeListPager
		changeListSize(size) {
			console.log(` changeListSize [${size}] ... `);
			this.pager.list.size = size;
			this.getList();
		}, // changeListSize
		changeListPage(page) {
			console.log(` changeListPage [${page}] ... `);
			this.pager.list.page = page;
			this.getList();
		}, // changeListPage
		showDetail(data) {
			console.log(` showDetail ... `, data);
// detUser: '', // 谁的详情
// detUserId: '', // 谁（ID）的详情
// userId: "2502"
// userName: "jshaaland"
			this.sels.detUser = data.userName;
			this.sels.detUserId = data.userId;
			this.getUserDetail();
			this.show.detail = true;
		}, // showDetail
		getUserDetail() {
			console.log(` getUserDetail ... `);
			const that = this;
			const url = this.baseURL + this.site.static.processUserOperator
;
			const params = {
			};
			// 设置条件
			// let req = {};
			if (this.sels.startTime && this.sels.endTime) {
				params.startTime = this.sels.startTime + ' 00:00:00';
				params.endTime = this.sels.endTime + ' 23:59:59';
			}
			if (this.sels.modelKeys) {
				params.modelKey = this.sels.modelKeys;
			}
			params.userId = this.sels.detUserId;
			// if (Object.keys(req).length) {
			// 	params.req = req;
			// }
			// 设置分页
			// params.pageNumber = this.pager.page;
			// params.pageSize = this.pager.size;
			params.page = this.pager.detail.page;
			params.size = this.pager.detail.size;
			that.loading.details = true;
			that.$get(url, params).then((res) => {
				console.log(` ... getList [${url}] ... `, res);
				if (res.code === 0 && res.object && res.object.content) {
					// res.object.content.forEach((d)=>{
					// 	d.processTitle = 'lsdflsdjkfjsldjfkjsdljfsdfjsdlflsdfjswer决定了富士康的解放螺丝钉解放立刻集散地时刻提防立刻集散地立刻发酵饲料雕刻技法';
					// });
					that.data.details = res.object.content;
					that.pager.detail.total = res.object.totalElements;
				} else {
					that.pager.detail.total = 0;
					that.pager.detail.page = 1;
				}
				that.loading.details = false;
			});
		}, // getUserDetail
		changeDetailSize(size) {
			console.log(` changeDetailSize [${size}] ... `);
			this.pager.detail.size = size;
			this.getUserDetail();
		}, // changeDetailSize
		changeDetailPage(page) {
			console.log(` changeDetailPage [${page}] ... `);
			this.pager.detail.page = page;
			this.getUserDetail();
		}, // changeDetailPage
		/**
		 * 节点访问配置
		 * 2022-06-14
		 */
		showConf() {
			console.log(` showConf ... `);
			const that = this;
			const url = this.baseURL + this.site.static.processNodeTree;
			const nodes = [];
			const loading = this.$loading({
				lock: true,
				text: '加载配置数据ing...',
				spinner: 'el-icon-loading',
				background: 'rgba(0, 0, 0, 0.3)'
			});
			setTimeout(() => {
				loading.close();
			}, 3000); // 正常时间应不到2s
			that.$get(url).then((res) => {
				console.log(` ... showConf [${url}] ... `, res);
				if (res.code === 0 && res.object) {
					const nodes = [];
					const initNodes = [];
					res.object.forEach((d)=>{
						let chdn = [];
						let cate = {
							id: d.key,
							label: d.name,
							children: chdn,
						};
						nodes.push(cate);
						if (d.mainFlowElements && d.mainFlowElements.length) {
							d.mainFlowElements.forEach((e)=>{
								let node = {
									id: d.key + '::' + e.id,
									label: e.name,
									proc: d.key,
									node: e.id,
								}
								chdn.push(node);
								if (e.statisticAssign) {
									initNodes.push(d.key + '::' + e.id);
								}
							});
						}
						if (d.subFlowElements && d.subFlowElements.length) {
							d.subFlowElements.forEach((e)=>{
								let node = {
									id: d.key + '::' + e.id,
									label: e.name,
									proc: d.key,
									node: e.id,
								}
								chdn.push(node);
								if (e.statisticAssign) {
									initNodes.push(d.key + '::' + e.id);
								}
							});
						}
						if (d.subNodes && Object.keys(d.subNodes).length) {
							for (let snKey in d.subNodes) {
								let snVal = d.subNodes[snKey];
								let snArr = [];
								let cdVal = undefined;
								for (let cdInd in chdn) {
									cdVal = chdn[cdInd];
									if (cdVal.label !== snKey) {
										cdVal = undefined;
										continue;
									}
									break;
								}
								snVal.forEach((sne) => {
									snArr.push({
										id: d.key + '::' + sne.id,
										label: sne.name,
										proc: d.key,
										node: sne.id,
									});
									if (sne.statisticAssign) {
										initNodes.push(d.key + '::' + sne.id);
									}
								});
								if (cdVal) {
									cdVal.children = snArr;
								} else {
									cdVal = {
										id: d.key + '::' + snKey,
										label: snKey,
										children: snArr,
									};
									chdn.push(cdVal);
								}
								break;
							}
						}
					});
					that.data.nodes = nodes;
					that.data.initNodes = initNodes;
					that.show.conf = true;
					loading.close();
				}
			});
		}, // showConf
		/**
		 * 节点访问统计修改
		 * 2022-06-15
		 */
		submitConf() {
			console.log(` submitConf [${this.sels.nodes}] ... `);
			const that = this;
			const nodes = this.$refs.nodeTree.getCheckedNodes();
			console.log(nodes);
			const selObj = {};
			nodes.forEach((d)=>{
				if (!d.proc || !d.node) {
					return;
				}
				let proc = selObj[d.proc];
				if (!proc) {
					selObj[d.proc] = [];
					proc = selObj[d.proc];
				}
				proc.push(d.node);
			});
			console.log(` submitConf selObj ... `, selObj);
			const conts = [];
			for (let key in selObj) {
				let c = key + ':' + selObj[key].join(':');
				conts.push(c);
			}
			console.log(` submitConf conts [${JSON.stringify(conts)}] ... `);
			const url = this.baseURL + this.site.static.processNodeConf;
			that.$postNoQS(url, conts).then((res) => {
				console.log(` ... submitConf [${url}] ... `, res);
				if (res.code === 0) {
					that.$message.success(res.msg);
					that.show.conf = false;
					that.getList();
				} else {
					that.$message.error(res.msg);
				}
			});
		}, // submitConf

	}, // methods
};
</script>

<style lang="scss" scoped>
#stat_proc_node {
	.proc_tit {
		min-height: 24px;
		max-height: 48px;
		line-height: 24px;
		text-overflow: ellipsis;
		overflow: hidden;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		display: -moz-box;
		-moz-line-clamp: 2;
		-moz-box-orient: vertical;
	}
}
</style>
