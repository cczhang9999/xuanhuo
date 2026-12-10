<template>
  <div class="drawer-body">

    <!-- <div class="domain-alert">
      <el-alert title="建议每次批量导入数据不超过200条，并分批次导入。" description="导入过程中，服务器需要校验每一个主机名是否重复，请耐心等待。" type="warning" show-icon :closable="false">
      </el-alert>
    </div> -->

    <div class="domain-alert">
      <!-- <el-button type="primary" size="small" icon="el-icon-download" @click="handleDownloadTemplate">下载模板</el-button>
      <div class="upload-button">
        <el-tooltip effect="dark" content="批量导入前，请先下载模板，按照模板内的格式填写，再上传该文件。" placement="top">
          <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
            :http-request="uploadFile" :multiple="false" :limit="1" :show-file-list="false" ref="upload"
            :on-change="handleUploadChang">
            <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading">
              {{uploadText}}
            </el-button>
          </el-upload>
        </el-tooltip>
      </div> -->
      <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="handleAddGroup">添加ISP</el-button>
    </div>

    <div class="overflow">
      <div class="parent">
        <table class="table child tr-bg relative" v-for="(group, index) of group" :key="index">
          <tbody>
            <tr v-for="(info, num) of group" :key="num">
              <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
              <td>

                <el-select v-if="info.id == 'isp'" v-model="info.value" size="small" class="select-width"
                  :placeholder="'请选择' + info.name">
                  <el-option v-for="item in ispOption" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>

                <el-input v-else :placeholder="'请输入' + info.name" v-model="info.value" type="textarea" :autosize="{ minRows: 3 }" size="small" 
                  oninput="value=value.replace(/[^a-za-z0-9,.\n\s-]/ig,'')" 
                  @change="handeleValidate(info.id, info.value, index, num)">
                </el-input>

              </td>
            </tr>

            <el-tooltip effect="dark" content="删除此项" placement="top">
              <div v-if="index > 0" class="delete-icon" @click="handleDeleItem(index)">
                <i class="el-icon-circle-close"></i>
              </div>
            </el-tooltip>

            <div class="index-icon"><span>{{index + 1}}</span></div>

          </tbody>
        </table>
      </div>
    </div>
    <div class="domain-footer">
      <!-- <el-button size="small" type="info" icon="el-icon-close" :disabled="disabled" @click="close">清 除</el-button> -->
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled" @click="release">提 交</el-button>
    </div>
  </div>
</template>

