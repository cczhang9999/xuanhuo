package com.yabo.util;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 生成域名的工具类
 */

@Slf4j
public class DomainsGenerateUtil {

    //域名规则小写+数字
    public static String[] chars = new String[]{"a", "b", "c", "d", "e", "f",
            "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s",
            "t", "u", "v", "w", "x", "y", "z", "0", "1", "2", "3", "4", "5",
            "6", "7", "8", "9"};

    public static String[] letterChars = new String[]{"a", "b", "c", "d", "e", "f",
            "g", "h", "j", "k", "m", "n", "p", "q", "r", "s",
            "t", "u", "v", "w", "x", "y", "z"};

    public static String[] numChars = new String[]{"2", "3", "4", "5",
            "6", "7", "8", "9"};

    public static String generateDomainUuid() {

        StringBuffer domainBuffer = new StringBuffer();

        String uuid = UUID.randomUUID().toString().replace("-", "");

        for (int i = 0; i < 12; i++) {
            String str = uuid.substring(i * 2, i * 2 + 4);
            int x = Integer.parseInt(str, 16);
            domainBuffer.append(chars[x % 0x24]);
        }

        log.info("****************generateDomainUuid:" + domainBuffer.toString());
        return domainBuffer.toString();
    }

    public static String generateHostUuid() {

        StringBuffer hostBuffer = new StringBuffer();

        String uuid = UUID.randomUUID().toString().replace("-", "");

        for (int i = 0; i < 6; i++) {
            String str = uuid.substring(i * 2, i * 2 + 4);
            int x = Integer.parseInt(str, 16);
            hostBuffer.append(chars[x % 0x24]);
        }

        log.info("****************generateDomainUuid:" + hostBuffer.toString());
        return hostBuffer.toString();
    }

    public static String getDomain() {

        String domain = generateHostUuid() + "." + generateDomainUuid() + ".com";

        log.info("************自动生成随机域名：" + domain);
        return domain;
    }

    public static String getTKCcDomain() {
        String domain = generateRandomDomainName(4) + ".cc";
        log.info("************自动生成TK cc域名：" + domain);
        return domain;
    }

    public static String getTKMeDomain() {
        //TODO  换成TK   主机头                      域名
//        String domain = generateHostUuid() + "." + generateDomainUuid() + ".com";
        String domain = generateRandomDomainName(4) + ".me";
        log.info("************自动生成TK me域名：" + domain);
        return domain;
    }
    public static String generateRandomDomainName(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length-1; i++) {
            int randomIndex = random.nextInt(letterChars.length);
            sb.append(letterChars[randomIndex]);
        }
        sb.append(numChars[random.nextInt(numChars.length)]);

        return sb.toString();
    }


    public static String getWWW_Domain() {

        String domain = "www" + ".ebpay" + generateHostUuid() + ".com";

        log.info("************自动生成www_ebpay域名：" + domain);
        return domain;
    }

    public static String getWWW_YBF_Domain() {

        String domain = "www" + ".ybf" + generateHostUuid() + ".com";

        log.info("************自动生成www_ybf域名：" + domain);
        return domain;
    }

    public static String getS3Uuid() {

        StringBuffer hostBuffer = new StringBuffer();

        String uuid = UUID.randomUUID().toString().replace("-", "");

        int rand = (int) (1 + Math.random() * (3));

        for (int i = 0; i < 6; i++) {

            String str = uuid.substring(i * 2, i * 2 + 4);

            int x = Integer.parseInt(str, 16);

            if (rand == i) {
                hostBuffer.append("s");
            } else if (rand + 1 == i) {
                hostBuffer.append("3");
            } else {
                hostBuffer.append(chars[x % 0x24]);
            }
        }

        log.info("****************generateDomainUuid:" + hostBuffer.toString());
        return hostBuffer.toString();
    }

}
