<template>
	<!-- 购买域名/批量购买/添加解析（自定义） -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="格式选择" prop="vendor">
				<el-radio-group v-model="formData.vendor">
					<el-radio label="dns">DNS格式</el-radio>
					<el-radio label="aliyun">阿里云格式</el-radio>
				</el-radio-group>
			</el-form-item>
			<el-form-item label="域名记录" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder[formData.vendor]" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">添 加</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/添加解析（自定义）';

export default {
	name: 'AddRecordC',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要添加域名'}],
			},
			pholder: {
				dns: '一行一条记录，内容用“空格”分隔，上限500个记录。\n（DNS账号开通 高级批量操作 后可同时操作5000个记录） 。\n示例：dns.com @ A 1.1.1.1 备注\n dns.com * CNAME www.boce.com 60 备注\n提示：\n · 填写顺序：已存在域名 主机记录 类型 记录值 TTL或者备注\n· MX和线路不填，默认为“1”和“默认”，',
				aliyun: '一行一条记录，内容用“空格”分隔。\n格式：域名 记录类型 主机记录 记录值 ttl 备注\n示例：dns.com  A @ 1.1.1.1 60 备注\n 或者：abc.com A @ 190.0.0.1 备注\n或者：abc.com A @ 190.0.0.1\n 支持复制黏贴到输入框，但请核对数据是否正确。',
			},
			formData: {
				vendor: 'dns',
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
				vendor: this.formData.vendor,
				lines: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' ').split(','),
			};
			const paramsDesc = {
				vendor: this.formData.vendor === 'aliyun' ? '阿里云格式' : 'DNS格式' ,
				lines: params.lines,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_record2',
				own: this,
			};
			const that = this;
			subWS(reqInfo, params, paramsDesc, (res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res) {
					this.$emit('receiveMsg', res.domain + " " + res.record + " " + res.value + " " + res.msg + ',', res);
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
