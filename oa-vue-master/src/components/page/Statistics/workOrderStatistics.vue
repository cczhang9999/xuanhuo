<!--
 * @Author: bacchus
 * @Date: 2022-04-13 17:32:17
 * @LastEditors: bacchus
 * @LastEditTime: 2022-04-13 18:47:06
 * @Description: 请填写简介
-->
<template>
	<div>
		<!-- 查询条件 1 -->
		<el-row style="display:flex;align-items:center;justify-content:space-between;">
			<!-- 固定时间范围 -->
			<el-radio-group style="margin-left:24px;" v-model="dayrange" size="medium" @change="(val)=>this.changeDateRangeRadio(val)">
				<!-- <el-radio-button label="0">开发测试用</el-radio-button> -->
				<el-radio-button label="daily">日报表</el-radio-button>
				<el-radio-button label="week">周报表</el-radio-button>
				<el-radio-button label="month">月报表</el-radio-button>
			</el-radio-group>
			<div style="flex: auto;"></div>
		</el-row>
		<div id="report_statistics">
			<el-row class="rs_datas">
				<!-- 环境表 -->
				<el-table :data="tableData" :header-cell-style="tableBgColor" size="medium">
					<el-table-column prop="accept" label="待验收" align="center">
					</el-table-column>
					<el-table-column prop="autoDone" label="自动完成" align="center">
					</el-table-column>
					<el-table-column prop="manualDone" label="手动完成" align="center">
					</el-table-column>
					<el-table-column prop="start" label="发起" align="center">
					</el-table-column>
					<el-table-column prop="thirdDayProcess" label="3天内申请且正在处理中" align="center">
					</el-table-column>
					<el-table-column prop="thirdOutDayProcess" label="3天前申请且正在处理中" align="center">
					</el-table-column>
				</el-table>
			</el-row>
		</div>
	</div>
</template>


<script>
// import { reqReport } from '@/api/report'
import style from "@/styles/variables.scss";

export default {
	data() {
		return {
			tableBgColor: { // 表头颜色 2021-11-05
				background: style.black,
				color: style.white,
				fontWeight: 700
			},
			tableData: [],
			dayrange: 'daily'
		};
	}, // data
	created() {
	}, // created
	mounted () {
		this.initPage();
	},
	methods: {
		changeDateRangeRadio(){
			this.initPage();
		},
		/**
		 * 得到所有项目列表
		 * add 2021-11-02
		 */
		initPage() {
			const that = this;
			// reqReport.getProjects().then((res)=>{
			const url = this.baseURL + this.site.static.workOrderReport;
			that.$get(url, {
				type: this.dayrange
			}).then((res) => {
				// console.log(' ... getProjects  ... ', res);
				if (res.code === 0 && res.object) {
					that.tableData = [res.object];
				}
			});
		}, // initProjects
	}, // methods
}
</script>

<style lang="scss" scoped>
.el-button--primary {
    color: #FFF;
    background-color: #409EFF;
    border-color: #409EFF;
}
.el-button--primary.is-plain {
    color: #409EFF;
    background: #ecf5ff;
    border-color: #b3d8ff;
}
.rs_datas{
	padding: 24px;
}
</style>

