package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.GitlabConfigEntity;
import com.yabo.system.entity.SensitiveWordsEntity;
import com.yabo.system.repository.GitlabConfigRepository;
import com.yabo.system.repository.SensitiveWordsRepository;
import com.yabo.system.service.GitlabConfigService;
import com.yabo.system.service.SensitiveWordsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GitlabConfigServiceImpl extends BaseServiceImpl<GitlabConfigEntity> implements GitlabConfigService {
    @Autowired
    private GitlabConfigRepository gitlabConfigRepository;

    @Override
    public GitlabConfigEntity findByProjectName(String projectName) {
        return gitlabConfigRepository.findByProjectName(projectName);
    }

    @Override
    public GitlabConfigEntity findByProjectNameAndEnvAndBranch(String projectName, String env, String branch) {
        return gitlabConfigRepository.findByProjectNameAndEnvAndBranch(projectName, env, branch);
    }
}

