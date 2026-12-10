<template>
  <tr class="tr common-start-fields-row">
    <td class="td"><span class="tag">*</span>紧急度</td>
    <td colspan="3">
      <el-radio-group v-model="urgency" size="small">
        <el-radio label="高">高</el-radio>
        <el-radio label="中">中</el-radio>
        <el-radio label="低">低</el-radio>
      </el-radio-group>
    </td>
  </tr>
</template>

<script>
import {
  getCommonProcessFieldsState,
  setCommonUrgency,
} from './commonProcessFields';

export default {
  name: 'CommonUrgencyRow',
  data() {
    const s = getCommonProcessFieldsState();
    return {
      urgency: s.urgency || '中',
    };
  },
  watch: {
    urgency(val) {
      setCommonUrgency(val);
    },
  },
  mounted() {
    const s = getCommonProcessFieldsState();
    this.urgency = s.urgency || '中';
    setCommonUrgency(this.urgency);
  },
};
</script>
