<template>
	<div class="drawer-body">
		<!-- 域名自动购买及自动配置流程：验收 2023-09-20 -->
		<table class="table child tr-bg">
			<tbody>
				<tr>
					<td class="td td-width"><span class="tag">*</span>{{fData.isManualReview.name}}</td>
					<td>
						<el-radio-group v-model="fData.isManualReview.vid" @change="changeManualReview">
							<el-radio :label="true">已审核</el-radio>
							<el-radio :label="false">否</el-radio>
						</el-radio-group>
					</td>
				</tr>
				<tr>
					<td class="td td-width">{{fData.remark.name}}</td>
					<td>
						<el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="备注" v-model="fData.remark.value"></el-input>
					</td>
				</tr>
			</tbody>
		</table>
		<div class="domain-footer">
			<template v-if="fData.isManualReview.vid === ''">
				<el-tooltip effect="dark" :content="`请先选择：${fData.isManualReview.name}`" placement="top">
					<el-button size="small" type="primary" icon="el-icon-check">提 交</el-button>
				</el-tooltip>
			</template>
			<template v-else>
				<el-popconfirm :title="`您选择的是：${fData.isManualReview.value}，请再次确认后提交！`" confirm-button-text='提交' cancel-button-text='取消' @confirm="release">
					<el-button slot="reference" size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled">提 交</el-button>
				</el-popconfirm>
			</template>
		</div>
	</div>
</template>

<script>
export default {
	props: {
		detail: Array,
		nodeName: String,
		modelKey: String,
		modelId: String,
		userId: String
	},
	data() {
		return {
			disabled: false,
			fData: {
				isManualReview: { id: 'isManualReview', name: '是否已人工审核', value: '', vid: '', },
				remark: { id: 'remark', name: '备注', value: '' },
			},
		}
	},
	// created() {
	// 	console.log(` created ... `);
	// },
	// mounted() {
	// 	console.log(` mounted ... `);
	// },
	methods: {
		changeManualReview() {
			if (this.fData.isManualReview.vid === true) {
				this.fData.isManualReview.value = '已审核';
			} else if (this.fData.isManualReview.vid === false) {
				this.fData.isManualReview.value = '否';
			} else {
				this.fData.isManualReview.value = '';
			}
		}, // changeManualReview
		/** 提交审核 */
		release() {
			let that = this;
			that.disabled = true;
			let params = JSON.parse(JSON.stringify(that.fData));
			let contValue = [{ status: this.nodeName }];
			for (let k in params) {
				contValue.push(params[k]);
			}

			// console.log(` release contValue ... `, contValue);
			// return;

			that.$post(that.baseURL + that.site.taskExecute + "/" + that.modelId, {
				params: JSON.stringify(contValue),
				uid: that.userId,
			}).then((res) => {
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
		},
	},
}
</script>

<style lang="scss" scoped>
@import "../../Drawer/drawer.scss";
.td-width {
	width: 140px;
}
.domain-footer {
	margin-top: 10px;
}
</style>
