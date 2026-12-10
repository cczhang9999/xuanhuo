<template>
	<!-- 购买域名/批量购买/域名检测 -->
	<div>
		
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="CNAME" prop="cname">
				<el-input placeholder="请输入CNAME,匹配域名检测" v-model="formData.cname"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">提 交</el-button>
			</el-form-item>
		</el-form>
		<div style="margin-left:164px">
			<div>简化版域名检测（增强版正在开发中）</div>
			<div>1.输入CNAME,自动匹配对应的域名</div>
			<div>2.匹配到的域名，禁止预案切换，修改解析</div>
			<div>3.此操作会将匹配到的域名，平均分配到20个节点上</div>
			<!-- <div>注：在托管商与注册商都是阿里的情况下，删除除（* @ www）之外的解析</div> -->
		</div>
	</div>
</template>

<script>
import { subReq, subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/域名检测';

export default {
	name: 'CheckDomain',
	data() {
		return {
			pageName: pageName,
			formRules: {
				cname: [{required: true, message: '请输入CNAME'}],
			},
			formData: {
				cname: '',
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
				cname: this.formData.cname,
			};
			const paramsDesc = {
				cname: this.formData.cname,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_gfw_record_udapte',
				own: this,
			};
			const that = this;
			subWS(reqInfo, params, paramsDesc, (res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res) {
					this.$emit('receiveMsg', res.domain+ " " +  res.value + " " + res.msg  + ',', res);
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
