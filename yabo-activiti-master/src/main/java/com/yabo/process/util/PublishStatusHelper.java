package com.yabo.process.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 发布系统 Jenkins 历史状态判断（与 publish-new-java 返回的 publishStatus 对齐）。
 */
public final class PublishStatusHelper {

    private static final Set<String> IN_PROGRESS_STATUSES = new HashSet<>(Arrays.asList(
            "BUILDING",
            "RUNNING",
            "PUBLISHING",
            "IN_PROGRESS",
            "QUEUED",
            "WAITING",
            "EXECUTING",
            "DEPLOYING"
    ));

    private PublishStatusHelper() {
    }

    public static boolean isPublishing(String publishStatus) {
        if (StringUtils.isBlank(publishStatus)) {
            return false;
        }
        return IN_PROGRESS_STATUSES.contains(publishStatus.trim().toUpperCase(Locale.ROOT));
    }
}
