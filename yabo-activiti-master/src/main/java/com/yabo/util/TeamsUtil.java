package com.yabo.util;

import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.system.entity.UserEntity;
import org.apache.commons.collections4.map.HashedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.*;
import org.apache.commons.lang3.StringUtils;

/**
 * teams发送工具类
 *
 * @author garrett
 */
@Component
public class TeamsUtil {
    private final Logger logger = LoggerFactory.getLogger(getClass());


    @Async("oaActivityThreadPoolTaskExecutor")
    public String sendMsgAsync(Map<String, Object> msgContent) {
        logger.info("---------------开始推送teams");
        String teamsUrl = ConfigurationPrestrain.configurations.get("teams.url");
        logger.info("---------------------url:{}",teamsUrl);

        Map<String, Object> actionsContent = new HashedMap<>();
        actionsContent.put("type","Action.OpenUrl");
        actionsContent.put("title","View");
        actionsContent.put("url","https://flow.zfit999.com/processMy");
        List<Map<String, Object>> actionsContentsList = new ArrayList<>();
        actionsContentsList.add(actionsContent);

        String processText = (String) msgContent.get("content");
        String[] processTextArr = processText.split("--------------------------表单信息--------------------------");


        String[] textArr = processTextArr[0].split("\\n");
        List<Map<String, Object>> bodyContentsList = new ArrayList<>();
        for(String text:textArr){
            logger.info("-----text；{}",text);
            Map<String, Object> bodyContent = new HashedMap<>();
            bodyContent.put("type","TextBlock");
            bodyContent.put("size","Medium");
            bodyContent.put("weight","Bolder");
            bodyContent.put("text",text);
            bodyContent.put("warp","true");
            bodyContentsList.add(bodyContent);
        }



        //构建需要@的人员
        List<UserEntity> userList = (List<UserEntity>) msgContent.get("userEntitys");//审批人列表



        List<Map<String, Object>> entitiesContentsList = new ArrayList<>();

        for(UserEntity user:userList){
            Map<String, Object> bodyContentTemp = new HashedMap<>();
            if(StringUtils.isNotEmpty(user.getTeams_username()) && StringUtils.isNotEmpty(user.getTeams_id())){
                String text = "<at>" + user.getTeams_username() + "</at>";
                bodyContentTemp.put("type","TextBlock");
                bodyContentTemp.put("size","Medium");
                bodyContentTemp.put("weight","Bolder");
                bodyContentTemp.put("text",text);
                bodyContentTemp.put("warp","true");
                bodyContentsList.add(bodyContentTemp);

                Map<String,Object> mentionedContent = new HashMap<>();
                mentionedContent.put("id",user.getTeams_id());
                mentionedContent.put("name",user.getTeams_username());

                String text2 = "<at>" + user.getTeams_username() + "</at>";
                Map<String, Object> entitiesContent = new HashedMap<>();
                entitiesContent.put("type","mention");
                entitiesContent.put("text",text2);
                entitiesContent.put("mentioned",mentionedContent);
                entitiesContentsList.add(entitiesContent);
            }

        }







        Map<String, Object> msteamsContent = new HashedMap<>();
        msteamsContent.put("entities", entitiesContentsList);

        Map<String, Object> attachmentsContent = new HashedMap<>();
        attachmentsContent.put("actions",actionsContentsList);
        attachmentsContent.put("type","AdaptiveCard");
        attachmentsContent.put("version","1.0");
        attachmentsContent.put("body",bodyContentsList);
        attachmentsContent.put("msteams",msteamsContent);



        Map<String, Object> attachments = new HashedMap<>();
        attachments.put("contentType","application/vnd.microsoft.card.adaptive");
        attachments.put("content",attachmentsContent);
        List<Map<String, Object>> attachmentsList = new ArrayList<>();
        attachmentsList.add(attachments);



        Map<String, Object> paramMap = new HashedMap<>();
        paramMap.put("type","message");
        paramMap.put("attachments",attachmentsList);


        Map<String, String> headers = new HashMap<String, String>();
        logger.info("------paramMap:{}" ,paramMap);
		String result= HttpClientUtils.sendPost(teamsUrl,paramMap,headers);
		if(StringUtils.equals("1",result)){
			logger.info("------推送teams成功:{}" ,result);
		} else{
			logger.info("------推送teams:{}" ,result);
		}
//        System.out.println("---------------------异步发送mango消息 end：" + System.currentTimeMillis());
        return null;
    }


}
