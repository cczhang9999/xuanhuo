package com.yabo.ipAddWhite.service;


import com.yabo.base.service.BaseService;
import com.yabo.ipAddWhite.entity.IpAddWhiteLog;
import com.yabo.ipAddWhite.entity.IpJob;
import com.yabo.system.entity.UserEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;


public interface IpAddWhiteService extends BaseService<IpAddWhiteLog> {

    int addJob(IpJob ipJob, Map<String,String> user,String processInstanceId);

    Map findByProcessInstanceId(String proInsId);

    Boolean putStatus(int id, int data,String status,String jobName,String projectName,String environment);

    IpAddWhiteLog findByProcessInstanceIdAndType(String processInstanceId, String push);

    String getGitLabFile(String address,String projectId,String token);

    Boolean checkIps(String file, String ip);

    List getProjectMapping(String token);
}
