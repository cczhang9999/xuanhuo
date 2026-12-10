<template>
  <!-- 非 table 表单（otherProcess 动态表单）用的块级展示 -->
  <div v-if="enabled" class="common-start-fields-block">
    <el-form label-width="110px" size="small">
      <el-form-item label="紧急度" required>
        <el-radio-group v-model="urgency">
          <el-radio label="高">高</el-radio>
          <el-radio label="中">中</el-radio>
          <el-radio label="低">低</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="期望时间" required>
        <el-date-picker
          v-model="expectDate"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择期望时间"
          :clearable="false"
          :editable="false"
        />
      </el-form-item>
      <el-form-item v-if="!hideDisabledComplete" label="预期完成时间">
        <el-date-picker
          disabled
          type="date"
          placeholder="接单人在审批环节填写"
          :clearable="false"
          :editable="false"
        />
        <span class="common-hint">接单人在审批环节填写</span>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import {
  getCommonProcessFieldsState,
  getDefaultExpectDate,
  setCommonUrgency,
  setCommonExpectDate,
} from './commonProcessFields';

export default {
  name: 'CommonStartFieldsBlock',
  props: {
    enabled: {
      type: Boolean,
      default: true,
    },
    hideDisabledComplete: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    const s = getCommonProcessFieldsState();
    return {
      urgency: s.urgency || '中',
      expectDate: s.expectDate || getDefaultExpectDate(),
    };
  },
  watch: {
    urgency(val) {
      setCommonUrgency(val);
    },
    expectDate(val) {
      setCommonExpectDate(val || getDefaultExpectDate());
    },
  },
  mounted() {
    const s = getCommonProcessFieldsState();
    this.urgency = s.urgency || '中';
    this.expectDate = s.expectDate || getDefaultExpectDate();
    setCommonUrgency(this.urgency);
    setCommonExpectDate(this.expectDate);
  },
};
</script>

<style scoped>
.common-start-fields-block {
  margin: 8px 12px 16px;
  padding: 8px 12px 0;
  background: #fafafa;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}
.common-hint {
  margin-left: 8px;
  font-size: 12px;
  color: #e6a23c;
}
</style>
