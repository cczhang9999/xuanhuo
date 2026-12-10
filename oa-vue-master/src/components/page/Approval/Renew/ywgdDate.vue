<template>
  <div class="drawer-body">
    <table class="table tr-bg">
      <tbody>
        <tr>
          <td class="td"><span class="tag">*</span>{{form.dateTime.name}}</td>
            <td>
              <el-date-picker type="datetime" class="select-width" v-model="form.dateTime.value"
                :picker-options="expireTimeOption" size="small" :placeholder="'请选择' + form.dateTime.name"
                align="left" :clearable="false" :editable="false" @change="handleDate">
              </el-date-picker>
            </td>
        </tr>

        <tr>
          <td class="td">{{form.remark.name}}</td>
          <td>
            <el-input type="textarea" :autosize="{ minRows: 2 }" placeholder="备注" v-model="form.remark.value"></el-input>
          </td>
        </tr>

      </tbody>
    </table>
    <div class="domain-footer">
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
      disabled: false,
      form: {
        dateTime: { id: 'dateTime', name: '预计完成时间', value: '' },
        remark: { id: 'remark', name: '备注', value: '' }
      },
      expireTimeOption: {
        disabledDate(date) {
          return date.getTime() < Date.now() - 24 * 60 * 60 * 1000;
        }
      }
    }
  },
  methods: {
    handleDate(value) {
      // 存成可读字符串，避免 moment().format() 产出 ISO（如 2026-08-26T16:00:00.000Z）
      this.form.dateTime.value = parseTime(value, '{y}-{m}-{d} {h}:{i}:{s}');
    },
    toDateTimeString(val) {
      if (val == null || val === '') return '';
      if (typeof val === 'string' && /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(val.trim())) {
        return val.trim();
      }
      return parseTime(val, '{y}-{m}-{d} {h}:{i}:{s}') || '';
    },

    /** 提交审核 */
    release() {
      let that = this;

      that.form.dateTime.value = that.toDateTimeString(that.form.dateTime.value);
      if (!that.form.dateTime.value) {
          that.$message.warning('请选择' + that.form.dateTime.name);
          return;
        }

      that.disabled = true;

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
  }
}
</script>

<style lang="scss" scoped>
@import "../../Drawer/drawer.scss";
.td-width {
  width: 170px;
}
.domain-footer {
  margin-top: 10px;
}
</style>