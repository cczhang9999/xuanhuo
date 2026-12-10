package com.yabo.ipAddWhite.service;

import com.yabo.ipAddWhite.vo.IpApplyVo;
import com.yabo.system.entity.UserEntity;
import com.yabo.vo.Result;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PushJenkinsService {
    int pushJenkinsJob(Map<String,String> user, Map<String,Object> paramMap,int id,String processInstanceId);

    List<IpApplyVo> getJenkinsApplication(String userToken);
}
