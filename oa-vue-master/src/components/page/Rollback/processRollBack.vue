<template>
	<div class="app-container" style="margin-bottom:80px">
		<div class="gdiv">
		<template v-for="(e,i) in params">
			<div class="mode" :key="i">
				<el-button size="small" :loading="btnloading" type="primary" @click="pub(i)">回滚</el-button>
				<el-button size="small" type="warning" @click="del(i)">删 除</el-button>
				<div style="margin-left: 36px; display: inline-block;">回滚批次-{{i+1}}</div>
				<div class="gbox">
				<el-table :data="e">
					<el-table-column prop="name" label="应用" width="200"></el-table-column>
					<el-table-column label="文件路径" width="200">
						<template slot-scope="scope">
							{{scope.row.parameters.file_path}}
						</template>
					</el-table-column>
					<el-table-column label="节点选择"  width="350">
						<template slot-scope="scope">
							<el-checkbox-group v-model="scope.row.cbData">
								<el-checkbox v-for="(cb, cbInd) in scope.row.cbList" :label="cb" :key="cbInd"></el-checkbox>
							</el-checkbox-group>
						</template>
					</el-table-column>
					<el-table-column prop="description" label="备注" width="360">
						<template slot-scope="scope">
						<span v-if="scope.row.description" style="color:#F56C6C">{{scope.row.description}}</span>
						</template>
					</el-table-column>
					<el-table-column label="action" width="80">
						<template slot-scope="scope">
							{{scope.row.parameters.action}}
						</template>
					</el-table-column>
					<!-- TODO: -->
                    <el-table-column label="commitid" width="120" align="center">
						<template slot-scope="scope">
							{{scope.row.parameters.commitid?scope.row.parameters.commitid:'--'}}
						</template>
					</el-table-column>
					 <el-table-column label="发布分支" width="120" align="center" v-if="project_name=='EBPAY'">
						<template slot-scope="scope">
							{{scope.row.parameters.gitBranch?scope.row.parameters.gitBranch:'--'}}
						</template>
					</el-table-column>
					<el-table-column label="是否关闭检测" width="120" align="center">
						<template slot-scope="scope">
							{{scope.row.parameters.check_commit?scope.row.parameters.check_commit:'--'}}
						</template>
					</el-table-column>
					<el-table-column label="是否部署ssr" width="120" align="center">
						<template slot-scope="scope">
							{{scope.row.parameters.isssr?scope.row.parameters.isssr:'--'}}
						</template>
					</el-table-column>
					<el-table-column label="操作" align="center" width="90">
						<template slot-scope="scope">
							<a style="color: #009688;margin-right:6px" @click="editapp(scope.row,i,scope.$index)">编辑</a>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</div>
		</template>
		</div>
		<div style="height:100px"></div>
		<el-dialog :visible.sync="appview" :close-on-click-modal="false" width="30%">
			<div slot="title">
				<div class="title_icon">
					<i class="el-icon-edit"></i>
				</div>
				{{temp.name}}
			</div>
			<el-form ref="dataForm" :model="temp" label-position="top">
				<el-form-item label="action">
					<el-select size="small" v-model="temp.parameters.action" clearable placeholder="请选择环境" style="width:100%">
						<el-option label="deploy" value="deploy"></el-option>
						<el-option label="rollback" value="rollback"></el-option>
						<el-option label="restart" value="restart"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item v-if="temp.parameters.hasOwnProperty('file_path')" label="文件路径">
					<el-input size="small" v-model="temp.parameters.file_path" placeholder="请输入文件下载路径">
					</el-input>
				</el-form-item>
				<el-form-item v-if="temp.parameters.hasOwnProperty('check_commit')" label="check_commit">
					<el-select size="small" v-model="temp.parameters.check_commit" style="width:300px">
						<el-option label="yes" value="yes"></el-option>
						<el-option label="no" value="no"></el-option>
					</el-select>
					<span style="color:#606266;font-size:12px">是否关闭检测：预发更新记录</span>
				</el-form-item>
				<el-form-item v-if="temp.parameters.hasOwnProperty('isssr')" label="isssr">
					<el-select v-model="temp.parameters.isssr" style="width:300px">
						<el-option label="yes" value="yes"></el-option>
						<el-option label="no" value="no"></el-option>
					</el-select>
					<span style="color:#606266;font-size:12px">是否部署ssr</span>
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button size="small" @click="appview = false">取消</el-button>
				<el-button size="small" type="primary" @click="updateData()">确认</el-button>
			</div>
		</el-dialog>
		<div class="bottom_fixed">
		<el-button type="primary" style="width:500px;margin-right:20px" :loading="btnloading" size="medium" icon="el-icon-finished" @click="handleSubmit">一键回滚</el-button>
		</div>
	</div>
