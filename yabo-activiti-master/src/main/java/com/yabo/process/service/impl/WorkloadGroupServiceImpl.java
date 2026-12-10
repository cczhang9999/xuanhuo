package com.yabo.process.service.impl;


import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.process.entity.WorkloadGroupEntity;
import com.yabo.process.entity.WorkloadUserEntity;
import com.yabo.process.repository.WorkloadGroupRepository;
import com.yabo.process.repository.WorkloadUserRepository;
import com.yabo.process.service.WorkloadGroupService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.CMDBUtil;
import com.yabo.vo.WorkloadGroupUserVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WorkloadGroupServiceImpl extends BaseServiceImpl<WorkloadGroupEntity> implements WorkloadGroupService {

    @Autowired
    private WorkloadGroupRepository workloadGroupRepository;

    @Autowired
    private WorkloadUserRepository workloadUserRepository;


    /**
     *  工作量
     * @param groupIdListString
     * @return
     */
    @Override
    public List<WorkloadGroupUserVo> getWorkload(String groupIdListString) {

        List<WorkloadGroupUserVo> workloadGroupUserVoList = new ArrayList<>();
        List<String> groupIdList = null;
        //  判断是否有值
        if (groupIdListString == null || groupIdListString.length() <= 0){
            List<WorkloadGroupEntity> all = workloadGroupRepository.findAll();
            if (all == null || all.size() <= 0){
                return workloadGroupUserVoList;
            }
            groupIdList = all.stream().map(x -> x.getId()).collect(Collectors.toList());
        }else {
            groupIdList = Arrays.asList(groupIdListString.split(","));
        }

        for (String groupId : groupIdList) {
            Optional<WorkloadGroupEntity> workloadGroupEntityOptional = workloadGroupRepository.findById(groupId);
            WorkloadGroupEntity workloadGroupEntity = workloadGroupEntityOptional.get();

            List<WorkloadUserEntity> workloadUserEntityList = workloadUserRepository.findByGroupId(groupId);

            WorkloadGroupUserVo workloadGroupUserVo = new WorkloadGroupUserVo();
            workloadGroupUserVo.setGroupId(workloadGroupEntity.getId());
            workloadGroupUserVo.setGroupName(workloadGroupEntity.getGroupName());
            workloadGroupUserVo.setWorkloadUserEntityList(workloadUserEntityList);
            workloadGroupUserVoList.add(workloadGroupUserVo);
        }
        return workloadGroupUserVoList;
    }

    /**
     *  保存工作量分组信息
     * @param data
     */
    @Override
    public List<String> saveWorkload(Map<String, String> data) {
        List<String> failure = new ArrayList<>();
        // 工作量分组信息保存
        String groupName = data.get("groupName");
        List<WorkloadGroupEntity> groupList = workloadGroupRepository.findByGroupName(groupName);
        if (groupList != null && groupList.size() > 0){
            failure.add("分组名已存在");
            return failure;
        }
        WorkloadGroupEntity workloadGroupEntity = new WorkloadGroupEntity();
        workloadGroupEntity.setGroupName(groupName);
        workloadGroupEntity.setCreateTime(new Date());
        workloadGroupEntity.setUpdateTime(new Date());
        workloadGroupRepository.save(workloadGroupEntity);

        // 工作量分组员工信息保存
        String userIdList = data.get("userIdList");
        if (userIdList.length() > 0){
            List<String> userIds = Arrays.asList(userIdList.split(","));

            List<WorkloadUserEntity> list = new ArrayList<>();

            if (userIds != null && userIds.size() > 0){
                userIds.stream().forEach(userId->{
                    String groupId = workloadGroupEntity.getId();
                    WorkloadUserEntity workloadUserEntity = workloadUserRepository.findByUserId(userId);
                    if (workloadUserEntity != null){
                        failure.add(userId);
                        return;
                    }
                    UserEntity userEntity = CMDBUtil.getUserById(userId).get();
                    saveWorkloadUser(userId, groupId, userEntity, list);
                });

                workloadUserRepository.saveAll(list);
            }
        }
//        log.info("工作量分组信息入库成功！！！");
        return failure;
    }

    private void saveWorkloadUser(String userId, String groupId, UserEntity userEntity, List<WorkloadUserEntity> list) {
        WorkloadUserEntity workloadUserEntity = new WorkloadUserEntity();
        workloadUserEntity.setUserId(userId);
        workloadUserEntity.setUserName(userEntity.getName());
        workloadUserEntity.setGroupId(groupId);
        workloadUserEntity.setCreateTime(new Date());
        workloadUserEntity.setUpdateTime(new Date());
        list.add(workloadUserEntity);
    }

    /**
     *  修改工作量分组
     * @param data
     */
    @Override
    public List<String> updateWorkload(Map<String, String> data) {
        String groupId = data.get("groupId");

        List<String> failure = new ArrayList<>();
        // 修改分组名称
        String groupNameNew = data.get("groupName");

        WorkloadGroupEntity workloadGroupEntity = workloadGroupRepository.findById(groupId).get();
        String groupNameOld = workloadGroupEntity.getGroupName();
        if (!groupNameNew.equals(groupNameOld)){
            List<WorkloadGroupEntity> groupList = workloadGroupRepository.findByGroupName(groupNameNew);
            if (groupList != null && groupList.size() > 0){
                failure.add("分组名已存在");
                return failure;
            }
            workloadGroupEntity.setGroupName(groupNameNew);
            workloadGroupEntity.setUpdateTime(new Date());
            workloadGroupRepository.save(workloadGroupEntity);
        }

        //  修改分组成员
        List<WorkloadUserEntity> workloadUserEntityList = workloadUserRepository.findByGroupId(groupId);


        List<String> userIds = new ArrayList<>();
        String userIdsString = data.get("userIdList");
        if (userIdsString.length() > 0){
            userIds = Arrays.asList(userIdsString.split(","));
        }
        List<String> newUserIds = userIds;

        List<String> oldUserIds = workloadUserEntityList.stream().map(x -> x.getUserId()).collect(Collectors.toList());

        List<WorkloadUserEntity> list = new ArrayList<>();

        userIds.stream().filter(userId -> !oldUserIds.contains(userId)).forEach(userId->{
            WorkloadUserEntity workloadUserEntity = workloadUserRepository.findByUserId(userId);
            if (workloadUserEntity != null){
                failure.add(userId);
                return;
            }
            UserEntity userEntity = CMDBUtil.getUserById(userId).get();
            saveWorkloadUser(userId, groupId, userEntity, list);
        });
        workloadUserRepository.saveAll(list);

        oldUserIds.stream().filter(userId -> !newUserIds.contains(userId)).forEach(userId -> {
            workloadUserRepository.removeByUserIdAndGroupId(userId, groupId);
        });
        return failure;
    }

    @Override
    public List<String> delWorkload(String groupId) {

        List<WorkloadUserEntity> workloadUserEntityList = workloadUserRepository.findByGroupId(groupId);
        if (workloadUserEntityList.size() > 0){
            for (WorkloadUserEntity workloadUserEntity : workloadUserEntityList) {

                String id = workloadUserEntity.getId();
                workloadUserRepository.removeById(id);
            }
        }

        workloadGroupRepository.removeById(groupId);
        return null;
    }


}
