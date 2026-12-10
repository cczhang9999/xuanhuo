package com.yabo.process.listener.domain.buyAndConfigurate;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.exception.BusinessException;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.FormEntity;
import com.yabo.process.listener.domain.buy.DomainBuyUtil;
import com.yabo.process.service.ActLogService;
import com.yabo.process.service.FormService;
import com.yabo.util.*;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.util.*;

public class DomainBuyResultTask{

    public static Logger logger = LoggerFactory.getLogger(DomainBuyResultTask.class);

    public final static String domainAutoBuyConfigResultTask="process:task:domain_auto_buy_config_result_task";
    private final static String domainAutoBuyConfigResultTaskLock="process:task:domain_auto_buy_config_result_task:lock";

    /**
     * 获取任务锁的key
     * @return
     */
    public static String getDomainAutoBuyResultTaskLock(String taskId){
        return  domainAutoBuyConfigResultTaskLock.concat(":").concat(taskId);
    }


    /**
     * 执行自动购买域名查询结果任务
     *  @param taskId            任务id
     * @return 1查询完毕，0查询等待，-1查询异常
     */
    public static int executeTask(String taskId){

        try {
            logger.info("===============域名自动购买结果查询taskId:"+taskId+"=================");

            ProcessEngine processEngine = ApplicationContextUtil.getObject(ProcessEngine.class);
            System.out.println("--------------1");
            Task task = processEngine.getTaskService().createTaskQuery().taskId(taskId).singleResult();
            System.out.println("--------------task: " + task);
            if(ObjectUtils.isEmpty(task)){
                return 1;
            }
            System.out.println("--------------2");
            String processInstanceId=task.getProcessInstanceId();
            String taskDefinitionKey=task.getTaskDefinitionKey();

            String modelKey = task.getProcessDefinitionId().split(":")[0];
            String taskName = task.getName();
            String userName ="流程系统";

            //节点数据
            Map<String,Object> params = null;
            Map<String,Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);

            System.out.println("--------------mapParam："+mapParam);

            Object buyOrderNo = mapParam.get("buyOrderNo");
            boolean buyStatus = false;
            List<String> failDomainList = new ArrayList<>();
            if(ObjectUtils.isEmpty(buyOrderNo)){
                //获取失败节点数据
                params = DomainBuyUtil.getDomainBuyFailResultMap(processInstanceId);
            }else{

                String reusltData = DomainBuyUtil.getDomainBuyResult(String.valueOf(buyOrderNo));

                System.out.println("--------------reusltData: " + reusltData);
                int result = DomainBuyUtil.formatDomainBuyResult(String.valueOf(buyOrderNo),reusltData);
                System.out.println("--------------result: " + result);
                if(result==0){
                    return 0;
                }
                //获取成功节点数据
                params = DomainBuyUtil.getDomainBuySuccessResultMap(reusltData);

                logger.info("******************params："+params);

                List<String> successDomainList = new ArrayList<>();

                List<String> buyFailList = Arrays.asList(String.valueOf(params.get("domainBuyErrorContent")).trim().split(",").clone());
                List<String> nsErrorList = Arrays.asList(String.valueOf(params.get("domainNSErrorContent")).trim().split(",").clone());
                List<String> hostErrorList = Arrays.asList(String.valueOf(params.get("domainHosterErrorContent")).trim().split(",").clone());
                logger.info("-----------buyFailList:" + buyFailList);
                logger.info("-----------nsErrorList:" + nsErrorList);
                logger.info("-----------hostErrorList:" + hostErrorList);

                //获取域名购买内容
                ActLogService actLogService = ApplicationContextUtil.getObject(ActLogService.class);
                List<ActLogEntity> initActLogList = actLogService.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "node3");
                ActLogEntity initActLog = initActLogList.get(0);

                List<Object> detailArr = JSONObject.parseArray(initActLog.getDetail());
                logger.info("-------域名购买结果查询:" + detailArr);

                Map<String, List<String>> domainMap = new HashMap<>();

                for(Object detail:detailArr){
                    Map<String,Object> paramForm = JSON.parseObject(detail.toString(),Map.class);
                    if(StringUtils.equals("domainMap" , (String) paramForm.get("id"))){
                        domainMap = JSON.parseObject(paramForm.get("value").toString(),Map.class);
                        logger.info("------------domainMap:{}",domainMap);

                    }
                }

                for(Map.Entry<String,List<String>> entry:domainMap.entrySet()){
                    boolean  check = true;
                    logger.info("--------------entry:{}",entry);
                    if(buyFailList.contains(entry.getKey()) || nsErrorList.contains(entry.getKey()) || hostErrorList.contains(entry.getKey())){
                        check = false;
                    }

                    logger.info("----------------------check状态："+check);

                    if(check){
                        successDomainList.add(entry.getKey());
                    } else {
                        failDomainList.add(entry.getKey());
                    }
                }

                logger.info("------------------------successDomainList:" + successDomainList);

                //带主机头的域名列表
                List<String> hostDomainList = new ArrayList<>();

                //生成主机头
                for(String domain:successDomainList){
                    List<String> tmpHostDomainList = domainMap.get(domain);
                    for(String hostDomain:tmpHostDomainList){
                        if(!hostDomainList.contains(hostDomain)){
                            hostDomainList.add(hostDomain);
                        }
                    }
                }
                logger.info("------hostDomainList:{}",hostDomainList);
                params.put("hostDomainList",StringUtils.join(hostDomainList,","));
                params.put("checkedDomain",StringUtils.join(successDomainList,","));
                logger.info("------------------------params:" + params);
                if(successDomainList.size() > 0) {
                    buyStatus = true;
                } else {
                    buyStatus = false;
                }
                Object domainNSObject=mapParam.get("domainNS");
                logger.info("-------------------调试CDN-----params:" + params);
                //域名购买成功且配置托管商成功，如果填写了NS,则调用NS接口
                if( buyStatus && !ObjectUtils.isEmpty(domainNSObject)){
                    logger.info("-------------------调试CDN-----调用NS接口:");
                    List<String> listNS = JSON.parseArray(String.valueOf(domainNSObject),String.class);
                    //接入ns
                    String nsUrl = "/v2/bulk_nameservers2/";
                    Map<String,Object> nsParamMap = new HashMap<>();
                    nsParamMap.put("domains",successDomainList);
                    nsParamMap.put("nameservers",listNS);
                    // 发送并配置NS  附加重试机制
                    String nsResult = sendNs(nsUrl, nsParamMap, "", 20);

                    logger.info("----nsResult:{}",nsResult);
                    params.put("remarks",params.get("remarks") + ", " +nsResult);

                    JSONObject nsJsonObject = JSON.parseObject(nsResult);
                    int domainNSSuccessNum = 0;

                    int domainNSErrorNum = 0;

                    List<String> domainNSSuccessList = new ArrayList<>();
                    List<String> domainNSFailList = new ArrayList<>();

                    //成功
                    if(nsJsonObject.getIntValue("code") == 0){

                        JSONArray nsResultArray = JSON.parseArray(nsJsonObject.getString("data"));

                        for(int i=0;i<nsResultArray.size();i++){

                            JSONObject nsJsonObject2 = JSON.parseObject(nsResultArray.get(i).toString());
                            if(nsJsonObject2.getIntValue("code") == 0){
                                domainNSSuccessNum++;
                                domainNSSuccessList.add(nsJsonObject2.getString("domain"));
                            } else {
                                domainNSErrorNum++;
                                domainNSFailList.add(nsJsonObject2.getString("domain"));
                            }

                            logger.info("-------------------nsJsonObject2:{},{}",nsJsonObject2,nsJsonObject2.getString("msg"));

                        }
                    } else if (nsJsonObject.getIntValue("code") == -1){
                        domainNSErrorNum = successDomainList.size();
                    }

                    params.put("domainNSSuccessNum",domainNSSuccessNum);
                    params.put("domainNSErrorNum",domainNSErrorNum);
                    params.put("domainNSErrorContent",StringUtils.join(domainNSFailList,","));

                    List<String> domainSuccessList = new ArrayList<>();
                    for(String domain2:successDomainList){
                        if(domainNSSuccessList.contains(domain2)){
                            domainSuccessList.add(domain2);
                        }

                    }

                    logger.info("------------------------domainSuccessList:" + domainSuccessList);

                    params.put("checkedDomain",StringUtils.join(domainSuccessList,","));
                    params.put("hostDomainList",StringUtils.join(hostDomainList,","));
                    logger.info("------------------------params:" + params);
                    if(domainSuccessList.size() > 0) {
                        buyStatus = true;
                    } else {
                        buyStatus = false;
                    }

                }
                if((int)params.get("domainBuyErrorNum") > 0){ //有购买失败的域名，推送mango
                    /** 推送芒果 begin **/
//                    try{
//                        String msgContent = getMessageContent(params,processInstanceId);
//                        String tc_str = ConfigurationPrestrain.configurations.get("server.task.mongo.bot.chatId");
//                        logger.info("------" + "tc_str" + ":" +tc_str);
//
//                        String[] tc_Array=tc_str.split(",");//可能同时发送消息到多个群中，如果多个群，id用逗号隔开
//                        for(String tc:tc_Array) {
//                            MongoUtil.sendMsg(msgContent, tc, "2");
//                        }
//                        Thread.sleep(1000);
//                    } catch (Exception e) {
//                        logger.error("=====推送芒果 error======", e);
//                    }
                    /** 推送芒果 end **/
                }

            }

