package com.yabo.vo;


import lombok.AllArgsConstructor;
import lombok.Data;

import lombok.ToString;

import java.io.Serializable;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/8/27 19:24
 */
@Data
@AllArgsConstructor
@ToString
public class Admin301DomianVo implements Serializable {
	private Long id;
	private String host;
	private String redirect;
	private String redirectmobile;
	private Integer type;
	public Admin301DomianVo() {
	}
}
