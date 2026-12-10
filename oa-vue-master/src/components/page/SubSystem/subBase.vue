<template><!-- 基础框架页 -->
	<div id="sub">
		<div id="sub_sys">
			<template v-if="pInfo.proj">
				<template v-if="pInfo.proj === 'domain'">
					<proj-domain :upperData="subData" @compreEvent="compreEvent">
					</proj-domain>
				</template>
				<template v-else-if="pInfo.proj === 'dns'">
					<proj-dns :upperData="subData" @compreEvent="compreEvent">
					</proj-dns>
				</template>
				<template v-else>
					不存在名为： {{pInfo.proj}}的系统
				</template>
			</template>
			<template v-else>
				<!-- TODO: 开发完成后，下面文字去掉 2022-03-02 -->
				初始化或切换项目状态
			</template>
		</div>
		<div id="sub_records">
			<el-row style="margin: 8px 0;padding-left: 8px;">
				流程标题：<el-input style="width: 300px" placeholder="请输入流程标题" v-model="process.title"> </el-input>
			</el-row>
			<!-- 待审核操作列表 -->
			<el-table :data="approves" max-height="330px" stripe border :header-cell-style="tableBgColor" size="medium">
				<el-table-column prop="pageName" label="所属菜单" align="center" width="240"></el-table-column>
				<el-table-column prop="apiName" label="操作行为" align="center" width="240">
					<template slot-scope="scope">
						<template v-if="scope.row.hasErr">
							{{scope.row.apiName}}<br />
							({{scope.row.reqInfo.name}})
						</template>
						<template v-else>
							{{scope.row.apiName}}
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="params.paramMap" label="操作值" align="center" >
					<template slot-scope="scope">
						<div v-if="scope.row.params && scope.row.params.paramMap" style="text-align: left;" v-html="showParamMap(scope.row.params)">
						</div>
						<template v-else>
							'-'
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="" label="备注" align="center" width="200">
					<template slot-scope="scope">
						<el-input type="textarea" :autosize="{ minRows: 2 }"  v-model="scope.row.remark"></el-input>
					</template>
				</el-table-column>
			</el-table>
			<div class="sub_records_buttons">
				<el-button :loading="loading.submit" @click="readyRelease">发布流程</el-button>
			</div>
		</div>
	</div>
</template>

<script>
import style from "@/styles/variables.scss";

import ProjDomain from "./domain/EntryPageDomain.vue";
import ProjDns from "./dns/EntryPageDns.vue";

