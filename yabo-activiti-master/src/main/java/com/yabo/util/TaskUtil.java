package com.yabo.util;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.yabo.process.entity.UserGroupRelationEntity;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.IdentityLink;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;

public class TaskUtil {
	
	private static UserService userService = ApplicationContextUtil.getObject(UserService.class);
	
	private static UserGroupRelationService userGroupRelationService = ApplicationContextUtil.getObject(UserGroupRelationService.class);
	
	/**
	 * 根据运行中的任务获取所有任务审批人名称
	 * @param task
	 * @return
	 */
	public static Set<String> findRunTaskUserNames(Task task) {
		TaskService taskService = ProcessEngines.getDefaultProcessEngine().getTaskService();
		String assignee = task.getAssignee();
		List<IdentityLink> identitys = taskService.getIdentityLinksForTask(task.getId());
		Set<UserEntity> users = new HashSet<UserEntity>();
		for (IdentityLink identity : identitys) {

			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> user = userService.findById(identity.getUserId());

				if(user.isPresent()) users.add(user.get());
			}
			String groupId = identity.getGroupId();
			Set<UserGroupRelationEntity> relationEntities = userGroupRelationService.findByGroupId(groupId);
			for (UserGroupRelationEntity relationEntity : relationEntities) {
				String userId = relationEntity.getUserId();
				Optional<UserEntity> userEntity = userService.findById(userId);
				if (!userEntity.isPresent()){
					try {
						userGroupRelationService.removeByUserId(userId);
					}catch (Exception e){
						throw new RuntimeException("用户组不存在用户" + userId + "清除失败！！");
					}
					continue;
				}
				users.add(userEntity.get());
			}
		}
		Set<String> cUsers = users.stream().map(UserEntity::getName).collect(Collectors.toSet());
		
//		Set<String> cUsers = identitys.stream().map(identity->{//候选人
//			Set<UserEntity> users = new HashSet<UserEntity>();
//			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
//				Optional<UserEntity> user = userService.findById(identity.getUserId());
//
//				if(user.isPresent()) users.add(user.get());
//			}
//			Set<UserEntity> userObjects = Optional.ofNullable(identity.getGroupId())
//			.flatMap(gid->Optional.ofNullable(userGroupRelationService.findByGroupId(gid)).map(ugs->ugs.stream()
//					.map(ug->userService.findById(ug.getUserId())).filter(user->user.isPresent()).map(user->user.get()).collect(Collectors.toSet()))).orElse(new HashSet<UserEntity>());
//			users.addAll(userObjects);
//			return users;
//		}).flatMap(users->users.stream().map(UserEntity::getName)).collect(Collectors.toSet());
		
		Optional<UserEntity> assigneeUser = userService.findById(assignee);
		if(assigneeUser.isPresent()) cUsers.add(assigneeUser.get().getName());
		
		return cUsers;
	}
	
	/**
	 * 根据运行中的任务获取所有任务审批人的ID
	 * @param task
	 * @return
	 */
	public static Set<String> findRunTaskUserIds(Task task) {
		TaskService taskService = ProcessEngines.getDefaultProcessEngine().getTaskService();
		String assignee = task.getAssignee();
		List<IdentityLink> identitys = taskService.getIdentityLinksForTask(task.getId());
		
		Set<String> cUsers = identitys.stream().map(identity->{//候选人
			Set<UserEntity> users = new HashSet<UserEntity>();
			if(StringUtils.isEmpty(identity.getGroupId()) && StringUtils.isNotEmpty(identity.getUserId()) && !StringUtils.equals(assignee, identity.getUserId())) {
				Optional<UserEntity> user = userService.findById(identity.getUserId());
				
				if(user.isPresent()) users.add(user.get());
			}
			Set<UserEntity> userObjects = Optional.ofNullable(identity.getGroupId())
			.flatMap(gid->Optional.ofNullable(userGroupRelationService.findByGroupId(gid)).map(ugs->ugs.stream()
					.map(ug->userService.findById(ug.getUserId())).filter(user->user.isPresent()).map(user->user.get()).collect(Collectors.toSet()))).orElse(new HashSet<UserEntity>());
			users.addAll(userObjects);
			return users;
		}).flatMap(users->users.stream().map(UserEntity::getId)).collect(Collectors.toSet());
		
		if(StringUtils.isNotBlank(assignee)) cUsers.add(assignee);
		
		return cUsers;
	}
	
	/**
	 * 根据运行中的任务获取所有问题讨论审批人
	 * @param task
	 * @return
	 */
	public static Set<UserEntity> findRunTaskUsers(Task task) {
		Set<UserEntity> users = Optional.ofNullable(findRunTaskUserIds(task))
				.map(userIds->userIds.stream().map(userId->userService.findById(userId))
						.filter(user->user.isPresent()).map(user->user.get()).collect(Collectors.toSet())).orElse(new HashSet<UserEntity>());
		
		return users;
	}
}
