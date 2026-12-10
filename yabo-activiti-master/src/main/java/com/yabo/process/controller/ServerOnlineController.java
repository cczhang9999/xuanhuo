package com.yabo.process.controller;

import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.entity.Record;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import jodd.util.StringUtil;
import org.activiti.editor.language.json.converter.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/serverOnline")
public class ServerOnlineController {
    @Autowired
    private ActLogService actLogService;
    @Autowired
    private ProcessApplyService processApplyService;
    @PostMapping(value = "/collectStatistics")
    public Result collectStatisticsWithServer(@RequestBody Map<String,String> mapSelect) throws ParseException {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
            Date selectMonthFirst = simpleDateFormat.parse(mapSelect.get("selectMonthFirstDay"));
            Date selectMonthLast = simpleDateFormat.parse(mapSelect.get("selectMonthLastDay"));
            //通过type类型获取下线的procInstId
            List<String> procInstIdList = processApplyService.findServerOnlineProcessInstanceIdByType(selectMonthFirst,selectMonthLast);
            Map<String,Object> countServerOnlineMap= new HashMap<String,Object>();
            Date lastOperateTime01 = new Date();


            ProcessApplyEntity processApplyEntity = null;
            String groupType = "";
            String groupTypeEnviroment = "";
            String processApplyDetail = "";
            // 没找到在时间区间内的procInstId
            if (CollectionUtils.isEmpty(procInstIdList)) {
                return ResultUtil.error(ResponseCodeEnum.NO_VALID_PROCINSTID,"没有符合时间内的procInstId");
            }
            List<Record> records = new ArrayList<>();
            List<Record> countRecords = new ArrayList<>();
            for (String procInstId : procInstIdList) {
                processApplyEntity=processApplyService.findByProcessInstanceId(procInstId);
                if (null != processApplyEntity) {
                    processApplyDetail = processApplyEntity.getDetail();
                }
                List<ActLogEntity> actLogs = actLogService.findByProcessInstanceId(procInstId);
                //获取最后一个节点的操作时间
                lastOperateTime01 = actLogs.get(actLogs.size()-1).getOperateTime();
                List<Object> listParent = JSONArray.parseArray(processApplyDetail);
                List<Map<String, Object>> listChild  = (List<Map<String, Object>>)listParent.get(0);
                if (!StringUtils.isEmpty(listChild) && listChild.size() > 0) {
                    for (Map<String, Object> stringObjectMap : listChild) {
                            //获取分组类型
                            if (stringObjectMap.get("name") !=null && stringObjectMap.get("id") !=null) {
                                if (stringObjectMap.get("id").equals("domainTagBelong")) {
                                    groupType = stringObjectMap.get("value").toString();
                                }

                                if (stringObjectMap.get("id").equals("ambience")) {
                                    groupTypeEnviroment = stringObjectMap.get("value").toString();
                                }
                            }

                    }
                }
                if (!"".equals(groupType) && !"".equals(groupTypeEnviroment)) {
                    records.add(new Record(groupType,groupTypeEnviroment));
                }
                // 以groupType 和 groupTypeEnviroment两个关键字进行计数；
                Map<String,Long> countMap = records.stream().collect(Collectors.groupingBy(o -> o.getGroupType() + "_" + o.getEnviroment(),Collectors.counting()));
                countRecords = countMap.keySet().stream().map(key ->{
                    String[] temp = key.split("_");
                    String groupTypeStr = temp[0];
                    String groupTypeEnviromentStr = temp[1];
                    Record record = new Record();
                    record.setGroupType(groupTypeStr);
                    record.setEnviroment(groupTypeEnviromentStr);
                    record.setCount(countMap.get(key).intValue());
                    return record;
                }).collect(Collectors.toList());
        //强制结束或者人为结束，强制结束即为机器结束,不算正常上下线，
        // 人工结束分为正常验收或者驳回，
        // 自动结束为正常结束,FINISH_PROCESS_AUTO
        //最后一个节点的操作时间如果小于当月当前时间，可以筛选出来；超过的算到下个
                }

        Map<String,Object> countWithgroupType = new HashMap<>();
        if (lastOperateTime01.compareTo(selectMonthFirst) >0 && lastOperateTime01.compareTo(selectMonthLast) <0 && (processApplyEntity.getEndType().equals(ProcessStatusConstant.FINISH_PROCESS_AUTO) ||
                processApplyEntity.getEndType().equals(ProcessStatusConstant.FINISH_PROCESS_USER))) {
            countWithgroupType = getCountWithgroupType(countRecords);
        }

        if (countWithgroupType.size() >0 && null != countWithgroupType) {
            return ResultUtil.success(countWithgroupType, ResponseCodeEnum.SUCCESS);
        } else {
            return ResultUtil.success(countWithgroupType,ResponseCodeEnum.EMPTY);
        }
    }

