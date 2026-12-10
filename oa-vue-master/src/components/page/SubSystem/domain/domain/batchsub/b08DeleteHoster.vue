<template>
	<!-- 购买域名/批量购买/批量移除托管商 -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="帐号选择" prop="hoster">
				<el-select v-model="formData.hoster" placeholder="选择帐号" filterable clearable>
					<el-option v-for="hoster in list.hosters" :label="hoster.account" :value="hoster.id" :key="hoster.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="移除域名" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder.domain" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">移除托管商</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subReq, subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/批量移除托管商';

export default {
	name: 'DeleteHoster',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要处理域名'}],
			},
			formData: {
				hoster: '',
				domain: '',
			},
			pholder: {
				domain: '请输入需要移除托管商的域名 一行一条域名',
			},
			list: {
				hosters: [],
			},
		};
	},
	created() {
		this.allHoster();
	}, // created
	methods: {
		/**
		 * 所有托管商账户
		 */
		allHoster() {
			console.log(` allHoster ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_hoster_list',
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
				that.list.hosters = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allHoster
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
				hoster_id: this.formData.hoster,
				domains: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' '),
			};
			let hName = '';
			this.list.hosters.forEach((d) => {
				if (params.hoster_id === d.id) {
					hName = d.account;
					return true;
				}
			});
			const paramsDesc = {
				hoster_id: hName,
				domains: params.domains,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_domain_delete',
				own: this,
			};
			const that = this;
			subWS(reqInfo, params, paramsDesc, (res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res) {
					this.$emit('receiveMsg', res.domain+" "+res.msg+',', res);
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
