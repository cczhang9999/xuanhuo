<template>
	<!-- 配置管理/标签管理 -->
	<div class="sub_domain_cg">
		<div class="sub_domain_header">
			<el-row>
				<el-col :span="6">
					<el-input v-model="temp.tagName" placeholder="搜索标签名" @keyup.enter.native="changeSels('tagName')" @clear="changeSels('tagName')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">标 签 名</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('tagName')"></el-button>
					</el-input>
				</el-col>
				<el-col :span="6">
					<el-select v-model="sels.projId" placeholder="筛选项目名" @change="changeSelect" filterable clearable>
						<el-option v-for="proj in list.projs" :label="proj.name" :value="proj.id + ''" :key="proj.id"></el-option>
					</el-select>
				</el-col>
				<el-col :span="6">
					<el-select v-model="sels.taggId" placeholder="筛选标签组" @change="changeSelect" filterable clearable>
						<el-option v-for="tagg in list.tagGs" :label="tagg.name" :value="tagg.id + ''" :key="tagg.id"></el-option>
					</el-select>
				</el-col>
				<el-col :span="5">
					<el-dropdown @command="batchTagGroup">
						<el-button type="primary" plan>
							分配标签组<i class="el-icon-arrow-down el-icon--right"></i>
						</el-button>
						<!-- <div style="width: 320px;" slot="dropdown"> -->
							<!-- <el-input v-model="sels.searTagg" @change="changeBatchTagg"></el-input> -->
						<el-dropdown-menu>
							<el-dropdown-item command="">清空标签</el-dropdown-item>
							<el-dropdown-item v-for="(stagg, stInd) in list.searTagGs" :command="stagg.id" :key="stInd">{{stagg.name}}</el-dropdown-item>
						</el-dropdown-menu>
						<!-- </div> -->
					</el-dropdown>
				</el-col>
			</el-row>
		</div>
		<div class="sub_domain_list">
			<el-button type="primary" icon="el-icon-plus" plain @click="openCreate">新建标签</el-button>
			<el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor" size="medium" @selection-change="changeSelection"><!-- 数据表部分 -->
				<el-table-column type="selection" width="55" align="center"></el-table-column>
				<el-table-column prop="name" label="标签名称" align="center" ></el-table-column>
				<el-table-column prop="domain_count" label="域名数量" align="center" ></el-table-column>
				<el-table-column prop="project" label="关联项目" align="center" ></el-table-column>
				<el-table-column prop="group__name" label="关联标签组" align="center" ></el-table-column>
				<el-table-column prop="created_at" label="创建时间" align="center" ></el-table-column>
				<el-table-column prop="updated_at" label="更新时间" align="center" ></el-table-column>
				<el-table-column prop="memo" label="备注" align="center" ></el-table-column>
				<el-table-column label="操作" align="center" >
					<template slot-scope="scope">
						<div style="display:inline-block;margin-right: 8px;color:#1890ff;" @click="openEdit(scope.row)">编辑</div>
						<el-popconfirm confirm-button-text='删除' cancel-button-text='取消' icon="el-icon-info" icon-color="red" title="确定要删除吗?" @confirm="submitDelete(scope.row.id)">
							<div style="display:inline-block;color:#ad6800;" slot="reference">删除</div>
						</el-popconfirm>
					</template>
				</el-table-column>
			</el-table>
			<div class="sub_domain_pagination">
				<el-pagination background @size-change="changePaginationSize" @current-change="changePaginationPage" :page-sizes="pagination.pageSizes" :page-size="pagination.size" :current-page="pagination.page" layout="total, sizes, prev, pager, next, jumper" :total="pagination.total"></el-pagination>
			</div>
			<div class="sub_domain_pagination_placeholder"></div>
		</div>
		<!-- 创建表单 -->
		<el-dialog :title="formData.title" :visible.sync="show.form">
			<el-form :model="formData" ref="ruleform" :rules="formRules" label-width="120px">
				<el-form-item prop="name" label="标签名称">
					<el-input v-model="formData.name" placeholder="输入项目名称" autocomplete="off"></el-input>
				</el-form-item>
				<el-form-item prop="proj" label="关联项目">
					<el-select v-model="formData.proj" placeholder="选择关联项目">
						<el-option v-for="proj in list.projs" :label="proj.name" :value="proj.id + ''" :key="proj.id"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item prop="tagg" label="关联标签组">
					<el-select v-model="formData.tagg" placeholder="选择关联标签组">
						<el-option v-for="tagG in list.tagGs" :label="tagG.name" :value="tagG.id + ''" :key="tagG.id"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item prop="sort" label="标签排序">
					<el-input-number v-model="formData.sort" :step="1"></el-input-number>
				</el-form-item>
				<el-form-item v-if="!formData.id" prop="public" label="是否公开">
					<el-switch v-model="formData.public"></el-switch>
				</el-form-item>
				<el-form-item prop="memo" label="备注">
					<el-input v-model="formData.memo" type="textarea" placeholder="请输入备注，编辑可不输入(最多200字)，默认为新建填写的内容" :autosize="{ minRows: 2 }" maxlength="200"></el-input>
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="show.form = false">取 消</el-button>
				<el-button type="primary" @click="submitCreate">{{formData.subTit}}</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
