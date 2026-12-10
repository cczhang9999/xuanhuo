<template>
    <div class="drawer-body">
        <div class="button-header">
            <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
                @click="submitForm">发 布</el-button>
        </div>

        <div class="table-main">
            <el-row>
                <el-col :span="14">
                    <div class="table-main-left">
                        <div class="table-main-header-title">{{ header }}</div>
                        <table class="table table-width">
                            <tbody>

                                <tr>
                                    <td class="td"><span class="tag">*</span>流程标题</td>
                                    <td colspan="8">
                                        <el-input placeholder="请输入标题" v-model="ruleForm.title" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>申请人</td>
                                    <td colspan="8">
                                        <el-input disabled="" placeholder="请输入申请人" v-model="ruleForm.userName" />
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>部门</td>
                                    <td>
                                        <el-select @change="changeDepartment" size="small" class="select-width"
                                            v-model="ruleForm.department" placeholder="请选择部门">
                                            <el-option v-for="(item, index) in departmentList" :key="index"
                                                :label="item.name" :value="item.id">
                                            </el-option>
                                        </el-select>
                                    </td>
                                    <td class="td"><span class="tag">*</span>项目</td>
                                    <td>
                                        <el-select @change="changeProject" size="small" class="select-width"
                                            v-model="ruleForm.project" placeholder="请选择项目">
                                            <el-option v-for="(item, index) in projectList" :key="index"
                                                :label="item.name" :value="item.id">
                                            </el-option>
                                        </el-select>
                                    </td>

                                    <td class="td"><span class="tag">*</span>网段</td>
                                    <td>
                                        <el-select size="small" class="select-width" v-model="ruleForm.network"
                                            placeholder="请选择网段">
                                            <el-option v-for="(item, index) in ipList" :key="index" :label="item.ip"
                                                :value="item.id"></el-option>
                                        </el-select>
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>环境</td>
                                    <td colspan="8">
                                        <el-select style="width: 100%;" v-model="ruleForm.env" placeholder="请选择环境">
                                            <el-option v-for="(item, index) in envList" :key="index" :label="item.name"
                                                :value="item.id"></el-option>
                                        </el-select>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="td">IDC审批</td>
                                    <td colspan="8">
                                        <el-switch v-model="ruleForm.idcApprove" active-text="是" inactive-text="否">
                                        </el-switch>
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>脚本</td>
                                    <td colspan="8">
                                        <el-select style="width: 100%;" v-model="ruleForm.script" placeholder="请选择脚本">
                                            <el-option v-for="(item, index) in scriptList" :key="index"
                                                :label="item.name" :value="item.id">
                                            </el-option>
                                        </el-select>
                                    </td>
                                </tr>
                                <tr class="tr">
                                    <td class="td"><span class="tag">*</span>模版</td>
                                    <td colspan="8">
                                        <el-select style="width: 100%;" v-model="ruleForm.template" placeholder="请选择模版">
                                            <el-option v-for="(item, index) in templatesList" :key="index"
                                                :label="item.name" :value="item.id">
                                            </el-option>
                                        </el-select>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </el-col>
                <el-col :span="10" style="padding-top: 10px;">
                    <table class="table table-width">
                        <tbody>
                            <tr class="tr">
                                <td>
                                    <el-input type="textarea" :autosize="{ minRows: 13 }"
                                        placeholder="zy-nph-cw-dev-bigdbvm-nebulagraph05,172.30.50.24,8,32,30 500,172.30.239.54,Cluster02-CPU6254-C13,NPH-ZF-DataCenter01"
                                        v-model="ruleForm.content" />
                                </td>
                            </tr>
                            <tr class="tr">
                                <td style="color: red;">
                                    <span>虚机名称 ,ip ,cpu数量 , 内存（G）, 硬盘（G）多块用空格分开, 宿主机, 集群, 数据中心</span>
                                    <br />
                                    <span>多条数据使用空格分割</span>
                                </td>
                            </tr>
                        </tbody>
                    </table>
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
                project: '',
                env: "",
                idcApprove:false,
                network: '',
                script: '',
                template: '',
                content: "",
            },
            disabled: false,
            departmentList: [],
            projectList: [],
            ipList: [],
            scriptList: [],
            templatesList: [],
            envList: [{ name: '测试', id: 1 }, { name: 'UAT', id: 2 }, { name: 'PRO', id: 3 }],
            statusCheck: false
        }
    },
    created() {
        this.getUserInfo()
        this.getDepartmentList()
        this.getScriptList()
        this.getTemplates()
    },
    methods: {
        // 获取用户信息
        getUserInfo() {
            this.$get(this.baseURL + this.site.userGet + "/" + this.userId, {}).then((res) => {
                if (res.code == 0) {
                    this.ruleForm.userName = res.object.name || ''
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        // 获取部门
        getDepartmentList() {
            this.$get(this.baseURL + this.site.hybridCloudDepartmentList, {}).then((res) => {
                if (res.code == 0) {
                    this.departmentList = res.object || []
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        // 获取项目
        getProjectList() {
            this.$get(this.baseURL + this.site.hybridCloudProgramList, { groupId: this.ruleForm.department }).then((res) => {
                if (res.code == 0) {
                    this.projectList = res.object || []
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        // 获取网段
        getIpList() {
            this.$get(this.baseURL + this.site.hybridCloudIpsList, { projectId: this.ruleForm.project }).then((res) => {
                if (res.code == 0) {
                    this.ipList = res.object || []
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        // 选择部门
        changeDepartment(val) {
            if (val) {
                this.getProjectList()
                this.ruleForm.project = ''
                this.ruleForm.network = ''
                this.projectList = []
                this.ipList = []
            }
        },
        // 选择项目
        changeProject(val) {
            if (val) {
                this.getIpList()
                this.ruleForm.network = ''
                this.ipList = []
            }
        },
        // 获取脚本
        getScriptList() {
            this.$get(this.baseURL + this.site.hybridCloudScriptList, {}).then((res) => {
                if (res.code == 0) {
                    this.scriptList = res.object || []
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        // 获取模版
        getTemplates() {
            this.$get(this.baseURL + this.site.hybridCloudTemplates, {}).then((res) => {
                if (res.code == 0) {
                    this.templatesList = res.object || []
                }
            }).catch((err) => {
                this.$message.error(err);
            });
        },
        //校验内容数据
        doHybridCloudCheck() {

        },
        async submitForm() {
            if (!this.ruleForm.title) return this.$message.error('请输入流程标题')
            if (!this.ruleForm.department) return this.$message.error('请选择部门')
            if (!this.ruleForm.project) return this.$message.error('请选择项目')
            if (!this.ruleForm.network) return this.$message.error('请选择网段')
            if (!this.ruleForm.env) return this.$message.error('请选择环境')
            if (!this.ruleForm.script) return this.$message.error('请选择脚本')
            if (!this.ruleForm.template) return this.$message.error('请选择模版')
            if (!this.ruleForm.content) return this.$message.error('请输入内容')
            this.$get(this.baseURL + this.site.hybridCloudCheck, { message: this.ruleForm.content }).then((res) => {
                if (res.code == 0) {
                    if (!res.object) return this.$message.error('内容格式输入错误')
                    let arr = this.ruleForm.content.split('\n').filter(item => Boolean(item))
                    let valueArr = []
                    arr.forEach(item => {
                        let itemArr = item.split(',')
                        valueArr.push([
                            { id: 'name', name: '虚机名称', value: itemArr[0] },
                            { id: 'ip', name: 'IP', value: itemArr[1] },
                            { id: 'cpu', name: 'cpu数量', value: itemArr[2] },
                            { id: 'mem', name: '内存（G）', value: itemArr[3] },
                            { id: 'disk', name: '硬盘（G）', value: itemArr[4] },
                            { id: 'host', name: '宿主机', value: itemArr[5] },
                            { id: 'cluster', name: '集群', value: itemArr[6] },
                            { id: 'datacenter', name: '数据中心', value: itemArr[7] },
                        ])
                    })
                    let data = [
                        { status: "申请详情" },
                        { id: "userName", name: "申请人", value: this.ruleForm.userName },
                        { id: "idcApprove", name: "IDC审批", value: this.ruleForm.idcApprove }, 
                        { id: "department", name: "部门", value: this.departmentList.find(item => item.id == this.ruleForm.department)?.name, departmentId: this.ruleForm.department },
                        { id: "project", name: "项目", value: this.projectList.find(item => item.id == this.ruleForm.project)?.name, projectId: this.ruleForm.project },
                        { id: "network", name: "网段", value: this.ipList.find(item => item.id == this.ruleForm.network)?.ip, networkId: this.ruleForm.network },
                        { id: "env", name: "环境", value: this.envList.find(item => item.id == this.ruleForm.env)?.name, envId: this.ruleForm.env },
                        { id: "script", name: "脚本", value: this.scriptList.find(item => item.id == this.ruleForm.script)?.name, scriptId: this.ruleForm.script },
                        { id: "template", name: "模版", value: this.templatesList.find(item => item.id == this.ruleForm.template)?.name, template: this.ruleForm.template },
                        {
                            id: "content", name: "内容", value: '',
                            children: valueArr
                        },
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