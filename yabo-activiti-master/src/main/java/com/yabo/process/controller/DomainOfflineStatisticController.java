package com.yabo.process.controller;

import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import org.activiti.editor.language.json.converter.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
@RestController
@RequestMapping("/domainOfflineStatistics")
public class DomainOfflineStatisticController {
    @Autowired
    private ActLogService actLogService;
    @Autowired
    private ProcessApplyService processApplyService;
    @PostMapping(value = "/collectStatistics")
    public Result collectStatisticsWithDomain(@RequestBody Map<String,String> mapSelect) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        Date selectMonthFirst = simpleDateFormat.parse(mapSelect.get("selectMonthFirstDay"));
        Date selectMonthLast = simpleDateFormat.parse(mapSelect.get("selectMonthLastDay"));

        // 通过type类型获取下线的procInstId
        List<String> procInstIdList = processApplyService.findDomainOfflineProcessInstanceIdByType(selectMonthFirst, selectMonthLast);
        int countZF = 0;
        int countDC = 0;
        int countBIB = 0;
        Map<String,Integer> countOfflineMap= new HashMap<String,Integer>();
        Date lastOperateTime01 = new Date();
        ProcessApplyEntity processApplyEntity = null;
        String groupType = "";
        String processApplyDetail = "";
        // 没找到在时间区间内的procInstId
        if (CollectionUtils.isEmpty(procInstIdList)) {
            return ResultUtil.error(ResponseCodeEnum.NO_VALID_PROCINSTID,"没有符合时间内的procInstId");
        }
        for (String procInstId : procInstIdList) {
            List<ActLogEntity> actLogs=getActLogs(procInstId, actLogService);
            processApplyEntity=processApplyService.findByProcessInstanceId(procInstId);
            //从流程中查找流程结束的状态值
            if (null != processApplyEntity) {
                processApplyDetail = processApplyEntity.getDetail();
            }
            List<Object> listParent = JSONArray.parseArray(processApplyDetail);

            //获取最后一个节点的操作时间
            lastOperateTime01 = actLogs.get(actLogs.size()-1).getOperateTime();
                    //获取域名下线分组参数
            List<Map<String, Object>> listChild = (List<Map<String, Object>>) listParent.get(0);
                if (listChild.get(0).get("status").equals("申请详情")) {
                    for (int i = 1 ;i <= listChild.size()-1;i++) {
                    if (listChild.get(i).get("id").equals("domainTagBelong")) {
                        groupType = listChild.get(i).get("value").toString();
                    }
                }
                }


            //强制结束或者人为结束，强制结束即为机器结束,不算正常上下线，
            // 人工结束分为正常验收或者驳回，
            // 自动结束为正常结束,FINISH_PROCESS_AUTO
            //最后一个节点的操作时间如果小于当月当前时间，可以筛选出来；超过的算到下个月
            if (lastOperateTime01.compareTo(selectMonthLast) <0 && lastOperateTime01.compareTo(selectMonthFirst)>0 && (processApplyEntity.getProcessStatus().equals(ProcessStatusConstant.FINISH_PROCESS_AUTO) ||
                    processApplyEntity.getProcessStatus().equals(ProcessStatusConstant.FINISH_PROCESS_USER))) {
                    switch(groupType){
                        case "DC":
                            countDC++;
                            countOfflineMap.put("countDC", countDC);
                            break;
                        case "ZF":
                            countZF++;
                            countOfflineMap.put("countZF",countZF);
                            break;
                        case "BIB":
                            countBIB++;
                            countOfflineMap.put("countBIB",countBIB);
                            break;
                    }
                }

        }
        Map<String, Object> map = new HashMap<String, Object>();
        if (countOfflineMap.size() !=0 && null != countOfflineMap.toString()) {
            map.putAll(countOfflineMap);
        } else {
            countOfflineMap.put("countZF",0);
            countOfflineMap.put("countDC",0);
            countOfflineMap.put("countBIB",0);
            map.putAll(countOfflineMap);
        }
        return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
    }


    private List<ActLogEntity> getActLogs(String procInstId, ActLogService actLogService) {
        ActLogEntity exAct = new ActLogEntity();
        exAct.setProcessInstanceId(procInstId);
        Example<ActLogEntity> example = Example.of(exAct);
        Sort sort = Sort.by("operateTime").ascending();
        List<ActLogEntity> actLogs = actLogService.findAll(example, sort);
        return actLogs;
    }
}
