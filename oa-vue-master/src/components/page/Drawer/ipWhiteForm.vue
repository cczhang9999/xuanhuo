<template>
  <!-- IP审批流程 -->
  <div class="drawer-body">
    <div class="button-header">
      <el-button  size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button  size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>
        <el-button  size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="releasePush" v-if="devPush">dev发 布</el-button>
    </div>
        <div class="table-main">
          <el-row :gutter="10">
            <el-col :span="12">
              <div class="table-main-left">
                <div class="table-main-header-title">{{header}}</div>
            <table class="table table-width">
              <tbody>
                <tr>
                  <td class="td"><span class="tag">*</span>流程标题</td>
                  <td colspan="3">
                    <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                    </el-input>
                  </td>
                </tr>
                <!-- 2024-1-6 -->
                <tr class="tr">
                  <!-- 项目分组-->
                    <td class="td"><span class="tag">*</span>{{ form.projectName.name }}</td>
                    <td>
                      <el-select
                      :placeholder="placeholderTips('projectName')"
                      @change="selectChangeProjectGroup" style="width: 100%;"  size="small" suffix-icon="el-icon-edit"
                        v-model="form.projectName.value">
                        <el-option v-for="item in projectGroup" :key="item.label" :label="item.label" :value="item.value"/>
                      </el-select>
                    </td>
                    <!-- 项目环境 -->
                    <td class="td"><span class="tag">*</span>{{ form.env.name }}</td>
                    <td>
                      <el-select
                        :placeholder="placeholderTips('env')"
                        @change="selectChangeProjectGroupEnv" style="width: 100%;"  size="small" suffix-icon="el-icon-edit"
                        v-model="form.env.value">
                        <el-option v-for="item in environments" :key="item.label" :label="item.label" :value="item.value"/>
                      </el-select>
                    </td>
                </tr>
                <tr class="tr">
                  <!-- 加白标签 -->
                  <td class="td"><span class="tag">*</span>{{ form.label.name }}</td>
                  <td>
                    <el-select
                    :filterable="true"
                    :placeholder="placeholderTips('label')"
                     @change="selectAddFileChange" style="width: 100%;"  size="small" suffix-icon="el-icon-edit"
                      v-model="form.label.value">
                      <el-option v-for="item in mappings" :key="item.label" :label="item.label" :value="item.label"/>
                    </el-select>
                  </td>
                  <!-- 加白文件路径 -->
                  <td class="td"><span class="tag">*</span>{{ form.fileAddress.name }}</td>
                  <td  class="font">
                    <el-input :disabled="true" placeholder="请先选择加白标签" v-model="form.fileAddress.value"></el-input>
                  </td>
                </tr>
                <tr class="tr ">
                  <td class="td"><span class="tag">*</span>{{ form.projectId.name }}</td>
                  <td class="font"> <el-input :disabled="true" placeholder="请先选择加白标签" v-model="form.projectId.value"></el-input></td>
                  <td class="td"><span class="tag">*</span>{{ form.gitAddress.name }}</td>
                  <td class="font"> <el-input :disabled="true" placeholder="请先选择加白标签" v-model="form.gitAddress.value"></el-input></td>
                </tr>
                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{ form.gitlabUserName.name }}</td>
                  <td class="font"> <el-input :disabled="true" placeholder="请先选择加白标签" v-model="form.gitlabUserName.value "></el-input></td>
                  <td class="td"><span class="tag">*</span>{{ form.gitlabBranch.name }}</td>
                  <td class="font"> <el-input :disabled="true" placeholder="请先选择加白标签" v-model="form.gitlabBranch.value"></el-input></td>
                </tr>

                <tr>
                <td class="td"><span class="tag">*</span>{{ form.ipRemake.name }}</td>
                <td colspan="3"><el-input v-model="form.ipRemake.value" placeholder="请正确填写注释,解释清楚IP使用用途!"></el-input></td>
              </tr>

            <!-- 图片上传 -->

             <tr class="tr">
                  <td class="td td-width">{{form.upload.name}}</td>
                  <td class="upload" colspan="3">
                    <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload"
                      :auto-upload="false" :http-request="uploadFile" multiple :limit="10" ref="upload"
                      :on-change="handleUploadChang" :on-remove="handleUploadRemove">
                      <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon"
                        :disabled="uploadLoading">{{uploadText}}
                      </el-button>
                      <div class="trigger-tag">
                        <el-alert title="请注意：图片名称不要使用英文逗号。" type="warning" show-icon :closable="false"></el-alert>
                      </div>
                    </el-upload>
                  </td>
                </tr>


















              <tr>
                <td class="td"><span class="tag">*</span>{{ form.ips.name }}</td>
                <td colspan="3">
                  <el-tag type="success" size="mini" style="margin-bottom: 5px;" @click="openDrawer">查看加白IP</el-tag>
                  <el-input :disabled="form.fileAddress.value===''" type="textarea"  v-model="form.ips.value" :rows="8" placeholder="多ip输入请保持每个ip地址独占一行！"></el-input>
                  <el-tag v-if="ipIsTrue" type="warning" size="mini">请输入正确的ip,每个ip地址独占一行！</el-tag>
                  <el-tag style="margin-left: 5px;" v-if="bol" type="warning" size="mini">请输入正确的ip,不允许大于255</el-tag>
                  <el-tag style="margin-left: 5px;" v-if="chongFu" type="warning" size="mini">输入的ip不允许重复</el-tag>
                  <el-tag style="margin-left: 5px;" v-if="addIpEd" type="warning" size="mini">输入的ip与加白过的IP重复了</el-tag>
                </td>
              </tr>
              <tr>
                <td class="td"><span class="tag"></span>{{ form.remake.name }}</td>
                <td colspan="3">
                  <el-input type="textarea" v-model="form.remake.value" :rows="2" placeholder="请输入内容"></el-input>
                </td>
              </tr>
                <tr>
                  <td style="text-align: center;" colspan="4">发布部分</td>
                </tr>
              <tr>
                <tr>
                    <td class="td"><span class="tag">*</span>{{ form.projectChoose.name }}</td>
                    <td class="font"><el-input :disabled="true" v-model="form.projectChoose.value" placeholder="请先选择加白标签"></el-input></td>
                    <td class="td"><span class="tag">*</span>{{ form.groupChoose.name }}</td>
                    <td class="font"><el-input  :disabled="true"  v-model="form.groupChoose.value" placeholder="请先选择加白标签"></el-input></td>
                </tr>
                <!-- 发布应用 -->
                <td class="td"><span class="tag">*</span>{{ form.jobName.name }}</td>
                <td colspan="3" class="font">
                  <!-- {{ console.log(form.jobId.value,'form.jobId.value') }} -->
                  <el-select placeholder="请先选择加白标签" style="width: 100%;" v-model="form.jobName.value" :disabled="true">
                  </el-select>
                </td>
              </tr>
              <tr>
                <td class="td"><span class="tag">*</span>发布说明</td>
                <td colspan="3" class="font">                  
                   <el-input type="textarea" v-model="form.pushRemake.value" :rows="8" placeholder="请输入发布说明"></el-input>
                </td>
              </tr>

            <tr  v-for="(itemOP, eind) in appUIArr" :key="eind" style="width: 100%">
                <td v-if="itemOP.name==='action_type'" class="td"><span class="tag">*</span>{{ itemOP.name }}</td>
                <td v-if="itemOP.name==='action_type'" colspan="3" class="font">
                  <el-select style="width: 100%;" v-model="form[itemOP.name]" :disabled="true">
                  <el-option
                    v-for="temp in (itemOP.choices||[])"
                    :key="temp"
                    :value="temp"
                  >
                  </el-option>
                </el-select>
              </td>
                <td v-if="itemOP.name==='SERVER_NAME'" class="td"><span class="tag">*</span>{{ itemOP.name }}</td>
                <td v-if="itemOP.name==='SERVER_NAME'" colspan="3" class="font">
                  <el-select  style="width: 100%;" v-model="form[itemOP.name]" :disabled="true">
                    <el-option
                      v-for="temp in (itemOP.choices||[])"
                      :key="temp"
                      :value="temp"
                    >
                    </el-option>
                </el-select>
              </td>
              <td v-if="itemOP.name==='project'" class="td"><span class="tag">*</span>{{ '发布文件地址'||itemOP.name }}</td>
              <td v-if="itemOP.name==='project'" colspan="3" class="font">
                  <el-select style="width: 100%;" v-model="form[itemOP.name]" :placeholder="form[itemOP.name]||fileUrl?'请注意当前发布路径地址是'+fileUrl:'请先选择文件路径'">
                    {{ console.warn(form[itemOP.name],'form[itemOP.name]') }}
                    <el-option
                      v-for="temp in (itemOP.choices||[])"
                      :key="temp"
                      :value="temp"
                      v-show="(form.fileAddress.value).trim()=== temp.trim()"
                    >
                    </el-option>
                </el-select>
                <span v-if="form[itemOP.name]||fileUrl" style="color: red; font-size: 12px;">请注意当前发布路径地址是 <el-tag type="mini">{{fileUrl}}</el-tag></span>
              </td>
                <td v-if="itemOP.name==='inventory'" class="td"><span class="tag">*</span>{{ itemOP.name }}</td>
                <td v-if="itemOP.name==='inventory'" colspan="3" class="font">
                  <el-select style="width: 100%;" v-model="form[itemOP.name]">
                    <el-option
                      v-for="temp in (itemOP.choices||[])"
                      :key="temp"
                      :value="temp"
                    >
                    </el-option>
                </el-select>
              </td>
            </tr>
              </tbody>
            </table>
              </div>
            </el-col>
            <el-col v-if="!!description.length" :span="12">
              <div class="table-main-left">
                <div class="table-main-header-title">文件映射列表</div>
                  <table class="table table-width">
                    <tbody>
                      <tr>
                        <td colspan="4">
                            <el-descriptions  :column="2" border>
                                <el-descriptions-item 
                                :label="index"
                                :key="index+'a'"
                                v-for="(i,index) in (description||[])"
                                v-show="i.trim().length>8">
                                  <template slot="label">
                                    <i class="el-icon-tickets"></i>
                                  </template>
                                  <span v-html="i"></span>
                                </el-descriptions-item>
                            </el-descriptions>
                        </td>
                      </tr>
                    </tbody>
                  </table>
              </div>

            </el-col>
          </el-row>
        </div>
        <el-drawer
          :size="800"
          title="加白IP查看"
          :visible.sync="drawer"
          direction="rtl"
          :before-close="handleClose"
  >
    <el-card>
      <monaco v-if="textarea" :codes="textarea"></monaco>
    </el-card>
