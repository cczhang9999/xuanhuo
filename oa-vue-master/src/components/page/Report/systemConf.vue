<template>
	<div id="rep_sys_conf">
		<!-- 系统报表配置 -->
		<el-tabs v-model="activeName" class="demo-tabs">
			<el-tab-pane label="旧版" :name="'a'">



				<div class="domain-alert">
					<el-button style="display: inline-block; float: right; clear: both; margin: 16px 0 8px;"
						size="small" type="primary" icon="el-icon-plus" @click="readyAdd">新增配置</el-button>
				</div>

				<el-table style="margin: 16px auto 32px;" :data="data.list" :header-cell-style="tableBgColor"
					:span-method="tableSpan" size="medium" stripe border>
					<el-table-column prop="system" label="系统" width="120"></el-table-column>
					<el-table-column prop="module" label="模块" width="160"></el-table-column>
					<el-table-column prop="uuid" label="指标id" width="300"></el-table-column>
					<el-table-column prop="param" label="指标名称" width="240"></el-table-column>
					<el-table-column prop="description" label="定义"></el-table-column>
					<el-table-column label="修改人" width="120">
						<template slot-scope="scope">
							{{ scope.row.updateBy ? scope.row.updateBy : scope.row.createBy }}
						</template>
					</el-table-column>
					<el-table-column label="修改时间" width="160">
						<template slot-scope="scope">
							{{ scope.row.updateTime ? scope.row.updateTime : scope.row.createTime }}
						</template>
					</el-table-column>
					<el-table-column label="操作" width="80">
						<template slot-scope="scope">
							<el-button style="margin-right: 6px;" type="text" size="mini"
								@click="readyUpd(scope.row)">编辑</el-button>
							<el-popconfirm confirm-button-text='删除' cancel-button-text='取消' icon="el-icon-info"
								icon-color="red" :title="`确定删除: ${scope.row.param}？`" @confirm="subDel(scope.row)">
								<el-button slot="reference" style="color: #ebb563" type="text"
									size="mini">删除</el-button>
							</el-popconfirm>
						</template>
					</el-table-column>
				</el-table>

				<el-dialog :visible.sync="dlg.add" :close-on-click-modal="false" width="680px">
					<div slot="title">
						<div class="title_icon">
							<i v-if="fData.id" class="el-icon-edit"></i>
							<i v-else class="el-icon-plus"></i>
						</div>
						{{ fData.id ? '编辑' : '新增' }}配置
					</div>

					<el-form size="small" label-position="top" :model="fData" ref="addForm">
						<el-form-item label="系统名称" prop="system"
							:rules="[{ required: true, message: '请输入系统名称', trigger: ['blur', 'change'] }]">
							<el-input v-model="fData.system" type="text" placeholder="请输入系统名称" clearable></el-input>
						</el-form-item>
						<el-form-item label="模块名称" prop="module"
							:rules="[{ required: true, message: '请输入模块名称', trigger: ['blur', 'change'] }]">
							<el-input v-model="fData.module" type="text" placeholder="请输入模块名称" clearable></el-input>
						</el-form-item>
						<el-form-item label="指标id" prop="uid"
							:rules="[{ required: true, message: '请输入模块id', trigger: ['blur', 'change'] }]">
							<el-input v-model="fData.uid" type="text" placeholder="请输入指标id" clearable></el-input>
						</el-form-item>
						<el-form-item label="指标名称" prop="param"
							:rules="[{ required: true, message: '请输入指标名称', trigger: ['blur', 'change'] }]">
							<el-input v-model="fData.param" type="text" placeholder="请输入指标名称" clearable></el-input>
						</el-form-item>
						<el-form-item label="定义" prop="description"
							:rules="[{ required: true, message: '请输入定义', trigger: ['blur', 'change'] }]">
							<el-input v-model="fData.description" type="text" placeholder="请输入定义" clearable></el-input>
						</el-form-item>
					</el-form>

					<div slot="footer" class="dialog-footer">
						<el-button size="small" @click="dlg.add = false">取消</el-button>
						<el-button v-if="fData.id" size="small" type="primary" @click="subUpd()">修改</el-button>
						<el-button v-else size="small" type="primary" @click="subAdd()">新增</el-button>
					</div>
				</el-dialog>
			</el-tab-pane>

			<el-tab-pane label="新版" :name="'b'">
				<iframe v-if="NODE_ENV" class="iframe" src="https://flow-control-uat.zfit888.com/#/oa/sysconf"></iframe>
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
			urlSrc: `https://flow-control.${getHost()}.com/#/oa/sysconf`,
			activeName: 'b',
			NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
			tableBgColor: {
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			fData: { // 表单相关数据
				id: '',
				uid: '', // 指标id
				system: '', // 系统名
				module: '', // 模块
				param: '', // 指标
				description: '', // 定义
			},
			today: {
				year: '', // 今天年份
				month: '', // 今天月份
				day: '', // 今天日期
			},
			data: {
				years: [], // 有数据年份列表
				list: [],
			},
			dlg: {
				add: false,
			},
		};
	}, // data
	created() {
		// console.log(` system config node created ... `);

	}, // created
	mounted() {
		// console.log(` system config node mounted ... `);
		this.init();
	}, // mounted
	methods: {

		init() {
			this.getData();
		}, // init

		tableSpan(data) {
			let colInd = data.columnIndex;
			let row = data.row;
			if (colInd === 0) { // 系统
				return {
					colspan: 1,
					rowspan: row.sc,
				};
			} else if (colInd === 1) { // 模块
				return {
					colspan: 1,
					rowspan: row.mc,
				};
			}
			return {
				colspan: 1,
				rowspan: 1,
			};
		}, // tableSpan

		getData() {
			// console.log(` system config getData ... `);
			const that = this;
			const url = this.baseURL + this.site.sysReport.confList;
			let params = {};
			that.$get(url, params).then((res) => {
				console.log(` system config ${url} bak  ... `, res);
				let list = [];
				if (res.code === 0 && res.object && res.object.forEach) {
					let obj = {};
					let cObj = {};
					res.object.forEach((d) => {
						let sn = d.system;
						let mn = d.module;
						let so = obj[sn];
						if (!so) {
							so = {};
							obj[sn] = so;
						}
						let ma = so[mn];
						if (!ma) {
							ma = [];
							so[mn] = ma;
						}
						ma.push(d);
						if (!cObj[sn]) {
							cObj[sn] = 1;
						} else {
							cObj[sn] += 1;
						}
						if (!cObj[sn + '_' + mn]) {
							cObj[sn + '_' + mn] = 1;
						} else {
							cObj[sn + '_' + mn] += 1;
						}
						// console.log(` cObj [${sn}] [${mn}]  [${JSON.stringify(cObj)}] ... `);
					});
					// console.log(` cObj [${JSON.stringify(cObj)}] ... `);

					for (let sk in obj) {
						let so = obj[sk];
						for (let mk in so) {
							let ma = so[mk];
							ma.forEach((md) => {
								let sn = md.system;
								let mn = md.system + '_' + md.module;
								let sc = cObj[sn];
								if (sc) {
									delete cObj[sn];
								}
								let mc = cObj[mn];
								if (mc) {
									delete cObj[mn];
								}
								md.sc = sc ? sc : 0;
								md.mc = mc ? mc : 0;
								list.push(md);
							});
						}
					}
				}
				that.data.list = list;
				// "content": [
				// 	{
				// 		"id": "2c9a10ab8c6c97c2018c6c9955ea0000",
				// 		"module": "流程系统",
				// 		"param": "指标2",
				// 		"description": "定义",
				// 		"updateBy": null,
				// 		"updateTime": null,
				// 		"createBy": "jswelland",
				// 		"createTime": "2023-12-15 16:30:37",
				// 		"isDel": 0
				// 	}
				// ],
			});
		}, // getData

		readyAdd() {
			// console.log(` in readyAdd ... `);
			this.fData = {
				id: '',
				uid: '',
				system: '', // 系统名
				module: '', // 流程系统
				param: '', // 指标
				description: '', // 定义
			};
			this.dlg.add = true;
		}, // 
		readyUpd(data) {
			// console.log(` in readyUpd ... `, data);
			this.fData = {
				id: data.id,
				uid: data.uuid, // 这里要注意不同
				system: data.system, // 系统名
				module: data.module, // 流程系统
				param: data.param, // 指标
				description: data.description, // 定义
			};
			this.dlg.add = true;
		}, // 
		subAdd() {
			// console.log(` in subAdd ... `);
			const params = {
				uuid: this.fData.uid, // 这里要注意不同
				system: this.fData.system, // 系统名
				module: this.fData.module, // 流程系统
				param: this.fData.param, // 指标
				description: this.fData.description, // 定义
			};
			const that = this;
			const url = this.baseURL + this.site.sysReport.confAdd;
			that.$post(url, params).then((res) => {
				console.log(` system config ${url} bak ... `, res);
				if (res.code === 0) {
					that.$message.success(res.msg);
					that.dlg.add = false;
					that.getData();
				} else {
					that.$message.error(res.msg);
				}
			});

		}, //
		subUpd() {
			// console.log(` in subUpd ... `);
			const params = {
				id: this.fData.id,
				uuid: this.fData.uid, // 这里要注意不同
				system: this.fData.system, // 系统名
				module: this.fData.module, // 流程系统
				param: this.fData.param, // 指标
				description: this.fData.description, // 定义
			};
			const that = this;
			const url = this.baseURL + this.site.sysReport.confUpd;
			that.$post(url, params).then((res) => {
				console.log(` system config ${url} bak ... `, res);
				if (res.code === 0) {
					that.$message.success(res.msg);
					that.dlg.add = false;
					that.getData();
				} else {
					that.$message.error(res.msg);
				}
			});

		}, // 
		subDel(data) {
			// console.log(` in subDel ... `, data);
			const that = this;
			const url = this.baseURL + this.site.sysReport.confDel + data.id;
			that.$delete(url).then((res) => {
				console.log(` system config ${url} bak ... `, res);
				if (res.code === 0) {
					that.$message.success(res.msg);
					that.getData();
				} else {
					that.$message.error(res.msg);
				}
			});
		}, // 

	}, // methods
};
</script>

<style lang="scss" scoped></style>
<style lang="scss">
#rep_sys_conf {
	.el-dialog {
		.el-dialog__header {
			color: #ffffff !important;

			.title_icon {
				display: inline-block;
			}
		}
	}
}

.iframe {
	width: 100%;
	height: 1200px;
}

.content-main {
	overflow: auto;
}
</style>