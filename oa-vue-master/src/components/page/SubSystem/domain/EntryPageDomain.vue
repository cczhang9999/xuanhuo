<template>
	<!-- 域名系统入口页 -->
	<div class="proj_container">
		<!-- 0{{JSON.stringify(menus)}}0 -->
		<div id="proj_container_menus">
			<h1 class="proj_container_title">{{pageName}}</h1>
			<el-menu mode="horizontal" @select="selectMenu">
				<template v-for="(menu, mInd) in menus">
					<!-- 1{{JSON.stringify(menu)}}1 -->
					<!-- 主层 -->
					<template v-if="!menu.name">
					</template>
					<template v-else-if="menu.path">
						<!-- 1{{JSON.stringify(menu)}}1 -->
						<el-menu-item :index="menu.path" :key="mInd">{{menu.name}}</el-menu-item>
					</template>
					<template v-else>
						<el-submenu :index="mInd" :key="mInd">
							<template slot="title">{{menu.name}}</template>
							<!-- 2层 -->
							<template v-for="(menu1, m1Ind) in menu">
								<!-- 2{{JSON.stringify(menu1)}}2 -->
								<template v-if="!menu1.name">
								</template>
								<template v-else-if="menu1.path">
									<!-- 2{{JSON.stringify(menu1)}}2 -->
									<el-menu-item :index="menu1.path" :key="m1Ind">{{menu1.name}}</el-menu-item>
								</template>
								<template v-else>
									<el-submenu :index="mInd+'-'+m1Ind" :key="m1Ind">
										<template slot="title">{{menu1.name}}</template>
										<!-- 3层 -->
										<template v-for="(menu2, m2Ind) in menu1">
											<!-- 3{{JSON.stringify(menu2)}}3 -->
											<template v-if="!menu2.name">
											</template>
											<template v-else-if="menu2.path">
												<!-- 3{{JSON.stringify(menu2)}}3 -->
												<el-menu-item :index="menu2.path" :key="m2Ind">{{menu2.name}}</el-menu-item>
											</template>
											<template v-else>
												<el-submenu :index="mInd+'-'+m1Ind+'-'+m2Ind" :key="m2Ind">
													<template slot="title">{{menu2.name}}</template>
													<!-- 终层 -->
													<template v-for="(menu3, m3Ind) in menu2">
														<template v-if="menu3.name && menu3.path">
															<!-- 4{{JSON.stringify(menu3)}}4 -->
															<el-menu-item :index="menu3.path" :key="m3Ind">{{menu3.name}}</el-menu-item>
														</template>
													</template>
												</el-submenu><!-- 第三层结束 -->
											</template>
										</template>
									</el-submenu><!-- 第三层结束 -->
								</template>
							</template>
						</el-submenu><!-- 第二层结束 -->
					</template>
				</template>
			</el-menu>
		</div>
		<div id="proj_container_page">
			<template v-if="upperData && upperData.page">
				<template v-if="upperData.page === '/domain/domainTableList'">
					<domain-domaintablelist @compreEvent="upCompreEvent">
					</domain-domaintablelist>
				</template>
				<template v-else-if="upperData.page === '/domain/batchoperation'">
					<domain-batchoperation @compreEvent="upCompreEvent">
					</domain-batchoperation>
				</template>
				<template v-else-if="upperData.page === '/download/downflie'">
					<download-downflie @compreEvent="upCompreEvent">
					</download-downflie>
				</template>
				<!-- 购买域名-域名列表 -->
				<template v-else-if="upperData.page === '/buy/batch_buy_domain'">
					<buy-batchbuydomain @compreEvent="upCompreEvent">
					</buy-batchbuydomain>
				</template>
				<!-- 购买域名-批量购买任务管理 -->
				<template v-else-if="upperData.page === '/buy/batch_buy_task'">
					<buy-batchbuytask @compreEvent="upCompreEvent">
					</buy-batchbuytask>
					</template>
				<!-- 自动购买任务管理 -->
				<template v-else-if="upperData.page === '/buy/task'">
					<buy-task @compreEvent="upCompreEvent">
					</buy-task>
				</template>
        <!-- 批量生成 -->
        <template v-else-if="upperData.page === '/buy/domain_batch_generated'">
          <domain-batch-generated @compreEvent="upCompreEvent">
          </domain-batch-generated>
        </template>
				<!-- 自动购买任务管理 -->
				<template v-else-if="upperData.page === '/buy/ip_list'">
					<ip-list @compreEvent="upCompreEvent">
					</ip-list>
				</template>
				<template v-else-if="upperData.page === '/buy/template'">
					<template-list @compreEvent="upCompreEvent">
					</template-list>
				</template>
				<template v-else-if="upperData.page === '/buy/buy_domain'">
					<batch-buy @compreEvent="upCompreEvent">
					</batch-buy>
				</template>
				<template v-else-if="upperData.page === '/admin/domin_Group'">
					<admin-domingroup @compreEvent="upCompreEvent">
					</admin-domingroup>
				</template>
				<template v-else-if="upperData.page === '/admin/tag_group'">
					<admin-taggroup @compreEvent="upCompreEvent">
					</admin-taggroup>
				</template>
				<template v-else-if="upperData.page === '/admin/tags'">
					<admin-tags @compreEvent="upCompreEvent">
					</admin-tags>
				</template>
				<template v-else-if="upperData.page === '/admin/tagsAuth'">
					<admin-tagsauth @compreEvent="upCompreEvent">
					</admin-tagsauth>
				</template>
				<template v-else-if="upperData.page === '/admin/white'">
					<admin-white @compreEvent="upCompreEvent">
					</admin-white>
				</template>
				<template v-else-if="upperData.page === '/book/certificate'">
					<book-certificate @compreEvent="upCompreEvent">
					</book-certificate>
				</template>
				<!-- 供应商管理 -->
				<template v-else-if="upperData.page === '/service/suppliers'">
					<service-suppliers @compreEvent="upCompreEvent">
					</service-suppliers>
				</template>
				<template v-else-if="upperData.page === '/service/hoster'">
					<service-hoster @compreEvent="upCompreEvent">
					</service-hoster>
				</template>
				<template v-else-if="upperData.page === '/service/hGroup'">
					<service-hGroup @compreEvent="upCompreEvent">
					</service-hGroup>
				</template>
				<template v-else-if="upperData.page === '/service/ispView'">
					<service-ispView @compreEvent="upCompreEvent">
					</service-ispView>
				</template>
				<!-- 日志管理 -->
				<template v-else-if="upperData.page === '/logs/domainlogs'">
					<logs-domainlogs @compreEvent="upCompreEvent">
					</logs-domainlogs>
				</template>
				<template v-else>
					不存在的 域名页面 或 配置： {{upperData.page}}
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
// 各种功能页
// 域名解析
import DomainDomaintablelist from './domain/domainTableList';
import DomainBatchoperation from './domain/batchoperation';
// 导出操作
import DownloadDownflie from './download/downflie.vue';
// 购买域名
import BuyBatchbuydomain from './buy/batch_buy_domain';
import BuyBatchbuytask from './buy/batch_buy_task';
import BuyTask from './buy/task';
import IpList from './buy/ip_list';
import templateList from './buy/template';
import BatchBuy from './buy/buy_domain';
import DomainBatchGenerated from './buy/domain_batch_generated';
// 配置管理
import AdminDomingroup from './admin/domin_Group';
import AdminTaggroup from './admin/tag_group';
import AdminTags from './admin/tags';
import AdminTagsauth from './admin/tagsAuth';
import AdminWhite from './admin/white';

