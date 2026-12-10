
<template>
	<!-- 配置管理/项目管理 -->
	<div class="sub_domain_cg">
		<div class="sub_domain_header">
			<el-row>
				<el-col :span="8">
					<el-input v-model="temp.projName" placeholder="模糊搜索项目名" @keyup.enter.native="changeSels('projName')" @clear="changeSels('projName')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">项目名搜索</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('projName')"></el-button>
					</el-input>
				</el-col>
			</el-row>
		</div>
		<div class="sub_domain_list">
			<el-button type="primary" icon="el-icon-plus" plain @click="openCreate">新建项目</el-button>
			<el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor" size="medium"><!-- 数据表部分 -->

				<el-table-column prop="name" label="项目名称" align="center" ></el-table-column>
				<el-table-column prop="description" label="描述" align="center" ></el-table-column>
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

		<!-- TODO: 创建表单 -->
		<el-dialog :title="formData.title" :visible.sync="show.form">
			<el-form :model="formData" ref="ruleform" :rules="formRules" label-width="120px">
				<el-form-item prop="name" label="项目名称">
					<el-input v-model="formData.name" placeholder="输入项目名称" autocomplete="off"></el-input>
				</el-form-item>
				<el-form-item prop="description" label="项目描述">
					<el-input v-model="formData.description" type="textarea" placeholder="输入项目描述" :autosize="{ minRows: 2 }" maxlength="200"></el-input>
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

const pageName = '配置管理/项目管理';
const pagePath = 'admin/domin_Group';

export default {
	name: 'AdminDomingroup',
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
				projName: '',
			},
			sels: {
				projName: '', // 项目名模糊搜索
			},
			formRules: {
				name: [{required: true, message: '请输入项目名称'}],
			},
			formData: { // 主数据表单
				title: '', // 标题
				subTit: '', // 按钮标题
				id: '', // 数据id，编辑特有
				name: '',
				description: '',
				memo: '',
			},

			pagination: { // 列表分页
				size: 10,
				page: 1,
				total: 0,
				pageSizes: ['10', '20', '50', '100', '500', '1000'],
			},
			list: {
				datas: [],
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
		this.getDatas();
	}, // created
	methods: {
		/**
		 * 通用文字搜索
		 */
		changeSels(fieldName) {
			console.log(` changeSels [${fieldName}] ... `);
			this.sels[fieldName] = this.temp[fieldName].trim();
			this.getDatas();
		}, // changeSels

		/**
		 * 打开新建表单
		 */
		openCreate() {
			console.log(` openCreate ... `);
			this.formData.title = '新建项目';
			this.formData.subTit = '创 建';
			this.formData.id = '';
			this.formData.name = '';
			this.formData.description = '';
			this.formData.memo = '';
			this.show.form = true;
		}, // openCreate
		/**
		 * 打开编辑表单
		 */
		openEdit(data) {
			console.log(` openEdit ... `, data);
			this.formData.title = '编辑项目';
			this.formData.subTit = '确认修改';
			this.formData.id = data.id;
			this.formData.name = data.name;
			this.formData.description = data.description;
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
				urlName: 'delete_project_a',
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
			console.log(` submitCreate [${this.formData}]... `);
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
				description: this.formData.description,
				memo: this.formData.memo,
			};
			const paramsDesc = {
				name: this.formData.name,
				description: this.formData.description,
				memo: this.formData.memo,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: '',
				own: this,
			};
			let id = undefined;
			if (this.formData.id) {
				// 编辑
				id = this.formData.id;
				reqInfo.urlName = 'put_project_a';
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
				reqInfo.urlName = 'post_project';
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
			if (this.sels.projName) {
				params['name__icontains'] = this.sels.projName;
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_project_list',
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
