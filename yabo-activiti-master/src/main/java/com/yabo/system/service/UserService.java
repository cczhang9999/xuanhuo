package com.yabo.system.service;

import java.util.List;
import java.util.Optional;

import com.yabo.system.entity.UserEntity;

public interface UserService {
	Optional<UserEntity> findById(String userId);

	Optional<UserEntity> getUserByUsername(String username);

	List<UserEntity> getAll();
	
	List<UserEntity> searchUser(String search);

	Optional<UserEntity> findByNo(String valueOf);
    
    String update(UserEntity user);
    
    Optional<UserEntity> findByStaffUid(String staffUid);
}
