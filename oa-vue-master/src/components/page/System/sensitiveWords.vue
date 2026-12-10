<template>
	<div class="content-main">
		<el-tabs v-model="activeName" class="demo-tabs">
			<el-tab-pane label="旧版" :name="'a'">
				<div class="filter-container card-search">
					<el-row :gutter="24">
						<el-button style="margin-left: 24px" class="filter-item" size="mini" type="primary"
							icon="el-icon-plus" @click="readyAddWord">
							新增环境
						</el-button>
					</el-row>
				</div>

				<el-table :data="data.list" :header-cell-style="tableBgColor" size="medium" v-loading="load.list"
					element-loading-text="拼命加载中。。。。。。" stripe border>
					<el-table-column prop="sensitiveWord" label="敏感词" min-width="120px"></el-table-column>
					<el-table-column prop="replaceWord" label="替换词" min-width="120px"></el-table-column>
					<el-table-column prop="remark" align="center" label="备注" min-width="48px"></el-table-column>
					<el-table-column prop="updateTime" align="center" label="更新时间" width="100px"></el-table-column>
					<el-table-column prop="updateUser" align="center" label="修改人" width="100px"></el-table-column>
					<el-table-column label="操作" align="center" width="220px">
						<template slot-scope="scope">
							<el-button style="color: #00adb5" size="mini" type="text" icon="el-icon-edit"
								@click="readyUpdWord(scope.row)">编辑</el-button>
							<el-button style="color: #00adb5" size="mini" type="text" icon="el-icon-document"
								@click="readyInfoWord(scope.row)">详情</el-button>
							<el-popconfirm :title="`确定删除当前敏感词？`" confirm-button-text="删除" @confirm="delWord(scope.row)">
								<el-button slot="reference" style="margin-left: 10px;color: #e6a23c" size="mini"
									type="text" icon="el-icon-delete" :disabled="load.list">
									删除
								</el-button>
							</el-popconfirm>
						</template>
					</el-table-column>
				</el-table>
				<footer class="footer clearfix">
					<div class="pagination">
						<el-pagination :total="page.total" :page-sizes="[10, 15, 20, 25]" :page-size="page.size"
							layout="total, sizes, prev, pager, next, jumper" @size-change="changeSize"
							@current-change="changePage" background>
						</el-pagination>
					</div>
				</footer>

				<!-- 添加、修改敏感词 -->
				<el-dialog :visible.sync="dlg.add" width="640px" :close-on-click-modal="false" v-dialogDrag>
					<template slot="title">
						<div>
							<template v-if="fData.isAdd">
								<i class="el-icon-plus" /><span>新增敏感词</span>
							</template>
							<template v-else>
								<i class="el-icon-edit" /><span>编辑敏感词</span>
							</template>
						</div>
					</template>
					<el-form ref="dataForm" :model="fData" :rules="rules" label-position="right" label-width="80px">
						<el-form-item prop="sensitiveWord" label="敏感词" size="mini">
							<el-input v-model="fData.sensitiveWord" type="textarea" :rows="4" placeholder="请输入敏感词">
							</el-input>
						</el-form-item>
						<el-form-item prop="replaceWord" label="替换词" size="mini">
							<el-input v-model="fData.replaceWord" type="textarea" :rows="4" placeholder="请输入替换词">
							</el-input>
						</el-form-item>
						<el-form-item prop="remark" label="备注" size="mini">
							<el-input v-model="fData.remark" type="textarea" :rows="2" placeholder="请输入备注">
							</el-input>
						</el-form-item>
					</el-form>
					<div slot="footer" class="dialog-footer">
						<el-button size="mini" @click="dlg.add = false">取&nbsp;&nbsp;消</el-button>
						<el-button v-if="fData.isAdd" size="mini" type="primary" icon="el-icon-check"
							:disabled="load.add" @click="addWord()">创&nbsp;&nbsp;建</el-button>
						<el-button v-else size="mini" type="primary" icon="el-icon-check" :disabled="load.add"
							@click="updWord()">更&nbsp;&nbsp;新</el-button>
					</div>
				</el-dialog>

				<!-- 显示敏感词 -->
				<el-dialog :visible.sync="dlg.info" width="640px" :close-on-click-modal="false" v-dialogDrag>
					<template slot="title">
						<div>
							<i class="el-icon-document" /><span>敏感词信息</span>
						</div>
					</template>
					<el-form ref="dataForm" :model="fData" label-position="right" label-width="80px">
						<el-form-item prop="sensitiveWord" label="敏感词" size="mini">
							<el-input v-model="fData.sensitiveWord" type="textarea" :rows="4" readonly>
							</el-input>
						</el-form-item>
						<el-form-item prop="replaceWord" label="替换词" size="mini">
							<el-input v-model="fData.replaceWord" type="textarea" :rows="4" readonly>
							</el-input>
						</el-form-item>
						<el-form-item prop="key" label="私钥" size="mini">
							<el-input v-model="fData.key" type="textarea" :rows="4" placeholder="请输入私钥">
							</el-input>
						</el-form-item>
					</el-form>
					<div slot="footer" class="dialog-footer">
						<el-button size="mini" @click="dlg.info = false">{{ fData.shInfo ? '取 消' : '关 闭' }}</el-button>
						<el-button v-if="fData.shInfo" size="mini" type="primary" icon="el-icon-check"
							:disabled="load.add" @click="infoWord()">显&nbsp;&nbsp;示</el-button>
					</div>
				</el-dialog>

			</el-tab-pane>
			<el-tab-pane label="新版" :name="'b'">
				<iframe v-if="NODE_ENV" class="iframe"
					src="https://flow-control-uat.zfit888.com/#/oa/sensitiveWords"></iframe>
				<iframe v-else class="iframe" :src="urlSrc"></iframe>
			</el-tab-pane>
		</el-tabs>
	</div>
