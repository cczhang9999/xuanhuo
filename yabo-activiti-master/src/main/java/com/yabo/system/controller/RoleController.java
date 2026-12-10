package com.yabo.system.controller;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.system.constant.RoleEnum;
import com.yabo.system.entity.*;
import com.yabo.system.service.*;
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
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Api(value = "role API", tags = "角色管理接口")
@RestController
@RequestMapping("/role")
public class RoleController extends BaseController {
    @Autowired
    private RoleService roleService;

    @Autowired
    private RoleProcessRelationService roleProcessRelationService;

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private ButtonService buttonService;

    @Autowired
    private UserRoleRelationService userRoleRelationService;
    
    @Autowired
    private RoleGroupRelationService roleGroupRelationService;
    
    @Autowired
    private RoleGroupService roleGroupService;
    
    @Autowired
    private RoleGroupUserRelationService roleGroupUserRelationService;

    

    @Autowired
    private UserService userService;

    @ApiOperation(value = "角色列表接口")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result getPageList(RoleEntity role,String userName, @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {

        List<UserEntity> allUser = userService.getAll();
        List<RoleGroupEntity> allRoleGroup = roleGroupService.getAll();
       // List<RoleGroupUserRelationEntity> allRoleGroupUserRelation = roleGroupUserRelationService.getAll();

        List<String> queryStr=new ArrayList<String>();
        if (StringUtils.isNotBlank(userName)) {
	        for(UserEntity user:allUser) {
	        	if(user.getName().contains(userName)) {
	        		Set<UserRoleRelationEntity> sUserRole= userRoleRelationService.findByUserId(user.getId());
	        		for (UserRoleRelationEntity userRoleRelationEntity : sUserRole) {
	        		    if(!queryStr.contains(userRoleRelationEntity.getRoleId())){
                            queryStr.add(userRoleRelationEntity.getRoleId());
                        }
	        		}
	        	}
	        }
	        if(CollectionUtils.isEmpty(queryStr)){
				 queryStr.add("-1");
			}
        }
        queryStr = CollectionUtils.isEmpty(queryStr)? null : queryStr;
        Page<RoleEntity> page = roleService.findAllByPageable(role.getRoleName(),queryStr,pageable);


        if (CollectionUtils.isNotEmpty(page.getContent())) {
            page.getContent().parallelStream().map(roleEntity -> {
                //添加角色下的--归属角色组
                Set<String> groupIds = roleGroupRelationService.findByRoleId(roleEntity.getId()).parallelStream().map(group->group.getGroupId()).collect(Collectors.toSet());
                List<RoleGroupEntity> roleGroups =allRoleGroup.stream().filter(group->groupIds.contains(group.getId())).collect(Collectors.toList());
                roleEntity.setRoleGroups(roleGroups);
                //角色下的用户id
                Set<String> userIds = new HashSet<String>();
                if(roleEntity.getIsDefault().equals(RoleEnum.NOT_DEFAULT.getCode())){
                    //查找角色组下的用户id
                    groupIds.parallelStream().forEach(groupId->{
                        Set<RoleGroupUserRelationEntity> setRoleGroupUserRelation=roleGroupUserRelationService.findByGroupId(groupId);
                        setRoleGroupUserRelation.forEach(roleGroupUserRelation->{
                            userIds.add(roleGroupUserRelation.getUserId());
                        });
                    });

                    //查找角色下的用户id
                    Set<UserRoleRelationEntity> setUserRoleRelation = userRoleRelationService.findByRoleId(roleEntity.getId());
                    setUserRoleRelation.forEach(userRoleRelation->{
                        userIds.add(userRoleRelation.getUserId());
                    });
                }
                if(CollectionUtils.isNotEmpty(userIds)&&userIds.size()>0){
                    List<UserEntity> users = allUser.stream().filter(user->userIds.contains(user.getId())).collect(Collectors.toList());
                    //根据
                    roleEntity.setUsers(users);
                }
                return roleEntity;
            }).collect(Collectors.toList());
        }

        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "角色列表接口")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public Result getList() {
        List<RoleEntity> list = roleService.getAll();
        return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
    }
    @OperLog(operModul = "角色管理-新增角色信息",operType = "新增",operDesc = "新增角色信息")
    @ApiOperation(value = "新增角色接口")
    @RequestMapping(value = "/add", method = RequestMethod.PUT)
    public Result addUser(RoleEntity role) {
        //判断角色在数据库中是否存在
        RoleEntity erole = roleService.findByRoleName(role.getRoleName());
        if (erole != null)
            return ResultUtil.error(ResponseCodeEnum.ROLE_EXISTS);
        role.setIsDefault(RoleEnum.NOT_DEFAULT.getCode());
        roleService.save(role);
        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }
    @OperLog(operModul = "角色管理-修改角色信息",operType = "修改",operDesc = "修改角色信息")
    @ApiOperation(value = "更新角色接口")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(RoleEntity role) {
        if (StringUtils.isBlank(role.getId()))
            return ResultUtil.error(ResponseCodeEnum.ROLE_ID_IS_EMPTY);
        RoleEntity r = roleService.findById(role.getId());
        if (StringUtils.isNotBlank(role.getRoleCode())) r.setRoleCode(role.getRoleCode());
        if (StringUtils.isNotBlank(role.getRoleName())) r.setRoleName(role.getRoleName());
        if (StringUtils.isNotBlank(role.getIsDefault())) r.setIsDefault(role.getIsDefault());
        r.setDescription(role.getDescription());
        roleService.update(r);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }
    @OperLog(operModul = "角色管理-删除角色信息",operType = "删除",operDesc = "删除角色信息")
    @ApiOperation(value = "删除角色接口")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id) {
    	roleService.deleteById(id);

        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }

