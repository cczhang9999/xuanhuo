<template>
	<!-- 配置管理/权限管理 -->
	<div class="sub_domain_cg">
		<div class="sub_domain_header">
			<el-row>
				<el-col :span="8">
					<el-input v-model="temp.roleName" placeholder="模糊搜索角色名" @keyup.enter.native="changeSels('roleName')" @clear="changeSels('roleName')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">角色名搜索</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('roleName')"></el-button>
					</el-input>
				</el-col>
			</el-row>
		</div>
		<div class="sub_domain_list">
			<el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor" size="medium"><!-- 数据表部分 -->

				<el-table-column prop="name" label="角色名称" align="center" ></el-table-column>
				<el-table-column prop="created_at" label="创建时间" align="center" ></el-table-column>
				<el-table-column prop="updated_at" label="更新时间" align="center" ></el-table-column>
				<el-table-column label="操作" align="center" >
					<template slot-scope="scope">
						<div style="display:inline-block;margin-right: 8px;color:#1890ff;" @click="openProjAuth(scope.row)">项目权限</div>
						<div style="display:inline-block;margin-right: 8px;color:#1890ff;" @click="openTagAuth(scope.row)">标签权限</div>
					</template>
				</el-table-column>
			</el-table>
			<div class="sub_domain_pagination">
				<el-pagination background @size-change="changePaginationSize" @current-change="changePaginationPage" :page-sizes="pagination.pageSizes" :page-size="pagination.size" :current-page="pagination.page" layout="total, sizes, prev, pager, next, jumper" :total="pagination.total"></el-pagination>
			</div>
			<div class="sub_domain_pagination_placeholder"></div>
		</div>
		<el-dialog :title="sels.rName+'的项目权限'" class="domain_dialog" :visible.sync="show.projAuth">
			<el-alert title="注意：先分配项目，再分配标签，分配项目后才能看到项目下的标签，
			标签权限只能分配标签，树结构只是为了方便勾选和区分" type="info" show-icon>
			</el-alert>
			<div class="dialog_tree">
				<el-tree :data="list.projAuths" ref="projTree" show-checkbox node-key="id" :current-node-key="sels.selProj" :default-checked-keys="list.roleProjAuths"></el-tree>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button size="small" type="info" icon="el-icon-close" @click="show.projAuth = false;">取 消</el-button>
				<el-button size="small" type="primary" icon="el-icon-check" @click="submitProjAuth()">确 定</el-button>
			</div>
		</el-dialog>
		<el-dialog :title="sels.rName+'的标签权限'" class="domain_dialog" :visible.sync="show.tagAuth">
			<el-alert title="注意：先分配项目，再分配标签，分配项目后才能看到项目下的标签，
			标签权限只能分配标签，树结构只是为了方便勾选和区分" type="info" show-icon>
			</el-alert>
			<div class="dialog_tree">
				<el-tree :data="list.tagAuths" ref="tagTree" show-checkbox node-key="id" :current-node-key="sels.selTag" :default-checked-keys="list.roleTagAuths" :default-expand-all="true"></el-tree>
			</div>
			<div>
			<div slot="footer" class="dialog-footer">
				<el-button size="small" type="info" icon="el-icon-close" @click="show.tagAuth = false;">取 消</el-button>
				<el-button size="small" type="primary" icon="el-icon-check" @click="submitTagAuth()">确 定</el-button>
			</div>
			</div>
		</el-dialog>
	</div>
</template>

<script>
// 页面样式
import style from "@/styles/variables.scss";

import { subReq, ssoReq } from "./../subReqDomain"; // 通用请求模块

const pageName = '配置管理/权限管理';
const pagePath = 'admin/tagsAuth';

