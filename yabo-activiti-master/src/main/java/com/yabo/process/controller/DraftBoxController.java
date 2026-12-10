package com.yabo.process.controller;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.persistence.criteria.Predicate;

import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.DraftBoxEntity;
import com.yabo.process.service.DraftBoxService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value = "Draft Box API", tags = "草稿箱API")
@RestController
@RequestMapping("/draft")
public class DraftBoxController extends BaseController {

	@Autowired
	private DraftBoxService draftBoxService;
	
	@Autowired
	private RepositoryService repositoryService;
	
	@ApiOperation(value = "草稿列表接口")
	@GetMapping(value="/pageList")
	public Result getPageList(DraftBoxEntity draft, @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {
		Optional<UserEntity> user = getUser();
		Specification<DraftBoxEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("userId"), user.get().getId()));
            if (StringUtils.isNoneBlank(draft.getTitle())) {
                predicates.add(criteriaBuilder.like(root.get("title").as(String.class), "%" + draft.getTitle() + "%"));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<DraftBoxEntity> page = draftBoxService.findAll(spec, pageable);
        
        page.getContent().parallelStream().forEach(draftBox->{
        	String processDefinitionId = draftBox.getProcessDefinitionId();
        	ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(processDefinitionId).singleResult();
        	draftBox.setProcessName(processDefinition.getName());
        });

        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }
	@OperLog(operModul = "草稿箱管理-新增草稿箱信息",operType = "新增",operDesc = "新增草稿箱信息")
	@ApiOperation(value = "草稿保存接口")
	@PutMapping(value="/add")
	public Result add(DraftBoxEntity draft) throws UnsupportedEncodingException {
		Optional<UserEntity> user = getUser();
		draft.setUserId(user.get().getId());
		draft.setUserName(user.get().getName());
		draft.setCreateTime(LocalDateTime.now());
		String title= ObjectUtils.isEmpty(draft.getTitle())?"":  new String(draft.getTitle().getBytes("ISO-8859-1"),"UTF-8");
		draft.setTitle(title);
		String modelKey= ObjectUtils.isEmpty(draft.getModelKey())?"":  new String(draft.getModelKey().getBytes("ISO-8859-1"),"UTF-8");
		draft.setModelKey(modelKey);
		String processName= ObjectUtils.isEmpty(draft.getProcessName())?"":  new String(draft.getProcessName().getBytes("ISO-8859-1"),"UTF-8");
		draft.setProcessName(processName);
		String detail= ObjectUtils.isEmpty(draft.getDetail())?"":  new String(draft.getDetail().getBytes("ISO-8859-1"),"UTF-8");
		draft.setDetail(detail);
		
		draftBoxService.save(draft);
		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}
	@OperLog(operModul = "草稿箱管理-修改草稿箱信息",operType = "修改",operDesc = "修改草稿箱信息")
	@ApiOperation(value = "草稿修改接口")
	@PostMapping(value="/update")
	public Result update(DraftBoxEntity draft) {
		if (StringUtils.isBlank(draft.getId()))
            return ResultUtil.error(ResponseCodeEnum.DRAFT_ID_CAN_NOT_EMPTY);
		
		DraftBoxEntity existDraft = draftBoxService.findById(draft.getId());
		if(StringUtils.isNotBlank(draft.getTitle())) existDraft.setTitle(draft.getTitle());
		if(StringUtils.isNotBlank(draft.getFormKey())) existDraft.setFormKey(draft.getFormKey());
		if(StringUtils.isNotBlank(draft.getDetail())) existDraft.setDetail(draft.getDetail());
		existDraft.setUpdateTime(LocalDateTime.now());
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}
	@OperLog(operModul = "草稿箱管理-删除草稿箱信息",operType = "删除",operDesc = "删除草稿箱信息")
	@ApiOperation(value = "草稿删除接口")
	@DeleteMapping(value="/delete/{id}")
	public Result delete(@PathVariable(required = true) String id) {
		draftBoxService.deleteById(id);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}
	
}
