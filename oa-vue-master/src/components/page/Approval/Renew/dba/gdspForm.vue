<template>
  <div class="drawer-body">
    <table class="table tr-bg">
      <tbody>
			<template v-for="(sd, ind) in showData">
				<tr v-if="sd.type === 'show'" :key="ind" :style="(sd.rstl ? sd.rstl : '')">
					<td class="td" :style="(sd.tstl ? sd.tstl : '')">{{ sd.name }}</td>
					<td :style="(sd.vstl ? sd.vstl : '')">
						{{ (allDetail && allDetail[sd.id]) ? allDetail[sd.id].value : "-" }}
					</td>
				</tr>
				<tr v-else-if="sd.type === 'switch'" :key="ind" :style="(sd.rstl ? sd.rstl : '')">
					<td class="td" :style="(sd.tstl ? sd.tstl : '')"><span v-if="sd.required" class="tag">*</span>{{sd.name}}</td>
					<td :style="(sd.vstl ? sd.vstl : '')">
						<el-switch v-model="formData[sd.id]" active-text="是" inactive-text="否"></el-switch>
					</td>
				</tr>
				<tr v-else-if="sd.type === 'textarea'" :key="ind" :style="(sd.rstl ? sd.rstl : '')">
					<td class="td" :style="(sd.tstl ? sd.tstl : '')"><span v-if="sd.required" class="tag">*</span>{{sd.name}}</td>
					<td :style="(sd.vstl ? sd.vstl : '')">
						<el-input type="textarea" :autosize="{ minRows: sd.minRows ? sd.minRows : 2 }" :placeholder="sd.holder ? sd.holder : ('请输入' + sd.name)" v-model="formData[sd.id]" :value="sd.val">
						</el-input>
					</td>
				</tr>
				<tr v-else-if="sd.type === 'datetime'" :key="ind" :style="(sd.rstl ? sd.rstl : '')">
					<td class="td" :style="(sd.tstl ? sd.tstl : '')"><span v-if="sd.required" class="tag">*</span>{{sd.name}}</td>
					<td :style="(sd.vstl ? sd.vstl : '')">
						<el-date-picker type="datetime" class="select-width" v-model="formData[sd.id]" size="small" :picker-options="sd.expireTime" :placeholder="sd.holder ? sd.holder : ('请选择' + sd.name)" align="right" :clearable="false" :editable="false" @change="handleTime(formData[sd.id], sd.id)">
						</el-date-picker>
					</td>
				</tr>
			</template>
      </tbody>
    </table>
    <div class="domain-footer">
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled" @click="readyRelease">提 交</el-button>
    </div>
  </div>
</template>

<script>
import { parseTime } from "@/utils/validate";
export default {
	props: {
		detail: Array,
		nodeName: String,
		modelKey: String,
		modelId: String,
		userId: String,
		allDetail: Object,
	},
	data() {
		return {
			disabled: false,
			nodeTit: 'DBA组确认节点',
			showData: [{ // 显示用数据集合 2021-10-18
				id: 'approve',
				name: '是否处理',
				type: 'switch', // 显示类型：switch，是否
				val: false, // 显示用初始值
				required: true, // 是否必须
			},
			{
				id: 'reason',
				name: '处理意见',
				type: 'textarea', // 显示类型：textarea，大文本
				maxlen: 1000, // 针对文本的长度限制
				val: '', // 显示用初始值
				holder: '', // 空内容显示
				required: true, // 是否必须
				minRows: 0, // 针对textarea默认高度
			},
			{
				id: 'assign',
				name: '是否指派',
				type: 'switch', // 显示类型：switch，是否
				val: false, // 显示用初始值
				required: true, // 是否必须
			},
			{
				id: 'dateTime',
				name: '预计完成时间',
				type: 'datetime', // 显示类型：switch，是否
				val: '', // 显示用初始值
				required: true, // 是否必须
				expireTime: {
					disabledDate(date) {
						return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
					}
				}
			},], // showData
			formData: { // 表单提交用数据集合 2021-10-18
			}, // formData
		};
	}, // data
	methods: {
		/**
		 * 变更期望完成时间
		 * add 2021-10-18
		 */
		handleTime(value, id) {
			this.formData[id] = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
		},
		/**
		 * 预提交
		 * add 2021-10-18
		 */
		readyRelease() {
			let that = this;
			if (!that.formData.approve) {
    			that.$confirm('当前审批节点，您选择不同意，即审批不通过。', '请再次确认：', {
					confirmButtonText: '不同意',
					cancelButtonText: '再看看',
					type: 'warning',
				}).then(() => {
					that.overRelease();
				})
			} else {
				that.release();
			}
		}, // methods.readyRelease

		/** 
		 * 提交非通过审核
		 * add 2021-10-20
		 */
		overRelease () {
			let that = this;
			let fData = [{status: that.nodeTit}];
			for (let ind in that.showData) {
				let sd = that.showData[ind];
				if (sd.type === "show") {
					// 单纯的显示，不处理
					continue;
				}
				// 没有默认值，且非必须
				fData.push({
					id: sd.id,
					name: sd.name,
					value: that.formData[sd.id] !== undefined ? that.formData[sd.id] : (sd.val !== undefined ? sd.val : ''),
				});
			}
			// console.log(JSON.stringify(fData));
			// return;
			const pUrl = that.baseURL + that.site.taskExecute + "/" + that.modelId;
			that.$post(pUrl, {
				params: JSON.stringify(fData),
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
		},
		
		/** 
		 * 提交审核
		 * add 2021-10-18
		 */
		release() {
			let that = this;
			let fData = [{status: that.nodeTit}];
			// console.log(' in release ...');
			// console.log(JSON.stringify(this.formData));
			for (let ind in that.showData) {
				let sd = that.showData[ind];
				if (sd.type === "show") {
					// 单纯的显示，不处理
					continue;
				}
				if (that.formData[sd.id] !== undefined) {
					if (sd.required && that.formData[sd.id] === '') {
						if (sd.type === 'switch') {
							// 特殊情况
							fData.push({
								id: sd.id,
								name: sd.name,
								value: sd.val ? sd.val : false,
							});
							continue;
						} else {
							that.$message.warning('还请输入' + sd.name);
							return;
						}
					}
					// 存在
					fData.push({
						id: sd.id,
						name: sd.name,
						value: that.formData[sd.id]
					});
				} else if (sd.required) {
					if (sd.type === 'switch') {
						// 特殊情况
						fData.push({
							id: sd.id,
							name: sd.name,
							value: sd.val ? sd.val : false,
						});
						continue;
					} else {
						if (sd.val !== undefined && sd.val !== '') {
							fData.push({
								id: sd.id,
								name: sd.name,
								value: sd.val,
							});
						} else {
							that.$message.warning('还请输入' + sd.name);
						}
						return;
					}
				} else if (sd.val !== undefined) {
					// 给默认值
					fData.push({
						id: sd.id,
						name: sd.name,
						value: sd.val,
					});
				} else {
					// 没有默认值，且非必须
					fData.push({
						id: sd.id,
						name: sd.name,
						value: '',
					});
				}
			}
			// console.log(JSON.stringify(fData));
			// return;
			const pUrl = that.baseURL + that.site.taskExecute + "/" + that.modelId;
			that.$post(pUrl, {
				params: JSON.stringify(fData),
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
	}, // methods
};
</script>

<style lang="scss" scoped>
@import "../../../Drawer/drawer.scss";
.domain-footer {
  margin-top: 10px;
}
.middle-style {
  display: inline-block;
  padding: 0 10px;
}
</style>
