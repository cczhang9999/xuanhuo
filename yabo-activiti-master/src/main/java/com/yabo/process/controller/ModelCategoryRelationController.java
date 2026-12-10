package com.yabo.process.controller;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.ModelCategoryEntity;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import com.yabo.process.entity.ModelCategoryRelationJoinEntity;
import com.yabo.process.service.ModelCategoryRelationJoinService;
import com.yabo.process.service.ModelCategoryRelationService;
import com.yabo.process.service.ModelCategoryService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.criteria.Predicate;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.Model;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

/**
 * @author dennis
 */
@RestController
@RequestMapping(value = "/modelCategoryRelation")
@Api(value = "model category relation API", tags = "模型-模型分类 关系维护接口")
public class ModelCategoryRelationController {

    @Autowired
    private ModelCategoryService modelCategoryService;

    @Autowired
    private ModelCategoryRelationService modelCategoryRelationService;
    
    @Autowired
    RepositoryService repositoryService;

    @Autowired
    private ModelCategoryRelationJoinService modelCategoryRelationJoinService;
    
    

    @ApiOperation(value = "模型-模型分类 列表")
    @GetMapping(value = "/list")
    public Result list(ModelCategoryRelationJoinEntity modelCategoryRelationJoinEntity,@PageableDefault(sort = {"model_id"}, size = 10,direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ModelCategoryRelationJoinEntity> page = modelCategoryRelationJoinService.getAll(pageable,modelCategoryRelationJoinEntity.getModelName(),modelCategoryRelationJoinEntity.getModelCategoryName());
        List<ModelCategoryRelationJoinEntity> newResult = page.stream().map(v->{
           List<String> roleNameList =  modelCategoryRelationJoinService.getWithRole(v.getModelKey());
           String roleName = String.join(",",roleNameList);
           ModelCategoryRelationJoinEntity newModelCategoryRelationJoinEntity = new ModelCategoryRelationJoinEntity();
           BeanUtils.copyProperties(v,newModelCategoryRelationJoinEntity);
           newModelCategoryRelationJoinEntity.setRoleName(roleName);
            newModelCategoryRelationJoinEntity.setModelKey(v.getModelKey());
            return newModelCategoryRelationJoinEntity;
        }).collect(Collectors.toList());


        Page<ModelCategoryRelationJoinEntity> processPage = new PageImpl<ModelCategoryRelationJoinEntity>(newResult, pageable,  page.getTotalElements());

        return ResultUtil.success(processPage, ResponseCodeEnum.SUCCESS);
    }


    
    @OperLog(operModul = "模型分类管理-修改模型所属分类信息",operType = "修改",operDesc = "修改模型所属分类信息")
    @ApiOperation(value = "修改模型所属分类")
    @PostMapping(value = "/modify")
    public Result modify(@RequestParam(name = "modelId", required = true) String modelId,
                         @RequestParam(name = "modelCategoryId", required = true) String modelCategoryId,
                         @RequestParam(name = "modelName", required = true) String modelName,
                         @RequestParam(name = "display", required = true) int display,
                         @RequestParam(name = "orderStatisticalSwitch", required = true) int orderStatisticalSwitch,
                         @RequestParam(name = "timedEndSwitch", required = true) int timedEndSwitch) {
        ModelCategoryRelationEntity modelCategoryRelationEntity = modelCategoryRelationService.getByModelId(modelId);
        if (null == modelCategoryRelationEntity) {
            return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_RELATION_MODEL_ID_ERROR);
        } else {
            // 所选分类和当前分类相同，不做任何处理
            if (modelCategoryId.equals(modelCategoryRelationEntity.getModelCategoryId())&&
                    modelName.equals(modelCategoryRelationEntity.getModelName())&&
                    display==modelCategoryRelationEntity.getDisplay()&&
                    orderStatisticalSwitch==modelCategoryRelationEntity.getOrderStatisticalSwitch()&&
                    timedEndSwitch==modelCategoryRelationEntity.getTimedEndSwitch()) {
        	    Model model = repositoryService.getModel(modelId);
                model.setName(modelName);
                repositoryService.saveModel(model);
                return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
            } else {
                ModelCategoryEntity modelCategoryEntity = modelCategoryService.getById(modelCategoryId);
                modelCategoryRelationEntity.setModelName(modelName);
                modelCategoryRelationEntity.setModelCategoryId(modelCategoryId);
                modelCategoryRelationEntity.setModelCategoryName(modelCategoryEntity.getCategoryName());
                modelCategoryRelationEntity.setDisplay(display);
                modelCategoryRelationEntity.setOrderStatisticalSwitch(orderStatisticalSwitch);
                modelCategoryRelationEntity.setTimedEndSwitch(timedEndSwitch);
                int currentMaxSerialNumber = (int) modelCategoryRelationService.getMaxModelSerialNumber(modelCategoryId);
                modelCategoryRelationEntity.setModelSerialNumber(currentMaxSerialNumber + 1);
                modelCategoryRelationService.save(modelCategoryRelationEntity);
                Model model = repositoryService.getModel(modelId);
                model.setName(modelName);
                repositoryService.saveModel(model);
                return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
            }
        }
    }
}
