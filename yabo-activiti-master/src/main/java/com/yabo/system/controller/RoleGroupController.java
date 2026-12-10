package com.yabo.system.controller;

import cn.hutool.core.util.StrUtil;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.system.entity.RoleGroupEntity;
import com.yabo.system.entity.RoleGroupUserRelationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.RoleGroupService;
import com.yabo.system.service.RoleGroupUserRelationService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Api(value = "roleGroup", tags = "角色组管理接口")
@RestController
@RequestMapping("/roleGroup")
public class RoleGroupController extends BaseController {
    @Autowired
    private RoleGroupService roleGroupService;
    @Autowired
    private RoleGroupUserRelationService roleGroupUserRelationService;

    @ApiOperation(value = "角色组列表接口")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result getPageList(RoleGroupEntity roleGroup, String userName, @PageableDefault(
            sort = {"id"},
            size = 10,
            direction = Direction.ASC
    ) Pageable pageable) {
        List<UserEntity> allUser = userService.getAll();
        List<String> queryStr = new ArrayList<>();
        if (StringUtils.isNoneBlank(userName)) {
            for (UserEntity user : allUser) {
                if (user.getName().contains(userName)) {
                    Set<RoleGroupUserRelationEntity> ugs = roleGroupUserRelationService.findByUserId(user.getId());
                    for (RoleGroupUserRelationEntity roleGroupRelationEntity : ugs) {
                        queryStr.add(roleGroupRelationEntity.getGroupId());
                    }
                }
            }
            if (CollectionUtils.isEmpty(queryStr)) {
                queryStr.add("-1");
            }
        }

        Specification<RoleGroupEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNoneBlank(roleGroup.getGroupName()))
                predicates.add(criteriaBuilder.like(root.get("groupName").as(String.class), "%" + roleGroup.getGroupName() + "%"));

            if (StringUtils.isNoneBlank(roleGroup.getDescription()))
                predicates.add(criteriaBuilder.like(root.get("description").as(String.class), "%" + roleGroup.getDescription() + "%"));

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
        Page<RoleGroupEntity> page = roleGroupService.findAll(spec, pageable);

        if (page.getContent().size() > 0) {
            page.getContent().parallelStream().map(r -> {
                Set<RoleGroupUserRelationEntity> urs = roleGroupUserRelationService.findByGroupId(r.getId());
                List<UserEntity> users = urs.stream().filter(ur -> allUser.stream().map(UserEntity::getId).collect(Collectors.toList()).contains(ur.getUserId())).map(ur -> allUser.stream().filter(user -> ur.getUserId().equals(user.getId())).findAny().get()).collect(Collectors.toList());
                r.setUsers(users);
                return r;
            }).collect(Collectors.toList());
        }

        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "角色组列表接口")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public Result getList() {
        List<RoleGroupEntity> list = roleGroupService.getAll();
        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "角色组下拉列表")
    @RequestMapping(value = "/listForSelect", method = RequestMethod.GET)
    public Result getListForSelect() {
        List<RoleGroupEntity> list = roleGroupService.getAll();
        Map<String, String> idNameMap = new HashMap<>();
        list.stream().forEach(x ->
        {
            if (!StrUtil.isEmpty(x.getId()) && !StrUtil.isEmpty(x.getGroupName())) {
                idNameMap.put(x.getId(), x.getGroupName());
            }
        });
        return ResultUtil.success(idNameMap, ResponseCodeEnum.SUCCESS);
    }

    @OperLog(operModul = "角色组管理-新增角色组信息", operType = "新增", operDesc = "新增角色组信息")
    @ApiOperation(value = "新增角色组接口")
    @RequestMapping(value = "/add", method = RequestMethod.PUT)
    public Result addUser(RoleGroupEntity roleGroup) {
        Optional<UserEntity> user = getUser();
        //判断该配置在数据库中是否已存在
        RoleGroupEntity econfiguration = roleGroupService.findByGroupName(roleGroup.getGroupName());
        if (econfiguration != null)
            return ResultUtil.error(ResponseCodeEnum.CONFIG_EXISTS);
        roleGroup.setCreateTime(LocalDateTime.now());
        roleGroup.setCreateUser(user.get().getId());
        roleGroup.setUpdateTime(LocalDateTime.now());
        roleGroup.setUpdateUser(user.get().getId());
        if (StringUtils.isBlank(roleGroup.getDescription())) roleGroup.setDescription("");
        roleGroupService.save(roleGroup);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    @OperLog(operModul = "角色组管理-修改角色组信息", operType = "修改", operDesc = "修改角色组信息")
    @ApiOperation(value = "更新角色组接口")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(RoleGroupEntity roleGroup) {
        Optional<UserEntity> user = getUser();
        if (StringUtils.isBlank(roleGroup.getId()))
            return ResultUtil.error(ResponseCodeEnum.CONFIG_ID_CAN_NOT_EMPTY);
        RoleGroupEntity c = roleGroupService.findById(roleGroup.getId());
        if (StringUtils.isNotBlank(roleGroup.getDescription())) c.setDescription(roleGroup.getDescription());
        if (StringUtils.isNotBlank(roleGroup.getGroupName())) c.setGroupName(roleGroup.getGroupName());
        c.setUpdateTime(LocalDateTime.now());
        c.setUpdateUser(user.get().getId());
        roleGroupService.update(c);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }

    @OperLog(operModul = "角色组管理-删除角色组信息", operType = "删除", operDesc = "删除角色组信息")
    @ApiOperation(value = "删除角色组接口")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id) {
        RoleGroupEntity roleGroup = roleGroupService.findById(id);
        roleGroupService.delete(roleGroup);
        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }

    /**
     * 给橘色组添加用户接口，先查找出该角色组已关联的用户ID集合，然后筛选出未关联的用户ID进行关系保存
     *
     * @param gid     角色组ID
     * @param userIds 用户ID
     * @return
     */
    @OperLog(operModul = "角色组管理-角色组添加用户信息", operType = "角色组添加用户", operDesc = "角色组添加用户信息")
    @ApiOperation(value = "给角色组添加用户接口")
    @RequestMapping(value = "/addRoleGropuUser/{gid}", method = RequestMethod.POST)
    public Result addRoleGropuUser(@PathVariable(required = true) String gid, @RequestParam(name = "userIds", required = false) String userIds) {
        roleGroupUserRelationService.updateByUserIdsAndRoleId(userIds, gid);
        return ResultUtil.success(ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS);
    }

    @OperLog(operModul = "角色组管理-批量添加用户", operType = "批量添加用户", operDesc = "批量添加用户信息")
    @ApiOperation(value = "角色组批量添加用户")
    @PostMapping(value = "/batchAddUserToRoleGroup/{gid}")
    public Result batchAddUserToRoleGroup(@ApiParam(value = "角色组ID", required = true) @PathVariable String gid,
                                          @ApiParam(value = "用户名", required = true) @RequestParam Set<String> userNames) {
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
                roleGroupUserRelationService.batchSave(existUserIdSet, gid);
            }
        }
        if (CollectionUtils.isNotEmpty(notExistUserNameSet)) {
            resultMessage = StringUtils.join(notExistUserNameSet.toArray(), ",") + " 不存在";
        }
        return ResultUtil.error(ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS, "成功导入" + existUserIdSet.size() + "个，导入失败" + notExistUserNameSet.size() + "个。失败详情：" + resultMessage);
    }
}
