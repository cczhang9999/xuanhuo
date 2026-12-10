package com.yabo.process.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.RoleGroupUserRelationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.RoleGroupUserRelationService;
import com.yabo.util.ModelUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import com.yabo.vo.ResultVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.activiti.bpmn.model.FlowElement;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.Model;
import org.activiti.engine.task.Task;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Api(value = "group API", tags = "审批用户组管理接口")
@RestController
@RequestMapping("/group")
public class GroupController extends BaseController {

    @Autowired
    private GroupService groupService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserGroupRelationService userGroupRelationService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RoleGroupUserRelationService roleGroupUserRelationService;

    /**
     * 分页查询用户组列表
     *
     * @param group
     * @param pageable
     * @return
     */
//    @OperLog(operModul = "用户组列表接口", operType = "用户组列表接口", operDesc = "用户组列表接口", operFlag = false)
    @ApiOperation(value = "用户组列表接口")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result getPageList(GroupEntity group, String userName, @PageableDefault(
            sort = {"groupName"},
            size = 10,
            direction = Direction.ASC
    ) Pageable pageable) {
        List<UserEntity> allUser = userService.getAll();
        List<String> queryStr = new ArrayList<>();
        if (StringUtils.isNoneBlank(userName)) {
            for (UserEntity user : allUser) {
                if (user.getName().contains(userName)) {
                    Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByUserId(user.getId());
                    for (UserGroupRelationEntity userGroupRelationEntity : ugs) {
                        queryStr.add(userGroupRelationEntity.getGroupId());
                    }
                }
            }
            if (CollectionUtils.isEmpty(queryStr)) {
                queryStr.add("-1");
            }
        }


        Specification<GroupEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNoneBlank(group.getGroupName()))
                predicates.add(criteriaBuilder.like(root.get("groupName").as(String.class), "%" + group.getGroupName() + "%"));
            if (StringUtils.isNoneBlank(group.getModelKey()))
                predicates.add(criteriaBuilder.equal(root.get("modelKey").as(String.class), group.getModelKey()));
            if (StringUtils.isNoneBlank(group.getLabel()))
                predicates.add(criteriaBuilder.like(root.get("label").as(String.class), "%" + group.getLabel() + "%"));

            //用户集合
            if (!CollectionUtils.isEmpty(queryStr)) {
                CriteriaBuilder.In<Object> in = criteriaBuilder.in(root.get("id").as(String.class));
                for (String str : queryStr) {
                    in.value(str);
                }
                predicates.add(in);
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<GroupEntity> page = groupService.findAll(spec, pageable);
        if (page.getContent().size() > 0) {
//            page.getContent().parallelStream().map(g -> {
//                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(g.getId());
//                List<UserEntity> users = ugs.stream().filter(ug -> allUser.stream().map(UserEntity::getId).collect(Collectors.toList()).contains(ug.getUserId())).map(ug -> allUser.stream().filter(user -> ug.getUserId().equals(user.getId())).findAny().get()).collect(Collectors.toList());
//                g.setUsers(users);
//
//                //设置模型名称
//                Optional<Model> modelOption = Optional.ofNullable(g.getModelKey()).map(modelKey -> repositoryService.createModelQuery().modelKey(modelKey).singleResult());
//                if (modelOption.isPresent())
//                    g.setModelName(modelOption.get().getName());
//
//                //设置节点名称
//                FlowElement node = ModelUtil.getNodeInfo(g.getModelKey(), g.getNodeId());
//                if (node != null) g.setNodeName(node.getName());
//
//                return g;
//            }).collect(Collectors.toList());
            page.getContent().stream().forEach(x-> {
//                log.info("x ：" + x);
                Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByGroupId(x.getId());

//                for (UserGroupRelationEntity ug : ugs) {
//                    log.info("ug： " + ug.toString());
//                }
                List<UserEntity> users = ugs.stream().filter(ug ->
                        allUser.stream().map(UserEntity::getId).collect(Collectors.toList()).contains(ug.getUserId())).map(ug -> allUser.stream().filter(user -> ug.getUserId().equals(user.getId())).findAny().get()).collect(Collectors.toList());
//                log.info("users ：" + users);
                x.setUsers(users);

//                设置模型名称
                Optional<Model> modelOption = Optional.ofNullable(x.getModelKey()).map(modelKey -> repositoryService.createModelQuery().modelKey(modelKey).singleResult());
                if (modelOption.isPresent())
//                    log.info("modelOption ：" + modelOption.get());
                    x.setModelName(modelOption.get().getName());

                //设置节点名称
                FlowElement node = ModelUtil.getNodeInfo(x.getModelKey(), x.getNodeId());
                if (node != null) x.setNodeName(node.getName());
            });
        }

        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }

