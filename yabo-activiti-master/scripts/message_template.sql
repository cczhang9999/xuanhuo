-- 消息模板表
CREATE TABLE IF NOT EXISTS `message_template` (
  `id` varchar(64) NOT NULL COMMENT '主键',
  `name` varchar(128) NOT NULL COMMENT '模板名称',
  `message_source` varchar(64) NOT NULL COMMENT '消息来源',
  `model_key` text DEFAULT NULL COMMENT '关联流程key，空表示通用模板',
  `model_name` text DEFAULT NULL COMMENT '关联流程名称',
  `content` text NOT NULL COMMENT '模板内容，支持{{参数名}}占位符',
  `is_enable` varchar(2) DEFAULT '0' COMMENT '是否启用：0启用 1禁用',
  `is_del` varchar(2) DEFAULT '0' COMMENT '是否删除：0正常 1删除',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_msg_tpl_source` (`message_source`),
  KEY `idx_msg_tpl_del` (`is_del`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息模板';

-- 兼容历史：如果之前曾给 model_key 建过索引，改为 TEXT 前先删索引（避免 1170/1089）
SET @idx_exists = (
  SELECT COUNT(1)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'message_template'
    AND index_name = 'idx_msg_tpl_model'
);
SET @sql = IF(@idx_exists > 0,
  'ALTER TABLE message_template DROP INDEX idx_msg_tpl_model',
  'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 多流程多选后 model_key/model_name 会变长，统一改成 TEXT，避免截断
ALTER TABLE message_template MODIFY COLUMN content TEXT NOT NULL COMMENT '模板内容，支持{{参数名}}占位符';
ALTER TABLE message_template MODIFY COLUMN model_key TEXT DEFAULT NULL COMMENT '关联流程key，多个英文逗号分隔';
ALTER TABLE message_template MODIFY COLUMN model_name TEXT DEFAULT NULL COMMENT '关联流程名称，多个英文逗号分隔';

-- 通用飞机告警模板（model_key 为空）：监听器按「审批系统」+ 流程key 查找，找不到则用此通用模板
-- {{content}} = 监听器按原逻辑拼好的完整正文（兼容迁移）
-- 也可改成自定义格式，例如：
-- 流程编号：{{processInstanceId}}
-- 流程标题：{{processTitle}}
-- 流程类型：{{processName}}
-- 申请人：{{starterName}}
-- 当前节点：{{taskName}}
-- 审批组：{{groupNames}}
-- 受理人：{{assigneeName}}
-- 候选人：{{candidates}}
-- 上一审批人：{{lastApprover}}
-- {{formInfo}}
INSERT INTO `message_template`
(`id`, `name`, `message_source`, `model_key`, `model_name`, `content`, `is_enable`, `is_del`, `create_time`, `update_time`)
SELECT REPLACE(UUID(),'-',''), '飞机告警-通用模板', '审批系统', NULL, NULL,
'{{content}}', '0', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM message_template
  WHERE message_source = '审批系统' AND (model_key IS NULL OR model_key = '') AND is_del = '0'
);

-- 菜单：在「系统管理」下新增「消息模板」
-- 请将 @parent_id 替换为实际「系统管理」菜单 id（permission 表中 name='系统管理' 的记录）
-- 示例：
-- SET @parent_id = (SELECT id FROM permission WHERE name = '系统管理' LIMIT 1);
-- INSERT INTO permission (id, parent_id, name, url, seq, icon)
-- VALUES (REPLACE(UUID(),'-',''), @parent_id, '消息模板', '/admin/messageTemplate', 99, '配置管理');
--
-- 前端菜单 id（SSO page 权限）：process_system_messageTemplate
-- 需在 SSO 权限中心为对应角色开通该页面权限后，侧边栏才会显示。
--
-- 按流程定制示例（把 model_key 换成实际流程 KEY）：
-- INSERT INTO message_template (id, name, message_source, model_key, model_name, content, is_enable, is_del, create_time, update_time)
-- VALUES (REPLACE(UUID(),'-',''), 'IDC通知模板', '审批系统', 'zfServerOnlineProcess', '服务器上线',
-- '流程编号：{{processInstanceId}}\n流程标题：{{processTitle}}\n申请人：{{starterName}}\n当前节点：{{taskName}}\n{{formInfo}}',
-- '0', '0', NOW(), NOW());

-- 大数据运维权限申请：关联流程后使用模板，未关联则使用监听器默认格式
-- INSERT INTO message_template (id, name, message_source, model_key, model_name, content, is_enable, is_del, create_time, update_time)
-- SELECT REPLACE(UUID(),'-',''), '大数据运维权限-飞机告警', '审批系统', 'bigDataByteBaseProcess', '大数据运维权限申请流程',
-- '流程申请人：{{starterName}}\n流程名称：{{processName}}\n流程编号：{{processInstanceId}}\n当前任务节点：{{taskName}}\n当前任务审批组：{{groupNames}}\n-----------------------------------------------------------------\n--------------------------表单信息--------------------------\n{{formInfo}}\n-----------------------------------------------------------------',
-- '0', '0', NOW(), NOW()
-- FROM DUAL
-- WHERE NOT EXISTS (
--   SELECT 1 FROM message_template WHERE model_key LIKE '%bigDataByteBaseProcess%' AND is_del = '0'
-- );
