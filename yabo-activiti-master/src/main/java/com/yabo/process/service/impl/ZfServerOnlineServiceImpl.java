package com.yabo.process.service.impl;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ZfServerOnlineService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class ZfServerOnlineServiceImpl implements ZfServerOnlineService {
    @Autowired
    private TaskService taskService;
    @Autowired
    private ActLogService actLogService;

    @Override
    public Result update(Map<String, Object> data, UserEntity userEntity) {
        String proInsId = (String) data.get("proInsId");
        Task task = taskService.createTaskQuery().processInstanceId(proInsId).singleResult();
        if (task == null){
            return ResultUtil.error(ResponseCodeEnum.FAIL,"该节点已经被审批！！");
        }
        String taskDefinitionKey = task.getTaskDefinitionKey();
        if (taskDefinitionKey == null || !taskDefinitionKey.equals("node1")){
            return ResultUtil.error(ResponseCodeEnum.FAIL,"该操作异常！！节点信息不符请排查！！");
        }

        ActLogEntity entity = actLogService.findByProcessInstanceIdAndTaskDefinitionKey(proInsId, "startEvent");
        String detail = (String) data.get("detail");
        String userName = userEntity.getName();
        entity.setDetail(detail);
        LocalDateTime now = LocalDateTime.now();
        entity.setUpdateTime(now);
        entity.setUserName(userName);
        actLogService.update(entity);
        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }


}
