package com.yabo.ipAddWhite.entity;

import com.yabo.base.entity.BaseEntity;
import lombok.Data;

@Data
public class IpProject extends BaseEntity{
    //Ip加白系统的id
    private int ipId;
    private String createdAt;
    private String updatedAt;
    private String name;
    private String gitUserName;
    private String gitPassword;
    private String gitToken;
    private String gitBranch;
    private String gitUrl;
    private int gitProjectId;
    private int pushProjectId;
    private String pushProjectName;
    private int pushGroupId;
    private String pushGroupName;
    private String creator;
    private int creatorId;
    private String remark;

}