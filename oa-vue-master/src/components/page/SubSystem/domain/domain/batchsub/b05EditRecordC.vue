<template>
	<!-- 购买域名/批量购买/批量修改解析（CDN） -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="CDN厂商选择" prop="cdnVendor">
				<el-select v-model="formData.cdnVendor" placeholder="选择CDN厂商" filterable clearable>
					<el-option v-for="cdnVendor in list.cdnVendors" :label="cdnVendor.name" :value="cdnVendor.id" :key="cdnVendor.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="域名记录" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder.domain" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item label="记录值" prop="value">
				<el-input type="text" placeholder="输入记录值" v-model="formData.value"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">提 交</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subReq, subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/批量修改解析（CDN）';

export default {
	name: 'EditRecordC',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要处理域名'}],
				value: [{required: true, message: '请输入记录值'}],
			},
			formData: {
				cdnVendor: '',
				domain: '',
				value: '',
			},
			pholder: {
				domain: '一行一条域名',
			},
			list: {
				cdnVendors: [], // cdn厂商
			},
		};
	},
// domains: ["www.aa.com", "www.bb.com"]
// 0: "www.aa.com"
// 1: "www.bb.com"
// token: "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJpYXQiOjE2NDY5OTIxMDQsImRhdGEiOnsidXNlcl9pZCI6MjgwNSwidXNlcm5hbWUiOiJqc3dlbGxhbmQiLCJlbWFpbCI6Impzd2VsbGFuZEBpdGNvbTg4OC5jb20iLCJpc19zdXBlciI6MH19.vvC2N5SD4syhfFapy3AqnrZMuldroA8YNtseZNICM4A"
// value: "jilu1"
// vendor_id: 1
	created() {
		this.allCdnVendor();
	}, // 
	methods: {
		
		/**
		 * 所有CDN厂商账户
		 */
		allCdnVendor() {
			console.log(` allCdnVendor ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_cdn_vendor_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.cdnVendors = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // allCdnVendor
		/**
		 * 提交
		 */
		submit() {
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
				token: '#{token}',
				vendor_id: this.formData.cdnVendor,
				domains: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' ').split(','),
				value: this.formData.value,
			};
			let vName = '';
			this.list.cdnVendors.forEach((d) => {
				if (params.vendor_id === d.id) {
					vName = d.name;
					return true;
				}
			});
			const paramsDesc = {
				vendor_id: vName,
				domains: params.domains,
				value: this.formData.value,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_record_udapte',
				own: this,
			};
			const that = this;
			subWS(reqInfo, params, paramsDesc, (res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res) {
					this.$emit('receiveMsg', res.domain + " " + res.msg + ',', res);
				} else {
					console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				}
			});
		}, // submit
	},
}
</script>

<style lang="scss" scoped>
</style>
