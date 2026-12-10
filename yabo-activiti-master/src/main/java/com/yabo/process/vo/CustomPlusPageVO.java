package com.yabo.process.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/9/16 9:35
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CustomPlusPageVO<T> {
	private List<T> records;
	private long total;
	private long size;
	private long pages;
	private long current;
	private List<CustomPlusOrderItem> orders;
}
