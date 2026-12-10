<template>
	<div>
		<!-- 查询条件 -->
		<el-row style="margin-top:32px;padding:24px;display:flex;align-items:center;justify-content:space-between;">
			<div><b>查询起止时间xxxxx：</b></div>
			<!-- 时间范围 -->
			<el-date-picker style="margin-left:24px;" type="daterange" class="select-width" range-separator="至" start-placeholder="起始日期" end-placeholder="截止日期" v-model="formInfo.rdate" size="small" align="right" :clearable="false" @change="(val)=>this.changeDateRange(val)"></el-date-picker>
			<!-- 固定时间范围 -->
			<el-radio-group style="margin-left:24px;" v-model="formInfo.dayrange" size="medium" @change="(val)=>this.changeDateRangeRadio(val)">
				<!-- <el-radio-button label="0">开发测试用</el-radio-button> -->
				<el-radio-button label="1">昨天</el-radio-button>
				<el-radio-button label="2">本周</el-radio-button>
				<el-radio-button label="3">上周</el-radio-button>
				<el-radio-button label="4">本月</el-radio-button>
				<el-radio-button label="5">上月</el-radio-button>
			</el-radio-group>
			<div style="flex: auto;"></div>
			<el-button type="primary" size="medium" @click="()=>this.importOverviewData()">导出查询为PDF</el-button>
		</el-row>
		<div id="data_overview">
			<!-- 基础信息显示 -->
			<el-row class="ov_base_info">
				<el-col class="info_col info_flex_2">
					<div class="info_tit">累计总数</div>
					<div class="info_val">{{(pageData.publishHistoryTotal && pageData.publishHistoryTotal.total) ? pageData.publishHistoryTotal.total : '0'}}</div>
				</el-col>
				<el-col class="info_flex_4">
					<el-row>
						<el-col class="info_col info_flex_5">
							<div class="info_tit">生产环境发布数量</div>
							<div class="info_val">{{(pageData.publishHistoryTotal && pageData.publishHistoryTotal.prdTotal) ? pageData.publishHistoryTotal.prdTotal : '0'}}</div>
						</el-col>
						<el-col class="info_col info_flex_5">
							<div class="info_tit">预发环境发布数量</div>
							<div class="info_val">{{(pageData.publishHistoryTotal && pageData.publishHistoryTotal.uatTotal) ? pageData.publishHistoryTotal.uatTotal : '0'}}</div>
						</el-col>
					</el-row>
					<el-row>
						<el-col class="info_col">
							<div class="info_tit">发布环境类型占比图</div>
							<div class="info_charts" id="prd_env_charts"></div>
						</el-col>
					</el-row>
				</el-col>
				<el-col class="info_flex_4">
					<el-row>
						<el-col class="info_col info_flex_5">
							<div class="info_tit">发布操作数量</div>
							<div class="info_val">{{(pageData.publishHistoryTotal && pageData.publishHistoryTotal.deployTotal) ? pageData.publishHistoryTotal.deployTotal : '0'}}</div>
						</el-col>
						<el-col class="info_col info_flex_5">
							<div class="info_tit">回滚操作数量</div>
							<div class="info_val">{{(pageData.publishHistoryTotal && pageData.publishHistoryTotal.rollbackTotal) ? pageData.publishHistoryTotal.rollbackTotal : '0'}}</div>
						</el-col>
					</el-row>
					<el-row>
						<el-col class="info_col">
							<div class="info_tit">发布回滚操作占比图</div>
							<div class="info_charts" id="prd_opt_charts"></div>
						</el-col>
					</el-row>
				</el-col>
			</el-row>
			<!-- 数据表 -->
			<el-row class="ov_base_info">
				<el-table :data="pageData.publishHistoryList" :header-cell-style="tableBgColor" size="medium">
					<el-table-column prop="projectName" label="项目" align="center">
					</el-table-column>

					<el-table-column prop="total" label="操作总数"  :formatter="colDefFun" align="center">
					</el-table-column>

					<el-table-column prop="prdTotal" label="生产环境"  :formatter="colDefFun" align="center">
					</el-table-column>
					<el-table-column prop="uatTotal" label="预发环境"  :formatter="colDefFun" align="center">
					</el-table-column>

					<el-table-column prop="deployTotal" label="发布操作数"  :formatter="colDefFun" align="center">
					</el-table-column>
					<el-table-column prop="rollbackTotal" label="回滚操作数"  :formatter="colDefFun" align="center">
					</el-table-column>

					<el-table-column prop="percent" label="总数占比" align="center">
					</el-table-column>

					<el-table-column prop="proPercent" label="生产占比" :formatter="colDefFun" align="center">
					</el-table-column>
					<el-table-column prop="uatPercent" label="预发占比"  :formatter="colDefFun" align="center">
					</el-table-column>
					<el-table-column prop="deployPercent" label="发布占比"  :formatter="colDefFun" align="center">
					</el-table-column>
					<el-table-column prop="rollbackPercent" label="回滚占比"  :formatter="colDefFun" align="center">
					</el-table-column>

				</el-table>
			</el-row>
		</div>
	</div>
