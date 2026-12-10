package com.yabo.util;

import cn.hutool.core.bean.BeanUtil;
import com.yabo.constant.CommonConstants;
import com.yabo.system.entity.ApprovalMessageEntity;
import com.yabo.system.service.ApprovalMessageService;
import com.yabo.system.service.impl.WebsocketMessageSenderService;
import com.yabo.vo.ApprovalMessageVO;
import com.yabo.vo.WsMessageVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.persistence.criteria.Predicate;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ApprovalMessagePushUtil {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    WebsocketMessageSenderService messageSenderService;
    @Autowired
    private ApprovalMessageService approvalMessageService;

    /**
     * @param toUser
     * @param sendBy
     * @param processDefinitionId
     * @param processDefinitionName
     * @param processInstanceId
     * @param taskId
     * @param taskName
     */
    @Async("oaActivityThreadPoolTaskExecutor")
    public void pushHandleMessage(String toUser, String sendBy, String processDefinitionId,
                                  String processDefinitionName, String processInstanceId, String taskId,
                                  String taskName, String executionId) {
        ApprovalMessageEntity approvalMessageEntityHandle = new ApprovalMessageEntity();
        approvalMessageEntityHandle.setApprovalType("1");
        //此处需获取审批结果
        // approvalMessageEntity.setApprovalResult(approvalResult.getCode());
        approvalMessageEntityHandle.setTaskId(taskId);
        approvalMessageEntityHandle.setCreateUser(sendBy);
        approvalMessageEntityHandle.setToUser(toUser);
        approvalMessageEntityHandle.setProcDefId(processDefinitionId);
        approvalMessageEntityHandle.setProcInstId(processInstanceId);
        approvalMessageEntityHandle.setTaskName(taskName);
        approvalMessageEntityHandle.setCreateTime(LocalDateTime.now());
        approvalMessageEntityHandle.setUpdateTime(LocalDateTime.now());
        approvalMessageEntityHandle.setUpdateUser(sendBy);
        approvalMessageEntityHandle.setProcDefName(processDefinitionName);
        approvalMessageEntityHandle.setExecutionId(executionId);
        approvalMessageService.save(approvalMessageEntityHandle);
        ApprovalMessageVO vo = new ApprovalMessageVO();
        BeanUtil.copyProperties(approvalMessageEntityHandle, vo);
        WsMessageVO<ApprovalMessageVO> wsVO = new WsMessageVO<>();
        wsVO.setData(vo);
        wsVO.setTimestamp(Date.from(Instant.now()));
        wsVO.setBizType(CommonConstants.WS_APPROVAL_MSG_TYPE);
        wsVO.setBizKey(processInstanceId);
        //推送经办人
        wsVO.setToUser(toUser);
        messageSenderService.sendToUser(toUser, wsVO);
    }

    /**
     * @param toUser
     * @param sendBy
     * @param processDefinitionId
     * @param processDefinitionName
     * @param processInstanceId
     * @param taskId
     * @param taskName
     */
    @Async("oaActivityThreadPoolTaskExecutor")
    public void pushSponsorMessage(String toUser, String sendBy, String processDefinitionId,
                                   String processDefinitionName, String processInstanceId, String taskId,
                                   String taskName, String executionId) {
        ApprovalMessageEntity approvalMessageEntitySponsor = new ApprovalMessageEntity();
        approvalMessageEntitySponsor.setApprovalType("2");
        //此处需获取审批结果
        // approvalMessageEntity.setApprovalResult(approvalResult.getCoded());
        approvalMessageEntitySponsor.setTaskId(taskId);
        approvalMessageEntitySponsor.setCreateUser(sendBy);
        approvalMessageEntitySponsor.setToUser(toUser);
        approvalMessageEntitySponsor.setProcDefId(processDefinitionId);
        approvalMessageEntitySponsor.setProcInstId(processInstanceId);
        approvalMessageEntitySponsor.setTaskName(taskName);
        approvalMessageEntitySponsor.setProcDefName(processDefinitionName);
        approvalMessageEntitySponsor.setCreateTime(LocalDateTime.now());
        approvalMessageEntitySponsor.setUpdateTime(LocalDateTime.now());
        approvalMessageEntitySponsor.setUpdateUser(sendBy);
        approvalMessageEntitySponsor.setExecutionId(executionId);
        approvalMessageService.save(approvalMessageEntitySponsor);
        ApprovalMessageVO vo = new ApprovalMessageVO();
        BeanUtil.copyProperties(approvalMessageEntitySponsor, vo);
        WsMessageVO<ApprovalMessageVO> wsVO = new WsMessageVO<>();
        wsVO.setData(vo);
        wsVO.setTimestamp(Date.from(Instant.now()));
        wsVO.setBizType(CommonConstants.WS_APPROVAL_MSG_TYPE);
        wsVO.setBizKey(processInstanceId);
        //推送发起人
        wsVO.setToUser(toUser);
        messageSenderService.sendToUser(toUser, wsVO);
    }

    /**
     * @param toUser
     * @param sendBy
     * @param processDefinitionId
     * @param processDefinitionName
     * @param processInstanceId
     * @param taskId
     * @param taskName
     */

    @Async("oaActivityThreadPoolTaskExecutor")
    public void pushToDoMessage(String toUser, String sendBy, String processDefinitionId,
                                String processDefinitionName, String processInstanceId, String taskId,
                                String taskName, String executionId) {
        ApprovalMessageEntity approvalMessageEntitySponsor = new ApprovalMessageEntity();
        approvalMessageEntitySponsor.setApprovalType("0");
        //此处需获取审批结果
        // approvalMessageEntity.setApprovalResult(approvalResult.getCoded());
        approvalMessageEntitySponsor.setTaskId(taskId);
        approvalMessageEntitySponsor.setCreateUser(sendBy);
        approvalMessageEntitySponsor.setToUser(toUser);
        approvalMessageEntitySponsor.setProcDefId(processDefinitionId);
        approvalMessageEntitySponsor.setProcInstId(processInstanceId);
        approvalMessageEntitySponsor.setTaskName(taskName);
        approvalMessageEntitySponsor.setProcDefName(processDefinitionName);
//        logger.info("=====pushToDoMessage1=====[{}]", LocalDateTime.now());
//        logger.info("=====pushToDoMessage2=====[{}]", new Date());
//        logger.info("=====pushToDoMessage3=====[{}]", Date.from(Instant.now()));
        approvalMessageEntitySponsor.setCreateTime(LocalDateTime.now());
        approvalMessageEntitySponsor.setUpdateTime(LocalDateTime.now());
        approvalMessageEntitySponsor.setUpdateUser(sendBy);
        approvalMessageEntitySponsor.setExecutionId(executionId);
        approvalMessageService.save(approvalMessageEntitySponsor);
        ApprovalMessageVO vo = new ApprovalMessageVO();
        BeanUtil.copyProperties(approvalMessageEntitySponsor, vo);
        WsMessageVO<ApprovalMessageVO> wsVO = new WsMessageVO<>();
        wsVO.setData(vo);
        wsVO.setTimestamp(Date.from(Instant.now()));
        wsVO.setBizType(CommonConstants.WS_APPROVAL_MSG_TYPE);
        wsVO.setBizKey(processInstanceId);
        wsVO.setToUser(toUser);
        messageSenderService.sendToUser(toUser, wsVO);
    }

    @Async("oaActivityThreadPoolTaskExecutor")
    public void removeToDoMessage(String processDefinitionId, String processInstanceId, String taskId) {

        logger.info("filter remove todo message procInstId【{}】, procDefId【{}】，taskId【{}】", processInstanceId, processDefinitionId, taskId);
        Specification<ApprovalMessageEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("deleted").as(String.class),
                    CommonConstants.STATUS_NORMAL));
            predicates.add(criteriaBuilder.equal(root.get("procInstId").as(String.class),
                    processInstanceId));
            predicates.add(criteriaBuilder.equal(root.get("procDefId").as(String.class),
                    processDefinitionId));
            predicates.add(criteriaBuilder.equal(root.get("approvalType").as(String.class),
                    "0"));
            predicates.add(criteriaBuilder.equal(root.get("taskId").as(String.class),
                    taskId));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<ApprovalMessageEntity> todoApprovalMessage = approvalMessageService.findAll(spec);
