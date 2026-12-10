package com.yabo.process.controller;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.ModelCategoryEntity;
import com.yabo.process.entity.ModelCategoryRelationEntity;
import com.yabo.process.service.ModelCategoryRelationService;
import com.yabo.process.service.ModelCategoryService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;


/**
 * @author dennis
 */
@RestController
@Api(value = "model API", tags = "模型分类接口")
@RequestMapping(value = "/modelCategory")
public class ModelCategoryController {

    @Autowired
    private ModelCategoryService modelCategoryService;

    @Autowired
    private ModelCategoryRelationService modelCategoryRelationService;
    @OperLog(operModul = "模型分类管理-新增模型分类信息",operType = "新增",operDesc = "新增模型分类信息")
    @ApiOperation(value = "添加模型分类")
    @PutMapping(value = "/add")
    public Result add(@RequestParam(required = true) String categoryName,
                      @RequestParam(required = true) String categoryKey,
                      @RequestParam(required = true) String description,
                      @RequestParam(required = true)String rangId) {

        ModelCategoryEntity modelCategoryEntity1 = modelCategoryService.getByCategoryKey(categoryKey);
        if (null != modelCategoryEntity1) {
            return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_KEY_EXISTS);
        }
        ModelCategoryEntity modelCategoryEntity2 = modelCategoryService.getByCategoryName(categoryName);
        if (null != modelCategoryEntity2) {
            return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_NAME_EXISTS);
        }

        String prefix = categoryKey.substring(0, 1);
        List<ModelCategoryEntity> modelCategoryEntities = modelCategoryService.getByKeyLike(prefix + "%");
        if (modelCategoryEntities.size() != 0) {
            return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_KEY_PREFIX_EXISTS);
        } else {
            ModelCategoryEntity modelCategoryEntity = new ModelCategoryEntity();
            modelCategoryEntity.setCategoryName(categoryName);
            modelCategoryEntity.setCategoryKey(categoryKey);
            modelCategoryEntity.setDescription(description);
            modelCategoryEntity.setRangId(Integer.valueOf(rangId));
            modelCategoryService.save(modelCategoryEntity);
            return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
        }
    }
    @OperLog(operModul = "模型分类管理-删除模型分类信息",operType = "删除",operDesc = "删除模型分类信息")
    @ApiOperation(value = "删除模型分类")
    @DeleteMapping(value = "/delete/{id}")
    public Result delete(@PathVariable(required = true) String id) {
        List<ModelCategoryRelationEntity> modelCategoryRelationEntities = modelCategoryRelationService.getByModelCategoryId(id);
        if (modelCategoryRelationEntities.size() != 0) {
            return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_EXISTS_DATA);
        } else {
            modelCategoryService.removeById(id);
            return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
        }
    }
    @OperLog(operModul = "模型分类管理-修改模型分类信息",operType = "修改",operDesc = "修改模型分类信息")
    @ApiOperation(value = "修改模型分类")
    @PostMapping(value = "/modify")
    public Result modify(ModelCategoryEntity modelCategoryEntity) {
        if (StringUtils.isNotEmpty(modelCategoryEntity.getId())) {
            if (modelCategoryService.existsById(modelCategoryEntity.getId())) {
                String prefix = modelCategoryEntity.getCategoryKey().substring(0, 1);
                List<ModelCategoryEntity> modelCategoryEntities = modelCategoryService.getByKeyLike(prefix + "%");
                // 除了更新本身以外，数据库出现与传入Key首字母相同，视为数据冲突
                switch (modelCategoryEntities.size()) {
                    case 0:
                        modelCategoryService.save(modelCategoryEntity);
                        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
                    case 1:
                        if (modelCategoryEntities.get(0).getId().equals(modelCategoryEntity.getId())) {
                            modelCategoryService.save(modelCategoryEntity);
                            return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
                        } else {
                            return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_KEY_PREFIX_EXISTS);
                        }
                    default:
                        return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_KEY_PREFIX_EXISTS);
                }
            } else {
                return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_ID_ERROR);
            }
        } else {
            return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_ID_EMPTY);
        }
    }

    @ApiOperation(value = "模型分类列表")
    @GetMapping(value = "/list")
    public Result list() {
        List<ModelCategoryEntity> modelCategoryEntities = modelCategoryService.findAll();
       // Collections.sort(modelCategoryEntities);
        return ResultUtil.success(modelCategoryEntities, ResponseCodeEnum.GET_SUCCESS);
    }
}
