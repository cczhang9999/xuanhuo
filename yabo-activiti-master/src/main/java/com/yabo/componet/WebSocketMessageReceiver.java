package com.yabo.componet;

import cn.hutool.json.JSONUtil;
import com.yabo.constant.CommonConstants;
import com.yabo.system.service.IRedisMessageReceiver;
import com.yabo.util.WebSocketSupport;
import com.yabo.vo.WsMessageVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.websocket.Session;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @Description: TODO
 * @date 2021/12/29 11:17
 */
@Component
public class WebSocketMessageReceiver implements IRedisMessageReceiver {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public String getChannelName() {
        return CommonConstants.WS_APPROVAL_MSG_TYPE;
    }

    @Override
    public void receiveMsg(String message) {
        logger.info("redis listener message [{}]", message);
        WsMessageVO msg = (WsMessageVO) redisTemplate.getValueSerializer().deserialize(message.getBytes());
        ConcurrentHashMap<Object, Session> sessionPool = WebSocketSupport.getWsSessionManager();

        // 将消息推送到指定的Redis管道
        List<Map.Entry<Object, Session>> sessionUser = sessionPool.entrySet().stream().filter(
                entry -> entry.getKey().toString().startsWith(msg.getToUser() + "_")).collect(Collectors.toList());
        if (!sessionUser.isEmpty()) {
            for (Map.Entry entry : sessionUser) {
                String sessionKey = entry.getKey().toString();
                String[] keys = sessionKey.split("_");
                if (keys != null && keys.length == 2) {
                    msg.setTs(keys[1]);
                    WebSocketSupport.push((Session) entry.getValue(), JSONUtil.toJsonStr(msg));
                } else {
                    logger.error("message [{}] recevier error session not found", JSONUtil.toJsonStr(msg));
                }
            }
        } else {
            logger.info("local session do not exist, ignore redis message [{}]", msg);
        }
    }
}