</template>

<script>
import style from "@/styles/variables.scss";
import { getHost } from '@/utils/host'

export default {
	data: function () {
		return {
			urlSrc: `https://flow-control.${getHost()}.com/#/oa/sensitiveWords`,
			activeName: 'b',
			NODE_ENV: process.env.NODE_ENV != 'production' ? true : false,
			tableBgColor: {
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			data: {
				list: [],
			},
			page: {
				page: 1,
				size: 10,
				total: 0,
			},
			fData: {
				isAdd: false, // 是否创建
				shInfo: true, // 是否显示信息
				id: 0,
				sensitiveWord: '',
				replaceWord: '',
				oldSensitiveWord: '', // 2023-05-19
				oldReplaceWord: '', // 2023-05-19
				remark: '',
				key: '',
			}, // 表单数据
			load: {
				list: false,
				add: false,
			}, // 加载
			dlg: {
				add: false,
				info: false,
			}, // 弹窗
			rules: {
				sensitiveWord: [
					{ required: true, message: '请输入敏感词', trigger: 'blur' }
				],
				replaceWord: [
					{ required: true, message: '请输入替换词', trigger: 'blur' }
				],
			},
		}
	},
	mounted() {
		console.log(` sensitive word mounted`);
		this.getData();
	},
	methods: {
		getData() {
			let that = this
			const url = that.baseURL + that.site.sensword.list;
			const params = {
				page: that.page.page,
				size: that.page.size,
			};
			that.load.list = true;
			that.$get(url, params).then(res => {
				console.log(` bak [${url}] ... `, res);
				that.load.list = false;
				let datas = [];
				let tot = 0;
				if (res.code === 0) {
					if (res.object) {
						if (res.object.content) {
							datas = res.object.content;
						}
						tot = res.object.totalElements;
					}
				}
				that.page.total = tot;
				that.data.list = datas;
			}).catch(error => {
				that.load.list = false;
			})
		},

		// 翻页
		changePage(val) {
			this.page.page = val;
			this.getData()
		},
		changeSize(val) {
			this.page.size = val;
			this.getData();
		},

		readyAddWord() {
			this.fData = {
				isAdd: true,
				sensitiveWord: '',
				replaceWord: '',
				remark: '',
			}
			this.dlg.add = true;
		}, // readyAddWord
		readyUpdWord(data) {
			this.fData = {
				isAdd: false,
				id: data.id,
				// sensitiveWord: data.sensitiveWord,
				// replaceWord: data.replaceWord,
				sensitiveWord: data.sensitiveWord,
				replaceWord: data.replaceWord,
				oldSensitiveWord: data.sensitiveWord, // 2023-05-19
				oldReplaceWord: data.replaceWord, // 2023-05-19
				remark: data.remark,
			}
			this.dlg.add = true;
		}, // readyUpdWord
		readyInfoWord(data) {
			this.fData = {
				shInfo: true,
				id: data.id,
				sensitiveWord: data.sensitiveWord,
				replaceWord: data.replaceWord,
				remark: data.remark,
				key: '',
			}
			this.dlg.info = true;
		}, // readyInfoWord

		addWord() {
			const that = this;
			this.$refs["dataForm"].validate((valid) => {
				if (valid) {
					that.load.add = true;
					const url = that.baseURL + that.site.sensword.add;
					const params = {
						sensitiveWord: that.fData.sensitiveWord,
						replaceWord: that.fData.replaceWord,
						remark: that.fData.remark,
					};
					that.$post(url, params).then((res) => {
						console.log(` addWord bak ... `, res);
						that.load.add = false;
						if (res.code === 0) {
							that.getData();
							that.$notify({
								title: "成功",
								message: res.msg,
								type: "success",
								duration: 3500,
							});
							that.dlg.add = false;
						} else {
							that.$notify({
								title: "失败",
								message: res.msg,
								type: "error",
								duration: 3500,
							});
						}
					}).catch((err) => {
						that.load.add = false;
					});
				}
			});
		}, // addWord
		updWord() {
			const that = this;
			this.$refs["dataForm"].validate((valid) => {
				if (valid) {
					that.load.add = true;
					const url = that.baseURL + that.site.sensword.upd;
					const params = {
						id: that.fData.id,
						// sensitiveWord: that.fData.sensitiveWord,
						// replaceWord: that.fData.replaceWord,
						remark: that.fData.remark,
					};
					if (that.fData.oldSensitiveWord.trim() !== that.fData.sensitiveWord.trim()) {
						params.sensitiveWord = that.fData.sensitiveWord.trim();
					}
					if (that.fData.oldReplaceWord.trim() !== that.fData.replaceWord.trim()) {
						params.replaceWord = that.fData.replaceWord.trim();
					}
					that.$post(url, params).then((res) => {
						console.log(` updWord [${that.fData.id}] bak ... `, res);
						that.load.add = false;
						if (res.code === 0) {
							that.getData();
							that.$notify({
								title: "成功",
								message: res.msg,
								type: "success",
								duration: 3500,
							});
							that.dlg.add = false;
						} else {
							that.$notify({
								title: "失败",
								message: res.msg,
								type: "error",
								duration: 3500,
							});
						}
					}).catch((err) => {
						debugger
						that.load.add = false;
					});
				}
			});
		}, // updWord
		delWord(data) {
			console.log(` in delWord ...`);
			const that = this;
			that.load.list = true;
			const url = that.baseURL + that.site.sensword.del + data.id;
			that.$delete(url).then((res) => {
				console.log(` delWord [${data.id}] bak ... `, res);
				that.load.list = false;
				if (res.code === 0) {
					that.getData();
					that.$notify({
						title: "成功",
						message: res.msg,
						type: "success",
						duration: 3500,
					});
				} else {
					that.$notify({
						title: "失败",
						message: res.msg,
						type: "error",
						duration: 3500,
					});
				}
			}).catch((err) => {
				that.load.list = false;
			});
		}, // delWord

		infoWord() {
			console.log(` info word ... `);
			// tst key: MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCzCe4jrJwtdwkVU/iTuqrnKbAwLK5zZa1yYDVHKrQjx8c9AFl27xicN3e8wrFZo2RCSW7QdnmixRAmo8+ePxzivc1yOMsttzurKrAitIl0Uv7/9l/+pjhtREQ1l6EChsZ+ZIjE0SFt0Wks2jwbw2NIrfEqyLApmsW/nREZeHuoawIDAQAB
			let key = this.fData.key;
			if (!key || !(key = key.trim())) {
				that.$notify({
					message: '请填写私钥',
					type: "error",
					duration: 3500,
				});
				return;
			}
			const that = this;
			that.load.add = true;
			const url = that.baseURL + that.site.sensword.info;
			const params = {
				id: that.fData.id,
				key: key,
			};
			that.$post(url, params).then((res) => {
				console.log(` info [${that.fData.id}] bak ... `, res);
				that.load.add = false;
				if (res.code === 0) {
					if (res.object) {
						that.fData.shInfo = false;
						that.$notify({
							title: "成功",
							message: res.msg,
							type: "success",
							duration: 3500,
						});
						that.fData.sensitiveWord = res.object.sensitiveWord;
						that.fData.replaceWord = res.object.replaceWord;
					}
				} else {
					that.$notify({
						title: "失败",
						message: res.msg,
						type: "error",
						duration: 3500,
					});
				}
			}).catch((err) => {
				debugger
				that.load.add = false;
			});
		}, // infoWord
	},
}
</script>
<style lang="scss" scoped>
// @import "../Process/process.scss";
.dialog-table {
	width: 100%;
	margin-top: 10px;
	border-collapse: collapse;

	&-td {
		padding: 10px;
		text-align: center;
		border: 1px solid #dfe6ec;
	}
}

.iframe {
	width: 100%;
	height: 700px;
}

.content-main {
	overflow: auto;
}
</style>