package com.yabo.process.listener.onlineCmdb.buy;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;


/**
 * 混合云自动部署工具类
 */
public class OnlineCmdbUtil {

    public static Logger logger = LoggerFactory.getLogger(OnlineCmdbUtil.class);



    /**
     * 服务器部署成功结果
     * @param result  接口结果数据
     */
    public static  Map<String,Object> getServerOnlineSuccessResultMap(String result){
        int hostSuccessCount = 0;//创建成功主机数量
        int hostFailCount = 0;//创建失败主机数量
        List<List<Map<String, String>>> childrenList = new ArrayList<List<Map<String, String>>>();
        List<Map<String, String>> hostSuccessList = new ArrayList<Map<String, String>>();
        JSONObject jsonObject = JSON.parseObject(result);
        JSONArray jsonArray = JSON.parseArray(jsonObject.getString("result"));


        if (jsonObject.getIntValue("code") == 200) {
            for(Object obj:jsonArray){
                Map<String,Object> paramForm = JSON.parseObject(obj.toString(),Map.class);
                logger.info("------paramForm：" + paramForm.get("state"));
                String state = paramForm.get("state").toString();
                if(StringUtils.equals(state,"success")) {
                    List<Map<String, Object>> instancesList =  (List<Map<String, Object>>) paramForm.get("instances");
                    logger.info("------instancesList.size：" + instancesList.size());
                    hostSuccessCount += instancesList.size();
                    for (int i = 0; i < instancesList.size(); i++) {
                        Map<String,String> hostSuccess =  new HashMap<>();
                        Map<String,String> hostSuccess2 =  new HashMap<>();
                        logger.info("------instances：" + instancesList.get(i));
                        Map<String,Object> instancesMap = JSON.parseObject(instancesList.get(i).toString(),Map.class);
                        String hostName = instancesMap.get("name").toString();
                        String publicIp = instancesMap.get("public_ip").toString();
                        hostSuccess.put("id","domainName");
                        hostSuccess.put("name","主机名");
                        hostSuccess.put("value",hostName);
                        hostSuccessList.add(hostSuccess);
                        hostSuccess2.put("id","domainOuterIP");
                        hostSuccess2.put("name","公网ip");
                        hostSuccess2.put("value",publicIp);
                        hostSuccessList.add(hostSuccess2);
                        childrenList.add(hostSuccessList);
                    }

                }
                if(StringUtils.equals(state,"fail")) {
                    hostFailCount++;
                }
            }

        } else if (jsonObject.getIntValue("code") == 400) { //不存在关联流程(查询流程号错误)，直接当成失败处理

        } else{ //调用接口返回数据异常，最多查询3次

        }
        Map<String,Object>  map = new HashMap<String,Object>();
        map.put("hostSuccessCount",hostSuccessCount);
        map.put("hostFailCount",hostFailCount);
        map.put("hostSuccessList",hostSuccessList);
        map.put("children",childrenList);
        return map;
    }
}
