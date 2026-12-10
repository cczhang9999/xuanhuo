package com.yabo.process.service;

import com.yabo.system.entity.UserEntity;
import com.yabo.vo.Result;

import java.util.Map;

public interface ZfServerOnlineService {


    Result update(Map<String, Object> data, UserEntity userEntity);
}
