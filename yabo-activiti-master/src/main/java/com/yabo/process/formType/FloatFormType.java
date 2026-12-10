package com.yabo.process.formType;

import org.activiti.engine.form.AbstractFormType;
import org.springframework.stereotype.Component;

@Component
public class FloatFormType extends AbstractFormType {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public String getName() {
		return "float";
	}

	public String getMimeType() {
	    return "plain/text";
	  }
	
	@Override
	public Object convertFormValueToModelValue(String propertyValue) {
		if (propertyValue==null || "".equals(propertyValue)) {
	      return null;
	    }
	    return new Float(propertyValue);
	}

	@Override
	public String convertModelValueToFormValue(Object modelValue) {
		if (modelValue==null) {
	      return null;
	    }
	    return modelValue.toString();
	}

}
