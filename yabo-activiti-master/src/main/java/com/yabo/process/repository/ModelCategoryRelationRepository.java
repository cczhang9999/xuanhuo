package com.yabo.process.repository;

import com.yabo.process.entity.ModelCategoryRelationEntity;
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
public interface ModelCategoryRelationRepository extends JpaRepository<ModelCategoryRelationEntity, String>,
        JpaSpecificationExecutor<ModelCategoryRelationEntity> {

    void deleteByModelId(String modelId);

    List<ModelCategoryRelationEntity> findByModelCategoryId(String modelCategoryId);

    ModelCategoryRelationEntity findByModelId(String modelId);

    @Query(value = "select max(model_serial_number) from model_category_relation where model_category_id=:modelCategoryId",nativeQuery = true)
    Object findMaxModelSerialNumberByModelCategoryId(@Param("modelCategoryId") String modelCategoryId);
    
    List<ModelCategoryRelationEntity> findByDisplay(int display);

    @Query(value = "SELECT mc.timed_end_switch FROM model_category_relation mc " +
            "LEFT JOIN ACT_RE_MODEL ar ON mc.model_id=ar.ID_ WHERE ar.KEY_=:processType",nativeQuery = true)
    Boolean findByTimedEndSwitch(@Param("processType") String processType);
}
