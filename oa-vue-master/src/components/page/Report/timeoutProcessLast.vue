<template>
	<div id="rep_tpl">
		<!-- 上月超时流程 -->
		<el-table style="margin: 16px auto 0;" :data="data.list" :header-cell-style="tableBgColor" size="medium" stripe border>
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
		console.log(` timeout process last node created ... `);
		
	}, // created
	mounted() {
		console.log(` timeout process last node mounted ... `);
		this.init();
	}, // mounted
	methods: {

		init() {
			this.getData();
		}, // init

		getData() {
			console.log(` timeout process last getData ... `);

			const that = this;
			const url = this.baseURL + this.site.report.lastMonth;
			let params = {};
			that.$get(url, params).then((res) => {
				console.log(` timeout process last data bak ${url} ... `, res);
				let datas = [];
				if (res && res.code === 0 && res.object) {
					datas = res.object;
				}
				that.data.list = datas;
			});
		},

	}, // methods
};
</script>

<style lang="scss" scoped>
#rep_tpl {


}
</style>
