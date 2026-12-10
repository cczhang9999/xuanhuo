package com.yabo.system.repository;

import com.yabo.system.entity.RequestCountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestCountRepository extends JpaRepository<RequestCountEntity, String>, JpaSpecificationExecutor<RequestCountEntity> {

    @Query(value = "SELECT DISTINCT `request` FROM `request_count`",nativeQuery = true)
    List<String> getUri();
}
