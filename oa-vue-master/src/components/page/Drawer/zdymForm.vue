<template>
  <div class="drawer-body">

    <div class="button-header">
      <el-button  size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回
      </el-button>
      <el-button  size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>

      <el-button v-if="!detail"  size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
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
              <td>
                <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                </el-input>
              </td>
              
              <td class="td"><span class="tag">*</span>{{form.domainType.name}}</td>
              <td>
                <el-select v-model="form.domainType.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.domainType.name">
                  <el-option v-for="item in domainTypeOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.domainTagBelong.name}}</td>
              <td>
                <el-select v-model="form.domainTagBelong.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.domainTagBelong.name">
                  <el-option v-for="item in domainTagOptions" :key="item.id" :label="item.name" :value="item.id">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" size="small" class="select-width"
                  :placeholder="'请选择' + form.project.name">
                  <el-option v-for="item in domainAttributionOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.domainKey.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="域名列表内的内容符合FQDN标准、禁止输入中文,一条域名对应一行。"
                  v-model="form.domainKey.value" onkeyup="value=value.replace(/[\u4e00-\u9fa5]/ig,'')">
                </el-input>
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
        </el-col>
      </el-row>
      </div>
  </div>
</template>

<script>
import { parseTime } from "@/utils/validate";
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
      title: '',
      disabled: false,
      form: {
        domainType: { id: 'domainType', name: '域名类型', value: '' },

        domainTagBelong: { id: 'domainTagBelong', name: '域名项目', value: '', label: '' },

        project: { id: 'project', name: '审批组', value: '' },

        domainKey: { id: 'domainKey', name: '域名列表', value: '' },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      domainTagOptions: [],
      domainAttributionOptions: [
        // // {
        // //   value: 'BW',
        // //   label: 'BW'
        // // }, {
        // //   value: 'Y0',
        // //   label: 'Y0'
        // // }, {
        // //   value: 'Y1',
        // //   label: 'Y1'
        // {
        //   value: 'KST',
        //   label: 'KST'
        // }, {
        //   value: 'BFW',
        //   label: 'BFW'
        // }, {
        //   value: 'CW',
        //   label: 'CW'
        // }, {
        //   value: '公共',
        //   label: '公共'
        // }
      ],
      domainTypeOptions: [
        {
          value: '普通域名',
          label: '普通域名'
        }, {
          value: '备案域名',
          label: '备案域名'
        }, {
          value: '后台域名',
          label: '后台域名'
        }
      ],
    }
  },
  created() {
    this.getDomainProject(); // add 2021-11-09
    this.getDomainTagOptions();
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
  },

  methods: {
    /** 回显草稿箱内容 */
    handleEditDraft(data) {
      let that = this;
      that.title = that.theTitle;
      data.forEach(item => {
        for (let key in that.form) {
          if (that.form[key].id == item.id) {
            that.form[key].value = item.value;
          }
        }
      });
    },
    /**
     * 动态获取审核组选项信息
     * add 2021-11-09
     */
    getDomainProject () {
      let that = this;
      let url = that.baseURL + that.site.basicConfigCode + '?code=domainProject';
      that.$get(url).then((res) => {
        // console.log('getDomainProject ... ', res);
        if (res && res.code === 0 && res.object && res.object.length) {
          let dp = [];
          res.object.forEach((item)=>{
            if (item && item.baseName) {
              dp.push({
                value: item.baseName + '',
                label: item.baseName + '',
              });
            }
          });
          if (dp.length) {
            that.domainAttributionOptions = dp;
          }
        }
      })
    }, // getDomainProject


    /** 获取域名项目 */
    getDomainTagOptions() {
      let that = this;
      that.$get(that.baseURL + that.site.getConfiguration, {
        code: 'domain2',
        url: '/v2/projects?all=1',
      }).then((res) => {
        let res_obj = JSON.parse(res.object);
        that.domainTagOptions = res_obj.data;
      })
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
        that.$message.warning('请选择' + that.form.domainType.name);
        return;
      }
      if (!that.form.domainTagBelong.value) {
        that.$message.warning('请选择' + that.form.domainTagBelong.name);
        return;
      }
      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }
      if (!that.form.domainKey.value) {
        that.$message.warning('域名列表内的内容符合FQDN标准、禁止输入中文,一条域名对应一行。');
        return;
      }

      // 明文显示域名项目
      that.domainTagOptions.forEach(elem => {
        if (that.form.domainTagBelong.value == elem.id) {
          that.form.domainTagBelong.label = elem.name;
        }
      });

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

    },

    /** 关闭窗口 */
    close() {
      this.$emit('refresh');
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
</style>