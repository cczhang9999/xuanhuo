<template>
	<main class="content-main">
		<el-tabs v-model="activeName" class="demo-tabs">
			<el-tab-pane label="旧版" :name="'a'">

				<div class="card-search">
					<div class="card-search-flex">
						<div class="card-search-first">
							<div class="card-search-first-all" @click="handleSearchAllType">全部</div>
						</div>
						<div class="card-search-left" :style="styleOption">
							<div class="card-search-type" v-for="(value, name, index) in appTypeList" :key="index">
								<div class="card-search-type-name">{{ name }}</div>
								<div class="card-search-type-link">
									<div class="card-search-type-item" v-for="(item, i) in value" :key="i">
										<div :class="[currentD == i && currentI == index ? 'card-search-type-active' : '', 'card-search-type-text']"
											@click="headleSearchTypeName(item.key, i, index)">{{ item.name }}</div>
									</div>
								</div>
							</div>
						</div>
						<div class="card-search-right">
							<div class="card-search-unfold" @click="handleUnfold">{{ arrowText }}<i
									:class="arrowIcon"></i></div>
						</div>
					</div>
				</div>

				<div class="filter-container card-search clearfix">
					<el-row :gutter="24">
						<el-col :span="8">
							<el-input class="filter-item" v-model="search" size="small" clearable placeholder="请输入审批编号"
								suffix-icon="el-icon-search" v-on:input="onsearch">
								<template slot="prepend">审批编号</template>
							</el-input>
						</el-col>
						<el-col :span="8">
							<el-input class="filter-item" size="small" suffix-icon="el-icon-search"
								placeholder="请输入流程名称" v-model="processName" v-on:input="onsearch" clearable>
								<template slot="prepend">流程名称</template>
							</el-input>
						</el-col>
						<el-col :span="8">
							<el-input class="filter-item" v-model="content" size="small" clearable
								placeholder="请输入流程内容(若不选时间,默认查询三个月)" suffix-icon="el-icon-search" v-on:input="onsearch">
								<template slot="prepend">流程内容</template>
							</el-input>
						</el-col>
					</el-row>
					<el-row :gutter="24" style="margin-top:10px;">
						<el-col :span="8">
							<el-date-picker class="el-col-item" size="small" v-model="dateValue" type="datetimerange"
								@change="onsearch" range-separator="至" start-placeholder="开始日期"
								value-format="yyyy-MM-dd HH:mm:ss" end-placeholder="结束日期"></el-date-picker>
						</el-col>
						<el-col :span="8">
							<el-input v-model="userName" placeholder="请输入申请人名，按回车搜索。" size="small"
								suffix-icon="el-icon-search" class="filter-item" clearable
								@keyup.enter.native="onsearch">
								<template slot="prepend">申请人名</template>
							</el-input>
						</el-col>
					</el-row>
				</div>

				<el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor"
					size="medium">
					<el-table-column align="center" prop="processInstanceId" label="流程编号" width="100">
						<template slot-scope="scope">
							<el-tooltip effect="dark" :content="scope.row.processInstanceId" placement="bottom">
								<el-button class="tag-read" size="small"
									type="text">{{ scope.row.processInstanceId.slice(-6) }}</el-button>
							</el-tooltip>
							<el-tooltip effect="dark" content="复制编号" placement="top">
								<el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy"
									:data-clipboard-text="scope.row.processInstanceId" @click="copy"></el-button>
							</el-tooltip>
						</template>
					</el-table-column>
					<el-table-column align="left" prop="processApply.title" label="流程标题"></el-table-column>
					<el-table-column align="center" prop="type" label="审批事项" width="150"></el-table-column>
					<el-table-column align="center" prop="processApply.userName" label="申请人" width="100">
						<template slot-scope="scope">
							<el-tag size="small" type="info">{{ scope.row.processApply.userName }}</el-tag>
						</template>
					</el-table-column>
					<el-table-column align="center" prop="name" label="审批节点" width="150"></el-table-column>
					<el-table-column align="center" prop="createTime" label="创建时间" width="170"></el-table-column>
					<el-table-column align="center" label="操作" width="230">
						<template slot-scope="scope">
							<el-button type="primary" @click="openDetail(scope.row)" size="mini"
								icon="el-icon-info">详情</el-button>
							<el-button v-if="scope.row.name != '验收' && scope.row.name != '确认'" type="primary"
								@click="ondialogDelegateUser(scope.row)" size="mini"
								icon="el-icon-user-solid">添加审批人</el-button>
						</template>
					</el-table-column>
				</el-table>

				<footer class="footer clearfix">
					<div class="pagination">
						<el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"
							layout="total, sizes, prev, pager, next, jumper" :total="total"></el-pagination>
					</div>
				</footer>
				<!-- TODO: -->
				<el-dialog title="添加审批人" width="640px" :visible.sync="show.addAgent" @close="closeAddAgent">
					<new-transfer filterable v-model="userIDs" :titles="titles" :data="optionsUse"
						:props="defaultbuttonProps" :max="1" width="30%">
						<span slot-scope="{ option }">{{ option.name }}</span>
					</new-transfer>
					<div slot="footer" class="dialog-footer">
						<el-button type="info" size="small" icon="el-icon-close" @click="closeAddAgent">关 闭</el-button>
						<el-button type="primary" size="small" icon="el-icon-check" @click="onDelegateUser">确
							定</el-button>
					</div>
				</el-dialog>
				<!-- <el-dialog title="添加审批人" width="640px" :visible.sync="show.addAgent" @close="closeAddAgent">
			<div class="align-center" v-if="tempOptionsUse">
				<new-select ref="agentSelect" style="width:100%;" size="small" v-model="userID" filterable clearable placeholder="请选择审批人">
					<template v-for="item in tempOptionsUse">
						<new-option :key="item.id" :label="item.name" :value="item.id"></new-option>
						<!- - <new-option v-if="(oind < 30) || (oind >= eleData.showMin && oind <= eleData.showMax)" :key="item.id" :label="item.name + '_' + oind" :value="item.id"></new-option>
						<li v-else class="el-select-dropdown__item" :key="item.id">
							<span>{{item.name + '_' + oind}}</span>
						</li> - ->
					</template>
				</new-select>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button type="info" size="small" icon="el-icon-close" @click="closeAddAgent">关 闭</el-button>
				<el-button type="primary" size="small" icon="el-icon-check" @click="onDelegateUser">确 定</el-button>
			</div>
		</el-dialog> -->
			</el-tab-pane>
			<el-tab-pane label="新版" :name="'b'">
				<iframe v-if="NODE_ENV" class="iframe"
					src="https://flow-control-uat.zfit888.com/#/oa/activityTask"></iframe>
				<iframe v-else class="iframe" :src='urlSrc'></iframe>
			</el-tab-pane>
		</el-tabs>
	</main>
