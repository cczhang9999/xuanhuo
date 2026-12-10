package com.yabo.ipAddWhite.vo;

import lombok.Data;

@Data
public class IpApplyVo {

    private Integer projectId;
    private String projectName;
    private String filePath;
    private String gitUserName;
    private String gitUrl;
    private String gitBranch;
    private Integer gitProjectId;
    private Integer pushProjectId;
    private String pushProjectName;
    private Integer pushGroupId;
    private String pushGroupName;
}
