package com.yabo.process.listener.thirdParty;

import java.util.List;
import java.util.Map;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.system.service.OuterMailService;
import com.yabo.util.ApplicationContextUtil;

public class SanFangChangGuanMailContentListener implements ExecutionListener {
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public void notify(DelegateExecution execution) throws Exception {
		OuterMailService outerMailService = ApplicationContextUtil.getObject(OuterMailService.class);
		VariableInstance template = execution.getVariableInstance("template");//邮件模板
		if(template==null) {
			return ;
		}
		String tempStr = template.getTextValue();
		logger.info(tempStr);
		if(StringUtils.isNotBlank(tempStr)) {
			JSONArray arr = JSON.parseArray(tempStr);
			arr.parallelStream().forEach(obj->{
				@SuppressWarnings("unchecked")
				List<Map<String, Object>> mailObj = (List<Map<String, Object>>)obj;
				String[] to = null;
				String[] cc = null;
				String subject = null;
				String content = null;
				for(Map<String, Object> map: mailObj) {
					if("recipient".equals(map.get("id"))) {
						to = String.valueOf(map.get("value")).split(",");
					}
					if("cc".equals(map.get("id")) && map.get("value")!=null) {
						cc = String.valueOf(map.get("value")).split(",");
					}
					if("mailTitle".equals(map.get("id"))) {
						subject = String.valueOf(map.get("value"));
					}
					if("mailContent".equals(map.get("id"))) {
						content = String.valueOf(map.get("value"));
					}
				}
				if(cc==null) {
					outerMailService.sendSimpleMail(to, subject, content);
				}else {
					outerMailService.sendSimpleMail(to, subject, content, cc);
				}
				
			});
		}
	}
}
