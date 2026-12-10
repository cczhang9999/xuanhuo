<template>
    <div class="box">
            <el-card >
                <div slot="header" class="radios">
                    <div class="header">
                        <div class="icon-title">
                        <div>
                            <i></i>
                        </div>
                        <div>分组展示</div>
                        </div>
                        <div class="icon-year">
                            <!-- <el-checkbox :indeterminate="isIndeterminate" v-model="checkAll" @change="handleCheckAll">全选</el-checkbox> -->
                            <el-button type="primary" @click="add">新建分组</el-button>
                        </div>
                    </div>
                </div>
                <el-row :gutter="10" style="margin-top: -40px;">
                    <el-checkbox-group v-model="checkedNames" @change="handleCheckedNames">
                    <el-col :span="6" v-for="(item) in tableData" :key="item.groupId" style="margin-bottom: 10px;">
                            <el-card shadow="hover" :body-style="{ padding: '0px' }">
                            <div slot="header">
                                <el-alert
                                    effect="dark"
                                    type="info"
                                    :closable="false">
                                    <el-checkbox slot="title" style="color: aliceblue;" :label="item.groupId" :key="item.groupName" @change="(v)=>changeItem(v,item,index)">{{ item.groupName }} ( {{ item.workloadUserEntityList.length }} )人</el-checkbox>
                                </el-alert>
                            </div>
                                <div class="btns">
                                    <el-button type="text" class="button" @click="edit(item)">编辑</el-button>
                                    <el-button type="text" style="color: red;" class="button" @click="del(item)">删除</el-button>
                                </div>
                        </el-card>
                    </el-col>
                </el-checkbox-group>
                </el-row>
                </el-card>
            <el-dialog :title="dialogTitle" :visible.sync="dialogFormVisible" :before-close="cancel">
                <el-form :model="formEle" :rules="rules">
                    <el-form-item label="分组名称" :label-width="formLabelWidth" prop="groupName">
                        <el-input placeholder="请输入分组名称" v-model="formEle.groupName" autocomplete="off"></el-input>
                    </el-form-item>
                    <el-form-item  label="选择用户名" :label-width="formLabelWidth">
                            <new-transfer @input="transferInput" @change="transferChange" filterable v-model="selectUserId" :titles="titles" :data="userList" :props="defaultbuttonProps"
                                width="40%">
                                <span slot-scope="{ option }">{{ option.name }}</span>
                            </new-transfer>
                    </el-form-item>
                </el-form>
                <div slot="footer" class="dialog-footer">
                    <el-button @click="cancel">取 消</el-button>
                    <el-button type="primary" @click="onSure">确 定</el-button>
                </div>
            </el-dialog>
    </div>
</template>

