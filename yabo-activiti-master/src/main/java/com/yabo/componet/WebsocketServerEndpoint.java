package com.yabo.componet;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.configuration.SpringConfigurator;
import com.yabo.constant.CommonConstants;
import com.yabo.exception.TokenInvalidateException;
import com.yabo.process.entity.SubSysSyncDataWsBean;
import com.yabo.util.JwtUtil;
import com.yabo.util.WebSocketSupport;
import com.yabo.vo.WsMessageVO;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.utils.URIBuilder;
import org.apache.tomcat.websocket.WsWebSocketContainer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
/**
 * @Description: TODO
 */
@ServerEndpoint(value = "/ws", configurator = SpringConfigurator.class)
@Component
@Slf4j
public class WebsocketServerEndpoint {

	@Value("${ws.scheme}")
	private String wsScheme;

	@OnOpen
	public void onOpen(Session session) {
		// 先鉴权，如果鉴权通过则存储WebsocketSession，否则关闭连接，这里省略了鉴权的代码
		// WebSocketSupport.storageSession(session);
		// session.setMaxIdleTimeout(60000); // 可以设置session最大空闲时间
//		log.info("session open. ID:" + session.getId());
	}

	/**
	 * 连接关闭调用的方法
	 */
	@OnClose
	public void onClose(Session session) {
		WebSocketSupport.releaseSession(session);
//		log.info("session close. ID:" + session.getId());
	}

	/**
	 * 收到客户端消息后调用的方法
	 */
	@OnMessage
	public void onMessage(String message, Session session) throws DeploymentException, IOException, URISyntaxException {
		JSON obj = JSONUtil.parse(message);
		String token = obj.getByPath("Auth-Token").toString();
		Object thirdUrlObj = obj.getByPath("thirdUrl");
//		log.info("ws-thirdUrl: " + thirdUrlObj + ", session open. ID: " + session.getId());
		Claims claims = JwtUtil.verifyJwt(token);
		Map<?, ?> userData = (Map<?, ?>) claims.get("data");
		String userId = String.valueOf(userData.get("user_id"));
//		log.info("ws userId : " + userId);
		if (StrUtil.isNotEmpty(userId)) {
			if(thirdUrlObj != null){
				String thirdWs = thirdUrlObj.toString();
				log.info("ws thirdUrlObj :" + thirdUrlObj);
				String paramMap = obj.getByPath("paramMap").toString();
				log.info("ws paramMap :" + paramMap);
				String code = obj.getByPath("code").toString();
				log.info("ws code :" + code);
//				String scheme = obj.getByPath("scheme").toString();
				String sessionKey = userId + "_" + thirdWs;
				log.info("ws sessionKey :" + sessionKey);
				WebSocketSupport.storageSession(sessionKey, session);

				//TODO 连接子系统WS
				String host = ConfigurationPrestrain.configurations.get(code).split("://")[1];
				log.info("ws host :" + host);
				URI path = new URIBuilder().setScheme("ws").setHost(host).setPath(thirdWs).build();
				Session subSession = new WsWebSocketContainer().connectToServer(new SubSysSyncDataWsBean(sessionKey), path);
				subSession.getBasicRemote().sendText(paramMap);
			}else{
				String ts = obj.getByPath("ts").toString();
				String sessionKey = userId + "_" + ts;
//				log.info("ws sessionKey :" + sessionKey);
				WebSocketSupport.storageSession(sessionKey, session);
			}
		} else {
			log.error("ws connect error for TokenInvalidateException");
			throw new TokenInvalidateException("无法获取当前登录用户信息！");
		}
//		log.info("get client msg. ID:" + session.getId() + ". msg:" + message);
	}

	/**
	 * 发生错误时调用
	 */
	@OnError
	public void onError(Session session, Throwable error) {
//		log.error("websocket异常断开,sessionId:{}",session.getId());
	}
}
