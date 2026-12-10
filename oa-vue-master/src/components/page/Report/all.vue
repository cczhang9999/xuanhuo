<template>
	<div class="content-main">
		<div class="rep_tit">
			<el-button type="primary" size="medium" @click="()=>this.importOverviewData()">页面结果导出为PDF</el-button>
		</div>

		<div id="rep_all">
			<div id="rep_tu">
				<!-- 图表 -->
				<div class="r_t_row">
					<!-- 周月用时 -->
					<div class="r_t_r_col" id="r_t_sp_w">
						<template v-if="!data.shenpi_w">
							没有 运维审批组(周) 数据
						</template>
					</div>
					<div class="r_t_r_col" id="r_t_sp_m">
						<template v-if="!data.shenpi_m">
							没有 运维审批组(月) 数据
						</template>
					</div>
					<div class="r_t_r_col" id="r_t_qr_w">
						<template v-if="!data.queren_w">
							没有 运维确认完成(周) 数据
						</template>
					</div>
					<div class="r_t_r_col" id="r_t_qr_m">
						<template v-if="!data.queren_m">
							没有 运维确认完成(月) 数据
						</template>
					</div>
				</div>
				<div class="r_t_row">
					<!-- 平台 -->
					<div class="r_t_r_col" id="r_t_pt_w">
						<template v-if="!data.pingtai_w">
							没有 平台(周) 数据
						</template>
					</div>
					<div class="r_t_r_col" id="r_t_pt_m">
						<template v-if="!data.pingtai_m">
							没有 平台(月) 数据
						</template>
					</div>
				</div>
				<div class="r_t_row">
					<!-- 需求 -->
					<div class="r_t_r_col" id="r_t_xq_w">
						<template v-if="!data.xuqiu_w">
							没有 需求类别(周) 数据
						</template>
					</div>
					<div class="r_t_r_col" id="r_t_xq_m">
						<template v-if="!data.xuqiu_m">
							没有 需求类别(月) 数据
						</template>
					</div>
				</div>
				<div class="r_t_row">
					<!-- 审批人员 -->
					<div class="r_t_r_col" id="r_t_spr_w">
						<template v-if="!data.shenpiren_w">
							没有 运维审批组(周) 数据
						</template>
					</div>
					<div class="r_t_r_col" id="r_t_spr_m">
						<template v-if="!data.shenpiren_m">
							没有 运维审批组(月) 数据
						</template>
					</div>
				</div>
				<div class="r_t_row">
					<!-- 确认人员 -->
					<div class="r_t_r_col" id="r_t_qrr_w">
						<template v-if="!data.querenren_w">
							没有 运维确认完成(周) 数据
						</template>
					</div>
					<div class="r_t_r_col" id="r_t_qrr_m">
						<template v-if="!data.querenren_m">
							没有 运维确认完成(月) 数据
						</template>
					</div>
				</div>
			</div>
			
			<div id="rep_sp">
				<!-- 审批节点统计 -->
				<div class="table_tit">审批节点统计</div>
				<el-table style="margin: 64px auto 0;" :data="data.spList" :header-cell-style="tableBgColor" size="medium" stripe border>
					<el-table-column prop="node" label="节点" width="100" align="center"></el-table-column>
					<el-table-column label="周" align="center">
						<el-table-column prop="lastWeekAverageTime" label="上周平均用时 （分钟）" align="center"></el-table-column>
						<el-table-column prop="lastWeekOver" label="上周超时 （%）" align="center"></el-table-column>
						<el-table-column prop="weekAverageTime" label="本周平均用时 （分钟）" align="center"></el-table-column>
						<el-table-column prop="weekOver" label="本周超时 （%）" align="center"></el-table-column>
						<el-table-column prop="weekAuditRatio" label="周审批效率 （%）" align="center"></el-table-column>
						<el-table-column prop="weekOverRatio" label="周超时率 （%）" align="center"></el-table-column>
					</el-table-column>
					<el-table-column label="月" align="center">
						<el-table-column prop="lasMonthAverageTime" label="上月平均用时（分钟）" align="center"></el-table-column>
						<el-table-column prop="lasMonthOver" label="上月超时（%）" align="center"></el-table-column>
						<el-table-column prop="monthAverageTime" label="本月平均用时（分钟）" align="center"></el-table-column>
						<el-table-column prop="monthOver" label="本月超时（%）" align="center"></el-table-column>
						<el-table-column prop="monthAuditRatio" label="月审批效率（%）" align="center"></el-table-column>
						<el-table-column prop="monthOverRatio" label="月超时率（%）" align="center"></el-table-column>
					</el-table-column>
				</el-table>
			</div>
			
			<div id="rep_tpt">
				<!-- 本月超时流程 -->
				<div class="table_tit">本月超时流程</div>
				<el-table style="margin: 16px auto 0;" :data="data.tptList" :header-cell-style="tableBgColor" size="medium" stripe border>
					<el-table-column prop="processInstanceId" label="流程编号" width="200"></el-table-column>
					<el-table-column prop="title" label="流程标题"></el-table-column>
					<el-table-column prop="category" label="平台" width="80"></el-table-column>
					<el-table-column prop="department" label="需求类别" width="100"></el-table-column>
					<el-table-column prop="applyTime" label="申请时间" width="100"></el-table-column>
					<el-table-column prop="releaseTime" label="指定完成   时间" width="100"></el-table-column>
					<el-table-column prop="expectedTime" label="预计完成   时间" width="100"></el-table-column>
					<el-table-column prop="auditName" label="运维审批组 审批人" width="100"></el-table-column>
					<el-table-column prop="auditDate" label="运维审批组 审批时间" width="100"></el-table-column>
					<el-table-column prop="auditTime" label="审批用时 （分钟）" width="80"></el-table-column>
					<el-table-column prop="confirmName" label="运维确认 完成人" width="80"></el-table-column>
					<el-table-column prop="confirmDate" label="运维确认   完成时间" width="100"></el-table-column>
					<el-table-column prop="finishTime" label="完成用时 （分钟）" width="80"></el-table-column>
					<el-table-column prop="overTime" label="总超时 （分钟）" width="80"></el-table-column>
				</el-table>
			</div>
			<div id="rep_tpl">
				<!-- 上月超时流程 -->
				<div class="table_tit">上月超时流程</div>
				<el-table style="margin: 16px auto 0;" :data="data.tplList" :header-cell-style="tableBgColor" size="medium" stripe border>
					<el-table-column prop="processInstanceId" label="流程编号" width="200"></el-table-column>
					<el-table-column prop="title" label="流程标题"></el-table-column>
					<el-table-column prop="category" label="平台" width="80"></el-table-column>
					<el-table-column prop="department" label="需求类别" width="100"></el-table-column>
					<el-table-column prop="applyTime" label="申请时间" width="100"></el-table-column>
					<el-table-column prop="releaseTime" label="指定完成   时间" width="100"></el-table-column>
					<el-table-column prop="expectedTime" label="预计完成   时间" width="100"></el-table-column>
					<el-table-column prop="auditName" label="运维审批组 审批人" width="100"></el-table-column>
					<el-table-column prop="auditDate" label="运维审批组 审批时间" width="100"></el-table-column>
					<el-table-column prop="auditTime" label="审批用时 （分钟）" width="80"></el-table-column>
					<el-table-column prop="confirmName" label="运维确认 完成人" width="80"></el-table-column>
					<el-table-column prop="confirmDate" label="运维确认   完成时间" width="100"></el-table-column>
					<el-table-column prop="finishTime" label="完成用时 （分钟）" width="80"></el-table-column>
					<el-table-column prop="overTime" label="总超时 （分钟）" width="80"></el-table-column>
				</el-table>
			</div>
		</div>
	</div>
