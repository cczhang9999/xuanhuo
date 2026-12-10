package com.yabo.vo;


import com.yabo.process.entity.WorkloadUserEntity;
import lombok.Data;

import java.util.List;

@Data
public class WorkloadGroupUserVo {
    private String groupId;
    private String groupName;

    private List<WorkloadUserEntity> workloadUserEntityList;

}
