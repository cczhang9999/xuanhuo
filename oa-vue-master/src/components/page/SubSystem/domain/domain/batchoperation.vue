<template>
	<!-- 域名解析/批量操作 -->
	<el-row class="sub_domain_dbo">
		<el-col :span="18">
			<el-tabs id="dbo_left" type="border-card">
				<el-tab-pane label="添加域名"><add-domain @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 1)}"></add-domain></el-tab-pane>
				<el-tab-pane label="添加解析(多对多)"><add-record-m @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 2)}"></add-record-m></el-tab-pane>
				<el-tab-pane label="添加解析(自定义)"><add-record-c @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 2)}"></add-record-c></el-tab-pane>
				<el-tab-pane label="批量修改解析"><edit-record @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 2)}"></edit-record></el-tab-pane>
				<el-tab-pane label="批量修改解析(CDN)"><edit-record-c @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 2)}"></edit-record-c></el-tab-pane>
				<el-tab-pane label="批量删除解析"><delete-record @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 2)}"></delete-record></el-tab-pane>
				<el-tab-pane label="批量修改NS"><edit-ns @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 3)}"></edit-ns></el-tab-pane>
				<el-tab-pane label="批量移除托管商"><delete-hoster @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 1)}"></delete-hoster></el-tab-pane>
				<el-tab-pane label="域名检测"><check-domain @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 4)}"></check-domain></el-tab-pane>
				<el-tab-pane label="绑定域名实例"><bind-instance @compreEvent="upCompreEvent" @receiveMsg="(msg, data)=>{handleMsg(data, msg, 1)}"></bind-instance></el-tab-pane>
			</el-tabs>
		</el-col>
		<el-col :span="6" >

			<div id="dbo_right">
				<h3>实时日志
					<el-tooltip class="item" effect="dark" content="清空日志" placement="top">
						<i class="el-icon-delete" @click="clearLogs"></i>
					</el-tooltip>
					<div :style="{float: 'right',fontSize:'12px',marginTop: '5px'}">
						<!-- {{suNub.length+errorNub.length}} -->
						<span @click="downLogs('logSums', '批量总共表')">总共{{list.logSucces.length + list.logErrors.length}}条</span>
						<el-tooltip class="item" effect="dark" content="下载批量总共表" placement="top">
							<i class="el-icon-download" color="#52c41a" @click="downLogs('logSums', '批量总共表')"></i>
						</el-tooltip>
						<!-- <br /> -->
						<span style="margin-left:4px;" @click="downLogs('logSucces', '批量成功表')">成功{{list.logSucces.length}}条</span>
						<el-tooltip class="item" effect="dark" content="下载批量成功表" placement="top">
							<i class="el-icon-download" color="#52c41a" @click="downLogs('logSucces', '批量成功表')"></i>
						</el-tooltip>
						<!-- <br /> -->
						<span style="margin-left:4px;" @click="downLogs('logErrors', '批量失败表')">失败{{list.logErrors.length}}条</span>
						<el-tooltip class="item" effect="dark" content="下载批量失败表" placement="top">
							<i class="el-icon-download" color="#52c41a" @click="downLogs('logErrors', '批量失败表')"></i>
						</el-tooltip>
					</div>
				</h3>
				<textarea :style="{width:'100%',height:'300px',overflow:'auto',wordBreak:'break-all',color:'#30303d',border:'none',padding:'10px',bodyStyle:'solid',backgroundColor:'#FFFFFF'}" v-model="data.logCont" :placeholder="pholder.logs" readOnly>
				</textarea>
			</div>

		</el-col>
	</el-row>
</template>

<script>
import AddDomain from './batchsub/b01AddDomain';
import AddRecordM from './batchsub/b02AddRecordM';
import AddRecordC from './batchsub/b03AddRecordC';
import EditRecord from './batchsub/b04EditRecord';
import EditRecordC from './batchsub/b05EditRecordC';
import DeleteRecord from './batchsub/b06DeleteRecord';
import EditNs from './batchsub/b07EditNs';
import DeleteHoster from './batchsub/b08DeleteHoster';
import CheckDomain from './batchsub/b09CheckDomain';
import BindInstance from './batchsub/b10BindInstance';

const pageName = '域名解析/批量操作';
const pagePath = 'domain/batchoperation';

