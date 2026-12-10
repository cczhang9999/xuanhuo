package com.yabo.system.controller;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.CommonConstants;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.ApprovalMessageEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ApprovalMessageService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.ApprovalMessageVO;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Api(value = "Approval message API", tags = "审批消息通知")
@RequestMapping("/approval/msg")
@RestController
public class ApprovalMessageController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private ApprovalMessageService approvalMessageService;

    @Autowired
    private ProcessApplyService processApplyService;

    @ApiOperation(value = "消息详情")
    @RequestMapping(value = "/detail", method = RequestMethod.GET)
    public Result<ApprovalMessageVO> getPageList(@RequestParam(required = true) String id) {

        ApprovalMessageEntity approvalMessage = approvalMessageService.findById(id);
        ApprovalMessageVO vo = new ApprovalMessageVO();
        BeanUtil.copyProperties(approvalMessage, vo);
        ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(approvalMessage.getProcInstId());
        vo.setApplyEntity(processApply);
        vo.setId(approvalMessage.getId());
        return ResultUtil.success(vo, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "消息列表")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result<Page<ApprovalMessageVO>> getPageList(ApprovalMessageEntity messageEntity, @RequestParam(required = false) Date startTime,
                                                       @RequestParam(required = false) Date endTime,
                                                       @PageableDefault(sort = {"createTime"}, size = 10, direction = Sort.Direction.DESC) Pageable pageable) {

        Optional<UserEntity> currentUser = getUser();
        Specification<ApprovalMessageEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StrUtil.isNotEmpty(messageEntity.getApprovalType())) {
                predicates.add(criteriaBuilder.equal(root.get("approvalType").as(String.class),
                        messageEntity.getApprovalType()));
            }

            if (StringUtils.isNoneBlank(messageEntity.getIgnored())) {
                predicates.add(criteriaBuilder.equal(root.get("ignored").as(String.class),
                        messageEntity.getIgnored()));
            }
            predicates.add(criteriaBuilder.equal(root.get("deleted").as(String.class),
                    CommonConstants.STATUS_NORMAL));
            if (startTime != null && endTime != null) {
                predicates.add(criteriaBuilder.between(root.get("createTime"), startTime, endTime));
            }
            if (currentUser.isPresent()) {
                logger.debug("query user [] approval message.", currentUser.get().getId());
                predicates.add(criteriaBuilder.equal(root.get("toUser").as(String.class),
                        currentUser.get().getId()));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<ApprovalMessageEntity> page = approvalMessageService.findAll(spec, pageable);
        List<ApprovalMessageEntity> msgEntities = page.getContent();
        List<ApprovalMessageVO> msgVOS = new ArrayList<>();
        for (ApprovalMessageEntity msgEntity : msgEntities) {
            ApprovalMessageVO vo = new ApprovalMessageVO();
            BeanUtil.copyProperties(msgEntity, vo);
            ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(msgEntity.getProcInstId());
            vo.setApplyEntity(processApply);
            vo.setId(msgEntity.getId());
            msgVOS.add(vo);
        }
        Page<ApprovalMessageVO> pageVO = new PageImpl<ApprovalMessageVO>(msgVOS, pageable, page.getTotalElements());
        return ResultUtil.success(pageVO, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "批量或单个已读/忽略")
    @RequestMapping(value = "/ignore", method = RequestMethod.POST)
    public Result<Boolean> ignoreMessage(@RequestBody List<String> messageIds) {
        approvalMessageService.messageIgnore(messageIds);
        return ResultUtil.success(true, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "全部已读忽略")
    @RequestMapping(value = "/ignoreAll", method = RequestMethod.POST)
    public Result<Boolean> ignoreAllMessage() {
        Optional<UserEntity> currentUser = getUser();
        if (!currentUser.isPresent()) {
            return ResultUtil.error(ResponseCodeEnum.ERROR);
        }
        Specification<ApprovalMessageEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("toUser").as(String.class),
                    currentUser.get().getId()));
            predicates.add(criteriaBuilder.equal(root.get("deleted").as(String.class),
                    CommonConstants.STATUS_NORMAL));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<ApprovalMessageEntity> unReadList = approvalMessageService.findAll(spec);

        if (unReadList != null && unReadList.size() > 0) {
            List<String> ids = unReadList.stream().map(ApprovalMessageEntity::getId)
                    .collect(Collectors.toList());
            logger.info("ingore user [{}] message [{}]", currentUser.get().getId(), ids);
            approvalMessageService.messageIgnore(ids);
        }
        return ResultUtil.success(true, ResponseCodeEnum.SUCCESS);

    }

    @ApiOperation(value = "批量或单个删除")
    @RequestMapping(value = "/remove", method = RequestMethod.POST)
    public Result<Boolean> removeMessage(@RequestBody List<String> messageIds) {
        approvalMessageService.messageRemove(messageIds);
        return ResultUtil.success(true, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "全部清除")
    @RequestMapping(value = "/removeAll", method = RequestMethod.POST)
    public Result<Boolean> removeAll() {
        Optional<UserEntity> currentUser = getUser();
        if (!currentUser.isPresent()) {
            return ResultUtil.error(ResponseCodeEnum.ERROR);
        }
        Specification<ApprovalMessageEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("toUser").as(String.class),
                    currentUser.get().getId()));
            predicates.add(criteriaBuilder.equal(root.get("deleted").as(String.class),
                    CommonConstants.STATUS_NORMAL));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<ApprovalMessageEntity> deleteList = approvalMessageService.findAll(spec);
        if (deleteList != null && deleteList.size() > 0) {
            List<String> ids = deleteList.stream().map(ApprovalMessageEntity::getId)
                    .collect(Collectors.toList());
            logger.info("delete user [{}] message [{}]", currentUser.get().getId(), ids);
            approvalMessageService.messageRemove(ids);
        }
        return ResultUtil.success(true, ResponseCodeEnum.SUCCESS);

    }

}
