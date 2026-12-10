<template>
	<!-- 证书管理/证书列表 -->
	<div id="sub_domain_cf">
		<div class="sub_domain_header">
			<el-row>
				<el-col :span="8">
					<el-input v-model="temp.searchCont" placeholder="证书、绑定域名模糊搜索" @keyup.enter.native="changeSels('searchCont')" @clear="changeSels('searchCont')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">搜索</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('searchCont')"></el-button>
					</el-input>
				</el-col>
				<el-col :span="8">
					<el-input v-model="temp.domainCont" placeholder="绑定域名搜索" @keyup.enter.native="changeSels('domainCont')" @clear="changeSels('domainCont')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">域名</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('domainCont')"></el-button>
					</el-input>
				</el-col>
			</el-row>
		</div>
		<div class="sub_domain_list">
			<el-row style=""><!-- 按钮部分 -->

				<el-popover ref="popBatchRemark" width="320px" placement="bottom-start" trigger="click">
					<div style="width:320px;height:320px;padding:16px;">
						<el-input style="width: 100%; height: 260px;" type="textarea" v-model="sels.remark" :rows="10"></el-input>
						<el-button style="width:100%" type="primary" @click="batchRemark">添加</el-button>
					</div>
					<el-button style="" type="primary" size="mini" plain slot="reference">批量添加备注</el-button>
				</el-popover>

				<el-button type="primary" icon="el-icon-delete" size="mini" plain @click="batchDeleteCert">批量删除</el-button>

			</el-row>
			<el-button type="primary" icon="el-icon-plus" plain @click="openCreate">新建证书</el-button>
			<el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor" size="medium" @selection-change="changeSelection"><!-- 数据表部分 -->
				<el-table-column type="selection" width="55" align="center"></el-table-column>
				<el-table-column prop="name" label="证书名称" align="center" ></el-table-column>
				<el-table-column prop="issuer" label="颁发机构" align="center" ></el-table-column>
				<el-table-column prop="" label="绑定域名" align="center" >
					<template slot-scope="scope">
						<template v-for="(san, sind) in scope.row.san">
							<div v-if="sind < 3" :key="sind">{{san}}</div>
						</template>
						<el-popover placement="right" trigger="click">
							<div style="maxHeight:'340px">
								<div style="max-height: 300px; overflow: auto;">
									<div v-for="(san, sind) in scope.row.san" :key="sind">{{san}}</div>
								</div>
								<!-- <el-button style="margin-top: 12px; float: right;" class="cert_copy_cont" type="primary" size="mini" :data-clipboard-text="scope.row.san.join('\n')" @click="copySan(scope.row.san)">复制{{scope.$index}}</el-button> -->
								<el-button style="margin-top: 12px; float: right;" class="cert_copy_cont" type="primary" size="mini" v-clipboard:copy="scope.row.san.join('\n')" v-clipboard:success="copyOk" v-clipboard:error="copyError">复制</el-button>
							</div>
							<i class="el-icon-more cert_pop_more" slot="reference"></i>
						</el-popover>
					</template>
				</el-table-column>
				<el-table-column prop="remark" label="备注" align="center" ></el-table-column>
				<el-table-column prop="is_expired" label="是否过期" align="center" >
					<template slot-scope="scope">
						{{scope.row.is_expired ? "过期" : '未过期'}}
					</template>
				</el-table-column>
				<el-table-column prop="end_date" label="到期时间" align="center" ></el-table-column>
				<el-table-column label="操作" align="center" >
					<template slot-scope="scope">
						<el-popconfirm confirm-button-text='删除' cancel-button-text='取消' icon="el-icon-info" icon-color="red" title="确定要删除吗?" @confirm="submitDelete(scope.row.id)">
							<div style="color:#ad6800;" slot="reference">删除</div>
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
		<el-dialog title="新增证书" :visible.sync="show.form">
			<el-form :model="formData" ref="ruleform" :rules="formRules" label-width="120px">
				<el-form-item prop="name" label="证书名称">
					<el-input v-model="formData.name" autocomplete="off"></el-input>
				</el-form-item>
				<el-form-item prop="cert" label="证书内容">
					<el-upload class="upload-demo" :file-list="temp.certs" :auto-upload="true" drag :limit="2" action="" :http-request="progressCert">
						<i class="el-icon-upload"></i>
						<div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
						<div class="el-upload__tip" slot="tip">上传文件为.pom后缀</div>
					</el-upload>
				</el-form-item>
				<el-form-item prop="key" label="秘钥内容">
					<el-upload class="upload-demo" :file-list="temp.keys" :auto-upload="true" drag :limit="2" action="" :http-request="progressKey">
						<i class="el-icon-upload"></i>
						<div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
						<div class="el-upload__tip" slot="tip">上传文件为.key后缀</div>
					</el-upload>
				</el-form-item>
				<el-form-item prop="remark" label="证书描述">
					<el-input v-model="formData.remark" autocomplete="off"></el-input>
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="show.form = false">取 消</el-button>
				<el-button type="primary" @click="submitCreate">创 建</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
// import Clipboard from "clipboard";
// 页面样式
import style from "@/styles/variables.scss";

import { subReq, domainUpload } from "./../subReqDomain"; // 通用请求模块

const pageName = '证书管理/证书列表';
const pagePath = 'book/certificate';

