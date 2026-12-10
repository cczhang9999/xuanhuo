package com.yabo.util;

import com.yabo.configuration.ConfigurationPrestrain;
import org.apache.http.HttpEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.File;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 芒果消息发送工具类
 *
 * @author garrett
 */
@Component
public class MongoUtil {

    private final static String url = ConfigurationPrestrain.configurations.get("mongo.notify.url");
    private final static String docUrl = ConfigurationPrestrain.configurations.get("mongo.notify.document.url");
    private final static String imgUrl = ConfigurationPrestrain.configurations.get("mongo.notify.image.url");

    /**
     * 发送群消息
     *
     * @param text   发送文本
     * @param target 发送目标
     */
    public static String sendMsg(String text, String target, String chatType) {
        //任务审批完成后通知下一节点人
        Map<String, Object> formparams = new HashMap<String, Object>();
        formparams.put("targetname", target);
        formparams.put("text", text);
        formparams.put("chatType", chatType);
        formparams.put("model", "1");
        //芒果发送消息
        try {
            String mongoResult = HttpClientUtil.sendPost(url, formparams);
            return mongoResult;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    @Async("oaActivityThreadPoolTaskExecutor")
    public String sendMsgAsync(String text, String target, String chatType) {
        //任务审批完成后通知下一节点人
        Map<String, Object> formparams = new HashMap<String, Object>();
        formparams.put("targetname", target);
        formparams.put("text", text);
        formparams.put("chatType", chatType);
        formparams.put("model", "1");
        //芒果发送消息
        try {
            System.out.println("------------url:"+ConfigurationPrestrain.configurations.get("mongo.notify.url"));
            System.out.println("------------formparams:"+formparams);
            String mongoResult = HttpClientUtil.sendPost(ConfigurationPrestrain.configurations.get("mongo.notify.url"), formparams);
            return mongoResult;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 发送群消息
     *
     * @param text   发送文本
     * @param target 发送目标
     */
    public static String sendDoc(String filePath, String target, String chatType) {
        //任务审批完成后通知下一节点人
        MultipartEntityBuilder entityBuilder = MultipartEntityBuilder.create();
        File file = new File(filePath);
        entityBuilder.addBinaryBody("document", file);
        entityBuilder.addTextBody("targetname", target);
        entityBuilder.addTextBody("chatType", chatType);
        entityBuilder.addTextBody("model", "1");
        entityBuilder.addTextBody("caption", ".");
        HttpEntity entity = entityBuilder.build();

        //芒果发送消息
        try {
            String mongoResult = HttpClientUtil.sendFilePost(docUrl, entity);
            return mongoResult;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 发送群消息
     *
     * @param text   发送文本
     * @param target 发送目标
     */
    @Async("oaActivityThreadPoolTaskExecutor")
    public String sendDocAsync(String filePath, String target, String chatType) {
        //任务审批完成后通知下一节点人
        MultipartEntityBuilder entityBuilder = MultipartEntityBuilder.create();
        File file = new File(filePath);
        entityBuilder.addBinaryBody("document", file);
        entityBuilder.addTextBody("targetname", target);
        entityBuilder.addTextBody("chatType", chatType);
        entityBuilder.addTextBody("model", "1");
        entityBuilder.addTextBody("caption", ".");
        HttpEntity entity = entityBuilder.build();

        //芒果发送消息
        try {
            String mongoResult = HttpClientUtil.sendFilePost(ConfigurationPrestrain.configurations.get("mongo.notify.document.url"), entity);
            return mongoResult;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 发送群消息
     *
     * @param text   发送图片
     * @param target 发送目标
     */
    public static String sendPic(String filePath, String target, String chatType) {
        //任务审批完成后通知下一节点人
        MultipartEntityBuilder entityBuilder = MultipartEntityBuilder.create();
        File file = new File(filePath);
        entityBuilder.addBinaryBody("document", file);
        entityBuilder.addTextBody("targetname", target);
        entityBuilder.addTextBody("chatType", chatType);
        entityBuilder.addTextBody("model", "1");
        entityBuilder.addTextBody("caption", ".");
        HttpEntity entity = entityBuilder.build();

        //芒果发送消息
        try {
            String mongoResult = HttpClientUtil.sendFilePost(imgUrl, entity);
            return mongoResult;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 发送群消息
     *
     * @param text   发送图片
     * @param target 发送目标
     */
    @Async("oaActivityThreadPoolTaskExecutor")
    public String sendPicAsync(String filePath, String target, String chatType) {
        //任务审批完成后通知下一节点人
        MultipartEntityBuilder entityBuilder = MultipartEntityBuilder.create();
        File file = new File(filePath);
        entityBuilder.addBinaryBody("document", file);
        entityBuilder.addTextBody("targetname", target);
        entityBuilder.addTextBody("chatType", chatType);
        entityBuilder.addTextBody("model", "1");
        entityBuilder.addTextBody("caption", ".");
        HttpEntity entity = entityBuilder.build();

        //芒果发送消息
        try {
            String mongoResult = HttpClientUtil.sendFilePost(ConfigurationPrestrain.configurations.get("mongo.notify.image.url"), entity);
            return mongoResult;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 自定义发送群消息，带按钮的
     *
     * @param text   发送文本
     * @param target 发送目标
     */
    public static String sendMsgButton(String text, String target, String chatType) {
        //任务审批完成后通知下一节点人
        Map<String, String> formparams = new LinkedHashMap<String, String>();
        formparams.put("appId", "14815678");
        formparams.put("body", "didi test :老黄发起请假审批，请假时间：2021-3-8 上午至2021-3-8下午，共一天，当前状态：未审批");
        formparams.put("chatType", "2");
        formparams.put("extid", "ddddafsdafsdafdsafdsafdsafdsafdsa");//业务定义的事件ID
        formparams.put("msgLv", "1");
        formparams.put("msgtype", "7");
        formparams.put("receiver", target);//目标群id
        formparams.put("robotId", "cod_60005858");//机器人id
        formparams.put("robotToken", System.getenv().getOrDefault("MANGO_ROBOT_TOKEN", ""));//机器人token
        formparams.put("sign", "dc094cc4b9fbe66c1de59c916eaf9399e37bbee3");
        formparams.put("title", "请假审批");
        StringBuilder toSign = new StringBuilder();
        for (String key : formparams.keySet()) {//keySet获取map集合key的集合  然后在遍历key即可
            String value = formparams.get(key).toString();//
            toSign.append(key.toLowerCase());
            toSign.append("=");
            toSign.append(value.toLowerCase());
            toSign.append("&");
        }
        toSign.deleteCharAt(toSign.length() - 1);
        return null;
    }

    /**
     * @return
     * @Comment SHA1实现
     * @Author haaland
     * @Date 2021年4月13日 下午3:30:36
     */
    public static String shaEncode(String inStr) {
        MessageDigest digest = null;
        try {
            digest = MessageDigest.getInstance("SHA-1");
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        digest.update(inStr.getBytes());
        byte messageDigest[] = digest.digest();
        StringBuffer hexString = new StringBuffer();

        for (int i = 0; i < messageDigest.length; i++) {
            String shaHex = Integer.toHexString(messageDigest[i] & 0xFF);
            if (shaHex.length() < 2) {
                hexString.append(0);
            }
            hexString.append(shaHex);
        }
        String resign = hexString.toString().toLowerCase();

        return resign;
    }



    @Async("oaActivityThreadPoolTaskExecutor")
    public String sendIdcMsgAsync(String text, int target, int robotId, String robotToken) {
        Map<String, Object> map = new HashMap<>();
        map.put("user_id", robotId);    //机器人userid
        map.put("token", robotToken);    //机器人Token
        map.put("targetname",target );      //芒果群id
        map.put("uat_robot_key", System.getenv().getOrDefault("MANGO_UAT_ROBOT_KEY", ""));    //不然会拦截
        map.put("text",text);        //发送内容
        //芒果发送消息
        try {
            //https://trobot.ymtio.com/api/robot/user{userId}:{token}/sendmessage_v2
            String mongoResult = HttpClientUtil.sendPost(ConfigurationPrestrain.configurations.get("idc.mongo.notify.url") + robotId + ":" + robotToken + "/sendmessage_v2", map);
            return mongoResult;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