export default {

	components: {
		ProjDomain, // 域名系统
		ProjDns, // 对抗系统
	},

	data() {
		return {
			tableBgColor: { // 通用列表样式
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			pInfo: {
				proj: '', // 相关项目
				path: '', // 相关项目的页面
				projObj: undefined, // 项目对象
			},
			projs: { // 简单处理对应关系
				domain: ProjDomain,
				dns: ProjDns,
			},
			subData: { // 用于嵌套页面数据传递用
				page: '',
			},
			approves: [], // 需要审核的操作列表
			process: { // 流程相关数据，主要用于发布
				title: '', // 流程标题
				type: '',
				processId: '',
				userId: '',
			},
			loading: {
				submit: false,
			},
		};
	},
	watch: {
		'$route': function() {
			this.tryChangeRoute('watch');
		}, // watch.'$route'
	},
	created() {
		// console.log(` created ... `);
		const userData = JSON.parse(sessionStorage.getItem('user'));
		if (userData && userData.user && userData.user.id) {
			this.process.userId = userData.user.id;
		}
		// console.log(this.$route);
		this.tryChangeRoute('created');
		// console.log(this.$router);
	},
	mounted(){
		// console.log(` mounted ... `);
		// console.log(this.$route);
		this.tryChangeRoute('mounted');
	},
	methods: {
		/**
		 * 获取后端的title
		 * 2022-04-14
		 */
		getTitle() {
			const self = this;
			const url = self.baseURL + self.site.subSys.getProcessTitle;
			let projName = '';
			switch(this.pInfo.proj) {
				case 'domain':
					projName = 'domain2';
					break;
				case 'dns':
					projName = 'dns';
					break;
				default:
					console.log('no exist project');
					return;
			}
			const params = {
				type: projName
			};
			self.$get(url, params).then((res) => {
				// console.log(` bak [${url}] ... `, res);
				if (res && res.code + '' === '0' && res.data) {
					self.process.title = res.data;
				}
			});
		}, // getTitle
		/**
		 * 尝试进行页面转换
		 * add 2022-03-01
		 */
		tryChangeRoute(source) {
			// console.log(` tryChangeRoute [${source}] ... `);
			let route = this.$route;
			let proj = route.path.substring(8);
			let routePath = (route.query && route.query.p) ? route.query.p : '';
			console.log(` this page [${proj}] -> [${routePath}] ... `);
			if (this.pInfo.proj != proj || this.pInfo.path != routePath) {
				this.changeRoute(proj, routePath);
			}
		}, // tryChangeRoute
		/**
		 * 具体的页面变换操作
		 * add 2022-03-01
		 */
		changeRoute(proj, routePath) {
			// console.log(` \t -> to change [${proj}] -> [${routePath}] ... `);
			let projObj = this.projs[proj];
			// console.log(` -->[${proj}]`, projObj);
			if (this.pInfo.proj !== proj) {
				if (this.pInfo.proj) {
					this.pInfo.proj = '';
				}
				// 变更项目同时，清空审核
				this.clearApproval();
				this.pInfo.path = routePath;
				this.pInfo.projObj = projObj;
				this.subData.page = routePath ? routePath : projObj.defPath;
				this.pInfo.proj = proj;
				this.getTitle(); // 请求标题 2022-04-14
			} else {
				this.pInfo.path = routePath;
				this.pInfo.projObj = projObj;
				this.subData.page = routePath ? routePath : projObj.defPath;
			}
		}, // changeRoute
		/**
		 * 综合事件
		 */
		compreEvent(name, params) {
			// console.log(` compreEvent [${name}] ... `, params);
			switch (name) {
				case 'approval':
					this.addApproval(params);
					break;
			}
		}, // compreEvent
		/**
		 * 清空当前审核消息
		 */
		clearApproval() {
			this.approves = [];
			this.process.type = '';
			this.process.processId = '';
		}, // clearApproval
		/**
		 * 新增需要审核的操作
		 */
		addApproval(data) {
			if (data.remark === undefined) {
				// 备注
				data.remark = '';
			}
			// console.log(` addApproval -> [${JSON.stringify(data)}] ... `);
			this.approves.push(data);
		}, // addApproval
		/**
		 * 显示请求参数
		 * 2022-03-28
		 */
		showParamMap(params) {
			let cont = '';
			if (params.operDesc) {
				let operDesc = params.operDesc;
				if (typeof(operDesc) === 'string') {
					try {
						operDesc = JSON.parse(operDesc);
					} catch (e) {
					}
				}
				if (Array.isArray(operDesc)) {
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
					cont = operDesc;
				}
			}
			cont += JSON.stringify(params.paramMap);
			return cont;
		}, // showParamMap
		/**
		 * 得到流程流程最新ID
		 * 2022-03-04
		 */
		getProcessLastId(andRelease) {
			// console.log(` getProcessLastId ... `);
			const self = this;
			self.$get(self.baseURL + self.site.subSys.processLastId).then((res) => {
				// console.log(` bak [${self.site.subSys.processLastId}] ... `, res);
				if (res && res.object) {
					let id = res.object;
					let type = '';
					if (typeof(id) === 'string') {
						if (id.indexOf(':') !== -1) {
							type = id.substring(0, id.indexOf(':'));
						}
					}
					if (type) {
						self.process.processId = id;
						self.process.type = type;
						if (andRelease === true) {
							self.release();
						}
						return;
					}
				}
				self.$message.error(`接口${self.site.subSys.processLastId}:返回出现问题...`);
				self.loading.submit = false;
			});
		}, // getProcessLastId
		/**
		 * 准备发布操作
		 * 2022-03-04
		 */
		readyRelease() {
			this.loading.submit = true;
			if (this.process.processId) {
				this.release();
				return;
			}
			this.getProcessLastId(true);
		}, // readyRelease
		/**
		 * 进行发布操作
		 * 2022-03-04
		 */
		release() {
			// console.log(` release [${this.process.processId}] ... `);
			const self = this;
			const detail = this.splicingDetail();
			if (!detail) {
				self.$message.error(`还没有需要审核的数据...`);
				self.loading.submit = false;
				return;
			}
			const params = {
				type: self.process.type,
				title: self.process.title ?  self.process.title : `【${self.pInfo.projObj.pageName}】${this.$moment(new Date()).format('YYYY-MM-DD HH:mm')}`,
				userId: self.process.userId,
				keyWord: self.pInfo.proj,
				detail: detail,
			};
			// const url = self.baseURL + self.site.processStart + '/' + self.process.processId;
			const url = self.baseURL + self.site.taskStart + '/' + self.process.processId;
			// console.log(` release [${url}] ... [${JSON.stringify(params)}] ... `);
			// debugger
			// return;
			self.$post(url, params).then((res) => {
				// console.log(` bak [${url}] ... `, res);
				if (res && res.msg) {
					self.$message.info(res.msg);
				}
				// 成功后，先不管页面如何，先清掉流程相关信息
				self.clearApproval();
				// 获取新的title
				self.getTitle();
				self.loading.submit = false;
			});
		}, // release
		/**
		 * 拼接详情
		 * 2022-03-04
		 */
		splicingDetail() {
			if (!this.approves.length) {
				return undefined;
			}
			let details = [{
				status: '待审核详情'
			}];
			let approveList = [];
			for (let ind in this.approves) {
				let appro = this.approves[ind];
				console.log(` appro ${ind} ... `, appro);
				approveList.push({
					operateTypeId: appro.bakData.id,
					url: appro.params.url,
					remark: appro.remark,
					paramMap: appro.params.paramMap,
					operDesc: typeof(appro.params.operDesc) === 'object' ? JSON.stringify(appro.params.operDesc) : appro.params.operDesc,
				});
			}
			details.push({
				id: 'approveList',
				name: '审核列表',
				value: approveList,
			});
			return JSON.stringify([details]);
		}, // splicingDetail
	},
}
</script>

<style lang="scss" scoped>
#sub_sys {
	position: relative;
	margin: 8px;
	width: auto;
	min-width: 800px;
	height: calc(100vh - 480px);
	min-height: 680px;
	overflow-x: hidden;
	overflow-y: auto;
	background-color: #C1C1C1;
	border: 1px solid #C1C1C1;
	border-radius: 4px;
}
#sub_records {
	position: relative;
	margin: 8px;
	width: auto;
	min-width: 800px;
	height: 380px;
	overflow: hidden;
	.sub_records_buttons {
		position: absolute;
		bottom: 0px;
		width: 100%;
		height: 36px;
		display: flex;
		justify-content: flex-end;
	}
}
</style>
<!-- 子系统 -->
<style lang="css">
/** 子页面窗体 */
#sub_sys .proj_container {
	padding: 4px;
	width: 100%;
	height: 100%;
	overflow: hidden;
	border-radius: 4px;
}
#sub_sys .proj_container #proj_container_menus {
	margin-bottom: 8px;
	/* padding-left: 96px; */
	width: 100%;
	height: 62px;
	display: flex;
}
#sub_sys .proj_container #proj_container_menus .proj_container_title {
	margin-right: 6px;
	width: 114px;
	height: 62px;
	font-size: 18px;
	background-color: #FFFFFF;
	display: flex;
	align-items: center;
	justify-content: center;
}
#sub_sys .proj_container #proj_container_menus .el-menu--horizontal {
	width: calc(100% - 120px);
}
#sub_sys .proj_container #proj_container_page {
	width: 100%;
	/* height: auto; */
	height: calc(100% - 70px);
	overflow-x: hidden;
	overflow-y: auto;
	background-color: aliceblue;
}
/** 通用分页组件 */
#sub_sys .sub_domain_pagination {
	position: absolute;
	right: 4px;
	bottom: 4px;
	background-color: rgba(255, 255, 255, 0.75);
	display: flex;
	justify-content: flex-end;
}
#sub_sys .sub_domain_pagination_placeholder {
	width: 100%;
	height: 42px;
}
</style>
