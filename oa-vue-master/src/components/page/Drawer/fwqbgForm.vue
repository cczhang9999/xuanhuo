<template>
  <div class="drawer-body">
    <!-- 服务器配置变更流程 -->
    <div class="button-header">
      <el-row :gutter="10">
         <el-col :span="12">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>
         </el-col>

      <el-col :span="12">
        <div class="button-header-right">
      <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="handleAddGroup">添加配置项</el-button>
        </div>
      </el-col>
      </el-row>
      <!-- <el-button v-if="!detail" size="small" type="info" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
      </el-button> -->
    </div>

        <div class="table-main">
      <el-row :gutter="10">
        <el-col :span="12">
          <div class="table-main-left">
            <div class="table-main-header-title">{{header}}</div>
        <table class="table">
          <tbody>

            <tr>
              <td class="td"><span class="tag">*</span>流程标题</td>
              <td colspan="3">
                <el-input placeholder="请输入流程标题" v-model="title" size="small" suffix-icon="el-icon-edit">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td">{{form.configChangeReason.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.configChangeReason.name"
                  v-model="form.configChangeReason.value">
                </el-input>
              </td>
            </tr>

            <tr>
              <td class="td"><span class="tag">*</span>{{form.applyTime.name}}</td>
              <td>
                <el-date-picker type="datetime" class="select-width" v-model="form.applyTime.value"
                  :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.applyTime.name"
                  align="right" :clearable="false" :editable="false" @change="handleDate(form.applyTime.value)">
                </el-date-picker>
              </td>

              <td class="td"><span class="tag">*</span>{{form.project.name}}</td>
              <td>
                <el-select v-model="form.project.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.project.name">
                  <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.ambience.name}}</td>
              <td>
                <el-select v-model="form.ambience.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.ambience.name">
                  <el-option v-for="item in ambienceOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
              </td>

              <td class="td">{{form.serviceConfigChange.name}}</td>
              <td>
                <el-select v-model="form.serviceConfigChange.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.serviceConfigChange.name">
                  <el-option v-for="item in serviceConfigOptions" :key="item.value" :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
              </td>
            </tr>

            <tr class="tr">
              <td class="td">{{form.correlationApp.name}}</td>
              <td colspan="3">
                <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.correlationApp.name"
                  v-model="form.correlationApp.value">
                </el-input>
              </td>
            </tr>

            <tr class="tr">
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

        <el-col :span="12">
        <div class="table-main-right">
        <div class="parent relative parent-item" v-for="(item, num) of group" :key="num">

          <table class="table tr-bg child">
            <tbody>
              <tr class="" v-for="(info, index) of item.slice(0, 8)" :key="index">
                <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                <td>

                  <el-tooltip v-if="info.id == 'plateform'" effect="dark" content="如果当下列表不满足需求，输入自定义信息后按回车即可。"
                    placement="left">
                    <el-select v-model="info.value" class="select-width" size="small" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in plateformOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'area'" effect="dark" content="如果当下列表不满足需求，输入自定义信息后按回车即可。"
                    placement="left">
                    <el-select v-model="info.value" class="select-width" size="small" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'system'" effect="dark" content="如果当下列表不满足需求，输入自定义信息后按回车即可。"
                    placement="left">
                    <el-select v-model="info.value" class="select-width" size="small" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in systemOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-input v-else-if="info.id == 'ip'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d.]/ig,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'CPU'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d]/g,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'ram'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d]/g,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'disk'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d]/g,'')">
                  </el-input>

                  <el-input v-else :placeholder="'请输入' + info.name" v-model="info.value" size="small" type="textarea"
                    autosize>
                  </el-input>

                </td>
              </tr>
            </tbody>
          </table>

          <table class="table tr-bg child child-width">
            <tbody>
              <tr v-for="(info, number) of item.slice(8, 16)" :key="number">
                <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                <td>
                  <el-tooltip v-if="info.id == 'nplateform'" effect="dark" content="如果当下列表不满足需求，输入自定义信息后按回车即可。"
                    placement="left">
                    <el-select v-model="info.value" class="select-width" size="small" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in plateformOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'narea'" effect="dark" content="如果当下列表不满足需求，输入自定义信息后按回车即可。"
                    placement="left">
                    <el-select v-model="info.value" class="select-width" size="small" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in areaOptions" :key="item.value" :label="item.label" :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-tooltip v-else-if="info.id == 'nsystem'" effect="dark" content="如果当下列表不满足需求，输入自定义信息后按回车即可。"
                    placement="left">
                    <el-select v-model="info.value" class="select-width" size="small" :placeholder="'请选择' + info.name"
                      filterable allow-create default-first-option>
                      <el-option v-for="item in systemOptions" :key="item.value" :label="item.label"
                        :value="item.value">
                      </el-option>
                    </el-select>
                  </el-tooltip>

                  <el-input v-else-if="info.id == 'nip'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d.]/ig,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'nCPU'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d]/g,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'nram'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d]/g,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'ndisk'" :placeholder="'请输入' + info.name" v-model="info.value"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^\d]/g,'')">
                  </el-input>

                  <el-input v-else :placeholder="'请输入' + info.name" v-model="info.value" size="small" type="textarea"
                    autosize>
                  </el-input>

                </td>
              </tr>
            </tbody>
          </table>

          <el-tooltip effect="dark" content="删除此项" placement="top">
            <div v-if="num > 0" class="delete-icon delete-icon-top" @click="handleDeleItem(num)">
              <i class="el-icon-circle-close"></i>
            </div>
          </el-tooltip>
        </div>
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
      serviceConfigOptions: [
        {
          value: '服务器升级配置',
          label: '服务器升级配置'
        }, {
          value: '服务器降低配置',
          label: '服务器降低配置'
        }, {
          value: '服务器重装系统',
          label: '服务器重装系统'
        }
      ],
      ambienceOptions: [
        {
          value: '测试',
          label: '测试'
        }, {
          value: '隔离',
          label: '隔离'
        }, {
          value: '预发',
          label: '预发'
        }, {
          value: '生产',
          label: '生产'
        }
      ],
      projectOptions: [
        {
          value: 'OUB',
          label: 'OUB'
        }, {
          value: 'BW',
          label: 'BW'
        }, {
          value: 'ZF',
          label: 'ZF'
        }, {
          value: 'HOUTU',
          label: 'HOUTU'
        }, {
          value: 'MIYOU',
          label: 'MIYOU'
        }, {
          value: 'MIDOU',
          label: 'MIDOU'
        }, {
          value: 'DOUQIU',
          label: 'DOUQIU'
        }
      ],
      plateformOptions: [
        {
          value: '台湾机房',
          label: '台湾机房'
        }, {
          value: '日本机房',
          label: '日本机房'
        }, { // add 2024-04-08
          value: '香港机房',
          label: '香港机房'
        }, {
          value: '小院机房',
          label: '小院机房'
        }, {
          value: '阿里云',
          label: '阿里云'
        }, {
          value: '谷歌云',
          label: '谷歌云'
        }, {
          value: '微软云',
          label: '微软云'
        }, {
          value: '华为云',
          label: '华为云'
        }, {
          value: '腾讯云',
          label: '腾讯云'
        }, {
          value: '亚马逊云',
          label: '亚马逊云'
        }
      ],
      areaOptions: [
        {
          value: '香港',
          label: '香港'
        }, {
          value: '台湾',
          label: '台湾'
        }, {
          value: '深圳',
          label: '深圳'
        }, {
          value: '日本',
          label: '日本'
        }, {
          value: '新加坡',
          label: '新加坡'
        }, {
          value: '菲律宾',
          label: '菲律宾'
        },
      ],
      systemOptions: [
        {
          value: 'CentOS 8.0',
          label: 'CentOS 8.0'
        }, {
          value: 'CentOS 7.8',
          label: 'CentOS 7.8'
        }, {
          value: 'CentOS 7.7',
          label: 'CentOS 7.7'
        }, {
          value: 'CentOS 7.6',
          label: 'CentOS 7.6'
        }, {
          value: 'CentOS 7.5',
          label: 'CentOS 7.5'
        }, {
          value: 'CentOS 7.4',
          label: 'CentOS 7.4'
        }, {
          value: 'Windows Server 2019',
          label: 'Windows Server 2019'
        }, {
          value: 'Windows Server 2016',
          label: 'Windows Server 2016'
        }, {
          value: 'Windows Server 2012',
          label: 'Windows Server 2012'
        }, {
          value: 'Ubuntu 18.04',
          label: 'Ubuntu 18.04'
        }, {
          value: 'Ubuntu 16.04',
          label: 'Ubuntu 16.04'
        },
      ],
      title: '',
      disabled: false,
      form: {
        configChangeReason: { id: 'configChangeReason', name: '配置变更原因', value: '' },

        applyTime: { id: 'applyTime', name: '申请时间', value: this.defaultTime() },

        project: { id: 'project', name: '所属项目', value: '' },

        ambience: { id: 'ambience', name: '部署环境', value: '' },

        serviceConfigChange: { id: 'serviceConfigChange', name: '服务器配置变更', value: '' },

        correlationApp: { id: 'correlationApp', name: '关联应用', value: '' },

        content: { id: 'content', name: '机器配置', value: '', children: [] },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      group: [
        [
          { id: 'ip', name: 'IP(old)', value: '', tag: true },
          { id: 'CPU', name: 'CPU(old)', value: '', tag: true },
          { id: 'ram', name: '内存(old)', value: '', tag: true },
          { id: 'disk', name: '磁盘(old)', value: '', tag: true },
          { id: 'plateform', name: '平台(old)', value: '', tag: true },
          { id: 'area', name: '所在地区(old)', value: '' },
          { id: 'system', name: '操作系统(old)', value: '' },
          { id: 'other', name: '其他需求(old)', value: '' },

          { id: 'nip', name: 'IP(new)', value: '', tag: true },
          { id: 'nCPU', name: 'CPU(new)', value: '', tag: true },
          { id: 'nram', name: '内存(new)', value: '', tag: true },
          { id: 'ndisk', name: '磁盘(new)', value: '', tag: true },
          { id: 'nplateform', name: '平台(new)', value: '', tag: true },
          { id: 'narea', name: '所在地区(new)', value: '' },
          { id: 'nsystem', name: '操作系统(new)', value: '' },
          { id: 'nother', name: '其他需求(new)', value: '' }
        ]
      ],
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
            if (that.form[key].children && item.children) {
              that.group = item.children;
            }
          }
        }
      });
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.applyTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 默认时间 */
    defaultTime() {
      const date = new Date();
      date.setTime(date.getTime() + 24 * 60 * 60 * 1000);
      date.setTime(date.setHours(1, 0, 0, 0));
      return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 添加配置项 */
    handleAddGroup() {
      let item = [
        { id: 'ip', name: 'IP(old)', value: '', tag: true },
        { id: 'CPU', name: 'CPU(old)', value: '', tag: true },
        { id: 'ram', name: '内存(old)', value: '', tag: true },
        { id: 'disk', name: '磁盘(old)', value: '', tag: true },
        { id: 'plateform', name: '平台(old)', value: '', tag: true },
        { id: 'area', name: '所在地区(old)', value: '' },
        { id: 'system', name: '操作系统(old)', value: '' },
        { id: 'other', name: '其他需求(old)', value: '' },

        { id: 'nip', name: 'IP(new)', value: '', tag: true },
        { id: 'nCPU', name: 'CPU(new)', value: '', tag: true },
        { id: 'nram', name: '内存(new)', value: '', tag: true },
        { id: 'ndisk', name: '磁盘(new)', value: '', tag: true },
        { id: 'nplateform', name: '平台(new)', value: '', tag: true },
        { id: 'narea', name: '所在地区(new)', value: '' },
        { id: 'nsystem', name: '操作系统(new)', value: '' },
        { id: 'nother', name: '其他需求(new)', value: '' }
      ];
      this.group.push(item);
    },

    /**删除配置项 */
    handleDeleItem(index) {
      if (index != 0) {
        this.group.splice(index, 1);
      }
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      that.form.content.children = that.group;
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
      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }
      if (!that.form.ambience.value) {
        that.$message.warning('请选择' + that.form.ambience.name);
        return;
      }

      let valve = true;
      that.group.map(item => {
        item.map(val => {
          if (val.id == 'ip' && val.value == '' ||
            val.id == 'nip' && val.value == '') {
            valve = false;
            return;
          }
          if (val.id == 'CPU' && val.value == '' ||
            val.id == 'nCPU' && val.value == '') {
            valve = false;
            return;
          }
          if (val.id == 'ram' && val.value == '' ||
            val.id == 'nram' && val.value == '') {
            valve = false;
            return;
          }
          if (val.id == 'disk' && val.value == '' ||
            val.id == 'ndisk' && val.value == '') {
            valve = false;
            return;
          }
          if (val.id == 'plateform' && val.value == '' ||
            val.id == 'nplateform' && val.value == '') {
            valve = false;
            return;
          }
        })
      })

      if (!valve) {
        that.$message.warning('请填写完整的机器配置信息');
        return;
      }

      that.form.content.children = that.group;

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