<template>
	<main>
		<!-- 头部选项 -->
		<div class="filter-container card-search">
			<el-row :gutter="24" style="margin-top: 10px">
				<el-radio-group size="small" style="display: inline-block; margin-left: 12px; width: 700px" v-model="opts.processDefinitionKey" @change="optFind">
					<el-radio-button label="">全部</el-radio-button>
					<el-radio-button label="ywOperationChangeProcess">运维操作变更流程</el-radio-button>
				</el-radio-group>
			</el-row>
			<el-row :gutter="24" style="margin-top: 10px">
				<el-radio-group size="small" style="display: inline-block; margin-left: 12px; width: 700px" v-model="opts.isScore" @change="optFind">
					<el-radio-button label="">全部</el-radio-button>
					<el-radio-button label="0">评分中</el-radio-button>
					<el-radio-button label="1">已评分</el-radio-button>
				</el-radio-group>
			</el-row>
		</div>
		<!-- 数据表 -->
		<el-table v-loading="load.data" :data="datas" stripe border size="medium">
			<el-table-column align="center" prop="executionid" label="编号" width="100">
				<template slot-scope="scope">
					<el-tooltip effect="dark" :content="scope.row.executionid" placement="bottom">
						<el-button class="tag-read" size="small" type="text" >{{scope.row.executionid.slice(-6)}}</el-button>
					</el-tooltip>
				</template>
			</el-table-column>
			<el-table-column align="left" prop="processTitle" label="流程标题" width="">
			</el-table-column>
			<el-table-column align="center" prop="processDefinitionName" label="申请类型" width="150">
			</el-table-column>
			<el-table-column align="center" label="上线环境" width="100">
				<template slot-scope="scope">
					<div class="project-Cycle" v-if="scope.row.processApplyEntity.environment">
						<el-tag v-if="scope.row.processApplyEntity.environment == '压测环境'" size="small" type="info" effect="dark">{{scope.row.processApplyEntity.environment}}</el-tag>
						<el-tag v-else-if="scope.row.processApplyEntity.environment == '生产灰度'" size="small" type="success">{{scope.row.processApplyEntity.environment}}</el-tag>
						<el-tag v-else-if="scope.row.processApplyEntity.environment == '预发灰度'" size="small" type="primary">{{scope.row.processApplyEntity.environment}}</el-tag>
						<el-tag v-else-if="scope.row.processApplyEntity.environment == '生产环境' || scope.row.processApplyEntity.environment == '生产'" size="small" type="success" effect="dark">{{scope.row.processApplyEntity.environment}}</el-tag>
						<el-tag v-else-if="scope.row.processApplyEntity.environment == '预发环境' || scope.row.processApplyEntity.environment == '预发'" size="small" type="primary" effect="dark">{{scope.row.processApplyEntity.environment}}</el-tag>
						<el-tag v-else size="small" type="info">{{scope.row.processApplyEntity.environment}}</el-tag>
					</div>
				</template>
			</el-table-column>
			<el-table-column align="center" label="操作类型" width="100">
			<template slot-scope="scope">
				<el-tag v-if="scope.row.processApplyEntity.operationType" size="small" effect="dark">{{scope.row.processApplyEntity.operationType}}</el-tag>
			</template>
			</el-table-column>
			<el-table-column align="center" label="发布类型" width="100">
				<template slot-scope="scope">
					<div class="project-Cycle" v-if="scope.row.processApplyEntity.releaseType">
						<el-tag v-if="scope.row.processApplyEntity.releaseType.indexOf('常规') > -1" size="small" type="primary" effect="dark">{{scope.row.processApplyEntity.releaseType}}</el-tag>
						<el-tag v-else-if="scope.row.processApplyEntity.releaseType.indexOf('紧急') > -1" size="small" type="danger" effect="dark">{{scope.row.processApplyEntity.releaseType}}</el-tag>
						<el-tag v-else size="small" effect="dark">{{scope.row.releaseType}}</el-tag>
					</div>
				</template>
			</el-table-column>
			<el-table-column align=" center" label="项目" width="100">
				<template slot-scope="scope">
					<div class="project-Cycle" v-for="(item, index) in scope.row.keyWords" :key="index"><!-- change project_Cycle->keyWords 2023-03-04 -->
						<el-tag v-if="item" size="small" type="primary">{{item}}</el-tag>
					</div>
					<!-- <div class="project-Cycle" v-if="scope.row.project_Cycle && scope.row.project_Cycle.length > 0" v-for="(item, index) in scope.row.project_Cycle" :key="index">
						<el-tag v-if="item" size="small" type="primary">{{item}}</el-tag>
					</div> -->
				</template>
			</el-table-column>
			<el-table-column align="center" prop="startTime" label="开始时间" width="170">
			</el-table-column>
			<el-table-column align="center" prop="processApplyEntity.expectDate" label="预计完成时间" width="170">
			</el-table-column>
			<!-- <el-table-column align="center" prop="currentTaskName" label="审批节点" width="150">
			</el-table-column> -->
			<el-table-column align="center" prop="processApplyEntity.userName" label="申请人" width="100">
				<template slot-scope="scope">
					<el-tag size="small" type="info">{{scope.row.processApplyEntity.userName}}</el-tag>
				</template>
			</el-table-column>
			<!-- <el-table-column align="center" prop="processApplyEntity.userName" label="状态" width="100">
				<template slot-scope="scope">
					<div v-if="scope.row.finished">
						<el-tag v-if="scope.row.processApplyEntity.endType == '0'" type="info" size="small" effect="dark">人工结束</el-tag>
						<el-tag v-if="scope.row.processApplyEntity.endType == '1'" type="info" size="small" effect="dark">自动结束</el-tag>
						<el-tag v-if="scope.row.processApplyEntity.endType == '2'" type="info" size="small" effect="dark">强制结束</el-tag>
					</div>
					<el-tag v-else type="primary" size="small" effect="dark">审批中</el-tag>
				</template>
			</el-table-column> -->
			<el-table-column align="center" prop="" label="是否超时" width="150">
				<template slot-scope="scope">
					<div class="project-Cycle">
						<el-tag v-if="!scope.row.overTime" size="small" type="primary" effect="dark">正常</el-tag>
						<el-tag v-else size="small" effect="dark">已超时</el-tag>
					</div>
				</template>
			</el-table-column>
			<el-table-column align="center" prop="processApplyEntity.processScore" label="评分值" width="150">
			</el-table-column>
			<el-table-column align="center" label="评分人" width="100">
				<template slot-scope="scope" v-if="scope.row.processApplyEntity.scoreBy">
					<el-tag size="small" type="info">{{scope.row.processApplyEntity.scoreBy}}</el-tag>
				</template>
			</el-table-column>
			<el-table-column label="操作" align="center" width="125" fixed="right">
				<template slot-scope="scope">
					<div class="myProcess">
						<el-button v-if="!scope.row.processApplyEntity.scoreBy" type="primary" @click="readyScore(scope.row)" size="mini">评分</el-button>
						<el-button v-else type="primary" @click="showScore(scope.row)" size="mini">查看备注</el-button>
					</div>
				</template>
			</el-table-column>
		</el-table>
		<footer class="footer clearfix">
			<div class="pagination">
				<el-pagination background @size-change="changePagerSize" @current-change="changePagerPage"
				:page-sizes="[1, 10, 15, 20, 25]" :page-size="pager.size" :current-page="pager.page" layout="total, sizes, prev, pager, next, jumper"
				:total="pager.total">
				</el-pagination>
			</div>
		</footer>

		<!-- 评分弹窗 -->
		<el-drawer @close="closeDialog('toScore')" title="评分" :visible.sync="dialog.toScore" size="30%">
			<div class="drawer-body">
				<el-form label-position="top" size="small" :model="req.scoreForm">
					<el-form-item label="请选择分值">
						<!-- -->
						<el-input-number v-model="req.scoreForm.processScore" :min="0" :max="10" placeholder="请输入流程编号" class="input-width" clearable>
						</el-input-number>
						（范围0-10）
					</el-form-item>
					<el-form-item label="备注">
						<!-- -->
						<el-input type="textarea" v-model="req.scoreForm.scoreBz" :autosize="{ minRows: 2 }" placeholder="请输入备注" ></el-input>
					</el-form-item>

					<div class="drawer-footer">
						<el-button size="small" type="info" icon="el-icon-close" @click="()=>{this.closeDialog('toScore');}">关 闭</el-button>
						<el-button size="small" type="primary" icon="el-icon-check" @click="()=>{this.toScore();}" :loading="load.toScore"
						>提 交</el-button>
					</div>
				</el-form>
			</div>
		</el-drawer>
		
		<!-- 查看评分弹窗 -->
		<el-drawer @close="closeDialog('showScore')" title="评分备注" :visible.sync="dialog.showScore" size="30%">
			<div class="drawer-body" v-if="scoreInfo">
				<table class="table tr-bg">
					<tbody>
						<tr>
							<td><b>分值：</b></td>
							<td>
								{{scoreInfo.processApplyEntity.processScore}}
							</td>
						</tr>
						<tr>
							<td><b>备注：</b></td>
							<td>
								{{scoreInfo.processApplyEntity.scoreBz}}
							</td>
						</tr>
					</tbody>
				</table>
			</div>
		</el-drawer>
	</main>
