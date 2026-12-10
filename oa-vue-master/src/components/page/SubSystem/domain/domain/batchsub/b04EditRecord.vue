<template>
	<!-- 购买域名/批量购买/批量修改解析 -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="格式选择" prop="mode">
				<el-radio-group v-model="formData.mode">
					<el-radio label="">精确匹配</el-radio>
					<el-radio label="simple">简单匹配</el-radio>
					<el-radio label="suspicious">模糊匹配</el-radio>
				</el-radio-group>
			</el-form-item>
			<el-form-item label="域名记录" prop="domain">
				<el-input type="textarea" :rows="12" :placeholder="pholder[formData.mode ? formData.mode : 'mode']" v-model="formData.domain"></el-input>
			</el-form-item>
			<el-form-item v-if="formData.mode !== 'suspicious'" label="主机记录" prop="record">
				<el-input type="text" placeholder="输入主机记录" v-model="formData.record"></el-input>
			</el-form-item>
			<el-form-item v-if="formData.mode !== 'suspicious'" label="记录值" prop="value">
				<el-input type="text" placeholder="输入记录值" v-model="formData.value"></el-input>
			</el-form-item>
			<el-form-item v-if="formData.mode !== 'suspicious'" label="TTL" prop="ttl">
				<el-input type="text" placeholder="输入TTL" v-model="formData.ttl"></el-input>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">提 交</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/批量修改解析';

export default {
	name: 'EditRecord',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要处理域名'}],
			},
			formData: {
				mode: '',
				domain: '',
				record: '',
				value: '',
				ttl: '',
			},
			pholder: {
				mode: '一行一条记录，内容用“空格”分隔，\n示例：\n dns.com dd A 1.1.1.1\n dns.com cc CNAME www.boce.com 中国联通_甘肃\n提示：\n · 填写顺序：域名 主机记录 类型 记录值 线路名（若不输入线路名，匹配多条记录则修改多条）',
				simple: '一行一条记录，内容用“空格”分隔，\n示例：\n dns.com dd \n dns.com cc \n提示：\n · 填写顺序：域名 主机记录\n · 若一个域名存在2个以上相同的主机头，则会修改失败',
				suspicious: '一行一条记录，内容用“空格”分隔\n示例1：dns.com dd A 1.1.1.1\n示例2：dns.com dd CNAME www.boce.com aws-default\n填写顺序：域名 主机头 类型 修改之后的记录值 线路名（线路名非必填）',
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
				match_mode: this.formData.mode,
				lines: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' ').split(','),
			};
			const paramsDesc = {
				match_mode: this.formData.mode === 'suspicious' ? '模糊匹配' : (this.formData.mode === 'simple' ? '简单匹配' : '精确匹配'),
				lines: params.lines,
			};
			if (this.formData.mode !== 'suspicious') {
				params.record = this.formData.record;
				params.value = this.formData.value;
				params.ttl = this.formData.ttl;
				paramsDesc.record = this.formData.record;
				paramsDesc.value = this.formData.value;
				paramsDesc.ttl = this.formData.ttl;
			}
			console.log(` submit ... [${JSON.stringify(params)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_modify_record',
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
