package com.yabo.base.service;

import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;

public interface BaseService<T> {
	public T save(T entity);
	
	public T saveAndFlush(T entity);
	
    public void delete(T entity);// 删除
 
    public void update(T entity);// 更新
 
    public T findById(String id);// 根据主键查找
 
    public List<T> getAll();// 查看所有
    
    public List<T> findAll(Example<T> example);
    
    public Page<T> findAll(Example<T> example, Pageable pageable);
    
    public List<T> findAll(Example<T> example, Sort sort);
    
    public List<T> findAll(@Nullable Specification<T> spec);
    
    public List<T> findAll(@Nullable Specification<T> spec, Sort sort);
    
    public Page<T> findAll(@Nullable Specification<T> spec, Pageable pageable);
}
