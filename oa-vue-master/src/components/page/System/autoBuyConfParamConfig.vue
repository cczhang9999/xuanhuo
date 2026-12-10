<template>
	<!-- 域名自动购买及自动配置流程参数配置 -->
	<div class="content-main">
		<el-tabs v-model="activeName" class="demo-tabs">
			<el-tab-pane label="旧版" :name="'a'">
				<div class="filter-container card-search">
					<el-select v-model="temp.projectName" class="filter-item" style="width:160px;" size="small"
						suffix-icon="el-icon-search" placeholder="项目搜索" @change="selFilter('projectName')" filterable
						clearable>
						<el-option v-for="item in data.projObjs" :label="item.nm + (item.dc ? `(${item.dc})` : '')"
							:value="item.nm" :key="item.id"></el-option>
					</el-select>

					<el-select v-model="temp.env" class="filter-item" style="margin-left: 16px;width:160px;"
						size="small" suffix-icon="el-icon-search" placeholder="环境搜索" @change="selFilter('env')"
						clearable>
						<el-option value="PRD"></el-option>
						<el-option value="UAT"></el-option>
						<el-option value="UAT02"></el-option>
						<el-option value="UATGAY"></el-option>
						<el-option value="PRODGAY"></el-option>
					</el-select>

					<el-input v-model="temp.app" class="filter-item" style="margin-left: 16px;width:320px;" size="small"
						suffix-icon="el-icon-search" placeholder="应用模糊搜索" @change="selFilter('app')"
						clearable></el-input>

					<template v-if="(sels.projectName || sels.env || sels.app)">
						<el-button style="margin-left: 16px;" class="filter-item" type="primary" size="small"
							icon="el-icon-refresh" @click="resetSel">
							清空选项
						</el-button>
					</template>

					<div class="block"></div>
					<el-button style="margin-left: 24px" class="filter-item" size="mini" type="primary"
						icon="el-icon-plus" @click="readyAddConf">
						新增配置
					</el-button>
				</div>

				<el-table v-loading="load.list" :header-cell-style="tableBgColor" :data="data.list" stripe border
					size="medium">
					<el-table-column prop="projectName" label="项目" align="center" width="80px">
						<template scope="scope">
							<div style="cursor: pointer;" @dblclick="clickFilter('projectName', scope.row.projectName)">
								{{ scope.row.projectName }}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="env" label="环境" align="center" width="80px">
						<template scope="scope">
							<div style="cursor: pointer;" @dblclick="clickFilter('env', scope.row.env)">
								{{ scope.row.env }}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="app" label="应用" align="center">
						<template scope="scope">
							<div style="cursor: pointer;" @dblclick="clickFilter('app', scope.row.app)">
								{{ scope.row.app }}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="gitlabProjectId" label="gitlab项目id" align="center" width="120px">
						<template scope="scope">
							<template v-if="scope.row.gitlabProject">{{ scope.row.gitlabProject }}
								({{ scope.row.gitlabProjectId }})</template>
							<template v-else>{{ scope.row.gitlabProjectId }}</template>
						</template>
					</el-table-column>
					<el-table-column prop="branch" label="分支" align="center" width="80px"></el-table-column>
					<el-table-column prop="gitlabAccount" label="gitlab账号" align="center"></el-table-column>
					<el-table-column label="gitlab密码" align="center" width="100px">
						<template slot-scope="scope">
							{{ scope.row.gitlabPassword ? '有' : '无' }}
						</template>
					</el-table-column>
					<el-table-column prop="gitlabPath" label="gitlab地址" align="center"></el-table-column>
					<el-table-column prop="validPath" label="验证路径" align="center"></el-table-column>
					<el-table-column prop="remark" label="备注" align="center" min-width="40px"></el-table-column>
					<el-table-column prop="updateUser" label="修改人" align="center" width="100px"></el-table-column>
					<el-table-column prop="updateTime" label="更新时间" align="center" width="100px"></el-table-column>
					<el-table-column abel="操作" align="center" width="140px">
						<template slot-scope="scope">
							<el-button style="color: #00adb5" size="mini" type="text" icon="el-icon-edit"
								@click="readyUpdConf(scope.row)">编辑</el-button>
							<el-popconfirm :title="`确定删除当前配置？`" confirm-button-text="删除" @confirm="delConf(scope.row)">
								<el-button slot="reference" style="margin-left: 10px;color: #e6a23c" size="mini"
									type="text" icon="el-icon-delete" :disabled="load.list">
									删除
								</el-button>
							</el-popconfirm>
						</template>
					</el-table-column>
				</el-table>
				<footer class="footer clearfix">
					<div class="pagination">
						<el-pagination background :page-size="page.size" layout="total"
							:total="page.total"></el-pagination>
					</div>
				</footer>


				<!-- 添加、修改敏感词 -->
				<el-dialog :visible.sync="dlg.add" width="640px" :close-on-click-modal="false" v-dialogDrag>
					<template slot="title">
						<div>
							<template v-if="fData.isAdd">
								<i class="el-icon-plus" /><span>新增配置</span>
							</template>
							<template v-else>
								<i class="el-icon-edit" /><span>编辑配置</span>
							</template>
						</div>
					</template>
					<el-form ref="dataForm" :model="fData" :rules="rules" label-position="right" label-width="110px">
						<el-form-item prop="projectId" label="项目" size="mini">
							<el-select v-model="fData.projectId" style="width: 100%;" size="small" placeholder="请选择项目"
								filterable clearable>
								<el-option v-for="item in data.projObjs"
									:label="item.nm + (item.dc ? `(${item.dc})` : '')" :value="item.id"
									:key="item.id"></el-option>
							</el-select>
						</el-form-item>
						<el-form-item prop="env" label="环境" size="mini">
							<el-select v-model="fData.env" style="width: 100%;" size="small" placeholder="请选择环境"
								filterable clearable>
								<el-option value="PRD"></el-option>
								<el-option value="UAT"></el-option>
								<el-option value="UAT02"></el-option>
								<el-option value="UATGAY"></el-option>
								<el-option value="PRODGAY"></el-option>
							</el-select>
						</el-form-item>
						<el-form-item prop="app" label="应用" size="mini">
							<el-input v-model="fData.app" placeholder="请输入应用" :maxlength="128" clearable></el-input>
						</el-form-item>
						<el-form-item prop="gitlabProjectId" label="Gitlab项目id" size="mini">
							<el-input v-model="fData.gitlabProjectId" placeholder="请输入gitlab项目id" :maxlength="20"
								clearable></el-input>
						</el-form-item>
						<el-form-item prop="branch" label="分支" size="mini">
							<el-input v-model="fData.branch" placeholder="请输入分支" :maxlength="64" clearable></el-input>
						</el-form-item>
						<el-form-item prop="gitlabPath" label="Gitlab地址" size="mini">
							<el-input v-model="fData.gitlabPath" placeholder="请输入gitlab地址" :maxlength="512"
								clearable></el-input>
						</el-form-item>
						<el-form-item prop="gitlabAccount" label="Gitlab账号" size="mini">
							<el-input v-model="fData.gitlabAccount" placeholder="请输入gitlab账号" :maxlength="128"
								clearable></el-input>
						</el-form-item>
						<el-form-item prop="gitlabPassword" label="Gitlab密码" size="mini"
							:rules="fData.id ? {} : { required: true, message: '请输入gitlab密码', trigger: 'blur' }">
							<el-input v-model="fData.gitlabPassword" placeholder="请输入gitlab密码" :maxlength="128"
								show-password clearable></el-input>
						</el-form-item>
						<el-form-item prop="validPath" label="验证路径" size="mini">
							<el-input v-model="fData.validPath" placeholder="请输入验证路径" :maxlength="512"
								clearable></el-input>
						</el-form-item>
						<el-form-item prop="remark" label="备注" size="mini">
							<el-input v-model="fData.remark" type="textarea" :rows="2" placeholder="请输入备注"
								:maxlength="512" clearable>
							</el-input>
						</el-form-item>
					</el-form>
					<div slot="footer" class="dialog-footer">
						<el-button size="mini" @click="dlg.add = false">取&nbsp;&nbsp;消</el-button>
						<el-button v-if="fData.isAdd" size="mini" type="primary" icon="el-icon-check"
							:disabled="load.add" @click="addConf()">创&nbsp;&nbsp;建</el-button>
						<el-button v-else size="mini" type="primary" icon="el-icon-check" :disabled="load.add"
							@click="updConf()">更&nbsp;&nbsp;新</el-button>
					</div>
				</el-dialog>
			</el-tab-pane>
			<el-tab-pane label="新版" :name="'b'">
				<iframe v-if="NODE_ENV" class="iframe"
					src="https://flow-control-uat.zfit888.com/#/oa/domainAutoConfig"></iframe>
				<iframe v-else class="iframe" :src="urlSrc"></iframe>

			</el-tab-pane>
		</el-tabs>



	</div>
