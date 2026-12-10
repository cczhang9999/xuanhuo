package com.yabo.system.service.impl;

import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.system.entity.RoleProcessRelationEntity;
import com.yabo.system.repository.RoleProcessRelationRepository;
import com.yabo.system.service.RoleProcessRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * @author Administrator
 * @Description
 **/
@Service
public class RoleProcessRelationServiceImpl extends BaseServiceImpl<RoleProcessRelationEntity> implements RoleProcessRelationService {

    @Autowired
    private RoleProcessRelationRepository roleProcessRelationRepository;

    @Override
    public Set<RoleProcessRelationEntity> getByRoleId(String roleID) {
        return roleProcessRelationRepository.findByRoleId(roleID);
    }

    @Override
    public Set<RoleProcessRelationEntity> getByProcessId(String processID) {
        return roleProcessRelationRepository.findByProcessId(processID);
    }

    @Override
    public void deleteByRoleId(String roleID) {
        roleProcessRelationRepository.deleteByRoleId(roleID);
    }

	@Override
	public void deleteByProcessId(String processId) {
		roleProcessRelationRepository.deleteByProcessId(processId);
	}
	
	@Override
	public List<RoleProcessRelationEntity>  selectRoleProcessRelationUserId(String userId) {
		return roleProcessRelationRepository.selectRoleProcessRelationUserId(userId);
	}
}