</template>

<script>
import Clipboard from "clipboard";
import { getHost } from '@/utils/host'
import style from "@/styles/variables.scss";
import NewTransfer from '@/components/transfer/index';
// import NewSelect from '@/components/select/index';
// import NewOption from '@/components/select/src/option';

export default {
	components: { NewTransfer },
	// components: { NewSelect, NewOption },
	data() {
		return {
			urlSrc: `https://flow-control.${getHost()}.com/#/oa/activityTask`,
			activeName: 'a',
			NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
			tableBgColor: {
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},

			currentI: null,
			currentD: null,
			switch_arrow: false,
			arrowText: '展开',
			arrowIcon: 'el-icon-arrow-down',
			styleOption: {
				maxHeight: '82px',
			},

			total: 0,
			page: 1,
			limit: 10,

			search: "",
			content: "",
			userName: "",
			processName: "",
			appType: "",

			tableData: [],
			appTypeList: [],
			dateValue: [],
			// agentVisible: false,
			loading: true,
			optionsUse: [],
			tempOptionsUse: undefined,
			taskID: '',
			userID: '',
			userIDs: [],
			titles: ["所有用户", "要添加用户"],
			defaultbuttonProps: {
				key: "id",
				label: "name",
			},
			show: {
				addAgent: false,
			},
			// eleData: { // 元素数据
			//	ele: undefined,
			//	lineHeight: 34, // 单一数据高
			//	panelHeight: 0, // 窗体高
			//	panelScroll: 0, // 窗体当前滚动条
			//	showMin: 0, // 最小显示元素索引
			//	showMax: 20, // 最大显示元素索引
			//}, // eleData
		};
	},

	created() {
		let userData = JSON.parse(sessionStorage.getItem('user'));
		this.user_id = userData.user.id;
		this.keyList();
		this.getUse();
		/** 进入页面判断链接是否携带参数 */
		let id = this.$route.query.processInstanceId;
		if (id) {
			this.search = id;
			this.onsearch();
		} else if (this.$route.params.cache) {
			// 复原搜索栏参数
			let cache_data = localStorage.getItem('search_data')
			cache_data = JSON.parse(cache_data)
			this.page = cache_data.page
			this.limit = cache_data.size
			cache_data.startTime ? this.dateValue[0] = cache_data.startTime : this.dateValue = []
			cache_data.endTime ? this.dateValue[1] = cache_data.endTime : this.dateValue = []
			this.search = cache_data.processInstanceId
			this.content = cache_data.content
			this.userName = cache_data.userName
			this.appType = cache_data.processDefinitionKey
			this.processName = cache_data.title
			// 复原分类搜索激活状态
			if (this.appType) {
				this.handleUnfold();
				this.currentI = Number(localStorage.getItem('currentI'))
				this.currentD = Number(localStorage.getItem('currentD'))
			}
			this.getData(cache_data)
		} else {
			this.getData()
		}
	},

	methods: {
		/** 查询全部分类 */
		handleSearchAllType() {
			this.currentI = null;
			this.currentD = null;
			this.appType = '';
			this.onsearch();
		},
		/** 展开关闭分类 */
		handleUnfold() {
			if (this.switch_arrow) {
				this.arrowText = '展开'
				this.arrowIcon = 'el-icon-arrow-down'
				this.styleOption = { maxHeight: '82px' }
				this.switch_arrow = false;
			} else {
				this.arrowText = '收起'
				this.arrowIcon = 'el-icon-arrow-up'
				this.styleOption = { height: 'auto' }
				this.switch_arrow = true;
			}
		},
		/** 点击分类名称查询 */
		headleSearchTypeName(key, i, index) {
			this.currentI = index;
			this.currentD = i;
			// 缓存分类查询激活状态
			localStorage.setItem('currentI', index)
			localStorage.setItem('currentD', i)
			this.appType = key;
			this.onsearch();
		},
		/** 申请类型列表 */
		keyList() {
			this.$get(this.baseURL + this.site.processList + "/" + this.user_id).then(res => {
				if (res.code == 0) {
					this.appTypeList = res.object;
				}
			})
		},

		/** 获取指派给我的任务和我能申领的任务 */
		getData(cache) {
			let that = this;
			that.loading = true;
			let data = {};
			if (cache) {
				data = cache
			} else {
				data = {
					page: that.page,
					size: that.limit,
					startTime: that.dateValue ? that.dateValue[0] : '',
					endTime: that.dateValue ? that.dateValue[1] : '',
					processInstanceId: that.search,
					content: that.content,
					userName: that.userName,
					processDefinitionKey: that.appType,
					title: that.processName,
				}
			}
			// 缓存查询参数
			localStorage.setItem('search_data', JSON.stringify(data))
			that.$get(that.baseURL + that.site.taskCurrent, data).then((res) => {
				if (res.code == 0) {
					res.object.content.map((e) => {
						e.createTime = that.$moment(new Date(e.createTime)).format("YYYY-MM-DD HH:mm:ss");
					});
					res.object.content.forEach((e) => {
						e.processApply.detail = JSON.parse(e.processApply.detail)[0]
					});
					that.tableData = res.object.content;
					that.total = res.object.totalElements
				}
				setTimeout(() => {
					that.loading = false;
				}, 250);
			});
		},
		/** 搜索 */
		onsearch() {
			this.page = 1;
			this.getData();
		},
		/** 翻页 */
		handleCurrentChange(val) {
			this.page = val;
			this.getData();
		},
		handleSizeChange(val) {
			this.limit = val;
			this.getData();
		},
		/** 查看详情 */
		openDetail(row) {
			let approve = { scope: row, type: 'activit' };
			sessionStorage.setItem('approve', JSON.stringify(approve))
			this.$router.push({
				name: "processApprove",
				// params: { scope: row, type: 'activit' },
			});
		},
		/** 获取代理人列表 */
		getUse() {
			let self = this
			self.$get(self.baseURL + self.site.userAllList).then(res => {
				if (res.code == 0) {
					let datas = [];
					if (res.object && res.object.forEach) {
						res.object.forEach((d) => {
							datas.push({
								id: d.id,
								name: d.name,
							});
						});
					}
					self.optionsUse = datas;
					// if (self.show.addAgent) {
					// 	// 特殊情况
					// 	self.tempOptionsUse = [ ...self.optionsUse ];
					// }
				}
			})
		},
		/** 打开添加审批人 */
		ondialogDelegateUser(item) {
			// this.getUse()
			this.taskID = item.id;
			this.tempOptionsUse = [...this.optionsUse];
			this.show.addAgent = true;

			// this.findAgentSelect();
			// console.log(` -> this.$refs ... `, this.$refs);
			// let tpEle = this.$refs['agentSelect'];
			// console.log(` -> tpEle ... `, tpEle);
			// console.log(` -> tpEle.scrollba,r ... ` tpEle.refs['scrollbar']);
			// if (tpEle && tpEle.$el) {
			// 	// this.eleData.panelHeight = tpEle.$el.getBoundingClientRect().height;
			// 	// this.eleData.showMin = 0;
			// 	// let max = this.eleData.showMin + parseInt(this.eleData.panelHeight * 2 / this.eleData.lineHeight) + 1;
			// 	// this.eleData.showMax = max < 30 ? 30 : max;
			// 	// tpEle.$el.addEventListener('scroll', this.panelScroll, true);
			// }
		},
		// findAgentSelect () {
		// 	if (!this.show.addAgent) {
		// 		return;
		// 	}
		// 	console.log(` -> this.$refs ... `, this.$refs);
		// 	let asEle = this.$refs['agentSelect'];
		// 	if (!asEle) {
		// 		const that = this;
		// 		setTimeout(()=>{
		// 			that.findAgentSelect();
		// 		}, 300);
		// 		return;
		// 	}
		// 	console.log(` -> asEle ... `, asEle);
		// 	if (!asEle.$refs['scrollbar']) {
		// 		const that = this;
		// 		setTimeout(()=>{
		// 			that.findAgentSelect();
		// 		}, 80);
		// 		return;
		// 	}
		// 	console.log(` -> asEle.scrollbar ... `, asEle.$refs['scrollbar']);
		// 	let asbEle = asEle.$refs['scrollbar'];
		// 	if (asbEle && asbEle.$el) {
		// 		this.eleData.ele = asbEle;
		// 		// this.eleData.panelHeight = tpEle.$el.getBoundingClientRect().height;
		// 		// this.eleData.showMin = 0;
		// 		// let max = this.eleData.showMin + parseInt(this.eleData.panelHeight * 2 / this.eleData.lineHeight) + 1;
		// 		// this.eleData.showMax = max < 30 ? 30 : max;
		// 		this.eleData.ele.$el.addEventListener('scroll', this.panelScroll, true);
		// 	}
		// }, // findAgentSelect
		// /**
		//  * 框中内容滚动
		//  */
		// panelScroll (e) {
		// 	console.log(` >>> in transfer-panel 34 panelScroll  ... `);
		// 	const ele = e.target;
		// 	// console.log(' getBoundingClientRect .. ', ele.getBoundingClientRect());
		// 	// console.log(' scrollTop .. ', ele.scrollTop);
		// 	this.eleData.panelHeight = ele.getBoundingClientRect().height;
		// 	this.eleData.panelScroll = ele.scrollTop;
		// 	this.eleData.showMin = ele.scrollTop / this.eleData.lineHeight - 1;
		// 	let max = this.eleData.showMin + parseInt(this.eleData.panelHeight * 2 / this.eleData.lineHeight) + 1;
		// 	this.eleData.showMax = max < 10 ? 10 : max;
		// 	let print = {...this.eleData};
		// 	delete print.ele;
		// 	console.log(`panelScroll [${JSON.stringify(print)}] ... `);
		// 	// console.log(`show [${this.eleData.panelScroll}-->${this.eleData.panelHeight}] min : max -- [${this.eleData.showMin}:${this.eleData.showMax}][${this.eleData.showMax - this.eleData.showMin}]`);
		// 	// console.log(' getClientRects .. ', ele.getClientRects());
		// 	// console.log(' getComputedStyle .. ', ele.getComputedStyle());
		// }, // panelScroll
		closeAddAgent() {
			this.show.addAgent = false;
			// const that = this;
			// setTimeout(()=>{
			// 	that.clearTempOptionsUse();
			// }, 50);
			// if (this.eleData.ele && this.eleData.ele.$el) {
			// 	this.eleData.ele.$el.removeEventListener('scroll', this.panelScroll, true);
			// }
		}, // closeAddAgent
		// clearTempOptionsUse() {
		// 	if (this.show.addAgent) {
		// 		// 显示状态，直接跳出
		// 		return;
		// 	}
		// 	if (this.tempOptionsUse && this.tempOptionsUse.length > 600) {
		// 		this.tempOptionsUse.splice(0, 600);
		// 		const that = this;
		// 		setTimeout(()=>{
		// 			that.clearTempOptionsUse();
		// 		}, 100);
		// 	} else {
		// 		this.tempOptionsUse = undefined;
		// 	}
		// }, // clearTempOptionsUse
		/** 提交添加审批人 */
		onDelegateUser() {
			// console.log(` this.userIDs ... `, this.userIDs);
			const that = this;
			if (!this.userIDs.length) {
				this.$message.error('请选择审批人');
				return;
			}
			// return;
			// if (!this.userID) {
			// 	this.$message.error('请选择审批人')
			// 	return
			// }
			this.$post(this.baseURL + '/task/' + this.taskID + '/candidate/add/' + this.userIDs[0], {}).then(res => {
				// this.$post(this.baseURL + '/task/' + this.taskID + '/candidate/add/' + this.userID, {}).then(res => {
				if (res.code == 0) {
					// that.userID = ''
					that.userIDs = [];
					that.$message.success(res.msg)
					// that.show.addAgent = false;
					// that.tempOptionsUse = [];
					that.closeAddAgent();
				} else {
					// that.userID = ''
					that.userIDs = [];
					that.$message.error(res.msg)
				}
			});
		},
		copy() {
			let clipboard = new Clipboard(".tag-read");
			clipboard.on("success", (e) => {
				this.$message.success("复制成功");
				clipboard.destroy();
			});

			clipboard.on("error", (e) => {
				this.$message.warning("该浏览器不支持自动复制");
				clipboard.destroy();
			});
		},
	},
};
</script>
<style lang="scss" scoped>
@import "../Process/process.scss";

.iframe {
  width: 100%;
  height: 900px;
}
</style>
