package com.yabo.beans.propertyeditors;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

public class CustomLocalDateEditor extends PropertyEditorSupport {
	private final String format;
	private final boolean allowEmpty;
	private final int exactDateLength;
	
	public CustomLocalDateEditor(String format) {
		this.format = format;
		this.allowEmpty = false;
		this.exactDateLength = -1;
	}

	public CustomLocalDateEditor(String format, boolean allowEmpty) {
		this.format = format;
		this.allowEmpty = allowEmpty;
		this.exactDateLength = -1;
	}

	public CustomLocalDateEditor(String format, boolean allowEmpty, int exactDateLength) {
		this.format = format;
		this.allowEmpty = allowEmpty;
		this.exactDateLength = exactDateLength;
	}

	@Override
	public String getAsText() {
		final LocalDate localDateTime = (LocalDate) getValue();
		if (localDateTime == null) {
			return "";
		}
		return localDateTime.toString();
	}

	@Override
	public void setAsText(@Nullable String text) throws IllegalArgumentException {
		if (this.allowEmpty && !StringUtils.hasText(text)) {
			// Treat empty String as null value.
			setValue(null);
		} else if (text != null && this.exactDateLength >= 0 && text.length() != this.exactDateLength) {
			throw new IllegalArgumentException("Could not parse date: it is not exactly" + this.exactDateLength + "characters long");
		} else {
			if (text != null) {
				setValue(LocalDate.parse(text, DateTimeFormatter.ofPattern(format)));// 以什么格式解析
			}
		}
	}
}
