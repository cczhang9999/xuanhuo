const processData = {
	/**
	 * 运维操作变更流程
	 */
	ywOperationChangeProcess: {
		/**
		 * 运维操作变更流程.发布
		 */
		'oa_ywOperationChange_form': {
			nodeTit: '运维操作变更流程',
			options: { // 相关选项集合
				projectOrToolsOptions: [{ // 平台/项目
				// value: 'SKG',del 2021-11-11
				// label: 'SKG'
				// }, { // del 2021-10-31
				// 	value: 'Y0',
				// 	label: 'Y0'
				// }, {
				// 	value: 'Y1',
				// 	label: 'Y1'
				// },{
				// 	value: 'Y2',
				// 	label: 'Y2'
				// },{
				// 	value: 'Y3',
				// 	label: 'Y3'
				// }, {
				// 	value: 'YB',
				// 	label: 'YB'
				// }, {
				// 	value: 'OB',
				// 	label: 'OB'
				// },
				// {
					value: "K站",
					label: "K站",
				},
				{
					value: "S站",
					label: "S站",
				},
				{
					value: "G站",
					label: "G站",
				},
				{
					value: "P站",
					label: "P站",
				},
				{
					value: "HOUTU",
					label: "HOUTU",
				},
				{
					value: "ZF",
					label: "ZF",
				},
				{
					value: "BFW",
					label: "BFW",
				},
				{
					value: "公共",
					label: "公共",
				},
				{ // add 2021-11-06 with haaland
					value: "BIB/DC",
					label: "BIB/DC",
				},
				{
					value: "其他",
					label: "其他",
				},],
				environmentOptions: [{ // 上线环境
					value: '预发环境',
					label: '预发环境',
				}, {
					value: '生产环境',
					label: '生产环境',
				}],
				releaseTypeOptions: [{ // 发布类型
					value: '紧急',
					label: '紧急',
				}, {
					value: '常规',
					label: '常规',
				}],
				operationTypeOptions: [{ // 操作类型
					value: '安全组防火墙',
					label: '安全组防火墙',
				}, {
					value: '扩缩服务节点',
					label: '扩缩服务节点',
				}, {
					value: '配置文件修改',
					label: '配置文件修改',

				}, {
					value: '服务节点迁移',
					label: '服务节点迁移',
				}, {
					value: '对接三方操作',
					label: '对接三方操作',
				}, {
					value: '其他',
					label: '其他',
				}],
			},
			formLayout: { // 数据表单所相关数据
				rstl: '', // tr样式
			}, // formInfo.formLayout
			showData: [ // 显示用数据集合 2021-10-18
				// 1
				[{
					id: "title",
					name: "流程标题",
					type: "text", // 显示类型：textarea，大文本
					required: true, // 是否必须
					val: "", // 显示用初始值
				},],
				// 2
				[{ 
					id: "category",
					name: "平台/项目",
					type: "select", // 显示类型
					required: true, // 是否必须
					// optionName: 'projectOrToolsOptions', // 选项列表
					options: [],
					val: "", // 显示用初始值
					estl: 'width: 90%;',
					isKeyWord: true, // 是否关键字
					reqData (modelId, that) {
						this.baseURL = that.baseURL;
						this.site = that.site;
						that.$getConfCode('ywOperationChangeProcess', this, 'options');
					}, // reqData
				},{ 
					id: "environment",
					name: "上线环境",
					type: "select", // 显示类型
					required: true, // 是否必须
					optionName: 'environmentOptions', // 选项列表
					val: "", // 显示用初始值
				},],
				// 3
				[{
					id: "releaseType",
					name: "发布类型",
					type: "select", // 显示类型
					required: true, // 是否必须
					optionName: 'releaseTypeOptions', // 选项列表
					val: "", // 显示用初始值
				},{ 
					id: "operationType",
					name: "操作类型",
					type: "select", // 显示类型
					required: true, // 是否必须
					optionName: 'operationTypeOptions', // 选项列表
					val: "", // 显示用初始值
				},],
				// 4 
				[{
					id: 'expectDate',
					name: '预计完成时间',
					type: 'datetime', // 显示类型
					val: '', // 显示用初始值
					required: true, // 是否必须
					expireTime: {
						disabledDate(date) {
							return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
						}
					}
				},],
				// 5
				[{ 
					id: "needApprove",
					name: "是否需要运维审批组审批",
					type: "optradio", // 显示类型
					options: [{ // 是选项
							value: true,
							label: '需要',
						}, { //
							value: false,
							label: '不需要',
					}], // 选项列表
					change(val, that) {
						console.log('in needApprove change ... ', val, typeof(val), that);
						// 这里暂时只想到固定坐标方式
						const ele = that.formInfo.showData[5][0];
						if (val === true) {
							// 需要原因
							ele.required = true;
							ele.condNoShow = false;
						} else {
							ele.required = false;
							ele.condNoShow = true;
						}
					},
					val: false, // 显示用初始值
				},],
				// 6
				[{
					condNoShow: true, // 是否条件不显示
					id: "reason",
					name: "原因说明",
					type: "textarea", // 显示类型：textarea，大文本
					maxlen: 1000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					minRows: 0, // 针对textarea默认高度
				},],
				// 7
				[{
					id: "operateDetail",
					name: "具体操作说明",
					type: "fulltext", // 显示类型：fulltext，富文本
					vstl: 'height: 600px;',
					maxlen: 1000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 0, // 针对textarea默认高度
					ftHeight: 600,
					createFullText(dInfo, formInfo) {
						const cfid = 'fulltext_' + dInfo.id;
						setTimeout(() => {
							formInfo.vueThis.createFulltext(cfid, dInfo, formInfo);
						}, 1);
						return false;
					},
					inner: '<h3>主要操作步骤代码执行</h3><p>1.</p><p>2.</p><p>3.</p><h3>回滚操作步骤说明</h3><p>上线版本</p><p>回滚版本</p><p>步骤说明</p><p>1.</p><p>2.</p><p>3.</p><h3>风险评估</h3><p>操作影响范围</p><h3>相关文档和链接</h3></p><h3>其他说明</h3>',
				},],
			], // formInfo.showData
			hasUpFile: 1, // 0，不需要；1，需要但非必须；2，需要且必须
			pageThis: undefined, // vue，当前页面this对象
		}, // 运维操作变更流程.发布 
		/**
		 * 运维操作变更流程.2.运维审批组审批
		 */
		'yw_operation_approve_form' :{
			nodeTit: '运维审批组审批',
			formLayout: { // 数据表单所相关数据
				rstl: '', // tr样式
			}, // formInfo.formLayout
			showData: [[{ // 显示用数据集合 2021-10-18
				id: 'isApprove',
				name: '是否同意',
				type: 'switch', // 显示类型：switch，是否
				val: false, // 显示用初始值
				required: true, // 是否必须
			},],
			[{
				id: "suggestion",
				name: "处理意见",
				type: "textarea", // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				val: "", // 显示用初始值
				holder: "", // 空内容显示
				required: true, // 是否必须
				minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
			readyRelease(that, releaseFun) { // 预提交 2021-10-29
				if (!that.formData.isApprove) {
					if (!that.formData.suggestion) {
						// 因为是特定情况，就先写死了
						that.$message.warning('请先输入处理意见 ... ');
						return;
					}
					that.$confirm('当前审批节点，您选择不同意，即审批不通过。', '请再次确认：', {
						confirmButtonText: '不同意',
						cancelButtonText: '再看看',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun(true);
					})
				} else {
					releaseFun();
				}
			}, // formInfo.readyRelease
		},
		/**
		 * 运维操作变更流程.3.运维审批组审批
		 */
		'yw_operation_feedback_form': {
			nodeTit: '处理人完成反馈',
			formLayout: { // 数据表单所相关数据
				rstl: '', // tr样式
			}, // formInfo.formLayout
			showData: [ // 显示用数据集合 2021-10-18
				[{ // add 2023-09-21
					id: 'doubleCheck',
					name: '复核人',
					type: 'text',
					val: '',
				},],
				[{
					id: "feedBack",
					name: "完成反馈",
					type: "fulltext", // 显示类型：fulltext，富文本
					vstl: 'height: 600px;',
					maxlen: 1000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 0, // 针对textarea默认高度
					ftHeight: 600,
					createFullText(dInfo, formInfo) {
						const cfid = 'fulltext_' + dInfo.id;
						setTimeout(() => {
							formInfo.vueThis.createFulltext(cfid, dInfo, formInfo);
						}, 1);
						return false;
					},
					inner: '<h3>完成反馈</h3><p>1.完成截图或文字说明</p><p>2.其他说明</p><p>3.</p>',
				},],
			], // formInfo.showData
			readyRelease(that, releaseFun) { // 预提交 2021-10-29
				releaseFun();
			}, // formInfo.readyRelease
		}, // 运维操作变更流程..3运维审批组审批
	},
	/**
	 * 项目需求评审对接流程
	 * 2021-11-16
	 */
	projectRequirementReview: {
		/**
		 * 主流程
		 * 项目需求评审对接流程 -1
		 * 2021-11-16
		 */
		projectRequirementReviewStartForm:{
			nodeTit: '项目需求评审对接流程',
			options: { // 相关选项集合
				projectOrToolsOptions: [{ // 平台/项目
					value: 'K站',
					label: 'K站',
				},
				{
					value: 'S站',
					label: 'S站',
				},
				{
					value: 'G站',
					label: 'G站',
				},
				{
					value: 'HOUTU',
					label: 'HOUTU',
				},
				{
					value: 'ZF',
					label: 'ZF',
				},
				{
					value: 'BFW',
					label: 'BFW',
				},
				{
					value: '公共',
					label: '公共',
				},
				{
					value: 'BIB/DC',
					label: 'BIB/DC',
				},
				{
					value: '其他',
					label: '其他',
				},], // options.projectOrToolsOptions
			}, // options
			showData: [ // 显示用数据集合
				// 1
				[{
					id: 'title',
					name: '流程标题',
					type: 'text', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
				},],
				// 2
				[{ 
					id: 'project',
					name: '项目', // 2024-05-23 with haaland
					type: 'select', // 显示类型
					required: true, // 是否必须
					// multiple: 99, // 是否可以多选 del 2024-05-23 haaland
					// optionName: 'projectOrToolsOptions', // 选项列表
					options: [],
					val: "", // 显示用初始值
					estl: 'width: 90%;',
					isKeyWord: true, // 是否关键字
					reqData (modelId, that) {
						this.baseURL = that.baseURL;
						this.site = that.site;
						that.$getConfCode('projectRequirementReview', this, 'options');
					}, // reqData
				},],
				,[{
					id: 'expectedReviewTime', // 等待定名
					name: '期望评审通过时间',
					type: 'datetime', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					expireTime: {
						disabledDate(date) {
							return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
						}
					}
				},],
				,[{
					id: 'expectedReleaseTime',
					name: '期望需求上线时间',
					type: 'datetime', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					expireTime: {
						disabledDate(date) {
							return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
						}
					}
				},],
				[{
					id: 'developers',
					name: '研发对接人名单',
					type: 'text', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					holder: '可以填写多个，用“,”分割', //
				},],
				[{
					id: 'describe',
					name: '需求背景描述',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 1000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '', // 空内容显示
					minRows: 1, // 针对textarea默认高度
				},],

				// 之后完善内部表格部分 表开始
				[{
					id: 'deploymentDetails', //
					name: '部署细节', //
					type: 'subFormStart', // 子表单
				}],

				[{ // 是否需要域名
					id: 'needDomain',
					name: '需要域名',
					type: 'select', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					options: [{
							value: '是',
							label: '是',
						}, {
							value: '否',
							label: '否',
					}],
					// change(val, that) {
					// 	if (val === '是') {
					// 		that.formDict['multipleDomainPort'].disabled = false;
					// 		that.formDict['multipleDomainPort'].required = true;
					// 	} else {
					// 		that.formDict['multipleDomainPort'].disabled = true;
					// 		that.formDict['multipleDomainPort'].required = false;
					// 	}
					// },
				},{
					id: 'multipleDomainPort',
					name: '支持多域名多端口',
					type: 'select', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					options: [{ // 是选项
							value: '是',
							label: '是',
						}, { //
							value: '否',
							label: '否',
					}], // 选项列表
					// disabled: true,
				},],
				[{
					id: 'tcpTpe',
					name: 'TCP服务类型',
					type: 'select', // 显示类型
					required: true, // 是否必须
					multiple: 2,
					options: [{
							value: 'TCP长链接',
							label: 'TCP长链接',
						}, {
							value: 'HTTP短链接',
							label: 'HTTP短链接',
					}],
				},{
					id: 'appAccessType',
					name: '应用访问终端',
					type: 'select', // 显示类型
					required: true, // 是否必须
					multiple: 3,
					options: [{
							value: 'app',
							label: 'app',
						}, {
							value: '浏览器',
							label: '浏览器',
						}, {
							value: '服务器调用',
							label: '服务器调用',
					}], // 选项列表
				},],
				[{
					id: 'businessModular', // 业务
					name: '业务功能模块',
					type: 'textarea', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					holder: '例如：红包雨',
					minRows: 1, // 针对textarea默认高度
				},],
				[{
					id: 'functionModular', // 技术
					name: '关联功能模块',
					type: 'select', // 显示类型
					required: true, // 是否必须
					multiple: 2,
					options: [{
							value: 'APP调用',
							label: 'APP调用',
						}, {
							value: '无后端应用调用',
							label: '无后端应用调用',
					}],
				},],
				[{
					id: 'estimatedFlow',
					name: '预估上线PV',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: 'PV5亿以上',
							label: 'PV5亿以上',
						}, {
							value: 'PV1亿~5亿',
							label: 'PV1亿~5亿',
						}, {
							value: 'PV5000万~1亿',
							label: 'PV5000万~1亿',
						}, {
							value: 'PV1000万~5000万',
							label: 'PV1000万~5000万',
						}, {
							value: 'PV1000万以下',
							label: 'PV1000万以下',
					}],
				},{
					id: 'estimatedQPS',
					name: '预估上线QPS',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '50000以上',
							label: '50000以上',
						}, {
							value: '10000~50000',
							label: '10000~50000',
						}, {
							value: '5000~10000',
							label: '5000~10000',
						}, {
							value: '1000~5000',
							label: '1000~5000',
						}, {
							value: '1000以下',
							label: '1000以下',
					}], // 选项列表
				},],
				[{
					id: 'deployComputerRoom',
					name: '部署机房',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '云主机外网',
							label: '云主机外网',
						}, {
							value: '核心机房',
							label: '核心机房',
					}],
				},{
					id: 'multipleComputerRoom',
					name: '多云多机房部署',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '支持',
							label: '支持',
						}, {
							value: '不支持',
							label: '不支持',
						}, {
							value: '不确定',
							label: '不确定',
					}], // 选项列表
				},],
				[{
					id: 'osVer',
					name: 'OS版本要求',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '与当前一致',
							label: '与当前一致',
						}, {
							value: '其他要求',
							label: '其他要求',
					}],
					change(val, that) {
						if (val === '其他要求') {
							that.formDict['osVerReason'].disabled = false;
							that.formDict['osVerReason'].required = true;
						} else {
							that.formDict['osVerReason'].disabled = true;
							that.formDict['osVerReason'].required = false;
						}
					},
				},{
					id: 'osVerReason',
					name: 'OS版本要求原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“其他要求”时填写',
					disabled: true,
				},],
				[{
					id: 'kernelVer',
					name: '内核版本要求',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '与当前一致',
							label: '与当前一致',
						}, {
							value: '其他要求',
							label: '其他要求',
					}],
					change(val, that) {
						if (val === '其他要求') {
							that.formDict['kernelVerReason'].disabled = false;
							that.formDict['kernelVerReason'].required = true;
						} else {
							that.formDict['kernelVerReason'].disabled = true;
							that.formDict['kernelVerReason'].required = false;
						}
					},
				},{
					id: 'kernelVerReason',
					name: '内核版本要求原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择其他要求时填写',
					disabled: true,
				},],
				[{
					id: 'clientAppName',
					name: '前端应用名称',
					type: 'text', // 显示类型
					val: '',
					holder: '非必填，默认无',
				},{
					id: 'serviceAppName',
					name: '后端应用名称',
					type: 'text', // 显示类型
					val: '',
					holder: '非必填，默认无',
				},],
				[{
					id: 'appStatus',
					name: '应用状态类型',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '无状态',
							label: '无状态',
						}, {
							value: '有状态',
							label: '有状态',
					}],
					change(val, that) {
						if (val === '有状态') {
							that.formDict['appStatefulReason'].disabled = false;
							that.formDict['appStatefulReason'].required = true;
						} else {
							that.formDict['appStatefulReason'].disabled = true;
							that.formDict['appStatefulReason'].required = false;
						}
					},
				},{
					id: 'appStatefulReason',
					name: '有状态原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“有状态”时填写',
					disabled: true,
				},],
				[{
					id: 'clusterDeployment',
					name: '支持集群部署',
					type: 'select', // 显示类型
					val: '', // 显示用初始值
					required: true, // 是否必须
					options: [{
							value: '集群',
							label: '集群',
						}, {
							value: '否',
							label: '否',
					}],
					// change(val, that) {
					// 	if (val === '集群') {
					// 		that.formDict['serversNumber'].disabled = false;
					// 		that.formDict['serversNumber'].required = true;
					// 	} else {
					// 		that.formDict['serversNumber'].disabled = true;
					// 		that.formDict['serversNumber'].required = false;
					// 	}
					// },
				},{
					id: 'serversNumber',
					name: '服务器需求数量',
					type: 'number', // 显示类型
					val: '',
					required: true, // 是否必须
					min: 1,
					max: 100,
					holder: '输入数量',
					// disabled: true,
				},],
				[{
					id: 'faultTolerance',
					name: '是否支持容错',
					type: 'select', // 显示类型
					val: '', // 显示用初始值
					required: true, // 是否必须
					options: [{
							value: '支持',
							label: '支持',
						}, {
							value: '否',
							label: '否',
					}],
					change(val, that) {
						if (val === '否') {
							that.formDict['noFaultToleranceReason'].disabled = false;
							that.formDict['noFaultToleranceReason'].required = true;
						} else {
							that.formDict['noFaultToleranceReason'].disabled = true;
							that.formDict['noFaultToleranceReason'].required = false;
						}
					},
				},{
					id: 'noFaultToleranceReason',
					name: '不支持容错原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“否”时填写',
					disabled: true,
				},],
				[{
					id: 'newConfRequi',
					name: '是否有新增配置需求',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '是',
							label: '是',
						}, {
							value: '否',
							label: '否',
					}],
					change(val, that) {
						console.log('in kernelVer change ... ', val, this);
						if (val === '是') {
							that.formDict['confRequiCont'].disabled = false;
							that.formDict['confRequiCont'].required = true;
						} else {
							that.formDict['confRequiCont'].disabled = true;
							that.formDict['confRequiCont'].required = false;
						}
					},
				},{
					id: 'confRequiCont',
					name: '配置需求',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“是”时显示并可填',
					disabled: true,
				},],
				[{
					id: 'differentLive',
					name: '是否适配异地多活',
					type: 'switch', // 显示类型：textarea，大文本
					val: false, // 显示用初始值
					required: true, // 是否必须
				}],
				[{
					id: 'releaseSteps',
					name: '版本发布操作步骤',
					type: 'textarea', // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '有则把步骤详细列出，没有则可不填，非必填项。', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'confModifySteps',
					name: '配置修改操作步骤',
					type: 'textarea', // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '有则把步骤详细列出，没有则可不填，非必填项。', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'monitoringIndicators',
					name: '监控指标',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '官方推荐监控指标', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'faultHandlingCont',
					name: '故障处理要点',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '参考官方文档', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'logicAccessLink',
					name: '业务逻辑访问链路',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r用户APP端/WEB端访问MQTT服务，后端应用推送消息到MQTT服务', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'deploymentNote',
					name: '部署注意事项',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r1.特别注意GCP/AWS/AZURE多云集群节点数据互通配置.\r2.注意机房应用网段需要访问MQTT服务SLB集群端口\r1883 MQTT 协议端口\r8883 MQTT/SSL 端口\r8083 MQTT/WebSocket 端口\r8084 MQTT/WebSocket/SSL 端口\r3.后端应用调用通过TCP端口访问，应用不需要使用HTTP代理，通过端口加白\r4.CDN域名需要开启WEBSOCKET长链接支持，优先使用国内CDN，同时支持多家CDN。', // 空内容显示
					minRows: 8, // 针对textarea默认高度
				},],
				[{
					id: 'businessScenario',
					name: '业务使用场景',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r业务类似红包雨/聊天室/赛事直播等业务', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'businessTarget',
					name: '业务使用对象',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r终端用户/后台接口双向访问', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'moreInfo',
					name: '其他补充说明',
					type: 'textarea', // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '非必填', // 空内容显示
					minRows: 2, // 针对textarea默认高度
				},],
				// 之后完善内部表格部分 表结束
				[{
					id: 'deploymentDetails', //
					name: '部署细节', //
					type: 'subFormEnd', // 子表单
				}],
			], // formInfo.showData
			hasUpFile: 1, // 0，不需要；1，需要但非必须；2，需要且必须
			pageThis: undefined, // vue，当前页面this对象
		}, // projectRequirementReviewStartForm 项目需求评审对接流程 -1
		/**
		 * 研发审批组审批 -2
		 * 2021-11-16
		 */
		devReviewGroupReviewForm: {
			nodeTit: '研发审批组审批',
			showData: [[{ // 显示用数据集合 2021-10-18
					id: 'approve', // 后端给定
					name: '是否同意',
					type: 'switch', // 显示类型：switch，是否
					val: false, // 显示用初始值
					required: true, // 是否必须
				},],
				// 需要文件上传相关
				[{
					id: 'devFiles',
					name: '上传附件',
					type: 'upload',
					action: '/file/multiUpload', // 上传请求地址
					autoUpload: true,
					limit: 3, // 上传文件数量限制
					multiple: true,
					showFileList: true,
					// drag: true, // 是否可拖拽
					icon: 'el-icon-upload2', // 图标，默认“uploadIcon”
					txt: '加入文件', // 显示文字内容
					reqUpload(file, that) { // 进行上传作业请求
						// 
						console.log('req devFiles ...', file);
						let _this = this;
						_this.loading = true;
						setTimeout(()=>{
							_this.loading = false;
						}, 10000);
						_this.txt = '上传中...';
						_this.icon = 'el-icon-loading';
						let fData = new FormData();
						fData.append('file', file);
						let config = {
							headers: {
							  'Content-Type': 'multipart/form-data'
							}
						};
						let url = that.baseURL + _this.action;
						that.$postUpload(url, fData, config).then((res) => {
							// 
							console.log('reqUpload bak ... ', res);
							let files = that.formData[_this.id];
							let rFiles = [];
							if (res.object && res.object.length) {
								for (let ind in res.object) {
									let fi = res.object[ind];
									if (fi.filePath) {
										files.push({
											// name: fi.fileName,
											// value: fi.fileName,
											// link: fi.filePath,
											// name: fi.fileName,
											name: fi.fileName,
											url: fi.filePath,
										});
										// rFiles.push(fi.fileName);
									} else if (fi.result) {
										that.$message.warning(fi.result);
										if (fi.fileName) {
											rFiles.push(fi.fileName);
										}
										continue;
									} else if (fi.fileName) {
										that.$message.warning(fi.fileName + '上传失败...');
										rFiles.push(fi.fileName);
										continue;
									}
								}
							}
							if (rFiles.length) {
								for (let ind in rFiles) {
									// 逐个移除
									_this.remUpload({value: rFiles[ind]}, that);
								}
							}
							_this.txt = '加入文件';
							_this.icon = 'el-icon-upload2';
							_this.loading = false;
						});

					}, // reqUpload 
					// bakUpload(res) { // 上传结果返回，必须存在方法
					// //   this.fileData.append('file', file.file);
					// 	console.log('bak devFiles ...', res);
					// 	this.loading = false;
					// }, // bakUpload 
					// remUpload(res) {
					// 	console.log('bak devFiles ...', res);
					// }, // remUpload 
				}],
				[{
					id: "suggestion",
					name: "审批备注",
					type: "textarea", // 显示类型：textarea，大文本
					maxlen: 1000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
			readyRelease(that, releaseFun) { // 预提交 2021-11-16
				if (!that.formData.approve) {
					if (!that.formData.suggestion) {
						// 因为是特定情况，就先写死了
						that.$message.warning('请先输入审批备注 ... ');
						return;
					}
					that.$confirm('当前审批节点，您选择不同意，即审批不通过。', '请再次确认：', {
						confirmButtonText: '不同意',
						cancelButtonText: '再看看',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun(true);
					})
				} else {
					releaseFun();
				}
			}, // readyRelease
			pageThis: undefined, // vue，当前页面this对象
		}, // devReviewGroupReviewForm 项目需求评审对接流程 -2
		/**
		 * 运维主管指定一审人员 -4
		 * add 2021-11-17
		 */
		specifyFirstReviewForm:{
			nodeTit: '运维主管指定一审人员',
			showData: [[{
					id: 'firstReviewerId',
					name: '指定一审人员',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [],
					reqData (modelId, that) {
						let options = this.options;
						if (options.length > 0) {
							options.length = 0;
						}
						that.$get(
							that.baseURL + '/group/getOperationReviewGroup/' + modelId + '/1'
						).then((res) => {
							// console.log('firstReviewerId bak ', res);
							if (res.data && typeof(res.data) === 'object') {
								for (let key in res.data) {
									options.push({
										value: key,
										label: res.data[key],
									});
								}
							}
						});
					}, // reqData
					val: '', // 显示用初始值
				},],
				[{
					id: "remarks",
					name: "备注",
					type: "textarea", // 显示类型：textarea，大文本
					maxlen: 1000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 0, // 针对textarea默认高度
			},]], // showData
			readyRelease(that, releaseFun) { // 预提交 2021-11-16
				if (that.formData.firstReviewerId) {
					that.$confirm('确认指定该人员吗？一旦确定无法修改', '请再次确认：', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun();
					})
				} else {
					releaseFun();
				}
			}, // readyRelease

		}, // specifyFirstReviewForm 运维主管指定一审人员 -4
		/**
		 * 运维一审意见 -5
		 * add 2021-11-17
		 */
		firstReviewSuggestionForm: {
			nodeTit: '运维一审意见',
			showData: [[{ // 显示用数据集合 2021-10-18
					id: 'approve', // 后端给定
					name: '是否同意',
					type: 'switch', // 显示类型：switch，是否
					val: false, // 显示用初始值
					required: true, // 是否必须
				},{ // 按钮 2021-11-19
					type: 'button',
					txt: '运维修改部署细节',
					tpName: 'primary',
					szName: 'small',
					icon: '',
					disabled: false,
					stl: 'float:right', // 基础样式
					isShow: false, // 针对当前功能自定义属性，非通用 2021-11-19
					clickFunc(that) {
						// 一般事件点击
						console.log('in clickFunc ...', that);
						if (this.isShow) {
							// 已经显示，不再处理
							return;
						}
						let subFormInfo = processData.projectRequirementReview.firstReviewSuggestionForm;

						let formData = that.formData;
						let depDet = that.allDetail.deploymentDetails;
						// debugger
						if (depDet && depDet.value) {
							for (let ddInd in depDet.value) {
								let ddInfo = depDet.value[ddInd];
								if (ddInfo.value !== undefined && ddInfo.value !== '') {
									// formData[ddInfo.id] = ddInfo.value;
									that.$set(formData, ddInfo.id, ddInfo.value);
								}
							}
						}
						// let showData = that.formInfo.showData;
						// console.log(' old subDetail ...', subFormInfo.subDetail);
						that.formInfo.showData = Array.concat(that.formInfo.showData, subFormInfo.subDetail);
						that.initShowData();
						this.isShow = true;
						// debugger
						// console.log(' new showData ...', that.formInfo.showData);
						console.log(' new formData ...', that.formData);

					},
				},],

				[{
					id: 'newConfRational ',
					name: '新增配置需求是否合理',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '合理',
							label: '合理',
						}, {
							value: '不合理',
							label: '不合理',
						}, {
							value: '无新增配置需求',
							label: '无新增配置需求',
					}],
				},],
				[{
					id: "OMArchitectureAccessLink",
					name: "运维架构访问链路",
					type: "textarea", // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: "ftSuggestion",
					name: "审批意见",
					type: "fulltext", // 显示类型：fulltext，富文本
					vstl: 'height: 600px;',
					maxlen: 10000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 0, // 针对textarea默认高度
					ftHeight: 600,
					createFullText(dInfo, formInfo) {
						const cfid = 'fulltext_' + dInfo.id;
						setTimeout(() => {
							formInfo.vueThis.createFulltext(cfid, dInfo, formInfo);
						}, 1);
						return false;
					},
					inner: '<p>一、简述评审意见，是否服务运维规范是否有风险点等等</p><p>二、评审标准</p><table border="0" width="100%" cellpadding="0" cellspacing="0"><tbody><tr><th><p>运维评审维度</p></th><th><p>评审标准</p></th><th><p>评审结果</p></th><th>备注</th></tr><tr><td><p>业务稳定性考虑</p></td><td><p>上线运行是否足够稳定，是否会出现潜在生产事故</p></td><td></td><td></td></tr><tr><td><p>业务安全性考虑</p></td><td><p>上线运行是否符合运维安全规范</p></td><td></td><td></td></tr><tr><td><p>运维成本考虑</p></td><td><p>上线运行是否符合运维安全规范</p></td><td></td><td></td></tr><tr><td><p>运维效率考虑</p></td><td><p>上线运行后日常运维工作是否繁琐，</p><p>是否有太多人工介入操作</p></td><td></td><td></td></tr></tbody></table><p>三、其他说明</p>',
			},],],

			subDetail: [ // 细节重显
				// 之后完善内部表格部分 表开始
				[{
					id: 'deploymentDetails', //
					name: '部署细节', //
					type: 'subFormStart', // 子表单
				}],

				[{ // 是否需要域名
					id: 'needDomain',
					name: '需要域名',
					type: 'select', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					options: [{
							value: '是',
							label: '是',
						}, {
							value: '否',
							label: '否',
					}],
					// change(val, that) {
					// 	if (val === '是') {
					// 		that.formDict['multipleDomainPort'].disabled = false;
					// 		that.formDict['multipleDomainPort'].required = true;
					// 	} else {
					// 		that.formDict['multipleDomainPort'].disabled = true;
					// 		that.formDict['multipleDomainPort'].required = false;
					// 	}
					// },
				},{
					id: 'multipleDomainPort',
					name: '支持多域名多端口',
					type: 'optradio', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					options: [{ // 是选项
							value: true,
							label: '是',
						}, { //
							value: false,
							label: '否',
					}], // 选项列表
					// disabled: true,
				},],
				[{
					id: 'tcpTpe',
					name: 'TCP服务类型',
					type: 'select', // 显示类型
					required: true, // 是否必须
					multiple: 2,
					options: [{
							value: 'TCP长链接',
							label: 'TCP长链接',
						}, {
							value: 'HTTP短链接',
							label: 'HTTP短链接',
					}],
				},{
					id: 'appAccessType',
					name: '应用访问终端',
					type: 'select', // 显示类型
					required: true, // 是否必须
					multiple: 3,
					options: [{
							value: 'app',
							label: 'app',
						}, {
							value: '浏览器',
							label: '浏览器',
						}, {
							value: '服务器调用',
							label: '服务器调用',
					}], // 选项列表
				},],
				[{
					id: 'businessModular', // 业务
					name: '业务功能模块',
					type: 'textarea', // 显示类型
					required: true, // 是否必须
					val: '', // 显示用初始值
					holder: '例如：红包雨',
					minRows: 1, // 针对textarea默认高度
				},],
				[{
					id: 'functionModular', // 技术
					name: '关联功能模块',
					type: 'select', // 显示类型
					required: true, // 是否必须
					multiple: 2,
					options: [{
							value: 'APP调用',
							label: 'APP调用',
						}, {
							value: '无后端应用调用',
							label: '无后端应用调用',
					}],
				},],
				[{
					id: 'estimatedFlow',
					name: '预估上线PV',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: 'PV5亿以上',
							label: 'PV5亿以上',
						}, {
							value: 'PV1亿~5亿',
							label: 'PV1亿~5亿',
						}, {
							value: 'PV5000万~1亿',
							label: 'PV5000万~1亿',
						}, {
							value: 'PV1000万~5000万',
							label: 'PV1000万~5000万',
						}, {
							value: 'PV1000万以下',
							label: 'PV1000万以下',
					}],
				},{
					id: 'estimatedQPS',
					name: '预估上线QPS',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '50000以上',
							label: '50000以上',
						}, {
							value: '10000~50000',
							label: '10000~50000',
						}, {
							value: '5000~10000',
							label: '5000~10000',
						}, {
							value: '1000~5000',
							label: '1000~5000',
						}, {
							value: '1000以下',
							label: '1000以下',
					}], // 选项列表
				},],
				[{
					id: 'deployComputerRoom',
					name: '部署机房',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '云主机外网',
							label: '云主机外网',
						}, {
							value: '核心机房',
							label: '核心机房',
					}],
				},{
					id: 'multipleComputerRoom',
					name: '多云多机房部署',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '支持',
							label: '支持',
						}, {
							value: '不支持',
							label: '不支持',
						}, {
							value: '不确定',
							label: '不确定',
					}], // 选项列表
				},],
				[{
					id: 'osVer',
					name: 'OS版本要求',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '与当前一致',
							label: '与当前一致',
						}, {
							value: '其他要求',
							label: '其他要求',
					}],
					change(val, that) {
						if (val === '其他要求') {
							that.formDict['osVerReason'].disabled = false;
							that.formDict['osVerReason'].required = true;
						} else {
							that.formDict['osVerReason'].disabled = true;
							that.formDict['osVerReason'].required = false;
						}
					},
				},{
					id: 'osVerReason',
					name: 'OS版本要求原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“其他要求”时填写',
					// disabled: true,
				},],
				[{
					id: 'kernelVer',
					name: '内核版本要求',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '与当前一致',
							label: '与当前一致',
						}, {
							value: '其他要求',
							label: '其他要求',
					}],
					change(val, that) {
						if (val === '其他要求') {
							that.formDict['kernelVerReason'].disabled = false;
							that.formDict['kernelVerReason'].required = true;
						} else {
							that.formDict['kernelVerReason'].disabled = true;
							that.formDict['kernelVerReason'].required = false;
						}
					},
				},{
					id: 'kernelVerReason',
					name: '内核版本要求原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择其他要求时填写',
					// disabled: true,
				},],
				[{
					id: 'clientAppName',
					name: '前端应用名称',
					type: 'text', // 显示类型
					val: '',
					holder: '非必填，默认无',
				},{
					id: 'serviceAppName',
					name: '后端应用名称',
					type: 'text', // 显示类型
					val: '',
					holder: '非必填，默认无',
				},],
				[{
					id: 'appStatus',
					name: '应用状态类型',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '无状态',
							label: '无状态',
						}, {
							value: '有状态',
							label: '有状态',
					}],
					change(val, that) {
						if (val === '有状态') {
							that.formDict['appStatefulReason'].disabled = false;
							that.formDict['appStatefulReason'].required = true;
						} else {
							that.formDict['appStatefulReason'].disabled = true;
							that.formDict['appStatefulReason'].required = false;
						}
					},
				},{
					id: 'appStatefulReason',
					name: '有状态原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“有状态”时填写',
					// disabled: true,
				},],
				[{
					id: 'clusterDeployment',
					name: '支持集群部署',
					type: 'select', // 显示类型
					val: '', // 显示用初始值
					required: true, // 是否必须
					options: [{
							value: '集群',
							label: '集群',
						}, {
							value: '否',
							label: '否',
					}],
					// change(val, that) {
					// 	if (val === '集群') {
					// 		that.formDict['serversNumber'].disabled = false;
					// 		that.formDict['serversNumber'].required = true;
					// 	} else {
					// 		that.formDict['serversNumber'].disabled = true;
					// 		that.formDict['serversNumber'].required = false;
					// 	}
					// },
				},{
					id: 'serversNumber',
					name: '服务器需求数量',
					type: 'number', // 显示类型
					val: '',
					required: true, // 是否必须
					min: 1,
					max: 1000,
					holder: '输入数量',
					// disabled: true,
				},],
				[{
					id: 'faultTolerance',
					name: '是否支持容错',
					type: 'select', // 显示类型
					val: '', // 显示用初始值
					required: true, // 是否必须
					options: [{
							value: '支持',
							label: '支持',
						}, {
							value: '否',
							label: '否',
					}],
					change(val, that) {
						if (val === '否') {
							that.formDict['noFaultToleranceReason'].disabled = false;
							that.formDict['noFaultToleranceReason'].required = true;
						} else {
							that.formDict['noFaultToleranceReason'].disabled = true;
							that.formDict['noFaultToleranceReason'].required = false;
						}
					},
				},{
					id: 'noFaultToleranceReason',
					name: '不支持容错原因',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“否”时填写',
					// disabled: true,
				},],
				[{
					id: 'newConfRequi',
					name: '是否有新增配置需求',
					type: 'select', // 显示类型
					required: true, // 是否必须
					options: [{
							value: '是',
							label: '是',
						}, {
							value: '否',
							label: '否',
					}],
					change(val, that) {
						console.log('in kernelVer change ... ', val, this);
						if (val === '是') {
							that.formDict['confRequiCont'].disabled = false;
							that.formDict['confRequiCont'].required = true;
						} else {
							that.formDict['confRequiCont'].disabled = true;
							that.formDict['confRequiCont'].required = false;
						}
					},
				},{
					id: 'confRequiCont',
					name: '配置需求',
					type: 'text', // 显示类型
					val: '', // 是否必须
					holder: '选择“是”时显示并可填',
					// disabled: true,
				},],
				[{
					id: 'differentLive',
					name: '是否适配异地多活',
					type: 'switch', // 显示类型：textarea，大文本
					val: false, // 显示用初始值
					required: true, // 是否必须
				}],
				[{
					id: 'releaseSteps',
					name: '版本发布操作步骤',
					type: 'textarea', // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '有则把步骤详细列出，没有则可不填，非必填项。', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'confModifySteps',
					name: '配置修改操作步骤',
					type: 'textarea', // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '有则把步骤详细列出，没有则可不填，非必填项。', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'monitoringIndicators',
					name: '监控指标',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '官方推荐监控指标', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'faultHandlingCont',
					name: '故障处理要点',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '参考官方文档', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'logicAccessLink',
					name: '业务逻辑访问链路',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r用户APP端/WEB端访问MQTT服务，后端应用推送消息到MQTT服务', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'deploymentNote',
					name: '部署注意事项',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r1.特别注意GCP/AWS/AZURE多云集群节点数据互通配置.\r2.注意机房应用网段需要访问MQTT服务SLB集群端口\r1883 MQTT 协议端口\r8883 MQTT/SSL 端口\r8083 MQTT/WebSocket 端口\r8084 MQTT/WebSocket/SSL 端口\r3.后端应用调用通过TCP端口访问，应用不需要使用HTTP代理，通过端口加白\r4.CDN域名需要开启WEBSOCKET长链接支持，优先使用国内CDN，同时支持多家CDN。', // 空内容显示
					minRows: 8, // 针对textarea默认高度
				},],
				[{
					id: 'businessScenario',
					name: '业务使用场景',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r业务类似红包雨/聊天室/赛事直播等业务', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'businessTarget',
					name: '业务使用对象',
					type: 'textarea', // 显示类型：textarea，大文本
					required: true, // 是否必须
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '例如：\r终端用户/后台接口双向访问', // 空内容显示
					minRows: 3, // 针对textarea默认高度
				},],
				[{
					id: 'moreInfo',
					name: '其他补充说明',
					type: 'textarea', // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: '', // 显示用初始值
					holder: '非必填', // 空内容显示
					minRows: 2, // 针对textarea默认高度
				},],
				// 之后完善内部表格部分 表结束
				[{
					id: 'deploymentDetails', //
					name: '部署细节', //
					type: 'subFormEnd', // 子表单
			}],], // detail

			readyRelease(that, releaseFun) { // 预提交 2021-11-17
				if (!that.formData.approve) {
					let ft = (that.formInfo.fulltext && that.formInfo.fulltext['fulltext_ftSuggestion'] ? that.formInfo.fulltext['fulltext_ftSuggestion'].txt.html() : '');
					if (!ft || ft === that.formDict['ftSuggestion'].inner) {
						// 因为是特定情况，就先写死了
						that.$message.warning('请先输入审批意见 ... ');
						return;
					}
					that.$confirm('当前审批节点，您选择不同意，即审批不通过。', '请再次确认：', {
						confirmButtonText: '不同意',
						cancelButtonText: '再看看',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun(true);
					})
				} else {
					releaseFun();
				}
			}, // formInfo.readyRelease

		}, // firstReviewSuggestionForm 运维一审意见 -5
		/**
		 * 运维二审 -6
		 * add 2021-11-17
		 */
		specifySecondReviewForm: {
			nodeTit: '运维二审',
			showData: [[{
					id: 'approve', // 后端给定
					name: '是否同意',
					type: 'switch', // 显示类型：switch，是否
					val: false, // 显示用初始值
					required: true, // 是否必须
				},],
				[{
					id: 'assignImplementationId',
					name: '指派需求实施人员',
					type: 'select', // 显示类型
					options: [],
					reqData (modelId, that) {
						let options = this.options;
						if (options.length > 0) {
							options.length = 0;
						}
						that.$get(
							that.baseURL + '/group/getOperationReviewGroup/' + modelId + '/2'
						).then((res) => {
							// console.log('firstReviewerId bak ', res);
							if (res.data && typeof(res.data) === 'object') {
								for (let key in res.data) {
									options.push({
										value: key,
										label: res.data[key],
									});
								}
							}
						});
					}, // reqData
					val: '', // 显示用初始值
				},],
				[{
					id: 'expectTime',
					name: '指定需求完成时间',
					type: 'datetime', // 显示类型
					val: '', // 显示用初始值
					required: true, // 是否必须
					holder: '同意就是必填，不同意是非必填',
					expireTime: {
						disabledDate(date) {
							return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
						}
					}
				},],
				[{
					id: "suggestion",
					name: "审批意见",
					type: "textarea", // 显示类型：textarea，大文本
					maxlen: 10000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
			readyRelease(that, releaseFun) { // 预提交 2021-11-17
				if (!that.formData.approve) {
					if (!that.formData.suggestion) {
						// 因为是特定情况，就先写死了
						that.$message.warning('请先输入审批意见 ... ');
						return;
					}
					that.$confirm('当前审批节点，您选择不同意，即审批不通过。', '请再次确认：', {
						confirmButtonText: '不同意',
						cancelButtonText: '再看看',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun(true);
					})
				} else if (that.formData.assignImplementationId) {
					that.$confirm('确认指定该人员吗？一旦确定无法修改', '请再次确认：', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun();
					})
				} else {
					releaseFun();
				}
			}, // formInfo.readyRelease

		}, // specifySecondReviewForm 运维二审 -6
		/**
		 * 运维实施人员反馈 -7
		 * add 2021-11-17
		 */
		implementerFeedbackForm:{
			nodeTit: '运维实施人员反馈',
			showData: [[{ // 显示用数据集合 2021-10-18
					id: 'expectTime',
					name: '指定完成时间',
					type: 'show', // 显示类型：switch，是否
					tstl: 'color:#D9001B;', // 标题字体颜色
					vstl: 'color:#D9001B;', // 内容字体颜色
				},],

				[{
					id: "ftFeedback",
					name: "反馈说明",
					type: "fulltext", // 显示类型：fulltext，富文本
					vstl: 'height: 300px;',
					maxlen: 10000, // 针对文本的长度限制
					val: "", // 显示用初始值
					holder: "", // 空内容显示
					required: true, // 是否必须
					minRows: 0, // 针对textarea默认高度
					ftHeight: 300,
					createFullText(dInfo, formInfo) {
						const cfid = 'fulltext_' + dInfo.id;
						setTimeout(() => {
							formInfo.vueThis.createFulltext(cfid, dInfo, formInfo);
						}, 1);
						return false;
					},
					inner: '<p>一、完成情况说明</p><p>二、其他说明</p>',
			},],],

		}, // implementerFeedbackForm 运维实施人员反馈 -7

	}, // projectRequirementReview 项目需求评审对接流程
	/**
	 * 机房申请物理机资源流程
	 * 2022-04-27
	 */
	machineResourceApplyProcess: {
		/**
		 * 主流程
		 * 2022-04-27
			// engineRoomList  机房
			// engineRoomPrjList 机房项目
			// bz 备注
			// attachment  附件
		 */
		machineResourceApplyForm: { // TODO: 
			nodeTit: '机房申请物理机资源流程',
			// noUpload: true, // 不存在默认上传 2022-04-28
			hasDownTemp: 'networkResourceApply', // 存在模板的上传下载操作
			downName: '机房申请物理机资源模板.xlsx', // 存在模板的上传下载操作
			upTemp: '10', // 存在模板的上传下载操作
			tempUpAuth: 'networkResourceApply_btn', // 上传模板需要的权限，没有则上传不需要权限
			options: { // 相关选项集合
				jpEngOptions: [{ // 日本机房
					value: 'S',
					label: 'S',
				}, {
					value: 'K',
					label: 'K',
				}, {
					value: 'G',
					label: 'G',
				}, {
					value: 'ZF',
					label: 'ZF',
				},],
				twEngOptions: [{ // 台湾机房
					value: 'S',
					label: 'S',
				}, {
					value: 'ZF',
					label: 'ZF',
				}],
			}, // options
			showData: [[{
				id: 'title',
				name: '流程标题',
				type: 'text', // 显示类型
				required: true, // 是否必须
				val: '', // 显示用初始值
			},],[{
				id: 'engineRoomList',
				name: '机房',
				type: 'select', // 显示类型
				required: true, // 是否必须
				val: '', // 显示用初始值
				options: [{
						value: '台湾机房',
						label: '台湾机房',
					}, {
						value: '日本机房',
						label: '日本机房',
				}],
				change(val, that) {
					if (val === '台湾机房') {
						that.formDict['engineRoomPrjList'].optionName = 'twEngOptions';
						// that.formData['engineRoomPrjList'] = '';
						that.$set(that.formData, 'engineRoomPrjList', '');
						// that.formDict['osVerReason'].disabled = false;
						// that.formDict['osVerReason'].required = true;
					} else if (val === '日本机房') {
						that.formDict['engineRoomPrjList'].optionName = 'jpEngOptions';
						// that.formData['engineRoomPrjList'] = '';
						that.$set(that.formData, 'engineRoomPrjList', '');
						// that.formDict['osVerReason'].disabled = true;
						// that.formDict['osVerReason'].required = false;
					} else {
					}
				},
			},],[{
				id: 'engineRoomPrjList',
				name: '机房项目',
				type: 'select', // 显示类型
				required: true, // 是否必须
				val: '', // 显示用初始值
				optionName: '',
				options: [],
			},],[{
				id: "bz",
				name: "备注",
				type: "textarea", // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				minRows: 4, // 针对textarea默认高度
			},],[{
				id: 'attachment',
				name: '附件',
				type: 'upload',
				action: '/file/multiUpload', // 上传请求地址
				required: true, // 是否必须
				noMsg: '', // 是必须，但未有效上传文件时提示
				autoUpload: true,
				limit: 2, // 上传文件数量限制
				multiple: true,
				showFileList: true,
				// drag: true, // 是否可拖拽
				icon: 'el-icon-upload2', // 图标，默认“uploadIcon”
				txt: '加入文件', // 显示文字内容
				remUpload(file, that) {
					console.log(`remUpload`,file.value);
					// ms-vscode-remote.vscode-remote-extensionpack-0.21.0.vsix
					let refFs = that.$refs.upload.uploadFiles;
					let files = that.formData[this.id];
					console.log('reqUpload ref ... ', file, refFs, files);
					for (let ind = refFs.length - 1; ind >= 0; ind--) {
						let rf = refFs[ind];
						if (rf.name === file.value) {
							refFs.splice(ind, 1);
						}
					}
					for (let ind = files.length - 1; ind >= 0; ind--) {
						let rf = files[ind];
						if (rf.name === file.value) {
							files.splice(ind, 1);
						}
					}
				},
				reqUpload(file, that) { // 进行上传作业请求
					// 
					console.log('req devFiles ...', file);
					let _this = this;
					_this.loading = true;
					setTimeout(()=>{
						_this.loading = false;
					}, 10000);
					_this.txt = '上传中...';
					_this.icon = 'el-icon-loading';
					let fData = new FormData();
					fData.append('file', file);
					let config = {
						headers: {
						  'Content-Type': 'multipart/form-data'
						}
					};
					let url = that.baseURL + _this.action;
					that.$postUpload(url, fData, config).then((res) => {
						// 
						console.log('reqUpload bak ... ', res);
						let files = that.formData[_this.id];
						let rFiles = [];
						if (res.object && res.object.length) {
							for (let ind in res.object) {
								let fi = res.object[ind];
								if (fi.filePath) {
									files.push({
										// name: fi.fileName,
										// value: fi.fileName,
										// link: fi.filePath,
										// name: fi.fileName,
										name: fi.fileName,
										url: fi.filePath,
									});
									// rFiles.push(fi.fileName);
								} else if (fi.result) {
									that.$message.warning(fi.result);
									if (fi.fileName) {
										rFiles.push(fi.fileName);
									}
									continue;
								} else if (fi.fileName) {
									that.$message.warning(fi.fileName + '上传失败...');
									rFiles.push(fi.fileName);
									continue;
								}
							}
						}
						if (rFiles.length) {
							for (let ind in rFiles) {
								// 逐个移除
								_this.remUpload({value: rFiles[ind]}, that);
							}
						}
						_this.txt = '加入文件';
						_this.icon = 'el-icon-upload2';
						_this.loading = false;
						// that.$set(that.formData, _this.id, files);
						console.log('reqUpload over ... ', that.formData);
					});
				}, // reqUpload 
			},],],

		}, // machineResourceApplyForm

// 		节点（IDC网络确认资源及IDRAC地址和业务IP可用性、业务和机房方确认开通信息表单key：networkGroupAvaliableForm、IDC网络组确认机房已开通表单key：bizGroupConfilmForm）字段：(1)
//		节点（IDC网络确认资源及IDRAC地址和业务IP可用性表单key：networkGroupAvaliableForm、业务和机房方确认开通信息表单key：bizGroupConfilmForm、IDC网络组确认机房已开通表单key：networkGroupConfirmForm）字段：(0429)
// isConfirm 是否确认
// bz 备注
		/**
		 * 2022-04-27
		 */
		networkGroupAvaliableForm: {
			nodeTit: 'IDC网络确认资源及IDRAC地址和业务IP可用性',
			showData: [[{ // 显示用数据集合
				id: 'isConfirm',
				name: '是否确认',
				type: 'switch', // 显示类型：switch，是否
				val: false, // 显示用初始值
				required: true, // 是否必须
				change(val, that) {
					if (val) {
						that.formDict['bz'].required = false;
					} else {
						that.formDict['bz'].required = true;
					}
				}, // change
			},],
			[{
				id: "bz",
				name: "备注",
				type: "textarea", // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				val: "", // 显示用初始值
				holder: "", // 空内容显示
				required: true, // 是否必须
				minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
			readyRelease(that, releaseFun) { // 预提交
				if (!that.formData.isConfirm) {
					if (!that.formData.bz) {
						// 因为是特定情况，就先写死了
						that.$message.warning('请先输入备注 ... ');
						return;
					}
					that.$confirm('当前审批节点，您选择不确认。', '请再次确认：', {
						confirmButtonText: '不确认',
						cancelButtonText: '再看看',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun(true);
					})
				} else {
					releaseFun();
				}
			}, // readyRelease
		}, // networkGroupAvaliableForm IDC网络确认资源及IDRAC地址和业务IP可用性
		/**
		 * 2022-04-29
		 */
		bizGroupConfilmForm: {
			nodeTit: '业务和机房方确认开通信息',
			showData: [[{ // 显示用数据集合
				id: 'isConfirm',
				name: '是否确认',
				type: 'switch', // 显示类型：switch，是否
				val: false, // 显示用初始值
				required: true, // 是否必须
				change(val, that) {
					if (val) {
						that.formDict['bz'].required = false;
					} else {
						that.formDict['bz'].required = true;
					}
				}, // change
			},],
			[{
				id: "bz",
				name: "备注",
				type: "textarea", // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				val: "", // 显示用初始值
				holder: "", // 空内容显示
				required: true, // 是否必须
				minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
			readyRelease(that, releaseFun) { // 预提交
				if (!that.formData.isConfirm) {
					if (!that.formData.bz) {
						// 因为是特定情况，就先写死了
						that.$message.warning('请先输入备注 ... ');
						return;
					}
					that.$confirm('当前审批节点，您选择不确认。', '请再次确认：', {
						confirmButtonText: '不确认',
						cancelButtonText: '再看看',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun(true);
					})
				} else {
					releaseFun();
				}
			}, // readyRelease
		}, // bizGroupConfilmForm 业务和机房方确认开通信息
		/**
		 * 2022-04-27
		 */
		networkGroupConfirmForm: {
			nodeTit: 'IDC网络组确认机房已开通',
			showData: [[{
				id: 'isConfirm',
				name: '是否确认',
				type: 'switch', // 显示类型：switch，是否
				val: false, // 显示用初始值
				required: true, // 是否必须
				change(val, that) {
					if (val) {
						that.formDict['bz'].required = false;
					} else {
						that.formDict['bz'].required = true;
					}
				}, // change
			},],
			[{
				id: "bz",
				name: "备注",
				type: "textarea", // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				val: "", // 显示用初始值
				holder: "", // 空内容显示
				required: true, // 是否必须
				minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
			readyRelease(that, releaseFun) { // 预提交
				if (!that.formData.isConfirm) {
					if (!that.formData.bz) {
						// 因为是特定情况，就先写死了
						that.$message.warning('请先输入备注 ... ');
						return;
					}
					that.$confirm('当前审批节点，您选择不确认。', '请再次确认：', {
						confirmButtonText: '不确认',
						cancelButtonText: '再看看',
						type: 'warning',
					}).then(() => {
						// 因为不同意，所以无需验证数据
						releaseFun(true);
					})
				} else {
					releaseFun();
				}
			}, // readyRelease
		}, // networkGroupConfirmForm IDC网络组确认机房已开通

// 节点字段
// 节点（IDC网络开通网络策略表单key：networkGroupStrateageForm、验收表单key：networkGroupCheckForm）字段：
// bz 备注
		/**
		 * 2022-04-27
		 */
		networkGroupStrateageForm: {
			nodeTit: 'IDC网络开通网络策略',
			showData: [[{
				id: "bz",
				name: "备注",
				type: "textarea", // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				val: "", // 显示用初始值
				holder: "", // 空内容显示
				required: true, // 是否必须
				minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
		}, // networkGroupStrateageForm IDC网络开通网络策略
		/**
		 * 2022-04-27
		 */
		 networkGroupCheckForm: {
			nodeTit: '验收',
			showData: [[{
				id: "bz",
				name: "备注",
				type: "textarea", // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				val: "", // 显示用初始值
				holder: "", // 空内容显示
				required: true, // 是否必须
				minRows: 0, // 针对textarea默认高度
			},]], // formInfo.showData
		}, // networkGroupCheckForm 验收
	}, // machineResourceApplyProcess 机房申请物理机资源流程

	schedulingAdjustment: { // 2024-01-05
		schedulingAdjustmentForm: { // 2024-01-05
			nodeTit: '调休调班迟到早退补卡流程',
			options: {
				applyTypes: [{ // 补卡类型列表
					value: '调休',
					label: '调休',
				}, {
					value: '调班',
					label: '调班',
				}, {
					value: '迟到',
					label: '迟到',
				}, {
					value: '早退',
					label: '早退',
				},],
			},
			showData: [[{
				id: "title",
				name: "流程标题",
				type: "text", // 显示类型：textarea，大文本
				required: true, // 是否必须
				val: "", // 显示用初始值
			}], [{
				id: "applyBy",
				name: "补卡人",
				type: "select", // 显示类型
				required: true, // 是否必须
				// optionName: 'applyTypes', // 选项列表
				options: [],
				val: "", // 显示用初始值
				estl: 'width: 100%;',
				filterable: true, // 是否有过滤
				// isKeyWord: true, // 是否关键字
				reqData (modelId, that) {
					let _this = this;

					that.$get(that.baseURL + that.site.userAllList).then((res) => {
						let options = [];
						if (res.code == 0) {
							if (res.object && res.object.forEach) {
								res.object.forEach((u)=>{
									options.push({
										value: u.name,
										label: u.name,
									});
								});
							}
						}
						_this.options = options;
					});
					// that.$getConfCode('ywOperationChangeProcess', this, 'options');
				}, // reqData
			}], [{
				id: "applyType",
				name: "补卡类型",
				type: "select", // 显示类型
				required: true, // 是否必须
				optionName: 'applyTypes', // 选项列表
				val: "", // 显示用初始值
				estl: 'width: 100%;',
			}], [{
				id: 'checkUpload',
				name: '总监审批截图',
				type: 'upload',
				required: true, // 是否必须
				action: '/file/multiUpload', // 上传请求地址
				autoUpload: true,
				limit: 6, // 上传文件数量限制
				multiple: true,
				showFileList: true,
				// drag: true, // 是否可拖拽
				icon: 'el-icon-upload2', // 图标，默认“uploadIcon”
				txt: '加入文件', // 显示文字内容
				reqUpload(file, that) { // 进行上传作业请求
					// 
					console.log('req checkUpload ...', file);
					let _this = this;
					_this.loading = true;
					setTimeout(()=>{
						_this.loading = false;
					}, 10000);
					_this.txt = '上传中...';
					_this.icon = 'el-icon-loading';
					let fData = new FormData();
					fData.append('file', file);
					let config = {
						headers: {
							'Content-Type': 'multipart/form-data'
						}
					};
					let url = that.baseURL + _this.action;
					that.$postUpload(url, fData, config).then((res) => {
						// 
						console.log('reqUpload bak ... ', res);
						let files = that.formData[_this.id];
						let rFiles = [];
						if (res.object && res.object.length) {
							for (let ind in res.object) {
								let fi = res.object[ind];
								if (fi.filePath) {
									files.push({
										// name: fi.fileName,
										// value: fi.fileName,
										// link: fi.filePath,
										// name: fi.fileName,
										name: fi.fileName,
										url: fi.filePath,
									});
									// rFiles.push(fi.fileName);
								} else if (fi.result) {
									that.$message.warning(fi.result);
									if (fi.fileName) {
										rFiles.push(fi.fileName);
									}
									continue;
								} else if (fi.fileName) {
									that.$message.warning(fi.fileName + '上传失败...');
									rFiles.push(fi.fileName);
									continue;
								}
							}
						}
						if (rFiles.length) {
							for (let ind in rFiles) {
								// 逐个移除
								_this.remUpload({value: rFiles[ind]}, that);
							}
						}
						_this.txt = '加入文件';
						_this.icon = 'el-icon-upload2';
						_this.loading = false;
					});

				}, // reqUpload 
			}], [{
				id: "applyContent",
				name: "补卡详情",
				type: "textarea", // 显示类型：textarea，大文本
				required: true, // 是否必须
				maxlen: 2000, // 针对文本的长度限制
				val: "", // 显示用初始值
				holder: "例如：从2023-12-13休息调整到2023-12-15 日", // 空内容显示
				minRows: 4, // 针对textarea默认高度
			}], [{
				id: "remark",
				name: "备注",
				type: "textarea", // 显示类型：textarea，大文本
				required: true, // 是否必须
				maxlen: 2000, // 针对文本的长度限制
				val: '',
				holder: '例如：生病看医生导致迟到等等',
				minRows: 4, // 针对textarea默认高度
			}],],
			pageThis: undefined, // vue，当前页面this对象
		}, // schedulingAdjustmentForm

	}, // schedulingAdjustment 调休调班迟到早退补卡流程
};

export default processData;

