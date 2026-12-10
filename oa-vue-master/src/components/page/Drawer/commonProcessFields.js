/**
 * 流程发起公共字段：紧急度 / 期望时间
 * 由 drawer 展示，经 $post(/task/start) 拦截合并进 detail
 */
import { Message } from 'element-ui';

/** 期望时间默认今天（yyyy-MM-dd） */
export function getDefaultExpectDate() {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

/** 大数据发布/权限等单选期望时间的默认项 */
export const EXPECT_BY_PROCESS = '按流程审批进行';

/** 空值、默认文案、或仅有 yyyy-MM-dd（公共字段默认今天）都视为未指定时间 */
export function isExpectByProcessValue(val) {
  const v = val == null ? '' : String(val).trim();
  if (!v || v === EXPECT_BY_PROCESS) {
    return true;
  }
  return /^\d{4}-\d{2}-\d{2}$/.test(v);
}

const state = {
  urgency: '中',
  expectDate: getDefaultExpectDate(),
  /** 运维工单等不展示置灰的预期完成时间 */
  hideDisabledComplete: false,
  enabled: false,
};

export function resetCommonProcessFields(opts = {}) {
  state.urgency = '中';
  state.expectDate = getDefaultExpectDate();
  state.hideDisabledComplete = !!opts.hideDisabledComplete;
  state.enabled = opts.enabled !== false;
}

export function getCommonProcessFieldsState() {
  return state;
}

export function setCommonUrgency(val) {
  state.urgency = val;
}

export function setCommonExpectDate(val) {
  state.expectDate = val;
}

export function setHideDisabledComplete(val) {
  state.hideDisabledComplete = !!val;
}

export function setCommonFieldsEnabled(val) {
  state.enabled = !!val;
}

/** 从已有 detail 回填（重提/草稿） */
export function hydrateCommonProcessFields(detail) {
  if (!detail) return;
  try {
    const parsed = typeof detail === 'string' ? JSON.parse(detail) : detail;
    let flat = [];
    if (Array.isArray(parsed)) {
      if (parsed.length > 0 && Array.isArray(parsed[0])) {
        flat = parsed[0];
      } else {
        flat = parsed;
      }
    }
    flat.forEach((item) => {
      if (!item || !item.id) return;
      if (item.id === 'urgency' && item.value) {
        state.urgency = item.value;
      }
      if ((item.id === 'expectDate' || item.id === 'expectTime') && item.value) {
        state.expectDate = String(item.value);
      }
    });
  } catch (e) {
    // ignore
  }
}

export function validateCommonProcessFields() {
  if (!state.enabled) {
    return true;
  }
  if (!state.urgency) {
    Message.error('请选择「紧急度」');
    return false;
  }
  if (!state.expectDate) {
    Message.error('请填写「期望时间」');
    return false;
  }
  return true;
}

export function toCommonDetailItems() {
  return [
    { id: 'urgency', name: '紧急度', value: state.urgency || '' },
    { id: 'expectDate', name: '期望时间', value: state.expectDate || '' },
  ];
}

/**
 * 合并公共字段到发起请求的 detail
 * @returns {boolean} false 表示校验失败应中断请求
 */
export function mergeCommonFieldsIntoStartParams(params) {
  if (!state.enabled || !params) {
    return true;
  }
  if (!validateCommonProcessFields()) {
    return false;
  }
  const items = toCommonDetailItems();
  try {
    let detailRaw = params.detail;
    if (detailRaw == null) {
      params.detail = JSON.stringify([items]);
      return true;
    }
    let detail = typeof detailRaw === 'string' ? JSON.parse(detailRaw) : detailRaw;
    if (!Array.isArray(detail)) {
      params.detail = JSON.stringify([items]);
      return true;
    }
    // detail 形态：[[{...}, ...]] 或 [{...}, ...]
    let firstRow;
    if (detail.length > 0 && Array.isArray(detail[0])) {
      firstRow = detail[0];
    } else {
      firstRow = detail;
      detail = [firstRow];
    }
    const ids = new Set(items.map((i) => i.id));
    // 去掉已有同 id，再追加，避免重复
    const cleaned = firstRow.filter((x) => !x || !ids.has(x.id));
    cleaned.push(...items);
    detail[0] = cleaned;
    params.detail = JSON.stringify(detail);
  } catch (e) {
    Message.error('合并公共字段失败，请重试');
    return false;
  }
  return true;
}

export default state;
