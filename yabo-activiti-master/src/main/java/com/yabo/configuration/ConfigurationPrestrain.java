package com.yabo.configuration;


import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.service.ConfigurationService;

@Component
public class ConfigurationPrestrain {
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	@Autowired
	private ConfigurationService configurationService;
	
	public static Map<String, String> configurations = new ConcurrentHashMap<String, String>();
	
	@PostConstruct
	public void init() {
		configurations.clear();
		List<ConfigurationEntity> configs = configurationService.getAll();
		configs.parallelStream().forEach(conf->{
			configurations.put(conf.getCode(), conf.getValue());
		});
//		for (String key : configurations.keySet()){
////			logger.info("------" + key + ":" + configurations.get(key));
//		}
		logger.info("加载完成");
	}
	
	@PreDestroy
    public void destroy(){
        System.out.println("系统运行结束");
    }
}
