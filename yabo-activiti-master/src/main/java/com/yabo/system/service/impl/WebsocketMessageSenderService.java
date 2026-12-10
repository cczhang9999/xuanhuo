package com.yabo.system.service.impl;

import cn.hutool.json.JSONUtil;
import com.yabo.constant.CommonConstants;
import com.yabo.util.WebSocketSupport;
import com.yabo.vo.WsMessageVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.websocket.Session;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @Description: TODO
 */
@Service
public class WebsocketMessageSenderService {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private RedisTemplate redisTemplate;

    public void sendToUser(String userId, WsMessageVO msg) {
        ConcurrentHashMap<Object, Session> sessionPool = WebSocketSupport.getWsSessionManager();

        // 将消息推送到指定的Redis管道
        List<Map.Entry<Object, Session>> sessionUser = sessionPool.entrySet().stream().filter(
                entry -> entry.getKey().toString().startsWith(userId + "_")).collect(Collectors.toList());
        if (sessionUser != null && sessionUser.size() > 0) {
            for (Map.Entry entry : sessionUser) {
                String sessionKey = entry.getKey().toString();
                String[] keys = sessionKey.split("_");
                if (keys != null && keys.length == 2) {
                    msg.setTs(keys[1]);
//                    logger.info("push msg【{}】 to user【{}】 ts 【{}】", msg, keys[0], keys[1]);
                    WebSocketSupport.push((Session) entry.getValue(), JSONUtil.toJsonStr(msg));
                } else {
                    logger.error("message [{}] push to user session not found", JSONUtil.toJsonStr(msg));
                }
            }
        } else {
//            logger.info("push msg to redis [{}]", JSONUtil.toJsonStr(msg));
            redisTemplate.convertAndSend(CommonConstants.WS_APPROVAL_MSG_TYPE, msg);
        }
    }
}