//        logger.info("update todo message 【{}】", todoApprovalMessage);
        if(null!=todoApprovalMessage&&todoApprovalMessage.size()>0) {
        	List<String> todoIds = todoApprovalMessage.stream().map(ApprovalMessageEntity::getId).collect(Collectors.toList());
            if (todoIds != null && todoIds.size() > 0) {
                approvalMessageService.messageRemove(todoIds);
            }
        }
    }

    /**
     * 审批完成更新待办为经办，同时删除其他未审批的待办消息
     *
     * @param toUser
     * @param processDefinitionId
     * @param processInstanceId
     * @param taskId
     */
    @Async
    public void updateToDoMessage(String toUser, String createUser, String processDefinitionId, String processInstanceId, String taskId) {

        logger.info("filter todo message procInstId【{}】, procDefId【{}】，taskId【{}】", processInstanceId, processDefinitionId, taskId);
        Specification<ApprovalMessageEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("deleted").as(String.class),
                    CommonConstants.STATUS_NORMAL));
            predicates.add(criteriaBuilder.equal(root.get("procInstId").as(String.class),
                    processInstanceId));
            predicates.add(criteriaBuilder.equal(root.get("procDefId").as(String.class),
                    processDefinitionId));
            predicates.add(criteriaBuilder.equal(root.get("approvalType").as(String.class),
                    "0"));
            predicates.add(criteriaBuilder.equal(root.get("taskId").as(String.class),
                    taskId));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        List<ApprovalMessageEntity> todoApprovalMessage = approvalMessageService.findAll(spec);
