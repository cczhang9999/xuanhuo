<template>
  <!-- 购买域名/批量购买 -->
  <el-card>
    <div class="batchDomain">
      <div class="batchDomain__left">
        <el-form
            ref="buyForm"
            :rules="rules"
            :model="form"
            label-width="80px">
          <el-form-item prop="names" label="购买域名">
            <el-input v-model="form.names" :rows='13' type="textarea" placeholder="一行一条域名" clearable>
            </el-input>
          </el-form-item>
          <el-form-item prop="account_id" label="账户名称">
            <el-select v-model="form.account_id" placeholder="请选择" style="width: 100%">
              <el-option
                  v-for="item in accountList"
                  :key="item.id"
                  :label="item.account"
                  :value="item.id">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item prop="name_servers" label="NS列表">
            <el-input v-model="form.name_servers" :rows='5' type="textarea" placeholder="一行一条NS" clearable>
            </el-input>
          </el-form-item>
        </el-form>
        <div>
          <el-button type="primary" style="width: 100%;margin-top:5px;" @click="buy" :loading="buyloading">购买
          </el-button>
        </div>
      </div>
      <div class="batchDomain__right">
        <el-form
            ref="temForm"
            :model="rightForm"
            label-width="130px">
          <el-form-item prop="name" label="详情等级">
            <el-radio v-model="rightForm.detail" label="1">一般</el-radio>
            <el-radio v-model="rightForm.detail" label="2">详情</el-radio>
          </el-form-item>
          <el-form-item prop="account_id" label="后台任务ID">
            <el-input v-model="rightForm.task_id" placeholder="" clearable>
            </el-input>
            <el-button type="success" style="width: 100%;margin-top:5px;" @click="detailFinish">查询</el-button>
          </el-form-item>
          <el-form-item prop="name_servers" label="购买进度">
            <el-input v-model="rightForm.buy_detail" :rows='16' type="textarea" placeholder="" clearable>
            </el-input>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </el-card>
</template>

<script>
import subReq from "../subReqDomain";

const pageName = '购买域名/批量购买';
const pagePath = 'buy/buy_domain';


