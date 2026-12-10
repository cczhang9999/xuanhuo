<template>
  <div class="drawer-body">
    <!-- 堡垒机账号申请流程 -->
    <div class="button-header">
      <el-button size="small" type="info" icon="el-icon-back" :disabled="disabled" @click="close">返 回</el-button>
      <el-button size="small" type="primary" icon="el-icon-check" :disabled="disabled" :loading="disabled"
        @click="release">发 布</el-button>
      <el-button v-if="!detail" size="small" type="primary" icon="el-icon-paperclip" @click="handleSaveDraft">保存草稿
      </el-button>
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
                    <td class="td">{{form.belong.name}}</td>
                    <td>
                      <el-input size="small" suffix-icon="el-icon-edit" disabled
                        v-model="form.belong.value">
                      </el-input>
                    </td>

                    <td class="td"><span class="tag">*</span>{{form.userName.name}}</td>
                    <td>
                      <el-input size="small" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.userName.name"
                        v-model="form.userName.value">
                      </el-input>
                    </td>
                  </tr>

                  <tr>
                    <td class="td"><span class="tag">*</span>{{form.loginName.name}}</td>
                    <td colspan="3">
                      <el-input size="small" suffix-icon="el-icon-edit" placeholder="账号只能输入大小写字母与数字"
                        v-model="form.loginName.value" onkeyup="value=value.replace(/[^\w\/]/ig,'')" @change="handleReplace">
                      </el-input>
                    </td>

                    <!-- <td class="td"><span class="tag">*</span>{{form.role.name}}</td>
                    <td>
                      <el-select v-model="form.role.value" size="small" class="select-width"
                        :placeholder="'请选择' + form.role.name" @change="handleRoleLabel">
                        <el-option v-for="item in roleGroup" :key="item.id" :label="item.role_name" :value="item.id">
                        </el-option>
                      </el-select>
                    </td> -->
                  </tr>

                  <tr>
                    <td class="td"><span class="tag">*</span>{{form.department.name}}</td>
                    <td>
                      <!--                      <el-input size="small" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.department.name"-->
                      <!--                        v-model="form.department.value">-->
                      <!--                      </el-input>-->
                      <el-select v-model="form.department.value" class="select-width" size="small"
                                 :placeholder="'请选择' + form.department.name">
                        <el-option v-for="item in departments" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                      </el-select>
                      <!-- <el-select v-model="form.department.value" size="small" class="select-width"
                        :placeholder="'请选择' + form.department.name" @change="handleBmenLabel">
                        <el-option v-for="item in bmenGroup" :key="item.id" :label="item.name" :value="item.id">
                        </el-option>
                      </el-select> -->
                    </td>

                    <td class="td"><span v-if="form.authInfo.value == 'custom'" class="tag">*</span>{{form.password.name}}
                    </td>
                    <td>
                      <el-tooltip effect="dark" content="密码必须含有小写字母、大写字母、数字、特殊符号(小写)以及长度为8-16位" placement="right">
                      <el-input size="small" show-password type="password"
                        :placeholder="'请输入' + form.password.name"
                        v-model="form.password.value" :disabled="form.authInfo.value == 'auto'">
                      </el-input>
                      </el-tooltip>
                    </td>
                  </tr>

                  <tr>

                    <td class="td">{{form.authInfo.name}}</td>
                    <td>
                      <el-radio-group v-model="form.authInfo.value" @change="handleChangePassword">
                        <el-radio label="custom">custom</el-radio>
                        <el-radio label="auto" disabled>auto</el-radio>
                      </el-radio-group>
                    </td>

                    <td class="td"><span v-if="form.authInfo.value == 'custom'"
                        class="tag">*</span>{{form.ensurePassword.name}}</td>
                    <td>
                      <el-tooltip effect="dark" content="密码必须含有小写字母、大写字母、数字、特殊符号(小写)以及长度为8-16位" placement="right">
                      <el-input size="small" show-password type="password"
                        :placeholder="'请再次输入密码'"
                        v-model="form.ensurePassword.value" :disabled="form.authInfo.value == 'auto'">
                      </el-input>
                      </el-tooltip>
                    </td>
                  </tr>

                  <tr>
                    <td class="td">{{form.userType.name}}</td>
                    <td>
                      <el-radio-group v-model="form.userType.value" @change="handleEffectiveTime">
                        <el-radio label="正式用户">正式用户</el-radio>
                        <el-radio label="临时用户">临时用户</el-radio>
                      </el-radio-group>
                    </td>

                    <td class="td">下次登录时<br>必须修改密码</td>
                    <td>
                      <el-switch v-model="form.loginModifyPwd.value"
                        active-text="是" inactive-text="否">
                      </el-switch>
                    </td>
                  </tr>

                  <tr>
                    <td class="td">{{form.phoneNumber.name}}</td>
                    <td>
                      <el-input size="small" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.phoneNumber.name"
                        v-model="form.phoneNumber.value" oninput="value=value.replace(/[^\d]/g,'')">
                      </el-input>
                    </td>

                    <td class="td"><span v-if="form.authInfo.value == 'auto'" class="tag">*</span>{{form.email.name}}</td>
                    <td>
                      <el-input size="small" suffix-icon="el-icon-edit" :placeholder="'请输入' + form.email.name"
                        v-model="form.email.value" @change="handleEmailFormat">
                      </el-input>
                    </td>
                  </tr>

                  <!-- <tr>
                    <td class="td">{{form.usergroups.name}}</td>
                    <td>
                      <el-select multiple v-model="form.usergroups.arr" size="small" class="select-width"
                        :placeholder="'请选择' + form.usergroups.name">
                        <el-option v-for="item in userGroup" :key="item.id" :label="item.name" :value="item.id">
                        </el-option>
                      </el-select>
                    </td>

                    <td class="td">{{form.authType.name}}</td>
                    <td>
                      <el-select v-model="form.authType.value" size="small" class="select-width"
                        placeholder="" @change="handleAuthTypeLabel" disabled>
                        <el-option v-for="item in authGroup" v-if="item.enabled" :key="item.id" :label="item.name"
                          :value="item.id">
                        </el-option>
                      </el-select>
                    </td>
                  </tr> -->

                  <tr>
                    <td class="td">{{form.startTime.name}}</td>
                    <td>
                      <el-date-picker :disabled="form.userType.value == '正式用户' ? true : false" type="datetime"
                        class="select-width" v-model="form.startTime.value" size="small" :picker-options="expireTimeOption"
                        :placeholder="'请选择' + form.startTime.name" align="right" :clearable="false" :editable="false"
                        @change="handleDate1(form.startTime.value)">
                      </el-date-picker>
                    </td>

                    <td class="td">{{form.closeTime.name}}</td>
                    <td>
                      <!-- <el-date-picker :disabled="form.userType.value == '正式用户' ? true : false" type="datetime"
                        class="select-width" v-model="form.closeTime.value" size="small" :picker-options="expireTimeOption"
                        :placeholder="'请选择' + form.closeTime.name" align="right" :clearable="false" :editable="false"
                        @change="handleDate2(form.closeTime.value)">
                      </el-date-picker> -->
                      <el-select v-model="form.closeTime.value" size="small" class="select-width"
                        :placeholder="'请选择' + form.closeTime.name" @change="handleDate2" :disabled="form.userType.value == '正式用户' ? true : false">
                        <el-option v-for="item in timeGroup" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                      </el-select>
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
      title: '',
      disabled: false,
      departments: [
        {
          value: 'KST研发部',
          label: 'KST研发部'
        },  {
          value: '系统研发部',
          label: '系统研发部'
        },  {
          value: 'KST测试部',
          label: 'KST测试部'
        },  {
          value: 'KST大数据',
          label: 'KST大数据'
        },  {
          value: 'KST运营中心',
          label: 'KST运营中心'
        }, {
          value: '支付研发部',
          label: '支付研发部'
        },  {
          value: '支付测试部',
          label: '支付测试部'
        },  {
          value: 'DC研发部',
          label: 'DC研发部'
        },  {
          value: '运维部',
          label: '运维部'
        },  {
          value: '网络安全部',
          label: '网络安全部'
        },  {
          value: '比分研发部',
          label: '比分研发部'
        },  {
          value: '比分测试部',
          label: '比分测试部'
        },  {
          value: 'QXW研发部',
          label: 'QXW研发部'
        },  {
          value: 'QXW测试部',
          label: 'QXW测试部'
        },  {
          value: 'KST技术客服',
          label: 'KST技术客服'
        },  {
          value: 'QXW技术客服',
          label: 'QXW技术客服'
        },  {
          value: '比分技术客服',
          label: '比分技术客服'
        },  {
          value: '其他',
          label: '其他'
        }
      ],
      form: {
        loginName: { id: 'loginName', name: '账号', value: this.getUserName() },

        userName: { id: 'userName', name: '姓名', value: this.getUserName() },

        department: { id: 'department', name: '部门', value: '' },

        // role: { id: 'role', name: '角色', value: 5, label: '操作员' },

        authInfo: { id: 'authInfo', name: '密码类型', value: 'custom' },

        password: { id: 'password', name: '密码', value: '', password: true },

        ensurePassword: { id: 'ensurePassword', name: '确认密码', value: '', password: true },

        loginModifyPwd: { id: 'loginModifyPwd', name: '下次登录时必须修改密码', value: false },

        belong: { id: 'belong', name: '申请人归属', value: 'BW' },

        phoneNumber: { id: 'phoneNumber', name: '手机号码', value: '' },

        email: { id: 'email', name: '邮箱', value: '' },

        // usergroups: { id: 'usergroups', name: '用户组', value: '', arr: [], label: '' },

        // authType: { id: 'authType', name: '身份验证', value: 103, label: '台湾新机房二次认证' },

        userType: { id: 'userType', name: '用户类型', value: '正式用户' },

        startTime: { id: 'startTime', name: '账号生效时间', value: '' },

        closeTime: { id: 'closeTime', name: '账号失效时间', value: '' },

        sourceRemark: { id: 'sourceRemark', name: '备注', value: '' }
      },
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      },
      timeGroup: [{
          value: '2h',
          label: '2小时'
        },{
          value: '5h',
          label: '5小时'
        },{
          value: '1d',
          label: '1天'
        },{
          value: '2d',
          label: '2天'
        },{
          value: '1w',
          label: '一周'
        },{
          value: '1m',
          label: '一个月'
      }],
      roleGroup: [],
      authGroup: [],
      userGroup: [],
      bmenGroup: []
    }
  },
  created() {
    /** 从草稿箱进入 */
    if (this.detail) {
      this.handleEditDraft(JSON.parse(this.detail));
    };
    // this.getRoleGroup('yb');
    // this.getAuthGroup('yb');
    // this.getUserGroup('yb');
    // this.getBmenGroup('yb');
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
            // if (that.form[key].arr && item.arr) {
            //   that.form[key].arr = item.arr;
            // }
            // if (that.form[key].label && item.label) {
            //   that.form[key].label = item.label;
            // }
            if (that.form[key].password && item.password) {
              that.form[key].password = item.password;
            }
          }
        }
      });
    },

    /** 获取账号名称 */
    getUserName() {
      let userData = JSON.parse(sessionStorage.getItem('user'));
      return userData.user.name;
    },

    /** 获取角色组 */
    // getRoleGroup(value) {
    //   let that = this;
    //   that.roleGroup = [];
    //   that.$get(that.privateURL + "/bastion/v1/user_role/", {
    //     belong: value
    //   }).then((res) => {
    //     if (res.code == 20000) {
    //       that.roleGroup = res.results;
    //     } else {
    //       setTimeout(() => {
    //         that.$message.error('获取角色组信息失败');
    //       }, 200);
    //     }
    //   })
    // },

    /** 获取身份验证组 */
    // getAuthGroup(value) {
    //   let that = this;
    //   that.authGroup = [];
    //   that.$get(that.privateURL + "/bastion/v1/auth_type/", {
    //     belong: value
    //   }).then((res) => {
    //     if (res.code == 20000) {
    //       that.authGroup = res.results;
    //     } else {
    //       setTimeout(() => {
    //         that.$message.error('获取身份验证信息失败');
    //       }, 200);
    //     }
    //   })
    // },

    /** 获取用户组 */
    // getUserGroup(value) {
    //   let that = this;
    //   that.userGroup = [];
    //   that.$get(that.privateURL + "/bastion/v1/user_group/", {
    //     belong: value
    //   }).then((res) => {
    //     if (res.code == 20000) {
    //       that.userGroup = res.results;
    //     } else {
    //       setTimeout(() => {
    //         that.$message.error('获取用户组信息失败');
    //       }, 200);
    //     }
    //   })
    // },

    /** 获取部门组 */
    // getBmenGroup(value) {
    //   let that = this;
    //   that.bmenGroup = [];
    //   that.$get(that.privateURL + "/bastion/v1/department/", {
    //     belong: value
    //   }).then((res) => {
    //     if (res.code == 20000) {
    //       that.bmenGroup = res.results;
    //     } else {
    //       setTimeout(() => {
    //         that.$message.error('获取部门组信息失败');
    //       }, 200);
    //     }
    //   })
    // },

    /** 申请人归属变更 */
    handleChangeBelong(value) {

    },

    /** 自动生成密码 */
    handleChangePassword(value) {
      if (value == 'auto') {
        this.form.password.value = '';
        this.form.ensurePassword.value = '';
      }
    },

    /** 默认时间 */
    defaultTime() {
      const date = new Date();
      return parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 默认账号生效时间 */
    handleEffectiveTime(value) {
      if (value == '临时用户') {
        this.form.startTime.value = this.defaultTime()
      } else {
        this.form.startTime.value = ''
      }
    },

    /** 格式化生成时间 */
    handleDate1(value) {
      this.form.startTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
      this.form.closeTime.value = '';
    },

    /** 格式化失效时间 */
    handleDate2(value) {
      let date = new Date(this.form.startTime.value);
      switch (value) {
        case '2h':
          date.setTime(date.setMinutes(date.getMinutes() + 120));
          break;
        case '5h':
          date.setTime(date.setMinutes(date.getMinutes() + 300));
          break;
        case '1d':
          date = date.setDate(date.getDate() + 1);
          date = new Date(date);
          break;
        case '2d':
          date = date.setDate(date.getDate() + 2);
          date = new Date(date);
          break;
        case '1w':
          date = date.setDate(date.getDate() + 7);
          date = new Date(date);
          break;
        case '1m':
          date = date.setDate(date.getDate() + 30);
          date = new Date(date);
          break;
        default:
          break;
      }
      this.form.closeTime.value = parseTime(date, '{y}-{m}-{d} {h}:{i}:{s}');
    },

    /** 保存草稿 */
    handleSaveDraft() {
      let that = this;
      let contValue = [];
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
          that.$message.warning(res.msg);
        }
      }).catch((err) => {
        that.$message.warning(err);
      });
    },

    /** 获取身份验证名称 */
    handleAuthTypeLabel(value) {
      // this.authGroup.forEach(elem => {
      //   if (elem.id == value) {
      //     this.form.authType.label = elem.name;
      //   }
      // });
    },

    /** 获取角色名称 */
    handleRoleLabel(value) {
      // this.roleGroup.forEach(elem => {
      //   if (elem.id == value) {
      //     this.form.role.label = elem.role_name;
      //   }
      // });
    },

    /** 获取部门名称 */
    handleBmenLabel(value) {
      // this.bmenGroup.forEach(elem => {
      //   if (elem.id == value) {
      //     this.form.department.label = elem.name;
      //   }
      // });
    },

    /** 账号校验 */
    handleReplace(value) {
      if (/["'<>%;)/(&+]/.test(value)) {
        this.$message.warning('帐号不允许包含中文字符和空格，加号(+)，冒号(:)，斜杠(/)');
      }
    },

    /** 邮箱校验 */
    handleEmailFormat(value) {
      let reg = /^([A-Za-z0-9_\-\.\u4e00-\u9fa5])+\@([A-Za-z0-9_\-\.])+\.([A-Za-z]{2,8})$/;
      if (!reg.test(value)) {
        this.$message.warning('邮箱格式不正确！请检查后重新输入！');
      }
    },

    /** 发布 */
    release() {
      let that = this;
      if (!that.title) {
        that.$message.warning('请输入流程标题');
        return;
      }
      if (!that.form.loginName.value) {
        that.$message.warning('请输入' + that.form.loginName.name);
        return;
      }
      if (/["'<>%;)/(&+]/.test(that.form.loginName.value)) {
        this.$message.warning('帐号不允许包含中文字符和空格，加号(+)，冒号(:)，斜杠(/)');
        return;
      }
      if (!that.form.userName.value) {
        that.$message.warning('请输入' + that.form.userName.name);
        return;
      }

      if (!that.form.department.value) {
        that.$message.warning('请输入' + that.form.department.name);
        return;
      }

      // if (!that.form.role.value) {
      //   that.$message.warning('请选择' + that.form.role.name);
      //   return;
      // }

      if (that.form.authInfo.value == 'custom' && that.form.password.value == '') {
        that.$message.warning('请输入' + that.form.password.name);
        return;
      }

      let regs = /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[~!@#$%^&*()_+`\-={}:";'<>?,.\/]).{8,16}$/;
      if (!regs.test(that.form.password.value)) {
        that.$message.warning('密码必须含有小写字母、大写字母、数字、特殊符号(小写)以及长度为8-16位');
        return;
      }

      if (that.form.authInfo.value == 'custom' && that.form.ensurePassword.value == '') {
        that.$message.warning('请再次输入密码');
        return;
      }

      if (that.form.password.value != that.form.ensurePassword.value) {
        that.$message.warning('两次密码输入不一致，请检查后重新输入。');
        return;
      }

      if (that.form.authInfo.value == 'auto' && that.form.email.value == '') {
        that.$message.warning('请输入' + that.form.email.name);
        return;
      }

      let reg = /^([A-Za-z0-9_\-\.\u4e00-\u9fa5])+\@([A-Za-z0-9_\-\.])+\.([A-Za-z]{2,8})$/;
      if (that.form.email.value != '' && !reg.test(that.form.email.value)) {
        this.$message.warning('邮箱格式不正确！请检查后重新输入！');
        return;
      }

      if (this.form.userType.value == '临时用户' && this.form.closeTime.value == '') {
        this.$message.warning('临时用户请设置账号失效时间！');
        return;
      }

      // if (this.form.authType.value == '') {
      //   this.$message.warning('获取身份验证信息失败，无法创建账号.');
      //   return;
      // }

      // 明文显示用户组名
      // that.form.usergroups.label = '';
      // for (let i = 0; i < that.userGroup.length; i++) {
      //   for (let j = 0; j < that.form.usergroups.arr.length; j++) {
      //     if (that.userGroup[i].id == that.form.usergroups.arr[j]) {
      //       that.form.usergroups.label += that.userGroup[i].name + ' ';
      //     }
      //   }
      // }
      // 用户组名上传id
      // that.form.usergroups.value = that.form.usergroups.arr.join(",");

      // 明文显示部门名称
      // that.bmenGroup.forEach(elem => {
      //   if (that.form.department.value == elem.id) {
      //     that.form.department.label = elem.name;
      //   }
      // });

      // 明文显示角色名称
      // that.roleGroup.forEach(elem => {
      //   if (that.form.role.value == elem.id) {
      //     that.form.role.label = elem.role_name;
      //   }
      // });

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
          that.$message.warning(res.msg);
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