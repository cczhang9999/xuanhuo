<template>
	<!-- 购买域名/批量购买/批量删除解析 -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="域名记录" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder.domain" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">删 除</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/批量删除解析';

export default {
	name: 'DeleteRecord',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要删除域名'}],
			},
			pholder: {
				domain: '一行一条域名，内容用“空格”分隔。\n示例：\n dns.com * CNAME www.boce.com 60 \n提示：\n · 填写顺序：已存在域名 主机记录 类型 记录值',
			},
			formData: {
				domain: '',
			},
		};
	},

	methods: {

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
				lines: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' ').split(','),
			};
			const paramsDesc = {
				lines: params.lines,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_del_record',
				own: this,
			};
			const that = this;
			subWS(reqInfo, params, paramsDesc, (res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res) {
					this.$emit('receiveMsg', res.line + " " + res.msg + ',', res);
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
