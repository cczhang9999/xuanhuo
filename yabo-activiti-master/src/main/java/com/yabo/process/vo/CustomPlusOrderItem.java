package com.yabo.process.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/9/16 9:36
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CustomPlusOrderItem implements Serializable {
	private String column;
	private boolean asc = true;
}
