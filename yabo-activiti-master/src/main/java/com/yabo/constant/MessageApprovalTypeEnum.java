package com.yabo.constant;

public enum MessageApprovalTypeEnum {

    WS_APPROVAL_MSG_HANDLE("1", "经办"),
    WS_APPROVAL_MSG_SPONSOR("2", "发起"),
    WS_APPROVAL_MSG_TYPE_TODO("0", "待办");

    private final String code;
    private final String msg;

    MessageApprovalTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static MessageApprovalTypeEnum fromCode(String code) {
        MessageApprovalTypeEnum[] var1 = values();
        int var2 = var1.length;
        for (int var3 = 0; var3 < var2; ++var3) {
            MessageApprovalTypeEnum statusEnum = var1[var3];
            if (statusEnum.code.equals(code)) {
                return statusEnum;
            }
        }

        return null;
    }

    public String getCode() {
        return this.code;
    }

    public String getMsg() {
        return this.msg;
    }
}
