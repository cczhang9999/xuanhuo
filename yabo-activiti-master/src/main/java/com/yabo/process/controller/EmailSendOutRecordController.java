package com.yabo.process.controller;

import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.EmailSendOutRecordEntity;
import com.yabo.process.service.EmailSendOutRecordService;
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
@Api(value = "emailSendOutRecord API", tags = "邮件外发流程申请记录")
@RequestMapping(value = "/emailSendOutRecord")
public class EmailSendOutRecordController {
    @Autowired
    EmailSendOutRecordService emailSendOutRecordService;

    @ApiOperation(value = "邮件外发申请记录 列表 & 搜索")
    @GetMapping(value = "/list")
    public Result query(EmailSendOutRecordEntity emailSendOutRecordEntity,
                        @RequestParam(required = false) LocalDateTime startTime,
                        @RequestParam(required = false) LocalDateTime endTime,
                        @PageableDefault(sort = {"applyTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
        Specification<EmailSendOutRecordEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNoneBlank(emailSendOutRecordEntity.getProcessTitle()))
                predicates.add(criteriaBuilder.like(root.get("processTitle").as(String.class), "%" + emailSendOutRecordEntity.getProcessTitle() + "%"));
            if (StringUtils.isNoneBlank(emailSendOutRecordEntity.getEmail()))
                predicates.add(criteriaBuilder.like(root.get("email").as(String.class), "%" + emailSendOutRecordEntity.getEmail() + "%"));
            if (StringUtils.isNoneBlank(emailSendOutRecordEntity.getSendTo()))
                predicates.add(criteriaBuilder.like(root.get("sendTo").as(String.class), "%" + emailSendOutRecordEntity.getSendTo() + "%"));
            if (StringUtils.isNoneBlank(emailSendOutRecordEntity.getReason()))
                predicates.add(criteriaBuilder.like(root.get("reason").as(String.class), "%" + emailSendOutRecordEntity.getReason() + "%"));
            if (StringUtils.isNoneBlank(emailSendOutRecordEntity.getApplyUserName()))
                predicates.add(criteriaBuilder.like(root.get("applyUserName").as(String.class), "%" + emailSendOutRecordEntity.getApplyUserName() + "%"));
            if (StringUtils.isNoneBlank(emailSendOutRecordEntity.getOperateUser()))
                predicates.add(criteriaBuilder.like(root.get("operateUser").as(String.class), "%" + emailSendOutRecordEntity.getOperateUser() + "%"));
            if (StringUtils.isNoneBlank(emailSendOutRecordEntity.getProcessInstanceId()))
                predicates.add(criteriaBuilder.like(root.get("processInstanceId").as(String.class), "%" + emailSendOutRecordEntity.getProcessInstanceId() + "%"));
            if (startTime != null && endTime != null)
                predicates.add(criteriaBuilder.between(root.get("applyTime"), startTime, endTime));

            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<EmailSendOutRecordEntity> page = emailSendOutRecordService.findAll(spec, pageable);
        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }
}
