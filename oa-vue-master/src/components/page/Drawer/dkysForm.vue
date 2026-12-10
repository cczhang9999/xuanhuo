<template>
  <!-- 端口映射/专用出口映射流程 -->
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
      <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="handleAddGroup">添加配置项</el-button>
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
              <td class="td"><span class="tag">*</span>{{form.mappingType.name}}</td>
              <td colspan="3">
                <el-radio-group v-model="form.mappingType.value" @change="handleMappingType">
                  <el-radio label="端口映射">端口映射</el-radio>
                  <el-radio label="专用出口映射">专用出口映射</el-radio>
                </el-radio-group>
              </td>
            </tr>

            <tr class="tr">
              <td class="td"><span class="tag">*</span>{{form.platform.name}}</td>
              <td>
                <el-select v-model="form.platform.value" class="select-width" size="small"
                  :placeholder="'请选择' + form.platform.name">
                  <el-option v-for="item in platformOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>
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
              <td class="td"><span class="tag">*</span>{{form.permanent.name}}</td>
              <td>
                <el-switch v-model="form.permanent.value" @change="handlePermanent" active-text="是" inactive-text="否">
                </el-switch>
              </td>

              <td class="td">{{form.closeTime.name}}</td>
              <td>
                <el-date-picker type="datetime" class="select-width" v-model="form.closeTime.value"
                  :picker-options="expireTimeOption" size="small"
                  :placeholder=" !form.permanent.value ? '请设置' + form.closeTime.name : '永久映射'" align="right"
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
          <div class="table-main-item">
          <table class="table">
            <tbody>
              <tr class="tr">
                <td class="td td-width"><span class="tag">*</span>{{form.upload.name}}</td>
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
          <table class="table child tr-bg relative" v-for="(group, index) of group" :key="index">
            <tbody>
              <tr v-for="(info, index) of group" :key="index">
                <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
                <td>
                  <el-switch v-if="info.id == 'doubleLine'" v-model="info.value" active-text="是" inactive-text="否">
                  </el-switch>

                  <el-input v-else-if="info.id == 'innerIP'" :placeholder="'请输入' + info.name" v-model="info.value" type="textarea" :autosize="{ minRows: 2 }"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'innerPort'" :placeholder="'请输入' + info.name" v-model="info.value" type="textarea" :autosize="{ minRows: 2 }"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'whiteList'" :placeholder="'请输入' + info.name" v-model="info.value" type="textarea" :autosize="{ minRows: 2 }"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')">
                  </el-input>

                  <el-input v-else-if="info.id == 'mappingIP'" :placeholder="'请输入' + info.name" v-model="info.value" type="textarea" :autosize="{ minRows: 2 }"
                    size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')">
                  </el-input>

                  <el-select v-else-if="info.id == 'protocol'" v-model="info.value" class="select-width" size="small"
                    :placeholder="'请选择' + info.name">
                    <el-option v-for="item in protocolOption" :key="item.value" :label="item.label" :value="item.value">
                    </el-option>
                  </el-select>

                  <el-input v-else :placeholder="'请输入' + info.name" v-model="info.value" size="small" type="textarea" :autosize="{ minRows: 2 }"
                    suffix-icon="el-icon-edit">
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
      iTime: null,
      uploadText: '选取文件',
      uploadIcon: 'el-icon-paperclip',
      uploadLoading: false,

      platformOptions: [
        {
          value: 'BIGDB大数据',
          label: 'BIGDB大数据'
        // }, { // del 2023-05-09 为了脱敏
        //   value: 'YB大数据',
        //   label: 'YB大数据'
        }, {
          value: 'DB',
          label: 'DB'
        }
      ],

      projectOptions: [
        // {
        //   value: 'SKG',
        //   label: 'SKG'
        // }, {
        // //   value: 'Y0', // del with 117 2021-12-03 
        // //   label: 'Y0'
        // // }, {
        // //   value: 'Y1',
        // //   label: 'Y1'
        // // },{
        // //   value: 'Y2',
        // //   label: 'Y2'
        // // },{
        // //   value: 'Y3',
        // //   label: 'Y3'
        // // }, {
        // //   value: 'YB',
        // //   label: 'YB'
        // // }, {
        //   value: 'OB',
        //   label: 'OB'
        // }
      ],

      protocolOption: [
        {
          value: 'ALL',
          label: 'ALL'
        }, {
          value: 'TCP',
          label: 'TCP'
        }, {
          value: 'UDP',
          label: 'UDP'
        }
      ],

      title: '',
      disabled: false,
      form: {
        mappingType: { id: 'mappingType', name: '映射类型', value: '端口映射' },
        platform: { id: 'platform', name: '平台', value: '' },
        project: { id: 'project', name: '项目', value: '' },
        contents: { id: 'contents', name: '加白信息', value: '', children: [] },
        permanent: { id: 'permanent', name: '是否永久映射', value: false },
        closeTime: { id: 'closeTime', name: '取消映射时间', value: '' },
        upload: { id: 'upload', name: '附件上传', value: '', files: [] },
        remark: { id: 'remark', name: '备注', value: '' }
      },
      group: [],
      item_DK: [
        { id: 'protocol', name: '协议', value: '', tag: true },
        { id: 'innerIP', name: '源IP', value: '', tag: true },
        { id: 'innerPort', name: '源端口', value: '', tag: true },
        { id: 'mappingIP', name: '映射后的源端口', value: '', tag: true },
        { id: 'whiteList', name: '白名单', value: '', tag: true },
        { id: 'doubleLine', name: '是否多线路', value: false },
        { id: 'remark', name: '备注', value: '' }
      ],
      item_CK: [
        { id: 'innerIP', name: '源IP', value: '', tag: true },
        { id: 'doubleLine', name: '是否多线路', value: false }
      ],
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      }
    }
  },
  computed: {},
  watch: {},
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
    };
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    }
    this.group.push(this.item_DK);
  },
  mounted(){
    this.initConfData();
  }, // mounted

  methods: {
    /**
     * TODO: 得到配置相关数据
     * 2022-05-18
     */
    initConfData() {
      this.$getConfCode('portMappingProcess', this, 'projectOptions');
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
              that.group = item.children;
            }
          }
        }
      });
    },

    /** 格式化时间 */
    handleDate(value) {
      this.form.closeTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 是否永久映射 */
    handlePermanent(value) {
      if (value) {
        this.form.closeTime.value = '';
      }
    },

    handleMappingType(value) {
      this.group = [];
      if (value == '端口映射') {
        this.group.push(this.item_DK);
      } else {
        this.group.push(this.item_CK);
      }
      
    },

    /** 添加配置项 */
    handleAddGroup() {
      let item = [];
      if (this.form.mappingType.value == '端口映射') {
        item = [
          { id: 'protocol', name: '协议', value: '', tag: true },
          { id: 'innerIP', name: '源IP', value: '', tag: true },
          { id: 'innerPort', name: '源端口', value: '', tag: true },
          { id: 'mappingIP', name: '映射后的源端口', value: '', tag: true },
          { id: 'whiteList', name: '白名单', value: '', tag: true },
          { id: 'doubleLine', name: '是否多线路', value: false },
          { id: 'remark', name: '备注', value: '' }
        ];
        this.group.push(item);
      } else {
        this.$message.warning('专用出口映射无法添加多个');
      }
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
      that.form.contents.children = that.group;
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
      if (!that.form.platform.value) {
        that.$message.warning('请选择' + that.form.platform.name);
        return;
      }
      if (!that.form.project.value) {
        that.$message.warning('请选择' + that.form.project.name);
        return;
      }
      if (!that.form.permanent.value && that.form.closeTime.value == '') {
        that.$message.warning('请设置' + that.form.closeTime.name);
        return;
      }
      if (that.form.upload.files.length <= 0) {
        that.$message.warning('请上传附件');
        return;
      }

      let valve = true;
      that.group.map(function (item, index) {
        for (let i = 0; i < item.length; i++) {

          if (item[i].tag && item[i].value == '') {
            setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列' + item[i].name + '为空');
            }, 500);
            valve = false;
            return;
          }

          // if (item[0].value == '') {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[0].name + '为空');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

          // if (item[1].value == '') {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[1].name + '未填写');
          //   }, 500);
          //   valve = false;
          //   return;
          // } else if (/.*[^\a-zA-Z\d\.\,\n\s\-]+.*/.test(item[1].value)) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[1].name + '填写不正确');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

          // if (item[2].value == '') {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[2].name + '未填写');
          //   }, 500);
          //   valve = false;
          //   return;
          // } else if (/.*[^\a-zA-Z\d\.\,\n\s\-]+.*/.test(item[2].value)) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[2].name + '不能存在除(.)(,)(-)以外的特殊字符与中英文字符');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

          // if (item[3].value == '') {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[3].name + '未填写');
          //   }, 500);
          //   valve = false;
          //   return;
          // } else if (/.*[^\a-zA-Z\d\.\,\n\s\-]+.*/.test(item[3].value)) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[3].name + '不能存在除(.)(,)(-)以外的特殊字符与中英文字符');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

          // if (item[5].value == '') {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列' + item[5].name + '为空');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

        }
      })

      if (!valve) return;

      that.form.contents.children = that.group;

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
</style>