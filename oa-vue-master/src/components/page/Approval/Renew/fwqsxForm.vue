<template>
  <div class="drawer-body">
    <!-- 服务器上线流程 -->
    <div class="domain-alert">
      <el-alert title="建议每次批量导入数据不超过200条，并分批次导入。" description="导入过程中，服务器需要校验每一个主机名是否重复，请耐心等待。" type="warning" show-icon :closable="false">
      </el-alert>
    </div>

    <div class="domain-alert">
      <el-button type="primary" size="small" icon="el-icon-download" @click="handleDownloadTemplate">下载模板</el-button>
      <!-- <div class="upload-button">
        <el-tooltip effect="dark" content="批量导入前，请先下载模板，按照模板内的格式填写，再上传该文件。并确认是非加密文件" placement="top">
          <el-upload class="upload-demo" :headers="Authorization" action="file/multiUpload" :auto-upload="false"
            :http-request="uploadFile" :multiple="false" :limit="1" :show-file-list="false" ref="upload"
            :on-change="handleUploadChang">
            <el-button slot="trigger" type="primary" size="small" :icon="uploadIcon" :disabled="uploadLoading">
              {{uploadText}}
            </el-button>
          </el-upload>
        </el-tooltip>
      </div> -->
      <div class="upload-button">
        <el-button @click="uploadData" type="primary" size="small" :icon="uploadIcon">
          {{uploadText}}
        </el-button>
      </div>
      <el-button size="small" type="primary" icon="el-icon-circle-plus-outline" @click="handleAddGroup">手动添加</el-button>
    </div>

    <div class="overflow">
      <div class="parent">
        <table class="table child tr-bg relative" v-for="(group, index) of group" :key="index">
          <tbody>
            <tr v-for="(info, num) of group" :key="num">
              <td class="td"><span class="tag" v-if="info.tag">*</span>{{info.name}}</td>
              <td>

                <el-select v-if="info.id == 'plateform'" v-model="info.value" size="small" class="select-width"
                  :placeholder="'请选择' + info.name" @change="handleVerification(info.id, info.value, index)">
                  <el-option v-for="item in plateformOptions" :key="item.value" :label="item.label" :value="item.value">
                  </el-option>
                </el-select>

                <el-input v-if="info.id == 'domainName'" :class="info.check ? 'input-true' : 'input-false'"
                  :placeholder="'请输入' + info.name" v-model="info.value" size="small" suffix-icon="el-icon-edit"
                  oninput="value=value.replace(/[^a-za-z0-9.-]/ig,'')"
                  @change="handeleValidate(info.id, info.value, index, num)">
                </el-input>

                <el-input v-else-if="info.id == 'domainInnerIP'" :class="info.check ? 'input-true' : 'input-false'"
                  :placeholder="'请输入' + info.name" v-model="info.value" size="small" suffix-icon="el-icon-edit"
                  oninput="value=value.replace(/[^0-9.-]/ig,'')">
                </el-input>

                <el-input v-else-if="info.id == 'domainOuterIP'" :class="info.check ? 'input-true' : 'input-false'"
                  :placeholder="'请输入' + info.name" v-model="info.value" size="small" suffix-icon="el-icon-edit"
                  oninput="value=value.replace(/[^0-9.-]/ig,'')">
                </el-input>

                <el-input v-else-if="info.id == 'remark'" :class="info.check ? 'input-true' : 'input-false'"
                  :placeholder="'请输入' + info.name" v-model="info.value" size="small" suffix-icon="el-icon-edit">
                </el-input>

                <div class="error-text" v-if="info.check">主机名重复</div>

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
      <!-- 手动输入 -->
      <div class="table-main-right" v-if="isExport" >
            <div class="parent">
              <el-col :span="24">
                <el-form size="small" label-position="left" class="demo-ruleForm">
                  <el-form-item>
                    <el-input :placeholder="'主机名,平台,主机内网IP,主机外网IP,备注,\nzhuji01,阿里云,172.31.11.11,172.31.11.10,备注\nzhuji02,阿里云,172.31.11.11,172.31.11.10,备注\n\n\n一行一条，请按照上述格式写入,逗号是英文逗号,最多200行'" type="textarea" :rows="20" v-model="textarea_csv">
                    </el-input>
                    <div>{{stepone}}/200</div>
                  </el-form-item>
                  <el-form-item>
                    <el-row :gutter="20">
                      <el-col :span="3">
                        <!-- handleDeleItem -->
                        <el-tooltip effect="dark" content="关闭导入面板" placement="top">
                          <el-button plain type="danger" size="small" @click="handleDeleItemisExport" icon="el-icon-close">关闭</el-button>                   
                        </el-tooltip>
                        <!-- <el-button type="primary" style="width:100%" @click="handleTemp" icon="el-icon-tickets">关闭</el-button> -->
                      </el-col>
                      <el-col :span="6">
                        <el-button type="primary" style="width:100%" @click="handleCsvText" icon="el-icon-tickets">数据一键格式化</el-button>
                      </el-col>
                      <!-- <el-col :span="4">
                        <el-button type="primary" style="width:100%" @click="handleTemp" icon="el-icon-tickets">下载模板</el-button>
                      </el-col> -->
                      <el-col :span="10">
                        <el-button type="primary" style="width:100%" @click="submitCsvText" icon="el-icon-check">确认提交</el-button>
                      </el-col>
                    </el-row>
                  </el-form-item>
                </el-form>
              </el-col>
            </div>
          </div>
        <!-- 手动输入结束 -->
    </div>

    <table class="table table-width">
      <tbody>
        <tr>
          <td class="td td-width">{{form.baoleiji.name}}</td>
          <td>
            <el-switch v-model="form.baoleiji.value" active-text="是" inactive-text="否"></el-switch>
          </td>
        </tr>
        <tr>
          <td class="td td-width">{{form.isOutNet.name}}</td>
          <td>
            <el-switch v-model="form.isOutNet.value" active-text="是" inactive-text="否"></el-switch>
          </td>
        </tr>
        <tr>
          <td class="td td-width">{{form.remark.name}}</td>
          <td>
            <el-input type="textarea" :autosize="{ minRows: 2 }" :placeholder="'请输入' + form.remark.name" v-model="form.remark.value"></el-input>
          </td>
        </tr>
      </tbody>
    </table>

    <div class="domain-footer">
      <!-- <el-button size="small" type="info" icon="el-icon-close" :disabled="disabled" @click="close">清 除</el-button> -->
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled" @click="release">提 交</el-button>
    </div>
  </div>
