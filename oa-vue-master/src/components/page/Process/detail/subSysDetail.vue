<!-- 子系统流程几点通用模块 -->
<template>
	<div class="approve-body">
		<el-steps width="100%" :active="step" simple>
			<el-step title="免审批节点"></el-step>
			<el-step title="组长审批节点"></el-step>
			<el-step title="主管审批节点"></el-step>
			<el-step title="总监审批节点"></el-step>
			<el-step title="执行结果（结束）"></el-step>
		</el-steps>
		<template v-if="list.operates && list.operates.length">
			<el-table :data="list.operates" stripe border :header-cell-style="tableBgColor" size="medium">
				<el-table-column type="index" label="序列号" align="center" width="80"></el-table-column>
				<el-table-column prop="operateTypeEntity.operatePage" label="菜单名称" align="center" width="240"></el-table-column>
				<el-table-column prop="operateTypeEntity.operateAction" label="操作点名称" align="center" width="240"></el-table-column>
				<el-table-column prop="operContent" label="操作内容" align="center" >
					<template slot-scope="scope">
						<div v-if="scope.row.operDesc || scope.row.operContent" style="text-align: left;" v-html="showOperCont(scope.row.operContent, scope.row.operDesc)">
						</div>
						<template v-else>
							'-'
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="" label="是否审批" align="center" width="100px">
					<template slot-scope="scope">
						<el-tooltip class="item" effect="dark" :content="scope.row.id" placement="top">
							<template v-if="list.approves[scope.row.id]">
								<!-- <el-tag type="success" size="mini">是</el-tag> -->
								<font style="color: #2dce89">是</font>
							</template>
							<template v-else>
								<!-- <el-tag type="info" size="mini">否</el-tag> -->
								<font style="color: #393e46">否</font>
							</template>
						</el-tooltip>
					</template>
				</el-table-column>
				<el-table-column prop="operateTypeEntity.zzApproval" label="组长审批" align="center" width="160">
					<template slot-scope="scope">
						<template v-if="scope.row.operateTypeEntity.zzApproval === '1'">
							<template v-if="scope.row.zzResult === '1'">
								<el-tag type="success" size="mini">已同意</el-tag>
							</template>
							<template v-else-if="scope.row.zzResult === '0'">
								<el-tag type="info" size="mini">已拒绝</el-tag>
								{{scope.row.zzRemark}}
							</template>
							<template v-else>
								审批中
							</template>
						</template>
						<template v-else>
							-
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="operateTypeEntity.zgApproval" label="主管审批" align="center" width="160">
					<template slot-scope="scope">
						<template v-if="!scope.row.zzResult">
							{{list.approves[scope.row.id] ? '----' : '-'}}
						</template>
						<template v-else-if="scope.row.operateTypeEntity.zgApproval === '1'">
							<template v-if="scope.row.zgResult === '1'">
								<el-tag type="success" size="mini">已同意</el-tag>
							</template>
							<template v-else-if="scope.row.zgResult === '0'">
								<el-tag type="info" size="mini">已拒绝</el-tag>
								{{scope.row.zgRemark}}
							</template>
							<template v-else>
								<template v-if="scope.row.zzResult === '0'">
									已拒绝
								</template>
								<template v-else>
									审批中
								</template>
							</template>
						</template>
						<template v-else>
							-
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="operateTypeEntity.zjApproval" label="总监审批" align="center" width="160">
					<template slot-scope="scope">
						<template v-if="!scope.row.zgResult">
							{{list.approves[scope.row.id] ? '----' : '-'}}
						</template>
						<template v-else-if="scope.row.operateTypeEntity.zjApproval === '1'">
							<template v-if="scope.row.zjResult === '1'">
								<el-tag type="success" size="mini">已同意</el-tag>
							</template>
							<template v-else-if="scope.row.zjResult === '0'">
								<el-tag type="info" size="mini">已拒绝</el-tag>
								{{scope.row.zjRemark}}
							</template>
							<template v-else>
								<template v-if="scope.row.zzResult === '0'">
									已拒绝
								</template>
								<template v-else-if="scope.row.zgResult === '0'">
									已拒绝
								</template>
								<template v-else>
									审批中
								</template>
							</template>
						</template>
						<template v-else>
							-
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="remark" label="备注" align="center" width="120"></el-table-column>
				<el-table-column label="状态" align="center" width="160">
					<template slot-scope="scope">
						<template v-if="scope.row.status === '0'">
							<template v-if="list.approves[scope.row.id]">
								<el-tag v-if="list.approves[scope.row.id] % 10 === 3" size="mini">审批拒绝</el-tag>
								<el-tag v-else-if="list.approves[scope.row.id] % 10 === 2" size="mini">审批同意</el-tag>
								<el-tag v-else size="mini">审批中</el-tag>
							</template>
						</template>
						<template v-else-if="scope.row.status === '1'">
							<el-tooltip class="item" effect="dark" :content="scope.row.returnMessage" placement="top">
								<el-tag type="success" size="mini">处理成功</el-tag>
							</el-tooltip>
						</template>
						<template v-else-if="scope.row.status === '2'">
							<el-tooltip class="item" effect="dark" :content="scope.row.returnMessage" placement="top">
								<el-tag type="info" size="mini">处理失败</el-tag>
							</el-tooltip>
						</template>
						<template v-else>
							未知情况
						</template>
					</template>
				</el-table-column>
			</el-table>
		</template>
	</div>
