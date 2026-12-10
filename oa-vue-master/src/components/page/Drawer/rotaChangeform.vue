<template>
    <div class="drawer-body">
        <div class="button-header">
            <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
                @click="submitForm">发 布</el-button>
        </div>

        <div class="table-main">
            <el-row :gutter="10">
                <el-col :span="20">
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
                                        <el-input disabled="" placeholder="请输入申请人" v-model="ruleForm.userName" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>所属部门</td>
                                    <td>
                                        <el-input disabled="" placeholder="请输入部门" v-model="ruleForm.department" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>工作时间</td>
                                    <td>
                                        <div class="list-box" v-for="(item, index) in ruleForm.dateList" :key="index">
                                            <el-date-picker @change="changeDate($event, index)"
                                                :picker-options="pickerOptions" style="margin-right: 10px;"
                                                v-model="item.date" type="date" value-format="yyyy-MM-dd"
                                                placeholder="请选择日期" />
                                            <el-checkbox @change="changeHoliday($event, index)" style="margin-right: 10px;"
                                                v-model="item.b_holiday">休假</el-checkbox>
                                            <el-select @change="changeStart($event, index)" v-if="!item.b_holiday"
                                                style="margin-right: 10px;" v-model="item.start_time"
                                                placeholder="请选择上班时间">
                                                <el-option v-for="(item1, index1) in timeList" :key="index1"
                                                    :label="item1" :value="item1">
                                                </el-option>
                                            </el-select>
                                            <el-select @change="changeEnd($event, index)" v-if="!item.b_holiday"
                                                style="margin-right: 10px;" v-model="item.end_time"
                                                placeholder="请选择下班时间">
                                                <el-option v-for="(item1, index1) in timeList" :key="index1"
                                                    :label="item1" :value="item1">
                                                </el-option>
                                            </el-select>
                                            <el-tag style="margin-right: 10px;" size="small" type="danger"
                                                v-if="item.nextDay">隔天</el-tag>
                                            <i @click="addRow"
                                                style="font-size: 20px;color:  rgb(64, 158, 255);cursor: pointer;margin-right: 10px;"
                                                class="el-icon-circle-plus"></i>
                                            <i @click="deleteRow(index)" v-if="ruleForm.dateList.length > 1"
                                                style="font-size: 20px;color:  rgb(245, 108, 108);cursor: pointer;"
                                                class="el-icon-remove"></i>
                                        </div>
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>调整原因</td>
                                    <td>
                                        <el-input type="textarea" :autosize="{ minRows: 4 }" placeholder="请输入调整原因"
                                            v-model="ruleForm.reason" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td">注意</td>
                                    <td style="color: red;">
                                        <span>调整班次：只需在“工作时间“栏填入需求时间即可<br /></span>
                                        <span>调休：需点击在“工作时间“栏后面的“+”号新增一行或多行信息，填入需求时间即可</span>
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
export default {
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
                department: "",
                dateList: [
                    {
                        date: '',
                        start_time: '13:00',
                        end_time: "22:00",
                        b_holiday: false,
                        nextDay: false
                    }
                ],
                reason: "",
            },
            timeList: [
                '01:00',
                '02:00',
                '03:00',
                '04:00',
                '05:00',
                '06:00',
                '07:00',
                '08:00',
                '09:00',
                '10:00',
                '11:00',
                '12:00',
                '13:00',
                '14:00',
                '15:00',
                '16:00',
                '17:00',
                '18:00',
                '19:00',
                '20:00',
                '21:00',
                '22:00',
                '23:00',
            ],
            disabled: false,
            pickerOptions: {
                disabledDate(time) {
                    return time.getTime() < Date.now() - 8.64e7
                },
            },
        }
    },
    created() {
        this.getUserInfo()
    },
    methods: {
        deleteRow(index) {
            this.ruleForm.dateList.splice(index, 1)
        },
        addRow() {
            this.ruleForm.dateList.push({
                date: '',
                start_time: '13:00',
                end_time: "22:00",
                b_holiday: false,
                nextDay: false
            })
        },
        toNumber(t) {
            const [h, m] = t.split(":").map(Number);
            return h
        },
        changeHoliday(val,index) {
            this.ruleForm.dateList[index].start_time = '13:00'
            this.ruleForm.dateList[index].end_time = "22:00"
        },
        changeStart(val, index) {
            if (this.toNumber(val) > this.toNumber(this.ruleForm.dateList[index].end_time) && this.ruleForm.dateList[index].end_time) {
                this.ruleForm.dateList[index].nextDay = true
            } else {
                this.ruleForm.dateList[index].nextDay = false
            }
        },
        changeEnd(val, index) {
            if (this.toNumber(val) < this.toNumber(this.ruleForm.dateList[index].start_time) && this.ruleForm.dateList[index].start_time) {
                this.ruleForm.dateList[index].nextDay = true
            } else {
                this.ruleForm.dateList[index].nextDay = false
            }
        },
        // 获取排班信息
        changeDate(val, index) {
            if (val) {
                this.$get(this.baseURL + this.site.findRota, { date: val }).then((res) => {
                    if (res.code == 0) {
                        if (res.object && res.object.schedules.length) {
                            let obj = res.object.schedules[0] || {}
                            this.ruleForm.dateList[index].start_time = obj.start_time && `${this.$moment(obj.start_time * 1000).format('HH')}:00`
                            this.ruleForm.dateList[index].end_time = obj.end_time && `${this.$moment(obj.end_time * 1000).format('HH')}:00`
                            this.ruleForm.dateList[index].b_holiday = obj.b_holiday == 1 ? true : false
                            if (this.$moment(obj.start_time * 1000).format('HH') > this.$moment(obj.end_time * 1000).format('HH')) {
                                this.ruleForm.dateList[index].nextDay = true
                            } else {
                                this.ruleForm.dateList[index].nextDay = false
                            }
                        } else {
                            this.ruleForm.dateList[index].start_time = ''
                            this.ruleForm.dateList[index].end_time = ''
                            this.ruleForm.dateList[index].b_holiday = false
                            this.ruleForm.dateList[index].nextDay = false
                        }
                    }
                }).catch((err) => {
                    this.$message.error(err);
                });
            } else {
                this.ruleForm.dateList[index].start_time = ''
                this.ruleForm.dateList[index].end_time = ''
            }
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
        submitForm() {
            if (!this.ruleForm.title) return this.$message.error('请输入流程标题');
            for (let index = 0; index < this.ruleForm.dateList.length; index++) {
                if (!this.ruleForm.dateList[index].date) return this.$message.error('请选择工作时间');
                if (this.ruleForm.dateList[index].date && !this.ruleForm.dateList[index].b_holiday) {
                    if (!this.ruleForm.dateList[index].start_time) return this.$message.error('请选择上班时间');
                    if (!this.ruleForm.dateList[index].end_time) return this.$message.error('请选择下班时间');
                }
            }
            if (!this.ruleForm.reason) return this.$message.error('请输入调整原因');
            let arr = []
            let str = ''
            this.ruleForm.dateList.forEach(item => {
                if (item.b_holiday) {
                    str = `日期: ${item.date}  是否休假: 是`
                } else {
                    str = `日期: ${item.date}  是否休假: 否 上班时间: ${item.start_time}  下班时间: ${item.end_time} ${item.nextDay ? '隔天' : ""}`
                }
                arr.push(str)
            })
            let data = [
                { status: "申请详情" },
                { id: "userName", name: "申请人", value: this.ruleForm.userName },
                { id: "department", name: "部门", value: this.ruleForm.department },
                { id: "dateList", name: "工作时间", value: arr.join(',') },
                { id: "reason", name: "调整原因", value: this.ruleForm.reason },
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

.list-box {
    margin-bottom: 10px;
    display: flex;
    align-items: center;

    &:last-of-type {
        margin-bottom: 0;
    }
}
</style>