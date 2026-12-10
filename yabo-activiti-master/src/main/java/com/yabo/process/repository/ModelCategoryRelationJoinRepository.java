package com.yabo.process.repository;

import com.yabo.process.entity.ModelCategoryRelationJoinEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author dennis
 */
@Repository
public interface ModelCategoryRelationJoinRepository extends JpaRepository<ModelCategoryRelationJoinEntity, String>,
        JpaSpecificationExecutor<ModelCategoryRelationJoinEntity> {

    @Query(value = "SELECT mc.*,ar.KEY_  model_key,'' as  role_name FROM model_category_relation mc " +
        "LEFT JOIN ACT_RE_MODEL ar ON mc.model_id=ar.ID_ WHERE 1=1 AND  if(:modelName !='',mc.model_name  LIKE CONCAT('%',:modelName,'%'),1=1) and if(:modelCategoryName !='',mc.model_category_name  LIKE CONCAT('%',:modelCategoryName,'%'),1=1)",nativeQuery = true,countQuery = "SELECT count(1) FROM model_category_relation mc " +
        "LEFT JOIN ACT_RE_MODEL ar ON mc.model_id=ar.ID_  WHERE 1=1 AND  if(:modelName !='',mc.model_name  LIKE CONCAT('%',:modelName,'%'),1=1) and if(:modelCategoryName !='',mc.model_category_name  LIKE CONCAT('%',:modelCategoryName,'%'),1=1)")
    Page<ModelCategoryRelationJoinEntity> getAll(Pageable pageable,String modelName,String modelCategoryName);

    @Query(value = "SELECT role.role_name FROM role_process_relation rp RIGHT JOIN role ON role.id = rp.role_id WHERE process_id = :modelKey " ,nativeQuery = true)
    List<String> getWithRole(@Param("modelKey") String modelKey);
}
