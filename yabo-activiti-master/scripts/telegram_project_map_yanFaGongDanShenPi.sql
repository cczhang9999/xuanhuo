-- 运维需求工单流程：按「业务」下拉（流程变量 business）动态匹配 Telegram 机器人
-- 配合监听器：com.yabo.process.listener.workOrder.YanFaGongDanNotifyListener
-- 配置 code: yanFaGongDanShenPi.telegram.business.map
-- JSON key 与业务下拉 value 一致；im_id / im_name 需一一对应到同一个机器人
-- 「不管 / 其他」不写入映射，监听器不推送
--
-- 对照：
-- YH       im_id=100  机器人=XH_B1  群=gd-om支持
-- EB       im_id=101  机器人=XH_B2  群=yw-JD&om-ebpay
-- YBF      im_id=102  机器人=XH_B3  群=711&O&D-Suppot
-- 冷钱包   im_id=103  机器人=XH_B4  群=LQB 运维支持群
-- TX       im_id=104  机器人=XH_B5  群=YW-TX-事项同步群
-- 体育     im_id=105  机器人=XH_B6  群=TK项目运维支撑群
-- 财务     im_id=106  机器人=XH_B7  群=cw-om 沟通群
-- 技术运维 im_id=107  机器人=XH_B8  群=运维内部工单通知群
-- 不管/其他 不推送（无 108）

INSERT INTO configuration (id, code, value, remark, create_user, create_time, update_user, update_time)
SELECT
  REPLACE(UUID(), '-', ''),
  'yanFaGongDanShenPi.telegram.business.map',
  '{
  "YH": { "im_id": 100, "im_name": "XH_B1" },
  "EB": { "im_id": 101, "im_name": "XH_B2" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "财务": { "im_id": 106, "im_name": "XH_B7" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
  '运维需求工单-按业务(business)匹配飞机机器人(im_id/im_name一一对应)，其他不推送',
  'system',
  NOW(),
  'system',
  NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM configuration WHERE code = 'yanFaGongDanShenPi.telegram.business.map'
);

UPDATE configuration
SET value = '{
  "YH": { "im_id": 100, "im_name": "XH_B1" },
  "EB": { "im_id": 101, "im_name": "XH_B2" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "财务": { "im_id": 106, "im_name": "XH_B7" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
    remark = '运维需求工单-按业务(business)匹配飞机机器人(im_id/im_name一一对应)，其他不推送',
    update_user = 'system',
    update_time = NOW()
WHERE code = 'yanFaGongDanShenPi.telegram.business.map';

-- 执行后需刷新配置缓存（重启应用或走配置管理的刷新接口）。