    static Map<String,Object> getCountWithgroupType(List<Record> countRecords) {
        Map<String,Object> countServerOnlineMap = new HashMap<>();
        for (Record record: countRecords) {
            switch (record.getGroupType()) {
                //test 测试环境   dev 开发环境   uat 预发环境    pro生产环境  public公共环境
                case "DC":
                    Map<String, Object> countServerOnDClineMap = new HashMap<>();
                    HashMap<String, Object> stringObjectDCHashMap = new HashMap<>();
                    // 测试环境 test/fat
                    if (StringUtil.equals(record.getEnviroment(), "测试环境") || StringUtil.equals(record.getEnviroment(), "测试")) {
                        stringObjectDCHashMap.put("countDC", record.getCount());
                        countServerOnDClineMap.put(""+"DC_"+record.getEnviroment()+"", stringObjectDCHashMap);
                        //开发环境dev
                    } else if (StringUtil.equals(record.getEnviroment(), "开发环境") || StringUtil.equals(record.getEnviroment(), "开发")) {
                        stringObjectDCHashMap.put("countDC", record.getCount());
                        countServerOnDClineMap.put(""+"DC_"+record.getEnviroment()+"", stringObjectDCHashMap);
                        //uat生产环境
                    } else if (StringUtil.equals(record.getEnviroment(), "预发环境") || StringUtil.equals(record.getEnviroment(), "预发") ) {
                        stringObjectDCHashMap.put("countDC", record.getCount());
                        countServerOnDClineMap.put(""+"DC_"+record.getEnviroment()+"", stringObjectDCHashMap);
                        // pro公共环境
                    } else if (StringUtil.equals(record.getEnviroment(), "生产环境") || StringUtil.equals(record.getEnviroment(), "生产")) {
                        stringObjectDCHashMap.put("countDC", record.getCount());
                        countServerOnDClineMap.put(""+"DC_"+record.getEnviroment()+"", stringObjectDCHashMap);
                        // public
                    } else {
                        stringObjectDCHashMap.put("countDC", record.getCount());
                        countServerOnDClineMap.put(""+"DC_"+record.getEnviroment()+"", stringObjectDCHashMap);
                    }
                    countServerOnlineMap.putAll(countServerOnDClineMap);
                    break;
                case "ZF":
                    Map<String, Object> countServerOnZFlineMap = new HashMap<>();
                    HashMap<String, Object> stringObjectZFHashMap = new HashMap<>();
                    // 测试环境 test/fat
                    if (StringUtil.equals(record.getEnviroment(), "测试环境") || StringUtil.equals(record.getEnviroment(), "测试")) {
                        stringObjectZFHashMap.put("countZF", record.getCount());
                        countServerOnZFlineMap.put(""+"ZF_"+record.getEnviroment()+"", stringObjectZFHashMap);
                        //开发环境dev
                    } else if (StringUtil.equals(record.getEnviroment(), "开发环境") || StringUtil.equals(record.getEnviroment(), "开发")) {
                        stringObjectZFHashMap.put("countZF", record.getCount());
                        countServerOnZFlineMap.put(""+"ZF_"+record.getEnviroment()+"", stringObjectZFHashMap);
                        //uat生产环境
                    } else if (StringUtil.equals(record.getEnviroment(), "预发环境") || StringUtil.equals(record.getEnviroment(), "预发")) {
                        stringObjectZFHashMap.put("countZF", record.getCount());
                        countServerOnZFlineMap.put(""+"ZF_"+record.getEnviroment()+"", stringObjectZFHashMap);
                        // pro公共环境
                    } else if (StringUtil.equals(record.getEnviroment(), "生产环境") || StringUtil.equals(record.getEnviroment(), "生产") ) {
                        stringObjectZFHashMap.put("countZF", record.getCount());
                        countServerOnZFlineMap.put(""+"ZF_"+record.getEnviroment()+"", stringObjectZFHashMap);
                        // public
                    } else {
                        stringObjectZFHashMap.put("countZF", record.getCount());
                        countServerOnZFlineMap.put(""+"ZF_"+record.getEnviroment()+"", stringObjectZFHashMap);
                    }
                    countServerOnlineMap.putAll(countServerOnZFlineMap);
                    break;
                case "BIB":
                case "chainup":
                    Map<String, Object> countServerOnBIBlineMap = new HashMap<>();
                    HashMap<String, Object> stringObjectBIBHashMap = new HashMap<>();
                    // 测试环境 test/fat
                    if (StringUtil.equals(record.getEnviroment(), "测试环境") || StringUtil.equals(record.getEnviroment(), "测试")) {
                        stringObjectBIBHashMap.put("countBIB/chainup", record.getCount());
                        countServerOnBIBlineMap.put(""+"BIB/chainup_"+record.getEnviroment()+"", stringObjectBIBHashMap);
                        //开发环境dev
                    } else if (StringUtil.equals(record.getEnviroment(), "开发环境") || StringUtil.equals(record.getEnviroment(), "开发")) {
                        stringObjectBIBHashMap.put("countBIB/chainup", record.getCount());
                        countServerOnBIBlineMap.put(""+"BIB/chainup_"+record.getEnviroment()+"", stringObjectBIBHashMap);
                        //uat生产环境
                    } else if (StringUtil.equals(record.getEnviroment(), "预发环境") || StringUtil.equals(record.getEnviroment(), "预发")) {
                        stringObjectBIBHashMap.put("countBIB/chainup", record.getCount());
                        countServerOnBIBlineMap.put(""+"BIB/chainup_"+record.getEnviroment()+"", stringObjectBIBHashMap);
                        // pro公共环境
                    } else if (StringUtil.equals(record.getEnviroment(), "生产环境") || StringUtil.equals(record.getEnviroment(), "生产") ) {
                        stringObjectBIBHashMap.put("countBIB/chainup", record.getCount());
                        countServerOnBIBlineMap.put(""+"BIB/chainup_"+record.getEnviroment()+"", stringObjectBIBHashMap);
                        // public
                    } else {
                        stringObjectBIBHashMap.put("countBIB/chainup", record.getCount());
                        countServerOnBIBlineMap.put(""+"BIB/chainup_"+record.getEnviroment()+"", stringObjectBIBHashMap);
                    }
                    countServerOnlineMap.putAll(countServerOnBIBlineMap);
                    break;
                case "CW":
                    Map<String, Object> countServerOnCWlineMap = new HashMap<>();
                    HashMap<String, Object> stringObjectCWHashMap = new HashMap<>();
                    // 测试环境 test/fat
                    if (StringUtil.equals(record.getEnviroment(), "测试环境") || StringUtil.equals(record.getEnviroment(), "测试") ) {
                        stringObjectCWHashMap.put("countCW", record.getCount());
                        countServerOnCWlineMap.put(""+"CW_"+record.getEnviroment()+"", stringObjectCWHashMap);
                        //开发环境dev
                    } else if (StringUtil.equals(record.getEnviroment(), "开发环境") || StringUtil.equals(record.getEnviroment(), "开发") ) {
                        stringObjectCWHashMap.put("countCW", record.getCount());
                        countServerOnCWlineMap.put(""+"CW_"+record.getEnviroment()+"", stringObjectCWHashMap);
                        //uat生产环境
                    } else if (StringUtil.equals(record.getEnviroment(), "预发环境") || StringUtil.equals(record.getEnviroment(), "预发")) {
                        stringObjectCWHashMap.put("countCW", record.getCount());
                        countServerOnCWlineMap.put(""+"CW_"+record.getEnviroment()+"", stringObjectCWHashMap);
                        // pro公共环境
                    } else if (StringUtil.equals(record.getEnviroment(), "生产环境") || StringUtil.equals(record.getEnviroment(), "生产")) {
                        stringObjectCWHashMap.put("countCW", record.getCount());
                        countServerOnCWlineMap.put(""+"CW_"+record.getEnviroment()+"", stringObjectCWHashMap);
                        // public
                    } else {
                        stringObjectCWHashMap.put("countCW", record.getCount());
                        countServerOnCWlineMap.put(""+"CW_"+record.getEnviroment()+"", stringObjectCWHashMap);
                    }
                    countServerOnlineMap.putAll(countServerOnCWlineMap);
                    break;
            }
        }
        return countServerOnlineMap;
    }
}
