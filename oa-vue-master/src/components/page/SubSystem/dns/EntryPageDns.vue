<template>
	<!-- 对抗系统入口页 -->
	<div class="proj_container">
		<div id="proj_container_menus">
			<el-menu :default-active="activeIndex" class="el-menu-demo" mode="horizontal" @select="handleSelect">
				<el-menu-item index="1">处理中心</el-menu-item>
				<el-submenu index="2">
					<template slot="title">我的工作台</template>
					<el-menu-item index="2-1">选项1</el-menu-item>
					<el-menu-item index="2-2">选项2</el-menu-item>
					<el-menu-item index="2-3">选项3</el-menu-item>
					<el-submenu index="2-4">
						<template slot="title">选项4</template>
						<el-menu-item index="2-4-1">选项1</el-menu-item>
						<el-menu-item index="2-4-2">选项2</el-menu-item>
						<el-menu-item index="2-4-3">选项3</el-menu-item>
					</el-submenu>
				</el-submenu>
				<el-menu-item index="3" disabled>消息中心</el-menu-item>
				<el-menu-item index="4"><a href="https://www.ele.me" target="_blank">订单管理</a></el-menu-item>
			</el-menu> 
		</div>
		<div id="proj_container_page">
			<template v-if="upperData && upperData.page">
				<template v-if="upperData.page === '/dns_domain_port'">
					<dnsdomainport>
					</dnsdomainport>
				</template>
				<template v-else-if="upperData.page === '/dns_project'">
					<dnsproject>
					</dnsproject>
				</template>
				<template v-else-if="upperData.page === '/dns_manage/dns_manage'">
					<dnsmanage-dnsmanage>
					</dnsmanage-dnsmanage>
				</template>
				<template v-else>
					不存在的 域名 页面： {{upperData.page}}
				</template>
			</template>
			<template v-else>
				<!-- TODO: 开发完成后，下面文字去掉 2022-03-02 -->
				初始化或切换页面状态
			</template>
		</div>
	</div>
</template>

<script>
import Dnsdomainport from './dns_domain_port';
import Dnsproject from './dns_project';

import DnsmanageDnsmanage from './dns_manage/dns_manage';

export default {
	name: 'ProjDns', // 系统标签名

	pageName: '这里是对抗系统',
	defPath: '/dns_domain_port',

	components: {
		// 落地域名对抗
		Dnsdomainport, Dnsproject,
		// 主站域名对抗
		DnsmanageDnsmanage,
		// 操作日志
	},

	props: {
		/**
		 * 上层传下的数据
		 */
		upperData: {
			type: Object,
			default() {
				return {};
			}
		},
	},

	created() {
		console.log(` entry page dns created ... `);
	}, // created

}
</script>

<style lang="scss" scoped>
.proj_container {
	width: 100%;
	height: 100%;

}
</style>
