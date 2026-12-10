package com.yabo.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.*;

@Component
public class FailedDomainCallbackUtil {
    public static Logger logger = LoggerFactory.getLogger(FailedDomainCallbackUtil.class);

    @SneakyThrows
    @Async("oaActivityThreadPoolTaskExecutor")
    public void domainCallback(String processInstanceId, List<String> failDomains) {
        Map<String,Object> mapParam = ProcessUtil.getProcessParams(processInstanceId);
        Object domainList = mapParam.get("domainList");
        JSONArray resultArray = JSON.parseArray(domainList.toString());
        List<String> allDomain =new ArrayList<>();
        for(Object result:resultArray){
            JSONArray objArray = JSON.parseArray(result.toString());
            for(Object obj:objArray){
                Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
                if(StringUtils.equals("domainKey",paramForm.get("id").toString())){
                    Object domainContentObject =paramForm.get("value");
                    if(!ObjectUtils.isEmpty(domainContentObject)){
                        allDomain = Arrays.asList(String.valueOf(domainContentObject).trim().split("\\n").clone());
                    }
                }
            }
        }
        //购买成功的域名与全部购买的域名求差集，得到失败的域名
        Map<String,Object> callbackMap = new HashMap<>();
        callbackMap.put("flow_id",processInstanceId);
        callbackMap.put("fail_domains",failDomains);
        callbackMap.put("buy_domains",allDomain);
        boolean replyFlag = true;
        int times = 1;
        while(replyFlag){
            try{
                if(times > 1){
                    Thread.sleep(1000*60*2); //间隔2分钟
                }
                if(times >=3){
                    replyFlag = false;
                }
                logger.info("-------回调参数；{}，i；{}",callbackMap,times);
                String result = CMDBUtil.executeApiRequest("callbackUrl","/v1/clean_log","POST",callbackMap);
                logger.info("-------回调result；{}",result);
                JSONObject resultObject = JSON.parseObject(result);
                if(resultObject.getIntValue("code")  == 0 && StringUtils.equals("ok",resultObject.getString("msg")) ){
                    replyFlag = false;
                }

            } catch (Exception e){
                e.printStackTrace();
            }
            times++;
        }
    }


}