-- 大数据运维发布流程「项目」下拉：补齐推送映射用到的选项（含新增 YBF/冷钱包/体育/技术运维）
-- 前端 /baseInfo/code?code=BigDataDBAPublishProcess，取第一棵树的 children.baseName

INSERT INTO base_info (id, parent_id, base_name, code, value, remark, seq, create_user, create_time, update_user, update_time)
SELECT REPLACE(UUID(), '-', ''), p.id, v.base_name, 'BigDataDBAPublishProcess', v.base_name,
       CONCAT('大数据运维发布-项目-', v.base_name), v.seq, 'system', NOW(), 'system', NOW()
FROM (
  SELECT 'DC-风控' AS base_name, 1 AS seq UNION ALL
  SELECT 'DC-易换', 2 UNION ALL
  SELECT 'DC-大数据', 3 UNION ALL
  SELECT 'CW', 4 UNION ALL
  SELECT 'TX', 5 UNION ALL
  SELECT 'AI', 6 UNION ALL
  SELECT 'DV', 7 UNION ALL
  SELECT 'YBF', 8 UNION ALL
  SELECT '冷钱包', 9 UNION ALL
  SELECT '体育', 10 UNION ALL
  SELECT '技术运维', 11
) v
JOIN (
  SELECT id FROM base_info
  WHERE code = 'BigDataDBAPublishProcess'
    AND (parent_id IS NULL OR parent_id = '0' OR parent_id = '')
  ORDER BY seq ASC, create_time ASC
  LIMIT 1
) p
WHERE NOT EXISTS (
  SELECT 1 FROM base_info c
  WHERE c.code = 'BigDataDBAPublishProcess'
    AND c.base_name = v.base_name
);
