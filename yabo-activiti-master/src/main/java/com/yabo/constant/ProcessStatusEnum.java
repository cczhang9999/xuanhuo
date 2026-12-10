package com.yabo.constant;

public enum ProcessStatusEnum {
	//其他状态。-1-审批中,0-人工结束、1-自动结束、2-强制结束
    FINISH_PROCESS_DOING("-1", "审批中"),
    FINISH_PROCESS_USER("0", "人工结束"),
    FINISH_PROCESS_AUTO("1", "自动结束"),
    FINISH_PROCESS_FORCE("2", "强制结束");

    private final String code;
    private final String msg;

    ProcessStatusEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static ProcessStatusEnum fromCode(String code) {
        ProcessStatusEnum[] var1 = values();
        int var2 = var1.length;
        for (int var3 = 0; var3 < var2; ++var3) {
            ProcessStatusEnum statusEnum = var1[var3];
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
