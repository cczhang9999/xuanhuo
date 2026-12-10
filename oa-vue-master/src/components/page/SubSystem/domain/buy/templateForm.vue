<template>
  <div class="temForms">
    <el-dialog :title="isCreate?'新增模板':'编辑模板'"  class="domain_dialog" width="40%" :visible.sync="isopen">
      <el-form
          ref="temForm"
          :rules="rules"
          :model="form"
          label-width="100px">
        <el-form-item prop="name" label="模板名称">
          <el-input v-model="form.name" placeholder="请输入模板名称" clearable>
          </el-input>
        </el-form-item>
        <el-form-item prop="url" label="URL地址">
          <el-input v-model="form.url" placeholder="请输入URL地址" clearable>
          </el-input>
        </el-form-item>
        <el-form-item prop="project" label="项目名称">
          <el-input v-model="form.project" placeholder="请输入项目名称" clearable>
          </el-input>
        </el-form-item>
        <el-form-item prop="backend_address" label="后端地址">
          <el-input v-model="form.backend_address" placeholder="请输入后端地址" clearable>
          </el-input>
        </el-form-item>
        <el-form-item prop="selectIP" label="选择IP">
          <!--          <new-transfer v-show="isshowtransfer" filterable v-model="form.selectIP"   :titles="['未分配', '已分配']" :props="{-->
          <!--                key: 'ip',-->
          <!--                label: 'ip'-->
          <!--              }" :data="IPListdata"  @change="changeTransfer" >-->
          <!--          </new-transfer>-->
          <el-transfer
              v-show="isshowtransfer"
              v-model="form.selectIP"
              filterable
              @change="changeTransfer"
              :titles="['未分配', '已分配']"
              :props="{
                key: 'ip',
                label: 'ip'
              }"
              :data="IPListdata">
          </el-transfer>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
            <el-button type="primary" @click="isopen = false">取 消</el-button>
            <el-button type="primary" v-if="isCreate" @click="addtem">新 增</el-button>
            <el-button type="primary" v-else @click="changeTem">编 辑</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>

import subReq from "../subReqDomain";
import NewTransfer from '@/components/transfer/index';

export default {
  name: 'templateForm',
  components: {
    NewTransfer
  },
  data() {
    return {
      IPListdata: [],
      isopen: false,
      currentID: 0,
      currentName: '',
      isCreate: false,
      isshowtransfer: true,
      form: {
        name: "",
        url: "",
        project: "",
        backend_address: "",
        selectIP: [],
      },
      rules: {
        name: [
          {
            required: true,
            message: "请输入模板名称",
            trigger: ["change", "blur"],
          },
        ],
        url: [
          {
            required: true,
            message: "请输入URL地址",
            trigger: ["change", "blur"],
          },
        ],
        project: [
          {
            required: true,
            message: "请输入项目名称",
            trigger: ["change", "blur"],
          },
        ],
        backend_address: [
          {
            required: true,
            message: "请输入后端地址",
            trigger: ["change", "blur"],
          },
        ],
      }
    }
  },
  watch: {
    isopen(newVal) {
      console.log(newVal)
      if (!newVal) {
        this.clearForm()
      }
    }
  },
  props: {},
  created() {
    this.getIpListData()
  }, // created
  methods: {
    // 编辑
    changeTem() {
      this.$refs["temForm"].validate((valid) => {
        if (valid) {
          let params = {
            backend_address: this.form.backend_address,
            ip_list: this.form.selectIP.join(',') + ',', // 为了python的当前问题处理 2022-03-25
            name: this.form.name,
            project: this.form.project,
            url: this.form.url,
          };
          const paramsDesc = {
            backend_address: this.form.backend_address,
            ip_list: this.form.selectIP.join(','),
            name: this.form.name,
            project: this.form.project,
            url: this.form.url,
            pathId:this.currentName
          };
          let reqInfo = {
            pageName: this.pageName,
            urlName: "patch_templates_a",
            own: this,
          };

          const that = this;
          subReq(reqInfo, params, paramsDesc,this.currentID)
              .then((res, apiInfo) => {
                if (res.code == 0) {
                  that.isopen = false;
                  // that.$message.success("创建成功")
                  that.$emit("refresh", this.isCreate);
                }
              })
              .catch((res) => {
                console.log(
                    ` >> err bak ${reqInfo.urlName} [${JSON.stringify(
                        params
                    )}] ... `,
                    res
                );
                that.isopen = false;
              });
        }
      })
    },
    // 增加
    addtem() {
      this.$refs["temForm"].validate((valid) => {
        if (valid) {
          let params = {
            backend_address: this.form.backend_address,
            ip_list: this.form.selectIP.join(',') + ',', // 为了python的当前问题处理 2022-03-25
            name: this.form.name,
            project: this.form.project,
            url: this.form.url,
          };
          const paramsDesc = {
            backend_address: this.form.backend_address,
            ip_list: this.form.selectIP.join(',') ,
            name: this.form.name,
            project: this.form.project,
            url: this.form.url,
          };
          let reqInfo = {
            pageName: this.pageName,
            urlName: "post_templates",
            own: this,
          };
          const that = this;
          subReq(reqInfo, params,paramsDesc)
              .then((res, apiInfo) => {
                if (res.code == 0) {
                  that.isopen = false;
                  // that.$message.success("创建成功")
                  that.$emit("refresh", this.isCreate);
                }
              })
              .catch((res) => {
                console.log(
                    ` >> err bak ${reqInfo.urlName} [${JSON.stringify(
                        params
                    )}] ... `,
                    res
                );
                that.isopen = false;
              });
        }
      })
    },
    //
    getIpListData() {
      const params = {
        limit: 100000000000000,
        page: 1,
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_candidateIps',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        console.log('res', res)
        if (res.data && Array.isArray(res.data)) {
          that.IPListdata = res.data;
        } else {
          that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
    clearForm() {
      // console.log("ckear")
      // this.$nextTick(() => {
      //   console.log("11111111111",this.$refs.temForm)
      //   this.$refs.temForm.resetFields();
      // });
      this.form = {
        name: "",
        url: "",
        project: "",
        backend_address: "",
        selectIP: [],
      }
    },
    changeTransfer() {
      // 弥补穿梭框没有及时更新数据-需要后面有时间排查是否是组件问题。。
      this.isshowtransfer = false
      this.$nextTick(() => {
        this.isshowtransfer = true
      });
    },
    //
    openDialog(isCreate = true, row) {
      if (isCreate) { // 创建
        this.isCreate = true
        this.clearForm()
      } else { // 编辑
        this.isCreate = false
        this.form = {
          name: row.name,
          url: row.url,
          project: row.project,
          backend_address: row.backend_address,
        }
        this.currentID = row.id
        this.currentName = row.name
        // 弥补数据库返回不存在IP的逻辑
        const ipDataLists = this.IPListdata.map(i => i.ip)

        row.ip_list.split(",").forEach(s => {
          console.log('s + 0',s + 0)
          if (!ipDataLists.includes(s)) {
            if (s){
              this.IPListdata.push({
                created_at: "",
                id: s,
                ip: s,
                updated_at: ""
              })
            }
          }
        })
        if (!row.ip_list[0]) {
          this.form.selectIP = []
          this.isopen = true
          return
        }
        this.form.selectIP = row.ip_list.split(",")
      }
      this.isopen = true
    }
  }
}
</script>


<style lang="scss" scoped>
.temForms {
  width: 100%;
  height: 100%;
}
</style>









