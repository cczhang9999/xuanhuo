<template>
	<main class="work_time">
		<!-- TODO: 头部选项 -->
		<div class="filter-container card-search">
			<el-form size="small" label-position="top">
				<el-form-item label="时间范围：">
					<el-radio-group size="small" style="display: inline-block; margin-left: 12px;" v-model="opts.selTime">
						<el-radio label="1">
							按发起日期
							<el-date-picker size="small" style="width: (100% - 120px)" v-model="opts.startTime" type="daterange" start-placeholder="开始起始日期" end-placeholder="开始终止日期" value-format="yyyy-MM-dd" :picker-options="pickerOptions">
							</el-date-picker>
						</el-radio>
						<el-radio label="2">
							按结束日期
							<el-date-picker size="small" style="width: (100% - 120px)" v-model="opts.endTime" type="daterange" start-placeholder="结束起始日期" end-placeholder="结束终止日期" value-format="yyyy-MM-dd" :picker-options="pickerOptions">
							</el-date-picker>
						</el-radio>
					</el-radio-group>
				</el-form-item>
				<el-form-item label="所属流程：">
					<el-radio-group size="small" style="display: inline-block; margin-left: 12px; width: 700px;" v-model="opts.processType">
						<el-radio-button label="">
							全部
						</el-radio-button>
						<el-radio-button label="yanFaGongDanShenPi">
							运维需求工单流程
						</el-radio-button>
						<el-radio-button label="dbaZhuGongDanShenPi">
							DBA组需求工单流程
						</el-radio-button>
					</el-radio-group>
				</el-form-item>
				<el-form-item label="当前状态：">
					<el-radio-group size="small" style="display: inline-block; margin-left: 12px; width: 700px;" v-model="opts.currentStatus">
						<el-radio-button label="">
							全部
						</el-radio-button>
						<el-radio-button label="0">
							审批中
						</el-radio-button>
						<el-radio-button label="3">
							人工结束
						</el-radio-button>
						<el-radio-button label="1">
							自动结束
						</el-radio-button>
						<el-radio-button label="2">
							强制结束
						</el-radio-button>
					</el-radio-group>
				</el-form-item>
				<el-form-item label="超时统计：">
					<el-radio-group size="small" style="display: inline-block; margin-left: 12px; width: 700px;" v-model="opts.statisticStatus">
						<el-radio-button label="">
							全部
						</el-radio-button>
						<el-radio-button label="1">
							正常
						</el-radio-button>
						<el-radio-button label="2">
							超时
						</el-radio-button>
					</el-radio-group>
				</el-form-item>
				<el-form-item>
					<el-input size="small" placeholder="请输入响应人" v-model="opts.responseUser" clearable>
						<template slot="prepend">响应人查询</template>
					</el-input>
					<el-input class="filter-item" size="small" placeholder="请输入处理人" v-model="opts.processUser" clearable>
						<template slot="prepend">处理人查询</template>
					</el-input>
				</el-form-item>
			</el-form>
			<el-row :gutter="24" style="margin-top: 10px">
				<el-col :span="2">&nbsp;</el-col>
				<el-col :span="3">
					<el-button @click="() => { this.clearOpt(); }">清空</el-button>
				</el-col>
				<el-col :span="3">
					<el-button :loading="load.find" type="primary" @click="() => { this.optFind(); }">查询</el-button>
				</el-col>
				<el-col :span="3">
					<el-button :loading="load.import" type="primary" @click="() => { this.importOptFind(); }">导出</el-button>
				</el-col>
			</el-row>
		</div>

		<!-- 数据列表 -->
		<el-table v-loading="load.data" :data="datas" stripe border :header-cell-style="tableBgColor" size="medium">
			<el-table-column align="left" prop="procInstId" label="编号" :formatter="procIdFormat" width="">
			</el-table-column>
			<el-table-column align="left" label="所属流程" width="">
				<template slot-scope="scope">
					<div class="project-Cycle">
						{{scope.row.type == 'yanFaGongDanShenPi' ? '运维需求工单流程' : (scope.row.type == 'dbaZhuGongDanShenPi' ? 'DBA组需求工单流程' : scope.row.type)}}
					</div>
				</template>
			</el-table-column>
			<el-table-column align="left" label="发起时间" width="">
				<template slot-scope="scope">
					{{scope.row.startTime | gmtToNor}}
				</template>
			</el-table-column>
			<el-table-column align="left" label="期望时间" width="">
				<template slot-scope="scope">
					{{scope.row.releaseTime | gmtToNor}}
				</template>
			</el-table-column>
			<el-table-column align="left" prop="responseUser" label="响应人" width=""></el-table-column>
			<el-table-column align="left" label="响应时间" width="">
				<template slot-scope="scope">
					{{scope.row.responseTime | gmtToNor}}
				</template>
			</el-table-column>
			<el-table-column align="left" prop="processUser" label="处理人" width=""></el-table-column>
			<el-table-column align="left" label="预计完成时间" width="">
				<template slot-scope="scope">
					{{scope.row.planTime | gmtToNor}}
				</template>
			</el-table-column>
			<el-table-column align="left" label="处理完成时间" width="">
				<template slot-scope="scope">
					{{scope.row.processDoneTime | gmtToNor}}
				</template>
			</el-table-column>
			<el-table-column align="left" label="结束时间" width="">
				<template slot-scope="scope">
					{{scope.row.endTime | gmtToNor}}
				</template>
			</el-table-column>
			<el-table-column align="left" prop="responseOutTime" label="响应耗时" width=""></el-table-column>
			<el-table-column align="left" prop="processOutTime" label="处理耗时" width=""></el-table-column>
			<el-table-column align="left" prop="receptionTime" label="验收耗时" width=""></el-table-column>
			<el-table-column align="left" prop="totalOutTime" label="总耗时" width=""></el-table-column>
			<el-table-column align="left" label="当前状态" width="">
				<template slot-scope="scope">
					<div class="project-Cycle">
						<el-tag v-if="scope.row.endType == '0'" size="small" effect="dark">审批中</el-tag>
						<el-tag v-else-if="scope.row.endType == '1'" size="small" type="success" effect="dark">自动结束</el-tag>
						<el-tag v-else-if="scope.row.endType == '2'" size="small" type="danger" effect="dark">强制结束</el-tag>
						<el-tag v-else-if="scope.row.endType == '3'" size="small" type="warning" effect="dark">人工结束</el-tag>
						<el-tag v-else size="small">{{scope.row.endType}}</el-tag>
					</div>
				</template>
			</el-table-column>
			<el-table-column align="left" prop="outTime" label="超时统计" width=""></el-table-column>
		</el-table>
		<footer class="footer clearfix">
			<div class="pagination">
				<el-pagination background @size-change="changePagerSize" @current-change="changePagerPage"
				:page-sizes="[10, 20, 50, 100]" :page-size="pager.size" :current-page="pager.page" layout="total, sizes, prev, pager, next, jumper"
				:total="pager.total">
				</el-pagination>
			</div>
		</footer>

	</main>
