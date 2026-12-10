package com.yabo.vo;

public class ImSend {
	private String uid;
	private String nonce;
	private String timestamp;
	private String sign;

	public ImSend(String uid, String nonce, String timestamp, String sign) {
		this.uid = uid;
		this.nonce = nonce;
		this.timestamp = timestamp;
		this.sign = sign;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getNonce() {
		return nonce;
	}

	public void setNonce(String nonce) {
		this.nonce = nonce;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public String getSign() {
		return sign;
	}

	public void setSign(String sign) {
		this.sign = sign;
	}
	
}
