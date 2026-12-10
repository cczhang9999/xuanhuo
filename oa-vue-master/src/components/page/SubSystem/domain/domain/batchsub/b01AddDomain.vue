<template>
	<!-- 购买域名/批量购买/添加域名 -->
	<div>
		<el-form class="bo_form" ref="ruleform" :model="formData" :rules="formRules" label-width="140px">
			<el-form-item label="帐号选择" prop="hoster">
				<el-select v-model="formData.hoster" placeholder="选择帐号" @change="changeHoster" filterable clearable>
					<el-option v-for="hoster in list.hosters" :label="hoster.account + (hoster.instances.length ? ' (' + hoster.instances.length + ')' : '')" :value="hoster.id" :key="hoster.id"></el-option>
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
			<el-form-item label="添加标签" prop="tags">
				<el-select v-model="formData.tags" multiple  placeholder="选择标签" filterable clearable>
					<el-option v-for="tag in list.tags" :label="tag.name" :value="tag.id" :key="tag.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="加入分组" prop="hgroup">
				<el-select v-model="formData.hgroup" :placeholder="formData.hoster ? '选择分组' : '请先选择帐号'" :disabled="!formData.hoster" filterable clearable>
					<el-option v-for="hgroup in list.hgroups" :label="hgroup.group_name" :value="hgroup.id" :key="hgroup.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" @click="submit">添 加</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { subReq, subWS } from "./../../subReqDomain"; // 通用请求模块

const pageName = '域名解析/批量操作/添加域名';

export default {
	name: 'AddDomain',
	data() {
		return {
			pageName: pageName,
			formRules: {
				domain: [{required: true, message: '请输入要添加域名'}],
			},
			formData: {
				hoster: '',
				instance: '',
				domain: '',
				tags: [],
				hgroup: '',
			},
			pholder: {
				domain: '<域名>空格[备注] 一行一条域名\n每条后面选填备注',
			},
			list: {
				hosters: [],
				instances: [],
				domains: [],
				tags: [],
				hgroups: [],
			},
		};
	},
	created() {
		this.allHoster();
		this.allTags();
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
		changeHoster() {
			console.log(` changeHoster [${this.formData.hoster}] ... `);
			this.formData.instance = '';
			this.formData.hgroup = '';
			this.list.instance = [];
			if (this.formData.hoster) {
				this.list.hosters.forEach((e) => {
					if (e.id === this.formData.hoster) {
						this.list.instances = e.instances;
						return true;
					}
				});
			} else {
				this.list.hgroups = [];
				return;
			}
			this.hosterHgroups();
		}, // changeHoster
		hosterHgroups() {
			console.log(` hosterInstance ... `);
			const params = {
				limit: 1000,
				hoster_id: this.formData.hoster,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_hgroup_list',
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
				that.list.hgroups = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // hosterInstance
		/**
		 * 所有标签
		 */
		allTags() {
			console.log(` allTags ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_tag_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				// bakArr.unshift({id: '', name: '标签ALL'});
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.tags = bakArr;
			}).catch((res)=>{
				if (res) {
					console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				}
			});
		}, // allTags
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
				domains: this.formData.domain.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' '),
				tag_id: this.formData.tags,
				group_id: this.formData.hgroup,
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
			let tName = [];
			this.list.tags.forEach((d)=>{
				if (this.formData.tags.indexOf(d.id) !== -1) {
					tName.push(d.name);
				}
			});
			let gName = '';
			this.list.hgroups.forEach((d)=>{
				if (this.formData.hgroup === d.id) {
					gName = d.group_name;
					return true;
				}
			});
			const paramsDesc = {
				hoster_id: hName,
				dns_instance_id: diName,
				domains: params.domains,
				tag_id: tName,
				group_id: gName,
			};
			console.log(` submit ... [${JSON.stringify(params)}] ---> \n [${JSON.stringify(paramsDesc)}] ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_bulk_domain',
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