            System.out.println("--------------buyStatus: " + buyStatus);


            //获取流程任务节点表单
            FormService formServcie= ApplicationContextUtil.getObject(FormService.class);
            FormEntity formEntity = formServcie.findByModelKeyAndNodeId(modelKey,taskDefinitionKey);
            String configuration=formEntity.getConfiguration();
            JSONArray jsonArray= JSON.parseArray(configuration);

            //拼凑act_log详情内容
            List<Map<String,Object>> detail = new ArrayList<Map<String,Object>>();
            Map<String,Object> status = new HashMap<String,Object>();
            status.put("status",taskName);
            detail.add(status);
            for(Object obj:jsonArray){
                Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
                Object idField = paramForm.get("idField");
                if(ObjectUtils.isEmpty(idField)){
                    continue;
                }
                logger.info("----params.get(\"remarks\")2:{}",params.get("remarks"));
                Map<String,Object> param = new HashMap<String,Object>();
                param.put("id",idField.toString());
                param.put("name",paramForm.get("name"));
                param.put("value",params.get(idField.toString()));
                detail.add(param);
            }

            //获取内容
            ActLogService actLogService2 = ApplicationContextUtil.getObject(ActLogService.class);
            List<ActLogEntity> initActLogList = actLogService2.findByProcessInstanceIdAndTaskDefinitionKeyOrderByOperateTimeDesc(processInstanceId, "sid-F2CE48C5-28AD-4864-B811-28C5976F03E4");
            String actLogId = "";
            if(initActLogList.size() >0 ){
                ActLogEntity initActLog = initActLogList.get(0);
                actLogId = initActLog.getId();
            }

