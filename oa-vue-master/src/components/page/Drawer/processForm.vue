<!-- 自定义流程发布模块，前端配置页面 2021-10-26 -->
<template>
	<div id="process-body">
		<!-- 头部 -->
		<div class="button-header">
			<el-button size="small" type="info" icon="el-icon-back" @click="bak">返 回</el-button>
			<el-button  size="small" type="primary" icon="el-icon-check" :loading="load.inReq" @click="release">发 布</el-button>
			<el-button size="small" type="primary" icon="el-icon-paperclip" @click="saveDraft">保存草稿</el-button>
		</div>
		<div class="table-main">
			<el-row :gutter="10">
				<el-col :span="12">
					<div class="table-main-left">
					<div class="table-main-header-title">{{header}}</div>

	<!-- <el-form > -->
					<table class="table tr-bg">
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
														<el-select class="dynamic-input" :style="dInfo.estl ? dInfo.estl : ''" v-model="formData[dInfo.id]" :placeholder="dInfo.holder ? dInfo.holder : ('请选择' + dInfo.name)" :class="{'multi-select': dInfo.multiple ? true : false}" :size="dInfo.size ? dInfo.size : ''" :multiple="(dInfo.multiple === undefined || typeof(dInfo.multiple) !== 'number') ? false : true" :multiple-limit="(dInfo.multiple === undefined || typeof(dInfo.multiple) !== 'number') ? 0 : dInfo.multiple" :disabled="dInfo.disabled ? true : false" @change="optionChange(dInfo)" :filterable="dInfo.filterable ? true : false">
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
	<!-- </el-form > -->
					</div>
				</el-col>
				<el-col :span="12" v-if="formInfo.hasUpFile"><!-- 存在通用上传操作 -->
					<div class="table-main-right">
					<table class="table table-width">
						<tbody>
							<tr class="tr">
							<td class="td title-width"><span v-if="formInfo.hasUpFile === 2" class="tag">*</span>{{form.upload.name}}</td>
							<td class="upload">
								<el-upload class="upload-demo" :headers="upAuthor" action="file/multiUpload" :auto-upload="false" :http-request="uploadFile" multiple :limit="10" ref="upload" :on-change="handleUploadChang" :on-remove="handleUploadRemove">
									<el-button slot="trigger" type="primary" size="small" :icon="uploadIcon"
									:disabled="uploadLoading">{{uploadText}}
									</el-button>
									<div class="trigger-tag">
									<el-alert title="请注意：文件名称不要使用英文逗号。" type="warning" show-icon :closable="false"></el-alert>
									</div>
								</el-upload>
							</td>
							</tr>
						</tbody>
					</table>
					</div>
					<template v-if="modelKey === 'projectRequirementReview'">
						<el-row :gutter="10" :style="{margin: '12px'}">
							<el-col :style="{color: '#DA1D21', fontSize: '24px', fontWeight: 'bold', textAlign: 'center'}">
							运维价值观<br /><br />保障业务稳定&nbsp;注重运维安全&nbsp;提高工作效率&nbsp;优化运维成本<br /><br />
							</el-col>
						</el-row>
					</template>
				</el-col>
				<el-col :span="12" v-if="formInfo.hasDownTemp" style="padding: 10px;"><!-- 存在模板上传下载 2022-04-28 -->
					<el-button type="primary" size="small" icon="el-icon-download" @click="downTemp(formInfo.hasDownTemp, formInfo.downName)">
						模板下载
					</el-button>
					<template v-if="formInfo.upTemp && (!formInfo.tempUpAuth || butAuths[formInfo.tempUpAuth])"><!-- 上传按钮 -->
						<el-upload style="display: inline-block;margin-left: 20px;" ref="upload_temp" action="" :auto-upload="true" :http-request="(res)=>{upTemp(formInfo.upTemp, res)}" :multiple="false" :limit="1" :show-file-list="false">
							<el-button slot="trigger" type="primary" size="small" icon="el-icon-upload2">
								模板上传
							</el-button>
						</el-upload>				
					</template>
				</el-col>
			</el-row>
			<el-dialog width="30%" title="温馨提示" :visible.sync="timeVisible" @close="timeVisible=false" center>
			<div class="align-center">
				请合理指定期望完成时间，上线时间以运维处理人员指定的预计时间为准。如果事情重要，可联系运维商定时间。
			</div>
			</el-dialog>
		</div>
	</div>