</template>

<script>
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
	data() {
		return {
			urlSrc: `https://flow-control.${getHost()}.com/#/oa/domainAutoConfig`,
			activeName: 'b',
			NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
			tableBgColor: {
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			temp: {
				projectName: '', // 项目
				env: '', // 环境
				app: '', // 应用
			},
			sels: {
				projectName: '', // 项目
				env: '', // 环境
				app: '', // 应用
			},
			fData: {
				isAdd: true,
				id: '', // 数据id，对应更新
				projectId: '', // 项目id，名字动态获取
				env: '', // 环境
				app: '', // 目标app
				gitlabProjectId: '', // git项目id 2023-07-20
				branch: '', // 分支
				gitlabPath: '', // git上路径
				gitlabAccount: '', // git账号
				gitlabPassword: '', // git密码
				validPath: '', // 验证路径
				remark: '', // 备注
			},
			data: {
				list: [], // 配置列表
				projObjs: {}, // 配置用项目列表
			},
			page: {
				page: 1,
				size: 100,
				total: 0,
			},
			dlg: {
				add: false, // 新增弹窗
			},
			rules: {
				projectId: [
					{ required: true, message: '请选择项目', trigger: 'blur' }
				],
				env: [
					{ required: true, message: '请选择环境', trigger: 'blur' }
				],
				app: [
					{ required: true, message: '请输入应用', trigger: 'blur' }
				],
				gitlabProjectId: [
					{ required: true, message: '请输入gitlab项目id', trigger: 'blur' }
				],
				branch: [
					{ required: true, message: '请输入分支', trigger: 'blur' }
				],
				gitlabPath: [
					{ required: true, message: '请输入gitlab地址', trigger: 'blur' }
				],
				gitlabAccount: [
					{ required: true, message: '请输入gitlab账号', trigger: 'blur' }
				],
				validPath: [
					{ required: true, message: '请输入验证路径', trigger: 'blur' }
				],
			},
			load: {
				list: false, // 列表等待
				add: false, // 新增修改等待
				del: false, // 删除等待
			},
		}
	},
	mounted() {
		this.initData();
		this.getDatas();
	},
	methods: {
		initData() {
			// console.log(` initData ... `);
			const that = this;
			const url = this.baseURL + this.site.domainConf.projects;
			that.$get(url).then((res) => {
				// console.log(` bak ${url} ... `, res);
				let projObjs = {};
				if (res && res.code === 0 && res.object && Array.isArray(res.object)) {
					res.object.forEach((d) => {
						// createdAt: "2021-03-16 15:41:11"
						// desc: "原SKG"
						// id: 5
						// name: "JPS站"
						// process: true
						// sort: 0
						// updatedAt: "2022-03-02 14:38:14"
						projObjs[d.id + ''] = {
							id: d.id + '',
							nm: d.name,
							dc: d.desc,
							ds: false, // 是否不可用
						};
					});
				}
				that.data.projObjs = projObjs;
			});
		}, // initData

		clickFilter(key, val) {
			if (this.temp[key] !== val) {
				this.temp[key] = val;
			} else {
				this.temp[key] = '';
			}
			this.selFilter(key);
		}, // clickFilter

		selFilter(key) {
			if (this.sels[key] === this.temp[key]) {
				// 相同内容
				return;
			}
			this.sels[key] = this.temp[key];
			this.page.page = 1;
			this.getDatas();
		}, // selFilter

		resetSel() {
			if (!this.sels.projectName && !this.sels.env && !this.sels.app) {
				return;
			}
			this.temp = {
				projectName: '', // 项目
				env: '', // 环境
				app: '', // 应用
			};
			this.sels = {
				projectName: '', // 项目
				env: '', // 环境
				app: '', // 应用
			};
			this.page.page = 1;
			this.getDatas();
		}, // resetSel

		getDatas() {
			// console.log(` getDatas ... `);
			const params = {
				limit: this.page.size,
				page: this.page.page,
			};
			if (this.sels.projectName) {
				params['projectName'] = this.sels.projectName;
			}
			if (this.sels.env) {
				params['env'] = this.sels.env;
			}
			if (this.sels.app) {
				params['app'] = this.sels.app;
			}
			const that = this;
			that.load.list = true;
			const url = this.baseURL + this.site.domainConf.list;
			that.$get(url, params).then((res) => {
				// console.log(` bak ${url} [${JSON.stringify(params)}] ... `, res);
				that.load.list = false;
				let bakArr = [];
				let total = 0;
				if (res && res.code === 0 && res.object && res.object.content) {
					bakArr = res.object.content;
					total = res.object.totalElements;
				}
				that.data.list = bakArr;
				that.page.total = total;
			});
		}, // getDatas

		readyAddConf() {
			// projectId:12 //项目id
			// projectName:ZF //项目名称
			// env:PRD //环境
			// app:pro-txzf-nginx //应用
			// gitlabPath:http://gitlab.afj0ysw5e40.com/SA/yuming-dev.git //gitlab 地址
			// gitlabAccount:sso-dev //gitlab账号
			// gitlabPassword:37c3a85c640afb //gitlab密码
			// remark:测试 // 备注
			this.fData = {
				isAdd: true,
				id: '', // 数据id，对应更新
				projectId: '', // 项目id，名字动态获取
				env: '', // 环境
				app: '', // 目标app
				gitlabProjectId: '',  // git项目id 2023-07-20
				branch: '', // 分支 2023-07-08
				gitlabPath: '', // git上路径
				gitlabAccount: '', // git账号
				gitlabPassword: '', // git密码
				validPath: '', // 验证路径
				remark: '', // 备注
			}
			this.dlg.add = true;
		}, // readyAddConf
		readyUpdConf(data) {
			// console.log(` in readyUpdConf ... `, data);
			this.fData = {
				isAdd: false,
				id: data.id, // 数据id，对应更新
				projectId: data.projectId + '', // 项目id，名字动态获取
				env: data.env, // 环境
				app: data.app, // 目标app
				gitlabProjectId: data.gitlabProjectId, // git项目id 2023-07-20
				branch: data.branch, // 分支 2023-07-08
				gitlabPath: data.gitlabPath, // git上路径
				gitlabAccount: data.gitlabAccount, // git账号
				gitlabPassword: '', // git密码
				validPath: data.validPath, // 验证路径
				remark: data.remark, // 备注
			}
			this.dlg.add = true;
		}, // readyUpdConf

		addConf() {
			// console.log(` addconf ... `, this.fData);
			// return;
			const that = this;
			this.$refs["dataForm"].validate((valid) => {
				if (valid) {
					that.load.add = true;
					let project = that.data.projObjs[that.fData.projectId];
					if (!project) {
						that.$notify({
							title: "失败",
							message: '请有效选择项目',
							type: "error",
							duration: 3500,
						});
						return;
					}
					const params = {
						projectId: that.fData.projectId, // 项目id，名字动态获取
						projectName: project.nm, // 项目id，名字动态获取
						env: that.fData.env, // 环境
						app: that.fData.app, // 目标app
						gitlabProjectId: that.fData.gitlabProjectId, // git项目id 2023-07-20
						branch: that.fData.branch, // 分支 2023-07-08
						gitlabPath: that.fData.gitlabPath, // git上路径
						gitlabAccount: that.fData.gitlabAccount, // git账号
						gitlabPassword: that.fData.gitlabPassword, // git密码
						validPath: that.fData.validPath, // 验证路径
						remark: that.fData.remark.trim(), // 备注
					};
					const url = that.baseURL + that.site.domainConf.add;
					that.$post(url, params, true).then((res) => {
						// console.log(` addConf bak ... `, res);
						that.load.add = false;
						if (res.code === 0) {
							that.getDatas();
							that.$notify({
								title: "成功",
								message: res.msg,
								type: "success",
								duration: 3500,
							});
							that.dlg.add = false;
						} else {
							that.$notify({
								title: "失败",
								message: res.msg,
								type: "error",
								duration: 3500,
							});
						}
					}).catch((err) => {
						that.load.add = false;
					});
				}
			});
		}, // addConf
		updConf() {
			// console.log(` updConf ... `, this.fData);
			const that = this;
			this.$refs["dataForm"].validate((valid) => {
				if (valid) {
					that.load.add = true;
					let project = that.data.projObjs[that.fData.projectId];
					if (!project) {
						that.$notify({
							title: "失败",
							message: '请有效选择项目',
							type: "error",
							duration: 3500,
						});
						return;
					}
					const params = {
						id: that.fData.id, // 数据id，对应更新
						projectId: that.fData.projectId, // 项目id，名字动态获取
						projectName: project.nm, // 项目id，名字动态获取
						env: that.fData.env, // 环境
						app: that.fData.app, // 目标app
						gitlabProjectId: that.fData.gitlabProjectId, // git项目id 2023-07-20
						branch: that.fData.branch, // 分支 2023-07-08
						gitlabPath: that.fData.gitlabPath, // git上路径
						gitlabAccount: that.fData.gitlabAccount, // git账号
						gitlabPassword: that.fData.gitlabPassword, // git密码
						validPath: that.fData.validPath, // 验证路径
						remark: that.fData.remark.trim(), // 备注
					};
					const url = that.baseURL + that.site.domainConf.upd;
					that.$post(url, params).then((res) => {
						// console.log(` updConf [${that.fData.id}] bak ... `, res);
						that.load.add = false;
						if (res.code === 0) {
							that.getDatas();
							that.$notify({
								title: "成功",
								message: res.msg,
								type: "success",
								duration: 3500,
							});
							that.dlg.add = false;
						} else {
							that.$notify({
								title: "失败",
								message: res.msg,
								type: "error",
								duration: 3500,
							});
						}
					}).catch((err) => {
						debugger
						that.load.add = false;
					});
				}
			});
		}, // updConf
		delConf(data) {
			// console.log(` in delConf ...`, data);
			const that = this;
			that.load.list = true;
			const url = that.baseURL + that.site.domainConf.del + data.id;
			that.$delete(url).then((res) => {
				// console.log(` delConf [${data.id}] bak ... `, res);
				that.load.list = false;
				if (res.code === 0) {
					that.getDatas();
					that.$notify({
						title: "成功",
						message: res.msg,
						type: "success",
						duration: 3500,
					});
				} else {
					that.$notify({
						title: "失败",
						message: res.msg,
						type: "error",
						duration: 3500,
					});
				}
			}).catch((err) => {
				that.load.list = false;
			});
		}, // delConf

	},
}
</script>

<style lang="scss" scoped>
.content-main {
	.filter-container {
		width: 100%;
		display: flex;
		// align-items: center;
		justify-content: center;

		.block {
			flex: auto;
		}
	}
}

.iframe {
	width: 100%;
	height: 700px;
}

.content-main {
	overflow: auto;
}
</style>
