<template>
	<!-- 域名解析/解析操作/解析列表 -->
	<div class="sub_domain_dmd">
		<div class="sub_domain_header">
			<el-row>
				<el-col :span="6">
					<el-input v-model="temp.record" placeholder="搜索主机" @keyup.enter.native="changeSels('record')" @clear="changeSels('record')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">主 机</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('record')"></el-button>
					</el-input>
				</el-col>
				
				<el-col :span="6">
					<el-input v-model="temp.remark" placeholder="搜索备注" @keyup.enter.native="changeSels('remark')" @clear="changeSels('remark')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">备 注</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('remark')"></el-button>
					</el-input>
				</el-col>

				<el-col :span="6">
					<el-select v-model="sels.type" placeholder="筛选类型" @change="changeSelect" clearable>
						<el-option label="A" value="A"></el-option>
						<el-option label="CNAME" value="CNAME"></el-option>
						<el-option label="MX" value="MX"></el-option>
						<el-option label="TXT" value="TXT"></el-option>
						<el-option label="NS" value="NS"></el-option>
						<el-option label="AAAA" value="AAAA"></el-option>
						<el-option label="SRV" value="SRV"></el-option>
						<el-option label="CAA" value="CAA"></el-option>
					</el-select>
				</el-col>

				<el-col :span="6">
					<el-input v-model="temp.value" placeholder="搜索记录值" @keyup.enter.native="changeSels('value')" @clear="changeSels('value')" clearable>
						<label style="width:64px;font-weight:400;" slot="prepend">记录值</label>
						<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('value')"></el-button>
					</el-input>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="6">
					<el-cascader v-model="sels.isp" :options="list.isps" placeholder="选择线路" @change="changeSelect" filterable clearable></el-cascader>
				</el-col>
			</el-row>
		</div>
		<div class="sub_domain_list">
			<el-row style=""><!-- 按钮部分 -->
				<el-popover ref="popBatchDelete" placement="top" width="240" v-model="show.delete">
					<p>确定要删除吗?</p>
					<div style="text-align: right; margin: 0">
						<el-button size="mini" type="text" @click="show.delete = false">取消</el-button>
						<el-button type="primary" size="mini" :loading="loading.delete" @click="batchDelete">删除</el-button>
					</div>
					<el-button type="primary" size="mini" plain slot="reference" :loading="loading.delete">批量删除</el-button>
				</el-popover>
				
				<el-popover ref="popBatchPause" placement="top" width="240" v-model="show.pause">
					<p>确定要暂停吗?</p>
					<div style="text-align: right; margin: 0">
						<el-button size="mini" type="text" @click="show.pause = false">取消</el-button>
						<el-button type="primary" size="mini" :loading="loading.pause" @click="batchPause">暂停</el-button>
					</div>
					<el-button type="primary" size="mini" plain slot="reference" :loading="loading.pause">批量暂停</el-button>
				</el-popover>
				
				<el-popover ref="popBatchStart" placement="top" width="240" v-model="show.start">
					<p>确定要开启吗?</p>
					<div style="text-align: right; margin: 0">
						<el-button size="mini" type="text" @click="show.start = false">取消</el-button>
						<el-button type="primary" size="mini" :loading="loading.start" @click="batchStart">开启</el-button>
					</div>
					<el-button type="primary" size="mini" plain slot="reference" :loading="loading.start">批量开启</el-button>
				</el-popover>
			</el-row>
			<el-button type="primary" icon="el-icon-plus" plain @click="openEdit()">新建解析</el-button>
			<el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor" size="medium" @selection-change="changeSelection"><!-- 数据表部分 -->
				<el-table-column type="selection" width="55" align="center"></el-table-column>
				<el-table-column prop="record" label="主机记录" align="center" ></el-table-column>
				<el-table-column prop="typ" label="类型" align="center" ></el-table-column>
				<el-table-column prop="value" label="记录值" align="center" ></el-table-column>
				<el-table-column prop="mx" label="MX" align="center" ></el-table-column>
				<el-table-column prop="ttl" label="TTL" align="center" ></el-table-column>
				<el-table-column prop="state" label="状态" align="center" >
					<template slot-scope="scope">
						<el-tag v-if="scope.row.state === 0" type="success" size="mini">开启</el-tag>
						<el-tag v-else type="warning" size="mini">暂停</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="areaViewID" label="区域线路" align="center" ></el-table-column>
				<el-table-column prop="ISPView" label="ISP线路" align="center" >
					<template slot-scope="scope">
					{{scope.row.ISPView}}
					</template>
				</el-table-column>
				<el-table-column prop="created_at" label="创建时间" align="center" ></el-table-column>
				<el-table-column prop="description" label="备注" align="center" ></el-table-column>
				<el-table-column label="操作" align="center" >
					<template slot-scope="scope">
						<div style="display:inline-block;margin-right:8px;color:#1890ff;" @click="openEdit(scope.row)">编辑</div>
						<div style="display:inline-block;color:#1890ff;" @click="readyToRemark(scope.row)">备注</div>
					</template>
				</el-table-column>
			</el-table>
			<div class="sub_domain_pagination">
				<el-pagination background @size-change="changePaginationSize" @current-change="changePaginationPage" :page-sizes="pagination.pageSizes" :page-size="pagination.size" :current-page="pagination.page" layout="total, sizes, prev, pager, next, jumper" :total="pagination.total"></el-pagination>
			</div>
			<div class="sub_domain_pagination_placeholder"></div>
		</div>

		<!-- TODO: 创建编辑解析 -->
		<el-dialog :title="formData.title" :visible.sync="show.form" size="400px" :modal="false"><!-- 暂时存在嵌套遮罩问题，不能有遮罩 -->
			<el-form :model="formData" ref="ruleform" :rules="formRules" label-width="120px">
				<el-form-item prop="record" label="主机记录">
					<el-input v-model="formData.record" placeholder="输入主机记录" autocomplete="off"></el-input>
				</el-form-item>
				<el-form-item prop="type" label="类型">
					<el-select v-model="formData.type" placeholder="选择类型" >
						<el-option label="A" value="A"></el-option>
						<el-option label="CNAME" value="CNAME"></el-option>
						<el-option label="MX" value="MX"></el-option>
						<el-option label="TXT" value="TXT"></el-option>
						<el-option label="NS" value="NS"></el-option>
						<el-option label="AAAA" value="AAAA"></el-option>
						<el-option label="SRV" value="SRV"></el-option>
						<el-option label="CAA" value="CAA"></el-option>
					</el-select>
				</el-form-item>
				<el-form-item prop="value" label="记录值">
					<el-input v-model="formData.value" placeholder="输入记录值" autocomplete="off"></el-input>
				</el-form-item>
				<el-form-item prop="isps" label="线路">
					<el-cascader v-model="formData.isps" :options="list.isps" placeholder="选择线路"></el-cascader>
				</el-form-item>
				<el-form-item prop="ttl" label="TTL">
					<el-input v-model="formData.ttl" placeholder="输入TTL" autocomplete="off"></el-input>
				</el-form-item>
				<template v-if="formData.type === 'MX'">
					<el-form-item prop="mx" label="MX">
						<el-input v-model="formData.mx" placeholder="输入MX" autocomplete="off"></el-input>
					</el-form-item>
				</template>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="show.form = false">取 消</el-button>
				<el-button type="primary" @click="submitEdit">{{formData.id ? '编 辑' : '创 建'}}</el-button>
			</div>
		</el-dialog>
		<el-dialog :title="'修改解析'+formData.changeRemark.name+'备注'" class="domain_dialog" :visible.sync="show.changeRemark" :modal="false"><!-- 暂时存在嵌套遮罩问题，不能有遮罩 -->
			<el-input type="textarea" :rows="2" placeholder="输入备注" v-model="formData.changeRemark.remark"></el-input>
			<div slot="footer" class="dialog-footer">
				<el-button @click="show.changeRemark = false">取 消</el-button>
				<el-button type="primary" @click="subToRemark">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";

