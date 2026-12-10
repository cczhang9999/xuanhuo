package com.yabo.constant;

public enum ProcessApprovalResultEnum {

    FINISH_PROCESS_APPROVAL("0", "通过"),
    FINISH_PROCESS_REJECT("1", "不通过"),
    FINISH_PROCESS_AUTO_TERMINATE("2", "自动结束"),
    FINISH_PROCESS_MANUAL_TERMINATE("3", "人工结束"),
    FINISH_PROCESS_FORCE_TERMINATE("4", "强制结束");

    private final String code;
    private final String msg;

    ProcessApprovalResultEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static ProcessApprovalResultEnum fromCode(String code) {
        ProcessApprovalResultEnum[] var1 = values();
        int var2 = var1.length;
        for (int var3 = 0; var3 < var2; ++var3) {
            ProcessApprovalResultEnum statusEnum = var1[var3];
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