</template>

<script>
// import { buildJenkinsOaJob } from '@/apinew/publish'

export default {

	data() {
		return {
			appview: false,
			btnloading: false,
			id: '',
			project_name: '',
			params: undefined,
			paramInfos: {},
			rules: [],
			i1: '',
			i2: '',
			temp: {
				job_id: '',
				name: '',
				parameters: {},
			},
			appName:'',
			 user_id:0,
			 category:''
		}
	},
	created() {
		console.log('获取参数')
			let userData = JSON.parse(sessionStorage.getItem('user'));
    	this.user_id = userData.user.id;
		let reg = /\?(.*)/
		let path = this.$route.fullPath
		// let ax = path.match(reg)[1]
		// console.log(ax)
		// let fronts = this.getstr(ax, 0)
		// let behinds = this.getstr(ax, 1)
		// let appName = this.getstr(ax, 2)
		this.id = this.getparam("processInstanceId", path)
		this.project_name = this.getparam("projectName", path);
		this.appName = this.getparam("appName", path);
		this.category = this.getparam("category", path);
		if(this.appName){
			this.appName = decodeURIComponent(this.appName)
		}
		console.log(this.appName)
		let that = this;
		const url = this.baseURL + this.site.rollbacktaskInfo;
		this.$get(url, { processInstanceId: this.id, projectName: this.project_name }).then(res => {
			console.log(res)
			if (res.code == 0) {
				// TODO:
				that.bakFlow(res);
			} else {
				that.$message.error(res.mesg ? res.mesg : (res.msg ? res.msg : '请求数据发生错误'));
			}
		}).catch(err => {
			that.$message.error('失败');
		})
	},
	methods: {
		/**
		 * 得到流程来的数据
		 */
		bakFlow(res) {
			let params = (res.object && res.object.length) ? res.object : [];
			if(this.appName){
				let datas = []
			 	params.forEach(e=>{
					let datas1 = []
					e.forEach(j=>{
						if(j.name==this.appName){
							datas1.push(j)
						}
					})
					datas.push(datas1)
				})
				params = datas
			}
			console.log(params)
			let jobIds = [];
			let paramInfos = {};
			params.forEach((pa)=>{
				pa.forEach((p)=>{
					if (p.job_id) {
						jobIds.push(p.job_id);
						paramInfos[p.job_id + ''] = p;
					}
					if (p.parameters) {
						if (!p.parameters.action) {
							if (p.parameters.deployType) {
								p.parameters.action = p.parameters.deployType;
							} else {
								p.parameters.action = 'deploy';
							}
						}
						if (p.parameters.node_list) {
							// 非支付相关应用
							p.cbList = [];
							p.cbData = [];
							let nodeListStr = p.parameters.node_list;
							if (nodeListStr) {
								console.log(` nodeListStr [${nodeListStr}] ... `);
								let nodeList = nodeListStr;
								if (!Array.isArray(nodeList)) {
									nodeList = nodeList.split(',');
								}
								nodeList.forEach((d)=>{
									while (d.startsWith('"') || d.startsWith("'")) {
										d = d.substring(1);
									}
									while (d.endsWith('"') || d.endsWith("'")) {
										d = d.substring(0, d.length - 1);
									}
									p.cbList.push(d);
									p.cbData.push(d);
								});
							}
						} else if (p.parameters.hosts) {
							// ZF相关应用
							p.cbList = [];
							p.cbData = [];
							let hostStr = p.parameters.hosts;
							if (hostStr) {
								console.log(` hostStr [${hostStr}] ... `);
								let hostList = hostStr;
								if (!Array.isArray(hostList)) {
									hostList = hostList.split(',');
								}
								hostList.forEach((d)=>{
									while (d.startsWith('"') || d.startsWith("'")) {
										d = d.substring(1);
									}
									while (d.endsWith('"') || d.endsWith("'")) {
										d = d.substring(0, d.length - 1);
									}
									p.cbList.push(d);
									if (p.env === 'UAT' || p.env === 'UAT02') {
										// 仅测试环境，才自动填入
										p.cbData.push(d);
									}
								});
							}
						}
					}
				});
			});
			this.params = params;
			// console.log(`params ... `, params);
			this.paramInfos = paramInfos;
			this.getJobsInfo(jobIds);
		}, // bakFlow
		/**
		 * 得到任务id列表，得到任务详情列表
		 * 2022-07-16
		 */
		getJobsInfo(jobIds) {
			const that = this;
			const url = this.baseURL + this.site.getConfiguration;
			const params = {
				code: 'publish-new-java',
				url: `/publish/jenkinsJob/selectByIds?ids=${jobIds.join(',')}`,
			};
			that.$get(url, params).then((res)=>{
				console.log(` bak [${params.url}] res ... `, res);
				if (res && res.code === 0 && res.object) {
					let bakRes = JSON.parse(res.object);
					console.log(` bakRes ... `, bakRes);
					if (bakRes.code === 0 && bakRes.data) {
						let jobInfos = bakRes.data;
						jobInfos.forEach((e)=>{
							console.log(e);
							let jInfo = that.paramInfos[e.jobId + ''];
							let paramInfos = JSON.parse(e.parameters);
							// console.log(` paramInfos ... `, paramInfos);
							if (paramInfos && paramInfos.forEach) {
								paramInfos.forEach((ep)=>{
									if (ep.name === 'version') {
										// jInfo.description = ep.description;
										that.$set(jInfo, 'description', ep.description);
										return true;
									}
								});
							}
						});
					}
					console.log(` that.paramInfos ... `, that.paramInfos);
				}

			}).catch((err)=>{
				console.log(err);
			});
		}, // getJobsInfo

		pub(i) {
			const that = this;
			this.$confirm('确定是否要单独回滚该组?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning',
				center: true
			}).then(() => {
				const paramMap = [];
				let datas = this.params[i];
				let hasErr = false;
				datas.forEach((item, ind)=>{
					let param = that.paramToParam(item, ind);
					if (!param) {
						hasErr = true;
					} else {
						paramMap.push(param);
					}
				});
				if (hasErr) {
					if (that.project_name != 'ZF') {
						that.$notify({
							title: '警告',
							message: `因存在未勾选节点的应用，所以不能回滚，请重新选择。`,
							type: 'warning',
							duration: 4000
						})
						return;
					} else {
						if (paramMap.length === 0) {
							that.$notify({
								title: '警告',
								message: `因还未有勾选节点的应用，所以不能回滚，请重新选择。`,
								type: 'warning',
								duration: 4000
							})
							return;
						}
					}
				}
				// const params = {
				// 	procInstId: this.id,
				// 	jobList: paramMap,
				// };
				// console.log(`pub [${i}] ... `, paramMap);
				// return;
				this.btnloading = true
				paramMap.userId = this.user_id.toString()
				const url = this.baseURL + this.site.rollbackreleaseJob;
				this.$postNoQS(url, paramMap).then(res => {
					console.log(` bak buildJenkinsJob ... `, res);
					that.btnloading = false;
					if (res.code == 0) {
						that.$notify({
							title: "成功",
							dangerouslyUseHTMLString: true,
							message: `分组${i + 1} 已经提交回滚`,
							type: 'success',
						});
						if (that.project_name !== 'ZF') { // 不是ZF就移除数据 2022-07-18
							that.params.splice(i, 1);
						}
						if(this.params.length==0){
							setTimeout(()=>{
								window.close()
							},500)
						}
					} else {
						that.$notify({
							title: '警告',
							message: res.mesg ? res.mesg : `分组${i + 1} 提交回滚失败`,
							type: 'warning',
							duration: 4000
						})
					}
				}).catch(()=>{
					// let res = ;
				});
			}).catch(() => {
			});
		},

		/**
		 * 将项目处理为要提交的内容
		 * add 2022-02-07
		 */
		paramToParam(param, ind) {
			console.log(` paramToParam job [${ind}] ... `, param);
			let pm = this.$copyObject(param.parameters);
			for (let k in pm) {
				let v = pm[k];
				if (k === 'node_list' || k === 'hosts') {
					if (param.cbData.length < 1) {
						return;
					}
					pm[k] = param.cbData.join(',');
				} else if (Array.isArray(v)) {
					pm[k] = v.join(',');
				}
			}
			console.log(this.project_name)
			if (this.project_name== 'BAS' || this.project_name== 'EBPAY' || this.project_name == "YIBIFU") {
				console.log(this.project_name)
				//BAS 回滚参数为action_type
				pm['action_type'] = pm['action']
			}
			const params = {
				env: param.env,
				// job_id: param.job_id,
				jobId: param.job_id,
				jobName: param.name,
				// project_name: param.project_name,
				projectName: param.project_name,
				// parameters: pm,
				paramMap: pm,
				appType:Number(this.category) ,
				batch:param.batch,
				processInstanceId:param.processInstanceId,
				title:param.title,
				userId:param.userId,
				userName:param.userName,
			};
			return params;
		}, // paramToParam
		del(i) {
			this.$confirm('确定是否要删除该组?', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning',
				center: true
			}).then(() => {
				this.params.splice(i, 1)
			})
		},
		editapp(row, i, index) {
			this.temp = Object.assign({}, row)
			console.log(i, index)
			this.$nextTick(() => {
				this.i1 = i
				this.i2 = index
			})
			this.appview = true
			console.log(this.temp)
		},
		updateData() {
			console.log(this.temp)
			this.params[this.i1][this.i2] = Object.assign({}, this.temp)
			this.appview = false
			console.log(this.params)
		},
		getstr(obj, state) {
			var index = obj.lastIndexOf("\&")
			if (state == 0) {
				obj = obj.substring(0, index)
			} else {
				obj = obj.substring(index + 1, obj.length)
			}
			return obj
		},
	 getparam(key,path) {
			var reg = new RegExp(key +'=([^&]*)')
            let obj = path.match(new RegExp(reg))
			return obj?obj[1]:''
		},
		handleSubmit() {
			console.log(this.params)
			const paramMap = [];
			const that = this;
			let hasErr = false;
			this.params.forEach((datas)=>{
				datas.forEach((item, ind)=>{
					let param = that.paramToParam(item, ind);
					if (!param) {
						hasErr = true;
					} else {
						paramMap.push(param);
					}
				});
			});
			console.log(paramMap)
			if (hasErr) {
				if (that.project_name != 'ZF') {
					that.$notify({
						title: '警告',
						message: `因存在未勾选节点的应用，所以不能回滚，请重新选择。`,
						type: 'warning',
						duration: 4000
					})
					return;
				} else {
					if (paramMap.length === 0) {
						that.$notify({
							title: '警告',
							message: `因还未有勾选节点的应用，所以不能回滚，请重新选择。`,
							type: 'warning',
							duration: 4000
						})
						return;
					}
				}
			}
			// const params = {
			// 	procInstId: this.id,
			// 	jobList: paramMap,
			// };
			// console.log(` handleSubmit ... `, params);
			// return;
			this.btnloading = true
			paramMap.userId = this.user_id.toString()
			const url = this.baseURL + this.site.rollbackreleaseJob;
			this.$postNoQS(url, paramMap).then(res => {
				console.log(` bak [${url}] ... `, res);
				that.btnloading = false;
				if (res.code == 0) {
					that.$notify({
						title: "成功",
						dangerouslyUseHTMLString: true,
						message: `已经提交回滚`,
						type: 'success',
					});
					if (that.project_name !== 'ZF') { // 不是ZF就移除数据 2022-07-18
						that.params = []; // 不再因为发布过就移除数据 2022-07-12
						setTimeout(()=>{
							window.close()
						},500)
					}
				} else {
					that.$notify({
						title: '警告',
						message: res.mesg ? res.mesg : `提交回滚失败`,
						type: 'warning',
						duration: 4000
					})
				}
			})
		}
	},
}
</script>
<style>
.el-form--label-top .el-form-item__label {
	padding: 0;
}
.gdiv {
	display: flex;
	flex-wrap: wrap;
}
.mode {
	width: calc(100% - 44px);
	margin-right: 20px;
	margin-bottom: 20px;
}
.gbox {
	width: 100%;
	height: 350px;
	padding: 10px;
	border: 1px solid #d6d2d2;
	box-sizing: border-box;
	overflow: auto;
	margin-top: 10px;
}
.bottom_fixed {
	position: absolute;
	bottom: 0;
	width: 100%;
	right: 0;
	background-color: #fff;
	height: 80px;
	line-height: 80px;
	z-index: 1000;
	text-align: right;
}
</style>