export default {
	name: 'AdminTagsauth',
	menuName: pageName, // 用于功能页菜单显示控制
	menuPath: pagePath, // 用于功能页菜单显示控制
	data() {
		return {
			tableBgColor: { // 通用列表样式
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			pageName: pageName,
			temp: { // 对应sels的临时内容
				roleName: '',
			},
			sels: {
				roleName: '', // 项目名模糊搜索
				roleId: '', // 相关角色id
				rName: '', 
				projs: [], //
				tags: [], // 
				selProj: '', // 
				selTag: '', // 
			},

			pagination: { // 列表分页
				size: 10,
				page: 1,
				total: 0,
				pageSizes: ['10', '20', '50', '100', '500', '1000'],
			},
			list: {
				datas: [],
				tags: [], // 标签列表
				projAuths: [], // 一次性全部项目权限列表
				tagAuths: [], // 一次性全部标签权限列表
				projTags: {}, // 项目相关标签
				roleProjAuths: [], // 角色相关项目权限列表
				roleTagAuths: [], // 角色相关标签权限列表
			},
			show: {
				projAuth: false,
				tagAuth: false,
			},
			loading: {
				list: false,
			},

		};
	},
	created() {
		this.allTagAuths();
		this.getDatas();
	}, // created
	methods: {
		/**
		 * 所有标签
		 */
		allTagAuths() {
			console.log(` allTagAuths ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_tag_auth',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				// let authArr = [];
				let projTags = {};
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
					res.data.forEach((item)=>{
						let pId = item.project_id + '';
						let ta = {
							id: item.id,
							label: item.name,
							pId: pId,
							tp: 'tag',
						};
						// authArr.push(ta);
						let pt = projTags[pId];
						if (!pt) {
							pt = [];
							projTags[pId] = pt;
						}
						pt.push(ta);
					});
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.tags = bakArr;
				// that.list.tagAuths = authArr;
				that.list.projTags = projTags;
				that.allProjectAuths();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // allTags
		/**
		 * 所有项目
		 */
		allProjectAuths() {
			console.log(` allProjectAuths ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_project_auth',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let authArr = [];
				let tagAuthArr = [];
				if (res.data && Array.isArray(res.data)) {
					res.data.forEach((item)=>{
						let ta = {
							id: item.id,
							label: item.name,
						};
						let pt = that.list.projTags[item.id + ''];
						if (pt) {
							tagAuthArr.push({
								id: item.id + '',
								label: item.name,
								children: pt,
							});
						} else {
							authArr.push(ta);
						}
					});
				}
				console.log(` bData ${reqInfo.urlName} ... `, authArr, tagAuthArr);
				that.list.projAuths = authArr;
				that.list.tagAuths = tagAuthArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // allProjects
		/**
		 * 通用文字搜索
		 */
		changeSels(fieldName) {
			console.log(` changeSels [${fieldName}] ... `);
			this.sels[fieldName] = this.temp[fieldName].trim();
			this.getDatas();
		}, // changeSels

		/**
		 * 打开项目权限弹窗
		 */
		openProjAuth(data) {
			console.log(` openProjAuth ... `, data);
			this.sels.roleId = data.id;
			this.sels.rName = data.name;
			const params = {
				role_id: this.sels.roleId,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_project_auth',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					res.data.forEach((item)=>{
						bakArr.push(item.id);
					});
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.roleProjAuths = bakArr;
				if (that.$refs.projTree && that.$refs.projTree.setCheckedNodes) {
					that.$refs.projTree.setCheckedNodes(bakArr);
				}
				that.show.projAuth = true;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // openProjAuth
		/**
		 * 打开标签权限弹窗
		 */
		openTagAuth(data) {
			console.log(` openTagAuth ... `, data);
			this.sels.roleId = data.id;
			this.sels.rName = data.name;
			const params = {
				role_id: this.sels.roleId,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_tag_auth',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data) {
					res.data.tags && res.data.tags.forEach(e => {
						bakArr.push(e.id)
					})
					res.data.project && res.data.project.forEach(a => {
						bakArr.push(a)
					})
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.roleTagAuths = bakArr;
				// that.sels.selTag = bakArr.join(',');
				if (that.$refs.tagTree && that.$refs.tagTree.setCheckedNodes) {
					that.$refs.tagTree.setCheckedNodes(bakArr);
				}
				that.show.tagAuth = true;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // openTagAuth

		submitProjAuth() {
			console.log(` submitProjAuth [${this.sels.selProj}]... `);
			this.sels.selProj = this.sels.selProj.substring(this.sels.selProj.indexOf(',') + 1);
			console.log(` new selProj [${this.sels.selProj}] ... `);
			const nodes = this.$refs.projTree.getCheckedNodes();
			let ids = [];
			let names = [];
			nodes.forEach((item)=>{
				ids.push(item.id);
				names.push(item.label);
			});
			const params = {
				role_id: this.sels.roleId,
				project_id_list: ids,
			};
			const paramsDesc = {
				role_id: this.sels.rName,
				project_id_list: names,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'post_project_auth',
				own: this,
			};
			// console.log(` submitProjAuth [${JSON.stringify(params)}] ... `);
			// return;
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.projAuth = false;
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.projAuth = false;
			});
		}, // submitProjAuth
		submitTagAuth() {
			console.log(` submitTagAuth ... `);
			const nodes = this.$refs.tagTree.getCheckedNodes();
			let ids = [];
			let names = [];
			let projs = {};
			const that = this;
			nodes.forEach((item)=>{
				if (item.tp === 'tag') {
					ids.push(item.id);
					names.push(item.label);
					let proj = projs[item.pId];
					if (!proj) {
						projs[item.pId] = {
							cou: 1,
						};
					} else {
						if (proj.cou) {
							proj.cou += 1;
						} else {
							proj.cou = 1;
						}
					}
				} else {
					let proj = projs[item.id];
					if (!proj) {
						projs[item.id] = {
							tot: item.children ? item.children.length : 0,
							name: item.label,
						};
					} else {
						if (proj.tot === undefined) {
							proj.tot = item.children ? item.children.length : 0;
							proj.name = item.label;
						}
					}
				}
			});
			let projIds = [];
			let projNames = [];
			// console.log('projs ... ', projs);
			for (let k in projs) {
				let pj = projs[k];
				if (pj.tot && pj.tot === pj.cou) {
					projIds.push(k);
					projNames.push(pj.name);
				}
			}
			// console.log('that.list.projAuths ...', that.list.projAuths);
			// console.log('that.list.tagAuths ... ', that.list.tagAuths);
			const params = {
				role_id: this.sels.roleId,
				tag_id_list: ids,
				select_all_project_list: projIds,
			};
			const paramsDesc = {
				role_id: this.sels.rName,
				tag_id_list: names,
				select_all_project_list: projNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'post_tag_auth',
				own: this,
			};
			// console.log(` submitTagAuth [${JSON.stringify(params)}] -->> [${JSON.stringify(paramsDesc)}] ... `);
			// return;
			// const that = this;
			subReq(reqInfo, params, paramsDesc).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.tagAuth = false;
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.tagAuth = false;
			});
		}, // submitTagAuth

		/**
		 * 分页变更页数
		 */
		changePaginationPage(page) {
			this.pagination.page = page;
			this.getDatas();
		}, // changePaginationPage
		/**
		 * 分页变更页数据量
		 */
		changePaginationSize(size) {
			this.pagination.size = size;
			this.getDatas();
		}, // changePaginationSize
		/**
		 * 项目列表
		 */
		getDatas() {
			console.log(` getDatas ... `);
			const params = {
				limit: this.pagination.size,
				page: this.pagination.page,
			};
			if (this.sels.roleName) {
				params['name__icontains'] = this.sels.roleName;
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_role_list',
				own: this,
			};
			const that = this;
			ssoReq(reqInfo, params).then((res, apiInfo)=>{
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
					if (res && res.count) {
						that.pagination.total = res.count;
					} else {
						that.pagination.total = 0;
					}
					console.log(` bData ${reqInfo.urlName} ... `, bakArr);
					that.list.datas = bakArr;
				} else {
					that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
				}
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // getDatas
	},
}
</script>

<style lang="scss" scoped>
.sub_domain_cg{
	width: 100%;
	height: 100%;
	.el-row {
		margin: 8px 8px;
		width: calc(100% - 16px);
		overflow: hidden;
		.el-input {
			margin: 0 4px;
			max-width: calc(100% - 8px);
			.el-button {
				padding: 10px !important;
			}
		}
	}
	.sub_domain_list {
		margin-top: 24px;
		.el-row {
			margin: 8px 8px;
			width: calc(100% - 16px);
			display: flex;
			justify-content: flex-end;
			.el-button {
				margin-left: 6px;
			}
		}
		.el-button--medium {
			margin-left: 8px;
			margin-right: 8px;
			margin-bottom: 8px;
			width: calc(100% - 16px) !important;
		}
		.el-table {
			margin-left: 8px;
			margin-right: 8px;
			width: calc(100% - 16px);
		}
		.el-table__row {
			.col_svg {
				display: inline-block;
				margin-right: 4px;
				width: 16px;
				height: 16px;
				overflow: hidden;
				background-size: 100% 100%;
				background-position: 50% 50%;
			}
			.cert_pop_more {
				float: right;
				border: 1px solid #000000;
				border-radius: 50%;
			}
		}
	}
	.el-dialog__body {
		.dialog_tree {
			padding: 16px;
			max-height: 480px;
			overflow-y: auto;
		}
	}
}
</style>