</template>

<script>
import moment from 'moment';
import style from "@/styles/variables.scss";

export default {
	data: function () {
		return {
			tableBgColor: { // 表头颜色 2021-11-05
				background: style.black,
				color: style.white,
				fontWeight: 700
			},
			pickerOptions: { // 时间选择器
				// firstDayOfWeek: '1', // 周一第一天，在范围下可能有bug
				shortcuts: [{
					text: '今天',
					onClick(picker) {
						const end = new Date();
						const start = new Date();
						picker.$emit('pick', [start, end]);
					}
				}, {
					text: '昨天',
					onClick(picker) {
						const end = new Date();
						const start = new Date();
						end.setTime(start.getTime() - 3600 * 1000 * 24);
						start.setTime(start.getTime() - 3600 * 1000 * 24);
						picker.$emit('pick', [start, end]);
					}
				}, {
					text: '本周',
					onClick(picker) {
						const end = new Date();
						// const start = new Date();
						// start.setTime(start.getTime() - 3600 * 1000 * 24 * 6);
						const start = moment();
						if (start.day() === 0) {
							start.add(-1, 'week');
						}
						start.weekday(1);
						picker.$emit('pick', [start.toDate(), end]);
					}
				}, {
					text: '上周',
					onClick(picker) {
						// const end = new Date();
						// const start = new Date();
						// end.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
						// start.setTime(start.getTime() - 3600 * 1000 * 24 * 13);
						const start = moment();
						if (start.day() === 0) {
							start.add(-2, 'week');
						} else {
							start.add(-1, 'week');
						}
						start.weekday(1);
						const end = moment();
						if (end.day() === 0) {
							end.add(-2, 'week');
						} else {
							end.add(-1, 'week');
						}
						end.weekday(7);
						picker.$emit('pick', [start.toDate(), end.toDate()]);
					}
				}, {
					text: '本月',
					onClick(picker) {
						const end = new Date();
						const start = moment().date(1).toDate();
						picker.$emit('pick', [start, end]);
					}
				}, {
					text: '上月',
					onClick(picker) {
						// const end = new Date();
						// const start = new Date();
						// end.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
						// if (end.getDate() !== end.getDate()) {
						// 	if (end.getMonth() === 1) {
						// 		// 2月不处理
						// 	} else {
						// 		end.setTime(end.getTime() - 3600 * 1000 * 24);
						// 	}
						// }
						// start.setTime(end.getTime() - 3600 * 1000 * 24 * 30);
						// if (start.getDate() === end.getDate()) {
						// 	start.setTime(start.getTime() + 3600 * 1000 * 24);
						// }
						const start = moment();
						start.add(-1, 'month');
						start.date(1);
						const end = moment();
						end.date(1);
						end.add(-1, 'day');
						picker.$emit('pick', [start.toDate(), end.toDate()]);
					}
				},]
			},
			opts: { // 头部选项
				selTime: '1', // 时间选项
				startTime: '', // 发起时间;默认最近45天，格式：yyyy-MM-dd HH:mm:ss
				endTime: '', // 结束时间;默认最近45天，格式：yyyy-MM-dd HH:mm:ss
				processType:'', // 所属流程；全部：空； 运维需求工单流程：yanFaGongDanShenPi；DBA组需求工单流程：dbaZhuGongDanShenPi
				currentStatus: '', // 当前状态；0：审批中；1：自动结束；2：强制结束；3：人工结束
				statisticStatus: '', // 超时统计；全部：空； 1：正常； 2：超时
				responseUser: '', // 响应人查询
				processUser: '', // 处理人查询
			},
			req: { // 上次请求条件
				url: '', //
				params: {},
			},
			pager: { // 分页信息
				page: 1,
				size: 20,
				total: 0,
			},
			load: { // 加载状态控制
				find: false, // 查询
				import: false, // 加载
				data: false, // 数据表
			},
			datas: [ // 数据列表
			],
		};
	},
	created() {
		// console.log('aaa 0 - ', moment().get('weekday'));
		// console.log('aaa 1 - ', moment().format('YYYY-MM-DD'));
		// // 设置周一为一周第一天
		// moment().isoWeekday(1);
		// // console.log('aaa 1 - ', moment().toDate());
		// console.log('aaa 3 - ', moment().weekday());
		// console.log('aaa 3 - ', moment().get('weekday'));
		// console.log('aaa 3 - ', moment().isoWeek());
		// // console.log('aaa 3 - ', moment().weekday());
		// // console.log('aaa 2 - ', moment().add(-1, 'week').toDate());
		// console.log('aaa 2 - ', moment().add(-1, 'week').format('YYYY-MM-DD'));
		// console.log('aaa 3 - ', moment().isoWeekday(1).weekday(1).format('YYYY-MM-DD'));
		// console.log('aaa 4 - ', moment().isoWeekday(1).weekday(7).format('YYYY-MM-DD'));
	},
	mounted() {
		this.init();
	},
	methods: {
		/**
		 * 初始化
		 * add 2021-10-24
		 */
		init () {
			const params = {};
			let now = new Date();
			let bDate = moment().add(-45, 'days');
			params.startTimeEnd = moment(now).format('YYYY-MM-DD') + ' 23:59:59';
			params.startTimeBegin = moment(bDate).format('YYYY-MM-DD') + ' 00:00:00';
			this.req = {
				params: params,
			};
			this.reqData();
		},
		/**
		 * 清空条件
		 * add 2021-10-24
		 */
		clearOpt() {
			// console.log(` clearOpt ... `);
			const opts = this.opts;
			opts.selTime = '1';
			opts.startTime = [];
			opts.endTime = [];
			opts.processType = '';
			opts.currentStatus = '';
			opts.statisticStatus = '';
			opts.responseUser = '';
			opts.processUser = '';
		}, // clearOpt
		/**
		 * 进行条件查询
		 * add 2021-10-24
		 */
		optFind() {
			// console.log(` optFind ... `);
			const params = this.getParams();
			if (!params) {
				return;
			}
			this.pager.page = 1;
			this.req = {
				params: params,
			};
			this.load.find = true;
			this.reqData();
		}, // optFind
		/**
		 * 进行条件查询结果导出
		 * add 2021-10-24
		 */
		importOptFind() {
			// console.log(` importOptFind ... `);
			const params = this.getParams();
			if (!params) {
				return;
			}
			this.pager.page = 1;
			this.req = {
				params: params,
			};
			this.load.import = true;
			this.reqExecl();
		}, // importOptFind

		/**
		 * 得到请求条件
		 * add 2021-10-24
		 */
		getParams() {
			// console.log(` getParams ... `);
			const opts = this.opts;
			// console.log("opts ... ", opts);
			const params = {};
			switch (opts.selTime) {
				case '1': 
					let sTimes = opts.startTime;
					if (!sTimes || !sTimes.length) {
        				this.$message.warning('请有效选择时间...');
						return;
					}
					params.startTimeBegin = sTimes[0] + ' 00:00:00';
					params.startTimeEnd = sTimes[1] + ' 23:59:59';
					break;
				case '2': 
					let eTimes = opts.endTime;
					if (!eTimes || !eTimes.length) {
        				this.$message.warning('请有效选择时间...');
						return;
					}
					params.endTimeBegin = eTimes[0] + ' 00:00:00';
					params.endTimeEnd = eTimes[1] + ' 23:59:59';
					break;
				default: 
        			this.$message.warning('请有效选择时间...');
				return;
			}
			if (opts.processType) {
				params.processType = opts.processType;
			}
			if (opts.currentStatus) {
				params.currentStatus = opts.currentStatus;
			}
			if (opts.statisticStatus) {
				params.statisticStatus = opts.statisticStatus;
			}
			if (opts.responseUser) {
				params.responseUser = opts.responseUser;
			}
			if (opts.processUser) {
				params.processUser = opts.processUser;
			}
			return params;
		}, // getParams
		changePagerSize (size) {
			// console.log(' 1 handleSizeChange ... ', size);
			this.pager.size = size;
			this.reqData();
		}, // changePagerSize
		changePagerPage (page) {
			// console.log(' 2 handleCurrentChange ... ', page);
			this.pager.page = page;
			this.reqData();
		}, // changePagerPage
		/**
		 * 进行数据请求
		 * add 2021-10-24
		 */
		reqData() {
			const url = this.baseURL + this.site.static.workTime;
			// console.log(` reqData [${url}] ... `, this.req.params);
			const that = this;
			that.load.data = true;
			that.$post(url,{...that.req.params, page: this.pager.page, size: this.pager.size}).then((res) => {
				// console.log('bak  reqData ...', res);
				if (res.data && res.data.content) {
					that.datas = res.data.content;
					that.pager.total = res.data.totalElements;
				} else if (res.msg) {
        			that.$message.warning(res.msg);
				} else {
        			that.$message.error(`未知问题，请联系[${this.req.url}]后端...`);
				}
				if (that.load.find) {
					that.load.find = false;
				}
				that.load.data = false;
			}).catch((err) => {
				if (that.load.find) {
					that.load.find = false;
				}
				that.load.data = false;
				that.$message.warning(err);
			});
		}, // reqData
		/**
		 * 请求文件
		 * add 2021-10-24
		 */
		reqExecl() {
			const url = this.baseURL + this.site.static.importWorkTime;
			// console.log(` reqExecl [${url}] ... `, this.req.params);
			const that = this;
			// return 
			that.$postdown(url, that.req.params).then((res) => {
				// console.log('bak  reqExecl ...', res);
				let d = new Date();
				let name = '工时表_' + moment(d).format('YYYYMMDDHHmmssSSS');
				that.downloadExcel(res, name);
				that.load.import = false;
			}).catch((err) => {
				that.load.import = false;
				that.$message.warning(err);
			});
		}, // reqData
		/**
		 *  解析下载文件
		 * add 2021-10-24
		 */
		downloadExcel(res, name) {
			const blob = new Blob([res], { type: "blob" });
			const elink = document.createElement("a");
			elink.download = name + '.xlsx';
			elink.style.display = "none";
			elink.href = URL.createObjectURL(blob);
			document.body.appendChild(elink);
			elink.click();
			URL.revokeObjectURL(elink.href);
			document.body.removeChild(elink);
		}, // downloadExcel
		/**
		 * 流程ID格式化
		 * add 2021-11-05
		 */
		procIdFormat(data, col, val, ind) {
			if (val) {
        		return val.slice(-6);
			} else {
				return '';
			}
		}, // downloadExcel
	}, // methods
	filters: {
		/**
		 * 标准时间格式转一版时间格式
		 * add 2021-10-15
		 */
		gmtToNor(val) {
			// 2021-10-08T15:50:00+08:00
			// 2021-10-24T12:44:17.692+0800
			if (!val || val.length !== 28) {
				return val;
			}
			let bak = val.substring(0, 10) + ' ' + val.substring(11, 19);
			return bak;
		}, // filters.gmtToNor
	}, // filters
};
</script>
<style lang="css">
.work_time .el-form-item__content {
	width: calc(100% - 80px) !important;
}
.work_time .el-form-item .el-form-item__content {
	display: inline-block;
}
.work_time .el-form .el-form-item__label {
	padding-top: 10px;
}
.work_time .el-form-item .el-radio-button {
	/* margin-right: 24px;
	border: 1px solid #DCDFE6; */
}
.work_time .el-form-item .el-input {
	width: 320px;
	margin-right: 24px;
}
</style>