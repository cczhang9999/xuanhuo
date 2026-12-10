<template>
  <div class="drawer-body">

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

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.ipAddress.name}}</td>
              <td colspan="3">
                <el-input :placeholder="'请输入' + form.ipAddress.name" size="small" suffix-icon="el-icon-edit"
                  v-model="form.ipAddress.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.communication_tools.name}}</td>
              <td>
                <el-select multiple v-model="form.communication_tools.arr" class="select-width" size="small"
                  :placeholder="'请选择' + form.communication_tools.name">
                  <el-option v-for="item in toolsOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td"><span class="tag">*</span>{{form.communication_platform.name}}</td>
              <td>
                <el-select multiple v-model="form.communication_platform.arr" class="select-width" size="small"
                  :placeholder="'请选择' + form.communication_platform.name">
                  <el-option v-for="item in platformOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.permanent.name}}</td>
              <td>
                <el-switch v-model="form.permanent.value" @change="handlePermanent" active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.closeTime.name}}</td>
              <td>
                <el-date-picker type="datetime" class="select-width" v-model="form.closeTime.value"
                  :picker-options="expireTimeOption" size="small"
                  :placeholder=" !form.permanent.value ? '请设置' + form.closeTime.name : '永久开通'" align="right"
                  :clearable="false" :editable="false" :disabled="form.permanent.value"
                  @change="handleDate(form.closeTime.value)">
                </el-date-picker>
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
      toolsOptions: [
        {
          value: 'QQ',
          label: 'QQ'
        }, {
          value: 'WeChat',
          label: 'WeChat'
        }, {
          value: 'Skype',
          label: 'Skype'
        }, {
          value: 'Telegram',
          label: 'Telegram'
        }
      ],
      platformOptions: [
        {
          value: '工作机',
          label: '工作机'
        }, {
          value: '办公电脑',
          label: '办公电脑'
        },
      ],
      radio: 1,
      title: '',
      disabled: false,
      form: {
        ipAddress: { id: 'ipAddress', name: 'IP地址', value: '' },
        communication_tools: { id: 'communication_tools', name: '通讯工具', value: '', arr: [] },
        communication_platform: { id: 'communication_platform', name: '开通平台', value: '', arr: [] },
        permanent: { id: 'permanent', name: '是否永久开通', value: false },
        closeTime: { id: 'closeTime', name: '开通后关闭时间', value: '' },
        remark: { id: 'remark', name: '备注', value: '' }
      },
      activeNames: ['1'],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      }
    }
  },
  created() {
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
      if (!that.form.ipAddress.value) {
        that.$message.warning('输入' + that.form.ipAddress.name);
        return;
      }
      if (that.form.communication_tools.arr.length == 0) {
        that.$message.warning('请选择' + that.form.communication_tools.name);
        return;
      }
      if (that.form.communication_platform.arr.length == 0) {
        that.$message.warning('请选择' + that.form.communication_platform.name);
        return;
      }
      if (!that.form.permanent.value && that.form.closeTime.value == '') {
        that.$message.warning('请设置' + that.form.closeTime.name);
        return;
      }

      that.form.communication_tools.value = that.form.communication_tools.arr.join("、");
      that.form.communication_platform.value = that.form.communication_platform.arr.join("、");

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