            if (actLogId == ""){
                //提交任务日志
                ActLogEntity actLogEntity= new ActLogEntity();
                actLogEntity.setUserName(userName);
                actLogEntity.setProcessInstanceId(processInstanceId);
                actLogEntity.setTaskDefinitionKey(taskDefinitionKey);
                actLogEntity.setDetail(JSON.toJSONString(detail));
                actLogEntity.setOperateTime(new Date());
                ActLogService actLogService =ApplicationContextUtil.getObject(ActLogService.class);
                actLogService.save(actLogEntity);
            }

            //提交任务节点
            TaskService taskServcie= ApplicationContextUtil.getObject(TaskService.class);
            taskServcie.claim(taskId,userName);
            taskServcie.setVariable(taskId,"buyStatus", buyStatus);
//            params.put("buyStatus",buyStatus);
            taskServcie.complete(taskId,params);
            return 1;
        } catch (BusinessException e) {
            e.printStackTrace();
        }
        logger.info("-----------------------------------return 0");
        return 0;
    }


    private static String getMessageContent(Map<String,Object> vo,String processInstanceId) {
        StringBuilder strBuilder = new StringBuilder();
        strBuilder.append("域名购买失败信息!");
        strBuilder.append("\n");
        strBuilder.append("流程编号：" + processInstanceId);
        strBuilder.append("\n");
        strBuilder.append("购买失败的域名：" + vo.get("domainBuyErrorContent"));
        strBuilder.append("\n");
        strBuilder.append("域名购买失败个数：" + vo.get("domainBuyErrorNum"));
        strBuilder.append("\n");
        strBuilder.append("--------------------------------");
        strBuilder.append("\n");
        return strBuilder.toString();
    }

    /**
     * 发送并配置NS  附加重试机制
     * @param nsUrl
     * @param nsParamMap
     * @param mes
     * @param times
     * @return
     */
    public static String sendNs(String nsUrl,Map<String,Object> nsParamMap,String mes,int times){
        if (times <= 0){
            return mes;
        }
        try {
            String nsResult = CMDBUtil.executeApiRequest("domain2", nsUrl, "POST", nsParamMap);
            JSONObject nsJsonObject = JSON.parseObject(nsResult);
            if (nsJsonObject.getIntValue("code") == -1){
                throw new RuntimeException(nsResult);
            }
            return nsResult;
        } catch (Exception e) {
            //间隔3分钟
            try {

                Thread.sleep(30000);
                String s = sendNs(nsUrl, nsParamMap, e.toString(), times - 1);
                return s;
            } catch (InterruptedException interruptedException) {
                throw new RuntimeException("NS配置调用异常，请管理员检查----------");
            }
        }
    }

}
