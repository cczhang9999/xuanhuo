package com.yabo.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.yabo.constant.CommonConstants;
import com.yabo.exception.TokenInvalidateException;
import com.yabo.vo.WsMessageVO;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;

import javax.websocket.Session;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Description: TODO
 */
@Slf4j
public class WebSocketSupport {
	private static final WsSessionManager sessionManager = new WsSessionManager();

	private WebSocketSupport() {
	}

	public static ConcurrentHashMap<Object, Session> getWsSessionManager() {
		return sessionManager.sessionPool;
	}

	/**
	 * 尝试向客户端推送消息
	 *
	 * @param msgDTO
	 */
	public static void tryPush(WsMessageVO msgDTO) {
		if (msgDTO == null) {
			return;
		}
//		log.info("recevie message [{}]", JSONUtil.toJsonStr(msgDTO));
		Collection<Session> sessions = sessionManager.sessionPool.values();
		for (Session session : sessions) {
			if (session.isOpen()) {
				push(session, JSONUtil.toJsonStr(msgDTO));
			} else {
				log.info("session closed :{}", session.getId());
			}
		}
	}

	public static void push(Session session, String message) {
		try {
			session.getBasicRemote().sendText(message);
		} catch (IOException e) {
			log.error("send message:[{}] error,for [{}]", message, e.getMessage());
		}
	}

	public static void storageSession(String sessionKey, Session session) {
		sessionManager.save(sessionKey, session);
	}

	public static void storageSession(Session session) {
		Map<String, List<String>> requestParameterMap = session.getRequestParameterMap();
		log.info("request ws param [{}]", JSONUtil.toJsonStr(requestParameterMap));
		//Map<String, List<String>> requestParameterMap = session.getRequestParameterMap();
		//if (!StrUtil.isEmpty(querystring)) {
		if (requestParameterMap != null && requestParameterMap.get("userId") != null) {
			//Map<String, String> param = QueryStringUtil.parse(querystring);
			String userId = requestParameterMap.get("userId").get(0);
			//Claims claims = JwtUtil.verifyJwt(token);
			//Map<?, ?> userData = (Map<?, ?>) claims.get("data");
			//String userId = String.valueOf(userData.get("user_id"));
			if (StrUtil.isNotEmpty(userId)) {
				sessionManager.save(userId, session);
			} else {
				log.error("ws connect error for TokenInvalidateException");
				throw new TokenInvalidateException("无法获取当前登录用户信息！");
			}
		}
	}

	public static Session getSession(String userId) {
		return sessionManager.get(userId);
	}

	public static void releaseSession(String userId) {
		sessionManager.releaseSession(userId);
	}

	public static void releaseSession(Session session) {

		sessionManager.releaseSession(session.getId());
	}

	public static String getUserId(Map<String, String> param) {
		String token = param.get(CommonConstants.AUTH_TOKEN);
		Claims claims = JwtUtil.verifyJwt(token);
		Map<?, ?> userData = (Map<?, ?>) claims.get("data");
		return String.valueOf(userData.get("user_id"));
	}

	private static class WsSessionManager {

		final ConcurrentHashMap<Object, Session> sessionPool = new ConcurrentHashMap<>();

		void save(Object key, Session session) {

			sessionPool.put(key, session);
		}

		Session get(String key) {
			return sessionPool.get(key);
		}

		boolean haveSession(String key) {
			return sessionPool.containsKey(key);
		}

		void releaseSession(String key) {
			try {
				Set<Map.Entry<Object, Session>> entrySet = sessionPool.entrySet();
				for (Map.Entry<Object, Session> entry : entrySet) {
					if (entry.getValue().getId().equals(key)) {
						sessionPool.remove(entry.getKey());
						if (entry.getValue().isOpen()) {
							entry.getValue().close();
						}
					}
				}

			} catch (IOException e) {
				log.error("error on close websocket session for {}", e.getMessage());
			}
		}

	}
}
