package com.yabo.vo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/8/25 16:29
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DomainInfoVO implements Serializable {
	@JSONField(name = "domain_id")
	private String domainId;
	@JSONField(name = "domain_name")
	private String domainName;
	@JSONField(name = "tags")
	private List<String> tags;
	@JSONField(name = "project_name")
	private List<String> projectName;
	@JSONField(name = "group_name")
	private List<String> groupName;
}
