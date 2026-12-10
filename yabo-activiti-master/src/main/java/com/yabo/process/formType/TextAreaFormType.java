package com.yabo.process.formType;

import org.activiti.engine.form.AbstractFormType;
import org.springframework.stereotype.Component;

@Component
public class TextAreaFormType extends AbstractFormType {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public String getName() {
		return "textarea";
	}

	public String getMimeType() {
		return "text/plain";
	}
	
	@Override
	public Object convertFormValueToModelValue(String propertyValue) {
		return propertyValue;
	}

	@Override
	public String convertModelValueToFormValue(Object modelValue) {
		return (String) modelValue;
	}

}
