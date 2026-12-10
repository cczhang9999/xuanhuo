package com.yabo.process.controller;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


import com.alibaba.fastjson.JSONArray;
import com.yabo.base.controller.BaseController;

import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;

import com.yabo.process.entity.DomainOnlineEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.DomainOnlineService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.UserEntity;

import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 域名上线管理
 * 
 * @author haaland
 *
 */
@Api(value = "domain online API", tags = "域名上线管理接口")
@RestController
@RequestMapping("/domainOnline")
public class DomainOnlineController extends BaseController {
	@Autowired
	private DomainOnlineService domainOnlineService;
	
	@Autowired
	private ProcessApplyService processApplyService;

	@ApiOperation(value = "域名上线列表接口")
	@RequestMapping(value = "/pageList", method = RequestMethod.GET)
	public Result getPageList(DomainOnlineEntity domainOnline, Date startTime, Date endTime,
			@PageableDefault(sort = { "id" }, size = 10, direction = Direction.ASC) Pageable pageable) {

		Page<DomainOnlineEntity> page = domainOnlineService.findAllByPageable(domainOnline.getProject(),
				domainOnline.getDomain(), domainOnline.getTag(),
				domainOnline.getProcessInstanceId(), startTime, endTime, pageable);

		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}
    @ApiOperation(value = "同步上线的域名，也就是少了的域名")
  	@RequestMapping(value = "/synDomain",method=RequestMethod.GET)
  	public Result synDomain() throws ParseException {
      	Calendar c = Calendar.getInstance();
          //过去一月
        c.setTime(new Date());
        c.add(Calendar.MONTH, -1);
        Date minDay = c.getTime();
        List<ProcessApplyEntity> list=processApplyService.selectProcessApplyTypeApplyTime("domainOnlineProcess", minDay);
        for(ProcessApplyEntity processApplyEntity:list) {
        	List<DomainOnlineEntity> domainList=domainOnlineService.findByProcessInstanceId(processApplyEntity.getProcessInstanceId());
        	if(domainList==null||domainList.size()==0) {
        		
    			String domainType ="";
    			String domain = "";
    			String project="";
    			String tag="";
    			String remark="";
    			       //设置流程启动表单参数
    					String detail = processApplyEntity.getDetail();
    					List<Object> detailJson = JSONArray.parseArray(detail);
    					if(detailJson.size()==1) {
    						@SuppressWarnings("unchecked")
    						List<Map<String, Object>> detailListMap = (List<Map<String, Object>>)detailJson.get(0);//开始节点
    						for(Map<String, Object> mapDetail:detailListMap) {
    							//获取发布项目信息
    							if("domainType".equals(mapDetail.get("id"))) {//获取发布项目信息
    								domainType =mapDetail.get("value").toString();
    								
    							}
    							if("domainKey".equals(mapDetail.get("id"))) {//获取发布项目信息
    								domain =mapDetail.get("value").toString();
    								
    							}
    							if("domainTagBelong".equals(mapDetail.get("id"))) {//获取发布项目信息
    								project =mapDetail.get("label").toString();
    								
    							}
    							if("domainUse".equals(mapDetail.get("id"))) {//获取发布项目信息
    								tag =mapDetail.get("label").toString();
    								
    							}
    							if("sourceRemark".equals(mapDetail.get("id"))) {//获取发布项目信息
    								remark =mapDetail.get("value").toString();
    								
    							}
    						}
    					}
    			
    			String[] domains = domain.replaceAll(" ",",").replaceAll("[\\t\\n\\r]", ",").replaceAll("，", ",").split(",");
    			if("null".equals(remark)) {
    				remark="";
    			}
    			Optional<UserEntity> user = userService.findById(processApplyEntity.getUserId());
    			List<DomainOnlineEntity> domainOnlineList=new ArrayList<DomainOnlineEntity>();
    			Date date=new Date();//统一时间
    			for(String domainStr:domains) {
    				if (StringUtils.isNotBlank(domainStr)&&!"all".equals(domainStr)) {
	    				DomainOnlineEntity domainOnline=new DomainOnlineEntity();
	    				domainOnline.setDomain(domainStr);
	    				domainOnline.setDomainType(domainType);
	    				domainOnline.setOnlineTime(date);
	    				domainOnline.setProcessInstanceId(processApplyEntity.getProcessInstanceId());
	    				domainOnline.setProject(project);
	    				domainOnline.setRemark("");
	    				domainOnline.setStatus(ProcessStatusConstant.PROCESSING);
	    				domainOnline.setTag(tag);
	    				domainOnline.setUserName(user.map(UserEntity::getName).orElse(""));
	    				domainOnline.setUserId(processApplyEntity.getUserId());
	    				domainOnlineList.add(domainOnline);
    				}
    			}
    			if(domainOnlineList.size()>0) {
    				domainOnlineService.batchInsert(domainOnlineList);
    			}
        	}
        	
        }
	 
  		return ResultUtil.success(ResponseCodeEnum.SUCCESS);
  		
  	}
    
    
	@ApiOperation(value = "更新域名项目和标签")
	@RequestMapping(value = "/updateDomain", method = RequestMethod.GET)
	public Result updateDomain() throws ParseException {
		List<DomainOnlineEntity> domainList = domainOnlineService.getAll();
		for (DomainOnlineEntity domainOnlineEntity : domainList) {
			if (StringUtils.isBlank(domainOnlineEntity.getDomain())||"all".equals(domainOnlineEntity.getDomain())) {
				domainOnlineService.delete(domainOnlineEntity);
				continue;
			}
			if (StringUtils.isNotBlank(domainOnlineEntity.getProject())) {
				continue;
			}
			if (StringUtils.isBlank(domainOnlineEntity.getProject())) {
				ProcessApplyEntity processApplyEntity = processApplyService
						.findByProcessInstanceId(domainOnlineEntity.getProcessInstanceId());
				String project = "";
				String tag = "";
				// 设置流程启动表单参数
				String detail = processApplyEntity.getDetail();
				List<Object> detailJson = JSONArray.parseArray(detail);
				if (detailJson.size() == 1) {
					@SuppressWarnings("unchecked")
					List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson.get(0);// 开始节点
					for (Map<String, Object> mapDetail : detailListMap) {
						// 获取发布项目信息

						if ("domainTagBelong".equals(mapDetail.get("id"))) {// 获取发布项目信息
							project = mapDetail.get("label").toString();

						}
						if ("domainUse".equals(mapDetail.get("id"))) {// 获取发布项目信息
							tag = mapDetail.get("label").toString();

						}

					}
				}

				domainOnlineEntity.setProject(project);
				domainOnlineEntity.setTag(tag);
				domainOnlineService.update(domainOnlineEntity);
			}

		}

		return ResultUtil.success(ResponseCodeEnum.SUCCESS);

	}
	
}
