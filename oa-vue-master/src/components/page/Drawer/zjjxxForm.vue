<template>
  <!-- 中间件下线流程 -->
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
            <el-button type="primary" size="small" icon="el-icon-download" @click="handleDownloadTemplate">下载模板
          </el-button>
          <div class="upload-button">
            <el-tooltip effect="dark" content="批量导入前，请先下载模板，按照模板内的格式填写，再上传该文件。" placement="top">
              <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
                :http-request="uploadFile2" :multiple="false" :limit="1" :show-file-list="false" ref="upload2"
                :on-change="handleUploadChang2">
                <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon2" :disabled="uploadLoading2">
                  {{uploadText2}}
                </el-button>
              </el-upload>
            </el-tooltip>
          </div>
          <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="handleAddGroup">添加配置项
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
              <table class="table child tr-bg relative" v-for="(group, index) of group" :key="index">
                <tbody>
                  <tr v-for="(info, index) of group" :key="index">
                    <td class="td"><span class="tag" v-if="info.id == 'domainName'">*</span>{{info.name}}</td>
                    <td>

                      <el-input v-if="info.id == 'domainName'" :placeholder="'请输入' + info.name" v-model="info.value"
                        size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^a-za-z0-9.-]/ig,'')">
                      </el-input>

                      <el-input v-else-if="info.id == 'innerIP'" :placeholder="'请输入' + info.name" v-model="info.value"
                        size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^0-9.]/ig,'')">
                      </el-input>

                      <el-input v-else-if="info.id == 'outerIP'" :placeholder="'请输入' + info.name" v-model="info.value"
                        size="small" suffix-icon="el-icon-edit" oninput="value=value.replace(/[^0-9.]/ig,'')">
                      </el-input>

                      <el-input v-else :placeholder="'请输入' + info.name" v-model="info.value" size="small"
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

      uploadText2: '批量导入',
      uploadIcon2: 'el-icon-upload2',
      uploadLoading2: false,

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
        // }
      ],
      title: '',
      disabled: false,
      form: {
        details: { id: 'details', name: '机器列表', value: '', children: [] },
        project: { id: 'project', name: '所属项目', value: '' },
        isOuter: { id: 'isOuter', name: '是否走外部审批', value: false },
        offlineTime: { id: 'offlineTime', name: '中间件下线时间', value: this.defaultTime() },
        isRoom: { id: 'isRoom', name: '是否是机房机器', value: false },
        upload: { id: 'upload', name: '附件上传', value: '' },
        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      group: [
        [
          { id: 'domainName', name: '服务器主机名', value: '' },
          { id: 'innerIP', name: '服务器内网IP', value: '' },
          { id: 'outerIP', name: '服务器外网IP', value: '' },
          { id: 'remark', name: '备注', value: '' }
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
  },
  mounted(){
    this.initConfData();
  }, // mounted

  methods: {
    /**
     * 得到配置相关数据
     * 2022-05-18
     */
    initConfData() {
      this.$getConfCode('middlewareOfflineProcess', this, 'projectOptions');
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
      this.form.offlineTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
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
        { id: 'domainName', name: '服务器主机名', value: '' },
        { id: 'innerIP', name: '服务器内网IP', value: '' },
        { id: 'outerIP', name: '服务器外网IP', value: '' },
        { id: 'remark', name: '备注', value: '' }
      ];
      this.group.push(item);
    },

    /**删除配置项 */
    handleDeleItem(index) {
      console.log(index)
      if (index != 0) {
        this.group.splice(index, 1);
      }
    },

    /** 下载模板 */
    handleDownloadTemplate() {
      import('@/vendor/Export2Excel').then(excel => {
        const tHeader = ['服务器主机名', '服务器内网IP', '服务器外网IP', '备注']
        const data = [
          ['1', '1', '1', '']
        ]
        excel.export_json_to_excel({
          header: tHeader,
          data,
          filename: '服务器下线列表',
          autoWidth: true,
          bookType: 'xlsx'
        })
      })
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
      that.form.details.children = that.group;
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

      let valve = true;
      that.group.map(item => {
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

      that.form.details.children = that.group;

      let contValue = [{ status: "申请详情" }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      that.disabled = true;
      that.$post(that.baseURL + that.site.taskStart + "/" + that.modelId, {
        detail: JSON.stringify([contValue]),
        keyWord: that.form.project.value, // add 2022-05-18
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
    },

    /** 单文件自动上传 */
    handleUpload2() {
      let self = this;
      self.uploadLoading2 = true;
      self.uploadText2 = '导入中...';
      self.uploadIcon2 = 'el-icon-loading';
      self.fileData2 = new FormData();
      self.$refs.upload2.submit();
      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      self.$postUpload(self.baseURL + self.site.machineOffline, self.fileData2, config).then((res) => {
        if (res.code == 0) {
          self.$message.success("导入成功");
          self.uploadText2 = '批量导入';
          self.uploadIcon2 = 'el-icon-upload2';
          self.uploadLoading2 = false;
          self.processingData(res.object);
        } else {
          self.$message.error(res.msg);
        }
      });
    },
    processingData(data) {
      this.group = [];
      data.forEach(item => {
        this.group.push(
          [
            { id: 'domainName', name: '服务器主机名', value: item.domainName },
            { id: 'innerIP', name: '服务器内网IP', value: item.innerIP },
            { id: 'outerIP', name: '服务器外网IP', value: item.outerIP },
            { id: 'remark', name: '备注', value: item.remark }
          ]
        )
      });
      this.$refs['upload2'].clearFiles();
    },
    uploadFile2(file) {
      this.fileData2.append('file', file.file);
    },
    handleUploadChang2(file) {
      this.handleUpload2();
    }
  }
}
</script>

<style lang="scss" scoped>
@import "./drawer.scss";
</style>