    /**
     * 查询所有开启使用的用户组列表
     * 指派（候选组）
     * @return
     */
    @ApiOperation(value = "用户组列表接口")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public Result getList(GroupEntity group) {
        Specification<GroupEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNoneBlank(group.getGroupName()))
                predicates.add(criteriaBuilder.like(root.get("groupName").as(String.class), "%" + group.getGroupName() + "%"));
            if (StringUtils.isNoneBlank(group.getModelKey()))
                predicates.add(criteriaBuilder.equal(root.get("modelKey").as(String.class), group.getModelKey()));
            if (StringUtils.isNoneBlank(group.getLabel()))
                predicates.add(criteriaBuilder.like(root.get("label").as(String.class), "%" + group.getLabel() + "%"));

            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Sort sort = Sort.by(Direction.ASC, "id");
        List<GroupEntity> list = groupService.findAll(spec, sort);
        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
    }

    /**
     * 新增用户组
     *
     * @param group
     * @return
     */
    @OperLog(operModul = "用户组管理-新增用户组信息", operType = "新增", operDesc = "新增用户组信息")
    @ApiOperation(value = "新增用户组接口")
    @RequestMapping(value = "/add", method = RequestMethod.PUT)
    public Result addUser(GroupEntity group) {
        Optional<UserEntity> user = getUser();
        //判断用户组在数据库中是否存在
        Set<String> groupNames = Optional.ofNullable(groupService.findByModelKeyAndNodeIdAndLabel(group.getModelKey(), group.getNodeId(), group.getLabel()))
                .map(groups -> groups.stream().map(GroupEntity::getGroupName).collect(Collectors.toSet())).orElse(new HashSet<String>());
        if (groupNames.contains(group.getGroupName()))
            return ResultUtil.error(ResponseCodeEnum.GROUP_EXISTS);
        group.setCreateUser(user.get().getId());
        groupService.save(group);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    /**
     * 克隆用户组
     *
     * @param group
     * @param cloneGroupId
     * @return
     */
    @OperLog(operModul = "用户组管理-克隆用户组信息", operType = "克隆用户组", operDesc = "克隆用户组信息")
    @ApiOperation(value = "新增克隆用户组接口")
    @RequestMapping(value = "/addClone", method = RequestMethod.PUT)
    public Result addClone(GroupEntity group, String cloneGroupId) {
        Optional<UserEntity> user = getUser();
        //判断用户组在数据库中是否存在
        Set<String> groupNames = Optional.ofNullable(groupService.findByModelKeyAndNodeIdAndLabel(group.getModelKey(), group.getNodeId(), group.getLabel()))
                .map(groups -> groups.stream().map(GroupEntity::getGroupName).collect(Collectors.toSet())).orElse(new HashSet<String>());
        if (groupNames.contains(group.getGroupName()))
            return ResultUtil.error(ResponseCodeEnum.GROUP_EXISTS);
        group.setCreateUser(user.get().getId());
        groupService.save(group);
        Set<String> euids = userGroupRelationService.findByGroupId(cloneGroupId).stream().map(UserGroupRelationEntity::getUserId).collect(Collectors.toSet());
        StringBuffer sb = new StringBuffer();
        euids.stream().forEach(userId -> {
            sb.append(userId + ",");
        });
        groupService.updateByUserIdsAndGroupId(sb.toString(), group.getId(), false);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    /**
     * 克隆选择用户组的用户人员
     *
     * @param group
     * @param cloneGroupId
     * @return
     */
    @ApiOperation(value = "克隆选择用户组的用户人员")
    @RequestMapping(value = "/addUserClone", method = RequestMethod.PUT)
    public Result addUserClone(GroupEntity group, String cloneGroupId) {
        Set<String> euids = userGroupRelationService.findByGroupId(cloneGroupId).stream().map(UserGroupRelationEntity::getUserId).collect(Collectors.toSet());
        StringBuffer sb = new StringBuffer();
        euids.stream().forEach(userId -> {
            sb.append(userId + ",");
        });
        groupService.updateByUserIdsAndGroupId(sb.toString(), group.getId(), false);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    /**
     * 更新用户组
     *
     * @param group
     * @return
     */
    @OperLog(operModul = "用户组管理-修改用户组信息", operType = "修改", operDesc = "修改用户组信息")
    @ApiOperation(value = "更新用户组接口")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(GroupEntity group) {
        Optional<UserEntity> user = getUser();
        if (StringUtils.isBlank(group.getId()))
            return ResultUtil.error(ResponseCodeEnum.GROUP_ID_CAN_NOT_EMPTY);
        GroupEntity g = groupService.findById(group.getId());
        if (StringUtils.isNotBlank(group.getGroupCode()))
            g.setGroupCode(group.getGroupCode());
        if (StringUtils.isNotBlank(group.getGroupName()))
            g.setGroupName(group.getGroupName());
        g.setModelKey(group.getModelKey());
        g.setNodeId(group.getNodeId());
        g.setLabel(group.getLabel());
        g.setDescription(group.getDescription());
        g.setUpdateUser(user.get().getId());
        g.setUpdateTime(LocalDateTime.now());
        groupService.update(g);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }

    /**
     * 逻辑删除用户组接口
     *
     * @param id
     * @return
     */
    @OperLog(operModul = "用户组管理-删除用户组信息", operType = "删除", operDesc = "删除用户组信息")
    @ApiOperation(value = "删除用户组接口")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id) {
        groupService.deleteById(id);

        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }

    /**
     * 给用户组添加用户接口，先查找出该用户组已关联的用户ID集合，然后筛选出未关联的用户ID进行关系保存
     *
     * @param gid     用户组ID
     * @param userIds 用户ID
     * @return
     */
    @OperLog(operModul = "用户组管理-用户组添加用户信息", operType = "用户组添加用户", operDesc = "用户组添加用户信息")
    @ApiOperation(value = "给用户组添加用户接口")
    @RequestMapping(value = "/allocateUser/{gid}", method = RequestMethod.POST)
    public Result allocateUserToGroup(@PathVariable(required = true) String gid, @RequestParam(name = "userIds", required = false) String userIds) {
        groupService.updateByUserIdsAndGroupId(userIds, gid, false);

        return ResultUtil.success(ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS);
    }


    @OperLog(operModul = "用户组管理-导入角色组用户", operType = "用户组导入角色组用户", operDesc = "导入角色组用户到用户组")
    @ApiOperation(value = "给用户组导入角色组用户接口")
    @RequestMapping(value = "/importByRoleGroup/{gid}/{rGid}", method = RequestMethod.POST)
    public Result importByRoleGroup(@PathVariable(name = "gid", required = true) String gid, @PathVariable(name = "rGid", required = true) String rGid) {
        Set<String> userIds = roleGroupUserRelationService.findByGroupId(rGid).stream()
                .map(RoleGroupUserRelationEntity::getUserId).collect(Collectors.toSet());
        if (userIds == null || userIds.size() == 0) {
            return ResultUtil.error(ResponseCodeEnum.ROLE_GROUP_USERS_NULL);
        }
        String ids = CollectionUtil.join(userIds, ",");
        groupService.updateByUserIdsAndGroupId(ids, gid, true);
        return ResultUtil.success(ResponseCodeEnum.ROLE_GROUP_USERS_IMPORT_SUCCESS);
    }

    @OperLog(operModul = "用户组管理-批量添加用户", operType = "批量添加用户", operDesc =
            "批量添加用户信息")
    @ApiOperation(value = "用户组批量添加用户")
    @PostMapping(value = "/batchAddUsersToGroup")
    public Result batchAddUsersToRole(@ApiParam(value = "用户组ID",
            required = true) @RequestParam String gid,
                                      @ApiParam(value = "用户名", required =
                                              true) @RequestParam Set<String> userNames) {
        Set<String> notExistUserNameSet = new HashSet<>();
        Set<String> existUserIdSet = new HashSet<>();
        String resultMessage = "无";
        if (CollectionUtils.isNotEmpty(userNames)) {
            Map<String, String> am = userService.getAll().stream().collect(Collectors.toMap(user -> user.getName().toLowerCase(), UserEntity::getId));
            userNames.forEach(userName -> {
                //检查用户名是否存在
                if (am.containsKey(userName.toLowerCase())) {
                    existUserIdSet.add(am.get(userName.toLowerCase()));
                } else {
                    notExistUserNameSet.add(userName);
                }
            });
            if (CollectionUtils.isNotEmpty(existUserIdSet)) {
                groupService.batchSave(existUserIdSet, gid);
            }
        }
        if (CollectionUtils.isNotEmpty(notExistUserNameSet)) {
            resultMessage = StringUtils.join(notExistUserNameSet.toArray(), ",") + " 不存在";
        }
        return ResultUtil.error(
                ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS,
                "成功导入" + existUserIdSet.size() + "个，导入失败" + notExistUserNameSet.size() + "个。失败详情：" + resultMessage
        );
    }

    @ApiOperation(value = "获取运维审批组-需求评审对接流程")
    @GetMapping(value = "/getOperationReviewGroup/{taskId}/{type}")
    public ResultVo<Map<String, String>> getNextNodeReviewGroup(@ApiParam(required = true, value = "当前任务ID") @PathVariable String taskId,
                                                                @ApiParam(required = true, value = "1:指定一审人员;2:指派需求实施人员") @PathVariable Integer type) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        String modelKey = task.getProcessDefinitionId().split(":")[0];
        String nodeId = "sid-9019D96F-947E-49E0-AB74-10D43237D318";//项目需求评审对接流程-指定运维一审评审
        if (type == 2) {
            nodeId = "sid-258F5349-5A1D-4CE1-BE53-900DBFE5AAFB";//项目需求评审对接流程-运维实施人员
        }
        List<GroupEntity> groupIds = groupService.findByModelKeyAndNodeId(modelKey, nodeId);
        if (groupIds != null && groupIds.size() > 0) {
            List<String> ugs = userGroupRelationService.findByGroupId(groupIds.get(0).getId()).stream().map(UserGroupRelationEntity::getUserId).collect(Collectors.toList());
            Map<String, String> am = ugs.stream().map(uid -> userService.findById(uid)).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toMap(UserEntity::getId, UserEntity::getName));
            return ResultVo.success(am);
        }
        return ResultVo.error(ResponseCodeEnum.CAN_NOT_GET_USER_INFO);
    }

    /**
     * 复制人员所在用户组
     *
     * @param copyUserId
     * @param userId
     * @return
     */
    @OperLog(operModul = "用户组管理-复制人员所在用户组", operType = "复制人员所在用户组", operDesc = "复制人员所在用户组")
    @ApiOperation(value = "复制人员所在用户组")
    @RequestMapping(value = "/copyUserGroup", method = RequestMethod.PUT)
    public Result copyUserGroup(@ApiParam(value = "被复制人员ID", required = true) @RequestParam String copyUserId, @ApiParam(value = "需要复制人员ID", required = true) @RequestParam String userId) {
        Set<UserGroupRelationEntity> ugs = userGroupRelationService.findByUserId(copyUserId);
        for (UserGroupRelationEntity userGroupRelationEntity : ugs) {
            UserGroupRelationEntity userGroupRelation = userGroupRelationService.findByUserIdAndGroupId(userId, userGroupRelationEntity.getGroupId());
            if (userGroupRelation == null) {
                UserGroupRelationEntity userGroupRelationEntityCopy = new UserGroupRelationEntity();
                userGroupRelationEntityCopy.setUserId(userId);
                userGroupRelationEntityCopy.setGroupId(userGroupRelationEntity.getGroupId());
                userGroupRelationService.save(userGroupRelationEntityCopy);
            }
        }
        return ResultUtil.success(ResponseCodeEnum.COPY_SUCCESS);
    }

}
