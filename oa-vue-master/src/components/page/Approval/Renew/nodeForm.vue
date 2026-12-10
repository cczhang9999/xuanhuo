<!-- 自定义流程节点模块，前端配置页面 2021-10-27 -->
<template>
	<div class="drawer-body">
		<table v-if="nodeInit" class="table tr-bg">
			<tbody>
				<template v-for="(rInfo, rInd) in formInfo.showData">
					<tr :key="rInd" :style="(formInfo.formLayout && formInfo.formLayout.rstl) ? formInfo.formLayout.rstl : ''">
						<template v-for="(dInfo, dInd) in rInfo">
								<template v-if="dInfo.type === 'subFormStart'">
									<!-- 特殊的，子表单开始 2021-11-17-->
									<!-- 增加一个独立的内部表格的开始，需要配合subFormEnd配对使用 -->
									<td :key="rInfo + '_' + dInd + '_1'" :colspan="dInfo.col" :style="(dInfo.tstl ? dInfo.tstl : '')+''+((formInfo.formLayout && formInfo.formLayout.tstl) ? formInfo.formLayout.tstl : '')">
										以下-{{dInfo.name}}:
									</td>
								</template>
								<template v-else-if="dInfo.type === 'subFormEnd'">
									<!-- 特殊的，子表单结束 2021-11-17 -->
									<td :key="rInfo + '_' + dInd + '_1'" :colspan="dInfo.col" :style="(dInfo.tstl ? dInfo.tstl : '')+''+((formInfo.formLayout && formInfo.formLayout.tstl) ? formInfo.formLayout.tstl : '')">
										{{dInfo.name}}-结束
									</td>
								</template>
								<template v-else-if="dInfo.type === 'button'">
									<!-- 独占按钮 -->
									<td :key="rInfo + '_' + dInd + '_1'" :colspan="dInfo.col + 1" :style="(dInfo.vstl ? dInfo.vstl : '')+''+((formInfo.formLayout && formInfo.formLayout.vstl) ? formInfo.formLayout.vstl : '')">
										<el-button :size="dInfo.szName ? dInfo.szName : ''" :type="dInfo.tpName ? dInfo.tpName : ''" :style="dInfo.stl ? dInfo.stl : ''" :icon="dInfo.icon ? dInfo.icon : ''" :disabled="dInfo.disabled" :loading="dInfo.dloading" @click="clickButFunc(dInfo)">{{dInfo.txt ? dInfo.txt : '拜托给个名字'}}</el-button>
									</td>
								</template>
								<template v-else>
									<template v-if="!dInfo.condNoShow">
										<td :key="rInfo + '_' + dInd + '_1'" :style="(dInfo.tstl ? dInfo.tstl : '')+''+((formInfo.formLayout && formInfo.formLayout.tstl) ? formInfo.formLayout.tstl : '')"><!-- 标题位置 -->
									<span v-if="dInfo.required" class="tag">*</span>{{dInfo.name}}
								</td>
								<td :key="rInfo + '_' + dInd + '_2'" :colspan="dInfo.col" :style="(dInfo.vstl ? dInfo.vstl : '')+''+((formInfo.formLayout && formInfo.formLayout.vstl) ? formInfo.formLayout.vstl : '')"><!-- 内容位置 -->
									<!-- 单纯显示 -->
									<template v-if="dInfo.type === 'show'">
										{{ (allDetail && allDetail[dInfo.id]) ? allDetail[dInfo.id].value : "-" }}
									</template>
									<!-- 一般文本 -->
									<template v-else-if="dInfo.type === 'text'">
										<el-input class="dynamic-input" :style="dInfo.estl ? dInfo.estl : ''" v-model="formData[dInfo.id]" :placeholder="dInfo.holder ? dInfo.holder : ('请输入' + dInfo.name)" :value="formData[dInfo.id]" :maxlength="dInfo.size ? dInfo.size : -1" :disabled="dInfo.disabled ? true : false" clearable></el-input>
									</template>
									<!-- 数字 -->
									<template v-else-if="dInfo.type === 'number'">
										<el-input-number class="dynamic-input" :style="dInfo.estl ? dInfo.estl : ''" v-model="formData[dInfo.id]" :placeholder="dInfo.holder ? dInfo.holder : ('请输入' + dInfo.name)" :value="formData[dInfo.id]" :min="dInfo.min === undefined ? '' : dInfo.min" :max="dInfo.max === undefined ? '' : dInfo.max" :disabled="dInfo.disabled ? true : false" ></el-input-number>
									</template>
									<!-- 大文本 -->
									<template v-else-if="dInfo.type === 'textarea'">
										<el-input type="textarea" :style="dInfo.estl ? dInfo.estl : ''" :autosize="{ minRows: dInfo.minRows ? dInfo.minRows : 2 }" :placeholder="dInfo.holder ? dInfo.holder : ('请输入' + dInfo.name)" v-model="formData[dInfo.id]" :value="formData[dInfo.id]" :disabled="dInfo.disabled ? true : false"></el-input>
									</template>
									<!-- select -->
									<template v-else-if="dInfo.type === 'select'">
										<el-select class="dynamic-input" :style="dInfo.estl ? dInfo.estl : ''" v-model="formData[dInfo.id]" :placeholder="dInfo.holder ? dInfo.holder : ('请选择' + dInfo.name)" :class="{'multi-select': dInfo.multiple}" :size="dInfo.size ? dInfo.size : '1'" :multiple="(dInfo.multiple === undefined || typeof(dInfo.multiple) !== 'number') ? false : true" :multiple-limit="(dInfo.multiple === undefined || typeof(dInfo.multiple) !== 'number') ? 0 : dInfo.multiple" :disabled="dInfo.disabled ? true : false" @change="optionChange(dInfo)" :filterable="dInfo.filterable ? true : false">
											<template v-if="dInfo.options && dInfo.options.length" >
												<el-option v-for="opt in dInfo.options" :key="opt.label" :value="opt.value" :label="opt.label" :disabled="opt.disabled"></el-option>
											</template>
											<template v-else-if="dInfo.optionName && formInfo.options[dInfo.optionName]" >
												<el-option v-for="opt in formInfo.options[dInfo.optionName]" :key="opt.label" :value="opt.value" :label="opt.label" :disabled="opt.disabled"></el-option>
											</template>
										</el-select>
									</template>
									<!-- 单一时间日期 -->
									<template v-else-if="dInfo.type === 'datetime'">
												<el-date-picker type="datetime" class="select-width" :style="dInfo.estl ? dInfo.estl : ''" v-model="formData[dInfo.id]" size="small" :picker-options="dInfo.expireTime" :placeholder="dInfo.holder ? dInfo.holder : ('请选择' + dInfo.name)" align="right" :clearable="false" :editable="false" :disabled="dInfo.disabled ? true : false" @change="handleTime(formData[dInfo.id], dInfo.id)"></el-date-picker>
									</template>
									<!-- radio单选 -->
									<template v-else-if="dInfo.type === 'optradio'">
										<el-radio-group :style="dInfo.estl ? dInfo.estl : ''" v-model="formData[dInfo.id]" :disabled="dInfo.disabled ? true : false" @change="optionChange(dInfo)">
											<!-- @change="optionChange(dInfo)" -->
											<template v-if="dInfo.options && dInfo.options.length" >
												<el-radio v-for="opt in dInfo.options" :key="opt.value" :label="opt.value" :disabled="opt.disabled">{{opt.label}}</el-radio>
											</template>
											<template v-else-if="dInfo.optionName && formInfo.options[dInfo.optionName]" >
												<el-radio v-for="opt in formInfo.options[dInfo.optionName]" :key="opt.value" :label="opt.value" :disabled="opt.disabled">{{opt.label}}</el-radio>
											</template>
										</el-radio-group>
									</template>
									<!-- switch，是否选项 -->
									<template v-else-if="dInfo.type === 'switch'">
										<el-switch :style="dInfo.estl ? dInfo.estl : ''" v-model="formData[dInfo.id]" active-text="是" inactive-text="否" :disabled="dInfo.disabled ? true : false" @change="optionChange(dInfo)"></el-switch>
									</template>

									<!-- TODO: 上传文件 2021-11-19 -->
									<template v-else-if="dInfo.type === 'upload'">
										<el-upload class="upload-demo" action="" :auto-upload="true" :http-request="(res)=>{reqUpload(dInfo, res)}" :drag="dInfo.drag" :multiple="(dInfo.limit && dInfo.limit > 1) ? true : false" :limit="(dInfo.limit && dInfo.limit > 1) ? dInfo.limit : 1" :show-file-list="dInfo.showFileList" ref="upload" :on-remove="(file, fileList)=>{ remUpload(dInfo, file, fileList); }" :on-change="(file, fileList)=>{ bakUpload(dInfo, file, fileList); }" :file-list="formData[dInfo.id]">
											<el-button slot="trigger" type="primary" size="small" :icon="dInfo.icon ? dInfo.icon : 'el-icon-upload2'" :disabled="dInfo.loading">
												{{dInfo.txt}}
											</el-button>
										</el-upload>				
									</template>

									<!-- 富文本 -->
									<template v-else-if="dInfo.type === 'fulltext'">
										<div :id="'fulltext_' + dInfo.id"></div>
										<!-- 下为主动出发富文本生成 -->
										<template v-if="dInfo.createFullText && dInfo.createFullText(dInfo, formInfo)">
										</template>
									</template>
								</td>
									</template><!-- over dInfo.condNoShow -->
								</template><!-- over subFormStart subFormEnd -->
							</template><!-- over for rInfo -->
						</tr>
					</template><!-- over formInfo.showData -->
			</tbody>
		</table>
		<div class="domain-footer">
      	<el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled" @click="readyRelease">提 交</el-button>
		</div>
	</div>
