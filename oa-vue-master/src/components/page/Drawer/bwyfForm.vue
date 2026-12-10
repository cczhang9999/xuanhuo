<template>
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
      <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="handleAddGroup">新增应用类型
      </el-button>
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

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.environment.name}}</td>
                  <td colspan="3">
                    <el-select v-model="form.environment.value" class="select-width" size="small"
                      :placeholder="'请选择' + form.environment.name">
                      <el-option v-for="item in environmentOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.releaseTime.name}}</td>
                  <td>
                    <el-radio-group v-model="form.releaseTime.radio" @change="handeleSelectDate">
                      <el-radio :label="1">审批完上线</el-radio>
                      <el-radio :label="2">指定时间</el-radio>
                    </el-radio-group>
                  </td>
                  <td>
                    <el-date-picker type="datetime" class="select-width" v-model="form.releaseTime.value"
                      :picker-options="expireTimeOption" size="small" placeholder="指定上线时间" align="right"
                      :clearable="false" :editable="false" :disabled="form.releaseTime.disabledTime"
                      @change="handleDate(form.releaseTime.value)">
                    </el-date-picker>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.releaseRemark.name}}</td>
                  <td colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.releaseRemark.name"
                      v-model="form.releaseRemark.value">
                    </el-input>
                  </td>
                </tr>

                <tr class="tr">
                  <td class="td"><span class="tag">*</span>{{form.ifUploadJT.name}}</td>
                  <td colspan="3">
                    <el-tooltip effect="dark" placement="right">
                      <div slot="content">上传审批批准的截图，用以跳过领导审批环节<br />截图的内容将展示给后续的节点审批人工判断</div>
                      <el-switch v-model="form.ifUploadJT.value"
                        active-text="是" inactive-text="否">
                      </el-switch>
                    </el-tooltip>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </el-col>

        <el-col :span="12">
          <div class="table-main-right">
            <div class="table-main-item-tag">
              <el-alert :closable="false" show-icon title="提示：运维的更新顺序按从上到下填写的应用类型依次更新。" type="warning"></el-alert>
            </div>
            <table class="table table-item" v-for="(group, index) of group" :key="index">
              <tbody>
                <tr v-for="(info, index) of group" :key="index">
                  <td class="td"><span v-if="info.id == 'appType'" class="tag">*</span>{{info.name}}</td>
                  <td v-if="info.id == 'appType'">
                    <el-radio-group v-model="info.value" @change="handleSelectAppType(info)">
                      <el-radio v-for="(item, index) of appTypeOption" :label="item">{{item}}</el-radio>
                      <div class="inline">
                        <el-input size="small" v-model="info.other" :disabled="info.disabled" suffix-icon="el-icon-edit"
                          placeholder="请输入其他应用类型名称">
                        </el-input>
                      </div>
                    </el-radio-group>
                  </td>
                  <td v-else colspan="3">
                    <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + info.name" v-model="info.value">
                    </el-input>
                  </td>
                </tr>

                <el-tooltip effect="dark" content="删除此项" placement="top">
                  <div v-if="index > 0" class="delete-icon" @click="handleDeleItem(index)">
                    <i class="el-icon-circle-close"></i>
                  </div>
                </el-tooltip>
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
      environmentOptions: [
        {
          value: '预发环境',
          label: '预发环境'
        }, {
          value: '生产环境',
          label: '生产环境'
        }
      ],
      appTypeOption: ['前端', '后端', '微服务', '其他'],
      title: '',
      disabled: false,
      form: {
        environment: { id: 'environment', name: '上线环境', value: '' },
        releaseTime: { id: 'releaseTime', name: '上线时间', value: '审批完上线', radio: 1, disabledTime: true },
        releaseRemark: { id: 'releaseRemark', name: '上线说明', value: '' },
        comboBox: { id: 'comboBox', name: '上线信息', value: '', children: [] },
        ifUploadJT: { id: 'ifUploadJT', name: '截图审批', value: false }
      },
      group: [
        [
          { id: 'appType', name: '应用类型', value: '前端', disabled: true, other: '' },
          { id: 'repository', name: '仓库地址', value: '' },
          { id: 'branch', name: '分支', value: '' },
          { id: 'commit', name: '上线commit', value: '' },
          { id: 'rollbackCommit', name: '回滚commit', value: '' },
          { id: 'releaseRemark', name: '操作备注', value: '' }
        ]
      ],
      activeNames: ['1', '2', '3'],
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
            if (that.form[key].disabledTime == true || that.form[key].disabledTime == false) {
              that.form[key].disabledTime = item.disabledTime;
            }
            if (that.form[key].radio && item.radio) {
              that.form[key].radio = item.radio;
            }
            if (that.form[key].children && item.children) {
              that.group = item.children;
            }
          }
        }
      });
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.releaseTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 默认时间 */
    defaultTime() {
      const date = new Date();
      date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
      date.setTime(date.setHours(1, 0, 0, 0));
      return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 上线时间选择 */
    handeleSelectDate(value) {
      if (value == 2) {
        this.form.releaseTime.disabledTime = false;
        this.form.releaseTime.value = this.defaultTime();
      } else {
        this.form.releaseTime.disabledTime = true;
        this.form.releaseTime.value = '审批完上线';
      }
    },

    /**上线信息-->应用类型-->其他 */
    handleSelectAppType(info) {
      if (info.value == '其他') {
        info.disabled = false;
      } else {
        info.other = '';
        info.disabled = true;
      }
    },

    /**新增上线信息 */
    handleAddGroup() {
      let item = [
        { id: 'appType', name: '应用类型', value: '前端', disabled: true, other: '' },
        { id: 'repository', name: '仓库地址', value: '' },
        { id: 'branch', name: '分支', value: '' },
        { id: 'commit', name: '上线commit', value: '' },
        { id: 'rollbackCommit', name: '回滚commit', value: '' },
        { id: 'releaseRemark', name: '操作备注', value: '' }
      ];
      this.group.push(item);
    },

    /**删除上线信息 */
    handleDeleItem(index) {
      if (index != 0) {
        this.group.splice(index, 1);
      }
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      that.form.comboBox.children = that.group;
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
      if (!that.form.environment.value) {
        that.$message.warning('请选择' + that.form.environment.name);
        return;
      }
      if (!that.form.releaseRemark.value) {
        that.$message.warning('输入' + that.form.releaseRemark.name);
        return;
      }

      let valve = true;
      that.group.map(item => {
        item.map(obj => {
          if (obj.value == '其他' && obj.other == '') {
            valve = false;
            return;
          }
          if (obj.value == '其他' && obj.other != '') {
            obj.value = obj.other;
          }
        })
      })

      if (!valve) {
        that.$message.warning('请输入其他应用类型');
        return;
      }

      that.form.comboBox.children = that.group;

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