package com.yabo.process.pagemodel;

import com.yabo.process.vo.FlowElementExtendVO;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class PageModel {
	private String id;
	private String name;
	private String key;
	private String category;
	private Date createTime;
	private Date lastUpdateTime;
	private Integer version;
	private String metaInfo;
	private String deploymentId;
	private String tenantId;
	private boolean hasEditorSource;
	private boolean hasEditorSourceExtra;
	private String png;
	@ApiModelProperty(name = "主流程节点集合", value = "节点集合")
	private List<FlowElementExtendVO> mainFlowElements;
	@ApiModelProperty(name = "子流程节点集合", value = "节点集合")
	private List<FlowElementExtendVO> subFlowElements;

	public Map<String, List<FlowElementExtendVO>> getSubNodes() {
		return subNodes;
	}

	public void setSubNodes(Map<String, List<FlowElementExtendVO>> subNodes) {
		this.subNodes = subNodes;
	}

	private Map<String, List<FlowElementExtendVO>> subNodes;
	@ApiModelProperty(name = "流程是否配置节点统计处理人标记", value = "流程是否配置节点统计处理人标记")
	private boolean statisticAssign;

	public PageModel(String id, String name, String key, String category, Date createTime, Date lastUpdateTime,
			Integer version, String metaInfo, String deploymentId, String tenantId, boolean hasEditorSource,
			boolean hasEditorSourceExtra, String png) {
		super();
		this.id = id;
		this.name = name;
		this.key = key;
		this.category = category;
		this.createTime = createTime;
		this.lastUpdateTime = lastUpdateTime;
		this.version = version;
		this.metaInfo = metaInfo;
		this.deploymentId = deploymentId;
		this.tenantId = tenantId;
		this.hasEditorSource = hasEditorSource;
		this.hasEditorSourceExtra = hasEditorSourceExtra;
		this.png = png;
	}

	public PageModel(String id, String name, String key, String category, Date createTime, Date lastUpdateTime,
			Integer version, String deploymentId, String tenantId) {
		super();
		this.id = id;
		this.name = name;
		this.key = key;
		this.category = category;
		this.createTime = createTime;
		this.lastUpdateTime = lastUpdateTime;
		this.version = version;
		this.deploymentId = deploymentId;
		this.tenantId = tenantId;
	}

	public List<FlowElementExtendVO> getMainFlowElements() {
		return mainFlowElements;
	}

	public void setMainFlowElements(List<FlowElementExtendVO> mainFlowElements) {
		this.mainFlowElements = mainFlowElements;
	}

	public List<FlowElementExtendVO> getSubFlowElements() {
		return subFlowElements;
	}

	public void setSubFlowElements(List<FlowElementExtendVO> subFlowElements) {
		this.subFlowElements = subFlowElements;
	}

	public boolean getStatisticAssign() {
		return statisticAssign;
	}

	public void setStatisticAssign(boolean statisticAssign) {
		this.statisticAssign = statisticAssign;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getLastUpdateTime() {
		return lastUpdateTime;
	}

	public void setLastUpdateTime(Date lastUpdateTime) {
		this.lastUpdateTime = lastUpdateTime;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public String getMetaInfo() {
		return metaInfo;
	}

	public void setMetaInfo(String metaInfo) {
		this.metaInfo = metaInfo;
	}

	public String getDeploymentId() {
		return deploymentId;
	}

	public void setDeploymentId(String deploymentId) {
		this.deploymentId = deploymentId;
	}

	public String getTenantId() {
		return tenantId;
	}

	public void setTenantId(String tenantId) {
		this.tenantId = tenantId;
	}

	public boolean isHasEditorSource() {
		return hasEditorSource;
	}

	public void setHasEditorSource(boolean hasEditorSource) {
		this.hasEditorSource = hasEditorSource;
	}

	public boolean isHasEditorSourceExtra() {
		return hasEditorSourceExtra;
	}

	public void setHasEditorSourceExtra(boolean hasEditorSourceExtra) {
		this.hasEditorSourceExtra = hasEditorSourceExtra;
	}

	public String getPng() {
		return png;
	}

	public void setPng(String png) {
		this.png = png;
	}
}