</template>

<script>
import { parseTime } from "@/utils/validate";
import E from "wangeditor";
import processData from '../../processPageData';
export default {
	props: {
		detail: Array,
		nodeName: String,
		modelKey: String,
		modelId: String,
		formKey: String,
		userId: String,
		allDetail: Object,
	},
	data() {
		return {
			disabled: false,
			upAuthor: { // 独立上传相关 2021-11-19
				header: { // 请求头信息
					Authorization: '',
				},
			}, // upAuthor 
			formLayout:{
			}, // formLayout
			formData: { // 实际关联的表单数据，必须存在 2021-10-18
			}, // formData
			formInfo: {
			}, // formInfo
			nodeInit: false, // 节点是否数据初始化完成 2021-11-19
		};
	}, // data
	mounted() {
		// console.log('node form mounted ... ', this);
		const modelKey = this.modelKey;
		const formKey = this.formKey;
		if (!processData || !processData[modelKey] || !processData[modelKey][formKey]) {
			return;
		}
		// if (!this.formData) { // 表单对象字典，为了方便直接定位 2021-11-19
		// 	this.formData = {};
		// }
		const formInfo = {  ... processData[modelKey][formKey] };
		this.formInfo = formInfo;
		let token = sessionStorage.getItem("token");
		let header = {
			Authorization: "bearer " + token,
			'Auth-Token': token,
		};
		this.upAuthor = {...header};
		formInfo.vueThis = this;
		// let formData = {};
		// let formDict = {}; // 表单对象字典，为了方便直接定位 2021-11-16
		// let hasFt = false;
		// let showData = formInfo.showData;
		if (!this.formLayout) {
			this.formLayout = {};
		}
		let formLayout = this.formLayout;
		if (!formLayout.col) {
			formLayout.col = 2;
		}
		if (!formLayout.maxEleCou) {
			formLayout.maxEleCou = 1;
		}
		// let maxEleCou = 1;
		// // 一次遍历得到初级数据
		// for (let ind in showData) {
		// 	let eleCou = showData[ind].length;
		// 	if (eleCou * 2 > formLayout.col) {
		// 		formLayout.col = eleCou * 2;
		// 		formLayout.maxEleCou = eleCou;
		// 	}
		// }
		this.initShowData();
		// this.formData = formData;
		// this.formDict = formDict; // 表单对象字典 add 2021-11-16
		this.nodeInit = true;
		// console.log('over mounted ... ');
	}, // mounted
	beforeDestroy() {
		// console.log('in  beforeDestroy ...');
		// 销毁编辑器
		if (this.formInfo.fulltext) {
			for (let key in this.formInfo.fulltext) {
				let ft = this.formInfo.fulltext[key];
				if (ft) {
					if (ft.destroy) {
						ft.destroy();
					}
					delete this.formInfo.fulltext[key];
				}
			}
			delete this.formInfo.fulltext;
		}
	}, // beforeDestroy
	methods: {
		/**
		 * 初始化显示表单
		 * add 2021-11-19
		 */
		initShowData() {
			// console.log(' in initShowData ...');
			if (!this.formDict) { // 表单对象字典，为了方便直接定位 2021-11-19
				this.formDict = {};
			}
			let formDict = this.formDict;
			let formData = this.formData;
			let hasFt = false;
			let showData = this.formInfo.showData;
			// 一次遍历得到初级数据
			for (let ind in showData) {
				let eleCou = showData[ind].length;
				if (eleCou * 2 > this.formLayout.col) {
					this.formLayout.col = eleCou * 2;
					this.formLayout.maxEleCou = eleCou;
				}
			}
			// 二次遍历，将一些数据写入数据，降低界面运算
			for (let rInd in showData) {
				let rInfo = showData[rInd];
				let eleCou = rInfo.length;
				let cCou = this.formLayout.maxEleCou;
				for (let dInd in rInfo) {
					let dInfo = rInfo[dInd];
					if (dInfo && dInfo.id) { //  add 2021-11-17
						formDict[dInfo.id] = dInfo;
					}
					if (dInfo.type === 'subFormStart' || dInfo.type === 'subFormEnd') {
						// 特殊的子表单
						dInfo.col = this.formLayout.maxEleCou * 2;
					} else if (dInd >= (eleCou - 1)) {
						dInfo.col = 1 + (cCou - 1) * 2;
					} else {
						dInfo.col = 1;
						cCou--;
					}
					if (!formData[dInfo.id] && (dInfo.val !== undefined && dInfo.val !== '')) {
						// formData[dInfo.id] = dInfo.val;
						this.$set(formData, dInfo.id, dInfo.val);
						// console.log(` >>[${dInfo.id}]>> v[${JSON.stringify(dInfo.val)}] ... ` , JSON.stringify(dInfo));
					}
					if (dInfo.type === 'upload') {
						formData[dInfo.id] = [];
					}
					if (dInfo.type === 'fulltext') {
						// 富文本，需要特殊处理
						hasFt = true;
					}
					if (dInfo.reqData) {
						dInfo.reqData(this.modelId, this);
					}
				}
			}
			if (hasFt) {
				if (!this.formInfo.fulltextConf) {
					let token = sessionStorage.getItem("token");
					let header = {
						Authorization: "bearer " + token,
						'Auth-Token': token,
					};
					this.formInfo.fulltextConf = {// 富文本相关
						upAuthor: {...header},
						baseUrl: this.baseURL,
						// upUrl: this.baseURL + this.site.process.multiUpload,
						upUrl: this.baseURL + this.site.process.multiUploadNew,
						menus: [
							"head", // 标题
							"bold", // 粗体
							"fontSize", // 字号
							"fontName", // 字体
							"italic", // 斜体
							"underline", // 下划线
							"strikeThrough", // 删除线
							"foreColor", // 文字颜色
							"backColor", // 背景颜色
							"link", // 插入链接
							"list", // 列表
							"justify", // 对齐方式
							"quote", // 引用
							"image", // 插入图片
							"table", // 表格
							"code", // 插入代码
							"undo", // 撤销
							"redo", // 重复
						],
					};
				}
			}
			// this.formData = formData;
			// this.formInfo = formInfo;
			// this.formData = formData;
			this.$set(this, 'formData', this.formData);
			this.formDict = formDict; // 表单对象字典 add 2021-11-19
			// console.log(' out ---  initShowData ...', JSON.stringify(this.formData));
		}, // showData
		/**
		 * 变更选项代理
		 * add 2021-10-27
		 */
		optionChange(dInfo) {
			// console.log('optionChange ... ', dInfo, JSON.stringify(this.formData), this.formData);
			// console.log(' this ...', this);
			if (dInfo.change) {
				dInfo.change(this.formData[dInfo.id], this);
			}
		}, // methods.optionChange
		/**
		 * 单击按钮
		 * add 2021-11-19
		 */
		clickButFunc(dInfo) {
			// console.log('clickButFunc res ... ', dInfo);
			if (dInfo.clickFunc) {
				dInfo.clickFunc(this);
			}
		}, // clickButFunc
		/**
		 * 准备上传请求
		 * add 2021-11-19
		 */
		reqUpload(dInfo, res) {
			// console.log('reqUpload res ... ', res);
			if (dInfo.reqUpload) {
				dInfo.reqUpload(res.file, this);
			}
			
		}, // reqUpload
		/**
		 * 上传后结果
		 * add 2021-11-19
		 */
		bakUpload(dInfo, file, fileList) {
			// console.log('bakUpload dInfo ... ', dInfo);
			// console.log('bakUpload file ... ', file);
			// console.log('bakUpload fileList ... ', fileList);
			// console.log('bakUpload this.formData ... ', JSON.stringify(this.formData[dInfo.id]));
			if (dInfo.bakUpload) {
				dInfo.bakUpload(file, this);
			}

		}, // bakUpload
		/**
		 * 删除列表中文件后结果
		 * add 2021-11-19
		 */
		remUpload(dInfo, file, fileList) {
			// console.log('remUpload dInfo ... ', dInfo);
			// console.log('remUpload file ... ', file);
			// console.log('remUpload fileList ... ', fileList);
			// console.log('remUpload this.formData ... ', JSON.stringify(this.formData[dInfo.id]));
			if (dInfo.remUpload) {
				dInfo.remUpload(file, this);
			} else {
				// 默认的处理流程
				let files = this.formData[dInfo.id];
				for (let fInd in files) {
					let f = files[fInd];
					if (f.value === file.name) {
						files.splice(fInd, 1);
						break;
					}
				}
			}

		}, // remUpload
		/**
		 * 变更期望完成时间
		 * add 2021-10-18
		 */
		handleTime(value, id) {
			this.formData[id] = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
		}, // methods.handleTime
		createFulltext (fid, dInfo, formInfo) {
			if (formInfo.fulltext && formInfo.fulltext[fid]) {
				console.log(' ... 已存在编辑器实例，无法重复创建编辑器 ... ');
				return;
			}
			if (dInfo.inner) {
				let ftDiv = document.getElementById(fid); // 当前限定ID 2021-10-29
				// console.log(` ftDiv .. `, ftDiv);
				ftDiv.innerHTML = dInfo.inner;
			}
			try {
				let fulltext = new E('#' + fid);
				// 文件上传配置
				fulltext.config.uploadImgServer = formInfo.fulltextConf.upUrl;
				fulltext.config.uploadFileName = 'file';
				fulltext.config.uploadImgHeaders = {...formInfo.fulltextConf.upAuthor};
				if (dInfo.ftHeight) {
					fulltext.config.height = dInfo.ftHeight;
				}
				fulltext.config.uploadImgHooks = {
					customInsert: function(insertImgFn, result) {
						// console.log('customInsert', result);
						if (result.code === 0) {
							if (result.object && result.object[0]) {
								if (result.object[0].filePath) {
									let img = '';
									// if (result.object[0].filePath.startsWith('http')) {
									img = result.object[0].filePath;
									// } else {
									// 	img = formInfo.fulltextConf.baseUrl + result.object[0].filePath;
									// }
									// console.log(`fulltext up img >>> [${img}] `);
									insertImgFn(img);
								}
							}
						}
					}
				}
				if (dInfo.ftmenus && dInfo.ftmenus.length) {
					fulltext.config.menus = dInfo.ftmenus;
				} else {
					fulltext.config.menus = formInfo.fulltextConf.menus;
				}
				fulltext.create();
				if (!formInfo.fulltext) {
					formInfo.fulltext = {};
				}
				formInfo.fulltext[fid] = fulltext;
				// console.log(' fulltext ...', fulltext);
			} catch (e) {
				setTimeout(() => {
					formInfo.vueThis.createFulltext.createFulltext();
				}, 500);
			}
		}, // methods.createFulltext
		/**
		 * 预提交
		 * add 2021-10-29
		 */
		readyRelease() {
			let that = this;
			if (that.formInfo.readyRelease) {
				that.formInfo.readyRelease(that, that.release);
			} else {
				that.release();
			}
			// if (!that.formData.approve) {
    		// 	that.$confirm('当前审批节点，您选择不同意，即审批不通过。', '请再次确认：', {
			// 		confirmButtonText: '不同意',
			// 		cancelButtonText: '再看看',
			// 		type: 'warning',
			// 	}).then(() => {
			// 		that.overRelease();
			// 	})
			// } else {
			// 	that.release();
			// }
		}, // methods.readyRelease
		/**
		 * 提交审核
		 * add 2021-10-18
		 */
		release(noValid) {
			let that = this;
			let contValue = that.getFormData(noValid);
			if (!contValue) {
				// 存在问题数据 
				return;
			}
			const pUrl = that.baseURL + that.site.taskExecute + "/" + that.modelId;
			// console.log(`release [] ... \n\t ${JSON.stringify(contValue)}`);
			// return;
			that.$post(pUrl, {
				params: JSON.stringify(contValue),
				uid: that.userId,
			}).then((res) => {
				// console.log(` pUrl[${pUrl}] bak ... `);
				if (res.code == 0) {
					that.$message.success(res.msg);
					that.disabled = false;
					that.$emit("operating");
				} else {
					that.disabled = false;
					that.$message.error(res.msg);
				}
			}).catch((err) => {
				that.$message.error(err);
			});
		}, // methods.release
		/**
		 * 得到提交用数据
		 * add 2021-10-26
		 */
		getFormData (noValid) {
			// console.log(' getFormData ... ');
			let that = this;
			let fData = [{status: that.formInfo.nodeTit}];
			let oldData = undefined;
			for (let rind in that.formInfo.showData) {
				let rds = that.formInfo.showData[rind];
				for (let ind in rds) {
					let sd = rds[ind];
					if (sd.id === 'title') {
						continue;
					}
					if (sd.type === "show") {
						// 单纯的显示，不处理
						continue;
					}
					if (sd.type === 'subFormStart') {
						// 子表单开始
						oldData = fData;
						fData = []; // 启动一个新对象
						// oldData[sd.id] = fData;
						oldData.push({
							id: sd.id,
							name: sd.name,
							tp: 'subForm', // add 2021-11-17
							value: fData,
						});
					} else if (sd.type === 'subFormEnd') {
						// 子表单结束
						fData = oldData;
					} else if (sd.type === 'upload') { // add 2022-04-27
						// noUpload = true;
						// FIXME:
						let files = that.formData[sd.id];
						if (!files.length) {
							if (sd.required) {
								that.$message.warning('还请上传文件' + sd.name);
								return;
							}
						}
						// FIXME:
						let fs = [];
						let vs = [];
						files.forEach((f)=>{
							if (f.name && f.url) {
								fs.push({
									value: f.name,
									link: f.url,
								});
								vs.push(f.name);
							}
						});
						fData.push({
							id: sd.id,
							name: sd.name,
							tp: sd.type,
							files: fs,
							value: vs,
						});
					} else if (sd.type === 'fulltext') {
						// 针对富文本的特殊处理 2021-10-29
						const fid = 'fulltext_' + sd.id;
						let ftCont = undefined;
						if (that.formInfo.fulltext && that.formInfo.fulltext[fid]) {
							let fulltext = that.formInfo.fulltext[fid];
							ftCont = fulltext.txt.html();
						}
						if (!ftCont) {
							if (noValid) {
								fData.push({
									id: sd.id,
									name: sd.name,
									tp: sd.type, // add 2021-11-17
									value: '',
									fulltext: true, // 表示富文本
								});
							} else {
								that.$message.warning('还请输入' + sd.name);
								return;
							}
						} else {
							if (ftCont === that.formDict[sd.id].inner) {
								if (!noValid) {
									that.$message.warning('还请适当修改' + sd.name + '模板内容');
									return;
								}
							}
							fData.push({
								id: sd.id,
								name: sd.name,
								tp: sd.type, // add 2021-11-17
								value: ftCont,
								fulltext: true, // 表示富文本
							});
						}
					} else if (that.formData[sd.id] !== undefined) {
						if (sd.required && that.formData[sd.id] === '') {
							if (sd.type === 'switch') {
								// 特殊情况
								fData.push({
									id: sd.id,
									name: sd.name,
									tp: sd.type, // add 2021-11-17
									value: sd.val ? sd.val : false,
								});
							} else {
								if (noValid) {
									fData.push({
										id: sd.id,
										name: sd.name,
										tp: sd.type, // add 2021-11-17
										value: '',
									});
								} else {
									that.$message.warning('还请输入' + sd.name);
									return;
								}
							}
						} else {
							// 存在
							fData.push({
								id: sd.id,
								name: sd.name,
								tp: sd.type, // add 2021-11-17
								value: that.formData[sd.id]
							});
						}
					} else if (sd.required) {
						if (sd.type === 'switch') {
							// 特殊情况
							fData.push({
								id: sd.id,
								name: sd.name,
								tp: sd.type, // add 2021-11-17
								value: sd.val ? sd.val : false,
							});
						} else {
							if (sd.val !== undefined && sd.val !== '') {
								fData.push({
									id: sd.id,
									name: sd.name,
									tp: sd.type, // add 2021-11-17
									value: sd.val,
								});
							} else {
								if (noValid) {
									fData.push({
										id: sd.id,
										name: sd.name,
										tp: sd.type, // add 2021-11-17
										value: '',
									});
								} else {
									that.$message.warning('还请输入' + sd.name);
									return;
								}
							}
						}
					} else if (sd.val !== undefined) {
						// 给默认值
						fData.push({
							id: sd.id,
							name: sd.name,
							tp: sd.type, // add 2021-11-17
							value: sd.val,
						});
					} else {
						// 没有默认值，且非必须
						fData.push({
							id: sd.id,
							name: sd.name,
							tp: sd.type, // add 2021-11-17
							value: '',
						});
					}
					if (sd.type === 'switch') {
						// 特殊情况1 2021-11-19
						let oobj = fData[fData.length - 1];
						if (!oobj.show) {
							oobj.show = oobj.value === true ? '是' : '否';
						}
					// } else if (sd.type === 'upload') {
					// 	// 特殊情况2 2021-11-19
					// 	let oobj = fData[fData.length - 1];
					// 	if (!oobj.files) {
					// 		oobj.files = oobj.value;
					// 	}
					} else {
						let ops = undefined;
						if (sd.options) {
							ops = sd.options;
						} else if (sd.optionName) {
							ops = this.formInfo.options[sd.optionName];
						}
						if (ops && ops.length) {
							// 选项情况3 2021-11-17
							let oobj = fData[fData.length - 1];
							let dv = oobj.value;
							if (dv) {
								if (Array.isArray(dv)) {
									// 是数组
									let diff = false;
									let show = [];
									for (let dind in dv) {
										let dvv = dv[dind];
										for (let ind in ops) {
											let opi = ops[ind];
											if (opi.value === dvv) {
												show.push(opi.label);
												if (opi.label !== opi.value) {
													diff = true;
												}
												break;
											}
										}
									}
									if (diff) {
										oobj.show = show;
									}
								} else {
									// 是单值
									for (let ind in ops) {
										let opi = ops[ind];
										if (opi.value === dv) {
											if (opi.label !== opi.value) {
												oobj.show = opi.label;
											}
											break;
										}
									}
								}
							}
						}
					}
				}
			}
			return fData;
		}, // getFormData
	}, // methods
};
</script>

<style lang="css">
/** 因为富文本而增加 2021-10-29 */
.el-date-picker {
	z-index: 999999 !important;
}
.el-select-dropdown {
	z-index: 999999 !important;
}
</style>

<style lang="scss" scoped>
@import "../../Drawer/drawer.scss";
.domain-footer {
  margin-top: 10px;
}
.middle-style {
  display: inline-block;
  padding: 0 10px;
}
</style>


