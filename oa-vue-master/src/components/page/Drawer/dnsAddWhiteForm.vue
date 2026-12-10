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
                                    <td class="td"><span class="tag">*</span>机房</td>
                                    <td>
                                        <el-select style="width:100%" v-model="ruleForm.engineRoom"
                                            placeholder="请先选择机房">
                                            <el-option v-for="(item, index) in engineRoomList" :label="item.baseName"
                                                :value="item.baseName" :key="index"></el-option>
                                        </el-select>
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>项目组</td>
                                    <td>
                                        <el-select style="width:100%" v-model="ruleForm.projectGroup"
                                            placeholder="请先选择项目">
                                            <el-option v-for="(item, index) in projectGrouList" :label="item.baseName"
                                                :value="item.baseName" :key="index"></el-option>
                                        </el-select>
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>类型</td>
                                    <td>
                                        <el-select style="width:100%" v-model="ruleForm.type" placeholder="请先选择类型">
                                            <el-option v-for="(item, index) in typeList" :label="item.baseName"
                                                :value="item.baseName" :key="index"></el-option>
                                        </el-select>
                                    </td>
                                </tr>

                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>内容</td>
                                    <td>
                                        <el-input type="textarea" :autosize="{ minRows: 6 }" placeholder="请输入内容"
                                            v-model="ruleForm.host" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>域名用途</td>
                                    <td>
                                        <el-input placeholder="请输入域名用途" v-model="ruleForm.hostUse" />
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

                                <tr class="tr">
                                    <td class="td">内容说明</td>
                                    <td style="color: red;">
                                        <template v-if="ruleForm.type == '新增域名及解析'">
                                            <span>
                                                样例：<br />
                                                新域名：testtset-lan.com<br />
                                                解析：<br />
                                                node1.testtset-lan.com 10.8.2.1<br />
                                                node_exporter.testtset-lan.com 10.0.3.3<br />
                                                注意：内部域名建议“*-lan.com”后缀
                                            </span>
                                        </template>
                                        <template v-if="ruleForm.type == '修改域名解析'">
                                            <span>请按照样式输入，每行代表一个操作<br /></span>
                                            <span>
                                                样例：<br />
                                                新增 node1.testtset-lan.com 10.8.3.1<br />
                                                修改 node1.testtset-lan.com 10.8.2.1 改成 10.108.2.1<br />
                                                删除 node1.testtset-lan.com
                                            </span>
                                        </template>
                                        <template v-if="ruleForm.type == '加白域名'">
                                            <span>每个域名独占一行，多个请回车换行<br /></span>
                                            <span>
                                                样例：<br />
                                                增加 www.googl.com<br />
                                                增加 *.bing.com<br />
                                                删除 www.google.com<br />
                                                删除 *.bing.com
                                            </span>
                                        </template>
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
                engineRoom: "",
                host: '',
                hostUse: '',
                type: '加白域名'
            },
            disabled: false,
            projectGrouList: [],
            engineRoomList: [],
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
                    this.projectGrouList = res.object[0].children || []
                    this.engineRoomList = res.object[1].children || []
                    this.typeList = res.object[2].children || []
                }
            })
        },
        submitForm() {
            if (!this.ruleForm.title) return this.$message.error('请输入流程标题');
            if (!this.ruleForm.engineRoom) return this.$message.error('请选择机房')
            if (!this.ruleForm.projectGroup) return this.$message.error('请选择项目组')
            if (!this.ruleForm.type) return this.$message.error('请选择类型');
            if (!this.ruleForm.host) return this.$message.error('请输入内容');
            if (!this.ruleForm.hostUse) return this.$message.error('请输入域名用途');
            if (this.expectTimeRadio === 2 && !this.specifiedExpectTime) {
                return this.$message.error('请选择指定时间');
            }
            this.commonExpectDate = this.expectTimeRadio === 1
                ? EXPECT_BY_PROCESS
                : this.specifiedExpectTime;
            let data = [
                { status: "申请详情" },
                { id: "userName", name: "申请人", value: this.ruleForm.userName },
                { id: "engineRoom", name: "机房", value: this.ruleForm.engineRoom },
                { id: "projectGroup", name: "项目组", value: this.ruleForm.projectGroup },
                { id: "type", name: "类型", value: this.ruleForm.type },
                { id: "host", name: "内容", value: this.ruleForm.host },
                { id: "hostUse", name: "域名用途", value: this.ruleForm.hostUse },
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
