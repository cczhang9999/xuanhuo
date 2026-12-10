package com.yabo.process.service;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.WorkloadGroupEntity;
import com.yabo.process.entity.WorkloadUserEntity;
import com.yabo.vo.WorkloadGroupUserVo;

import java.util.List;
import java.util.Map;

public interface WorkloadGroupService extends BaseService<WorkloadGroupEntity> {

    List<WorkloadGroupUserVo> getWorkload(String groupId);

    List<String> saveWorkload(Map<String, String> data);

    List<String> updateWorkload(Map<String, String> data);

    List<String> delWorkload(String groupId);

}
