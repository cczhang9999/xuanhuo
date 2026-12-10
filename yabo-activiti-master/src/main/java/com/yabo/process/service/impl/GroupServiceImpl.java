package com.yabo.process.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.GroupEntity;
import com.yabo.process.entity.UserGroupRelationEntity;
import com.yabo.process.repository.GroupRepository;
import com.yabo.process.service.GroupService;
import com.yabo.process.service.UserGroupRelationService;
import com.yabo.system.entity.CounterSignEntity;
import com.yabo.system.service.CounterSignService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.DEFAULT, timeout = 20)
@Service
public class GroupServiceImpl extends BaseServiceImpl<GroupEntity> implements GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserGroupRelationService userGroupRelationService;

    @Autowired
    private CounterSignService counterSignService;

    @Override
    public GroupEntity findByGroupName(String groupName) {
        return groupRepository.findByGroupName(groupName);
    }

    @Override
    public List<GroupEntity> findByModelKey(String modelKey) {
        return groupRepository.findByModelKey(modelKey);
    }

    @Override
    public void deleteById(String id) {
        //删除会签中关联的组
        Optional<List<CounterSignEntity>> counterSigns = counterSignService.findByGroupLineLike("%" + id + "%");
        counterSigns.ifPresent(counters -> counters.parallelStream().forEach(counter -> {
            List<String> groupIds = Arrays.asList(counter.getGroupLine().split(",")).stream()
                    .filter(gid -> !StringUtils.equals(gid, id)).collect(Collectors.toList());
            if (groupIds.size() > 0)
                counter.setGroupLine(StringUtils.join(groupIds, ","));
            else
                counter.setGroupLine("");
            counterSignService.update(counter);
        }));

        groupRepository.deleteById(id);
        //删除组与用户的关联关系
        userGroupRelationService.removeByGroupId(id);
    }

    @Override
    public void updateByUserIdsAndGroupId(String userIds, String groupId, boolean keepExist) {
        Set<String> euids = userGroupRelationService.findByGroupId(groupId).stream().map(UserGroupRelationEntity::getUserId).collect(Collectors.toSet());


        if (StringUtils.isNotBlank(userIds)) {
            Set<String> nuids = new HashSet<String>(Arrays.asList(userIds.split(",")));

            nuids.stream().filter(uid -> !euids.contains(uid))
                    .forEach(userId -> {
                        UserGroupRelationEntity UserGroupRelation = new UserGroupRelationEntity();
                        UserGroupRelation.setUserId(userId);
                        UserGroupRelation.setGroupId(groupId);
                        userGroupRelationService.save(UserGroupRelation);
                    });
            if (!keepExist) {
                euids.stream().filter(uid -> !nuids.contains(uid))
                        .forEach(userId -> {
                            userGroupRelationService.removeByUserIdAndGroupId(userId, groupId);
                        });
            }
        }
        else {
            userGroupRelationService.removeByGroupId(groupId);
        }

    }

    @Override
    public List<GroupEntity> findByModelKeyAndNodeIdAndLabel(String modelKey, String nodeId, String project) {
        return groupRepository.findByModelKeyAndNodeIdAndLabel(modelKey, nodeId, project);
    }

    @Override
    public List<GroupEntity> findByModelKeyAndNodeId(String modelKey, String nodeId) {
        return groupRepository.findByModelKeyAndNodeId(modelKey, nodeId);
    }

    @Override
    public List<GroupEntity> findByModelKeyAndDescriptionAndLabel(String modelKey, String description, String project) {
        return groupRepository.findByModelKeyAndDescriptionAndLabel(modelKey, description, project);
    }

    @Override
    public List<GroupEntity> findByModelKeyAndGroupName(String modelKey, String groupName) {
        return groupRepository.findByModelKeyAndGroupName(modelKey, groupName);
    }

    @Override
    public List<GroupEntity> selectGroupUserId(String userId) {
        return groupRepository.selectGroupUserId(userId);
    }

    @Override
    public void batchSave(Set<String> userIds, String groupId) {
        Set<String> euids =
                userGroupRelationService.findByGroupId(groupId).stream()
                        .map(UserGroupRelationEntity::getUserId).collect(Collectors.toSet());
        List<UserGroupRelationEntity> userGroupRelationList = new ArrayList<>();
        userIds.stream().filter(uid -> !euids.contains(uid))
                .forEach(userId -> {
                    UserGroupRelationEntity userGroupRelationEntity = new UserGroupRelationEntity();
                    userGroupRelationEntity.setUserId(userId);
                    userGroupRelationEntity.setGroupId(groupId);
                    userGroupRelationList.add(userGroupRelationEntity);
                });
        if (CollectionUtils.isNotEmpty(userGroupRelationList)) {
            userGroupRelationService.batchSave(userGroupRelationList);
        }
    }

    @Override
    public List<GroupEntity> findByModelKey(List<String> groupNameList, String userId) {
        return groupRepository.findByModelKey(groupNameList, userId);
    }
}
