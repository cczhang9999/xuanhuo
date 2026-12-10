package com.yabo.process.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/9/14 10:54
 */
@Data
@AllArgsConstructor
@ToString
public class ConsoleLogVO implements Serializable {
	private String consoleLog;
	private Boolean hasMoreData;
	private Integer currentBufferSize;
}
