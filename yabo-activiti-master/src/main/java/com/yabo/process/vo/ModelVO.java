package com.yabo.process.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

@Data
@AllArgsConstructor
@ToString
public class ModelVO implements Serializable {

	private String id;
	private String name;
	private String key;
}