// 证书管理
import BookCertificate from './book/certificate';
//供应商管理
import ServiceSuppliers from './service/suppliers';
//托管商管理
import ServiceHoster from './service/hoster';
//托管商分组
import ServiceHGroup from './service/hGroup';
//线路管理
import ServiceIspView from './service/ispView';
//日志管理
import logsDomainlogs from './logs/domainlogs';

import { reqParams } from './subReqDomain';

// // 测试菜单相关
// const tstMenu = {
// 	tm1: {
// 		menuName: '域名解析/二层1/三层1',
// 		menuPath: 'tm1',
// 	},
// 	tm2: {
// 		menuName: '域名解析/二层1/三层2',
// 		menuPath: 'tm2',
// 	},
// 	tm3: {
// 		menuName: '域名解析/二层1/三层/四层',
// 		menuPath: 'tm3',
// 	},
// };

const pageName = '域名系统';

export default {
	name: 'ProjDomain', // 系统标签名

	pageName: pageName,
	defPath: '/domain/domainTableList',

	reqParams: reqParams, // 请求参数说明，对应请求，参数的说明展示

	components: {
		// 域名解析
		DomainDomaintablelist, DomainBatchoperation,
		// 导出操作
		DownloadDownflie,
		// 购买域名
		BuyBatchbuydomain, BuyBatchbuytask, BuyTask, IpList, DomainBatchGenerated, templateList, BatchBuy,
		// 配置管理
		AdminDomingroup, AdminTaggroup, AdminTags, AdminTagsauth, AdminWhite,
		// 服务商管理 托管商管理 托管商分组 线路管理
		ServiceSuppliers, ServiceHoster, ServiceHGroup, ServiceIspView,
		// 日志管理
		logsDomainlogs,
		// 证书管理
		BookCertificate,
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

	data() {
		return {
			basePath: 'domain',
			pageName: pageName,
			pages: [
				// 域名解析
				DomainDomaintablelist, DomainBatchoperation,
				// 导出操作
				DownloadDownflie,
				// 购买域名
				BuyBatchbuydomain, BatchBuy, BuyBatchbuytask, 
				DomainBatchGenerated,
				IpList, templateList, BuyTask,
				// 配置管理
				AdminDomingroup, AdminTaggroup, AdminTags, AdminTagsauth, AdminWhite,
				// 服务商管理 托管商管理 托管商分组 线路管理
				ServiceSuppliers, ServiceHoster, ServiceHGroup, ServiceIspView,
				//日志管理
				logsDomainlogs,
				// 证书管理
				BookCertificate,
				// // 测试部分
				// tstMenu.tm1, tstMenu.tm2, tstMenu.tm3,
			],
			menus: { // 相关菜单
			},
		};
	},

	created() {
		console.log(` entry page domain created ... `);
		this.initMenu();
	}, // created

	methods: {
		/**
		 * 初始化菜单
		 */
		initMenu() {
			let menus = {};
			let tm;
			for (let ind in this.pages) {
				let page = this.pages[ind];
				let lvls = page.menuName.split('/');
				tm = menus;
				lvls.forEach(menuName => {
					if (!tm[menuName]) {
						tm[menuName] = {
							name: menuName,
						};
					}
					tm = tm[menuName];
				});
				tm.path = page.menuPath;
			}
			// console.log(` initMenu [${this.pageName}] -> [${JSON.stringify(menus)}] ... `);
			this.menus = menus;
		}, // initMenu
		/**
		 * 选择菜单
		 */
		selectMenu(val) {
			console.log(` selectMenu ... `, val, window.location);
			// 切换url
			let path = `${window.location.pathname}?p=${val.startsWith('/') ? val : ('/' + val)}`;
			console.log(` url change [${path}] ... `);
			// window.location.href = path;
			this.$router.push(path);
		}, // selectMenu
		/**
		 * 向上的综合事件
		 */
		upCompreEvent(name, params) {
			this.$emit('compreEvent', name, params);
		}, // compreEvent
	}
}
</script>

<style lang="scss" scoped>

</style>