<script>
import { parseTime } from "@/utils/validate";
export default {
  props: {
    detail: Array,
    nodeName: String,
    modelKey: String,
    modelId: String,
    userId: String
  },
  data() {
    return {
      iTime: null,
      uploadText: '批量导入',
      uploadIcon: 'el-icon-upload2',
      uploadLoading: false,
      disabled: false,
      counter: 0,
      form: {
        details: { id: 'details', name: 'NAT列表', value: '', children: [] },
        remark: { id: 'remark', name: '备注', value: '' }
      },
      group: [
        [
          { id: 'isp', name: 'ISP', value: '', tag: true },
          { id: 'address', name: 'NAT地址', value: '', tag: true },
          { id: 'port', name: '端口', value: '' },
          { id: 'remark', name: '备注', value: '' }
        ]
      ],
      ispOption: [
        {
          value: 'ISP1',
          label: 'ISP1'
        }, {
          value: 'ISP2',
          label: 'ISP2'
        }, {
          value: 'ISP3',
          label: 'ISP3'
        }, {
          value: 'ISP4',
          label: 'ISP4'
        }, {
          value: 'ISP5',
          label: 'ISP5'
        }
      ]
    }
  },
  computed: {},
   watch: {
    detail(val) {
      this.children = val
    }
  },
  created() {
    let token = sessionStorage.getItem("token");
    this.Authorization = {
      Authorization: "bearer " + token,
      'Auth-Token': token,
    };
  },

  methods: {
    /** 添加配置项 */
    handleAddGroup() {
      let item = [
        { id: 'isp', name: 'ISP', value: '', tag: true },
        { id: 'address', name: 'NAT地址', value: '', tag: true },
        { id: 'port', name: '端口', value: '' },
        { id: 'remark', name: '备注', value: '' }
      ];
      this.group.push(item);
    },

    /**删除配置项 */
    handleDeleItem(index) {
      if (index != 0) {
        this.group.splice(index, 1);
      }
    },

    /** 下载模板 */
    // handleDownloadTemplate() {
    //   import('@/vendor/Export2Excel').then(excel => {
    //     const tHeader = ['主机名', '主机内网IP', '主机外网IP', '平台', '备注']
    //     const data = [
    //       ['test-online-01', '192.168.1.1', '192.168.1.1', '', '']
    //     ]
    //     excel.export_json_to_excel({
    //       header: tHeader,
    //       data,
    //       filename: '服务器上线(服务器创建、初始化、网络加白云锁端口)列表',
    //       autoWidth: true,
    //       bookType: 'xlsx'
    //     })
    //   })
    // },

    /** 提交审核 */
    release() {
      let that = this;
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

          // if (!item[0].value) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列（主机名）未填写');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

          // if (item[0].check) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列主机名重复');
          //   }, 500);
          //   check = false;
          //   return;
          // }

          // if (!item[1].value) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列（平台）未选择');
          //   }, 500);
          //   valve = false;
          //   return;
          // } else if (/.*(^\s+)|(\s+$)|\s+.*/.test(item[1].value)) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列（平台）存在空格，请重新选择。');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

          // if (!item[2].value && !item[3].value) {
          //   setTimeout(() => {
          //     that.$message.warning('第' + (index + 1) + '列（内网IP）与（外网IP）需必填一项');
          //   }, 500);
          //   valve = false;
          //   return;
          // }

          // if (item[2].value) {
          //   if (/.*[^\d\.\-]|(^\s+)|(\s+$)|\s+.*/.test(item[2].value)) {
          //     setTimeout(() => {
          //       that.$message.warning('第' + (index + 1) + '列（主机内网IP）填写不正确');
          //     }, 500);
          //     valve = false;
          //     return;
          //   }
          // }

          // if (item[3].value) {
          //   if (/.*[^\d\.\-]|(^\s+)|(\s+$)|\s+.*/.test(item[3].value)) {
          //     setTimeout(() => {
          //       that.$message.warning('第' + (index + 1) + '列（主机外网IP）填写不正确');
          //     }, 500);
          //     valve = false;
          //     return;
          //   }
          // }
        }
      });

      if (!valve) return;

      that.disabled = true;
      that.form.details.children = that.group;

      let contValue = [{ status: this.nodeName }];
      for (let value in that.form) {
        contValue.push(that.form[value]);
      }

      that.$post(that.baseURL + that.site.taskExecute + "/" + that.modelId, {
        params: JSON.stringify(contValue),
        uid: that.userId,
      }).then((res) => {
        if (res.code == 0) {
          that.$message.success(res.msg);
          that.disabled = false;
          that.$emit("operating");
        } else {
          that.disabled = false;
          that.$message.error(res.msg);
        }
      }).catch((err) => {
        that.$message.error(err);
      });
    },

    /** 清空列表 */
    // close() {
    //   this.counter = 0;
    //   this.uploadText = '批量导入';
    //   this.uploadIcon = 'el-icon-upload2';
    //   this.uploadLoading = false;
    //   this.$refs['upload'].clearFiles();
    //   this.group = [
    //     [
    //       { check: false, id: 'domainName', name: '主机名', value: '', tag: true },
    //       { id: 'plateform', name: '平台', value: '', tag: true },
    //       { id: 'domainInnerIP', name: '主机内网IP', value: '' },
    //       { id: 'domainOuterIP', name: '主机外网IP', value: '' },
    //       { id: 'remark', name: '备注', value: '' }
    //     ]
    //   ]
    // },

    /** 单文件自动上传 */
    /*handleUpload() {
      let self = this;
      self.uploadLoading = true;
      self.uploadText = '导入中...';
      self.uploadIcon = 'el-icon-loading';
      self.fileData = new FormData();
      self.$refs.upload.submit();
      let config = {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
      self.$postUpload(self.baseURL + self.site.onlineService, self.fileData, config).then((res) => {
        if (res.code == 0) {

          self.$message.success("导入成功");
          self.uploadText = '继续导入';
          self.uploadIcon = 'el-icon-upload2';
          self.uploadLoading = false;
          self.processingData(res.object);

        } else if (res.code == 500) {

          self.$message.error('导入失败，建议每次批量导入数据不超过200条，并分批次导入。');
          self.uploadText = '重新导入';
          self.uploadIcon = 'el-icon-upload2';
          self.uploadLoading = false;
          self.$refs['upload'].clearFiles();

        } else {
          self.$message.error(res.msg);
          self.uploadText = '重新导入';
          self.uploadIcon = 'el-icon-upload2';
          self.uploadLoading = false;
          self.$refs['upload'].clearFiles();
        }
      });
    },
    processingData(data) {
      // 第一次导入会清空已有数据
      this.counter += 1;
      if (this.counter == 1) {
        this.group = [];
      }

      data.forEach(item => {
        this.group.push(
          [
            { check: item.domainNameRepeat, id: 'domainName', name: '主机名', value: item.domainName, tag: true },
            { id: 'plateform', name: '平台', value: item.plateform, tag: true },
            { id: 'domainInnerIP', name: '主机内网IP', value: item.domainInnerIP },
            { id: 'domainOuterIP', name: '主机外网IP', value: item.domainOuterIP },
            { id: 'remark', name: '备注', value: item.remark }
          ]
        )
      });
      this.$refs['upload'].clearFiles();
    },
    uploadFile(file) {
      this.fileData.append('file', file.file);
    },
    handleUploadChang(file) {
      this.handleUpload();
    },*/
  }
}
</script>

<style lang="scss" scoped>
.upload-button {
  display: inline-block;
  margin: 0 10px;
}
.domain-alert {
  margin-bottom: 10px;
}
.overflow {
  border-top: 1px solid #f6f6f6;
  border-bottom: 1px solid #f6f6f6;
  margin-bottom: 10px;
  padding-top: 16px;
  max-height: 540px;
  overflow: auto;
}
.parent {
  display: flex;
  flex-flow: wrap;
  justify-content: space-between;
}
.child {
  flex: 0 0 49%;
}
.relative {
  position: relative;
}
.table {
  border-collapse: collapse;
  margin-bottom: 16px;
  td {
    padding: 8px;
    border: 1px solid #dfe6ec;
  }
  .td {
    font-size: 13px;
    text-align: left;
    background-color: #eef1f6;
  }
  .tag {
    color: red;
    padding: 0 2px;
  }
}
.select-width {
  width: 100%;
}
.index-icon {
  width: 20px;
  height: 20px;
  color: #33bdc4;
  line-height: 20px;
  text-align: center;
  border: 1px solid #33bdc4;
  border-radius: 50%;
  position: absolute;
  top: -10px;
  left: 0;
  z-index: 9;
}
.delete-icon {
  cursor: pointer;
  color: red;
  font-size: 24px;
  position: absolute;
  top: -18px;
  right: 0;
  z-index: 9;
}
.error-text {
  color: #f5365c;
}
</style>