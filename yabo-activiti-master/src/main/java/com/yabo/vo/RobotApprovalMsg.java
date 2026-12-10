package com.yabo.vo;

import java.util.Map;

public class RobotApprovalMsg {
	private String approvalId;
	private String content;
	private String[] candidateIdList;
	private String approvalUrl;
	private Map<String, Object> mentionedInfo;
	private String extra;

	public String getApprovalId() {
		return approvalId;
	}

	public void setApprovalId(String approvalId) {
		this.approvalId = approvalId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String[] getCandidateIdList() {
		return candidateIdList;
	}

	public void setCandidateIdList(String[] candidateIdList) {
		this.candidateIdList = candidateIdList;
	}

	public String getApprovalUrl() {
		return approvalUrl;
	}

	public void setApprovalUrl(String approvalUrl) {
		this.approvalUrl = approvalUrl;
	}

	public Map<String, Object> getMentionedInfo() {
		return mentionedInfo;
	}

	public void setMentionedInfo(Map<String, Object> mentionedInfo) {
		this.mentionedInfo = mentionedInfo;
	}

	public String getExtra() {
		return extra;
	}

	public void setExtra(String extra) {
		this.extra = extra;
	}
}