export default {
  name: 'BatchBuy',
  menuName: pageName, // 用于功能页菜单显示控制
  menuPath: pagePath, // 用于功能页菜单显示控制
  components: {},
  data() {
    return {
      pageName: pageName,
      accountList: [],
      buyloading: false,
      rightForm: {
        detail: "1",
        task_id: "",
        buy_detail: ''
      },
      form: {
        account_id: "",
        names: "",
        name_servers: "",
      },
      rules: {
        names: [
          {
            required: true,
            message: "请输入购买域名名称",
            trigger: ["change", "blur"],
          },
        ],
        account_id: [
          {
            required: true,
            message: "请选择账户名称名称",
            trigger: ["change", "blur"],
          },
        ],
      }
    };
  },
  created() {
    this.getAccount()
  }, // created
  methods: {
    detailFinish() {
      const that = this;
      if (!that.rightForm.task_id) {
        that.$notify({
          title: '请输入后台任务ID',
          message: '请输入后台任务ID,再继续查询',
          type: 'warning'
        });
        return
      }
      const params = {
        detail: this.rightForm.detail,
      };

      const paramsDesc = {
        pathId: that.rightForm.task_id,
        detail: this.rightForm.detail==1?"一般":'详情',
      };
      const reqInfo = {
        pageName: this.pageName,
        urlName: 'get_account_detail_a',
        own: this,
      };
      subReq(reqInfo, params,paramsDesc,this.rightForm.task_id).then((res, apiInfo) => {
        if (res.code == 0) {
          // that.rightForm.buy_detail = res.data
          let res_data = res.data
          let task_info = {
            '任务发起人': res_data.username,
            '任务发起时间': that.formatDate(res_data.start_at),
            '任务当前状态': that.formatCode(res_data.status),
            '域名购买数量': res_data.domains_count
          }
          let task_info_arr = that.transferArry(task_info)
          let task_info_text = []
          task_info_arr.forEach(item => {
            task_info_text.push(JSON.stringify(item))
          });
          let task_info_rep = []
          task_info_text.forEach(item => {
            item = item.replace("{", "").replace("}", "").replace("\"", "").replace("\"", "").replace("\"", "").replace("\"", "")
            task_info_rep.push(item)
          });
          let task_info_list = []
          task_info_rep.forEach(item => {
            task_info_list.push(that.formatTask(item))
          });
          let newStr = '';
          if (this.rightForm.detail == '0') {
            newStr = task_info_list.join('\n')
          } else {
            let domain_list = that.omit(res_data, ['domains_count', 'domains_input', 'start_at', 'status', 'username'])
            let task_domain_arr = that.transferArry(domain_list)
            let domain_arr_format = []
            task_domain_arr.forEach(item => {
              domain_arr_format.push(JSON.stringify(item))
            });
            let domain_arr_str = []
            domain_arr_format.forEach(item => {
              item = item.replace("{", "").replace("}", "").replace("\"", "").replace("\"", "").replace("\"", "").replace("\"", "")
              domain_arr_str.push(item)
            });
            let doamin_text_info = []
            domain_arr_str.forEach(item => {
              doamin_text_info.push(that.formatDomain(item))
            });
            let br = '';
            newStr = task_info_list.join('\n') + br.replace("", "\n") + doamin_text_info.join('\n')
          }
          that.rightForm.buy_detail = newStr
        }
      }).catch((res) => {
        console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
      });
    },
    //
    formatDomain  (str) {
      let text_info = str.split(':')
      switch (text_info[1]) {
        case '11': text_info[1] = '域名购买中...'; break;
        case '12': text_info[1] = '域名购买成功'; break;
        case '13': text_info[1] = '域名购买失败'; break;
        case '21': text_info[1] = '域名同步中...'; break;
        case '22': text_info[1] = '域名同步成功'; break;
        case '23': text_info[1] = '域名同步失败'; break;
        case '31': text_info[1] = '域名添加中...'; break;
        case '32': text_info[1] = '域名添加成功'; break;
        case '33': text_info[1] = '域名添加失败'; break;
        default:
          break;
      }
      text_info[2] = this.formatDate(text_info[2])
      if (text_info[3] == '') {
        text_info[3] = '无'
      }
      return text_info[0] + '：' + text_info[1] + '；处理时间：' + text_info[2] + '；错误信息：' + text_info[3]
    },
    // 格式整理
    formatTask(str) {
      let task_info = str.split(':')
      return task_info[0] + '：' + task_info[1]
    },
    // 删除key
    omit(obj, uselessKeys) {
      uselessKeys.forEach(key => {
        delete obj[key]
      })
      return obj
    },
    //转换成数组
    transferArry(obj) {
      let arr = []
      Object.keys(obj).forEach(v => {
        let o = {}
        o[v] = obj[v]
        arr.push(o)
      })
      return arr
    },

    // 任务状态
    formatCode(str) {
      let text = str.split(':')
      if (text[0] == '1') {
        text[0] = '域名购买进行中'
      }
      if (text[0] == '2') {
        text[0] = '域名购买已完成'
      }
      return text[0]
    },
    //时间戳转换
    formatDate(Timestamp) {
      let _date = new Date(parseInt(Timestamp) * 1000);
      let y = _date.getFullYear();
      let m = _date.getMonth() + 1;
      m = m < 10 ? ('0' + m) : m;
      let d = _date.getDate();
      d = d < 10 ? ('0' + d) : d;
      let h = _date.getHours();
      h = h < 10 ? ('0' + h) : h;
      let minute = _date.getMinutes();
      let second = _date.getSeconds();
      minute = minute < 10 ? ('0' + minute) : minute;
      second = second < 10 ? ('0' + second) : second;
      let dates = y + '-' + m + '-' + d;
      return dates;
    },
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
    getIDReturnName(idList,dataList){

    },
    buy() {
      this.$refs["buyForm"].validate((valid) => {
        if (valid) {
          this.buyloading = true
          const nameRaw = this.form.names.replace(/\n/g, ',')
          const names = nameRaw.split(',')
          let name_servers = []
          if (this.form.name_servers) {
            const nameServersRaw = this.form.name_servers.replace(/\n/g, ',')
            name_servers = nameServersRaw.split(',')
          }
          const params = {
            account_id: this.form.account_id,
            name_servers: name_servers,
            names: names,
          };
          // 取出用户名
          const accountName =  this.accountList.map(a=>{
            if(a.id === this.form.account_id) {
              return a.account
            }
          }).filter(n=>n!=null)
          console.log(accountName,"accountName")
          const paramsDesc = {
            account_id: accountName[0],
            name_servers: name_servers,
            names: names,
          };
          const reqInfo = {
            pageName: this.pageName,
            urlName: 'batch_buy_domain',
            own: this,
          };
          const that = this;
          subReq(reqInfo, params,paramsDesc).then((res, apiInfo) => {
            if (res.code == 0) {
              that.rightForm.task_id = res.data.task_id
              that.buyloading = false
              that.$notify({
                title: '请保存任务ID',
                message: '任务ID：' + res.data.task_id + '；请手动保存任务ID，用于查询域名购买进度。',
                duration: 0,
                type: 'success'
              });
            } else {
              that.$notify({
                title: '警告',
                message: res.msg,
                type: 'warning'
              });
            }
          }).catch((res) => {
            this.buyloading = false
            console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
          });
        }
      })
    }
  }, // methods
}
</script>


<style lang="scss" scoped>
.batchDomain {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: start;
  justify-content: center;

  &__left {
    flex: 4;
  }

  &__right {
    flex: 4;
  }
}

</style>
