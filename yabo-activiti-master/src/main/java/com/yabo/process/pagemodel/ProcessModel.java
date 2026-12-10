package com.yabo.process.pagemodel;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.entity.ProcessNodeExpectTimeEntity;
import com.yabo.util.ProcessUtil;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * 流程信息
 */
public class ProcessModel {
    String executionid;
    String processTitle;

    String processDefinitionName;
    String businesskey;
    String activityid;
    boolean finished;
    String delegateUser;
    ProcessApplyEntity processApplyEntity;
    String processInstanceid;
    String processDefinitionId;
    String processDefinitionKey;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
    private String png;
    private String currentTaskName;
    private Boolean overTime;//超时
    private Boolean flagEdit;//是否有编辑权限
	private String formkey;//表单
    
    
	private String userName;
    private String handlerName;
    private String definitionKeyStatus;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime allocateTime;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handlerTime;

    /** 接单人按节点填写的预期完成时间列表 */
    private List<ProcessNodeExpectTimeEntity> nodeExpectTimes;

 
	public ProcessModel() {

    }

    public ProcessModel(String processTitle, String executionid, String processInstanceid, String processDefinitionId,
                        String processDefinitionKey, String processDefinitionName, Date startTime,
                        Date endTime, String businesskey, String activityid, ProcessApplyEntity processApplyEntity,
                        boolean finished) {
        super();
        this.processTitle = processTitle;
        this.executionid = executionid;
        this.processInstanceid = processInstanceid;
        this.processDefinitionId = processDefinitionId;
        this.processDefinitionKey = processDefinitionKey;
        this.processDefinitionName = processDefinitionName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.businesskey = businesskey;
        this.activityid = activityid;
        this.processApplyEntity = processApplyEntity;
        this.finished = finished;
    }
    
    public ProcessModel(String processTitle, String executionid, String processInstanceid, String processDefinitionId,
            String processDefinitionKey, String processDefinitionName, Date startTime,
            Date endTime, String businesskey, String activityid, ProcessApplyEntity processApplyEntity,
            boolean finished,String userName,String handlerName,String definitionKeyStatus,LocalDateTime allocateTime,LocalDateTime handlerTime,String currentTaskName) {
	super();
	this.processTitle = processTitle;
	this.executionid = executionid;
	this.processInstanceid = processInstanceid;
	this.processDefinitionId = processDefinitionId;
	this.processDefinitionKey = processDefinitionKey;
	this.processDefinitionName = processDefinitionName;
	this.startTime = startTime;
	this.endTime = endTime;
	this.businesskey = businesskey;
	this.activityid = activityid;
	this.processApplyEntity = processApplyEntity;
	this.finished = finished;
	this.userName = userName;
	this.handlerName = handlerName;
	this.definitionKeyStatus = definitionKeyStatus;
	this.allocateTime = allocateTime;
	this.handlerTime = handlerTime;
	this.currentTaskName = currentTaskName;
	}
    
    public ProcessModel(String processTitle, String executionid, String processInstanceid, String processDefinitionId,
                        String processDefinitionKey, String processDefinitionName, Date startTime, String businesskey, String activityid,
                        ProcessApplyEntity processApplyEntity, boolean finished) {
        super();
        this.processTitle = processTitle;
        this.executionid = executionid;
        this.processInstanceid = processInstanceid;
        this.processDefinitionId = processDefinitionId;
        this.processDefinitionKey = processDefinitionKey;
        this.processDefinitionName = processDefinitionName;
        this.startTime = startTime;
        this.businesskey = businesskey;
        this.activityid = activityid;
        this.processApplyEntity = processApplyEntity;
        this.finished = finished;
    }


