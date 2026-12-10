<template>
  <div class="drawer-body">
    <!-- IM应用发布流程：发布人操作 -->
    <table class="table child tr-bg">
      <tbody>

        <tr>
          <td class="td">{{form.releaseSuccess.name}}</td>
          <td>
            <el-switch v-model="form.releaseSuccess.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.isFirstOnline.name}}</td>
          <td>
            <el-switch v-model="form.isFirstOnline.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.isMutilAppRelease.name}}</td>
          <td>
            <el-switch v-model="form.isMutilAppRelease.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.isMutilAppConfigModify.name}}</td>
          <td>
            <el-switch v-model="form.isMutilAppConfigModify.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.isNeedDBACheck.name}}</td>
          <td>
            <el-switch v-model="form.isNeedDBACheck.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.isInformDBA.name}}</td>
          <td>
            <el-switch v-model="form.isInformDBA.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.isSqlUpdate.name}}</td>
          <td>
            <el-switch v-model="form.isSqlUpdate.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.isRouterChange.name}}</td>
          <td>
            <el-switch v-model="form.isRouterChange.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.isConfigChange.name}}</td>
          <td>
            <el-switch v-model="form.isConfigChange.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.emailInformationEntire.name}}</td>
          <td>
            <el-switch v-model="form.emailInformationEntire.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.isUnnormalDemand.name}}</td>
          <td>
            <el-switch v-model="form.isUnnormalDemand.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.isIllegalDemand.name}}</td>
          <td>
            <el-switch v-model="form.isIllegalDemand.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.checkRouter.name}}</td>
          <td>
            <el-switch v-model="form.checkRouter.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.checkAppConfig.name}}</td>
          <td>
            <el-switch v-model="form.checkAppConfig.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.checkDomainAccess.name}}</td>
          <td>
            <el-switch v-model="form.checkDomainAccess.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.checkLog.name}}</td>
          <td>
            <el-switch v-model="form.checkLog.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>
        <tr>
          <td class="td">{{form.checkMonitoring.name}}</td>
          <td>
            <el-switch v-model="form.checkMonitoring.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
          
          <td class="td">{{form.trackingUserFeedback.name}}</td>
          <td>
            <el-switch v-model="form.trackingUserFeedback.value" active-text="是" inactive-text="否">
            </el-switch>
          </td>
        </tr>

        <tr>
          <td class="td td-width"><span class="tag">*</span>{{form.operater.name}}</td>
          <td>
            <el-input size="small" :placeholder="'请输入' + form.operater.name" v-model="form.operater.value"></el-input>
          </td>

          <td class="td td-width"><span class="tag">*</span>{{form.examiner.name}}</td>
          <td>
            <el-input size="small" :placeholder="'请输入' + form.examiner.name" v-model="form.examiner.value"></el-input>
          </td>
        </tr>

        <tr class="tr">
          <td class="td"><span class="tag">*</span>{{form.actualOperateTime.name}}</td>
          <td>
            <el-date-picker type="datetime" class="select-width" v-model="form.actualOperateTime.value"
              size="small" :placeholder="'请选择' + form.actualOperateTime.name"
              align="right" :clearable="false" :editable="false" @change="handleDate1(form.actualOperateTime.value)">
            </el-date-picker>
          </td>

          <td class="td"><span class="tag">*</span>{{form.examOverTime.name}}</td>
          <td>
            <el-date-picker type="datetime" class="select-width" v-model="form.examOverTime.value"
              size="small" :placeholder="'请选择' + form.examOverTime.name"
              align="right" :clearable="false" :editable="false" @change="handleDate2(form.examOverTime.value)">
            </el-date-picker>
          </td>
        </tr>

        <tr class="tr"><!-- 复核人 add 2023-09-21 -->
          <td class="td">{{form.doubleCheck.name}}</td>
          <td colspan="3">
            <el-input size="small" :placeholder="'请输入' + form.doubleCheck.name" v-model="form.doubleCheck.value"></el-input>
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

    <div class="domain-footer">
      <!-- <el-radio-group size="small" v-model="release_value" @change="handleJumpRelease">
        <el-radio-button v-for="item in release_List" :label="item.name" :key="item.name">发布{{item.name}}</el-radio-button>
      </el-radio-group> -->
      <!-- <el-radio-group size="small" v-model="release_value" @change="handleJumpRelease3"> -->
      <!-- <el-radio-group size="small" v-model="release_value" @change="jumpDirectRelease">
        <el-radio-button v-for="item in release_List" :label="item.name" :key="item.name">发布{{item.name}}</el-radio-button>
      </el-radio-group> -->
      <div v-if="release_List.length>0" style="padding: 30px;text-align: center;">
          <el-button  type="primary" v-for="item in release_List" :label="item.name" :key="item.name" @click="jumpDirectRelease(item.name)">
                发布{{ item.name }}
          </el-button>
        </div>
      <!-- <span class="middle-style" ></span> -->
      
      <el-button  size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled" @click="onConfirm">提 交</el-button>
    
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
    userId: String,
    instanceId: String,
    modeType: String,
    category:String
  },
  data() {
    return {
      visible:false,
      disabled: false,
      form: {
        releaseSuccess: { id: 'releaseSuccess', name: '发布是否成功', value: true },
        isFirstOnline: { id: 'isFirstOnline', name: '是否是应用首次上线', value: false },
        isMutilAppRelease: { id: 'isMutilAppRelease', name: '是否是多应用发布(>=5)', value: false },
        isMutilAppConfigModify: { id: 'isMutilAppConfigModify', name: '是否是多应用配置更改(>=3)', value: false },
        isNeedDBACheck: { id: 'isNeedDBACheck', name: '是否需要DB信息核对', value: false },
        isInformDBA: { id: 'isInformDBA', name: '是否有告知DBA', value: false },
        isSqlUpdate: { id: 'isSqlUpdate', name: '是否有DB语句更新', value: false },
        isRouterChange: { id: 'isRouterChange', name: '是否有路由变更', value: false },
        isConfigChange: { id: 'isConfigChange', name: '是否有配置变更', value: false },
        emailInformationEntire: { id: 'emailInformationEntire', name: '邮件提供信息是否齐全', value: false },
        isUnnormalDemand: { id: 'isUnnormalDemand', name: '是否有非常规需求', value: false },
        isIllegalDemand: { id: 'isIllegalDemand', name: '是否有违规需求', value: false },
        checkRouter: { id: 'checkRouter', name: '检查路由配置', value: false },
        checkAppConfig: { id: 'checkAppConfig', name: '检查应用配置', value: false },
        checkDomainAccess: { id: 'checkDomainAccess', name: '检查域名访问', value: false },
        checkLog: { id: 'checkLog', name: '检查日志', value: false },
        checkMonitoring: { id: 'checkMonitoring', name: '检查监控', value: false },
        trackingUserFeedback: { id: 'trackingUserFeedback', name: '跟踪用户反馈', value: false }, 
        operater: { id: 'operater', name: '运维操作人', value: this.getUserName() },
        examiner: { id: 'examiner', name: '运维审查人', value: this.getUserName() },
        actualOperateTime: { id: 'actualOperateTime', name: '运维实际操作时间', value: this.defaultTime() },
        examOverTime: { id: 'examOverTime', name: '运维审查结束时间', value: this.defaultTime() },
        doubleCheck: { id: 'doubleCheck', name: '复核人', value: '' }, // add 2023-09-21
        remark: { id: 'remark', name: '备注', value: '' }
      },
      userName: '',
      release_List: [],
      release_value: '',
    }
  },
  created() {
    // if (this.modeType === 'appReleasePublishProcess' || this.modeType === 'imReleasePublishProcess') {
    if (this.modeType === 'appReleasePublishProcess' || this.modeType === 'dp2ReleaseProcess' || this.modeType === 'dpzr2ReleaseProcess') {
      this.getRelaseType();
    }
  },

  methods: {
    /** 格式化时间 */
    handleDate1(value) {
      this.form.actualOperateTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    handleDate2(value) {
      this.form.examOverTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 默认时间 */
    defaultTime() {
      const date = new Date();
      date.setTime(date.setMinutes(date.getMinutes() + 20));
      return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 获取当前用户 */
    getUserName() {
      let userData = JSON.parse(sessionStorage.getItem('user'));
      return userData.user.name;
    },

    /** 获取发布分类按钮 */
    getRelaseType() {
      this.$get(
        this.baseURL + this.site.applicationJump, {
          processInstanceId: this.instanceId
        }
      ).then((res) => {
        if (res.code == 0) {
          console.log(res.object)
          this.release_List = res.object;
        } else {
          this.$message.error(res.msg);
        }
      })
    },

    // /** 跳转发布系统 */
    // handleJumpRelease(value) {
    //   window.open(this.releaseURL + "/#/publish_flow/publish_flow?processInstanceId=" + this.instanceId + "&project_name=" + value)
    // },

    /**
     * 跳转发布3（2022）系统
     * add 2022-02-05
     */
    handleJumpRelease3(value) {
      // return;
      window.open(this['releaseURL3'] + "/#/publish_flow/publish_flow?processInstanceId=" + this.instanceId + "&project_name=" + value)
    },
    /**
     * 跳转到流程发布页
     * 2022-07-20
     */
    jumpDirectRelease(value) {
      this.release_value = '';
      window.open(`/processPublish?processInstanceId=${this.instanceId}&project_name=${value}&category=${this.category}`);
    }, // jumpDirectRelease

    /** 提交审核 */
    release() {
      let that = this;
      that.disabled = true;
      this.visible = false
      if (!that.form.operater.value) {
        that.$message.warning('输入' + that.form.operater.name);
        return;
      }
      if (!that.form.examiner.value) {
        that.$message.warning('输入' + that.form.examiner.name);
        return;
      }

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
onConfirm(){
      this.$confirm('应用是否已经全部发布', {
            confirmButtonText: '确认',
            cancelButtonText: '再看看',
            type: 'warning'
          }).then(() => {
            this.release();
          }).catch(() => {

          });
    },
  }
}
</script>

<style lang="scss" scoped>
@import "../../Drawer/drawer.scss";
.domain-footer {
  margin-top: 10px;
}
.middle-style {
  display: inline-block;
  padding: 0 100px
}
</style>