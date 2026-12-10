<template>
	<!-- 配置管理/白名单管理 -->
	<div class="sub_domain_cg">
		<el-alert title="分配白名单权限的人，可操作白名单加锁的域名，如增删改解析，解析切换厂商功能" type="info" show-icon></el-alert>
		<new-transfer class="domain_white_transfer" filterable v-model="list.whites" :titles="['所有用户', '已有用户']" :button-texts="['取消', '分配']" :data="list.users" @change="changeWhite">
		</new-transfer>
	</div>
</template>

<script>
import NewTransfer from '@/components/transfer/index';

import { subReq, ssoReq } from "./../subReqDomain"; // 通用请求模块

const pageName = '配置管理/白名单管理';
const pagePath = 'admin/white';

export default {
	components: { NewTransfer },
	name: 'AdminWhite',
	menuName: pageName, // 用于功能页菜单显示控制
	menuPath: pagePath, // 用于功能页菜单显示控制
	data() {
		return {
			pageName: pageName,
			list: {
				users: [],
				whites: [],
			},
		};
	},
	created() {
		this.allUsers();
	}, // created
	methods: {
		allUsers() {
			// const params = {
			// 	limit: 10000,
			// 	page: 1,
			// };
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_user_list',
				own: this,
			};
			const that = this;
			ssoReq(reqInfo).then((res, apiInfo)=>{
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					res.data.forEach((item) => {
						bakArr.push({
							key: item.id + '',
							label: item.name,
						});
					});
				}
				// console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.users = bakArr;
				that.allWhite();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allUsers
		/**
		 * 所有白名单
		 */
		allWhite() {
			const params = {
				limit: 10000,
				page: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_white_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res, apiInfo)=>{
				let bakArr = [];
				if (res.data && res.data.whitelist && res.data.whitelist.length) {
					bakArr = res.data.whitelist;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.whites = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allWhite
		/**
		 * 变更白名单
		 */
		changeWhite(all, dire, ids) {
			console.log(` changeWhite ... `, dire, ids);
			if (dire === 'right') {
				this.addWhite(ids);
			} else if (dire === 'left') {
				this.decWhite(ids);
			} else {
				console.log(` where what ? `);
			}
		}, // changeWhite
		/**
		 * 新增白名单
		 */
		addWhite(ids) {
			const params = {
				user_id_list: ids,
			};
			let names = [];
			this.list.users.forEach((d)=>{
				if (ids.indexOf(d.key) !== -1) {
					names.push(d.label);
				}
			});
			const paramsDesc = {
				user_id_list: names,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'post_white_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				that.allWhite();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // addWhite
		/**
		 * 移除白名单
		 */
		decWhite(ids) {
			const params = {
				user_id_list: ids,
			};
			let names = [];
			this.list.users.forEach((d)=>{
				if (ids.indexOf(d.key) !== -1) {
					names.push(d.label);
				}
			});
			const paramsDesc = {
				user_id_list: names,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'delete_white_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				that.allWhite();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // decWhite
	},
}
</script>

<style lang="scss" scoped>
.sub_domain_cg {
	padding: 26px;
	height: 100%;
}
</style>
<style lang="scss">
.sub_domain_cg {
	.domain_white_transfer {
		margin-top: 16px;
		width: 100%;
		height: calc(100% - 96px);
		.el-transfer__buttons {
			width: 128px;
		}
		.el-transfer-panel__body {
			height: calc(100% - 42px);
		}
		.el-transfer-panel {
			width: calc( (100% - 130px) / 2);
			height: 100%;
		}
		.el-transfer-panel__list {
			height: calc(100% - 64px);
		}
	}
}
</style>


