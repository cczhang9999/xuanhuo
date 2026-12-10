<template>
	<!-- 域名自动购买及自动配置流程:预案审批 -->
	<div class="drawer-body">
		<table class="table tr-bg">
			<tbody>
				<tr>
					<td class="td" width="80px">
						<span class="tag">*</span>{{form.approve.name}}
					</td>
					<td>
						<el-switch v-model="form.approve.value" active-text="是" inactive-text="否" >
						</el-switch>
					</td>
				</tr>
				<template v-if="form.approve.value === true">
					<tr>
						<td colspan="2" style="padding-top: 16px;">
							<el-radio-group v-model="form.prepareType.value" style="margin-bottom:15px">
								<el-radio :label="1">相同预备</el-radio>
								<el-radio :label="2">不同预备</el-radio>
							</el-radio-group>
							<el-input v-model="form.prepareText.value" style="margin-bottom: 8px;" type="textarea" :rows="20" :placeholder="form.prepareType.value === 1 ? `一行一条记录，内容用“空格”分隔。
示例：@ A 1.1.1.1 
* CNAME www.boce.com 60
提示：
· 填写顺序：主机记录 类型 记录值 TTL
· MX和线路不填，默认为“1”和“默认”` : `一行一条记录，内容用“空格”分隔。
示例：cdn.com @ A 1.1.1.1 
xyz.com * CNAME www.boce.com 60
提示：
· 填写顺序：域名 主机记录 类型 记录值 TTL
· MX和线路不填，默认为“1”和“默认”`"></el-input>
							<el-switch v-model="form.prepareCover.value" active-color="#0070cc" :active-value="1" inactive-color="#dcdfe6" :inactive-value="0" style="margin-top:10px;margin-bottom:10px"></el-switch>
							<span style="margin-left: 6px;color: #ea7a07;">开启表示覆盖重复的预备,关闭则不会覆盖</span>
						</td>
					</tr>
					<!-- <tr>
						<td class="td">{{form.prepareCover.name}}</td>
						<td>
							<el-switch v-model="form.prepareCover.value" active-color="#0070cc" :active-value="1" inactive-color="#dcdfe6" :inactive-value="0" style="margin-top:10px;margin-bottom:10px"></el-switch>
							<span style="margin-left: 6px;color: #ea7a07;">开启表示覆盖重复的预备,关闭则不会覆盖</span>
						</td>
					</tr> -->
				</template>
				<tr>
					<td class="td">{{form.remark.name}}</td>
					<td>
						<el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="备注" v-model="form.remark.value"></el-input>
					</td>
				</tr>
				</tbody>
		</table>
		<div class="domain-footer">
			<el-button size="small" type="primary" icon="el-icon-check" :disabled="load.sub" :loading="load.sub" @click="release">提 交</el-button>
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
			form: {
				approve: { id: 'approve', name: '是否同意', value: false },
				prepareType: { id: 'prepareType', name: '预备类型', value: 1 },
				prepareText: { id: 'prepareText', name: '预备内容', value: '' },
				prepareCover: { id: 'prepareCover', name: '是否覆盖', value: 0 },
				remark: { id: 'remark', name: '备注', value: '' }
			},
			load: {
				sub: false,
			},
		}
	},
	methods: {
		/** 提交审核 */
		release() {
			let pas = false;
			if (this.form.approve.value === true) {
				// 一些必要验证
				let txt = this.form.prepareText.value;
				txt = txt.trim();
				if (!txt) {
					this.$notify({
						title: "失败",
						message: "清输入预备内容",
						type: "warning",
						duration: 3500
					});
					return;
				}
				pas = true;
			}
			let that = this;
			let contValue = [{ status: this.nodeName }];
			for (let key in that.form) {
				if (!pas) {
					switch (key) {
					case 'prepareType':
					case 'prepareText':
					case 'prepareCover':
						continue;
					}
				}
				contValue.push(that.form[key]);
			}
			// console.log(` release contValue ... `, JSON.stringify(contValue));
			// return;
			that.load.sub = true;
			that.$post(that.baseURL + that.site.taskExecute + '/' + that.modelId, {
				params: JSON.stringify(contValue),
				uid: that.userId,
			}).then((res) => {
				if (res.code == 0) {
					that.$message.success(res.msg);
					that.load.sub = false;
					that.$emit('operating');
				} else {
					that.load.sub = false;
					that.$message.error(res.msg);
				}
			}).catch((err) => {
				that.$message.error(err);
			});
		},
	}
}
</script>

<style lang="scss" scoped>
@import "../../Drawer/drawer.scss";
.td-width {
	width: 170px;
}
.domain-footer {
	margin-top: 10px;
}
</style>