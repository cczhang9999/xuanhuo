package com.yabo.process.controller;

import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.util.ResultUtil;
import jodd.util.StringUtil;
import com.yabo.vo.Result;
import org.activiti.editor.language.json.converter.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/domainOnlineStatistics")
public class DomainOnlineStatisticController {
    @Autowired
    private ActLogService actLogService;
    @Autowired
    private ProcessApplyService processApplyService;
    @PostMapping(value = "/collectStatistics")
    public Result collectStatisticsWithDomain(@RequestBody Map<String,String> mapSelect) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        Date selectMonthFirst = simpleDateFormat.parse(mapSelect.get("selectMonthFirstDay"));
        Date selectMonthLast = simpleDateFormat.parse(mapSelect.get("selectMonthLastDay"));
        List<String> procInstIdList = processApplyService.findDomainOnlineProcessInstanceIdByType(selectMonthFirst, selectMonthLast);
        Date lastOperateTime01 = new Date();
        int countDC = 0;
        int countZF = 0;
        int countBIB = 0;


        Map<String, Integer> countOnlineMap = new HashMap<String, Integer>();
        ProcessApplyEntity processApplyEntity = null;
        String groupType = "";
        String processApplyDetail = "";
        // 没找到在时间区间内的procInstId
        if (CollectionUtils.isEmpty(procInstIdList)) {
            return ResultUtil.error(ResponseCodeEnum.NO_VALID_PROCINSTID,"没有符合时间内的procInstId");
        }
        for (String procInstId : procInstIdList) {
            processApplyEntity = processApplyService.findByProcessInstanceId(procInstId);
            //从流程中查找流程结束的状态值
            if (null != processApplyEntity) {
                processApplyDetail = processApplyEntity.getDetail();
            }
            List<Object> listParent = JSONArray.parseArray(processApplyDetail);
            List<Map<String, Object>> listChild = (List<Map<String, Object>>) listParent.get(0);
            for (Map<String, Object> stringObjectMap : listChild) {
                if (null != stringObjectMap.get("children")) {
                    List<List> children = (List) stringObjectMap.get("children");
                    if (!StringUtils.isEmpty(children) && children.size() > 0) {
                        List<Map<String, Object>> childrenlist = children.get(0);
                        for (Map<String, Object> objectMap : childrenlist) {
                            if (objectMap.get("id").equals("domainTagBelong")) {
                                groupType = objectMap.get("label").toString();

                            }
                        }
                    }

                }
            }
            //获取最后一个节点的操作时间
            List<ActLogEntity> actLogs = actLogService.findByProcessInstanceId(procInstId);
            lastOperateTime01 = actLogs.get(actLogs.size()-1).getOperateTime();
            //强制结束或者人为结束，强制结束即为机器结束,不算正常上下线，
            // 人工结束分为正常验收或者驳回，
            // 自动结束为正常结束,FINISH_PROCESS_AUTO
            //最后一个节点的操作时间如果小于当月当前时间，可以筛选出来；超过的算到下个月
            if (lastOperateTime01.compareTo(selectMonthLast) <0 && lastOperateTime01.compareTo(selectMonthFirst)>0 && (processApplyEntity.getProcessStatus().equals(ProcessStatusConstant.FINISH_PROCESS_AUTO) ||
                    processApplyEntity.getProcessStatus().equals(ProcessStatusConstant.FINISH_PROCESS_USER))) {

                    if (StringUtil.equals(groupType, "ZF")) {
                        countZF++;
                        countOnlineMap.put("countZF", countZF);
                    } else if (StringUtil.equals(groupType, "DC")) {
                        countDC++;
                        countOnlineMap.put("countDC", countDC);
                    } else if (StringUtil.equals(groupType, "BIB")) {
                        countBIB++;
                        countOnlineMap.put("countBIB", countBIB);
                    }
            }
        }
        Map<String, Object> map = new HashMap<String, Object>();
        if (null != countOnlineMap.toString() && countOnlineMap.size() !=0 ) {
            map.putAll(countOnlineMap);
            return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
        } else {
            countOnlineMap.put("countZF",0);
            countOnlineMap.put("countDC",0);
            countOnlineMap.put("countBIB",0);
            map.putAll(countOnlineMap);
            return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);
        }
    }
}