//        logger.info("update todo message 【{}】", todoApprovalMessage);
        if (todoApprovalMessage != null && todoApprovalMessage.size() > 0) {
            Optional<ApprovalMessageEntity> handleOption = todoApprovalMessage.stream().filter(x -> x.getToUser().equals(toUser)).findAny();
            if (handleOption.isPresent()) {
                ApprovalMessageEntity handleMessage = handleOption.get();
                logger.info("update todo user [{}] message to handle messgae", toUser);
                handleMessage.setApprovalType("1");
                handleMessage.setCreateUser(createUser);
                approvalMessageService.update(handleMessage);
//                ApprovalMessageVO vo = new ApprovalMessageVO();
//                BeanUtil.copyProperties(handleMessage, vo);
//                WsMessageVO<ApprovalMessageVO> wsVO = new WsMessageVO<>();
//                wsVO.setData(vo);
//                wsVO.setTimestamp(Date.from(Instant.now()));
//                wsVO.setBizType(CommonConstants.WS_APPROVAL_MSG_TYPE);
//                wsVO.setBizKey(processInstanceId);
//                //推送经办人
//                wsVO.setToUser(toUser);
//                messageSenderService.sendToUser(toUser, wsVO);
            }
            List<ApprovalMessageEntity> unApprovalTodo = todoApprovalMessage.stream().filter(x -> !x.getToUser().equals(toUser)).collect(Collectors.toList());
            if (unApprovalTodo != null && unApprovalTodo.size() > 0) {
                approvalMessageService.messageRemove(unApprovalTodo.stream().map(ApprovalMessageEntity::getId).collect(Collectors.toList()));
                for (ApprovalMessageEntity approval : unApprovalTodo) {
                    WsMessageVO<ApprovalMessageVO> wsVO = new WsMessageVO<>();
                    ApprovalMessageVO vo = new ApprovalMessageVO();
                    BeanUtil.copyProperties(approval, vo);
                    wsVO.setData(vo);
                    wsVO.setTimestamp(Date.from(Instant.now()));
                    wsVO.setBizType(CommonConstants.WS_APPROVAL_MSG_UPDATE);
                    wsVO.setBizKey(approval.getId());
                    //推送d待办人删除消息
                    wsVO.setToUser(approval.getToUser());
                    messageSenderService.sendToUser(approval.getToUser(), wsVO);
                }
            }
        }
    }
}
