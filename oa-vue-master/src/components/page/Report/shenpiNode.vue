<template>
	<div id="rep_sp" class="content-main">
		<!-- 审批节点统计 -->
		<el-table style="margin: 64px auto 0; width: 1262px;" :data="data.list" :header-cell-style="tableBgColor" size="medium" stripe border>
			<el-table-column prop="node" label="节点" width="100" align="center"></el-table-column>
			<el-table-column label="周" align="center">
				<el-table-column prop="lastWeekAverageTime" label="上周平均用时 （分钟）" width="120" align="center"></el-table-column>
				<el-table-column prop="lastWeekOver" label="上周超时 （%）" width="80" align="center"></el-table-column>
				<el-table-column prop="weekAverageTime" label="本周平均用时 （分钟）" width="120" align="center"></el-table-column>
				<el-table-column prop="weekOver" label="本周超时 （%）" width="80" align="center"></el-table-column>
				<el-table-column prop="weekAuditRatio" label="周审批效率 （%）" width="100" align="center"></el-table-column>
				<el-table-column prop="weekOverRatio" label="周超时率 （%）" width="80" align="center"></el-table-column>
			</el-table-column>
			<el-table-column label="月" align="center">
				<el-table-column prop="lasMonthAverageTime" label="上月平均用时（分钟）" width="120" align="center"></el-table-column>
				<el-table-column prop="lasMonthOver" label="上月超时（%）" width="80" align="center"></el-table-column>
				<el-table-column prop="monthAverageTime" label="本月平均用时（分钟）" width="120" align="center"></el-table-column>
				<el-table-column prop="monthOver" label="本月超时（%）" width="80" align="center"></el-table-column>
				<el-table-column prop="monthAuditRatio" label="月审批效率（%）" width="100" align="center"></el-table-column>
				<el-table-column prop="monthOverRatio" label="月超时率（%）" width="80" align="center"></el-table-column>
			</el-table-column>
		</el-table>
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
			data: {
				list: [],
			},
		};
	}, // data
	created() {
		console.log(` shenpi node created ... `);

	}, // created
	mounted() {
		console.log(` shenpi node mounted ... `);
		this.init();
	}, // mounted
	methods: {

		init() {
			this.getData();
		}, // init

		getData() {
			console.log(` shenpi getData ... `);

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
				that.data.list = datas;
			});

		}, // getData

	}, // methods
};
</script>

<style lang="scss" scoped>
#rep_sp {


}
</style>
