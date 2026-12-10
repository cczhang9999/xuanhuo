-- DBA发布流程（BWDBAPublishProcess）：按「项目组」下拉（流程变量 project）匹配 Telegram
-- 配合监听器：com.yabo.process.listener.dba.DbaPublishNotifyListener
-- 前端显示 EB，值仍为 DC；BIB/AI/DV 不写入映射 → 不推送
-- im_id 对应 xops-robot-new.im：XH_B1=100 … XH_B8=107
--
-- 对照：
-- DC/EB        im_id=101  XH_B2  yw-JD&om-ebpay
-- LFW/YBF/Upay im_id=102  XH_B3  711&O&D-Suppot
-- CW           im_id=106  XH_B7  cw-om 沟通群
-- 国际支付/TX  im_id=104  XH_B5  YW-TX-事项同步群
-- YH           im_id=100  XH_B1  gd-om支持
-- 冷钱包       im_id=103  XH_B4  LQB 运维支持群
-- 体育         im_id=105  XH_B6  TK项目运维支撑群
-- 技术运维     im_id=107  XH_B8  运维内部工单通知群
-- BIB/AI/DV    不推送

INSERT INTO configuration (id, code, value, remark, create_user, create_time, update_user, update_time)
SELECT
  REPLACE(UUID(), '-', ''),
  'BWDBAPublishProcess.telegram.project.map',
  '{
  "DC": { "im_id": 101, "im_name": "XH_B2" },
  "EB": { "im_id": 101, "im_name": "XH_B2" },
  "LFW": { "im_id": 102, "im_name": "XH_B3" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "Upay": { "im_id": 102, "im_name": "XH_B3" },
  "CW": { "im_id": 106, "im_name": "XH_B7" },
  "国际支付": { "im_id": 104, "im_name": "XH_B5" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "YH": { "im_id": 100, "im_name": "XH_B1" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
  'DBA发布-按项目组匹配飞机；BIB/AI/DV不推送；EB显示对应值DC',
  'system', NOW(), 'system', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM configuration WHERE code = 'BWDBAPublishProcess.telegram.project.map'
);

UPDATE configuration
SET value = '{
  "DC": { "im_id": 101, "im_name": "XH_B2" },
  "EB": { "im_id": 101, "im_name": "XH_B2" },
  "LFW": { "im_id": 102, "im_name": "XH_B3" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "Upay": { "im_id": 102, "im_name": "XH_B3" },
  "CW": { "im_id": 106, "im_name": "XH_B7" },
  "国际支付": { "im_id": 104, "im_name": "XH_B5" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "YH": { "im_id": 100, "im_name": "XH_B1" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
    remark = 'DBA发布-按项目组匹配飞机；BIB/AI/DV不推送；EB显示对应值DC',
    update_user = 'system',
    update_time = NOW()
WHERE code = 'BWDBAPublishProcess.telegram.project.map';

-- 执行后需刷新配置缓存（重启应用或走配置管理的刷新接口）。
-- BPMN 各审批节点 create 事件挂载：com.yabo.process.listener.dba.DbaPublishNotifyListener
