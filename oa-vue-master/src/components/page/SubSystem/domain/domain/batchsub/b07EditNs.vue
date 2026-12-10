<template>
	<!-- 购买域名/批量购买/批量修改NS -->
	<div>
		
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="添加域名" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder.domain" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item label="NS">
				<table style="width: 100%;border-spacing: 2px 12px;">
					<tr v-for="(ns, nind) in formData.nss" :key="nind">
						<td>
							<el-input v-model="ns.txt" placeholder="请输入ns,结尾不需要加点！！！" ></el-input>
						</td>
						<td style="width: 48px;text-align: center;" @click="delNs(nind)">
							<i class="el-icon-remove-outline" color="#52c41a"></i>
						</td>
					</tr>
				</table>
				<el-button style="margin-top:16px;width:100%" icon="el-icon-plus" @click="addNs">添加NS</el-button>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">添 加</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/批量修改NS';

export default {
	name: 'EditNs',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要处理域名'}],
			},
			formData: {
				domain: '',
				nss: [],
			},
			pholder: {
				domain: '一行一条域名，ns至少填写两条',
			},
		};
	},
	methods: {
		
		/**
		 * 新增NS
		 */
		addNs() {
			console.log(` addNs ... `);
			this.formData.nss.push({
				txt: '',
			});
		}, // addRecord
		delNs(ind) {
			console.log(` delNs [${ind}] ... `);
			this.formData.nss.splice(ind, 1);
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
			let nss = [];
			this.formData.nss.forEach((item)=>{
				if (item.txt && item.txt.trim()) {
					nss.push(item.txt.trim());
				}
			});
			if (!nss.length) {
				this.$message.warning(`请先录入有效ns`);
				return;
			}
			const params = {
				token: '#{token}',
				domains: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' '),
				nameservers: nss.join(',') + ',', // 为了python的当前问题处理 2022-03-25
			};
			const paramsDesc = {
				domains: params.domains,
				nameservers: nss.join(','),
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_nameservers',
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
