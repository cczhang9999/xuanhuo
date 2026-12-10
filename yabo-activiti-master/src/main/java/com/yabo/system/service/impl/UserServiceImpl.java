package com.yabo.system.service.impl;



import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.CMDBUtil;


@Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.DEFAULT,timeout=20)
@Service
public class UserServiceImpl implements UserService {
	
	/**
	 * 根据用户ID
	 */
	@Override
	public Optional<UserEntity> findById(String userId) {
		return CMDBUtil.getUserById(userId);
	}

	/**
	 * 根据用户名获取用户
	 */
	@Override
	public Optional<UserEntity> getUserByUsername(String username) {
		return CMDBUtil.getUserByUsername(username);
	}

	/**
	 * 获取用户列表
	 */
	@Override
	public List<UserEntity> getAll() {
		return CMDBUtil.getAllUser();
	}

	public List<UserEntity> searchUser(String search) {
		return CMDBUtil.searchUser(search);
	}
	
	@Override
	public Optional<UserEntity> findByNo(String no) {
		return CMDBUtil.findByNo(no);
	}

	@Override
	public String update(UserEntity user) {
		return CMDBUtil.update(user);
	}
	
	/**
	 * 根据用户ID
	 */
	@Override
	public Optional<UserEntity> findByStaffUid(String staffUid) {
		return CMDBUtil.findByStaffUid(staffUid);
	}
	
}
