<template>
	<!-- 购买域名/批量购买/绑定域名实例 -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="帐号选择" prop="hoster">
				<el-select v-model="formData.hoster" placeholder="选择帐号" @change="changeHoster" filterable clearable>
					<el-option v-for="hoster in list.hosters" :label="hoster.account + ' (' + hoster.instances.length + ')'" :value="hoster.id" :key="hoster.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="实例选择" prop="instance">
				<el-select v-model="formData.instance" :placeholder="formData.hoster ? '选择实例' : '请先选择帐号'" :disabled="!formData.hoster" filterable clearable>
					<el-option v-for="instance in list.instances" :label="instance.instance_id" :value="instance.id" :key="instance.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="添加域名" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder.domain" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">绑 定</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subReq, subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/绑定域名实例';

export default {
	name: 'BindInstance',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要绑定域名'}],
			},
			formData: {
				hoster: '',
				instance: '',
				domain: '',
			},
			pholder: {
				domain: '<域名>空格[备注] 一行一条域名\n每条后面选填备注',
			},
			list: {
				hosters: [],
				instances: [],
			},
		};
	},
	created() {
		this.allAliHoster();
	}, // created
	methods: {
		/**
		 * 所有托管商账户
		 */
		allAliHoster() {
			console.log(` allAliHoster ... `);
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
					res.data.forEach((item)=>{
						if (item.vendor == 'aliyun') {
							bakArr.push(item);
						}
					});
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.hosters = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allAliHoster
		changeHoster() {
			console.log(` changeHoster [${this.formData.hoster}] ... `);
			this.formData.instance = '';
			this.list.instance = [];
			if (this.formData.hoster) {
				this.list.hosters.forEach((e) => {
					if (e.id === this.formData.hoster) {
						this.list.instances = e.instances;
						return true;
					}
				});
			}
		}, // changeHoster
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
				dns_instance_id: this.formData.instance,
				domains: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ''),
			};
			let hName = '';
			this.list.hosters.forEach((d)=>{
				if (this.formData.hoster === d.id) {
					hName = d.account;
					return true;
				}
			});
			let diName = '';
			this.list.instances.forEach((d)=>{
				if (this.formData.instance === d.id) {
					diName = d.instance_id;
					return true;
				}
			});
			const paramsDesc = {
				hoster_id: hName,
				dns_instance_id: diName,
				domains: params.domains,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_bind_instance',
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