// 页面样式
import style from "@/styles/variables.scss";

import subReq from "./../subReqDomain"; // 通用请求模块

const pageName = '配置管理/标签管理';
const pagePath = 'admin/tags';

export default {
	name: 'AdminTags',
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
				tagName: '',
			},
			sels: {
				tagName: '', // 项目名模糊搜索
				projId: '', // 项目id
				taggId: '', // 标签组id
				bTaggId: '', // 批量变更标签组
				searTagg: '', // 
			},
			formRules: {
				name: [{required: true, message: '请输入标签名称'}],
				proj: [{required: true, message: '请选择关联项目'}],
			},
			formData: { // 主数据表单
				title: '', // 标题
				subTit: '', // 按钮标题
				id: '', // 数据id，编辑特有
				name: '',
				proj: '', //
				tagg: '',
				sort: 0,
				public: true,
				memo: '',
				selections: [], // 表单勾选id列表
				selectionNames: [], // 表单勾选数据名列表
			},
			pagination: { // 列表分页
				size: 10,
				page: 1,
				total: 0,
				pageSizes: ['10', '20', '50', '100', '500', '1000'],
			},
			list: {
				projs: [], // 所有项目
				tagGs: [], // 所有标签组
				datas: [],
				searTagGs: [], // 
			},
			show: {
				form: false, // 显示表单
			},
			loading: {
				list: false,
			},
		};
	},
	created() {
		this.allProjects();
		this.allTaggroups();
		this.getDatas();
	}, // created
	methods: {
		/**
		 * 得到所有项目
		 */
		allProjects() {
			console.log(` allProjects ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_project_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.projs = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allProjects
		/**
		 * 得到所有标签组
		 */
		allTaggroups() {
			console.log(` allTaggroups ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_tag_groups',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.tagGs = bakArr;
				that.changeBatchTagg();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allTaggroups
		/**
		 * 通用select变更触发
		 */
		changeSelect() {
			this.getDatas();
		}, // changeSelect
		/**
		 * 通用文字搜索
		 */
		changeSels(fieldName) {
			console.log(` changeSels [${fieldName}] ... `);
			this.sels[fieldName] = this.temp[fieldName].trim();
			this.getDatas();
		}, // changeSels

		changeBatchTagg() {
			console.log(` changeBatchTagg [${this.sels.searTagg}] ...`);
			let st = this.sels.searTagg.trim();
			let searTagGs = [];
			if (!st) {
				searTagGs = [ ...this.list.tagGs];
			} else {
				this.list.tagGs.forEach((item)=>{
					if (item.name.indexOf(st) !== -1) {
						searTagGs.push(item);
					}
				});
			}
			this.list.searTagGs = searTagGs;
		}, // 
		/**
		 * 批量变更标签组
		 */
		batchTagGroup(val) {
			console.log(` batchTagGroup ... `, val);
			if (!this.formData.selections.length) {
				this.$message.error(`请先勾选至少一个标签`);
				return;
			}
			let ids = [];
			this.formData.selections.forEach((item)=>{
				ids.push(item);
			});
			const params = {
				p_tag_id: val ? val : null,
				tag_id: ids,
			};
			let tPTag = '';
			if (val) {
				this.list.searTagGs.forEach((d)=>{
					if (d.id === val) {
						tPTag = d.name;
					}
				});
			}
			const paramsDesc = {
				p_tag_id: tPTag,
				tag_id: this.formData.selectionNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'put_batch_tag',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // batchTagGroup

		/**
		 * 打开新建表单
		 */
		openCreate() {
			console.log(` openCreate ... `);
			this.formData.title = '新建标签';
			this.formData.subTit = '创 建';
			this.formData.id = '';
			this.formData.name = '';

			this.formData.proj = '';
			this.formData.tagg = '';
			this.formData.sort = 0;
			this.formData.public = true;

			this.formData.memo = '';
			this.show.form = true;
		}, // openCreate
		/**
		 * 打开编辑表单
		 */
		openEdit(data) {
			console.log(` openEdit ... `, data);
			this.formData.title = '编辑标签';
			this.formData.subTit = '确认修改';
			this.formData.id = data.id;
			this.formData.name = data.name;

			this.formData.proj = data.project_id + '';
			this.formData.tagg = data.group_id + '';
			this.formData.sort = data.sort;
			// this.formData.public = true;

			this.formData.memo = data.memo;
			this.show.form = true;
		}, // openCreate
		/**
		 * 提交删除数据
		 */
		submitDelete(id) {
			console.log(` submitDelete [${id}] ...`);
			const params = {};
			let idName = '';
			this.list.datas.forEach((d) => {
				if (!idName && id === d.id) {
					idName = d.name;
					return true;
				}
			});
			const paramsDesc = {
				pathId: idName,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'delete_tag_a',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc, id).then((res, apiInfo)=>{
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // submitDelete
		/**
		 * 提交新建或编辑数据
		 */
		submitCreate() {
			// console.log(` submitCreate [${JSON.stringify(this.formData)}]... `);
			let ok = true;
			this.$refs['ruleform'].validate((valid) => {
				if (!valid) {
					ok = false;
					return false;
				}
			});
			if (!ok) {
				return;
			}
			const params = {
				name: this.formData.name,
				'project_id': this.formData.proj,
				'group_id': this.formData.tagg,
				sort: this.formData.sort,
				public: this.formData.public,
				memo: this.formData.memo,
			};
			let pName = '';
			if (this.formData.proj) {
				this.list.projs.forEach((d)=>{
					if (d.id + '' === this.formData.proj) {
						pName = d.name;
						return true;
					}
				});
			}
			let gName = '';
			if (this.formData.tagg) {
				this.list.tagGs.forEach((d)=>{
					if (d.id + '' === this.formData.tagg) {
						gName = d.name;
						return true;
					}
				});
			}
			const paramsDesc = {
				name: this.formData.name,
				'project_id': pName,
				'group_id': gName,
				sort: this.formData.sort,
				memo: this.formData.memo,
			};
			// return;
			const reqInfo = {
				pageName: this.pageName,
				urlName: '',
				own: this,
			};
			let id = undefined;
			if (this.formData.id) {
				// 编辑
				id = this.formData.id;
				reqInfo.urlName = 'put_tag_a';
				let idName = '';
				this.list.datas.forEach((d) => {
					if (!idName && id === d.id) {
						idName = d.name;
						return true;
					}
				});
				paramsDesc.pathId = idName;
			} else {
				// 新增
				reqInfo.urlName = 'post_tag';
				paramsDesc.public = this.formData.public ? '公开' : '不公开';
			}
			const that = this;
			// domainUpload
			subReq(reqInfo, params, paramsDesc, id).then((res) => {
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res.code === 0) {
					that.getDatas();
					that.show.form = false;
				}
			}).catch((res, err) => {
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.form = false;
			});
		}, // submitCreate

		/**
		 * 勾选控制
		 */
		changeSelection(val) {
			// 变更选项
			console.log(` changeSelection ... `, val);
			let selIds = [];
			let selNames = [];
			val.forEach((e)=>{
				selIds.push(e.id);
				selNames.push(e.name);
			});
			this.formData.selections = selIds;
			this.formData.selectionNames = selNames;
		}, // changeSelection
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
			if (this.sels.tagName) {
				params['name__icontains'] = this.sels.tagName;
			}
			if (this.sels.projId) {
				params['project_id'] = this.sels.projId;
			}
			if (this.sels.taggId) {
				params['group__id'] = this.sels.taggId;
			}

			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_tag_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res, apiInfo)=>{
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
}
</style>
