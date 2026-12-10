-- 运维需求工单「业务」下拉基础信息（扁平结构，parent_id 为空，与 $getConfCode 兼容）
-- 前端：/baseInfo/code?code=yanFaGongDanShenPiBusiness
-- 表单：ywgdForm.vue → businessOptions
-- Telegram 映射 key 需与 base_name 一致；选「其他」不推送

INSERT INTO base_info (id, parent_id, base_name, code, value, remark, seq, create_user, create_time, update_user, update_time)
SELECT REPLACE(UUID(), '-', ''), NULL, v.base_name, 'yanFaGongDanShenPiBusiness', v.base_name,
       CONCAT('运维需求工单业务选项-', v.base_name), v.seq, 'system', NOW(), 'system', NOW()
FROM (
  SELECT 'YH' AS base_name, 1 AS seq UNION ALL
  SELECT 'EB', 2 UNION ALL
  SELECT 'YBF', 3 UNION ALL
  SELECT '冷钱包', 4 UNION ALL
  SELECT 'TX', 5 UNION ALL
  SELECT '体育', 6 UNION ALL
  SELECT '财务', 7 UNION ALL
  SELECT '技术运维', 8 UNION ALL
  SELECT '其他', 9
) v
WHERE NOT EXISTS (
  SELECT 1 FROM base_info b
  WHERE b.code = 'yanFaGongDanShenPiBusiness'
    AND b.base_name = v.base_name
);
