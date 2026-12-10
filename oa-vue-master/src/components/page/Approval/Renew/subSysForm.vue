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
		<template v-if="formInfo.operates && formInfo.operates.length">
		<!-- 11{{formInfo.showData.length}}999{{JSON.stringify(formInfo.showData)}}22 -->
			<el-table :data="formInfo.operates" stripe border :header-cell-style="tableBgColor" size="medium">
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
							<template v-if="formInfo.approves[scope.row.id]">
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
						<template v-if="formKey === 'teamApproveForm'">
							<template v-if="scope.row.operateTypeEntity.zzApproval === '1'">
								<template v-if="formData.results[scope.row.id]">
									<el-tooltip class="item" effect="dark" :content="(formData.results[scope.row.id]['zzResult'] === '1' ? '同意' : ('拒绝:' + formData.results[scope.row.id]['zzRemark']))" placement="top">
										<div>
											<el-button size="mini" :type="formData.results[scope.row.id]['zzResult'] === '1' ? 'success' : 'info'" @click="approval(scope.row.id, 'zz', true)">同意</el-button>
											<el-button size="mini" :type="formData.results[scope.row.id]['zzResult'] === '1' ? 'info' : 'warning'" @click="openApproval(scope.row.id, 'zz', false)">拒绝</el-button>
										</div>
									</el-tooltip>
								</template>
								<template v-else>
									<el-button size="mini" type="success" @click="approval(scope.row.id, 'zz', true)">同意</el-button>
									<el-button size="mini" type="warning" @click="openApproval(scope.row.id, 'zz', false)">拒绝</el-button>
								</template>
							</template>
							<template v-else>
								{{formInfo.approves[scope.row.id] ? '---' : '-' }}
							</template>
						</template>
						<template v-else>
							<template v-if="scope.row.zzResult === '1'">
								<el-tag type="success" size="mini">已同意</el-tag>
							</template>
							<template v-else>
								<template v-if="formInfo.approves[scope.row.id]">
									<el-tag type="info" size="mini">已拒绝</el-tag>
									{{scope.row.zzRemark}}
								</template>
								<template v-else>
									{{formInfo.approves[scope.row.id] ? '---' : '-' }}
								</template>
							</template>
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="operateTypeEntity.zgApproval" label="主管审批" align="center" width="160">
					<template slot-scope="scope">
						<template v-if="formKey === 'teamApproveForm'">
							<template v-if="scope.row.operateTypeEntity.zgApproval === '1'">
								<!-- <el-tag type="success" size="mini">是</el-tag> -->
								<font style="color: #2dce89">是</font>
							</template>
							<template v-else>
								<!-- <el-tag type="info" size="mini">否</el-tag> -->
								<font style="color: #393e46">否</font>
							</template>
						</template>
						<template v-else-if="formKey === 'supervisorApproveForm'">
							<template v-if="scope.row.operateTypeEntity.zgApproval === '1'">
								<template v-if="scope.row.zzResult === '1'">
									<template v-if="formData.results[scope.row.id]">
										<el-tooltip class="item" effect="dark" :content="(formData.results[scope.row.id]['zgResult'] === '1' ? '同意' : ('拒绝:' + formData.results[scope.row.id]['zgRemark']))" placement="top">
											<div>
												<el-button size="mini" :type="formData.results[scope.row.id]['zgResult'] === '1' ? 'success' : 'info'" @click="approval(scope.row.id, 'zg', true)">同意</el-button>
												<el-button size="mini" :type="formData.results[scope.row.id]['zgResult'] === '1' ? 'info' : 'warning'" @click="openApproval(scope.row.id, 'zg', false)">拒绝</el-button>
											</div>
										</el-tooltip>
									</template>
									<template v-else>
										<el-button size="mini" type="success" @click="approval(scope.row.id, 'zg', true)">同意</el-button>
										<el-button size="mini" type="warning" @click="openApproval(scope.row.id, 'zg', false)">拒绝</el-button>
									</template>
								</template>
								<template v-else>
									<el-button size="mini" type="info">同意</el-button>
									<el-button size="mini" type="info">拒绝</el-button>
								</template>
							</template>
							<template v-else>
								{{formInfo.approves[scope.row.id] ? '----' : '' }}
							</template>
						</template>
						<template v-else>
							<template v-if="scope.row.operateTypeEntity.zgApproval === '1'">
								<template v-if="scope.row.zgResult === '1'">
									<el-tag type="success" size="mini">已同意</el-tag>
								</template>
								<template v-else>
									<template v-if="scope.row.zzResult === '0'">
										<el-button size="mini" type="info">同意</el-button>
										<el-button size="mini" type="info">拒绝</el-button>
									</template>
									<template v-else>
										<el-tag type="info" size="mini">已拒绝</el-tag>
										{{scope.row.zgRemark}}
									</template>
								</template>
							</template>
							<template v-else>
								{{formInfo.approves[scope.row.id] ? '--' : '-' }}
							</template>
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="operateTypeEntity.zjApproval" label="总监审批" align="center" width="160">
					<template slot-scope="scope">
						<!-- <template v-if="scope.row.operateTypeEntity.zjApproval === '1'">
							<el-tag type="success" size="mini">是</el-tag>
						</template>
						<template v-else>
							<el-tag type="info" size="mini">否</el-tag>
						</template> -->

						<template v-if="formKey === 'teamApproveForm' || formKey === 'supervisorApproveForm'">
							<template v-if="formInfo.approves[scope.row.id]">
								<template v-if="scope.row.operateTypeEntity.zjApproval === '1'">
									<!-- <el-tag type="success" size="mini">是</el-tag> -->
									<font style="color: #2dce89">是</font>
								</template>
								<template v-else>
									<!-- <el-tag type="info" size="mini">否</el-tag> -->
									<font style="color: #393e46">否</font>
								</template>
							</template>
							<template v-else>
								-
							</template>
						</template>
						<template v-else-if="formKey === 'directorApproveForm'">
							<template v-if="scope.row.operateTypeEntity.zjApproval === '1'">
								<template v-if="scope.row.zgResult === '1'">
									<template v-if="formData.results[scope.row.id]">
										<el-tooltip class="item" effect="dark" :content="(formData.results[scope.row.id]['zjResult'] === '1' ? '同意' : ('拒绝:' + formData.results[scope.row.id]['zjRemark']))" placement="top">
											<div>
												<el-button size="mini" :type="formData.results[scope.row.id]['zjResult'] === '1' ? 'success' : 'info'" @click="approval(scope.row.id, 'zj', true)">同意</el-button>
												<el-button size="mini" :type="formData.results[scope.row.id]['zjResult'] === '1' ? 'info' : 'warning'" @click="openApproval(scope.row.id, 'zj', false)">拒绝</el-button>
											</div>
										</el-tooltip>
									</template>
									<template v-else>
										<el-button size="mini" type="success" @click="approval(scope.row.id, 'zj', true)">同意</el-button>
										<el-button size="mini" type="warning" @click="openApproval(scope.row.id, 'zj', false)">拒绝</el-button>
									</template>
								</template>
								<template v-else>
									<el-button size="mini" type="info">同意</el-button>
									<el-button size="mini" type="info">拒绝</el-button>
								</template>
							</template>
							<template v-else>
								{{formInfo.approves[scope.row.id] ? '--' : '-' }}
							</template>
						</template>
						<template v-else>
							这是哪里
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="remark" label="备注" align="center" width="140"></el-table-column>
				<el-table-column label="状态" align="center" width="160">
					<template slot-scope="scope">
						<template v-if="scope.row.status === '0'">
							<template v-if="formInfo.approves[scope.row.id]">
								<el-tag v-if="formInfo.approves[scope.row.id] % 10 === 3" size="mini">审批拒绝</el-tag>
								<el-tag v-else-if="formInfo.approves[scope.row.id] % 10 === 2" size="mini">审批同意</el-tag>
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
			<el-button style="float:right;margin-top: 12px;" type="primary" size="small" icon="el-icon-check" :disabled="!canRelease || (Object.keys(formData.results).length < Object.keys(formInfo.needApproves).length)" @click="release">提 交({{Object.keys(formData.results).length}}:{{Object.keys(formInfo.needApproves).length}})</el-button>
		</template>
	</div>
