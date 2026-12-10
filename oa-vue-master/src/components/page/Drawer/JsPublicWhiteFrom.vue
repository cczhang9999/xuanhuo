<template>
    <div class="drawer-body">
        <div class="button-header">
            <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
                @click="submitForm">发 布</el-button>
        </div>

        <div class="table-main">
            <el-row :gutter="10">
                <el-col :span="12">
                    <div class="table-main-left">
                        <div class="table-main-header-title">{{ header }}</div>
                        <table class="table table-width">
                            <tbody>

                                <tr>
                                    <td class="td"><span class="tag">*</span>流程标题</td>
                                    <td colspan="3">
                                        <el-input placeholder="请输入标题" v-model="ruleForm.title" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>申请人</td>
                                    <td>
                                        <el-input disabled placeholder="请输入申请人" v-model="ruleForm.userName" />
                                    </td>
                                </tr>
                                
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>项目组</td>
                                    <td>
                                        <el-select style="width:100%" v-model="ruleForm.projectGroup"
                                            placeholder="请先选择项目">
                                            <el-option 
                                                v-for="(item, index) in projectGroupList" 
                                                :label="item.baseName"
                                                :value="item.baseName" 
                                                :key="index">
                                            </el-option>
                                        </el-select>
                                    </td>
                                </tr>

                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>类型</td>
                                    <td>
                                        <el-select style="width:100%" v-model="ruleForm.type"
                                            placeholder="请先选择类型">
                                            <el-option 
                                                v-for="(item, index) in typeList" 
                                                :label="item.baseName"
                                                :value="item.baseName" 
                                                :key="index">
                                            </el-option>
                                        </el-select>
                                    </td>
                                </tr>

                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>URL</td>
                                    <td>
                                        <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="请输入URL"
                                            v-model="ruleForm.url" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>IP地址</td>
                                    <td>
                                        <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="请输入IP地址" v-model="ruleForm.ipAddress" />
                                    </td>
                                </tr>

                                <tr class="tr common-start-fields-row">
                                    <td class="td"><span class="tag">*</span>紧急度</td>
                                    <td colspan="3">
                                        <el-radio-group v-model="commonUrgency" size="small">
                                            <el-radio label="高">高</el-radio>
                                            <el-radio label="中">中</el-radio>
                                            <el-radio label="低">低</el-radio>
                                        </el-radio-group>
                                    </td>
                                </tr>
                                <tr class="tr common-start-fields-row">
                                    <td class="td"><span class="tag">*</span>期望时间</td>
                                    <td colspan="3">
                                        <el-radio-group v-model="expectTimeRadio" size="small" @change="onExpectTimeRadioChange">
                                            <el-radio :label="1">按流程审批进行</el-radio>
                                            <el-radio :label="2">
                                                指定时间
                                                <el-date-picker
                                                    type="datetime"
                                                    class="select-width expect-time-picker"
                                                    :disabled="expectTimeRadio === 1"
                                                    v-model="specifiedExpectTime"
                                                    size="small"
                                                    value-format="yyyy-MM-dd HH:mm:ss"
                                                    placeholder="选择指定时间"
                                                    :clearable="false"
                                                    :editable="false"
                                                    :picker-options="expireTimeOption"
                                                    @change="onSpecifiedExpectTimeChange"
                                                />
                                            </el-radio>
                                        </el-radio-group>
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td">预期完成时间</td>
                                    <td colspan="3">
                                        <el-date-picker
                                            disabled
                                            type="date"
                                            size="small"
                                            placeholder="技术组审批接单人填写"
                                            class="select-width"
                                            :clearable="false"
                                            :editable="false"
                                        />
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </el-col>
            </el-row>
        </div>

    </div>
</template>

<script>
import { parseTime } from '@/utils/validate';
import commonStartFieldsMixin from './commonStartFieldsMixin';
import { EXPECT_BY_PROCESS, isExpectByProcessValue } from './commonProcessFields';

