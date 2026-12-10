-- 审批流程 3 字段补充：紧急度 / 期望时间(复用 expect_date) / 节点预期完成时间

ALTER TABLE process_apply
    ADD COLUMN urgency VARCHAR(16) NULL COMMENT '紧急度：高/中/低' AFTER expect_date;

CREATE TABLE IF NOT EXISTS process_node_expect_time (
    id                    VARCHAR(64)  NOT NULL PRIMARY KEY,
    process_instance_id   VARCHAR(64)  NOT NULL COMMENT '流程实例ID',
    task_id               VARCHAR(64)  NOT NULL COMMENT '任务ID',
    task_definition_key   VARCHAR(128) NULL COMMENT '节点定义Key',
    task_name             VARCHAR(255) NULL COMMENT '节点名称',
    user_id               VARCHAR(64)  NOT NULL COMMENT '填写人ID',
    user_name             VARCHAR(128) NULL COMMENT '填写人账号/姓名',
    expect_complete_time  DATETIME     NOT NULL COMMENT '预期完成时间',
    create_time           DATETIME     NULL COMMENT '创建时间',
    update_time           DATETIME     NULL COMMENT '更新时间',
    UNIQUE KEY uk_proc_task_user (process_instance_id, task_id, user_id),
    KEY idx_proc_inst (process_instance_id)
) COMMENT='流程节点预期完成时间（接单人按段填写）';
