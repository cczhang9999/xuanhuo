package com.yabo.base.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.yabo.base.service.BaseService;

@Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.DEFAULT,timeout=60)
public class BaseServiceImpl<T> implements BaseService<T> {
	@Autowired
	private JpaRepository<T, String> jpaRepository;
	
	@Autowired
	private JpaSpecificationExecutor<T> simpleJpaRepository;
	
	@Override
	public T save(T entity) {
		return jpaRepository.save(entity);
	}
	
	@Override
	public T saveAndFlush(T entity) {
		return jpaRepository.saveAndFlush(entity);
	}

	@Override
	public void delete(T entity) {
		jpaRepository.delete(entity);
	}

	@Override
	public void update(T entity) {
		jpaRepository.save(entity);
	}

	@Override
	public T findById(String id) {
		Optional<T> obj = jpaRepository.findById(id);
		return obj.orElse(null);
	}

	@Override
	public List<T> getAll() {
		return (List<T>) jpaRepository.findAll();
	}

	public List<T> findAll(Example<T> example) {
		return jpaRepository.findAll(example);
	}
	
	public Page<T> findAll(Example<T> example, Pageable pageable) {
		return jpaRepository.findAll(example, pageable);
	}
	
	public List<T> findAll(Example<T> example, Sort sort) {
		return jpaRepository.findAll(example, sort);
	}
	
	public List<T> findAll(@Nullable Specification<T> spec) {
		return simpleJpaRepository.findAll(spec);
	}
	
	public List<T> findAll(@Nullable Specification<T> spec, Sort sort) {
		return simpleJpaRepository.findAll(spec, sort);
	}
	
	public Page<T> findAll(@Nullable Specification<T> spec, Pageable pageable){
		return simpleJpaRepository.findAll(spec, pageable);
	}
}
