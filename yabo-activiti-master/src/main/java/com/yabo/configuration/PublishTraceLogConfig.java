package com.yabo.configuration;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * SOP-37：从配置 publish.trace.log-index 读取玄火追踪日志索引名。
 */
@Component
public class PublishTraceLogConfig {

	private static final String DEFAULT = "tracing-xuanhuo-publish";

	private static volatile String logPrefix = "[" + DEFAULT + "]";

	@Value("${publish.trace.log-index:" + DEFAULT + "}")
	public void setLogIndex(String logIndex) {
		String index = StringUtils.isBlank(logIndex) ? DEFAULT : logIndex.trim();
		logPrefix = "[" + index + "]";
	}

	public static String logPrefix() {
		return logPrefix;
	}
}