export default {
	name: 'BookCertificate',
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
				searchCont: '',
				domainCont: '',
				certs: [],
				keys: [],
			},
			sels: {
				searchCont: '', // 证书、绑定域名模糊搜索
				domainCont: '', // 绑定域名搜索
				copyCont: '', // 要拷贝的内容
				reamrk: '', // 备注
				selections: [], // 被选择的列表
			},
			formRules: {
				name: [{required: true, message: '请输入证书名称'}],
				cert: [{required: true, message: '请选择证书文件'}],
				key: [{required: true, message: '请选择秘钥文件'}],
			},
			formData: { // 主数据表单
				name: '',
				cert: '',
				key: '',
				remark: '',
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
		 * 批量备注
		 */
		batchRemark() {
			console.log(` batchRemark ... `);
			if (this.sels.selections.length === 0) {
				this.$message({ message: '请选择至少一个证书', type: 'warning' });
				return;
			}
			let ids = [];
			let names = [];
			this.sels.selections.forEach((item)=>{
				ids.push(item.id);
				names.push(item.name);
			});
			const params = {
				ids: ids,
				remark: this.sels.remark,
			}
			const paramsDesc = {
				ids: names,
				remark: this.sels.remark,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'put_ssl_certs',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				that.sels.remark = '';
				that.getDatas();
				if (that.$refs.popBatchRemark && that.$refs.popBatchRemark.doClose) {
					that.$refs.popBatchRemark.doClose();
				}
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // batchRemark
		/**
		 * 批量删除
		 */
		batchDeleteCert() {
			console.log(` batchDeleteCert ...`);
			if (this.sels.selections.length === 0) {
				this.$message({ message: '请选择至少一个证书', type: 'warning' });
				return;
			}
			let ids = [];
			let names = [];
			this.sels.selections.forEach((item)=>{
				ids.push(item.id);
				names.push(item.name);
			});
			const params = {
				ids: ids,
			}
			const paramsDesc = {
				ids: names,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'delete_ssl_certs',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // batchDeleteCert
		/**
		 * 单个删除数据
		 */
		submitDelete(id) {
			console.log(` submitDelete [${id}] ...`);
			const params = {};
			let name = '';
			this.list.datas.forEach((d)=>{
				if (d.id === id) {
					name = d.name;
				}
			});
			const paramsDesc = {
				pathId: name,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'delete_ssl_certs_a',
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
		 * 复制成功
		 */
		copyOk() {
			this.$message({ message: '复制成功！', type: 'success' })
		}, // copyOk
		/**
		 * 复制失败
		 */
		copyError(e) {
			this.$message({ message: '复制失败！', type: 'error' });
		}, // copyError
		/**
		 * 用自定义上传
		 * 读取pom文件内容
		 */
		progressCert(reqInfo) {
			console.log(` progressPom ... `, reqInfo);
			let file = reqInfo.file;
			let reader = new FileReader();
			const that = this;
			reader.onload = e => {
				that.formData.cert = reader.result;
				// file.url = e.target.result;
			};
			reader.readAsBinaryString(file);
			this.temp.certs = [file];
			return false;
		}, // progressPom
		/**
		 * 用自定义上传
		 * 读取key文件内容
		 */
		progressKey(reqInfo) {
			console.log(` progressKey ... `, reqInfo);
			let file = reqInfo.file;
			let reader = new FileReader();
			const that = this;
			reader.onload = e => {
				that.formData.key = reader.result;
				// file.url = e.target.result;
			};
			reader.readAsBinaryString(file);
			this.temp.keys = [file];
			return false;
		}, // progressKey
		/**
		 * 打开新建表单
		 */
		openCreate() {
			console.log(` openCreate ... `);
			this.formData.name = '';
			this.formData.cert = '';
			this.formData.key = '';
			this.formData.remark = '';
			this.show.form = true;
		}, // openCreate
		/**
		 * 提交新建数据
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
				cert: this.formData.cert,
				key: this.formData.key,
				remark: this.formData.remark,
			};
			const paramsDesc = {
				name: this.formData.name,
				cert: this.formData.cert,
				key: this.formData.key,
				remark: this.formData.remark,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'post_ssl_certs',
				own: this,
			};
			const that = this;
			// domainUpload
			subReq(reqInfo, params, paramsDesc).then((res) => {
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
		 * 变更勾选
		 */
		changeSelection(val) {
			// 变更选项
			console.log(` changeSelection ... `, val);
			this.sels.selections = val;
		}, // changeSelection
		/**
		 * 分页变更页数
		 * 2022-03-02
		 */
		changePaginationPage(page) {
			this.pagination.page = page;
			this.getDatas();
		}, // changePaginationPage
		/**
		 * 分页变更页数据量
		 * 2022-03-02
		 */
		changePaginationSize(size) {
			this.pagination.size = size;
			this.getDatas();
		}, // changePaginationSize
		/**
		 * 主数据列表
		 */
		getDatas() {
			console.log(` getDatas ... `);
			const params = {
				limit: this.pagination.size,
				page: this.pagination.page,
			};
			if (this.sels.searchCont) {
				params['search'] = this.sels.searchCont;
			}
			if (this.sels.domainCont) {
				params['domain'] = this.sels.domainCont;
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_ssl_certs_list',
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
#sub_domain_cf{
	width: 100%;
	height: 100%;
	.el-row {
		margin: 8px 8px;
		width: calc(100% - 16px);
		overflow: hidden;
		.el-radio-button {
			margin: 0 6px;
			overflow: hidden;
			background: aliceblue !important;
			border: 0 !important;
		}
		.el-radio-button__inner, .el-checkbox-button__inner {
			background: aliceblue !important;
			border: 0 !important;
		}
		.is-active {
			.el-radio-button__inner {
				color: #00adb5 !important;
				border-bottom: 1px solid #00adb5 !important;
			}
		}
		.is-checked {
			.el-checkbox-button__inner {
				color: #00adb5 !important;
				// border-bottom: 1px solid #00adb5 !important;
				box-shadow: 0 0 0 0 !important;
			}
		}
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