    /**
     * 分配角色权限
     */
    @OperLog(operModul = "角色管理-角色分配权限信息",operType = "角色分配权限",operDesc = "角色分配权限信息")
    @ApiOperation(value = "给角色分配权限接口")
    @RequestMapping(value = "/allocatePermission/{rid}", method = RequestMethod.POST)
    public Result allocatePermission(@PathVariable(required = true) String rid, @RequestParam(name = "permissionIds", required = false) String permissionIds) {
        RoleEntity role = roleService.findById(rid);
        ExecutorService executor = Executors.newCachedThreadPool();
        if (StringUtils.isNotBlank(permissionIds)) {
            List<CompletableFuture<PermissionEntity>> permissionList = new HashSet<String>(Arrays.asList(permissionIds.split(","))).parallelStream().map(permissionId -> CompletableFuture.supplyAsync(() -> {
                return permissionService.findById(permissionId);
            }, executor)).collect(Collectors.toList());
            Set<PermissionEntity> permissions = permissionList.stream().map(CompletableFuture::join).collect(Collectors.toSet());
            role.setPermissions(permissions);
        } else {
            role.setPermissions(null);
        }
        roleService.save(role);
        return ResultUtil.success(ResponseCodeEnum.ALLOCATE_PERMISSION_SUCCESS);
    }

    /**
     * 分配角色权限
     */
    @OperLog(operModul = "角色管理-角色分配按钮信息",operType = "角色分配按钮",operDesc = "角色分配按钮信息")
    @ApiOperation(value = "给角色分配按钮接口")
    @RequestMapping(value = "/allocateButton/{rid}", method = RequestMethod.POST)
    public Result allocateMenu(@PathVariable(required = true) String rid, @RequestParam(name = "buttonIds", required = false) String buttonIds) {
        RoleEntity role = roleService.findById(rid);
        ExecutorService executor = Executors.newCachedThreadPool();
        if (StringUtils.isNotBlank(buttonIds)) {
            List<CompletableFuture<ButtonEntity>> buttonList = new HashSet<String>(Arrays.asList(buttonIds.split(","))).parallelStream().map(buttonId -> CompletableFuture.supplyAsync(() -> {
                return buttonService.findById(buttonId);
            }, executor)).collect(Collectors.toList());
            Set<ButtonEntity> buttons = buttonList.stream().map(CompletableFuture::join).collect(Collectors.toSet());
            role.setButtons(buttons);
        } else {
            role.setButtons(null);
        }
        roleService.save(role);
        return ResultUtil.success(ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS);
    }

    /**
     * 给角色添加用户，先查找出该角色已关联的用户ID集合，然后筛选出未关联的用户ID进行关系保存
     *
     * @param rid     角色ID
     * @param userIds 用户ID
     * @return
     */
    @OperLog(operModul = "角色管理-角色添加用户信息",operType = "添加用户",operDesc = "添加用户信息")
    @ApiOperation(value = "给角色添加用户接口")
    @RequestMapping(value = "/allocateUser/{rid}", method = RequestMethod.POST)
    public Result allocateUserToRole(@PathVariable(required = true) String rid, @RequestParam(name = "userIds", required = false) String userIds) {
    	roleService.updateByUserIdsAndRoleId(userIds, rid);
    	
        return ResultUtil.success(ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS);
    }

    /**
     * 为角色分配流程参与权限
     *
     * @param rid        角色ID
     * @param processIDs 流程ID集合,逗号分隔
     * @return
     */
    @OperLog(operModul = "角色管理-角色添加流程权限信息",operType = "角色添加流程权限",operDesc = "角色添加流程权限信息")
    @ApiOperation(value = "给角色添加流程权限")
    @PostMapping(value = "/allocateProcessToRole/{rid}")
    public Result allocateProcessToRole(@PathVariable(required = true) String rid,
                                        @RequestParam(name = "processIDs", required = false) String processIDs) {
        // 获取角色
        RoleEntity roleEntity = roleService.findById(rid);
        // 获得流程key集合
        Set<String> processKeys = new HashSet<String>(Arrays.asList(processIDs.split(",")));
        // 更新角色表
        roleService.save(roleEntity);
        // 删除现有 角色-流程 关系
        roleProcessRelationService.deleteByRoleId(rid);
        // 填充关系表
        for (String processKey : processKeys) {
            RoleProcessRelationEntity entity = new RoleProcessRelationEntity();
            entity.setRoleId(rid);
            entity.setProcessId(processKey);
            roleProcessRelationService.save(entity);
        }

        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }
	/**
	 *给角色添加角色组，先查找出该角色已关联的角色组ID集合，然后筛选出未关联的角色组ID进行关系保存
	 * @param gid 角色组ID
	 * @param groupIds 用户ID
	 * @return
	 */
    @OperLog(operModul = "角色管理-角色添加角色组信息",operType = "角色添加角色组",operDesc = "角色添加角色组信息")
	@ApiOperation(value = "给角色添加角色组接口")
	@RequestMapping(value="/addRoleGroup/{gid}", method=RequestMethod.POST)
	public Result addRoleGroup(@PathVariable(required = true) String gid, @RequestParam(name = "groupIds", required = false) String groupIds) {
		roleGroupRelationService.updateByGroupIdsAndRoleId(groupIds,  gid);
		return ResultUtil.success(ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS);
	}

