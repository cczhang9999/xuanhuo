package com.yabo.system.repository;

import com.yabo.system.entity.EncryptRecordsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;



@Repository
public interface EncryptRecordsRepository extends JpaRepository<EncryptRecordsEntity, String>, JpaSpecificationExecutor<EncryptRecordsEntity>{

}
