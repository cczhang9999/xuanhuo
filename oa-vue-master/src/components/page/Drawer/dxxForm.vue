<template>
  <div class="drawer-body">
      <!-- 域名下线流程 -->
    <div class="button-header">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
      </el-button>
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

            <!-- <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.ipAddress.name}}</td>
              <td colspan="3">
                <el-input :placeholder="'请输入' + form.ipAddress.name" size="small" suffix-icon="el-icon-edit"
                  v-model="form.ipAddress.value">
                </el-input>
              </td>
            </tr> -->

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.domainType.name}}</td>
              <td>
                <el-select  v-model="form.domainType.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.domainType.name">
                  <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
               </tr>
            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.project.name">
                  <el-option v-for="item in platformOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>
            <tr class="tr" v-if="form.project.value==='CW'">
              <td class="td" ><span class="tag">*</span>{{form.domainTagBelong.name}}</td>
              <td colspan="3">
                 <el-select  v-model="form.domainTagBelong.value"  class="select-width" size="small"
                 :placeholder="'请选择' + form.domainTagBelong.name">
                  <el-option v-for="item in domainTagBelongOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>
            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.domain.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="域名下线前务必通知各部门即将下线域名，失去焦点后校验域名" v-model="form.domain.value" @blur="onBlurCheck()">
                </el-input>
              </td>
            </tr>
            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.sourceRemark.name}}</td>
              <td colspan="3">
                 <el-select  v-model="form.sourceRemark.value"  class="select-width" size="small"
                  placeholder="下线原因（确保业务部门知晓此域名不再使用）">
                  <el-option v-for="item in sourceOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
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
                  placeholder="域名组审批接单人填写"
                  class="select-width"
                  :clearable="false"
                  :editable="false"
                />
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.remark.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.remark.name" v-model="form.remark.value">
                </el-input>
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
import { parseTime } from "@/utils/validate";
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
        }, 
        {
          value: 'CW',
          label: 'CW'
        }
      ],
      typeOptions: [
        {
          value: '普通域名',
          label: '普通域名'
        }, {
          value: '备案域名',
          label: '备案域名'
        }
      ],
      platformOptions: [
        // {
        //   value: 'KST',
        //   label: 'KST'
        // }, {
        //   value: 'BFW',
        //   label: 'BFW'
        // },
        // {
        //   value: 'CW',
        //   label: 'CW'
        // }, {
        //   value: '公共',
        //   label: '公共'
        // },
      ],
      sourceOptions:[
        {
          value: '被墙',
          label: '被墙'
        }, {
          value: '多地区被墙',
          label: '多地区被墙'
        },
        {
          value: '移动被墙',
          label: '移动被墙'
        }, {
          value: '联通被墙',
          label: '联通被墙'
        },
        {
          value: '电信被墙',
          label: '电信被墙'
        }, {
          value: '被污染',
          label: '被污染'
        },
         {
          value: '其他',
          label: '其他'
        },
      ],
      radio: 1,
      title: '',
      disabled: false,
      expectTimeRadio: 1,
      specifiedExpectTime: '',
      form: {
        domainTagBelong: {id:"domainTagBelong",name:"ZF子分组",value:''},
        domainType: { id: 'domainType', name: '域名类型', value: '' },
        project: { id: 'project', name: '审批组', value: ''},
        domain: { id: 'domain', name: '域名', value: '' },
        sourceRemark: { id: 'sourceRemark', name: '下线原因', value: '' },
        remark: { id: 'remark', name: '备注', value: '' }
      },
      activeNames: ['1'],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      },
      check:[],
      notify:null
    }
  },
  created() {
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
  },
  mounted(){
    this.initConfData();
    this.initExpectTimeFromCommon();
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
        this.specifiedExpectTime = parseTime(new Date(), '{y}-{m}-{d} {h}:{i}:{s}');
      }
      this.commonExpectDate = this.specifiedExpectTime;
    },
    onSpecifiedExpectTimeChange(val) {
      this.commonExpectDate = val || '';
    },
    /**
     * 得到配置相关数据
     * 2024-03-20
     */
    initConfData() {
      this.$getConfCode('domainOfflineProcess', this, 'platformOptions');
    }, // initConfData
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
            if (that.form[key].arr && item.arr) {
              that.form[key].arr = item.arr;
            }
          }
        }
      });
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.closeTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 是否永久开通 */
    handlePermanent(value) {
      if (value) {
        this.form.closeTime.value = '';
      }
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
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
      if (!that.title) {
        that.$message.warning('请输入流程标题');
        return;
      }
      if (!that.form.domainType.value) {
        that.$message.warning('请输入' + that.form.domainType.name);
        return;
      }
      if(this.form.project.value==='CW'){
        if (!that.form.domainTagBelong.value) {
          return that.$message.warning('请输入' + that.form.domainTagBelong.name);
        }
      }else{
        that.form.domainTagBelong.value=''
      }

       if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }
     if (!that.form.domain.value) {
        that.$message.warning('请输入' + that.form.domain.name);
        return;
      }
      if (!that.form.sourceRemark.value) {
        that.$message.warning('请输入' + that.form.sourceRemark.name);
        return;
      }
      if (that.expectTimeRadio === 2 && !that.specifiedExpectTime) {
        that.$message.warning('请选择指定时间');
        return;
      }
      that.commonExpectDate = that.expectTimeRadio === 1
        ? EXPECT_BY_PROCESS
        : that.specifiedExpectTime;
      that.check = [];
      that.realRelease();
      // 再次进行域名校验 2024-01-10
      // if(this.notify){
      //   this.notify.close()
      // }
      // that.$get(that.baseURL + that.site.domainOfflineCheck, {
      //   domainContent:that.form.domain.value
      // }).then((res) => {
      //   if (res.code == 0) {
      //       // that.$message.success(res.msg);
      //       that.check = [];
      //       that.realRelease();
      //   } else {
      //       that.check = res.msg.split("\n")
      //        const h = that.$createElement;
      //        let newDatas = []
      //     for (let i in that.check ) {
      //         newDatas.push(h('p', null, that.check[i]));
      //     }
      //     if(newDatas.length>0){
      //       that.notify =  that.$notify({
      //         title: '域名校验失败',
      //         customClass: "messagetext",//自定义类名
      //         dangerouslyUseHTMLString: true,
      //         message: h('div', null, newDatas),
      //         type: 'warning',
      //         duration: 5000
      //       });
      //     }
       
      //   }
      // }).catch((err) => {
      //   that.$message.error(err);
      // });



      // if(this.check.length>0){
      //    const h = this.$createElement;
      //      let newDatas = []
      //   for (let i in this.check ) {
      //       newDatas.push(h('p', null, this.check[i]));
      //   }
      //   if(newDatas.length>0){
      //       this.$notify({
      //       title: '域名校验失败',
      //       customClass: "messagetext",//自定义类名
      //       dangerouslyUseHTMLString: true,
      //       message: h('div', null, newDatas),
      //       type: 'warning',
      //       duration: 15000
      //       });
      //   }
      //   return
      // }
      // let contValue = [{ status: "申请详情" }];
      // for (let value in that.form) {
      //   contValue.push(that.form[value]);
      // }
      // that.disabled = true;
      // that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
      //   detail: JSON.stringify([contValue]),
      //   type: that.modelKey,
      //   userId: that.userId,
      //   title: that.title,
      //   // 草稿ID
      //   draftId: that.draftId
      // }).then((res) => {
      //   if (res.code == 0) {
      //     that.$message.success(res.msg);
      //     that.disabled = false;
      //     that.$emit('jump');
      //   } else {
      //     that.disabled = false;
      //     that.$message.error(res.msg);
      //   }
      // }).catch((err) => {
      //   that.$message.error(err);
      // });

    }, // release

    /**
     * 真正提交 2024-01-10
     */
    realRelease() {
      let that = this;
      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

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
    }, // realRelease

    /** 关闭窗口 */
    close() {
      this.$emit('refresh');
    },
    onBlurCheck(){
        let that = this;
      
        if(!that.form.domain.value) return
        if(this.notify){
          this.notify.close()
        }

      //   that.$get(that.baseURL + that.site.domainOfflineCheck, {
      //   domainContent:that.form.domain.value
      // }).then((res) => {
      //   if (res.code == 0) {
      //       // that.$message.success(res.msg);
      //       this.check = []
      //   } else {
      //       this.check = res.msg.split("\n")
      //        const h = this.$createElement;
      //        let newDatas = []
      //   for (let i in this.check ) {
      //       newDatas.push(h('p', null, this.check[i]));
      //   }
      //   if(newDatas.length>0){
      //    this.notify =  this.$notify({
      //       title: '域名校验失败',
      //       customClass: "messagetext",//自定义类名
      //       dangerouslyUseHTMLString: true,
      //       message: h('div', null, newDatas),
      //       type: 'warning',
      //       duration: 5000
      //     });
      //   }
       
      //   }
      // }).catch((err) => {
      //   that.$message.error(err);
      // });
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
  color: #e6a23c;
  font-size: 12px;
}
.messagetext {
  word-wrap: break-word;
  word-break: break-all;
}

</style>