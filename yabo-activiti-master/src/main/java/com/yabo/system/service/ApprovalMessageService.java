package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.ApprovalMessageEntity;

import java.util.List;

public interface ApprovalMessageService extends BaseService<ApprovalMessageEntity> {


    int messageIgnore(List<String> ids);


    int messageRemove(List<String> ids);
}
