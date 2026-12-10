<template>
  <div class="header">
    <!-- 折叠按钮 -->
    <div class="collapse-btn" @click="collapseChage">
      <i class="el-icon-menu"></i>
    </div>

    <Breadcrumb class="fl"></Breadcrumb>

    <div class="header-right">
      
      <div class="header-user-con">
        
        <div style="font-size:12px;margin-right:10px;">版本：{{version}}</div>
        <!-- 返回门户 -->
        <div style="margin-right:10px;cursor: pointer;" @click="backSSO">
          <el-tooltip effect="dark" content="返回门户" placement="bottom">
            <i class="el-icon-monitor"></i>
          </el-tooltip>
        </div>
        <div style="margin-right:10px;cursor: pointer;" class="notification">
          <el-popover
              placement="bottom"
              trigger="click"
              v-model="visiblemessage"
              popper-class="messagepopper"
          >
            <message-notification @ishave="ishave" ></message-notification>
            <el-badge slot="reference" v-if="dot==0" class="item1"><i class="el-icon-bell" @click="clickbadge"></i>
            </el-badge>
            <el-badge slot="reference" v-else :max="99" :value="dot" class="item1"><i class="el-icon-bell" @click="clickbadge"></i>
            </el-badge>
          </el-popover>
        </div>
        <!-- 全屏显示 -->
        <div class="btn-fullscreen" @click="handleFullScreen">
          <el-tooltip effect="dark" :content="fullscreen ? `取消全屏` : `全屏`" placement="bottom">
            <i class="el-icon-rank"></i>
          </el-tooltip>
        </div>

        <!-- 用户头像 -->
        <div class="user-avator">
          <img src="../../../assets/img/img.jpg"/>
        </div>

        <!-- 用户名下拉菜单 -->
        <el-dropdown class="user-name" trigger="hover" @command="handleCommand">
          <span class="el-dropdown-link">
            {{ username }}
            <i class="el-icon-caret-bottom"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="return">返回门户</el-dropdown-item>
            <el-dropdown-item command="modify">修改资料</el-dropdown-item>
            <el-dropdown-item divided command="loginout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
        <!-- 组织 2024-02-19 -->
        <!-- <template v-if="!organizes || organizes.length === 0"> -->
        <template v-if="!organizeShow">
        </template>
        <!-- <template v-else-if="organizes.length === 1"> -->
        <template v-else>
          <el-tooltip class="item" effect="dark" content="所在组织" placement="bottom-end">
            <!-- <div style="margin-left:10px;display:inline-block;font-size:14px;">({{ organizes[0].name }})</div> -->
            <div style="margin-left:10px;display:inline-block;font-size:14px;">(组织: {{ organizeShow }})</div>
          </el-tooltip>
        </template>
        <!-- <template v-else>
          <el-tooltip class="item" effect="dark" content="所在组织，点击查看所有" placement="bottom-end">
            <el-dropdown class="user-name" trigger="click">
              <span class="el-dropdown-link">
                ({{ organizes[0].name }} ({{organizes.length}}))
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item v-for="(ov, oInd) in organizes" :key="'o_' + oInd">{{ov.name}}</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </el-tooltip>
        </template> -->
      </div>
    </div>

    <el-dialog center title="修改资料" width="30%" :close-on-click-modal="false" :visible.sync="dialogFormVisible">
      <el-form size="small" label-position="top" :model="ruleForm" ref="ruleForm">
        <el-form-item label="所属部门">
          <el-input v-model="ruleForm.department" placeholder="请输入所属部门" clearable></el-input>
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="ruleForm.name" placeholder="请输入用户名" clearable></el-input>
        </el-form-item>

        <el-form-item label="小飞机ID">
          <el-input v-model="ruleForm.no" disabled placeholder="请输入小飞机ID" onkeyup="value=value.replace(/[^\d]/g,'')"
                    clearable>
          </el-input>
        </el-form-item>
        <!-- <el-form-item label="工作机号">
          <el-input v-model="ruleForm.tel" placeholder="请输入工作机号" clearable></el-input>
        </el-form-item> -->
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" type="info" icon="el-icon-close" @click="resetForm()">关 闭</el-button>
        <el-button size="small" type="primary" icon="el-icon-check" @click="changeUserData()">提 交</el-button>
      </div>
    </el-dialog>

  </div>
