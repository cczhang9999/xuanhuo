package com.yabo.process.listener.domain.configurate;


import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author leiz
 */
@Data
@NoArgsConstructor
public class DomainConfigurateTask {
    @JSONField(name = "task_id")
    private String taskId;
}