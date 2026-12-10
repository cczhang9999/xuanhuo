package com.yabo.constant;

public enum DomainPoolStatusEnum {

    DOMAIN_S3_TX(0,"txCloud"),
    DOMAIN_S3_KS(1,"ksCloud"),
    DOMAIN_CDN_A8(2,"A8"),

    DOMAIN_TYPE_NORMOL(0, "随机主机头"),
    DOMAIN_TYPE_WWW(1, "www主机头(ebpay)"),
    DOMAIN_TYPE_S3(2, "S3主机头"),
    DOMAIN_TYPE_API(3, "API主机头"),
    DOMAIN_TYPE_IP(4, "IP主机头"),
    DOMAIN_TYPE_WWW_YBF(5, "www主机头(ybf)"),
    DOMAIN_TYPE_TK_ME(6, "TK.me"),
    DOMAIN_TYPE_TK_CC(7, "TK.cc"),
    DOMAIN_TYPE_TK(8, "TK"),

    DOMAIN_BUY(0, "已购买"),
    DOMAIN_PROCESS(1, "配置中"),
    DOMAIN_USED(2, "已使用");



    private final Integer status;
    private final String msg;

    DomainPoolStatusEnum(Integer status, String msg) {
        this.status = status;
        this.msg = msg;
    }

    public static DomainPoolStatusEnum fromCode(String status) {
        DomainPoolStatusEnum[] var1 = values();
        int var2 = var1.length;
        for (int var3 = 0; var3 < var2; ++var3) {
            DomainPoolStatusEnum statusEnum = var1[var3];
            if (statusEnum.status.equals(status)) {
                return statusEnum;
            }
        }

        return null;
    }

    public Integer getCode() {
        return this.status;
    }

    public String getMsg() {
        return this.msg;
    }
}
