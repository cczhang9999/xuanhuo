/**
 * 预期完成时间 / 发起页三字段：仅图片白名单流程
 * processNames 对应审批页 scope.type（流程定义中文名）
 * modelKeys 对应 processApply.type
 * formComponents 对应 drawer which_to_show（发起页组件名）
 * taskNames 对应 scope.name；为空表示该流程下任意当前节点可填
 */
export const EXPECT_COMPLETE_TIME_RULES = [
  {
    processNames: ['sso生产域名临时权限流程'],
    modelKeys: ['appPermissionProcess'],
    formComponents: ['appPermissionForm'],
    taskNames: ['外部应用申请执行'],
    // 发起页 / 非接单审批节点：不展示置灰的「预期完成时间」
    hideDisabledComplete: true,
  },
  {
    processNames: ['大数据运维权限申请流程'],
    modelKeys: [],
    formComponents: ['bigDataBytebaseForm'],
    taskNames: ['DBA审批'],
  },
  {
    processNames: ['IDC网络对接需求流程'],
    modelKeys: ['serviceWhiteningProcess'],
    formComponents: ['fwqjbForm'],
    taskNames: ['网络审批'],
  },
  {
    // 通过才需要填：字段本身非必填，驳回可不填
    processNames: ['ZF-服务器下线流程'],
    modelKeys: ['zfserviceOfflineProcess'],
    // 实际发起 formKey 为 zfServiceOfflineForm；zfserverOfflineForm 为另一套下线表
    formComponents: ['zfServiceOfflineForm', 'zfserverOfflineForm'],
    taskNames: ['安全组审批'],
  },
  {
    processNames: ['ZF-服务器上线流程'],
    modelKeys: ['zfServerOnlineProcess'],
    // 实际发起 formKey 为 groupServerOnlineForm；zfServiceUpForm 为另一套上线表
    formComponents: ['groupServerOnlineForm', 'zfServiceUpForm'],
    taskNames: ['值班确认'],
  },
  {
    processNames: ['运维需求工单流程'],
    modelKeys: ['yanFaGongDanShenPi'],
    formComponents: ['ywgdForm'],
    taskNames: ['运维确定预计完成时间'],
    hideDisabledComplete: true,
    // 审批页任意节点都不展示「预期完成时间」（含接单节点）
    hideApproveExpectComplete: true,
  },
  {
    processNames: ['大数据运维发布流程'],
    modelKeys: ['BigDataDBAPublishProcess'],
    formComponents: ['bigDataPublishForm'],
    taskNames: ['DBA操作', '大数据DBA操作'],
  },
  {
    processNames: ['DBA发布流程', 'BW DBA发布流程', 'BWDBA发布流程'],
    modelKeys: ['BWDBAPublishProcess'],
    formComponents: ['bwdbaForm'],
    taskNames: ['支付DBA审批'],
  },
  {
    processNames: [
      'JS-公共服务域名访问加白工单',
      'JS-公共服务SSO/Gitlab/Mail/Onlyoffice域名访问加白工单',
    ],
    modelKeys: ['JsPublicWhiteProcess'],
    formComponents: ['JsPublicWhiteFrom'],
    taskNames: ['技术组审批'],
  },
  {
    processNames: ['机房DNS域名加白与解析申请流程'],
    modelKeys: [],
    formComponents: ['dnsAddWhiteForm'],
    taskNames: ['技术组审批'],
  },
  {
    processNames: ['域名下线流程'],
    modelKeys: ['domainOfflineProcess'],
    formComponents: ['dxxForm'],
    taskNames: ['域名组审批'],
  },
  {
    processNames: ['ZF应用发布流程'],
    modelKeys: ['payReleaseProcess'],
    formComponents: ['zfyyForm'],
    taskNames: [],
  },
  {
    processNames: ['财务发布流程'],
    modelKeys: ['cwReleaseProcess'],
    formComponents: ['cwyyForm'],
    taskNames: [],
  },
];

function norm(s) {
  return String(s || '').replace(/\s+/g, '').trim();
}

function matchProcess(rule, processName, modelKey, formComponent) {
  const name = norm(processName);
  const key = norm(modelKey);
  const form = norm(formComponent);
  if (name && rule.processNames.some((n) => norm(n) === name)) {
    return true;
  }
  if (key && rule.modelKeys && rule.modelKeys.some((k) => norm(k) === key)) {
    return true;
  }
  if (
      form &&
      rule.formComponents &&
      rule.formComponents.some((f) => norm(f) === form)
  ) {
    return true;
  }
  return false;
}

function matchTask(rule, taskName) {
  if (!rule.taskNames || rule.taskNames.length === 0) {
    return true;
  }
  const t = norm(taskName);
  return rule.taskNames.some((n) => norm(n) === t);
}

/** 当前任务是否允许编辑/提交预期完成时间 */
export function canEditExpectCompleteTime(processName, modelKey, taskName) {
  for (let i = 0; i < EXPECT_COMPLETE_TIME_RULES.length; i++) {
    const rule = EXPECT_COMPLETE_TIME_RULES[i];
    if (matchProcess(rule, processName, modelKey) && matchTask(rule, taskName)) {
      return true;
    }
  }
  return false;
}

/** 流程是否在白名单（审批页展示置灰框等） */
export function isExpectCompleteTimeProcess(processName, modelKey, formComponent) {
  for (let i = 0; i < EXPECT_COMPLETE_TIME_RULES.length; i++) {
    if (
        matchProcess(
            EXPECT_COMPLETE_TIME_RULES[i],
            processName,
            modelKey,
            formComponent
        )
    ) {
      return true;
    }
  }
  return false;
}

/** 发起页是否启用紧急度/期望时间 */
export function isCommonStartFieldsEnabled({
                                             processName,
                                             modelKey,
                                             formComponent,
                                           } = {}) {
  // 运维需求工单：发起页原型只保留“期望完成时间”，不显示公用“期望时间(expectDate)”那一行
  // 这里同时兼容 processName / modelKey / formComponent，避免参数传参不一致导致匹配失败。
  if (
    norm(processName) === norm("运维需求工单流程") ||
    norm(modelKey) === norm("yanFaGongDanShenPi") ||
    norm(formComponent) === norm("ywgdForm")
  ) {
    return false;
  }
  return isExpectCompleteTimeProcess(processName, modelKey, formComponent);
}

/**
 * 发起页 / 审批页：隐藏「置灰不可编辑」的预期完成时间
 * （仅接单节点可编辑时才展示该字段）
 */
export function shouldHideDisabledComplete({
                                             processName,
                                             modelKey,
                                             formComponent,
                                           } = {}) {
  for (let i = 0; i < EXPECT_COMPLETE_TIME_RULES.length; i++) {
    const rule = EXPECT_COMPLETE_TIME_RULES[i];
    if (matchProcess(rule, processName, modelKey, formComponent)) {
      return !!rule.hideDisabledComplete;
    }
  }
  return false;
}

/** 审批页是否完全隐藏「预期完成时间」区块（含接单可编辑节点） */
export function shouldHideApproveExpectComplete({
                                                  processName,
                                                  modelKey,
                                                  formComponent,
                                                } = {}) {
  for (let i = 0; i < EXPECT_COMPLETE_TIME_RULES.length; i++) {
    const rule = EXPECT_COMPLETE_TIME_RULES[i];
    if (matchProcess(rule, processName, modelKey, formComponent)) {
      return !!rule.hideApproveExpectComplete;
    }
  }
  return false;
}

export default EXPECT_COMPLETE_TIME_RULES;
