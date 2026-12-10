package com.yabo.process.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;

import com.yabo.constant.ResponseCodeEnum;

import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.DomainResultChangeEntity;
import com.yabo.process.entity.DomainResultEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.listener.domain.buy.DomainBuyUtil;
import com.yabo.process.listener.domain.buyAndConfigurate.DomainAutoBuyResultAsyncService;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.DomainResultService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import com.yabo.util.ProcessUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.history.HistoricTaskInstance;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 *	域名自动购买流程
 *
 * @author piking
 *
 */
@Api(value = "domain online API", tags = "域名自动购买流程接口")
@RestController
@RequestMapping("/domainAutoBuyProcess")
public class DomainAutoBuyProcessController extends BaseController {
	public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
	@Autowired
	private ProcessEngine processEngine;


	@ApiOperation(value = "域名自动购买结果查询接口")
	@RequestMapping(value = "/result/{taskId}", method = RequestMethod.GET)
	public Result domainAutoBuyResult(@PathVariable(required = true) String taskId) {
		Map<String,Object> params = null;
		HistoricTaskInstance historicTaskInstance = processEngine.getHistoryService().createHistoricTaskInstanceQuery().taskId(taskId).singleResult();
		if(ObjectUtils.isEmpty(historicTaskInstance)){
			return ResultUtil.error(ResponseCodeEnum.TASK_APPOVAL_ID);
		}
		String processInstanceId=historicTaskInstance.getProcessInstanceId();
		Map<String,Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
		Object buyOrderNo = mapParam.get("buyOrderNo");

		if(ObjectUtils.isEmpty(buyOrderNo)){
			params=DomainBuyUtil.getDomainBuyFailResultMap(processInstanceId);
		}else{
			String resultData = DomainBuyUtil.getDomainBuyResult(String.valueOf(buyOrderNo));
			int result = DomainBuyUtil.formatDomainBuyResult(String.valueOf(buyOrderNo),resultData);
			if(result == 0 ){
				return ResultUtil.error(ResponseCodeEnum.DOMAIN_AUTO_BUY_RESULT_WROKING);
			}
			params = DomainBuyUtil.getDomainBuySuccessResultMap(resultData);
		}
		params.put("endExecuteTime",historicTaskInstance.getCreateTime());
		return ResultUtil.success(params,ResponseCodeEnum.GET_SUCCESS);
	}


	@Autowired
	private DomainResultService domainResultService;

	@ApiOperation(value = "域名自动购买结果查询接口")
	@GetMapping(value = "/findByBuyOrderNo")
	public Result domainCanBeUsed(@RequestParam String id) {
		List<DomainResultEntity> domainResultEntityList = domainResultService.findByBuyOrderNo(id);
		if (domainResultEntityList.size() <= 0){
			DomainResultChangeEntity domainResultChangeEntity = new DomainResultChangeEntity();
			return ResultUtil.success(domainResultChangeEntity,ResponseCodeEnum.GET_SUCCESS);
		}

		DomainResultEntity domainResultEntity = domainResultEntityList.get(0);
		return getDomainResult(domainResultEntity);
	}


	private Result getDomainResult(DomainResultEntity domainResultEntity) {
//		logger.info("查询结果："+ domainResultEntity);
		DomainResultChangeEntity domainResultChangeEntity = new DomainResultChangeEntity();
		if (domainResultEntity == null){
			return ResultUtil.success(domainResultChangeEntity,ResponseCodeEnum.GET_SUCCESS);
		}
		//	最终再次检查域名是否可用
		if (!domainResultEntity.getFailList().isEmpty()){
			Map<String, List<String>> result = isUsed(domainResultEntity.getFailList());
			List<String> succList = result.get("s");
			List<String> failList = result.get("f");

			if (domainResultEntity.getSuccessList().isEmpty()){
				domainResultEntity.setSuccessList(String.join(",",succList));
				domainResultEntity.setFailList(String.join(",",failList));
			}else {
				String successListStr = domainResultEntity.getSuccessList();
				List<String> list = new ArrayList<>();
				List<String> succ = Arrays.asList(successListStr.split(","));
				list.addAll(succList);
				list.addAll(succ);
				domainResultEntity.setSuccessList(String.join(",",succ));
				domainResultEntity.setFailList(String.join(",",failList));
			}
			try {
				domainResultService.update(domainResultEntity);
			}catch (Exception e){
				logger.info("-----独角兽结果修改失败！！！");
				e.printStackTrace();
			}
		}

		domainResultChangeEntity.setId(domainResultEntity.getId());
		domainResultChangeEntity.setProcessInstanceId(domainResultEntity.getProcessInstanceId());
		domainResultChangeEntity.setBuyOrderNo(domainResultEntity.getBuyOrderNo());
		String successList = domainResultEntity.getSuccessList();
		String[] split = successList.split(",");
		List<String> list = Arrays.asList(split);
		domainResultChangeEntity.setSuccessList(list);
		String failList = domainResultEntity.getFailList();
		String[] fsplit = failList.split(",");
		List<String> flist = Arrays.asList(fsplit);
		domainResultChangeEntity.setFailList(flist);
		domainResultChangeEntity.setTime(domainResultEntity.getTime());
		return ResultUtil.success(domainResultChangeEntity,ResponseCodeEnum.GET_SUCCESS);
	}


	/**
	 *  根据流程单号获取域名结果
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/domainCanBeUsed")
	public Result domainByProInsId(@RequestParam String id) {
		List<DomainResultEntity> domainResultEntityList = domainResultService.findByProcessInstanceId(id);
		if (domainResultEntityList.size() <= 0){
			DomainResultChangeEntity domainResultChangeEntity = new DomainResultChangeEntity();
			return ResultUtil.success(domainResultChangeEntity,ResponseCodeEnum.GET_SUCCESS);
		}

		DomainResultEntity domainResultEntity = domainResultEntityList.get(0);
		return getDomainResult(domainResultEntity);
	}


	public Map<String, List<String>> isUsed(String failListStr){
		Map<String, List<String>> resMap = new HashMap<>();
		List<String> newSuccessList = new ArrayList<>();
		List<String> newFailList = new ArrayList<>();

		String[] split = failListStr.split(",");
		List<String> failList = Arrays.asList(split);
		for (String failDomain : failList) {
			Map<String, Object> map = new HashMap<>();
			map.put("url", "https://" + failDomain + "/s/b5tflzqji5atstjttjqnoc5f1hpefnuu");
			map.put("method", "GET");
			List<Integer> list = new ArrayList<>();
			list.add(113);
			map.put("areaIdList", list);

			try {
				String result = HttpClientUtil.sendPost("http://43.128.42.171:8001/api/httpstatus", map);
//				logger.info("----独角兽查询结果 ：" + result);
				Map<String,Object> map1 = JSON.parseObject(result, Map.class);
				List<Map<String, Object>> list1 = (List<Map<String, Object>>) map1.get("data");
				Map<String, Object> map2 = list1.get(0);
				int code = Integer.parseInt(map2.get("statCode").toString());
//				logger.info("----code: " + code);
				if (code == 200){
					newSuccessList.add(failDomain);
				}else {
					newFailList.add(failDomain);
				}

			} catch (Exception e) {
				logger.info("----独角兽查询结果失败：" + e.getMessage());
				e.printStackTrace();
			}
		}

		resMap.put("s",newSuccessList);
		resMap.put("f",newFailList);
		return resMap;
	}
}