</template>

<script>

import { resultAnalysis } from '@/utils/resultReduction';

export default {
	data: function () {
		return {
			opts: {
				processDefinitionKey: '', // 流程
				isScore: '', // 评分
			},
			scoreForm: { // 评分相关请求
				processScore: 0,
				scoreBz: '',
			},
			req:{
				params: {},
				scoreForm: { // 评分相关请求
					id: '',
					processScore: 0,
					scoreBz: '',
				},
			},
			pager: { // 分页信息
				page: 1,
				size: 10,
				total: 0,
			},
			load: { // 加载状态控制
				data: false, // 数据表
				toScore: false, // 评分
			},
			dialog: {
				toScore: false, // 进行评分
				showScore: false, // 评分详情
			},
			scoreInfo: undefined, // 查看评分数据
			datas: [ // 数据列表
			],
		};
	},
	mounted() {
		this.init();
	},
	methods: {
		/**
		 * 初始化
		 * add 2021-10-24
		 */
		init () {
			const params = {
				processDefinitionKey: 'ywOperationChangeProcess', // 因为后端暂时没时间处理的临时方式 2021-11-01
			};
			this.req.params = params;
			this.reqData();
		},
		/**
		 * 进行条件查询
		 * add 2021-10-24
		 */
		optFind() {
			// console.log(` optFind ... `);
			const params = this.getParams();
			if (!params) {
				return;
			}
			this.pager.page = 1;
			this.req.params = params;
			this.reqData();
		}, // optFind
		/**
		 * 得到请求条件
		 * add 2021-10-24
		 */
		getParams() {
			// console.log(` getParams ... `);
			const opts = this.opts;
			// console.log("opts ... ", opts);
			const params = {};
			if (opts.processDefinitionKey) {
				params.processDefinitionKey = opts.processDefinitionKey;
			} else {
				// 这里暂时前端控制，全部就是“ywOperationChangeProcess” 因为后端暂时没时间处理 2021-11-01
				params.processDefinitionKey = 'ywOperationChangeProcess';
			}
			if (opts.isScore) {
				params.isScore = opts.isScore;
			}
			return params;
		}, // getParams
		changePagerSize (size) {
			// console.log(' 1 handleSizeChange ... ', size);
			this.pager.size = size;
			this.reqData();
		}, // changePagerSize
		changePagerPage (page) {
			// console.log(' 2 handleCurrentChange ... ', page);
			this.pager.page = page;
			this.reqData();
		}, // changePagerPage
		/**
		 * 进行数据请求
		 * add 2021-10-24
		 */
		reqData() {
			const url = this.baseURL + this.site.process.score;
			// console.log(` reqData [${url}] ... `, this.req.params);
			const that = this;
			that.load.data = true;
			that.$get(url,{...that.req.params, page: this.pager.page, size: this.pager.size}).then((res) => {
				// console.log('bak  reqData ...', res);
				if (res.object && res.object.content) {
					res.object.content.forEach((e) => {
						e.processApplyEntity.detail = JSON.parse(e.processApplyEntity.detail)[0];
						if (e.processApplyEntity.keyWord) { // add 2023-03-04
							let kws = e.processApplyEntity.keyWord.split('、');
							e.keyWords = kws;
						}
					});
					res.object.content.forEach(item => {
						if (item.processApplyEntity.detail.forEach) {
							item.processApplyEntity.detail.forEach(elem => {
								console.log(elem);
								item = resultAnalysis(elem, item);
							});
						}
					});
					that.datas = res.object.content;
					that.pager.total = res.object.totalElements;
				} else if (res.msg) {
        			that.$message.warning(res.msg);
				} else {
        			that.$message.error(`未知问题，请联系[${this.req.url}]后端...`);
				}
				that.load.data = false;
			}).catch((err) => {
				that.load.data = false;
				that.$message.warning(err);
			});
		}, // reqData
		/**
		 * 准备评分
		 * add 2021-10-24
		 */
		readyScore(info) {
			// console.log(` readyScore ... `, info);
			this.req.scoreForm.id = info.processApplyEntity.id;
			this.dialog['toScore'] = true;
		}, // readyScore
		/**
		 * 关闭评分界面
		 * add 2021-10-24
		 */
		closeDialog(name) {
			this.dialog[name] = false;
		}, // closeDialog
		/**
		 * 进行评分请求
		 * add 2021-10-24
		 */
		toScore() {
			// console.log(` toScore ... `);
			const url = this.baseURL + this.site.process.toScore;
			const params = this.req.scoreForm;
			const that = this;
			// console.log('params ... ', params);
			that.load.toScore = true;
			that.$post(url,{...params}).then((res) => {
				// console.log('bak  toScore ...', res);
				if (res.code === 0) {
					// 评分成功
					that.$message.info('评分成功');
					setTimeout(() => {
						that.closeDialog('toScore');
						that.req.scoreForm.processScore = 0,
						that.req.scoreForm.scoreBz = '';
					}, 1500);
					that.reqData();
					that.load.toScore = false;
				} else {
					that.$message.error(res.msg);
				}
			}).catch((err) => {
				that.load.toScore = false;
				that.$message.warning(err);
			});
		}, // readyScore
		
		showScore(info) {
			// console.log(` showScore ... `, info);
			this.scoreInfo = info;
			this.dialog['showScore'] = true;
		}, // readyScore
	},
};
</script>
<style scoped>
.drawer-body {
	margin: 36px;
}
</style>