</template>

<script>
import style from "@/styles/variables.scss";
import { eleImportPDF } from '@/utils/pageToPDF';
import * as echarts from 'echarts';

export default {
	data() {
		return {
			tableBgColor: {
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			data: {
				shenpi_w: undefined,
				shenpi_m: undefined,
				queren_w: undefined,
				queren_m: undefined,
				pingtai_w: undefined,
				pingtai_m: undefined,
				xuqiu_w: undefined,
				xuqiu_m: undefined,
				shenpiren_w: undefined,
				shenpiren_m: undefined,
				querenren_w: undefined,
				querenren_m: undefined,
				spList: [], // 审批列表
				tptList: [], // 本月数据
				tplList: [], // 上月数据
			},
		};
	}, // data
	created() {
		console.log(` tubiao node created ... `);

	}, // created
	mounted() {
		console.log(` tubiao node mounted ... `);
		this.init();
	}, // mounted
	methods: {

		/**
		 * 当前条件，导出报表
		 * add 2023-12-04
		 */
		importOverviewData() {
			// console.log('importOverviewData ... ', eleImportPDF);

			let tarEle = document.getElementById('rep_all');
			eleImportPDF(tarEle, '运维工单报表_' + this.$moment(new Date()).format("YYYY-MM-DD"));
		}, // importOverviewData

		init() {
			this.getSpData();
			this.getTptData();
			this.getTplData();
			this.getTuData();
		}, // init

		getSpData() {
			console.log(` shenpi getSpData ... `);

			const that = this;
			const url = this.baseURL + this.site.report.shenpi;
			let params = {};
			that.$get(url, params).then((res) => {
				console.log(` shenpi data bak ${url} ... `, res);
				let datas = [];
				if (res && res.code === 0 && res.object) {
					let objs = res.object;
					if (objs.audit) {
						let d = { ...objs.audit };
						d.node = '运维审批';
						datas.push(d);
					}
					if (objs.confirm) {
						let d = { ...objs.confirm };
						d.node = '运维确认';
						datas.push(d);
					}
				}
				that.data.spList = datas;
			});
		}, // getSpData

		getTptData() {
			console.log(` timeout process this getTptData ... `);

			const that = this;
			const url = this.baseURL + this.site.report.thisMonth;
			let params = {};
			that.$get(url, params).then((res) => {
				console.log(` timeout process this data bak ${url} ... `, res);
				let datas = [];
				if (res && res.code === 0 && res.object) {
					datas = res.object;
				}
				that.data.tptList = datas;
			});
		}, // getTptData

		getTplData() {
			console.log(` timeout process last getTplData ... `);

			const that = this;
			const url = this.baseURL + this.site.report.lastMonth;
			let params = {};
			that.$get(url, params).then((res) => {
				console.log(` timeout process last data bak ${url} ... `, res);
				let datas = [];
				if (res && res.code === 0 && res.object) {
					datas = res.object;
				}
				that.data.tplList = datas;
			});
		}, // getTplData

		getTuData() {
			console.log(` tubiao getTuData ... `);

			const that = this;
			const url = this.baseURL + this.site.report.tuAll;
			let params = {};
			that.$get(url, params).then((res) => {
				console.log(` tubiao data bak ${url} ... `, res);
				let showChartShenpiW = false;
				let showChartShenpiM = false;
				let showChartQuerenW = false;
				let showChartQuerenM = false;
				let showChartPingtaiW = false;
				let showChartPingtaiM = false;
				let showChartXuqiuW = false;
				let showChartXuqiuM = false;
				let showChartShenpiRenW = false;
				let showChartShenpiRenM = false;
				let showChartQuerenRenW = false;
				let showChartQuerenRenM = false;
				if (res && res.code === 0 && res.object) {
					let obj = res.object;
					if (obj.auditWeek && Object.keys(obj.auditWeek).length > 0) {
						let legend = [ '上周', '本周' ];
						let xAxis = [ '平均用时', '超时率' ];
						let series = [{
								name: '上周',
								data: [ obj.auditWeek.lastAverageTime, obj.auditWeek.lastWeekOverTimeRatio ],
							},{
								name: '本周',
								data: [ obj.auditWeek.weekAverageTime, obj.auditWeek.weekOverTimeRatio ],
						},];
						that.data.shenpi_w = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartShenpiW = true;
					} else {
						that.data.shenpi_w = undefined;
					}
					if (obj.auditMonth && Object.keys(obj.auditMonth).length > 0) {
						let legend = [ '上月', '本月' ];
						let xAxis = [ '平均用时', '超时率' ];
						let series = [{
								name: '上月',
								data: [ obj.auditMonth.lastMonthAverageTime, obj.auditMonth.lastMonthWeekOverTimeRatio ],
							},{
								name: '本月',
								data: [ obj.auditMonth.monthAverageTime, obj.auditMonth.monthOverTimeRatio ],
						},];
						that.data.shenpi_m = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartShenpiM = true;
					} else {
						that.data.shenpi_m = undefined;
					}

					if (obj.confirmWeek && Object.keys(obj.confirmWeek).length > 0) {
						let legend = [ '上周', '本周' ];
						let xAxis = [ '平均用时', '超时率' ];
						let series = [{
								name: '上周',
								data: [ obj.confirmWeek.lastAverageTime, obj.confirmWeek.lastWeekOverTimeRatio ],
							},{
								name: '本周',
								data: [ obj.confirmWeek.weekAverageTime, obj.confirmWeek.weekOverTimeRatio ],
						},];
						that.data.queren_w = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartQuerenW = true;
					} else {
						that.data.queren_w = undefined;
					}
					if (obj.confirmMonth && Object.keys(obj.confirmMonth).length > 0) {
						let legend = [ '上月', '本月' ];
						let xAxis = [ '平均用时', '超时率' ];
						let series = [{
								name: '上月',
								data: [ obj.confirmMonth.lastMonthAverageTime, obj.confirmMonth.lastMonthWeekOverTimeRatio ],
							}, {
								name: '本月',
								data: [ obj.confirmMonth.monthAverageTime, obj.confirmMonth.monthOverTimeRatio ],
						},];
						that.data.queren_m = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartQuerenM = true;
					} else {
						that.data.queren_m = undefined;
					}

					if (obj.platformWeek && Object.keys(obj.platformWeek).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.platformWeek) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.platformWeek[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.pingtai_w = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartPingtaiW = true;
					} else {
						that.data.pingtai_w = undefined;
					}
					if (obj.platformMonth && Object.keys(obj.platformMonth).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.platformMonth) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.platformMonth[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.pingtai_m = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartPingtaiM = true;
					} else {
						that.data.pingtai_m = undefined;
					}

					if (obj.categoryWeek && Object.keys(obj.categoryWeek).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.categoryWeek) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.categoryWeek[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.xuqiu_w = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartXuqiuW = true;
					} else {
						that.data.xuqiu_w = undefined;
					}
					if (obj.categoryMonth && Object.keys(obj.categoryMonth).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.categoryMonth) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.categoryMonth[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.xuqiu_m = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartXuqiuM = true;
					} else {
						that.data.xuqiu_m = undefined;
					}

					if (obj.auditOptWeek && Object.keys(obj.auditOptWeek).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.auditOptWeek) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.auditOptWeek[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.shenpiren_w = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartShenpiRenW = true;
					} else {
						that.data.shenpiren_w = undefined;
					}
					if (obj.auditOptMonth && Object.keys(obj.auditOptMonth).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.auditOptMonth) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.auditOptMonth[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.shenpiren_m = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartShenpiRenM = true;
					} else {
						that.data.shenpiren_m = undefined;
					}

					if (obj.confirmOptWeek && Object.keys(obj.confirmOptWeek).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.confirmOptWeek) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.confirmOptWeek[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.querenren_w = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartQuerenRenW = true;
					} else {
						that.data.querenren_w = undefined;
					}
					if (obj.confirmOptMonth && Object.keys(obj.confirmOptMonth).length > 0) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						let sortArr = [];
						for (let k in obj.confirmOptMonth) {
							sortArr.push({
								k: k,
								v: parseFloat(obj.confirmOptMonth[k]),
							});
						}
						sortArr = sortArr.sort((a, b) => { return b.v - a.v});
						sortArr.forEach((s)=>{
							xAxis.push(s.k);
							sd.push(s.v);
						});
						series.push({
							name: '任务数',
							data: sd,
						});
						that.data.querenren_m = {
							legend: legend,
							xAxis: xAxis,
							series: series,
						};
						showChartQuerenRenM = true;
					} else {
						that.data.querenren_m = undefined;
					}
				}
				if (showChartShenpiW) {
					that.showChartShenpiW();
				}
				if (showChartShenpiM) {
					that.showChartShenpiM();
				}
				
				if (showChartQuerenW) {
					that.showChartQuerenW();
				}
				if (showChartQuerenM) {
					that.showChartQuerenM();
				}
				
				if (showChartPingtaiW) {
					that.showChartPingtaiW();
				}
				if (showChartPingtaiM) {
					that.showChartPingtaiM();
				}
				
				if (showChartXuqiuW) {
					that.showChartXuqiuW();
				}
				if (showChartXuqiuM) {
					that.showChartXuqiuM();
				}
				
				if (showChartShenpiRenW) {
					that.showChartShenpiRenW();
				}
				if (showChartShenpiRenM) {
					that.showChartShenpiRenM();
				}
				
				if (showChartQuerenRenW) {
					that.showChartQuerenRenW();
				}
				if (showChartQuerenRenM) {
					that.showChartQuerenRenM();
				}
			});
		},

		baseConfig(tit, chartDom, oData) {
			// console.log(` baseConfig [${tit}] ... `, oData);

			const myChart = echarts.init(chartDom);
			let option;
			let app = {};
			const posList = [
				'left',
				'right',
				'top',
				'bottom',
				'inside',
				'insideTop',
				'insideLeft',
				'insideRight',
				'insideBottom',
				'insideTopLeft',
				'insideTopRight',
				'insideBottomLeft',
				'insideBottomRight'
			];
			app.configParameters = {
				rotate: {
					min: -90,
					max: 90
				},
				align: {
					options: {
						left: 'left',
						center: 'center',
						right: 'right'
					}
				},
				verticalAlign: {
					options: {
						top: 'top',
						middle: 'middle',
						bottom: 'bottom'
					}
				},
				position: {
					options: posList.reduce(function (map, pos) {
						map[pos] = pos;
						return map;
					}, {})
				},
				distance: {
					min: 0,
					max: 100
				}
			};
			app.config = {
				rotate: 81,
				align: 'left',
				verticalAlign: 'middle',
				position: 'insideBottom',
				distance: 15,
			};
			const labelOption = {
				show: true,
				position: app.config.position,
				distance: app.config.distance,
				align: app.config.align,
				verticalAlign: app.config.verticalAlign,
				rotate: app.config.rotate,
				// formatter: '{c}  {name|{a}}',
				formatter: '{c}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};
			
			oData.series.forEach((e)=>{
				e.type = 'bar';
				e.label = labelOption;
				e.barWidth = '36px';
				e.emphasis = {
					focus: 'series'
				};
			});

			option = {
				title: {
					left: '16px',
					text: tit,
				},
				color: ['#5470c6','#91cc75','#fac858','#ee6666','#73c0de','#3ba272','#fc8452','#9a60b4','#ea7ccc'],
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					x: 'center',
					y: '32px',
					data: oData.legend,
				},
				grid: {
					top: '64px',
					bottom: '110px',
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						// dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						// axisTick: { show: false },
						data: oData.xAxis,
						datasetIndex: 1,
						axisLabel: {
							interval: 0, 
							rotate: 27,
						},
					}
				],
				yAxis: [
					{
						type: 'value'
					}
				],
				series: oData.series,
			};

			option && myChart.setOption(option);
		}, // baseConfig

		showChartShenpiW() {
			console.log(` showChartShenpiW ... `);

			const chartDom = document.getElementById('r_t_sp_w');

			let oData = { ...this.data.shenpi_w };

			this.baseConfig('运维审批组(周)', chartDom, oData);

		}, // showChartShenpiW
		showChartShenpiM() {
			console.log(` showChartShenpiM ... `);

			const chartDom = document.getElementById('r_t_sp_m');

			let oData = { ...this.data.shenpi_m };

			this.baseConfig('运维审批组(月)', chartDom, oData);

		}, // showChartShenpiM

		showChartQuerenW() {
			console.log(` showChartQuerenW ... `);

			const chartDom = document.getElementById('r_t_qr_w');

			let oData = { ...this.data.queren_w };

			this.baseConfig('运维确认完成(周)', chartDom, oData);

		}, // showChartQuerenW
		showChartQuerenM() {
			console.log(` showChartQuerenM ... `);

			const chartDom = document.getElementById('r_t_qr_m');

			let oData = { ...this.data.queren_m };

			this.baseConfig('运维确认完成(月)', chartDom, oData);

		}, // showChartQuerenM

		showChartPingtaiW() {
			console.log(` showChartPingtaiW ... `);

			const chartDom = document.getElementById('r_t_pt_w');

			let oData = { ...this.data.pingtai_w };

			this.baseConfig('平台(周)', chartDom, oData);

		}, // showChartPingtaiW
		showChartPingtaiM() {
			console.log(` showChartPingtaiM ... `);

			const chartDom = document.getElementById('r_t_pt_m');

			let oData = { ...this.data.pingtai_m };

			this.baseConfig('平台(月)', chartDom, oData);

		}, // showChartPingtaiM

		showChartXuqiuW() {
			console.log(` showChartXuqiuW ... `);

			const chartDom = document.getElementById('r_t_xq_w');

			let oData = { ...this.data.xuqiu_w };

			this.baseConfig('需求类别(周)', chartDom, oData);

		}, // showChartXuqiuW
		showChartXuqiuM() {
			console.log(` showChartXuqiuM ... `);

			const chartDom = document.getElementById('r_t_xq_m');

			let oData = { ...this.data.xuqiu_m };

			this.baseConfig('需求类别(月)', chartDom, oData);

		}, // showChartXuqiuM

		showChartShenpiRenW() {
			console.log(` showChartShenpiRenW ... `);

			const chartDom = document.getElementById('r_t_spr_w');

			let oData = { ...this.data.shenpiren_w };

			this.baseConfig('运维审批组(周)', chartDom, oData);

		}, // showChartShenpiRenW
		showChartShenpiRenM() {
			console.log(` showChartShenpiRenM ... `);

			const chartDom = document.getElementById('r_t_spr_m');

			let oData = { ...this.data.shenpiren_m };

			this.baseConfig('运维审批组(月)', chartDom, oData);

		}, // showChartShenpiRenM

		showChartQuerenRenW() {
			console.log(` showChartQuerenRenW ... `);

			const chartDom = document.getElementById('r_t_qrr_w');

			let oData = { ...this.data.querenren_w };

			this.baseConfig('运维确认完成(周)', chartDom, oData);

		}, // showChartQuerenRenW
		showChartQuerenRenM() {
			console.log(` showChartQuerenRenM ... `);

			const chartDom = document.getElementById('r_t_qrr_m');

			let oData = { ...this.data.querenren_m };

			this.baseConfig('运维确认完成(月)', chartDom, oData);

		}, // showChartQuerenRenM

	}, // methods
};
</script>

<style lang="scss" scoped>
.content-main {
	.rep_tit {
		margin: 8px 0;
		width: 100%;
		padding: 0 8px;
		display: flex;
		justify-content: flex-end;
	}
	.table_tit {
		margin: 36px 0 8px;
		font-size: 16px;
		font-weight: bold;
	}
}
#rep_tu {
	.r_t_row {
		// height: 120px;
		padding: 0 32px;
		display: flex;
		.r_t_r_col {
			flex: 1;
			margin: 8px 8px;
			height: 440px;
			border: 1px #ccc solid;
			display: flex;
			align-items: center;
			justify-content: center;
		}
	}

}
</style>
