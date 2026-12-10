<template>
  <!-- 购买域名/批量生成 -->
  <el-card>
    <el-collapse v-model="activeNames" @change="handleChange">
      <el-collapse-item :title="'生成规则表单|'+'当前域名总长度'+  totalLength+'(不超过20)' " name="1">
        <el-form label-width="120px" :model="generatedForm" ref="ruleForm">
          <el-form-item label="生成规则">
            <el-row :gutter="10">
              <el-col :span="4">
                <el-input v-model="generatedForm.prefix" placeholder="域名自定义前缀" size="mini"></el-input>
              </el-col>
              <el-col :span="4">
        
              </el-col>
              <el-col :span="5">
                <el-input v-model="generatedForm.suffix" placeholder="域名自定义后缀" size="mini"></el-input>
              </el-col>
              <el-col :span="1">
                <el-tooltip class="item" effect="dark" content="自定义部分不填写则只生成随机部分" placement="bottom">
                  <i class="el-icon-s-opportunity" style="color: #409EFF;font-size: 20px;margin-top: 10px;"></i>
                </el-tooltip>
              </el-col>
            </el-row>
          </el-form-item>
          <el-row>
            <el-col :span="5">
              <el-form-item label="随机字符长度">
                <div style="display:flex;align-items: start">
                  <el-input-number v-model="generatedForm.length" style="width: 100%" size="mini"
                                   :min="5"></el-input-number>
                  <el-tooltip class="item" effect="dark"
                              :content="'随机部分默认为字母+数字混合，默认最低设置5，域名总长度不超过20.当前总长度'+  totalLength  " placement="bottom">
                    <i class="el-icon-s-opportunity"
                       style="color: #409EFF;font-size: 20px;margin-top: 10px;margin-left: 10px;"></i>
                  </el-tooltip>
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="5">
              <el-form-item prop="account_id" label="生成数量">
                <div style="display:flex;align-items: start">
                  <el-input-number style="width: 100%" v-model="generatedForm.num" size="mini" :min="1" :max="5000"
                  ></el-input-number>
                  <el-tooltip class="item" effect="dark"
                              content="范围：1~5000，默认100" placement="bottom">
                    <i class="el-icon-s-opportunity"
                       style="color: #409EFF;font-size: 20px;margin-top: 10px;margin-left: 10px;"></i>
                  </el-tooltip>
                </div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="5">
              <el-form-item label="域名类型" :rules="{ required: true, message: '请输入域名类型', trigger: 'blur' }">
                <div style="display:flex;align-items: start">
                  <el-input v-model="generatedForm.tld" size="mini"></el-input>
                  <el-tooltip class="item" effect="dark"
                              content="手动输入需要注册的域名后缀，例如：'com' 'vip'等，只能填入一种后缀 " placement="bottom">
                    <i class="el-icon-s-opportunity"
                       style="color: #409EFF;font-size: 20px;margin-top: 10px;margin-left: 10px;"></i>
                  </el-tooltip>
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="5">
              <el-form-item prop="account_id" label="账号名称" :rules="{ required: true, message: '请输入账户名称', trigger: 'blur' }">
                <el-select v-model="generatedForm.account_id"  style="width: 90%" placeholder="请选择" size="mini">
                  <el-option
                      v-for="item in accountList"
                      :key="item.id"
                      :label="item.account"
                      :value="item.id">
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-collapse-item>
    </el-collapse>

    <div style="margin-left: 260px;display: flex;margin-top: 10px">
      <el-button type="primary" @click="toBuild" v-if="this.textareaRaw.length==0" :disabled="totalLength>20">开始生成</el-button>
      <div v-else>
        <el-popconfirm
            confirm-button-text='好的'
            cancel-button-text='不用了'
            icon="el-icon-info"
            @confirm='toBuild'
            icon-color="red"
            title="重新生成会清除已生成域名及查询结果，确定继续？"
        >
          <el-button slot="reference" type="primary" :disabled="totalLength>20">重新生成</el-button>
        </el-popconfirm>
      </div>
      <el-button style="margin-left: 30px" type="success" @click="isAvailable">开始查询</el-button>
    </div>
    <!--    <el-divider></el-divider>-->
    <div class="domainGeneratedText">
      <div class="domainGeneratedText__left">
        生成列表（{{ textareaRaw.split('\n').filter(n => n).length }}）
        <el-input
            type="textarea"
            :rows="activeNames.length===0?19:10"
            v-model="textareaRaw">
        </el-input>
      </div>
      <div class="domainGeneratedText__right">
        <el-row type="flex" align="middle">
          <el-col :span="5"> 可注册域名（{{ availableDomains.split('\n').filter(n => n).length }}）
          </el-col>
          <el-col :span="2">
            <el-button class="tag-read" size="small" type="text" icon="el-icon-document-copy"
                       :data-clipboard-text="availableDomains" @click="copy">复制
            </el-button>
          </el-col>
        </el-row>
        <el-input
            type="textarea"
            :rows="activeNames.length===0?8:4"
            v-model="availableDomains">
        </el-input>
        不可注册域名（{{ notAvailableDomains.split('\n').filter(n => n).length }}）
        <el-input
            type="textarea"
            :rows="activeNames.length===0?8:4"
            v-model="notAvailableDomains">
        </el-input>
      </div>
    </div>
  </el-card>
