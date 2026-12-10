package com.yabo.system.controller;




import com.alibaba.fastjson.JSON;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.system.entity.ReportParamConfigEntity;
import com.yabo.system.entity.SensitiveWordsEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ReportParamConfigService;
import com.yabo.util.DateFormateUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.persistence.criteria.Predicate;
import java.util.*;


@Api(value = "report param config", tags = "报表指标配置")
@RestController
@RequestMapping("/reportParamConfig")
public class ReportParamConfigController extends BaseController {


    @Autowired
    private ReportParamConfigService reportParamConfigService;

    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @ApiOperation(value = "报表指标配置列表")
    @RequestMapping(value = "/all", method = RequestMethod.GET)
    public Result getAll(){

        Specification<ReportParamConfigEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("isDel"),"0"));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<ReportParamConfigEntity> list = reportParamConfigService.findAll(spec);

        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "报表指标配置列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public Result getPageList(@PageableDefault(sort = {"id"}, size = 10, direction = Sort.Direction.ASC) Pageable pageable) throws Exception {

        Specification<ReportParamConfigEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("isDel"),"0"));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<ReportParamConfigEntity> page = reportParamConfigService.findAll(spec, pageable);

        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "新增报表指标配置")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Result add(ReportParamConfigEntity reportParamConfigEntity) throws Exception {

        if(StringUtils.isEmpty(reportParamConfigEntity.getDescription()) ||
                StringUtils.isEmpty(reportParamConfigEntity.getModule()) ||
                StringUtils.isEmpty(reportParamConfigEntity.getParam())  ||  StringUtils.isEmpty(reportParamConfigEntity.getSystem())){

            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);

        }

        logger.info("---------------reportParamConfigEntity:{}", JSON.toJSONString(reportParamConfigEntity) );
        Optional<UserEntity> user = getUser();
        logger.info("---------------user:{}", JSON.toJSONString(user) );
        reportParamConfigEntity.setCreateTime(DateFormateUtil.getTime());
        reportParamConfigEntity.setCreateBy(user.get().getName());
        reportParamConfigService.save(reportParamConfigEntity);
        logger.info("---------------reportParamConfigEntity2:{}",JSON.toJSONString(reportParamConfigEntity));
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }


    @ApiOperation(value = "修改报表指标配置")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(ReportParamConfigEntity reportParamConfigEntity) throws Exception {

        if(StringUtils.isEmpty(reportParamConfigEntity.getDescription()) ||
                StringUtils.isEmpty(reportParamConfigEntity.getModule()) ||
                StringUtils.isEmpty(reportParamConfigEntity.getParam())  ||
                StringUtils.isEmpty(reportParamConfigEntity.getId())  ||  StringUtils.isEmpty(reportParamConfigEntity.getSystem()) ){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }


        ReportParamConfigEntity entity = reportParamConfigService.findById(reportParamConfigEntity.getId());
        if(entity == null){
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        Optional<UserEntity> user = getUser();
        entity.setUpdateBy(user.get().getName());
        entity.setCreateTime(DateFormateUtil.getTime());
        entity.setModule(reportParamConfigEntity.getModule());
        entity.setParam(reportParamConfigEntity.getParam());
        entity.setDescription(reportParamConfigEntity.getDescription());
        entity.setSystem(reportParamConfigEntity.getSystem());
        entity.setUuid(reportParamConfigEntity.getUuid());
        reportParamConfigService.update(entity);

        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }

    @ApiOperation(value = "删除接口")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id){

        ReportParamConfigEntity reportParamConfigEntity = reportParamConfigService.findById(id);

        if(reportParamConfigEntity == null){
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        reportParamConfigEntity.setIsDel(1);
        reportParamConfigService.update(reportParamConfigEntity);
        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }



}
