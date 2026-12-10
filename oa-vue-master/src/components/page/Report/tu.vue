<template>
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
</template>

<script>
import style from "@/styles/variables.scss";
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

		init() {
			this.getData();
		}, // init

		getData() {
			console.log(` tubiao getData ... `);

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
					if (obj.auditWeek) {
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
					if (obj.auditMonth) {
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


					if (obj.confirmWeek) {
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
					if (obj.confirmMonth) {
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

					if (obj.platformWeek) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.platformWeek) {
							xAxis.push(k);
							sd.push(obj.platformWeek[k]);
						}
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
					if (obj.platformMonth) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.platformMonth) {
							xAxis.push(k);
							sd.push(obj.platformMonth[k]);
						}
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

					if (obj.categoryWeek) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.categoryWeek) {
							xAxis.push(k);
							sd.push(obj.categoryWeek[k]);
						}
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
					if (obj.categoryMonth) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.categoryMonth) {
							xAxis.push(k);
							sd.push(obj.categoryMonth[k]);
						}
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


					if (obj.auditOptWeek) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.auditOptWeek) {
							xAxis.push(k);
							sd.push(obj.auditOptWeek[k]);
						}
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
					if (obj.auditOptMonth) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.auditOptMonth) {
							xAxis.push(k);
							sd.push(obj.auditOptMonth[k]);
						}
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


					if (obj.confirmOptWeek) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.confirmOptWeek) {
							xAxis.push(k);
							sd.push(obj.confirmOptWeek[k]);
						}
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
					if (obj.confirmOptMonth) {
						let legend = [ '任务数' ];
						let xAxis = [];
						let series = [];
						let sd = [];
						for (let k in obj.confirmOptMonth) {
							xAxis.push(k);
							sd.push(obj.confirmOptMonth[k]);
						}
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

		showChartShenpiW() {
			console.log(` showChartShenpiW ... `);

			var chartDom = document.getElementById('r_t_sp_w');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
				align: 'left',
				verticalAlign: 'middle',
				position: 'insideBottom',
				distance: 15,
				// onChange: function () {
				// 	const labelOption = {
				// 		rotate: app.config.rotate,
				// 		align: app.config.align,
				// 		verticalAlign: app.config.verticalAlign,
				// 		position: app.config.position,
				// 		distance: app.config.distance
				// 	};
				// 	myChart.setOption({
				// 		series: [
				// 			{
				// 				label: labelOption
				// 			},
				// 			{
				// 				label: labelOption
				// 			},
				// 			{
				// 				label: labelOption
				// 			},
				// 			{
				// 				label: labelOption
				// 			}
				// 		]
				// 	});
				// }
			};
			const labelOption = {
				show: true,
				position: app.config.position,
				distance: app.config.distance,
				align: app.config.align,
				verticalAlign: app.config.verticalAlign,
				rotate: app.config.rotate,
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.shenpi_w };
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
					text: '运维审批组(周)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					// data: [ '上周', '本周' ],
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						// data: [ '平均用时', '超时率' ],
						data: oData.xAxis,
					}
				],
				yAxis: [
					{
						type: 'value'
					}
				],
				series: oData.series,
				// series: [
				// 	{
				// 		name: '上周',
				// 		type: 'bar',
				// 		// barGap: 0,
				// 		label: labelOption,
				// 		emphasis: {
				// 			focus: 'series'
				// 		},
				// 		data: [4.8, 1.8]
				// 	},
				// 	{
				// 		name: '本周',
				// 		type: 'bar',
				// 		label: labelOption,
				// 		emphasis: {
				// 			focus: 'series'
				// 		},
				// 		data: [5, 2]
				// 	},
				// ]
			};

			option && myChart.setOption(option);
		}, // showChartShenpiW
		showChartShenpiM() {
			console.log(` showChartShenpiM ... `);

			var chartDom = document.getElementById('r_t_sp_m');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.shenpi_m };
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
					text: '运维审批组(月)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					// data: [ '上周', '本周' ],
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						// data: [ '平均用时', '超时率' ],
						data: oData.xAxis,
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
		}, // showChartShenpiM

		showChartQuerenW() {
			console.log(` showChartQuerenW ... `);

			var chartDom = document.getElementById('r_t_qr_w');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.queren_w };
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
					text: '运维确认完成(周)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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
		}, // showChartQuerenW
		showChartQuerenM() {
			console.log(` showChartQuerenM ... `);

			var chartDom = document.getElementById('r_t_qr_m');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.queren_m };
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
					text: '运维确认完成(月)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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
		}, // showChartQuerenM

		showChartPingtaiW() {
			console.log(` showChartPingtaiW ... `);

			var chartDom = document.getElementById('r_t_pt_w');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.pingtai_w };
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
					text: '平台(周)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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
		}, // showChartPingtaiW
		showChartPingtaiM() {
			console.log(` showChartPingtaiM ... `);

			var chartDom = document.getElementById('r_t_pt_m');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.pingtai_m };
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
					text: '平台(月)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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
		}, // showChartPingtaiM

		showChartXuqiuW() {
			console.log(` showChartXuqiuW ... `);
			// TODO:

			var chartDom = document.getElementById('r_t_xq_w');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.xuqiu_w };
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
					text: '需求类别(周)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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
		}, // showChartXuqiuW
		showChartXuqiuM() {
			console.log(` showChartXuqiuM ... `);
			// TODO:

			var chartDom = document.getElementById('r_t_xq_m');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.xuqiu_m };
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
					text: '需求类别(月)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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

		}, // showChartXuqiuM

		showChartShenpiRenW() {
			console.log(` showChartShenpiRenW ... `);
			// TODO:

			var chartDom = document.getElementById('r_t_spr_w');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.shenpiren_w };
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
					text: '运维审批组(周)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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

		}, // showChartShenpiRenW
		showChartShenpiRenM() {
			console.log(` showChartShenpiRenM ... `);
			// TODO:

			var chartDom = document.getElementById('r_t_spr_m');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.shenpiren_m };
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
					text: '运维审批组(月)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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

		}, // showChartShenpiRenM

		showChartQuerenRenW() {
			console.log(` showChartQuerenRenW ... `);
			// TODO:

			var chartDom = document.getElementById('r_t_qrr_w');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.querenren_w };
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
					text: '运维确认完成(周)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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

		}, // showChartQuerenRenW
		showChartQuerenRenM() {
			console.log(` showChartQuerenRenM ... `);
			// TODO:

			var chartDom = document.getElementById('r_t_qrr_m');
			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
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
				rotate: 90,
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
				formatter: '{c}  {name|{a}}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};

			let oData = { ...this.data.querenren_m };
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
					text: '运维确认完成(月)',
				},
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: oData.legend,
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar', 'stack'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						axisTick: { show: false },
						data: oData.xAxis,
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

		}, // showChartQuerenRenM

	}, // methods
};
</script>

<style lang="scss" scoped>
#rep_tu {
	.r_t_row {
		// height: 120px;
		padding: 0 32px;
		display: flex;
		.r_t_r_col {
			flex: 1;
			margin: 8px 8px;
			height: 360px;
			border: 1px #ccc solid;
		}
	}

}
</style>
