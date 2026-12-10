<template>
    <!-- 服务器下线流程 -->
    <div class="drawer-body">
  
      <div class="button-header">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
            <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
              @click="release">发 布</el-button>
            <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
            </el-button>
          </el-col>
          <el-col :span="12">
            <div class="button-header-right">
            <div class="upload-button">
              <el-button @click="uploadData" type="primary" size="small" :icon="uploadIcon2">
                {{uploadText2}}
              </el-button>
            </div>
            
            </div>
          </el-col>
        </el-row>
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
  
                  <tr>
                    <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
                    <td>
                      <el-select v-model="form.project.value" size="small" class="select-width"
                        :placeholder="'请选择' + form.project.name">
                        <el-option v-for="item in projectOptions" :key="item.value" :label="item.label"
                          :value="item.value">
                        </el-option>
                      </el-select>
                    </td>
  
                    <td class="td"><span class="tag">*</span>{{form.isOuter.name}}</td>
                    <td>
                      <el-switch v-model="form.isOuter.value"
                        active-text="是" inactive-text="否">
                      </el-switch>
                    </td>
                  </tr>
                  <tr v-if="form.project.value==='ZF'">
                    <td class="td"><span class="tag">*</span>{{form.domainTagBelong.name}}</td>
                    <td>
                      <el-select :clearable="true" @clear="clear" v-model="form.domainTagBelong.value" size="small" class="select-width"
                        :placeholder="'请选择' + form.domainTagBelong.name">
                        <el-option v-for="item in domainTagBelongOptions" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                      </el-select>
                    </td>
                    <td class="td"><span class="tag">*</span>{{form.ambience.name}}</td>
                    <td>
                      <el-select :clearable="true" @clear="clearAmbience" v-model="form.ambience.value" size="small" class="select-width"
                        :placeholder="'请选择' + form.ambience.name">
                        <el-option v-for="item in envOptions" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                      </el-select>
                    </td>
                </tr>
                  <tr>
                    <td class="td"><span class="tag">*</span>{{form.offlineTime.name}}</td>
                    <td>
                      <el-date-picker type="datetime" class="select-width" v-model="form.offlineTime.value"
                        :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.offlineTime.name"
                        align="right" :clearable="false" :editable="false" @change="handleDate(form.offlineTime.value)">
                      </el-date-picker>
                    </td>
  
                    <td class="td">{{form.isRoom.name}}</td>
                    <td>
                      <el-switch v-model="form.isRoom.value"
                        active-text="是" inactive-text="否">
                      </el-switch>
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
                        placeholder="接单人在审批环节填写"
                        class="select-width"
                        :clearable="false"
                        :editable="false"
                      />
                    </td>
                  </tr>
          
                  <tr>
                    <td class="td">{{form.sourceRemark.name}}</td>
                    <td colspan="3">
                      <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.sourceRemark.name"
                        v-model="form.sourceRemark.value">
                      </el-input>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="table-main-item">
              <table class="table">
                <tbody>
                  <tr class="tr">
                    <td class="td title-width">{{form.upload.name}}</td>
                    <td class="upload">
                      <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                        :http-request="uploadFile" multiple :limit="10" ref="upload" :on-change="handleUploadChang"
                        :on-remove="handleUploadRemove">
                        <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading"
                          >{{uploadText}}
                        </el-button>
                        <div class="trigger-tag">
                          <el-alert title="请注意：文件名称不要使用英文逗号。" type="warning" show-icon :closable="false"></el-alert>
                        </div>
                      </el-upload>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </el-col>
  
          <el-col :span="12">
            <div class="table-main-right">
              <div class="parent">
                <el-table :data="tableData" stripe border size="medium" class="table_fw">
                  <el-table-column align="center" prop="domainName" label="服务器主机名">
                    <template slot-scope="scope">
                      <el-input v-if="scope.row.isAdd" class="filter-item" size="small"  placeholder="服务器主机名" v-model="scope.row.domainName" clearable/>
                      <span v-else>{{scope.row.domainName}}</span>
                    </template>
                  </el-table-column>
                  <el-table-column align="center" prop="outerIP" label="服务器外网IP">
                    <template slot-scope="scope">
                      <el-input v-if="scope.row.isAdd" class="filter-item" size="small"  placeholder="服务器外网IP" v-model="scope.row.outerIP" clearable/>
                      <span v-else>{{scope.row.outerIP}}</span>
                    </template>
                  </el-table-column>
                  <el-table-column align="center" prop="innerIP" label="服务器内网IP">
                    <template slot-scope="scope">
                      <el-input v-if="scope.row.isAdd" class="filter-item" size="small"  placeholder="服务器内网IP" v-model="scope.row.innerIP" clearable/>
                      <span v-else>{{scope.row.innerIP}}</span>
                    </template>
                  </el-table-column>
                  <el-table-column align="center" prop="remark" label="备注" width="100">
                    <template slot-scope="scope">
                      <el-input v-if="scope.row.isAdd" class="filter-item" size="small"  placeholder="备注" v-model="scope.row.remark" clearable/>
                      <span v-else>{{scope.row.remark}}</span>
                    </template>
                  </el-table-column>
                   <el-table-column align="center" prop="remark" label="备注" width="70">
                    <template slot="header">
                      <el-button size="small" type="primary" icon="el-icon-plus" @click="handleAddGroup"></el-button>
                    </template>
                    <template slot-scope="scope">
                       <el-button  plain type="danger" size="small" icon="el-icon-close" @click="handleRemoveGroup(scope.$index, scope.row)"></el-button>
                    </template>
                  </el-table-column>
                </el-table>
                
              </div>
            </div>
          </el-col>
          <el-col :span="12" class="export_pane" v-if="isExport">
            <div class="table-main-right">
              <div class="parent">
                <el-col :span="24">
                  <el-tooltip effect="dark" content="关闭导入面板" placement="top">
                    <div class="delete-icon"  @click="handleDeleItem()">
                      <el-button plain type="danger" size="small" @click="handleDeleItem" icon="el-icon-close"></el-button>                   
                    </div>
                  </el-tooltip>
                  <el-form size="small" label-position="left" class="demo-ruleForm">
                    <el-form-item>
                      <el-input :placeholder="'服务器主机名,服务器外网IP,服务器内网IP,备注\nhuji01,192.168.0.1,8.8.8.8,JP\nzhuji02,192.168.0.2,6.8.8.8,JP\nzhuji03,,7.8.8.8\n\n一行一条，最多200行'" type="textarea" :rows="20" v-model="textarea_csv">
                      </el-input>
                      <div>{{stepone}}/200</div>
                    </el-form-item>
                    <el-form-item>
                      <el-row :gutter="20">
                        <el-col :span="6">
                          <el-button type="primary" style="width:100%" @click="handleCsvText" icon="el-icon-tickets">数据一键格式化</el-button>
                        </el-col>
                        <el-col :span="7">
                          <el-button type="primary" style="width:100%" @click="handleTemp" icon="el-icon-tickets">下载模板</el-button>
                        </el-col>
                        <el-col :span="10">
                          <el-button type="primary" style="width:100%" @click="submitCsvText" icon="el-icon-check">确认提交</el-button>
                        </el-col>
                      </el-row>
                    </el-form-item>
                  </el-form>
                </el-col>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </template>
  
  <script>
  import { parseTime } from "@/utils/validate";
  import XLSX from 'xlsx';
  import { uPfiterIpAdress } from '@/utils/validate'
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
        iTime: null,
        uploadText: '选取文件',
        uploadIcon: 'el-icon-paperclip',
        uploadLoading: false,
        expectTimeRadio: 1,
        specifiedExpectTime: '',
  
        uploadText2: '批量导入',
        uploadIcon2: 'el-icon-upload2',
        uploadLoading2: false,
        domainTagBelongOptions: [
          {
            value: 'ZF',
            label: 'ZF'
          }, {
            value: 'DC',
            label: 'DC'
          }, {
            value: 'BIB',
            label: 'BIB'
          }, {
            value: 'CW',
            label: 'CW'
          }
        ],
        envOptions: [
          {
            value: '预发环境',
            label: '预发环境'
          }, {
            value: '测试环境',
            label: '测试环境'
          }, {
            value: '开发环境',
            label: '开发环境'
          }, {
            value: '生产环境',
            label: '生产环境'
          }
        ],
        projectOptions: [
          // {
          //   value: 'OUB',
          //   label: 'OUB'
          // }, {
          //   value: 'BW',
          //   label: 'BW'
          // }, {
          //   value: 'ZF',
          //   label: 'ZF'
          // }, {
          //   value: 'HOUTU',
          //   label: 'HOUTU'
          // }, {
          //   value: 'MIYOU',
          //   label: 'MIYOU'
          // }, {
          //   value: 'MIDOU',
          //   label: 'MIDOU'
          // }, {
          //   value: 'DOUQIU',
          //   label: 'DOUQIU'
          // }, {
          //   value: 'DJ',
          //   label: 'DJ'
          // }, {
          //   value: 'WANQD',
          //   label: 'WANQD'
          // }, {
          //   value: '中台',
          //   label: '中台'
          // }, {
          //   value: 'PAPA',
          //   label: 'PAPA'
          // }
        ],
        title: '',
        disabled: false,
        form: {
          details: { id: 'details', name: '机器列表', value: '', children: [] },
          project: { id: 'project', name: '所属项目', value: '' },
          domainTagBelong: {id:"domainTagBelong",name:"ZF子分组",value:''},
          ambience: {id:"ambience",name:"部署环境",value:''},
  
          isOuter: { id: 'isOuter', name: '是否走外部审批', value: false },
          offlineTime: { id: 'offlineTime', name: '服务器下线时间', value: this.defaultTime() },
          isRoom: { id: 'isRoom', name: '是否是机房机器', value: false },
          upload: { id: 'upload', name: '附件上传', value: '' },
          sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
        },
        group: [
          {
            textarea_csv: ''
          }
        ],
        isExport: false,
        tableData: [],
        textarea_csv: '',
        stepone: 0,
        activeNames: ['1', '2'],
        expireTimeOption: {
          disabledDate(date) {
            return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
          },
          shortcuts: [{
            text: '20分钟后',
            onClick(picker) {
              const date = new Date();
              date.setTime(date.setMinutes(date.getMinutes() + 20));
              picker.$emit('pick', date);
            }
          }, {
            text: '凌晨1点',
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
              date.setTime(date.setHours(1, 0, 0, 0));
              picker.$emit('pick', date);
            }
          }, {
            text: '凌晨3点',
            onClick(picker) {
              const date = new Date();
              date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
              date.setTime(date.setHours(3, 0, 0, 0));
              picker.$emit('pick', date);
            }
          }]
        }
      }
    },
    computed: {},
    watch: {
      textarea_csv(value) {
        // let content = value.replace(/\n/g, ',')
        let content = value
        content = content.split(/[\n]/).filter(d => d)
        this.stepone = content.length
      }
    },
    created() {
      let token = sessionStorage.getItem("token");
      this.Authorization = {
        Authorization: "bearer " + token,
      };
      /** 从草稿箱进入 */
      if (this.detail) {
        this.handleEditDraft(JSON.parse(this.detail));
      }
    },
    mounted(){
      this.initConfData();
      this.initExpectTimeFromCommon();
      this.syncExpectFromOfflineTime(false);
    }, // mounted
  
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
          const offline = this.form.offlineTime && this.form.offlineTime.value;
          this.specifiedExpectTime = offline
            || parseTime(new Date(), '{y}-{m}-{d} {h}:{i}:{s}');
        }
        this.commonExpectDate = this.specifiedExpectTime;
      },
      onSpecifiedExpectTimeChange(val) {
        this.commonExpectDate = val || '';
      },
      syncExpectFromOfflineTime(forceSpecified) {
        const offline = this.form.offlineTime && this.form.offlineTime.value;
        if (!offline) {
          return;
        }
        const formatted = typeof offline === 'string'
          ? offline
          : parseTime(offline, '{y}-{m}-{d} {h}:{i}:{s}');
        if (forceSpecified || this.expectTimeRadio === 2 || isExpectByProcessValue(this.commonExpectDate)) {
          this.expectTimeRadio = 2;
          this.specifiedExpectTime = formatted;
          this.commonExpectDate = formatted;
        }
      },
      clearAmbience(){
        this.form.ambience.value=''
      },
      clear(){
        this.form.domainTagBelong.value=''
      },
      /**
       * 得到配置相关数据
       * 2022-05-18
       */
      initConfData() {
        this.$getConfCode('serviceOfflineProcess', this, 'projectOptions');
      }, // initConfData
      /** 回显草稿箱内容 */
      handleEditDraft(data) {
        let that = this;
        that.title = that.theTitle;
        data.forEach(item => {
          for (let key in that.form) {
            if (that.form[key].id == item.id) {
              that.form[key].value = item.value;
              if (that.form[key].children && item.children) {
                let list = []
                item.children.forEach(item => {
                  const param = {
                    domainName: item[0].value || '',
                    outerIP: item[2].value  || '',
                    innerIP: item[1].value  || '',
                    remark: item[3].value  || ''
                  }
                  
                  list.push(param)
                });
                this.tableData = list
              }
            }
          }
        });
      },
      uploadData() {
        this.isExport = true
      },
      /**
       * 提交数据到table中
       */
      submitCsvText() {
        if (!this.textarea_csv) {
          this.$message.warning('请输入导入的服务器');
          return;
        }
        this.handleCsvText()
        let list = []
        let isOK = false
        let fLine = true;
        this.textarea_csv.split('\n').forEach(item => {
          if (fLine) {
            if (item.indexOf('服务器') !== -1) {
              // 存在 服务器 内容，认为是表头，直接到下一条
              return;
            }
            fLine = false;
          }
          const itemData = item.split(',')
          if((itemData[1] && !uPfiterIpAdress(itemData[1].trim()).flag) || (itemData[2] && !uPfiterIpAdress(itemData[2].trim()).flag)) {
            isOK= true
          }
          const param = {
            domainName: itemData[0] || '',
            outerIP: itemData[1].trim() || '',
            innerIP: itemData[2].trim() || '',
            remark: itemData[3] || ''
          }
          
          list.push(param)
        });
        if(isOK) {
          this.$message.warning('导入服务器列表第二和第三项必须为IP');
          return;
        }
        this.tableData = list
      },
      /**
       * 格式化数据
       */
      handleCsvText() {
        // let content = this.textarea_csv.replace(/\n/g, ',')
        let content = this.textarea_csv
        content = content.replace(/\t/g, ",")
        content = content.split(/[\n]/).filter(d => d)
        for (let i = 0; i < content.length; i++) {
          let cont = content[i];
          cont = cont.trim();
          if (cont.indexOf(" ") == -1) {
            content[i] = cont.replace(/\s/g, ",")
          }
        }
        
        this.textarea_csv = content.join('\n')
        this.stepone = content.length
      },
      /**
       * 下载模板
       */
      handleTemp(){
        
        let Header = [['服务器主机名', '服务器外网IP', '服务器内网IP', '备注']];
        let exportArr = [
          ['zhuji01', '192.168.0.1', '8.8.8.8', 'JP'],
          ['zhuji02', '192.168.0.2', '6.8.8.8', 'JP'],
          ['zhuji03', '', '7.8.8.8', ''],
          [],
          [],
          [],
          ['说明：\r一行一条，最多200行\r'],
        ];
  
        // 官方文档中的描述：converts an array of arrays of JS data to a worksheet.
        const headerWs = XLSX.utils.aoa_to_sheet(Header);
        const ws = XLSX.utils.sheet_add_json(headerWs, exportArr, {skipHeader: true, origin: "A2" });
  
        /* 新建空workbook，然后加入worksheet */
        const wb = XLSX.utils.book_new();
  
        // 可以自定义下载之后的sheetname
        XLSX.utils.book_append_sheet(wb, ws, "导入服务器模板");
  
        /* 生成xlsx文件 */
        XLSX.writeFile(wb, "导入服务器模板.xlsx");
  
      },
  
      /** 格式化时间，并联动期望时间 */
      handleDate(value) {
        this.form.offlineTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
        this.syncExpectFromOfflineTime(true);
      },
  
      /** 默认时间 */
      defaultTime() {
        const date = new Date();
        date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
        date.setTime(date.setHours(1, 0, 0, 0));
        return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
      },
       /** 删除 */
      handleRemoveGroup(index, row){
        this.tableData.splice(index, 1);
      },
      /** 添加配置项 */
      handleAddGroup() {
        const param = {
          isAdd: true,
          domainName: '',
          outerIP: '',
          innerIP: '',
          remark: ''
        }
        this.tableData.push(param)
      },
  
      /**删除配置项 */
      handleDeleItem() {
        this.textarea_csv = ''
        this.isExport = false
      },
      tableDataSub() {
        let detailData = []
        this.tableData.forEach(res => {
          const detail = [
            { id: 'domainName', name: '服务器主机名', value: res['domainName'] },
            { id: 'innerIP', name: '服务器内网IP', value: res['innerIP'] },
            { id: 'outerIP', name: '服务器外网IP', value: res['outerIP'] },
            { id: 'remark', name: '备注', value: res['remark'] }
          ];
          detailData.push(detail)
        });
        this.form.details.children = detailData
      },
  
      /** 保存草稿 */
      handleSaveDraft() {
        let that = this;
        that.tableDataSub()
        let contValue = [];
        for (let value in that.form) {
          contValue.push(that.form[value]);
        }
        let formData = new FormData();
        formData.append('title', that.title);
        formData.append('processDefinitionId', that.modelId);
        formData.append('formKey', that.formKey);
        formData.append('modelKey', that.modelKey);
        formData.append('userId', that.userId);
        formData.append('detail', JSON.stringify(contValue));
        that.$putFormData(that.baseURL + that.site.addDraftProcess, formData).then((res) => {
          if (res.code == 0) {
            that.$message.success('保存草稿成功! 请稍后在草稿箱查看编辑。');
          } else {
            that.$message.error(res.msg);
          }
        }).catch((err) => {
          that.$message.error(err);
        });
      },
  
      /** 发布 */
      release() {
        let that = this;
        that.tableDataSub()
        if (!that.title) {
          that.$message.warning('请输入流程标题');
          return;
        }
        if (!that.form.project.value) {
          that.$message.warning('请选择' + that.form.project.name);
          return;
        }
        let valve = true;
        that.form.details.children.map(item => {
          item.map(obj => {
            if (obj.id == 'domainName' && obj.value == '') {
              valve = false;
              return;
            }
          })
        })
  
        if (!valve) {
          that.$message.warning('请填写完整的机器列表信息');
          return;
        }
        if (that.form.project.value!=='ZF') {
          delete this.form.domainTagBelong
          delete this.form.ambience
        }else{
          if(!this.form.domainTagBelong.value) return this.$message.warning('请选择' + that.form.domainTagBelong.name);
          if(!this.form.ambience.value) return this.$message.warning('请选择' + that.form.ambience.name);
        }
        if (that.expectTimeRadio === 2 && !that.specifiedExpectTime) {
          that.$message.warning('请选择指定时间');
          return;
        }
        that.commonExpectDate = that.expectTimeRadio === 1
          ? EXPECT_BY_PROCESS
          : that.specifiedExpectTime;
  
        let contValue = [{ status: "申请详情" }];
        for (let value in that.form) {
          contValue.push(that.form[value]);
        }
  
        that.disabled = true;
        that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
          detail: JSON.stringify([contValue]),
          keyWord: that.form.project.value, // 2022-05-18
          type: that.modelKey,
          userId: that.userId,
          title: that.title,
          // 草稿ID
          draftId: that.draftId
        }).then((res) => {
          if (res.code == 0) {
            that.$message.success(res.msg);
            that.disabled = false;
            that.$emit('jump');
          } else {
            that.disabled = false;
            that.$message.error(res.msg);
          }
        }).catch((err) => {
          that.$message.error(err);
        });
  
      },
  
      /** 关闭窗口 */
      close() {
        this.$emit('refresh');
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
                  self.$message.warning(data[i].result + '，请在上传列表中删除后尝试重新上传或联系管理员。');
                } else {
                  self.form.upload.files.push({ value: data[i].fileName, link: data[i].filePath });
                  setTimeout(() => {
                    self.$message.success("上传文件成功" + '：' + data[i].fileName);
                  }, 500);
                }
              }
              self.uploadText = '选取文件';
              self.uploadIcon = 'el-icon-paperclip';
              self.uploadLoading = false;
            } else {
              self.form.upload.files = [];
              self.$message.info("上传0个文件");
              self.uploadText = '选取文件';
              self.uploadIcon = 'el-icon-paperclip';
              self.uploadLoading = false;
            }
          } else {
            self.$message.error(res.msg);
          }
        });
      },
      uploadFile(file) {
        this.fileData.append('file', file.file);
      },
      handleUploadChang(file) {
        clearTimeout(this.iTime);
        this.iTime = setTimeout(this.handleUpload, 500);
      },
      handleUploadRemove(file, fileList) {
        this.handleUpload();
      }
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
    color: #909399;
    font-size: 12px;
  }
  .export_pane{
    padding-top: 10px;
  }
  .demo-ruleForm {
   width: 100%;
  }
  .table_fw {
    max-height: 408px;
    overflow-y: auto;
  }
  .delete-icon {
    top: auto;
    right: 1.4%;
  }
  </style>