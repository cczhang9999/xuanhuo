//package com.yabo.configuration;
//
//import java.util.HashMap;
//import java.util.Map;
//
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Component;
//
//import com.xinhoo.sdk.robot.PollingWorkBot;
//import com.xinhoo.sdk.robot.model.Update;
//import com.xinhoo.sdk.robot.subscribe.RobotEvent;
//import com.xinhoo.sdk.robot.util.JsonUtils;
//import com.yabo.util.DateFormateUtil;
//
//import groovy.util.logging.Slf4j;
//
//
//
//@Slf4j
//@Component
//public class MangoPollingWorkBot extends PollingWorkBot {
//
//	    @Override
//	    @Async
//	    public void onApplicationEvent(RobotEvent event) {
//	    //    log.info("...机器人监听到...更新的数据是 {}", event.getMessage());
//	    	
//	        try {
//	            Map<String, String> map = new HashMap<>();
////	            Update update = JsonUtils.jsonToBean(event.getMessage(), Update.class);
//	            Update update = event.getMessage();
//	            /**群组、频道 id */
//	            String chatId = update.getChatId();
//	            /**打卡用户id */
//	            String userId = update.getUserId();
//	            /**机器人id */
//	            String robotId = update.getRobotId();
//	            /**机器人token */
//	            String token = update.getToken();
//	            /**接收到的内容 */
//	            String text = update.getText();
//	            /** 发消息给机器人的途径 1：单聊 2：群里 3：频道 */
//	            Integer chatType = update.getChatType();
//	            /**打卡用户姓名 */
//	            String userName = update.getUserName();
//	            /**打卡时间 */
//	            Long date = update.getDate();
//	            String nowDateStr = DateFormateUtil.getTime();
//
//	            if (null == text || "".equals(text)) {
//	                return;
//	            }
//	            map.put("roomname", chatId);
//	            map.put("type", chatType + "");
//	            map.put("tarUserName", userId);
//	            StringBuilder sendContent = new StringBuilder();
//	            if(null != chatId && !"".equals(chatId)){
//	                sendContent.append("收到群聊来自（").append(userName).append("）").append(nowDateStr)
//	                    .append("，发送的消息：").append(text.replace("/",""));
//	                map.put("text", sendContent.toString());
//	                sendMessage(JsonUtils.mapToJSONObject(map), robotId, token);
//	            } else{
//	                sendContent.append("收到来自（").append(userName).append("）").append(nowDateStr)
//	                        .append("，发送的消息：").append(text.replace("/",""));
//	                map.put("text", sendContent.toString());
//	                sendMessage(JsonUtils.mapToJSONObject(map), robotId, token);
//	            }
//	        } catch (Exception e) {
//	        	
//	          //  log.info("处理打卡出错");
//	           // log.info(e.getMessage());
//	        }
//	    }
//}
