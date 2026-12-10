package com.yabo.process.repository;

import com.yabo.process.entity.PublishHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Repository
public interface PublishHistoryRepository extends JpaRepository<PublishHistoryEntity, String>, JpaSpecificationExecutor<PublishHistoryEntity> {

    @Query(value = "select any_value(p.id) id,any_value(p.project_name) project_name,any_value(p.start_time) start_time,any_value(p.dimension) dimension, sum(p.total) as total, sum(p.prd_total) as prd_total, " +
            "sum(p.uat_total) as uat_total, sum(p.deploy_total) as deploy_total, sum(p.rollback_total) as rollback_total " +
            "from publish_history_result p where p.start_time BETWEEN :beginDate and :endDate",nativeQuery = true)
    PublishHistoryEntity countTotalByDate(Date beginDate, Date endDate);

    @Query(value = "select any_value(pn.name) id,any_value(pn.name) as project_name,any_value(p.start_time) start_time,any_value('D') as dimension, sum(p.total) as total, sum(p.prd_total) as prd_total," +
            " sum(p.uat_total) as uat_total, sum(p.deploy_total) as deploy_total, sum(p.rollback_total) as rollback_total " +
            "from project pn left join publish_history_result p on pn.name = p.project_name and p.start_time BETWEEN :beginDate and :endDate group by pn.name" +
            " having if(:project !='', pn.name = :project,1=1)",nativeQuery = true)
    List<PublishHistoryEntity> countTotalGroupByProject(Date beginDate, Date endDate, String project);

    @Query(value = "select p.name from project p order by p.sort ",nativeQuery = true)
    List<String> getAllProject();

    @Query(value = "select p.params as type, count(1) as total from publish_history p where p.start_time BETWEEN :beginDate and :endDate and p.env = :env group by p.params",nativeQuery = true)
    List<Map<String, Object>> countPublishHistoryByEnv(Date beginDate, Date endDate, String env);
}