</template>
<script>
import bus from "common/bus";
import config from "@/assets/js/baseUrl"; // 2024-06-28
import {removeToken} from "@/assets/js/auth"; // 2024-06-28
import Breadcrumb from "common/Breadcrumb";
import messageNotification from "../../messageNotification/index";
import watermarkH from 'watermark-dom';
import watermarkD from '../../../utils/watermark';
import {mapState} from 'vuex'

import loginTools from "@/utils/newLogin.js"; // 2022-06-30

export default {

  components: {Breadcrumb, messageNotification},
  data() {
    return {
      collapse: false,
      fullscreen: false,
      visiblemessage: false,
      username: "",
      organizes: [], // 组织 2024-02-19
      organizeShow: '', // 组织显示 2024-02-19
      dot: 0,
      dialogFormVisible: false,
      ruleForm: {
        department: "",
        name: "",
        no: ""
      },
      version:''
    };
  },
  computed: {
    ...mapState({
      isvisiblemessage: state => state.isvisiblemessage,
      closevisiblemessage: state => state.closevisiblemessage,
    }),
    isVisiblemessage() {
      return this.visiblemessage
    },
  },
  watch: {
    isVisiblemessage(newVal) {
      if (newVal && !this.time) {
        this.time = setTimeout(() => {
          this.visiblemessage = false
          this.time = null
        }, 4000)
      }
    },
    isvisiblemessage(newVal, oldVal) {
      this.visiblemessage = true
    },
    closevisiblemessage(newVal, oldVal) {
      console.log("我关闭了visiblemessage~~~~~~~~")
      this.visiblemessage = false
    },
  },
  created() {
   this.version= API_CONFIG.MY_VERSION
    if (document.body.clientWidth < 1500) {
      this.collapseChage();
    }
    this.username = sessionStorage.getItem("ms_username");
    let userData = JSON.parse(sessionStorage.getItem('user'));
    // console.log(` userData ... `, userData);
    this.organizes = userData.organizes; // add 2024-02-19
    if (this.organizes && this.organizes.length) {
      let os = '';
      this.organizes.forEach((d)=>{
        if (os) {
          os += '/' + d.name;
        } else {
          os = d.name;
        }
      });
      this.organizeShow = os;
    }

    let date = new Date()
    let nowMonth = date.getMonth() + 1
    let strDate = date.getDate()
    let fenge = "."
    let nowDate = date.getFullYear() + fenge + nowMonth + fenge + strDate

    watermarkD.set(userData.user.name + ' ' + nowDate)
    watermarkH.load({
      watermark_txt: userData.user.name + ' ' + nowDate,
      watermark_x: 0,//水印起始位置Y轴坐标
      watermark_y: 0,//水印起始位置Y轴坐标
      watermark_rows: 10,//水印行数
      watermark_cols: 10,//水印列数
      watermark_x_space: 50,//水印x轴间隔
      watermark_y_space: 50,//水印y轴间隔
      watermark_font: '微软雅黑',//水印字体
      watermark_color: '#18191a',//水印字体颜色
      watermark_fontsize: '16px',//水印字体大小
      watermark_alpha: 0.005,//水印透明度，要求设置在大于等于0.005
      watermark_width: 100,//水印宽度
      watermark_height: 50,//水印长度
      watermark_angle: 30,//水印倾斜度数
    })
  },

  methods: {
    clickbadge() {
      // this.$store.commit('changemessagecount1') // 刷新列表页
      // this.$store.commit('changemessagecount') // 刷新列表页
    },
    ishave(val) {
      this.dot = val
    },
    /** 用户名下拉菜单选择事件 */
    handleCommand(command) {
      if (command == "loginout") {
      	let self = this;
        
        self.$post(
              config.authUrl + self.site.Logout
          ).then(res => {
            sessionStorage.removeItem("ms_username");
            sessionStorage.removeItem("user");
            removeToken(); // 清理token
            window.location.href = config.ssoUrl;
          });
      }

      if (command == "return") {
        this.backSSO();
      }

      if (command == "modify") {
        let userData = JSON.parse(sessionStorage.getItem('user'))
        this.ruleForm.name = userData.user.name
        // 因权限处理相关而变更的处理 2022-06-30
        this.ruleForm.department = '';
        this.ruleForm.no = '';
        this.dialogFormVisible = true
      }
    },

    /** 侧边栏折叠 */
    collapseChage() {
      this.collapse = !this.collapse;
      bus.$emit("collapse", this.collapse);
    },

    /** 全屏事件 */
    handleFullScreen() {
      let element = document.documentElement;
      if (this.fullscreen) {
        if (document.exitFullscreen) {
          document.exitFullscreen();
        } else if (document.webkitCancelFullScreen) {
          document.webkitCancelFullScreen();
        } else if (document.mozCancelFullScreen) {
          document.mozCancelFullScreen();
        } else if (document.msExitFullscreen) {
          document.msExitFullscreen();
        }
      } else {
        if (element.requestFullscreen) {
          element.requestFullscreen();
        } else if (element.webkitRequestFullScreen) {
          element.webkitRequestFullScreen();
        } else if (element.mozRequestFullScreen) {
          element.mozRequestFullScreen();
        } else if (element.msRequestFullscreen) {
          element.msRequestFullscreen();
        }
      }
      this.fullscreen = !this.fullscreen;
      // 控制左侧菜单缩进,菜单在打开情况下随页面伸缩,用户主动缩菜单不处理
      if (!this.collapse){
        bus.$emit("collapse", this.fullscreen);
      }
    },

    /** 修改资料 */
    changeUserData() {
      let self = this;
      let userData = JSON.parse(sessionStorage.getItem('user'))
      self.ruleForm.id = userData.user.id;
      self
          .$post(
              self.baseURL + self.site.userUpdate, self.ruleForm
          )
          .then(res => {
            if (res.code == 0) {
              this.dialogFormVisible = false;
              this.updatedUser();
              this.$message.success("修改成功");
            } else {
              this.$message.error(res.msg);
            }
          });
    },

    /** 获取最新用户数据 */
    updatedUser() {
      let self = this;
      // self.$get(self.baseURL + self.site.index).then((res) => {
      //   this.username = res.object.user.name;
      //   sessionStorage.setItem("ms_username", res.object.user.name);
      //   sessionStorage.setItem("user", JSON.stringify(res.object));
      // });
      // 变更授权方式 200-06-30
      loginTools.getLoginData(this, (loginData)=>{
        self.username = loginData.user.name;
        sessionStorage.removeItem("ms_username");
        sessionStorage.removeItem("user");
        sessionStorage.setItem("ms_username", loginData.user.name);
        sessionStorage.setItem("user", JSON.stringify(loginData));
      });
    },

    resetForm(formName) {
      this.dialogFormVisible = false;
    },

    backSSO() {
      window.location.href = config.ssoUrl;
    }
  }
};
</script>
<style lang="scss" scoped>