</template>

<script>
import { parseTime,uPfiterIpAdress } from "@/utils/validate";
import XLSX from 'xlsx';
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
      stepone:0,
      textarea_csv:'',
      isExport:false,
      iTime: null,
      uploadText: '批量导入',
      uploadIcon: 'el-icon-upload2',
      uploadLoading: false,
      disabled: false,
      counter: 0,
      form: {
        details: { id: 'details', name: '机器列表', value: '', children: [] },
        baoleiji: { id: 'baoleiji', name: '是否加入堡垒机', value: false },
        isOutNet: { id: 'isOutNet', name: '是否断外网', value: false },
        remark: { id: 'remark', name: '备注', value: '' }
      },
      group: [
        // [
        //   { check: false, id: 'domainName', name: '主机名', value: '', tag: true },
        //   { id: 'plateform', name: '平台', value: '', tag: true },
        //   { id: 'domainInnerIP', name: '主机内网IP', value: '' },
        //   { id: 'domainOuterIP', name: '主机外网IP', value: '' },
        //   { id: 'remark', name: '备注', value: '' }
        // ]
      ],
      children: [],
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
    }
  },
  computed: {},
   watch: {
    textarea_csv(value) {
      // let content = value.replace(/\n/g, ',')
      let content = value
      content = content.split(/[\n]/).filter(d => d)
      this.stepone = content.length
    },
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
    handleDeleItemisExport() {
      this.textarea_csv = ''
      this.isExport = false
    },
    /**
     * 下载模板
     */
    //  handleTemp(){
    //   let Header = [['主机名/用途','IP要求','CPU','内存','磁盘','平台','台数','所在地区','操作系统','负载均衡器','使用时间','备注']];
    //   let exportArr = [
    //     ['zhuji01','192.1.1.1', '512','8','HDD/22/T','阿里云','2','香港','Centos7.6','8080','一个月','JP'],
    //     ['zhuji02','192.1.1.1', '512','8','HDD/22/T','阿里云','2','香港','Centos7.6','8080','永久','JP'],
    //     ['zhuji03','192.1.1.1', '512','8','HDD/22/T','阿里云','2','香港','Centos7.6','8080','一年','JP'],
    //     [],
    //     [],
    //     [],
    //     ['说明：\r一行一条，最多200行\r'],
    //   ];

    //   // 官方文档中的描述：converts an array of arrays of JS data to a worksheet.
    //   const headerWs = XLSX.utils.aoa_to_sheet(Header);
    //   const ws = XLSX.utils.sheet_add_json(headerWs, exportArr, {skipHeader: true, origin: "A2" });

    //   /* 新建空workbook，然后加入worksheet */
    //   const wb = XLSX.utils.book_new();

    //   // 可以自定义下载之后的sheetname
    //   XLSX.utils.book_append_sheet(wb, ws, "导入服务器模板");

    //   /* 生成xlsx文件 */
    //   XLSX.writeFile(wb, "导入服务器模板.xlsx");
    // },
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
      const listX=this.textarea_csv.split('\n')
      listX.forEach(item => {
        if (fLine) {
          if (item.indexOf('主机名') !== -1) {
            // 存在 服务器 内容，认为是表头，直接到下一条
            return;
          }
          fLine = false;
        }
        const itemData = item.split(',').map(x=>x.trim())
        if((itemData[2] && !uPfiterIpAdress(itemData[2].trim()).flag)||(itemData[3] && !uPfiterIpAdress(itemData[3].trim()).flag)) {
          isOK= true
        }
        const param = [
        { check: false, id: 'domainName', name: '主机名', value: itemData[0],tag: true },
        { id: 'plateform', name: '平台', value:itemData[1], tag: true },
        { id: 'domainInnerIP', name: '主机内网IP', value:itemData[2] },
        { id: 'domainOuterIP', name: '主机外网IP', value:itemData[3] },
        { id: 'remark', name: '备注', value: itemData[4] }
      ]
        list.push(param)
      });
      if(isOK) {
        this.$message.warning('请检查IP是否正确');
        return;
      }
      this.group = list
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
    uploadData() {
      this.isExport = true
    },
    /** 添加配置项 */
    handleAddGroup() {
      let item = [
        { check: false, id: 'domainName', name: '主机名', value: '', tag: true },
        { id: 'plateform', name: '平台', value: '', tag: true },
        { id: 'domainInnerIP', name: '主机内网IP', value: '' },
        { id: 'domainOuterIP', name: '主机外网IP', value: '' },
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
    handleDownloadTemplate() {
      import('@/vendor/Export2Excel').then(excel => {
        const tHeader = ['主机名', '主机内网IP', '主机外网IP', '平台', '备注']
        const data = [
          ['test-online-01', '192.168.1.1', '192.168.1.1', '', '']
        ]
        excel.export_json_to_excel({
          header: tHeader,
          data,
          filename: '服务器上线(服务器创建、初始化、网络加白云锁端口)列表',
          autoWidth: true,
          bookType: 'xlsx'
        })
      })
    },
    
    /** 根据选择的平台触发主机名校验器 */
    handleVerification(id, value, index) {
      let that = this;
      if (!that.group[index][0].value) return;
      if (value == '日本机房' || value == '台湾新机房' || value == '台湾老机房' || value == '小院机房') {
        // that.$get(that.baseURL + that.site.serverValidate + "/" + that.group[index][0].value, {}).then((res) => {
        //   if (res.code == 0) {
        //     if (res.object) {
        //       that.group[index][0].check = true;
        //     } else {
        //       that.group[index][0].check = false;
        //     }
        //   } else {
        //     that.$message.error(res.msg);
        //   }
        // }).catch((err) => {
        //   that.$message.error(err);
        // });
      } else {
        that.group[index][0].check = false;
      }
    },

    /** 主机名校验器 */
    handeleValidate(id, value, index, num) {
      let that = this;
      
      let Interceptor = false;
      if (that.group[index][1].value == '日本机房' || 
          that.group[index][1].value == '台湾新机房' || 
          that.group[index][1].value == '台湾老机房' || 
          that.group[index][1].value == '小院机房')
      {
        Interceptor = true;
      }
      
      if (id == "domainName" && value != "" && Interceptor) {
        // that.$get(that.baseURL + that.site.serverValidate + "/" + value, {}).then((res) => {
        //   if (res.code == 0) {
        //     if (res.object) {
        //       that.group[index][num].check = true;
        //     } else {
        //       that.group[index][num].check = false;
        //     }
        //   } else {
        //     that.$message.error(res.msg);
        //   }
        // }).catch((err) => {
        //   that.$message.error(err);
        // });
      }
    },

    /** 提交审核 */
    release() {
      let that = this;
      let valve = true;
      let check = true;
      that.group.map(function (item, index) {
        for (let i = 0; i < item.length; i++) {
          if (!item[0].value) {
            setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列（主机名）未填写');
            }, 500);
            valve = false;
            return;
          }

          if (item[0].check) {
            setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列主机名重复');
            }, 500);
            check = false;
            return;
          }

          if (!item[1].value) {
            setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列（平台）未选择');
            }, 500);
            valve = false;
            return;
          } else if (/.*(^\s+)|(\s+$)|\s+.*/.test(item[1].value)) {
            setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列（平台）存在空格，请重新选择。');
            }, 500);
            valve = false;
            return;
          }

          if (!item[2].value && !item[3].value) {
            setTimeout(() => {
              that.$message.warning('第' + (index + 1) + '列（内网IP）与（外网IP）需必填一项');
            }, 500);
            valve = false;
            return;
          }

          if (item[2].value) {
            if (/.*[^\d\.\-]|(^\s+)|(\s+$)|\s+.*/.test(item[2].value)) {
              setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（主机内网IP）填写不正确');
              }, 500);
              valve = false;
              return;
            }
          }

          if (item[3].value) {
            if (/.*[^\d\.\-]|(^\s+)|(\s+$)|\s+.*/.test(item[3].value)) {
              setTimeout(() => {
                that.$message.warning('第' + (index + 1) + '列（主机外网IP）填写不正确');
              }, 500);
              valve = false;
              return;
            }
          }
        }
      });

      if (!check) return;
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
    close() {
      this.counter = 0;
      this.uploadText = '批量导入';
      this.uploadIcon = 'el-icon-upload2';
      this.uploadLoading = false;
      this.$refs['upload'].clearFiles();
      this.group = [
        [
          { check: false, id: 'domainName', name: '主机名', value: '', tag: true },
          { id: 'plateform', name: '平台', value: '', tag: true },
          { id: 'domainInnerIP', name: '主机内网IP', value: '' },
          { id: 'domainOuterIP', name: '主机外网IP', value: '' },
          { id: 'remark', name: '备注', value: '' }
        ]
      ]
    },

    /** 单文件自动上传 */
    handleUpload() {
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
            { id: 'domainInnerIP', name: '主机内网IP', value: (item.domainInnerIP ? item.domainInnerIP.replace(/\s*/g,"") : item.domainInnerIP)},
            { id: 'domainOuterIP', name: '主机外网IP', value: (item.domainOuterIP ? item.domainOuterIP.replace(/\s*/g,"") : item.domainOuterIP)},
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
    },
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
.select-width, .table-width {
  width: 100%;
}
.td-width {
  width: 102px;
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