import subReq from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/解析操作/解析列表';

export default {
	name: 'DomainRecords',
	props: {
		domainId: {
			type: Number,
		},
		domainName: {
			type: String,
		}
	},
	watch: {
		domainId() {
			this.initData();
		},
	},
	data() {
		return {
			tableBgColor: { // 通用列表样式
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			pageName: pageName,
			formRules: {
				record: [{required: true, message: '请输入主机记录'}],
				type: [{required: true, message: '请选择类型'}],
				value: [{required: true, message: '请输入记录值'}],
			},
			formData: {
				title: '', // 标题
				id: '', // 相关数据id
				oldRecord: '', // 原主机记录
				record: '', // 主机记录
				type: '', // 类型
				value: '', // 记录值
				isps: [], // 线路
				ttl: '', // TTL
				mx: '', // MX
				selections: [], // 被选中id列表
				selectionNames: [], // 
				changeRemark: {
					id: '', // 指定修改数据id
					name: '', // 数据名
					remark: '', // 修改备注
				}
			},
			temp: {
				record: '',
				value: '',
				remark: '',
			},
			sels: {
				record: '', // 主机 record__icontains
				value: '', // 记录值 value__icontains
				remark: '', // 备注 description__icontains
				type: '', // 类型 typ
				isp: [], // 线路 ISPViewID
			},
			pagination: { // 列表分页
				size: 10,
				page: 1,
				total: 0,
				pageSizes: ['10', '20', '50', '100', '500', '1000'],
			},
			list: {
				isps: [],
				origIsps: [], // 原始isp
				datas: [],
			},
			show: {
				delete: false, // 批量删除
				pause: false, // 批量暂停
				start: false, // 批量开始
				form: false, // 表单
				changeRemark: false, // 修改备注
			},
			loading: {
				list: false,
				delete: false, // 批量删除
				pause: false, // 批量暂停
				start: false, // 批量开始
			},
		};
	},
	created() {
		this.initData();
	}, // created
	methods: {
		initData() {
			console.log(` in initData [${this.domainId}] ... `);
			if (this.domainId) {
				this.allIsp();
				this.getDatas();
			}
		}, // initData
		/**
		 * 得到线路
		 */
		allIsp() {
			console.log(` allIsp ... `);
			const params = {
				all: 1,
				domain_id: this.domainId,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_ispview',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				let oldArr = [];
				if (res.data && Array.isArray(res.data)) {
					// bakArr = res.data;
					let objs = {};
					oldArr = res.data;
					res.data.forEach((item)=>{
						let obj = objs[item.id + ''];
						if (!obj) {
							obj = {
								value: item.id + '',
								label: item.name,
							};
							objs[item.id + ''] = obj;
						} else {
							obj.value = item.id + '';
							obj.label = item.name;
						}
						if (item.parent_id === 0) {
							// 首层
							bakArr.push(obj);
						} else {
							// 其他层
							let pObj = objs[item.parent_id + ''];
							if (!pObj) {
								pObj = {
									value: item.parent_id + '',
									label: '',
									children: [],
								};
								objs[item.parent_id + ''] = obj;
							} else {
								if (!pObj.children) {
									pObj.children = [];
								}
							}
							pObj.children.push(obj);
							that.ispsSort(pObj.children);
						}
					});
				}
				that.ispsSort(bakArr);
				// console.log(` bData ${reqInfo.urlName} ... `, bakArr, oldArr);
				that.list.isps = bakArr;
				that.list.origIsps = oldArr;
				that.formData.isp = ['4', '112'];
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allIsp
		ispsSort(arr) {
			arr.sort(function(a, b){return a.id - b.id});
		}, // ispsSort

		/**
		 * 通用文字搜索
		 */
		changeSels(fieldName) {
			console.log(` changeSels [${fieldName}] ... `);
			if (this.temp[fieldName] !== undefined) {
				this.sels[fieldName] = this.temp[fieldName].trim();
			}
			this.getDatas();
		}, // changeSels
		/**
		 * 通用select变更触发
		 */
		changeSelect() {
			this.getDatas();
		}, // changeSelect

		batchDelete() {
			console.log(` batchDelete ... `);
			if (this.formData.selections.length === 0) {
				this.$message.warning(`请先选择要删除的解析`);
				return
			}
			const params = {
				domain_id: this.domainId,
				record_id_list: this.formData.selections,
			};
			const paramsDesc = {
				domain_id: this.domainName,
				record_id_list: this.formData.selectionNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'delete_record',
				own: this,
			};
			const that = this;
			that.loading.delete = true;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
				that.loading.delete = false;
				if (that.$refs.batchDelete && that.$refs.batchDelete.doClose) {
					that.$refs.batchDelete.doClose();
				}
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.loading.delete = false;
			});
		}, // batchDelete
		batchPause() {
			console.log(` batchPause ... `);
			if (this.formData.selections.length === 0) {
				this.$message.warning(`请先选择要暂停的解析`);
				return
			}
			const params = {
				domain_id: this.domainId,
				record_id_list: this.formData.selections,
				state: 2,
			};
			const paramsDesc = {
				domain_id: this.domainName,
				record_id_list: this.formData.selectionNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'patch_record_pause',
				own: this,
			};
			const that = this;
			that.loading.pause = true;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
				that.loading.pause = false;
				if (that.$refs.popBatchPause && that.$refs.popBatchPause.doClose) {
					that.$refs.popBatchPause.doClose();
				}
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.loading.pause = false;
			});
		}, // batchPause
		batchStart() {
			console.log(` batchStart ... `);
			if (this.formData.selections.length === 0) {
				this.$message.warning(`请先选择要开启的解析`);
				return
			}
			const params = {
				domain_id: this.domainId,
				record_id_list: this.formData.selections,
				state: 0,
			};
			const paramsDesc = {
				domain_id: this.domainName,
				record_id_list: this.formData.selectionNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'patch_record_start',
				own: this,
			};
			const that = this;
			that.loading.start = true;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
				that.loading.start = false;
				if (that.$refs.popBatchStart && that.$refs.popBatchStart.doClose) {
					that.$refs.popBatchStart.doClose();
				}
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.loading.start = false;
			});
		}, // batchStart
		/**
		 * 得到回显用数据
		 */
		ispsValue(val) {
			// val = val ? val + '' : '202';
			if (!val || val === '0') {
				return [];
			}
			let valStr = '"' + val + '"';
			// console.log(` ispsValue [${val}] ... `);
			let ids = [];
			this.list.isps.forEach((item) => {
				if (ids.length) {
					return true;
				}
				let str = JSON.stringify(item);
				// console.log(` [${item.value}] -> [${str}] ... `);
				if (str.indexOf(valStr) === -1) {
					return;
				}
				ids.push(item.value);
				if (item.value === val) {
					return true;
				}
				let children = [];
				if (item.children && item.children.length) {
					children = item.children;
				}
				let over = false;
				while (!over && children && children.length) {
					let cOver = false;
					children.forEach((ci)=>{
						if (cOver) {
							return;
						}
						let cStr = JSON.stringify(ci);
						if (cStr.indexOf(valStr) === -1) {
							return;
						}
						ids.push(ci.value);
						cOver = true;
						if (ci.value === val) {
							over = true;
							return true;
						}
						if (ci.children && ci.children.length) {
							children = ci.children;
						} else {
							children = [];
						}
						return true;
					});
				}
			});
			console.log(` over ispsValue [${val}] -> [${JSON.stringify(ids)}] `);
			return ids;
		}, // ispsValue
		/**
		 * 打开创建、编辑弹窗
		 */
		openEdit(data){
			console.log(` openEdit ... `, data);
			if (data && data.id) {
				this.formData.title = '编辑解析'; // 标题
				this.formData.id = data.id; // 相关数据id
				this.formData.oldRecord = data.record; // 

				this.formData.record = data.record; // 主机记录
				this.formData.type = data.typ; // 类型
				this.formData.value = data.value; // 记录值
				this.formData.isps = this.ispsValue(data.ISPViewID); // 线路
				this.formData.ttl = data.ttl; // TTL
				this.formData.mx = data.mx; // MX
			} else {
				this.formData.title = '新建解析'; // 标题
				this.formData.id = ''; // 相关数据id

				this.formData.record = ''; // 主机记录
				this.formData.type = ''; // 类型
				this.formData.value = ''; // 记录值
				this.formData.isps = []; // 线路
				this.formData.ttl = ''; // TTL
				this.formData.mx = ''; // MX
			}
			this.show.form = true;
		}, // openEdit
		/**
		 * 提交创建编辑
		 */
		submitEdit() {
			console.log(` submitEdit [${this.formData}]... `);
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
				domain_id: this.domainId,
				record: this.formData.record,
				typ: this.formData.type,
				value:  this.formData.value,
				ttl:  this.formData.ttl,
			};
			const paramsDesc = {
				domain_id: this.domainName,
				record: this.formData.record,
				typ: this.formData.type,
				value:  this.formData.value,
				ttl:  this.formData.ttl,
			};
			if (this.formData.isps && this.formData.isps.length > 0) {
				let ispId = this.formData.isps[this.formData.isps.length - 1] + '';
				params.ISPViewID = ispId;
				let ispName = '';
				this.list.origIsps.forEach((d)=>{
					if (d.id + '' === ispId) {
						ispName = d.display_name;
						return true;
					}
				});
				paramsDesc.ISPViewID = ispName;
			}
			if (this.formData.mx) {
				params.mx = this.formData.mx;
				paramsDesc.mx = this.formData.mx;
			} else {
				params.mx = 1;
				paramsDesc.mx = 1;
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: '',
				own: this,
			};
			let id = undefined;
			if (this.formData.id) {
				// 编辑
				id = this.formData.id;
				reqInfo.urlName = 'put_record_a';
				paramsDesc.pathId = this.formData.oldRecord;
			} else {
				// 新增
				reqInfo.urlName = 'post_record';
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
		}, // subEdit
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
				selNames.push(e.record);
			});
			this.formData.selections = selIds;
			this.formData.selectionNames = selIds;
		}, // changeSelection
		/**
		 * 准备备注
		 */
		readyToRemark(data) {
			console.log(` readyToRemark 12 `, data);
			this.formData.changeRemark.id = data.id;
			this.formData.changeRemark.name = data.record;
			this.formData.changeRemark.remark = data.description;
			this.show.changeRemark = true;
		}, // readyToRemark
		/**
		 * 提交备注
		 */
		subToRemark() {
			console.log(` subToRemark ... `);
			const params = {
				description: this.formData.changeRemark.remark.trim(),
			};
			const paramsDesc = {
				pathId: this.formData.changeRemark.name,
				description: params.description,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'patch_record_a',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc, that.formData.changeRemark.id).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
				that.show.changeRemark = false;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // subToRemark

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
		 * 
		 */
		getDatas() {
			console.log(` getDatas ... `);
// Request URL: https://dev.itcom888.com/api/domain2/v2/records/?domain=10007&limit=10&order_by=-created_at
// Request Method: GET
// ISPViewID: 
// description__icontains: 22
// domain: 10007
// limit: 10
// order_by: -created_at
// page: 1
// record__icontains: 11
// value__icontains: 33
			const params = {
				limit: this.pagination.size,
				page: this.pagination.page,
				domain: this.domainId,
			};
			if (this.sels.record) {
				params['record__icontains'] = this.sels.record;
			}
			if (this.sels.value) {
				params['value__icontains'] = this.sels.value;
			}
			if (this.sels.remark) {
				params['description__icontains'] = this.sels.remark;
			}
			if (this.sels.type) {
				params['typ'] = this.sels.type;
			}
			if (this.sels.isp && this.sels.isp.length > 0) {
				console.log(` isps [${this.sels.isp}] ... `);
				params['ISPViewID'] = this.sels.isp[this.sels.isp.length - 1];
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_record_list',
				own: this,
			};
			const that = this;
			that.loading.list = true;
			subReq(reqInfo, params).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res && res.count) {
					that.pagination.total = res.count;
				} else {
					that.pagination.total = 0;
				}
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.datas = bakArr;
				that.loading.list = false;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.loading.list = false;
			});
		}, // getDatas
	},
}
</script>

<style lang="scss" scoped>
.sub_domain_dmd{
	padding: 16px;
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