    public Boolean getOverTime() {
        if (this.endTime != null) {
            if (processApplyEntity.getExpectDate() != null) {
                return Date.from(processApplyEntity.getExpectDate().atZone(ZoneId.systemDefault()).toInstant()).after(endTime);
            }
            else {
                return false;
            }
        }
        else {
            if (processApplyEntity.getExpectDate() != null) {
                return Date.from(processApplyEntity.getExpectDate().atZone(ZoneId.systemDefault()).toInstant()).before(Date.from(Instant.now()));
            }
            else {
                return false;
            }
        }
    }

    public void setOverTime(Boolean overTime) {
        this.overTime = overTime;
    }

    public String getProcessTitle() {
        return processTitle;
    }

    public void setProcessTitle(String processTitle) {
        this.processTitle = processTitle;
    }

    public String getExecutionid() {
        return executionid;
    }

    public void setExecutionid(String executionid) {
        this.executionid = executionid;
    }

    public String getProcessInstanceid() {
        return processInstanceid;
    }

    public void setProcessInstanceid(String processInstanceid) {
        this.processInstanceid = processInstanceid;
    }

    public String getBusinesskey() {
        return businesskey;
    }

    public void setBusinesskey(String businesskey) {
        this.businesskey = businesskey;
    }

    public String getActivityid() {
        return activityid;
    }

    public void setActivityid(String activityid) {
        this.activityid = activityid;
    }

    public String getProcessDefinitionId() {
        return processDefinitionId;
    }

    public void setProcessDefinitionId(String processDefinitionId) {
        this.processDefinitionId = processDefinitionId;
    }

    public String getProcessDefinitionKey() {
        return processDefinitionKey;
    }

    public void setProcessDefinitionKey(String processDefinitionKey) {
        this.processDefinitionKey = processDefinitionKey;
    }

    public String getProcessDefinitionName() {
        return processDefinitionName;
    }

    public void setProcessDefinitionName(String processDefinitionName) {
        this.processDefinitionName = processDefinitionName;
    }

    public ProcessApplyEntity getProcessApplyEntity() {
        return processApplyEntity;
    }

    public void setProcessApplyEntity(ProcessApplyEntity processApplyEntity) {
        this.processApplyEntity = processApplyEntity;
    }

    public String getPng() {
        return png;
    }

    public void setPng(String png) {
        this.png = png;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public String getDelegateUser() {
        return delegateUser;
    }

    public void setDelegateUser(String delegateUser) {
        this.delegateUser = delegateUser;
    }

    public String getCurrentTaskName() {
        return currentTaskName;
    }

    public void setCurrentTaskName(String currentTaskName) {
        this.currentTaskName = currentTaskName;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

	public Boolean getFlagEdit() {
		if(finished) {
			return false; 
		}
		return ProcessUtil.withdrawFlag(processApplyEntity);
	}

	public void setFlagEdit(Boolean flagEdit) {
		this.flagEdit = flagEdit;
	}

	public String getFormkey() {
		return formkey;
	}

	public void setFormkey(String formkey) {
		this.formkey = formkey;
	}
	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getHandlerName() {
		return handlerName;
	}

	public void setHandlerName(String handlerName) {
		this.handlerName = handlerName;
	}

	public String getDefinitionKeyStatus() {
		return definitionKeyStatus;
	}

	public void setDefinitionKeyStatus(String definitionKeyStatus) {
		this.definitionKeyStatus = definitionKeyStatus;
	}
	   public LocalDateTime getAllocateTime() {
			return allocateTime;
		}

		public void setAllocateTime(LocalDateTime allocateTime) {
			this.allocateTime = allocateTime;
		}

		public LocalDateTime getHandlerTime() {
			return handlerTime;
		}

		public void setHandlerTime(LocalDateTime handlerTime) {
			this.handlerTime = handlerTime;
		}

    public List<ProcessNodeExpectTimeEntity> getNodeExpectTimes() {
        return nodeExpectTimes;
    }

    public void setNodeExpectTimes(List<ProcessNodeExpectTimeEntity> nodeExpectTimes) {
        this.nodeExpectTimes = nodeExpectTimes;
    }


}