export default {
    mixins: [commonStartFieldsMixin],
    props: {
        reboot: Boolean,
        theTitle: String,
        modelKey: String,
        modelId: String,
        draftId: String,
        formKey: String,
        detail: String,
        userId: String,
        header: String
    },
    data() {
        return {
            ruleForm: {
                title: '',
                userName: '',
                projectGroup: "",
                type: "",
                url: '',
                ipAddress: '',
            },
            disabled: false,
            projectGroupList: [],
            typeList: [],
            expectTimeRadio: 1,
            specifiedExpectTime: '',
            expireTimeOption: {
                disabledDate(date) {
                    return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
                }
            },
        }
    },
    created() {
        this.getUserInfo()
        this.getBasicConfigCode()
    },
    mounted() {
        this.initExpectTimeFromCommon();
    },
    methods: {
        initExpectTimeFromCommon() {
            const v = this.commonExpectDate || '';
            if (isExpectByProcessValue(v)) {
                this.expectTimeRadio = 1;
                this.specifiedExpectTime = '';
                this.commonExpectDate = EXPECT_BY_PROCESS;
                return;
            }
            this.expectTimeRadio = 2;
            this.specifiedExpectTime = v.length <= 10 ? `${v} 00:00:00` : v;
        },
        onExpectTimeRadioChange(val) {
            if (val === 1) {
                this.commonExpectDate = EXPECT_BY_PROCESS;
                return;
            }
            if (!this.specifiedExpectTime) {
                this.specifiedExpectTime = parseTime(new Date(), '{y}-{m}-{d} {h}:{i}:{s}');
            }
            this.commonExpectDate = this.specifiedExpectTime;
        },
        onSpecifiedExpectTimeChange(val) {
            this.commonExpectDate = val || '';
        },
        // 获取部门
        getUserInfo() {
            this.$get(this.baseURL + this.site.userGet + "/" + this.userId, {}).then((res) => {
                if (res.code == 0) {
                    this.ruleForm.department = res.object.departmentName || ''
                    this.ruleForm.userName = res.object.name || ''
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        getBasicConfigCode() {
            this.$get(this.baseURL + this.site.basicConfigCode, {
                code: this.modelKey
            }).then((res) => {
                if (res && res.code == 0) {
                    this.projectGroupList = res.object[0].children || []
                    this.typeList = res.object[1].children || []
                }
            })
        },
        submitForm() {
            if (!this.ruleForm.title) return this.$message.error('请输入流程标题');
            if (!this.ruleForm.projectGroup) return this.$message.error('请选择项目组')
            if (!this.ruleForm.type) return this.$message.error('请选择类型');
            if (!this.ruleForm.url) return this.$message.error('请输入url');
            if (!this.ruleForm.ipAddress) return this.$message.error('请输入ip地址');
            if (this.expectTimeRadio === 2 && !this.specifiedExpectTime) {
                return this.$message.error('请选择指定时间');
            }
            this.commonExpectDate = this.expectTimeRadio === 1
                ? EXPECT_BY_PROCESS
                : this.specifiedExpectTime;
            let data = [
                { status: "申请详情" },
                { id: "userName", name: "申请人", value: this.ruleForm.userName },
                { id: "projectGroup", name: "项目组", value: this.ruleForm.projectGroup },
                { id: "type", name: "类型", value: this.ruleForm.type },
                { id: "url", name: "url", value: this.ruleForm.url },
                { id: "ipAddress", name: "ip地址", value: this.ruleForm.ipAddress },
                { id: "urgency", name: "紧急度", value: this.commonUrgency || "中" },
                { id: "expectDate", name: "期望时间", value: this.commonExpectDate || EXPECT_BY_PROCESS },
            ]
            this.disabled = true;
            this.$post(this.baseURL + this.site.taskStart + "/" + this.modelId, {
                detail: JSON.stringify([data]),
                type: this.modelKey,
                userId: this.userId,
                title: this.ruleForm.title,
            }).then((res) => {
                if (res.code == 0) {
                    this.$message.success(res.msg);
                    this.disabled = false;
                    this.$emit('jump');
                } else {
                    this.disabled = false;
                    this.$message.error(res.msg);
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        //返回
        close() {
            this.$emit('refresh');
        },

    }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";

.publish-tip-banner {
    margin: 8px 0 12px;
}
.expect-time-picker {
    width: 220px;
    margin-left: 8px;
}
.expect-complete-hint {
    margin-top: 4px;
    color: #e6a23c;
    font-size: 12px;
}

.list-box {
    margin-bottom: 10px;
    display: flex;
    align-items: center;

    &:last-of-type {
        margin-bottom: 0;
    }
}
</style>