</template>

<script>
import subReq from "../subReqDomain";
import Clipboard from "clipboard";

const pageName = '购买域名/批量生成';
const pagePath = 'buy/domain_batch_generated';

export default {
  name: 'DomainBatchGenerated',
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  components: {},
  data() {
    return {
      pageName: pageName,
      textareaRaw: '',
      availableDomains: '',
      notAvailableDomains: '',
      activeNames: ['1'],
      isClose: [],
      accountList: [],
      generatedForm: {
        length: 5,
        account_id: "",
        num: 100,
        prefix: "",
        suffix: "",
        tld: ""
      }
    }
  },
  computed: {
    totalLength() {
      return this.generatedForm.length + this.generatedForm.prefix.length + this.generatedForm.suffix.length
    }
  },
  created() {
    this.getAccount()
  }, // created
  methods: {
    // 获取账户的信息
    getAccount() {
      const params = {
        limit: 10000,
        vendor: "godaddy"
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_account_list',
        own: this,
      };
      const that = this;
      subReq(reqInfo, params).then((res, apiInfo) => {
        if (res.code == 0) {
          that.accountList = res.data
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
    /** 复制 */
    copy() {
      let clipboard = new Clipboard(".tag-read");
      clipboard.on("success", (e) => {
        this.$message.success("复制成功");
        clipboard.destroy();
      });
    },
    handleChange(val) {
      this.isClose = val
      console.log(this.isClose, "this.isClose");
      console.log(this.activeNames, "this.activeNames");
    },
    isAvailable() {
      const that = this;
      if (this.textareaRaw.split('\n').filter(n => n).length === 0) {
        this.$message.error('生成列表没有数据,请生成域名数据后继续查询!')
        return;
      }
      if (this.generatedForm.account_id === "") {
        this.$message.error('未输入账户名称')
        return;
      }
      let params = {
        domains: this.textareaRaw.split('\n'),
        account_id: this.generatedForm.account_id,
      };
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "post_batch_available_domain",
      };
      // 取出用户名
      const accountName = this.accountList.map(a => {
        if (a.id === this.generatedForm.account_id) {
          return a.account
        }
      }).filter(n => n != null)
      const paramsDesc = {
        domains: this.textareaRaw.split('\n'),
        account_id: accountName[0],
      };
      subReq(reqInfo, params, paramsDesc)
          .then((res, apiInfo) => {
            if (res.code == 0) {
              that.availableDomains = res.data.available.join('\n');
              that.notAvailableDomains = res.data.not_available.join('\n');
            } else {
              // that.$message.error("请尝试切换yo")
              that.availableDomains = "";
              that.notAvailableDomains = "";
            }
          })
          .catch((res) => {
            console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
          });
    },
    toBuild() {
      if (this.generatedForm.tld.length == 0) {
        this.$message.error('未输入域名类型')
        return;
      }
      if (this.generatedForm.account_id === "") {
        this.$message.error('未输入账户名称')
        return;
      }
      this.textareaRaw = ""
      this.availableDomains = "";
      this.notAvailableDomains = "";
      let params = {
        length: this.generatedForm.length,
        num: this.generatedForm.num,
        prefix: this.generatedForm.prefix,
        suffix: this.generatedForm.suffix,
        tld: this.generatedForm.tld,
      };
      let reqInfo = {
        pageName: this.pageName,
        own: this,
        urlName: "post_batch_generated_domain",
      };
      const paramsDesc = {
        length: this.generatedForm.length,
        num: this.generatedForm.num,
        prefix: this.generatedForm.prefix,
        suffix: this.generatedForm.suffix,
        tld: this.generatedForm.tld,
      };
      const that = this;
      subReq(reqInfo, params, paramsDesc)
          .then((res, apiInfo) => {
            console.log(
                ` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
            if (res.data && res.data.length) {
              this.textareaRaw = res.data.join('\n');
            }
          })
          .catch((res) => {
            console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
          });
    }
  }
}
</script>


<style lang="scss" scoped>
.domainGeneratedText {
  display: flex;
  align-items: center;

  &__left {
    flex: 1;
    width: 100%;
  }

  &__right {
    flex: 1;
    width: 100%;
    margin-left: 20px;
  }
}

</style>
