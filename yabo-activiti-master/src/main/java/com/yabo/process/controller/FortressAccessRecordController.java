package com.yabo.process.controller;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.FortressAccessRecordEntity;
import com.yabo.process.service.FortressAccessService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author dennis
 */
@RestController
@Api(value = "FortressAccessRecord API", tags = "堡垒机权限申请记录")
@RequestMapping(value = "/fortressAccessRecord")
public class FortressAccessRecordController {
    @Autowired
    private FortressAccessService fortressAccessService;

    @ApiOperation(value = "堡垒机权限申请记录 列表 & 搜索")
    @GetMapping(value = "/list")
    public Result query(FortressAccessRecordEntity fortressAccessRecordEntity,
                        @RequestParam(required = false) LocalDateTime startTime,
                        @RequestParam(required = false) LocalDateTime endTime,
                        @PageableDefault(sort = {"applyTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        Specification<FortressAccessRecordEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.isNoneBlank(fortressAccessRecordEntity.getProcessTitle()))
                predicates.add(criteriaBuilder.like(root.get("processTitle").as(String.class), "%" + fortressAccessRecordEntity.getProcessTitle() + "%"));
            if (StringUtils.isNoneBlank(fortressAccessRecordEntity.getEmail()))
                predicates.add(criteriaBuilder.like(root.get("email").as(String.class), "%" + fortressAccessRecordEntity.getEmail() + "%"));
            if (StringUtils.isNoneBlank(fortressAccessRecordEntity.getApplyUserName()))
                predicates.add(criteriaBuilder.like(root.get("applyUserName").as(String.class), "%" + fortressAccessRecordEntity.getApplyUserName() + "%"));
            if (StringUtils.isNoneBlank(fortressAccessRecordEntity.getOperateUser()))
                predicates.add(criteriaBuilder.like(root.get("operateUser").as(String.class), "%" + fortressAccessRecordEntity.getOperateUser() + "%"));

            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<FortressAccessRecordEntity> page = fortressAccessService.findAll(spec, pageable);
        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }
}
