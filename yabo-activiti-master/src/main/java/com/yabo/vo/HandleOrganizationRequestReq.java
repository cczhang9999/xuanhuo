package com.yabo.vo;


import java.util.List;


public class HandleOrganizationRequestReq{

	private String robotToken;
	private String receiver;
	private long appId;
	private String extid;
	private String title;
	private String body;
	private String robotId;
	private int msgLv;
	private int msgtype;
	private int chatType;
	private HandleOrganizationRequestReq.CfgBean cfg;
	

	public String getRobotToken() {
		return robotToken;
	}

	public void setRobotToken(String robotToken) {
		this.robotToken = robotToken;
	}

	public String getReceiver() {
		return receiver;
	}

	public void setReceiver(String receiver) {
		this.receiver = receiver;
	}

	public long getAppId() {
		return appId;
	}

	public void setAppId(long appId) {
		this.appId = appId;
	}

	public String getExtid() {
		return extid;
	}

	public void setExtid(String extid) {
		this.extid = extid;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getRobotId() {
		return robotId;
	}

	public void setRobotId(String robotId) {
		this.robotId = robotId;
	}

	public int getMsgLv() {
		return msgLv;
	}

	public void setMsgLv(int msgLv) {
		this.msgLv = msgLv;
	}

	public int getMsgtype() {
		return msgtype;
	}

	public void setMsgtype(int msgtype) {
		this.msgtype = msgtype;
	}

	public int getChatType() {
		return chatType;
	}

	public void setChatType(int chatType) {
		this.chatType = chatType;
	}

	public HandleOrganizationRequestReq.CfgBean getCfg() {
		return cfg;
	}

	public void setCfg(HandleOrganizationRequestReq.CfgBean cfg) {
		this.cfg = cfg;
	}
	
	public static class EntitiesBean  {
		private int length;
		private int offset;
		private String type;
		private String user;
		public int getLength() {
			return length;
		}
		public void setLength(int length) {
			this.length = length;
		}
		public int getOffset() {
			return offset;
		}
		public void setOffset(int offset) {
			this.offset = offset;
		}
		public String getType() {
			return type;
		}
		public void setType(String type) {
			this.type = type;
		}
		public String getUser() {
			return user;
		}
		public void setUser(String user) {
			this.user = user;
		}
	}

	public static class CfgBean {
		private List<HandleOrganizationRequestReq.CfgBean.BtnBean> btn;

		public List<HandleOrganizationRequestReq.CfgBean.BtnBean> getBtn() {
			return btn;
		}

		public void setBtn(List<HandleOrganizationRequestReq.CfgBean.BtnBean> btn) {
			this.btn = btn;
		}

		public static class BtnBean {
			private String text;
			private int enabled;
			private int visible;
			private int opt;
			private ActionBeanX action;
			private String ext_data;//自定义参数
			public String getText() {
				return text;
			}

			public void setText(String text) {
				this.text = text;
			}

			public int getEnabled() {
				return enabled;
			}

			public void setEnabled(int enabled) {
				this.enabled = enabled;
			}

			public int getVisible() {
				return visible;
			}

			public void setVisible(int visible) {
				this.visible = visible;
			}

			public int getOpt() {
				return opt;
			}

			public void setOpt(int opt) {
				this.opt = opt;
			}

			public ActionBeanX getAction() {
				return action;
			}

			public void setAction(ActionBeanX action) {
				this.action = action;
			}
			
			public String getExt_data() {
				return ext_data;
			}

			public void setExt_data(String ext_data) {
				this.ext_data = ext_data;
			}


			public static class ActionBeanX {
				private String method;
				private String format;
				private String template;
				private String url;

				public String getMethod() {
					return method;
				}

				public void setMethod(String method) {
					this.method = method;
				}

				public String getFormat() {
					return format;
				}

				public void setFormat(String format) {
					this.format = format;
				}

				public String getTemplate() {
					return template;
				}

				public void setTemplate(String template) {
					this.template = template;
				}

				public String getUrl() {
					return url;
				}

				public void setUrl(String url) {
					this.url = url;
				}

			}
		}

	}

}
