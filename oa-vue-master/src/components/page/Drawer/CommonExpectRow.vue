<template>
  <!-- 注入用：固定四列，避免 td 上 v-if 破坏表格边框 -->
  <tr class="tr common-start-fields-row">
    <td class="td"><span class="tag">*</span>期望时间</td>
    <td>
      <el-date-picker
        v-model="expectDate"
        type="date"
        size="small"
        value-format="yyyy-MM-dd"
        placeholder="选择期望时间"
        class="select-width"
        :clearable="false"
        :editable="false"
      />
    </td>
    <td class="td">预期完成时间</td>
    <td>
      <el-date-picker
        disabled
        type="date"
        size="small"
        placeholder="接单人在审批环节填写"
        class="select-width"
        :clearable="false"
        :editable="false"
      />
    </td>
  </tr>
</template>

<script>
import {
  getCommonProcessFieldsState,
  getDefaultExpectDate,
  setCommonExpectDate,
} from './commonProcessFields';

export default {
  name: 'CommonExpectRow',
  props: {
    hideDisabledComplete: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    const s = getCommonProcessFieldsState();
    return {
      expectDate: s.expectDate || getDefaultExpectDate(),
    };
  },
  watch: {
    expectDate(val) {
      setCommonExpectDate(val || getDefaultExpectDate());
    },
  },
  mounted() {
    const s = getCommonProcessFieldsState();
    this.expectDate = s.expectDate || getDefaultExpectDate();
    setCommonExpectDate(this.expectDate);
  },
};
</script>