</template>

<script>
import style from "@/styles/variables.scss";

export default {
	props: {
		detail: Array,
		instanceId: String, // 过程id
		processInfo: Object,
	},

	data() {
		return {
			tableBgColor: { // 通用列表样式
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			list: {
				approves: {},
				operates: [],
			},
			step: 0,
		};
	}, // data

	watch: {
		'detail': function() {
			this.initShowData();
		}, // watch.'detail'
		'processInfo': function() {
			this.baseInfo();
		}, // watch.'processInfo'
	}, // watch

	mounted() {
		console.log(` process approve mounted ... `);
		this.getOperates();
		this.baseInfo();
	}, // mounted

	methods: { // TODO:
		/**
		 * 初始化显示数据
		 */
		initShowData() {
			console.log(` drawer approve 11 initShowData ... `);
			console.log(this.detail);
			console.log(` ... this.list.approves ... `, this.list.approves);
		}, // initShowData
		baseInfo() {
			if (this.processInfo && this.processInfo.executionid) {
				switch (this.processInfo.currentTaskName) {
					case '组长审批':
						this.step = 1;
						break;
					case '主管审批':
						this.step= 2;
						break;
					case '总监审批':
						this.step= 3;
						break;
					default:
						this.step = 4;
						break;
				}

			}
		}, // baseInfo
		getOperates() {
			console.log(` process approve 12 getOperates [${this.instanceId}] ... `);
			if (!this.instanceId) {
				return;
			}
			const that = this;
			const url = that.baseURL + that.site.subSys.processOperates;
			that.$get(url, {
				processInstanceId: that.instanceId,
			}).then((res) => {
				console.log(` url[${url}] bak ... `, res);
				let operates = [];
				let approves = {};
				if (res.code === 0 && (res.data && res.data.length)) {
					operates = res.data;
					operates.forEach((oper)=>{
						if (oper.operateTypeEntity.zzApproval === '0' && oper.operateTypeEntity.zgApproval === '0' && oper.operateTypeEntity.zjApproval === '0') {
							// 不需要审核的
							return;
						}
						let sta = 11;
						if (oper.zjResult === '0') {
							sta = 33;
						} else if (oper.zgResult === '0') {
							sta = 23;
						} else if (oper.zzResult === '0') {
							sta = 13;
						}
						if (sta % 10 === 3) {
							// 未通过情况
							approves[oper.id] = sta;
							return;
						}
						if (oper.operateTypeEntity['zjApproval'] === '1') {
							// 需要总监审批，进行中
							if (oper.zjResult === '1') {
								// 总监通过，完全通过状态
								approves[oper.id] = 32;
							} else {
								// 等待总监审批中
								approves[oper.id] = 31;
							}
							return;
						}
						if (oper.operateTypeEntity['zgApproval'] === '1') {
							// 需要主管审批，进行中
							if (oper.zgResult === '1') {
								// 主管通过，完全通过状态
								approves[oper.id] = 22;
							} else {
								// 等待主管审批中
								approves[oper.id] = 21;
							}
							return;
						}
						if (oper.operateTypeEntity['zzApproval'] === '1') {
							// 需要组长审批，进行中
							if (oper.zzResult === '1') {
								// 组长通过，完全通过状态
								approves[oper.id] = 12;
							} else {
								// 等待组长审批中
								approves[oper.id] = 11;
							}
							return;
						}
					});
				}
				that.list.operates = operates;
				that.list.approves = approves;
			}).catch((err) => {
				that.$message.error(err);
			});
		}, // getOperates

		/**
		 * 显示请求参数
		 * 2022-03-28
		 */
		showOperCont(param, paramDesc) {
			if (paramDesc) {
				let operDesc = paramDesc;
				if (typeof(operDesc) === 'string') {
					try {
						operDesc = JSON.parse(operDesc);
					} catch (e) {
					}
				}
				if (Array.isArray(operDesc)) {
					let cont = '';
					operDesc.forEach((desc)=>{
						if (!desc) {
							// 容错用，正常不可能出现 2022-03-28
							return;
						}
						if (typeof(desc) === 'object') {
							// 容错用，正常不可能出现 2022-03-28
							cont += `<span>${JSON.stringify(desc)}</span><br/>`;
							return;
						}
						if (typeof(desc) !== 'string') {
							cont += `<span>${desc}</span><br/>`;
							return;
						}
						if (desc.startsWith('<') && desc.endsWith('>')) {
							cont += desc + '<br/>';
						} else {
							cont += `<span>${desc}</span><br/>`;
						}
					});
					return cont;
				} else if (typeof(operDesc) === 'object') {
					return JSON.stringify(operDesc);
				} else {
					return operDesc;
				}
			}
			return param;
		}, // showOperCont

	}, // methods
};
</script>

<style lang="scss" scoped>
@import "./detail.scss";
.approve-body {
}
</style>
