package com.yabo.process.service;

import java.util.List;

import com.yabo.base.service.BaseService;
import com.yabo.process.entity.ActExecutionDefaultValueEntity;

public interface ActExecutionDefaultValueService extends BaseService<ActExecutionDefaultValueEntity> {

	List<ActExecutionDefaultValueEntity> findByExecutionId(String executionId);

}
