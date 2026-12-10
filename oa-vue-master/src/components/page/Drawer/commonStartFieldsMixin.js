/**
 * 发起页公共字段（紧急度/期望时间）混入：表单内直接挂原生 tr 组件，保证列对齐
 */
import {
  getCommonProcessFieldsState,
  getDefaultExpectDate,
  setCommonUrgency,
  setCommonExpectDate,
  EXPECT_BY_PROCESS,
  isExpectByProcessValue,
} from './commonProcessFields';
import CommonUrgencyRow from './CommonUrgencyRow.vue';
import CommonExpectRow from './CommonExpectRow.vue';

export default {
  components: {
    CommonUrgencyRow,
    CommonExpectRow,
  },
  data() {
    const s = getCommonProcessFieldsState();
    return {
      commonUrgency: s.urgency || '中',
      commonExpectDate: s.expectDate || getDefaultExpectDate(),
      /** 运维工单等隐藏置灰预期完成时间 */
      hideDisabledComplete: !!s.hideDisabledComplete,
    };
  },
  watch: {
    commonUrgency(val) {
      setCommonUrgency(val);
    },
    commonExpectDate(val) {
      setCommonExpectDate(val || getDefaultExpectDate());
    },
  },
  mounted() {
    const s = getCommonProcessFieldsState();
    this.commonUrgency = s.urgency || '中';
    this.hideDisabledComplete = !!s.hideDisabledComplete;
    if (typeof this.expectTimeRadio !== 'undefined') {
      this.commonExpectDate = isExpectByProcessValue(s.expectDate)
        ? EXPECT_BY_PROCESS
        : (s.expectDate || EXPECT_BY_PROCESS);
    } else {
      this.commonExpectDate = s.expectDate || getDefaultExpectDate();
    }
    setCommonUrgency(this.commonUrgency);
    setCommonExpectDate(this.commonExpectDate);
  },
};
