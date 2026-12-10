package com.yabo.vo;

public class AcceptApprovalMsg {
	private String approvalId;// 审批（任务id）
	private String staffUid;//工号
	private String status;// 评审结果状态值 0驳回，1同意
	private String sign;// 签名

	public String getApprovalId() {
		return approvalId;
	}

	public void setApprovalId(String approvalId) {
		this.approvalId = approvalId;
	}

	public String getStaffUid() {
		return staffUid;
	}

	public void setStaffUid(String staffUid) {
		this.staffUid = staffUid;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSign() {
		return sign;
	}

	public void setSign(String sign) {
		this.sign = sign;
	}

}
