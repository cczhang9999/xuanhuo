package com.yabo.configuration;

import java.util.UUID;

import org.activiti.engine.impl.cfg.IdGenerator;
import org.springframework.stereotype.Component;

@Component
public class UUIDGenerator implements IdGenerator {

	@Override
	public String getNextId() {
		return UUID.randomUUID().toString().replaceAll("-", "");
	}

}
