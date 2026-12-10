package com.yabo.system.service;

import com.yabo.base.service.BaseService;
import com.yabo.system.entity.GitlabConfigEntity;


public interface GitlabConfigService extends BaseService<GitlabConfigEntity>{

	GitlabConfigEntity findByProjectName(String projectName);

	GitlabConfigEntity findByProjectNameAndEnvAndBranch(String projectName,String env,String branch);
}