</template>

<script>
import style from "@/styles/variables.scss";

export default {
	props: {
		detail: Array,
		nodeName: String,
		modelKey: String,
		modelId: String,
		instanceId: String, // 过程id
		formKey: String,
		userId: String,
		allDetail: Object,
	},

	data() {
		return {
			tableBgColor: { // 通用列表样式
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			disabled: false,
			upAuthor: { // 独立上传相关 2021-11-19
				header: { // 请求头信息
					Authorization: '',
				},
			}, // upAuthor 
			formLayout:{
			}, // formLayout
			formData: { // 实际关联的表单数据
				results: {}, // 审核结果
			}, // formData
			formInfo: {
				approves: {},
				needApproves: {},
				operates: [],

			}, // formInfo
			infoCount: 0,
			nodeInit: false, // 节点是否数据初始化完成
			canRelease: true,
			step: 0,
		};
	}, // data

	watch: {
		'detail': function() {
			this.initShowData();
		}, // watch.'$route'
		// 'instanceId': function() {
		// 	this.initShowData();
		// }, // watch.'$route'
	}, // watch

	mounted() {
		console.log(` process approve mounted ... `);
		this.initShowData();
		this.getOperates();
	}, // mounted

	methods: { // TODO:
		/**
		 * 初始化显示数据
		 */
		initShowData() {
			console.log(` process approve 11 initShowData ... `);
			let showData = [];
			for (let dInd in this.detail) {
				// console.log(` det [${dInd}] ... [${JSON.stringify(this.detail[dInd])}] ... `);
				let detail = this.detail[dInd];
				if (detail.id === 'approveList') {
					let values = detail.value;
					for (let dvInd in values) {
						let appro = values[dvInd];
						// console.log(` approve [${dvInd}] ... [${JSON.stringify(appro)}] ... `);
						showData.push(appro);
					}
					break;
				}
			}
			this.formInfo.showData = showData;
			this.infoCount = showData.length;
			console.log(` ... this.formInfo.showData ... `, this.formInfo.showData);
		}, // initShowData
		getOperates() {
			console.log(` process approve 12 getOperates [${this.instanceId}] ... `);
			if (!this.instanceId) {
				return;
			}
			const that = this;
			let aName = '';
			switch(that.formKey) {
				case 'teamApproveForm':
					aName = 'zz';
					that.step = 1;
					break;
				case 'supervisorApproveForm':
					aName = 'zg';
					that.step = 2;
					break;
				case 'directorApproveForm':
					aName = 'zj';
					that.step = 3;
					break;
				default:
					return;
			}
			const url = that.baseURL + that.site.subSys.processOperates;
			that.$get(url, {
				processInstanceId: that.instanceId,
			}).then((res) => {
				console.log(` url[${url}] bak ... `, res);
				let operates = [];
				let approves = {};
				let needApproves = {};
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
								if (aName === 'zj' || aName === 'zg' || aName === 'zz') {
									needApproves[oper.id] = true;
								}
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
								if (aName === 'zg' || aName === 'zz') {
									needApproves[oper.id] = true;
								}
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
								if (aName === 'zz') {
									needApproves[oper.id] = true;
								}
							}
							return;
						}
					});
				}
				that.formInfo.operates = operates;
				that.formInfo.approves = approves;
				that.formInfo.needApproves = needApproves;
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

		approval(logId, name, agree, msg) {
			let appro = {
				operateTypeLogId: logId,
			};
			appro[name + 'Result'] = agree ? '1' : '0';
			appro[name + 'Remark'] = msg ? msg : '';
			this.$set(this.formData.results, logId, appro);
		}, // approval
		openApproval(logId, name) {
			const that = this;
			that.$prompt('请输拒绝的理由', '提示', {
				confirmButtonText: '拒绝',
				cancelButtonText: '取消',
			}).then(({value}) => {
				let msg = undefined;
				if (value) {
					value = value.trim();
					if (value) {
						msg = value;
					}
				}
				if (!msg) {
					this.$message({
						type: 'warning',
						message: '请有效输入拒绝理由',
					});
					return;
				}
				that.approval(logId, name, false, msg);
			}).catch(() => {
			});
		}, // openApproval
		/**
		 * 提交数据
		 */
		release() {
			console.log(` in release ... `);
			const that = this;
			let fData = [{status: that.nodeName}];
			that.canRelease = false;
			let approveList = [];
			for (let key in that.formInfo.needApproves) {
				let resu = that.formData.results[key];
				if (!resu) {
					this.$message({
						type: 'warning',
						message: '还有需要审核的请求未被处理...',
					});
					return;
				}
				approveList.push(JSON.parse(JSON.stringify(resu)));
			}
			fData.push({
				id: 'approveList',
				name: that.nodeName,
				value: approveList,
			});
			console.log(` release ... [${JSON.stringify(fData)}]`);

			const pUrl = that.baseURL + that.site.taskExecute + "/" + that.modelId;
			that.$post(pUrl, {
				params: JSON.stringify(fData),
				uid: that.userId,
			}).then((res) => {
				// console.log(` pUrl[${pUrl}] bak ... `);
				if (res.code == 0) {
					that.$message.success(res.msg);
					that.$emit("operating");
				} else {
					that.$message.error(res.msg);
				}
				setTimeout(()=>{
					that.canRelease = true;
				}, 1000);
			}).catch((err) => {
				that.$message.error(err);
				setTimeout(()=>{
					that.canRelease = true;
				}, 1000);
			});
		}, // release
	}, // methods
};
</script>

<style lang="scss" scoped>
@import "../../Drawer/drawer.scss";
.approve-body {
	width: 100%;
	height: auto;
	min-height: 60px;
}
</style>
