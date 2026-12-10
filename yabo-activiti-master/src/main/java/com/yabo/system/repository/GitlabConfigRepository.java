package com.yabo.system.repository;

import com.yabo.system.entity.GitlabConfigEntity;
import com.yabo.system.entity.SensitiveWordsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GitlabConfigRepository extends JpaRepository<GitlabConfigEntity, String>, JpaSpecificationExecutor<GitlabConfigEntity>{

    GitlabConfigEntity findByProjectName(String projectName);

    GitlabConfigEntity findByProjectNameAndEnvAndBranch(String projectName,String env,String branch);
}
