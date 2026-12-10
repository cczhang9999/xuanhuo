package com.yabo.process.repository;

import com.yabo.process.entity.WorkloadGroupEntity;
import com.yabo.process.entity.WorkloadUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkloadUserRepository extends JpaRepository<WorkloadUserEntity, String>, JpaSpecificationExecutor<WorkloadUserEntity> {
    List<WorkloadUserEntity> findByGroupId(String groupId);

    void removeByUserIdAndGroupId(String userId, String groupId);

    void removeById(String id);

    WorkloadUserEntity findByUserId(String userId);

    @Query(value = "SELECT user_id FROM `workload_user` WHERE group_id = :groupId",nativeQuery = true)
    List<String> findUserIdByGroupId(String groupId);
}