</el-drawer>
  </div>
</template>

<script>

import {deleteProperty} from '@/utils'
import monaco from '@/components/monaco'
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
  watch: {
      'form.ips.value'(v){
        console.log({v})
        if(!v) return this.ipIsTrue=false;this.bol=false;this.chongFu=false;this.addIpEd=false
        if(!/^(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})(\n\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})*$/.test(v)){
          this.ipIsTrue=true
        }else{
          this.ipIsTrue=false
        }
        const bol=v.split('\n').some((ips)=>ips.split('.').map(i=>+i).some(i=>i>255))
        if(bol){
            this.bol=true
        }else{
            this.bol=false
        }
        const quChongList=[]
        const arr=v.split('\n').filter(x=>x);
        arr.forEach((item)=>{
          if(!quChongList.includes(item.trim())){
            quChongList.push(item)
          }
        })
        if(quChongList.length===arr.length){
          this.chongFu=false
        }else{
          this.chongFu=true
        }
        const textareaArr=this.textarea?.split('\n').filter((i)=>!i.includes('#')).filter(x=>x).map(x=>{
          const t=x.split(' ')
          return t[0]
        })
        const addIpEd=textareaArr?.find(x=>v.split('\n').find(j=>j===x))
        this.addIpEd=!!addIpEd // 加白过的ip不允许写入了
      }
  },
  computed:{
    fileUrl(){ //请注意当前发布路径地址是 取值
      console.warn('this.form.fileAddress.value',this.form.fileAddress.value)
      return this.form.fileAddress.value?.split('/')?.[0]?.trim()||''
      return Array.isArray(this.form.fileAddress.value)?this.form.fileAddress.value[0]: (this.form.fileAddress.value.split('/')?.[0]?.trim()||'')
    }
  },
  methods: {
    selectChangeProjectGroup(v){ // 选择项目分组
      this.form.ips.value='' // 初始化清空
      this.addIpEd=false // 初始化清空
      this.appUIArr=[] // 动态表单
      this.description=[] // 文件映射列表
      this.mappings=[]// 清空加白标签
      this.pushFailStatus=false // 默认可以发布
      this.form=deleteProperty(this.form,['env','label','fileAddress','projectId','gitAddress','gitlabUserName','gitlabBranch','projectChoose','groupChoose','jobId','jobName'])
      const selected=this.projectArr.find(x=>x.project_group===v)||{};
      this.environments=selected.environments?.map(x=>({
        ...x,
        label:x.environment,
        value:x.environment,
      }))||[]
      console.log(this.form,'--------')
    },
    selectChangeProjectGroupEnv(v){ //选择项目环境
      this.appUIArr=[] // 动态表单
      this.description=[] // 文件映射列表
      this.pushFailStatus=false // 默认可以发布
      this.mappings=this.environments.find(x=>x.environment===v)?.mappings?.map(x=>({
        ...x,
        value:x.file_path
      }))||[]
      this.form=deleteProperty(this.form,['label','fileAddress','projectId','gitAddress','gitlabUserName','gitlabBranch','projectChoose','groupChoose','jobId','jobName'])
    },
   async selectAddFileChange(v){ // 选择加白标签
      try {
        this.form.ips.value='' // 初始化清空
      this.addIpEd=false // 初始化清空
      const file=this.mappings.find(x=>x.label===v)||{}
      const project_id=file.project_id||''
      this.form.fileAddress.value=''
      console.warn('加白标签为project_id==》project_id',project_id,'映射路径==>',file.file_path,'mappings:',this.mappings)
      const ret=await this.$get(this.baseURL + this.site.ipWhiteAdd+'?projectId='+project_id)
      console.warn('加白标签为project_id==》请求/ipAddWhite/list',ret)
      this.form.gitlabUserName.value=ret.object?.git_user_name
      this.form.gitlabBranch.value=ret.object?.git_branch
      this.form.gitAddress.value=ret.object?.git_url
      this.form.projectId.value=ret.object?.id
      this.form.projectChoose.value=ret.object?.push_project_name
      this.form.groupChoose.value=ret.object?.push_group_name
      
      // 加白ip列表
      const {object:ipCode=''}=  await this.$get(this.baseURL+this.site.ipAddWhiteGetGitLabFile,{projectId:project_id,address:file.file_path})||{}
      console.warn('已经加白的iP',ipCode)

      this.textarea=ipCode;
      this.form.fileAddress.value=file.file_path||''
      const {object}=await this.$get(this.baseURL + this.site.ipAddWhiteGetPushApps,{
        projectId:ret.object?.push_job_id,
        environment:ret.object?.push_environment,
        groupId:ret.object?.push_group_id,
        pushJobId:ret.object?.push_job_id,
      })

      this.form.jobName.value=object?.name
      this.form.jobId.value=object?.id+''
      const parameters=typeof JSON.parse(object.parameters)==='string'?JSON.parse(JSON.parse(object.parameters)):JSON.parse(object.parameters)
     
      console.warn(this.site.ipAddWhiteGetPushApps,'接口获取的结果是',object,'parameters===>',parameters)
    //  const parameters=newParameters
      const description=parameters.map(x=>({...x,description:this.trimSpace(x.description?.split('\n'))})).filter(x=>x.description)[0]?.description||[]
      this.description=description // 文件映射列表
      console.warn('description文件映射列表',description)

      const choicesArr=parameters.reduce((arr,item)=>{
        const choice=item.choices?.map(x=>x.trim())||[] // 要需要空格，
        console.warn('parameters当中的每一个item',{item})
        arr.push(item.choices)
        return arr
      },[])
      const fileAddress=this.form.fileAddress.value?.split('/')||[]
        console.warn({parameters,description,choicesArr},'parameters', this.description,'this.form.fileAddress.value转换数组=>',fileAddress,'原来的值==>',this.form.fileAddress.value)
        const appUIArr=[]
        parameters.forEach(item=>{
        if(item.type==="ChoiceParameterDefinition"){
          appUIArr.push(item)
          this.form[item.name]=(()=>{
            if(item.name==='project'){
              console.warn('请注意当前发布project时候真实的路径地址是发布文件地址',item.defaultParameterValue?.value)
              // 使用空格
              // 以加白文件路径第一个取值为准。如果有，返回choice里面找到的  ，如果没有，返回默认值
              // const findChoiceItemArr=choicesArr.find(x=>x?.find(j=>j===item.defaultParameterValue?.value?.trim()))||[]
              const findChoiceItemArr=choicesArr.find(x=>x?.find(j=>j.includes(fileAddress?.[0])))||[]
              // const findChoiceItem=findChoiceItemArr.find(x=>x===item.defaultParameterValue?.value?.trim())||''
              const findChoiceItem=findChoiceItemArr.find(x=>x.includes(fileAddress?.[0]))||'';
              console.warn('加白文件截取取第一个---》',fileAddress?.[0],'请注意当前发布真实的路径地址是带有空格findChoiceItem->',findChoiceItem?findChoiceItem:'无数据表示不可以发布','从choices中比对',choicesArr,)
              return findChoiceItem|| ((defaultV)=>{
                  if(!defaultV.includes(fileAddress?.[0])){
                    console.warn('当前发布文件路径与choices数组里面没有，默认值也不同，不允许发布了','默认值是',defaultV,'加白文件截取取第一个---》',fileAddress?.[0],!defaultV.includes(fileAddress?.[0]))
                    this.pushFailStatus=true // 不允许发布
                  }else{
                    this.pushFailStatus=false // 允许发布
                  }
                  return defaultV
              })(item.defaultParameterValue?.value)
              const findChoice=choicesArr.find(x=>x.find(j=>j.includes()))
              if((findChoiceItem.includes(fileAddress?.[0]))){
                return findChoiceItem
              }else{
                return fileAddress?.[0]
              }
            }else{
              const first=fileAddress?.[0]
              console.warn('优先匹配-》first',first)
              let firstUrl=''
            // 以ebpay第choicesArr为准筛选取值为准。如果有匹配默认值，返回choice里面找到的值  ，如果没有，返回默认值
              const findUatArr=choicesArr.find(x=>x?.find(j=>j===item.defaultParameterValue?.value||j.includes(item.defaultParameterValue?.value)))||[]
              const findUat=findUatArr.find(x=>(x===item.defaultParameterValue?.value||x.includes(item.defaultParameterValue?.value)))
              if(findUat!==first){
                if(findUatArr.find(x=>x===first)){
                  firstUrl=first
                }
              }
              console.warn('优先匹配-》前提需要是绝对相等firstUrl',firstUrl,'ebpay:item.defaultParameterValue?.value默认值找到存在数组findUatArr',findUatArr,'其次匹配的是findUat',findUat,'默认值是',item.defaultParameterValue?.value)
              return firstUrl||findUat||item.defaultParameterValue?.value
            }
          })()
        }
      })
      this.appUIArr=appUIArr.map(ui=>({
        ...ui,
        // choices:ui.choices.map(choice=>choice.trim())
      }))

      } catch (error) {
        
      }finally {
      }




    },

    placeholderTips(v){
        switch (v) {
          case 'projectName':
            return '请选择项目分组'
          case 'env':
            if(this.form.projectName.value){
              return '请选择项目环境'
            }else{
              return '请先选择项目分组'
            }
          case 'label':
            if(this.form.env.value){
              return '请选择加白标签'
            }else{
              return '请先选择项目环境'
            }
          default:
            break;
        }
    },
   openDrawer(){
      if(this.form.fileAddress.value===''){
        return this.$message.warning('请先选择加白标签')
      }
      this.drawer=true
    },
    handleClose(){
      this.drawer=false
    },
    trimSpace(val) {
      val?.shift()
      return val?.filter(item => item.trim() !== "")
    },
        /** 发布 */
    release() {
      // return
        let that = this;
        if (!this.title) {
          that.$message.warning('请输入流程标题');
          return;
        }
        if(!this.form.projectName.value){
            that.$message.warning('请选择项目分组');
            return;
        }
        if(!this.form.ipRemake.value){
          this.$message.warning('请输入IP注释内容');
          return;
        }
        if(!this.form.ips.value){
          this.$message.warning('请输入加白IP');
          return;
        }
        if(this.ipIsTrue){
          this.$message.warning('请检查加白IP输入是否正确');
          return;
        }
        if(this.chongFu){
          this.$message.warning('IP输入不允许重复');
          return;
        }
        if(this.addIpEd){
          this.$message.warning('IP输入与加白过的IP不允许重复');
          return;
        }
        if(this.bol){
          this.$message.warning('请检查IP是否大于255');
          return;
        }
        if(this.pushFailStatus) return   this.$message.warning('不允许发布，当前发布路径地址不匹配');
        let contValue = [{ status: "申请详情" }];
        this.submitForm['paramMap']=[]
        // this.submitForm['jobId']={name: '发布应用', id: 'jobId', value: ''}
        for (const key in this.form) {
          console.log(this.form[key],'this.form[key]',typeof this.form[key]!=='object',this.submitForm['paramMap'])
          if (Object.hasOwnProperty.call(this.form, key)) {
            if(typeof this.form[key]!=='object' ){
              this.submitForm['paramMap'].push({
                  id:key,
                  name:key,
                  value:this.form[key]
                })
            } else{
              this.submitForm[key]=this.form[key]
            }
          }
      }
        for (let value in this.submitForm) {
          if(Array.isArray(this.submitForm[value])){
            let v=this.submitForm['paramMap'];
            if(Array.isArray(v)){
                const i=v.some(x=>x.name==="action_type"||x.name==='SERVER_NAME')
                if(i){
                  v=v.filter(x=>x.name!=='project')
                }
            }
            delete this.submitForm['paramMap']
            this.submitForm['paramMap']={
              id:'paramMap',
              name:'paramMap',
              value:v
            }
          }
          if(value==='fileAddress'){
            this.submitForm[value]={
              id:value,
              name:this.submitForm[value].name,
              value:typeof this.submitForm[value].value==='string'?this.submitForm[value].value: this.submitForm[value].value[this.submitForm[value].value.length-1]
            }
          }
          contValue.push(this.submitForm[value]);
        }
  console.warn('this.form',this.form,'this.submitForm',this.submitForm,'发布入参数是==》',[contValue])
        that.disabled = true;
        that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
          detail: JSON.stringify([contValue]),
          type: that.modelKey,
          userId: that.userId,
          title: that.title,
          // 草稿ID
          draftId: that.draftId
        }).then((res) => {
          if (res.code == 0) {
            this.pushFailStatus=false
            that.$message.success(res.msg);
            that.disabled = false;
            that.$emit('jump');
            this.ipIsTrue=false;
            this.bol=false
          } else {
            that.disabled = false;
            that.$message.error(res.msg);
          }
        }).catch((err) => {
          that.$message.error(err);
        });
    },

    releasePush() {
      // return
        let that = this;
        if (!this.title) {
          that.$message.warning('请输入流程标题');
          return;
        }
        if(!this.form.projectName.value){
            that.$message.warning('请选择项目分组');
            return;
        }
        if(!this.form.ipRemake.value){
          this.$message.warning('请输入IP注释内容');
          return;
        }
        if(!this.form.ips.value){
          this.$message.warning('请输入加白IP');
          return;
        }
        if(this.ipIsTrue){
          this.$message.warning('请检查加白IP输入是否正确');
          return;
        }
        if(this.chongFu){
          this.$message.warning('IP输入不允许重复');
          return;
        }
        if(this.addIpEd){
          this.$message.warning('IP输入与加白过的IP不允许重复');
          return;
        }
        if(this.bol){
          this.$message.warning('请检查IP是否大于255');
          return;
        }
        if(this.pushFailStatus) return   this.$message.warning('不允许发布，当前发布路径地址不匹配');
        let contValue = [{ status: "申请详情" }];
        this.submitForm['paramMap']=[]
        // this.submitForm['jobId']={name: '发布应用', id: 'jobId', value: ''}
        for (const key in this.form) {
          console.log(this.form[key],'this.form[key]',typeof this.form[key]!=='object',this.submitForm['paramMap'])
          if (Object.hasOwnProperty.call(this.form, key)) {
            if(typeof this.form[key]!=='object' ){
              this.submitForm['paramMap'].push({
                  id:key,
                  name:key,
                  value:this.form[key]
                })
            } else{
              this.submitForm[key]=this.form[key]
            }
          }
      }
        for (let value in this.submitForm) {
          if(Array.isArray(this.submitForm[value])){
            let v=this.submitForm['paramMap'];
            if(Array.isArray(v)){
                const i=v.some(x=>x.name==="action_type"||x.name==='SERVER_NAME')
                if(i){
                  v=v.filter(x=>x.name!=='project')
                }
            }
            delete this.submitForm['paramMap']
            this.submitForm['paramMap']={
              id:'paramMap',
              name:'paramMap',
              value:v
            }
          }
          if(value==='fileAddress'){
            this.submitForm[value]={
              id:value,
              name:this.submitForm[value].name,
              value:typeof this.submitForm[value].value==='string'?this.submitForm[value].value: this.submitForm[value].value[this.submitForm[value].value.length-1]
            }
          }
          contValue.push(this.submitForm[value]);
        }
  console.warn('this.form',this.form,'this.submitForm',this.submitForm,'发布入参数是==》',[contValue])
        that.disabled = true;

        const logData = {
          detail: JSON.stringify([contValue]),
          type: that.modelKey,
          userId: that.userId,
          title: that.title,
          // 草稿ID
          draftId: that.draftId
        }

        console.warn(logData, 'logData===>', (that.baseURL + that.site.taskStart + "/" + that.modelId))

        // that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        //   detail: JSON.stringify([contValue]),
        //   type: that.modelKey,
        //   userId: that.userId,
        //   title: that.title,
        //   // 草稿ID
        //   draftId: that.draftId
        // }).then((res) => {
        //   if (res.code == 0) {
        //     this.pushFailStatus=false
        //     that.$message.success(res.msg);
        //     that.disabled = false;
        //     that.$emit('jump');
        //     this.ipIsTrue=false;
        //     this.bol=false
        //   } else {
        //     that.disabled = false;
        //     that.$message.error(res.msg);
        //   }
        // }).catch((err) => {
        //   that.$message.error(err);
        // });
    },

    /** 关闭窗口 */
    close() {
      this.$emit('refresh');
    },

    handleUploadChang(file) {
      clearTimeout(this.iTime);
      this.iTime = setTimeout(this.handleUpload, 500);
    },
    handleUploadRemove(file, fileList) {
      this.handleUpload();
    },
    uploadFile(file) {
      this.fileData.append('file', file.file);
    },
       /** 多文件上传处理 */
    handleUpload() {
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
      }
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
            self.uploadText = '选取图片';
            self.uploadIcon = 'el-icon-paperclip';
            self.uploadLoading = false;
          } else {
            self.form.upload.files = [];
            self.$message.info("上传0个图片");
            self.uploadText = '选取图片';
            self.uploadIcon = 'el-icon-paperclip';
            self.uploadLoading = false;
          }
        } else {
          self.$message.error(res.msg);
        }
      });
    },
  },
  data() {
    return {
      devPush: false,
      uploadIcon: 'el-icon-paperclip',
      uploadLoading: false,
      uploadText: '选取图片',
      pushFailStatus:false,
      mappings:[],
      environments:[],//项目环境
      projectArr:[], // 初始选择总的数据集合
      projectGroup:[], // 项目名称
      addIpEd:false,
      drawer:false,
      textarea:'',

      chongFu:false,
      bol:false,
      ipIsTrue:false,
      appUIArr:[],
      title: '',
      defaultParameterValue:[],
      description:[],
      submitForm:{},

      form: {
        projectName: { id: 'projectName', name: '项目分组', value: '' }, 
        env: { id: 'env', name: '项目环境', value: '' }, 

        label: { id: 'label', name: '加白标签', value: '' }, 
        // fileAddress: { id: 'fileAddress', name: '文件路径', value: [] },
        fileAddress: { id: 'fileAddress', name: '加白文件路径', value: '' },

        projectId: { id: 'projectId', name: '项目ID', value: '' }, 
        gitAddress: { id: 'gitAddress', name: "git路径", value: '' },

        gitlabUserName: { id: 'gitlabUserName', name: "gitLab用户名", value: '' },
        gitlabBranch: { id: 'gitlabBranch', name: 'gitLab分支', value: '' },
       
       
       upload: { id: 'upload', name: '图片上传', value: '' },

        projectChoose: { id: 'projectChoose', name: '发布项目',  value: '' },
        groupChoose: { id: 'groupChoose', name: '发布分组',  value: '' },

        jobId:{name: '发布应用', id: 'jobId', value: ''}, // 发布应用 一个取id
        jobName: {name: '发布应用', id: 'jobName', value: ''},// 发布应用 一个取name

        publishFileAddress: {name: '发布文件地址', id: 'publishFileAddress', value: ''},

        
        ipRemake: { id: 'ipRemake', name: 'IP注释',  value: '' },
        pushRemake:{ id: 'pushRemake', name: '发布说明',  value: '' },
        
        remake: { id: 'remake', name: '备注',  value: '' },
        ips: { id: 'ips', name: '加白IP',  value: '' },

        inventory:{name: 'inventory', id: 'inventory', value: ''},
  
      },

      disabled: false,
    }
  },

  created() {
    this.$get(this.baseURL + this.site.ipAddGetProjectMapping).then(res=>{
        const {code,object}=res;
        if(code===0){
          this.projectArr=object;
          this.projectGroup=object.map(res=>({
            label:res.project_group,
            value:res.project_group,
          }))
        }
      }
    )
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };

    const msUsername = sessionStorage.getItem('ms_username');
    if (msUsername == 880707) {
      this.devPush = true
    }
  },

  components:{
    monaco
  }
  
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
.font{
  ::v-deep{
    .is-disabled{
      .el-input__inner{
        color:   rgb(96, 98, 102,0.9)
      }
    }
  }
}
</style>