export default {
	name: 'DomainBatchoperation',
	menuName: pageName, // 用于功能页菜单显示控制
	menuPath: pagePath, // 用于功能页菜单显示控制
	components: {
		AddDomain, AddRecordM, AddRecordC, EditRecord, EditRecordC, DeleteRecord, EditNs, DeleteHoster, CheckDomain, BindInstance,
	},
	data() {
		return {
			pageName: pageName,
			pholder: {
				logs: '内容为ws返回内容，应该可以去掉。\n暂为记录',
			},
			data: {
				logCont: '', // 日志框内容
				type: '', // 当前消息类型
			},
			list: {
				logSums: [], // 日志总表
				logSucces: [], // 成功日志
				logErrors: [], // 失败日志
			},
		};
	},

	methods: {
		/**
		 * 清空日志框内容
		 */
		clearLogs() {
			console.log(` clearLogs ... `);
		}, // clearLogs

		handleMsg(data, msg, type) {
			// 判断是不是同一操作
			this.validType(type);
			if (msg) {
				this.contMsg(msg);
			}
			if (data && (data.code !== undefined)) {
				switch(data.code) {
					case 0:
					case -2: // 失败
					this.errorMsg(data, msg);
					break;
					case 1: // 成功
					this.succesMsg(data, msg);
					break;
				}
			}

			// if (typ == type) {
			// 	setTest(test + e.replace(/,/g, '\n'));
			// 	if (typeof redata === 'object') {
			// 	contNub.push(redata)
			// 	setContNub(contNub)
			// 	if (redata.code == 0) {
			// 		errorNub.push(redata)
			// 		setErrorNub(errorNub)
			// 	}
			// 	if (redata.code == -2) {
			// 		errorNub.push(redata)
			// 		setErrorNub(errorNub)
			// 	}
			// 	if (redata.code == 1) {
			// 		suNub.push(redata)
			// 		setSuNub(suNub)
			// 	}
			// 	}
			// } else {
			// 	// 清空日志
			// 	clear()
			// 	setType(typ)
			// }
		}, // handleMsg
		/**
		 * 验证消息类型
		 */
		validType(type) {
			if (this.data.type === type) {
				return;
			}
			this.data.type = type;
			this.data.logCont = '';
			this.list.logSums = [];
			this.list.logSucces = [];
			this.list.logErrors = [];
		}, // clearMsg
		/**
		 * 基础消息
		 */
		contMsg(msg) {
			this.data.logCont += msg.replace(/,/g, '\n');
		}, // contMsg
		/**
		 * 成功消息
		 */
		succesMsg(data) {
			this.list.logSums.push(data);
			this.list.logSucces.push(data);
		}, // succesMsg
		/**
		 * 问题消息
		 */
		errorMsg(data) {
			this.list.logSums.push(data);
			this.list.logErrors.push(data);
		}, // errorMsg
		/**
		 * 下载日志
		 */
		downLogs(listName, fileName) {
			console.log(` downLogs [${listName}:->:${fileName}] `);
			let datas = this.list[listName];
			let cont = '';
			let params = [];
			if (this.data.type === 1) {
				cont = '域名,"结果描述","操作状态（0为失败"\n';
				params = ["domain", "msg", "code"];
			} else {
				cont = '"域名","结果描述","操作状态（0为失败）","主机记录","类型","记录值","mx","ttl"\n';
				params = ["domain", "msg", "code", "record", "typ", "value", "mx", 'ttl'];
			}
			datas.forEach((item)=>{
				let line = '';
				params.forEach((pk)=>{
					line += line ? ',' : '';
					if (item[pk]) {
						line += '"'+item[pk]+'"';
					} else {
						line += '""';
					}
				});
				line += '\n';
				cont += line;
			});
			this.downloadCont(cont, "text/csv,charset=UTF-8", fileName);
		}, // downLogs
		/**
		 * 下载文件
		 */
		downloadCont(data, type, name) {
			let filename = name;
			let blob = new Blob(["\ufeff" + data], {
				type: type,
			})
			let eleLink = document.createElement('a')
			eleLink.download = filename;
			eleLink.style.display = 'none';
			eleLink.href = window.URL.createObjectURL(blob);
			document.body.appendChild(eleLink);
			eleLink.click();
			document.body.removeChild(eleLink);
		}, // downloadCont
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
.sub_domain_dbo {
	height: 100%;
	.el-col {
		height: 100%;
		padding: 10px 16px 0px 16px;
	}
	#dbo_left {
		margin-top: 20px;
		height: calc(100% - 28px);
	}
	#dbo_right {
		margin-top: 38px;
		min-height: 778px;
		div {
			word-wrap: break-word;
			white-space: pre-wrap;
		}
	}
}
</style>

<style lang="scss">
.sub_domain_dbo {
	.bo_form {
		margin: 26px;
		.el-select, .el-button {
			// width: calc(100% - 100px);
			width: 100%;
		}
		.el-button--primary {
			margin-top: 24px;
		}
	}
}
</style>
