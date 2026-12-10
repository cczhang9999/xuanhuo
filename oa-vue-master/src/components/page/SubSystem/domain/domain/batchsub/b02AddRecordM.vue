<template>
	<!-- 购买域名/批量购买/添加解析（多对多） -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="添加域名" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder.domain" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item>
				<table style="border-spacing: 2px 12px;">
					<tr v-for="(record, rind) in formData.records" :key="rind">
						<td><!-- 禁止输入空格 -->
							<el-input v-model="record.record" placeholder="主机记录"></el-input>
						</td>
						<td>
							<el-select v-model="record.typ" placeholder="选择类型" style="width: 100%" clearable>
								<el-option label="A" value="A"></el-option>
								<el-option label="CNAME" value="CNAME"></el-option>
								<el-option label="MX" value="MX"></el-option>
								<el-option label="TXT" value="TXT"></el-option>
								<el-option label="NS" value="NS"></el-option>
								<el-option label="AAA" value="AAA"></el-option>
								<el-option label="SRV" value="SRV"></el-option>
								<el-option label="CAA" value="CAA"></el-option>
							</el-select>
						</td>
						<td>
							<el-input v-model="record.value" placeholder="记录值" ></el-input>
						</td>
						<td>
							<el-cascader v-model="record.queryVal" :options="list.isps" placeholder="选择线路"></el-cascader>
						</td>
						<td>
							<el-input v-model="record.mx" placeholder="输入MX" ></el-input>
						</td>
						<td>
							<el-input v-model="record.ttl" placeholder="输入TTL" ></el-input>
						</td>
						<td>
							<el-input v-model="record.description" placeholder="备注" ></el-input>
						</td>
						<td @click="delRecord(rind)">
							<i class="el-icon-remove-outline" color="#52c41a"></i>
						</td>
					</tr>
				</table>
				<el-button style="margin-top:16px;width:100%" icon="el-icon-plus" @click="addRecord">添加解析</el-button>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">添 加</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subReq, subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/添加解析（多对多）';

export default {
	name: 'AddRecordM',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要添加域名'}],
			},
			formData: {
				domain: '',
				records: [],
			},
			pholder: {
				domain: '一行一条域名',
			},
			list: {
				isps: [],
				origIsps: [], // 原始isp
			},
		};
	},

	created() {
		this.allIsp();
	}, // created

	methods: {
		/**
		 * 所有线路
		 */
		allIsp() {
			console.log(` allIsp ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_ispview',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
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
								value: item.id,
								label: item.name,
							};
							objs[item.id + ''] = obj;
						} else {
							obj.value = item.id;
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
									value: item.parent_id,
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
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.isps = bakArr;
				that.list.origIsps = oldArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // allIsp
		ispsSort(arr) {
			arr.sort(function(a, b){return a.id - b.id});
		}, // ispsSort
		/**
		 * 新增解析
		 */
		addRecord() {
			console.log(` addRecord ... `);
			this.formData.records.push({
				record: '',
				typ: '',
				value: '',
				queryVal: [],
			});
		}, // addRecord
		delRecord(ind) {
			console.log(` delRecord [${ind}] ... `);
			this.formData.records.splice(ind, 1);
		}, // delRecord
		/**
		 * 提交
		 */
		submit() {
			console.log(` submit ... [${JSON.stringify(this.formData)}] ... `);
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
			let records = [];
			this.formData.records.forEach((item)=>{
				if (item.queryVal.length) {
					item.ISPViewID = item.queryVal[item.queryVal.length - 1] + '';
				} else {
					item.ISPViewID = '';
				}
				let ispName = '';
				this.list.origIsps.forEach((d)=>{
					if (d.id + '' === item.ISPViewID) {
						ispName = d.display_name;
						return true;
					}
				});
				records.push({
					record: item.record,
					typ: item.typ,
					value: item.value,
					ISPViewID: ispName,
					mx: item.mx,
					ttl: item.ttl,
					description: item.description,
				});
			});
			const params = {
				token: '#{token}',
				domains: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' '),
				records: this.formData.records,
			};
			const paramsDesc = {
				domains: params.domains,
				records: records,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_record',
				own: this,
			};
			const that = this;
			subWS(reqInfo, params, paramsDesc, (res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res) {
					this.$emit('receiveMsg', res.domain+" "+res.record+" "+res.value+" "+res.msg+',', res);
				} else {
					console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				}
			});
		}, // submit
	}, // 

}
</script>

<style lang="scss" scoped>
</style>