</template>


<script>
import { eleImportPDF } from '@/utils/pageToPDF';
// import { reqReport } from '@/api/report'
import * as echarts from 'echarts';
import style from "@/styles/variables.scss";

export default {
	data() {
		return {
			tableBgColor: { // 表头颜色 2021-11-05
				background: style.black,
				color: style.white,
				fontWeight: 700
			},
			formData: {
				beginDate: '',
				endDate: '',
			},
			formInfo: {
				rdate: [], // 时间范围
				dayrange: '',
			},
			pageData: {
				publishHistoryList: [],
				publishHistoryTotal: {},
			}
		};
	},
	created() {
		this.formInfo.dayrange = 4;
		this.changeDateRangeRadio('4');
	},
	methods: {
		/**
		 * 变更日期范围
		 * add 2021-10-31
		 */
		changeDateRange(val) {
			// console.log(` in changeDateRange .. `, val);
			this.formData.beginDate = this.$moment(new Date(val[0])).format('YYYY-MM-DD') +" 00:00:00";
			this.formData.endDate = this.$moment(new Date(val[1])).format('YYYY-MM-DD HH:mm:ss');
			// console.log(JSON.stringify(this.formData));
			this.formInfo.dayrange = '';
			this.overviewData();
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
				// case '0': // 默认
				// 	sdate = '2021-02-22';
				// 	edate = '2021-02-23';
				// 	break;
				case '1': // 昨天
					baseDay.add(-1, 'day');
					sdate = baseDay.format('YYYY-MM-DD') + " 00:00:00";
					edate = baseDay.format('YYYY-MM-DD HH:mm:ss');
					break;
				case '2': // 本周
					edate = baseDay.format('YYYY-MM-DD HH:mm:ss');
					if (baseDay.day() === 0) {
						baseDay.add(-1, 'week');
					}
					baseDay.weekday(1);
					sdate = baseDay.format('YYYY-MM-DD') + " 00:00:00";
					break;
				case '3': // 上周
					if (baseDay.day() === 0) {
						baseDay.add(-2, 'week');
					} else {
						baseDay.add(-1, 'week');
					}
					baseDay.weekday(1);
					sdate = baseDay.format('YYYY-MM-DD') + " 00:00:00";
					baseDay.weekday(7);
					edate = baseDay.format('YYYY-MM-DD HH:mm:ss');
					break;
				case '4': // 本月
					edate = baseDay.format('YYYY-MM-DD HH:mm:ss');
					baseDay.date(1)
					sdate = baseDay.format('YYYY-MM-DD') + " 00:00:00";
					break;
				case '5': // 上月
					baseDay.date(1);
					baseDay.add(-1, 'day');
					edate = baseDay.format('YYYY-MM-DD HH:mm:ss');
					baseDay.date(1);
					sdate = baseDay.format('YYYY-MM-DD') + " 00:00:00";
					break;
			}
			this.formData.beginDate = sdate;
			this.formData.endDate = edate;
			this.formInfo.rdate = [sdate, edate];
			this.overviewData();
		}, // changeDateRangeRadio
		/**
		 * 获取基础数据
		 * add 2021-10-31
		 */
		overviewData () {
			let params = {...this.formData};
			const that = this;
			// reqReport.reportOverview(params).then((res)=>{
			const url = that.baseURL + that.site.static.reportOverview;
			that.$post(url, params).then((res) => {
				// console.log(` bak [${url}]`, params, res);
				if (res.code === 0 && res.object) {
					let bakData = res.object;
					bakData = JSON.parse(bakData);
					if(bakData.code==0){
						let newData = bakData.data;
						newData = JSON.stringify(newData)
						newData = newData.replace(/".00%"/g, "0");
						newData = JSON.parse(newData);
						let total = (newData.publishHistoryTotal && newData.publishHistoryTotal.total) ? newData.publishHistoryTotal.total : 0;
						// 一次遍历
						newData.publishHistoryList.forEach(d=>{
							if (!d) {
								return;
							}
							if (d.total) {
								d.percent = (d.total * 100 / total).toFixed(2) + '%';
							} else {
								d.percent = '0';
							}
						});
						that.pageData = newData;
						that.drawCharts();
					}
					
				}
			});
		}, // overviewData
		/**
		 * 进行图绘制
		 * add 2021-11-01
		 */
		drawCharts () {
			// console.log(' in .. drawCharts ', echarts);
			// 发布环境类型占比图 -- prd_env_charts
			let envChart = echarts.init(document.getElementById('prd_env_charts'));
			let total = (this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.total) ? this.pageData.publishHistoryTotal.total : 0;
			// 绘制图表
			let uatTotal = (this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.uatTotal) ? this.pageData.publishHistoryTotal.uatTotal : 0;
			let prdTotal = (this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.prdTotal) ? this.pageData.publishHistoryTotal.prdTotal : 0;
			envChart.setOption({
				title: {
					text: '', // (this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.deployPercent) ? this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.deployPercent : 0,
					left: 'center',
					top: 'center',
				},
				series: [{
					type: 'pie',
      				radius: ['40%', '70%'],
                	// color:['#FAC859','#5470C6'],
					data: [{
							value: uatTotal,
							name: (total === 0) ? '50%' : (uatTotal == 0 ? '0%' :((uatTotal * 100 / total).toFixed(2) + '%')),// '预发环境',
						}, {
							value: prdTotal,
							name: (total === 0) ? '50%' : (prdTotal == 0 ? '0%' :((prdTotal * 100 / total).toFixed(2) + '%')), // '生产环境',
					}],
				}],
			});
			// 发布回滚操作占比图 -- prd_opt_charts
			let optChart = echarts.init(document.getElementById('prd_opt_charts'));
			// 绘制图表
			let rollbackTotal = (this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.rollbackTotal) ? this.pageData.publishHistoryTotal.rollbackTotal : 0;
			let deployTotal = (this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.deployTotal) ? this.pageData.publishHistoryTotal.deployTotal : 0;
			optChart.setOption({
				title: {
					text: '', // (this.pageData.publishHistoryTotal && this.pageData.publishHistoryTotal.rollbackPercent) ? this.pageData.publishHistoryTotal.rollbackPercent : 0,
					left: 'center',
					top: 'center',
				},
				series: [{
					type: 'pie',
      				radius: ['40%', '70%'],
                	// color:['#EE6666', '#91CB74'],
					data: [{
							value: rollbackTotal,
							name: (total === 0) ? '50%' : (rollbackTotal == 0 ? '0%' :((rollbackTotal * 100 / total).toFixed(2) + '%')), // '回滚操作',
						}, {
							value: deployTotal,
							name: (total === 0) ? '50%' : (deployTotal == 0 ? '0%' :((deployTotal * 100 / total).toFixed(2) + '%')), // '发布操作',
					}],
				}],
			});
		}, // drawCharts
		/**
		 * 当前条件，导出报表
		 * add 2021-11-01
		 */
		importOverviewData() {
			// console.log('importOverviewData ... ', eleImportPDF);
			let tarEle = document.getElementById('data_overview');
			eleImportPDF(tarEle, '数据概览_' + this.formData.beginDate + '-' + this.formData.endDate);
		}, // importOverviewData
		/**
		 * 数据基础格式化
		 * add 2021-11-01
		 */
		colDefFun(data, col, val, ind) {
			if (val) {
				return val;
			} else {
				return '0';
			}
		}, // colDefFun
	},
}
</script>

<style lang="scss" scoped>
.ov_base_info {
	padding: 24px;
	display: flex;
	.el-row {
		display: flex;
		margin-bottom: 16px;
	}
	.info_col {
		display: flex;
		flex-flow: column;
		align-items: center;
	}
	.info_flex_2 {
		flex: 2;
	}
	.info_flex_4 {
		flex: 4;
	}
	.info_flex_5 {
		flex: 5;
	}
	.info_tit {
		margin-bottom: 8px;
		height: 36px;
		line-height: 36px;
		font-size: 18px;
		font-weight: bold;
	}
	.info_val {
		padding: 12px 24px;
		background: inherit;
		box-sizing: border-box;
		border: 1px solid #797979;
		border-radius: 8px;
		font-size: 36px;
	}
	.info_charts {
		width: 100%;
		height: 400px;
	}
}
</style>