</template>

<script>
import { parseTime } from "@/utils/validate";
import E from "wangeditor";
import processData from '../processPageData';

export default {
	props: {
		reboot: Boolean,
		pageType: String, // 页面类型 add 2021-12-19
		theTitle: String,
		modelKey: String,
		modelId: String,
		processInstanceid: String, // 针对编辑 add 2021-12-20
		draftId: String,
		formKey: String,
		detail: String,
		userId: String,
		header: String,
	},
	data() {
		return {
			upAuthor: { // 独立上传相关 2021-11-19
				header: { // 请求头信息
					Authorization: '',
				},
			}, // upAuthor 
			butAuths: {}, // 用户按钮权限 2022-04-28
			// iTime: null,
			timeVisible: false,
			uploadText: "选取文件",
			uploadIcon: "el-icon-paperclip",
			uploadLoading: false,
			load: {
				inReq: false, // 是否请求中 2021-10-26
			},
			formData: { // 实际关联的表单数据，必须存在
			}, // formData
			formInfo: {
			}, // formInfo
			form: {
				upload: { id: 'upload', name: '附件上传', files: [] },
			}
		};
	}, // data
	mounted() {
		// console.log('mounted ... ', this);
		const modelKey = this.modelKey;
		const formKey = this.formKey;
		if (!processData || !processData[modelKey] || !processData[modelKey][formKey]) {
			return;
		}
		let userData = JSON.parse(sessionStorage.getItem('user'));
		let butsAuth = userData.buttons;
		let butAuths = {};
		if (butsAuth && butsAuth.length) {
			butsAuth.forEach((d)=>{
				if (d.code) {
					butAuths[d.code] = true;
				}
			});
		}
		// console.log(` butAuths ... `, butAuths);
		this.butAuths = butAuths;
		const formInfo = { ...processData[modelKey][formKey] };
		let token = sessionStorage.getItem("token");
		let header = {
			Authorization: "bearer " + token,
		};
		this.upAuthor = {...header};
		formInfo.vueThis = this;
		let formData = this.formData;
		let formDict = {}; // 表单对象字典，为了方便直接定位 2021-11-16
		let hasFt = false;
		let showData = formInfo.showData;
		let formLayout = {
			col: 2,
		};
		let maxEleCou = 1;
		// 一次遍历得到初级数据
		for (let ind in showData) {
			let eleCou = showData[ind].length;
			if (eleCou * 2 > formLayout.col) {
				formLayout.col = eleCou * 2;
				maxEleCou = eleCou;
			}
		}
		// 二次遍历，将一些数据写入数据，降低界面运算
		for (let rInd in showData) {
			let rInfo = showData[rInd];
			let eleCou = rInfo.length;
			let cCou = maxEleCou;
			for (let dInd in rInfo) {
				let dInfo = rInfo[dInd];
				if (dInfo && dInfo.id) { //  add 2021-11-16
					formDict[dInfo.id] = dInfo;
				}
				if (dInfo.type === 'subFormStart' || dInfo.type === 'subFormEnd') {
					// 特殊的子表单
					dInfo.col = maxEleCou * 2;
				} else if (dInd >= (eleCou - 1)) {
					dInfo.col = 1 + (cCou - 1) * 2;
				} else {
					dInfo.col = 1;
					cCou--;
				}
				// if (dInfo.val !== undefined) {
				if (!formData[dInfo.id] && (dInfo.val !== undefined && dInfo.val !== '')) {
					// formData[dInfo.id] = dInfo.val;
					this.$set(formData, dInfo.id, dInfo.val);
					// console.log(` >>[${dInfo.id}]>> v[${JSON.stringify(dInfo.val)}] ... ` , JSON.stringify(dInfo));
				}
				// }
				if (dInfo.type === 'upload') {
					// formData[dInfo.id] = [];
					this.$set(formData, dInfo.id, []);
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
		this.formDict = formDict; // 表单对象字典 add 2021-11-16
		if (this.detail) { // 2021-11-20
			// console.log(' .. this.detail ..', this.detail);
			let details = JSON.parse(this.detail);
			this.initFormData(formData, details);
			// console.log(' .. formData ..', formData);
			// console.log(' .. this.formData ..', this.formData);
		}
		if (hasFt) {
			// upUrl: this.baseURL + this.site.process.multiUpload,
			formInfo.fulltextConf = { // 富文本相关
				upAuthor: { ...header },
				baseUrl: this.baseURL,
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
		this.formInfo = formInfo;
		this.formData = formData;
	}, // mounted
	beforeDestroy() {
		console.log('in  beforeDestroy ...');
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
		 * 初始化表单数据
		 * add 2021-11-20
		 */
		initFormData(formData, details) {
			let hasTit = false; // add 2021-12-19
			for (let dInd in details) {
				let det = details[dInd];
				if (det.tp === 'subForm' || det.tp === 'subFormStart') {
					// 是子表单
					if (det.value && det.value.length) {
						this.initFormData(formData, det.value);
					}
				} else {
					if (det.id === 'title') {
						hasTit = true;
					}
					if (det.value !== undefined && det.value !== '') {
						this.$set(formData, det.id, det.value);
						let dict = this.formDict[det.id];
						if (dict && dict.disabled) {
							dict.disabled = false;
						}
					}
				}
			}
			if (this.theTitle && !hasTit) { // add 2021-12-19
				this.$set(formData, 'title', this.theTitle);
			}
		}, // initFormData
		/**
		 * 变更选项代理
		 * add 2021-10-27
		 */
		optionChange(dInfo) {
			// console.log('optionChange ... ', dInfo);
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
		 * add 2021-10-27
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
		* 后退
		 * add 2021-10-26
		*/
		bak() {
			// console.log(' bak ... ');
			this.$emit('refresh');
		}, // bak
		/**
		 * 发布
		 * add 2021-10-26
		 */
		release() {
			// console.log(` release [${this.pageType }] ... `, this);
			let that = this;
			let path = that.site.taskStart + "/" + that.modelId;
			if (this.pageType === 'edit') { // add 2021-12-19
				// 是再编辑，需要先进行一些验证
				path = that.site.process.edit;
			}

			let title = '';
			if (!this.formData.title) {
				that.$message.warning('请输入流程标题');
				return;
			} else {
				title = this.formData.title;
			}
			let contValue = that.getFormData();
			if (!contValue) {
				// 存在问题数据 
				return;
			}
			let keyWord = undefined;
			if (contValue.length) {
				let tryEle = contValue[contValue.lenght - 1];
				if (tryEle && tryEle.id === 'req_keyword') {
					contValue.pop();
					keyWord = tryEle.value;
				}
			}
			// console.log(' contValue ... ', JSON.stringify(contValue));
			that.disabled = true;
			that.$post(that.baseURL + path, {
				detail: JSON.stringify([contValue]),
				keyWord: keyWord, // 2022-05-19
				type: that.modelKey,
				userId: that.userId,
				title: title,
				// 草稿ID
				draftId: that.draftId,
				processInstanceId: that.processInstanceid, // 编辑相关 2021-12-20
			}).then((res) => {
				if (res.code == 0) {
					that.$message.success(res.msg);
					that.disabled = false;
					that.$emit('jump');
				} else {
					that.disabled = false;
					that.$message.error(res.msg);
				}
			}).catch((err) => {
				that.$message.error(err);
			});
		}, // release
		/**
		 * 保存草稿
		 * add 2021-10-26
		 */
		saveDraft() {
			console.log(' saveDraft ... ');
			let that = this;
			let title = '';
			// if (!this.formData.title) {
			// 	that.$message.warning('请输入流程标题');
			// 	return;
			// } else {
			title = this.formData.title;
			// }
			let contValue = that.getFormData(true);
			if (contValue.length) {
				let tryEle = contValue[contValue.lenght - 1];
				if (tryEle && tryEle.id === 'req_keyword') {
					contValue.pop();
				}
			}
			let formData = new FormData();
			formData.append('title', title);
			formData.append('processDefinitionId', that.modelId);
			formData.append('formKey', that.formKey);
			formData.append('modelKey', that.modelKey);
			formData.append('userId', that.userId);
			formData.append('detail', JSON.stringify(contValue));
			that.$putFormData(that.baseURL + that.site.addDraftProcess, formData).then((res) => {
			if (res.code == 0) {
				that.$message.success('保存草稿成功! 请稍后在草稿箱查看编辑。');
			} else {
				that.$message.error(res.msg);
			}
			}).catch((err) => {
			  that.$message.error(err);
			});
		},// saveDraft
		/**
		 * 得到提交用数据
		 * add 2021-10-26
		 */
		getFormData (noValid) {
			// console.log(' getFormData ... ');
			let that = this;
			let fData = [{status: that.formInfo.nodeTit}];
			let keyWord = '';
			let oldData = undefined;
			// let noUpload = that.formInfo.noUpload ? true : false;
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
							if (sd.isKeyWord) { // 是keyword 2022-05-18
								let kVal = that.formData[sd.id];
								if (kVal) {
									if (keyWord) {
										keyWord += '、';
									}
									if (Array.isArray(kVal)) {
										keyWord += kVal.join('、');
									} else {
										keyWord += kVal;
									}
								}
							}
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
								// if (sd.name === '项目' && sd.id === 'project') {
								// 	// 特殊独立处理 with haaland 可能获取不到 2024-05-23
								// 	fData.push({
								// 		id: sd.id,
								// 		name: sd.name,
								// 		value: sd.val,
								// 	});
								// } else {
									fData.push({
										id: sd.id,
										name: sd.name,
										tp: sd.type,
										value: sd.val,
									});
								// }
								// fData.push({
								// 	id: sd.id,
								// 	name: sd.name,
								// 	tp: sd.type, // add 2021-11-17
								// 	value: sd.val,
								// });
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
					// 	// noUpload = true;
					// 	// FIXME:
					// 	let files = that.formData[sd.id];
					// 	if (!files.length) {
					// 		if (sd.required) {
					// 			that.$message.warning('还请上传文件' + sd.name);
					// 			return;
					// 		}
					// 	}
					// 	// FIXME:
					// 	let fs = [];
					// 	let vs = [];
					// 	files.forEach((f)=>{
					// 		if (f.name && f.url) {
					// 			fs.push({
					// 				value: f.name,
					// 				link: f.url,
					// 			});
					// 			vs.push(f.name);
					// 		}
					// 	});
					// 	fData.push({
					// 		id: sd.id,
					// 		name: sd.name,
					// 		tp: sd.type,
					// 		files: values,
					// 		value: vs,
					// 	});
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
			// 对上传文件处理
			if (this.form && this.form.upload) {
				if (this.formInfo.hasUpFile === 2) {
					if (!this.form.upload.files || !this.form.upload.files.length) {
						that.$message.warning('还请上传必要附件');
						return;
					} else {
						fData.push(this.form.upload);
					}
				} else if (this.formInfo.hasUpFile === 1) {
					fData.push(this.form.upload);
				}
			}
			if (keyWord) {
				fData.push({
					id: 'req_keyword',
					value: keyWord,
				});
			}
			return fData;
		}, // methods.getFormData

		// 独立的上传文件
		handleUpload() {
			// console.log(' handleUpload ... ');
			let self = this;
			self.uploadLoading = true;
			self.uploadText = '上传中...';
			self.uploadIcon = 'el-icon-loading';
			self.fileData = new FormData();
			self.$refs.upload.submit();

			let fileRun = true;
			let fileList = self.fileData.getAll('file');
			fileList.forEach(item => {
				if (/.*[,].*/.test(item.name)) {
					fileRun = false;
				}
			});
			if (!fileRun) {
				this.$message.warning('请注意：文件名称不要使用英文逗号，请在上传列表中删除，修改名称后重新上传。');
				return;
			}

			let config = {
				headers: {
					'Content-Type': 'multipart/form-data'
				}
			};
			self.$postUpload(self.baseURL + self.site.multiUpload, self.fileData, config).then((res) => {
			if (res.code == 0) {
				let data = res.object;
				if (data.length != 0) {
					self.form.upload.files = [];
					for (let i = 0; i < data.length; i++) {
						if (data[i].result) {
							self.$message.error(data[i].result + '，请在上传列表中删除后尝试重新上传或联系管理员。');
						} else {
							self.form.upload.files.push({ value: data[i].fileName, link: data[i].filePath });
							setTimeout(() => {
								self.$message.success("上传文件成功" + '：' + data[i].fileName);
							}, 500);
						}
					}
					self.uploadText = '选取文件';
					self.uploadIcon = 'el-icon-paperclip';
					self.uploadLoading = false;
				} else {
					self.form.upload.files = [];
					self.$message.info("上传0个文件");
					self.uploadText = '选取文件';
					self.uploadIcon = 'el-icon-paperclip';
					self.uploadLoading = false;
				}
			} else {
				self.$message.error(res.msg);
			}
			});
		},
		uploadFile(file) {
			console.log(' uploadFile ... ');
			this.fileData.append('file', file.file);
		},
		handleUploadChang(file) {
			console.log(' handleUploadChang ... ');
			clearTimeout(this.iTime);
			this.iTime = setTimeout(this.handleUpload, 500);
		},
		handleUploadRemove(file, fileList) {
			console.log(' handleUploadRemove ... ');
			this.handleUpload();
		},
		/**
		 * 下载模板
		 * 2022-04-28
		 */
		downTemp(tempCode, downName) {
			const self = this;
			const url = self.baseURL + self.site.process.downloadTemp + tempCode;
			self.$getdown(url).then((res)=>{
				// console.log('a', res);
				let filename = downName ? downName : '模板';
				let eleLink = document.createElement('a');
				eleLink.download = filename;
				eleLink.style.display = 'none';
				// 字符内容转变成blob地址
				let blob = new Blob([res]);
				eleLink.href = URL.createObjectURL(blob);
				document.body.appendChild(eleLink);
				eleLink.click();
				document.body.removeChild(eleLink);
			}).catch(()=>{
				self.$message.warning('模板下载失败');
			});
		}, // 
		/**
		 * 上传模板
		 * 2022-04-28
		 */
		upTemp(tempCode, res) {
			let file = res.file;
			const self = this;
			const url = self.baseURL + self.site.ImportUploadIdc + '/' + tempCode;
			let fData = new FormData();
			fData.append('file', file);
			let config = {
				headers: {
					'Content-Type': 'multipart/form-data'
				}
			};
			self.$postUpload(url, fData, config).then((res) => {
				// console.log('reqUpload bak ... ', res);
				if (res.object) {
					self.$message.success(`模板上传成功...`);
				}
				// console.log(` . upload_temp 1 ...`, self.$refs['upload_temp']);
				let refFs = self.$refs['upload_temp'].uploadFiles;
				if (refFs && refFs.length) {
					refFs.splice(0, refFs.length);
				}
				// console.log(` . upload_temp 11 ...`, self.$refs['upload_temp']);
			}).catch((e)=>{
				self.$message.warning(`模板上传失败${e.message ? (':' + e.message) : '...'}`);
				// console.log(` . upload_temp 2 ...`, e, self.$refs['upload_temp']);
				let refFs = self.$refs['upload_temp'].uploadFiles;
				if (refFs && refFs.length) {
					refFs.splice(0, refFs.length);
				}
				// console.log(` . upload_temp 22 ...`, self.$refs['upload_temp']);
			});

		}, // 
	},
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
@import "./drawer.scss";
</style>


