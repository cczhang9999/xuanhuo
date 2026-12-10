package com.yabo.system.repository;

import com.yabo.system.entity.SensitiveWordsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SensitiveWordsRepository extends JpaRepository<SensitiveWordsEntity, String>, JpaSpecificationExecutor<SensitiveWordsEntity>{
    SensitiveWordsEntity findBySensitiveWord(String sensitiveWord);
}
