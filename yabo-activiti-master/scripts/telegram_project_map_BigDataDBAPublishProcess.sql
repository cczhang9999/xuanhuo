-- 大数据运维发布 / 权限申请：按「项目」匹配 Telegram（两套配置内容相同）
-- AI、DV 不写入映射 → 监听器不推送
-- im_id 对应 xops-robot-new.im：XH_B1=100 … XH_B8=107

-- ========== 大数据运维发布 BigDataDBAPublishProcess ==========
INSERT INTO configuration (id, code, value, remark, create_user, create_time, update_user, update_time)
SELECT
  REPLACE(UUID(), '-', ''),
  'BigDataDBAPublishProcess.telegram.project.map',
  '{
  "DC-风控": { "im_id": 101, "im_name": "XH_B2" },
  "DC-易换": { "im_id": 100, "im_name": "XH_B1" },
  "DC-大数据": { "im_id": 101, "im_name": "XH_B2" },
  "CW": { "im_id": 106, "im_name": "XH_B7" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
  '大数据运维发布-按项目匹配飞机；AI/DV不推送',
  'system', NOW(), 'system', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM configuration WHERE code = 'BigDataDBAPublishProcess.telegram.project.map'
);

UPDATE configuration
SET value = '{
  "DC-风控": { "im_id": 101, "im_name": "XH_B2" },
  "DC-易换": { "im_id": 100, "im_name": "XH_B1" },
  "DC-大数据": { "im_id": 101, "im_name": "XH_B2" },
  "CW": { "im_id": 106, "im_name": "XH_B7" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
    remark = '大数据运维发布-按项目匹配飞机；AI/DV不推送',
    update_user = 'system',
    update_time = NOW()
WHERE code = 'BigDataDBAPublishProcess.telegram.project.map';

-- ========== 大数据运维权限 bigDataByteBaseProcess ==========
INSERT INTO configuration (id, code, value, remark, create_user, create_time, update_user, update_time)
SELECT
  REPLACE(UUID(), '-', ''),
  'bigDataByteBaseProcess.telegram.project.map',
  '{
  "DC-风控": { "im_id": 101, "im_name": "XH_B2" },
  "DC-易换": { "im_id": 100, "im_name": "XH_B1" },
  "DC-大数据": { "im_id": 101, "im_name": "XH_B2" },
  "CW": { "im_id": 106, "im_name": "XH_B7" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
  '大数据运维权限申请-按项目匹配飞机；AI/DV不推送',
  'system', NOW(), 'system', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM configuration WHERE code = 'bigDataByteBaseProcess.telegram.project.map'
);

UPDATE configuration
SET value = '{
  "DC-风控": { "im_id": 101, "im_name": "XH_B2" },
  "DC-易换": { "im_id": 100, "im_name": "XH_B1" },
  "DC-大数据": { "im_id": 101, "im_name": "XH_B2" },
  "CW": { "im_id": 106, "im_name": "XH_B7" },
  "TX": { "im_id": 104, "im_name": "XH_B5" },
  "YBF": { "im_id": 102, "im_name": "XH_B3" },
  "冷钱包": { "im_id": 103, "im_name": "XH_B4" },
  "体育": { "im_id": 105, "im_name": "XH_B6" },
  "技术运维": { "im_id": 107, "im_name": "XH_B8" }
}',
    remark = '大数据运维权限申请-按项目匹配飞机；AI/DV不推送',
    update_user = 'system',
    update_time = NOW()
WHERE code = 'bigDataByteBaseProcess.telegram.project.map';
