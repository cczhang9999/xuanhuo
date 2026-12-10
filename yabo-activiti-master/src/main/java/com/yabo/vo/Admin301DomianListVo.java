package com.yabo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/8/27 19:24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Admin301DomianListVo implements Serializable {
	private List<Admin301DomianVo> list;
}