<script>
import NewTransfer from '@/components/transfer/index'; // 优化大列表穿梭框 2021-11-09
export default {
    props: {
        userList: {
            type: Array,
            default:()=> []
        },
        getThis:{

        }
    },
    watch: {
        tableData(v){
            let checkedCount = v.length;
            this.checkAll = checkedCount !== this.tableData.length;
            this.isIndeterminate = checkedCount > 0 && checkedCount < this.tableData.length;
        },
        checkedNames(x){
            this.groupNames=this.tableData.filter(dataT=>x.find(j=>j===dataT.groupId))
        }
    },
    methods: {
        transferChange(v){
            return 
            const filter=this.selectUserId.filter(j=>this.userList.map(x=>x.id).includes(j))
        },
        transferInput(v){
            return
        },
        changeItem(v,item,index){
        },
        handleCheckAll(val) {
            this.checkedNames=val?this.tableData.map(x=>x.groupId):[]
            this.isIndeterminate = false;
        },
        handleCheckedNames(value) {
            let checkedCount = value.length;
            this.checkAll = checkedCount === this.tableData.length;
            this.isIndeterminate = checkedCount > 0 && checkedCount < this.tableData.length;
        },
        async onSure(){
            if(!this.formEle.groupName?.trim()){
                return this.$message.error('请输入分组名称');
            }
            //  去掉离职人员
            const filter=this.selectUserId.filter(j=>this.userList.map(x=>x.id).includes(j))
            const entry={...this.formEle,userIdList:filter.join(',')||this.selectUserId.join(',')}
            const url=this.dialogTitle==='编辑分组'?this.site.static.workEditStatistics:this.site.static.workSaveStatistics
            const newEntry=this.dialogTitle==='编辑分组'?{...entry,groupId:this.editId}:entry
            await this.$post(this.baseURL + url,newEntry,true)
            this.dialogFormVisible = false
            this.query()
            this.formEle={
                groupName: '',
            }
            this.selectUserId=[]
            // 更新父组件
            await this.getThis.getList({firstDay:this.getThis.firstDay,lastDay:this.getThis.lastDay})
        },
        add(){
            
            this.dialogFormVisible=true
            this.dialogTitle='新建分组'
        },
        cancel(){
            this.dialogFormVisible = false
            this.formEle={
                groupName: '',
            }
            this.selectUserId=[]
        },
        edit(item){
            this.dialogFormVisible=true
            this.dialogTitle='编辑分组'
            this.formEle={
                groupName: item.groupName,
            }
            this.editId=item.groupId
            this.selectUserId=item.workloadUserEntityList.map(x=>x.userId)
        },
        async del(item){
           this.$confirm("确定是否要删除分组：" + item.groupName, "提示", {
                confirmButtonText: "确定",
                cancelButtonText: "取消",
                type: "warning",
            }).then(() => {
            this.$get(this.baseURL + this.site.static.workdelStatistics+'/?groupId='+item.groupId).then(
               async (res) => {
                    if (res.code == 0) {
                    this.$message.success("删除成功");
                    this.query()
                    await this.getThis.getList({firstDay:this.getThis.firstDay,lastDay:this.getThis.lastDay})
                    } else {
                    this.$message.error(res.msg);
                    }
                }
            );
        });
        },
        async query(){
            const data=await this.$get(this.baseURL + this.site.static.workGetStatistics)
            this.tableData=data.object
            return data.object
        }
    },
    data(){
        return {
            isIndeterminate: true,
            checkedNames:[],
            groupNames:[],
            checkAll:false,
            dialogTitle:'新建分组',
            title: "添加用户",
            titles: ["所有用户", "已有用户"],
            selectUserId: [],
            tableData:[],
            defaultbuttonProps: {
                key: "id",
                label: "name",
            },
            dialogFormVisible: false,
            formEle: {
                groupName: '',
            },
            formLabelWidth: '120px',
            rules: {
                groupName: [
                    { required: true, message: '请输入分组名称', trigger: 'change' },
                ],
            }
        }
    },
    mounted() {
        // this.query()
    },
    components: {  NewTransfer },
}
</script>

<style lang="scss" scoped>
.cardgroups{
    display: flex;
}
.radios{
    .header{
        margin-bottom: 30px;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    .icon-title{
        display: flex;
        justify-content: flex-start;
        align-items: center;
        &>div:first-child{
            display: flex;
            justify-content: center;
            align-items: center;
            width: 32px;
            height: 32px;
            background: #F2F3FF;
            border-radius: 50%;
            i{
                display: flex;
                height: 15px;
                width: 15px;
                background: url('~@/assets/img/icon.png') no-repeat center center
            }
        }
        &>div:last-child{
            display: flex;
            justify-content: center;
            align-items: center;
            color: #000000;
            font-size: 18px;
            margin-left: 10px;
        }
    }
    .icon-year{
       display: flex;
       justify-content: space-between;
       align-items: center;
    }
}
.box {
    height: 100%;
    .chart-container {
        width: 100%;
        height: 400px;
    }
    ::v-deep{
            .el-card{
                height: 100% !important;
            }

  }
}
::v-deep{
        .el-card{
            .el-card__header{
                border-bottom: none !important;
            }
        }
  }
.btns{
    padding: 0 20px;
    display: flex;
    justify-content: space-between;
    align-content: center;
}

</style>
