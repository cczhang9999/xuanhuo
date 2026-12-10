package com.yabo.vo;

public class ServerOnlineInfo {
	private String serverName;// 服务器主机名
	private String innerIP;// 服务器内网IP
	private String outerIP;// 服务器外网IP
	private String offlineTime;// 服务器下线时间

	public String getServerName() {
		return serverName;
	}

	public void setServerName(String serverName) {
		this.serverName = serverName;
	}

	public String getInnerIP() {
		return innerIP;
	}

	public void setInnerIP(String innerIP) {
		this.innerIP = innerIP;
	}

	public String getOuterIP() {
		return outerIP;
	}

	public void setOuterIP(String outerIP) {
		this.outerIP = outerIP;
	}

	public String getOfflineTime() {
		return offlineTime;
	}

	public void setOfflineTime(String offlineTime) {
		this.offlineTime = offlineTime;
	}

}
