package com.yabo.process.vo;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/6/10 11:40
 */

public class FlowElementExtendVO {
	protected String name;
	@ApiModelProperty(name = "节点配置统计标记", value = "节点配置统计标记")
	private boolean statisticAssign;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	private String id;
	public boolean isStatisticAssign() {
		return statisticAssign;
	}
	public void setStatisticAssign(boolean statisticAssign) {
		this.statisticAssign = statisticAssign;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}