    @OperLog(operModul = "角色管理-克隆角色信息",operType = "克隆",operDesc = "克隆角色信息")
    @ApiOperation(value = "克隆角色接口")
    @RequestMapping(value = "/copy", method = RequestMethod.POST)
    public Result allocateProcessToRole(RoleEntity role) {
        int result = roleService.copyRole(role.getId(),role.getRoleName());
        if(result == 1){
            return ResultUtil.success(ResponseCodeEnum.COPY_SUCCESS);
        }else{
            return ResultUtil.success(ResponseCodeEnum.FAIL);
        }
    }

    @OperLog(operModul = "角色管理-批量添加用户",operType = "批量添加用户",operDesc = "批量添加用户信息")
    @ApiOperation(value = "角色批量添加用户")
    @PostMapping(value = "/batchAddUsersToRole/{rid}")
    public Result batchAddUsersToRole(@ApiParam(value = "角色ID",required = true) @PathVariable String rid,
                                      @ApiParam(value = "用户名",required = true) @RequestParam Set<String> userIds) {
        Set<String> notExistUserNameSet = new HashSet<>();
        Set<String> existUserIdSet = new HashSet<>();
        String resultMessage = "无";
        if(CollectionUtils.isNotEmpty(userIds)) {
            Map<String, String> am = userService.getAll().stream().collect(Collectors.toMap(user -> user.getName().toLowerCase(), UserEntity::getId));
            userIds.forEach(userName -> {
                //检查用户名是否存在
                if (am.containsKey(userName.toLowerCase())) {
                    existUserIdSet.add(am.get(userName.toLowerCase()));
                } else {
                    notExistUserNameSet.add(userName);
                }
            });
            if (CollectionUtils.isNotEmpty(existUserIdSet)) {
                roleService.batchSave(existUserIdSet, rid);
            }
        }
        if(CollectionUtils.isNotEmpty(notExistUserNameSet)){
            resultMessage = StringUtils.join(notExistUserNameSet.toArray(), ",") + " 不存在";
        }
        return ResultUtil.error(ResponseCodeEnum.ALLOCATE_BUTTON_SUCCESS,"成功导入"+existUserIdSet.size()+"个，导入失败"+notExistUserNameSet.size()+"个。失败详情：" + resultMessage);
    }

    /**
     * 复制人员所在用户组
     *
     * @param copyUserId
     * @param userId
     * @return
     */
    @OperLog(operModul = "角色组管理-复制人员所在角色组", operType = "复制人员所在角色组", operDesc = "复制人员所在角色组")
    @ApiOperation(value = "复制人员所在角色组")
    @RequestMapping(value = "/copyUserRole", method = RequestMethod.PUT)
    public Result copyUserRole(@ApiParam(value = "被复制人员ID", required = true) @RequestParam String copyUserId, @ApiParam(value = "需要复制人员ID", required = true) @RequestParam String userId) {
        //目标用户角色权限
        Set<UserRoleRelationEntity> copyUserRole = userRoleRelationService.findByUserId(copyUserId);
        Set<String> copyUserRoles = copyUserRole.stream().map(UserRoleRelationEntity::getRoleId).collect(Collectors.toSet());
        //过滤已有角色权限
        Set<UserRoleRelationEntity> userRole = userRoleRelationService.findByUserId(userId);
        if(!ObjectUtils.isEmpty(userRole)){
            Set<String> userRoles = userRole.stream().map(UserRoleRelationEntity::getRoleId).collect(Collectors.toSet());
            copyUserRoles.removeAll(userRoles);
        }
        //批量创建新角色权限
        List<UserRoleRelationEntity> userRoleRelationList = new ArrayList<>();
        copyUserRoles.forEach(roleId ->{
            UserRoleRelationEntity userRoleRelation = new UserRoleRelationEntity();
            userRoleRelation.setUserId(userId);
            userRoleRelation.setRoleId(roleId);
            userRoleRelationList.add(userRoleRelation);
        });
        if(CollectionUtils.isNotEmpty(userRoleRelationList)) {
            userRoleRelationService.batchSave(userRoleRelationList);
        }
        return ResultUtil.success(ResponseCodeEnum.COPY_SUCCESS);
    }

}
