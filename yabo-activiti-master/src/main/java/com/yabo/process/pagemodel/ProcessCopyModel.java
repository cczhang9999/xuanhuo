package com.yabo.process.pagemodel;

import java.util.Date;

import com.yabo.process.entity.ActCopyTaskEntity;
import com.yabo.process.entity.ProcessApplyEntity;

public class ProcessCopyModel extends ProcessModel {
	private ActCopyTaskEntity actCopyTaskEntity;// 抄送节点名称

	public ProcessCopyModel(String processTitle, String executionid, String processInstanceid,
			String processDefinitionId, String processDefinitionKey, String processDefinitionName, Date startTime,
			String businesskey, String activityid, ProcessApplyEntity processApplyEntity, boolean finished,
			ActCopyTaskEntity actCopyTaskEntity) {
		super(processTitle, executionid, processInstanceid, processDefinitionId, processDefinitionKey,
				processDefinitionName, startTime, businesskey, activityid, processApplyEntity, finished);
		this.actCopyTaskEntity = actCopyTaskEntity;

	}

	public ActCopyTaskEntity getActCopyTaskEntity() {
		return actCopyTaskEntity;
	}

	public void setActCopyTaskEntity(ActCopyTaskEntity actCopyTaskEntity) {
		this.actCopyTaskEntity = actCopyTaskEntity;
	}

}