.header {
  overflow: hidden;
  position: relative;
  box-sizing: border-box;
  width: 100%;
  height: 50px;
  background-color: #ffffff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.collapse-btn {
  float: left;
  font-size: 20px;
  padding: 0 15px;
  cursor: pointer;
  line-height: 50px;
}

.header .logo {
  float: left;
  width: 250px;
  line-height: 50px;
}

.header-right {
  float: right;
  padding-right: 10px;
}

.header-user-con {
  display: flex;
  height: 50px;
  font-size: 22px;
  align-items: center;
}

.btn-fullscreen {
  transform: rotate(45deg);
  margin-right: 5px;
  font-size: 24px;
}

.btn-bell,
.btn-fullscreen {
  position: relative;
  width: 30px;
  height: 30px;
  text-align: center;
  border-radius: 15px;
  cursor: pointer;
}

.btn-bell-badge {
  position: absolute;
  right: 0;
  top: -2px;
  width: 8px;
  height: 8px;
  border-radius: 4px;
  background: #f56c6c;
  color: #fff;
}

.btn-bell .el-icon-bell {
  color: #fff;
}

.user-name {
  margin-left: 10px;
}

.user-avator {
  margin-left: 20px;
}

.user-avator img {
  display: block;
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.el-dropdown-link {
  cursor: pointer;
}


</style>
