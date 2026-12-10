package com.yabo.util;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yabo.configuration.PublishTraceLogConfig;
import com.yabo.vo.AppJobOaReleaseVo;
import com.yabo.vo.JobOaReleaseVo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 玄火工单 → Jenkins → 发布系统 全链路 Hash 追踪（仅日志，不入库）。
 * <p>
 * 工单表单 hash：parameters.commitid（发布）、parameters.rollback_ver（回滚）。
 */
public final class PublishTraceHelper {

	private static final Logger logger = LoggerFactory.getLogger(PublishTraceHelper.class);
	private static final Pattern GIT_REVISION = Pattern.compile("revision ([0-9a-fA-F]{40})");

	private PublishTraceHelper() {
	}

	/** 日志前缀：配置 publish.trace.log-index */
	public static String logPrefix() {
		return PublishTraceLogConfig.logPrefix();
	}

	public static void logProcessApply(String procInstId, String initiatorId, String initiatorName, String initiatorIp,
			String projectName, String detail) {
		logger.info(
				"{} stage=approval-apply procInstId={} initiatorId={} initiatorName={} initiatorIp={} projectName={}",
				logPrefix(), procInstId, initiatorId, initiatorName, initiatorIp, projectName);
		for (ServiceTrace service : parseApplicationServices(detail)) {
			logger.info(
					"{} stage=approval-apply-service procInstId={} jobName={} commitHash={} rollbackHash={} pici={} jobId={}",
					logPrefix(), procInstId, service.getJobName(), dashIfBlank(service.getCommitHash()),
					dashIfBlank(service.getRollbackHash()), service.getPici(), service.getJobId());
		}
	}

	public static void logReleaseSubmit(String procInstId, String publishId, String jobName, String commitHash,
			String rollbackHash, String initiatorId, String initiatorName, String initiatorIp) {
		logger.info(
				"{} stage=approval-release procInstId={} publishId={} jobName={} commitHash={} rollbackHash={} initiatorId={} initiatorName={} initiatorIp={}",
				logPrefix(), procInstId, publishId, jobName, dashIfBlank(commitHash), dashIfBlank(rollbackHash),
				initiatorId, initiatorName, initiatorIp);
	}

	public static void logJenkinsGitRevision(String publishId, String gitRevision) {
		logger.info("{} stage=approval-jenkins publishId={} jenkinsGitRevision={}", logPrefix(), publishId, gitRevision);
	}

	public static String extractGitRevision(String consoleLog) {
		if (StringUtils.isBlank(consoleLog)) {
			return null;
		}
		String gitRevision = null;
		Matcher matcher = GIT_REVISION.matcher(consoleLog);
		while (matcher.find()) {
			gitRevision = matcher.group(1).toLowerCase();
		}
		return gitRevision;
	}

	public static List<ServiceTrace> parseApplicationServices(String detail) {
		List<ServiceTrace> result = new ArrayList<>();
		if (StringUtils.isBlank(detail)) {
			return result;
		}
		try {
			JSONArray blocks = JSONUtil.parseArray(detail);
			for (Object blockObj : blocks) {
				JSONArray block = JSONUtil.parseArray(blockObj);
				for (Object itemObj : block) {
					JSONObject item = JSONUtil.parseObj(itemObj);
					if (!"application".equals(item.getStr("id"))) {
						continue;
					}
					Object childrenObj = item.get("children");
					if (childrenObj == null) {
						continue;
					}
					JSONArray childrenOuter = JSONUtil.parseArray(childrenObj);
					for (Object batchObj : childrenOuter) {
						JSONArray batch = JSONUtil.parseArray(batchObj);
						for (Object appObj : batch) {
							JSONObject app = JSONUtil.parseObj(appObj);
							ServiceTrace trace = new ServiceTrace();
							trace.setJobName(app.getStr("name"));
							trace.setJobId(app.getStr("job_id"));
							trace.setPici(app.getInt("pici"));
							JSONObject params = app.getJSONObject("parameters");
							if (params != null) {
								trace.setCommitHash(resolveCommitHash(params));
								trace.setRollbackHash(resolveRollbackHash(params));
							}
							result.add(trace);
						}
					}
				}
			}
		} catch (Exception e) {
			logger.warn("{} parse application services failed: {}", logPrefix(), e.getMessage());
		}
		return result;
	}

	public static String resolveCommitHash(Map<String, Object> params) {
		String commitid = extractParamString(params, "commitid");
		if (StringUtils.isNotBlank(commitid)) {
			return commitid;
		}
		return extractParamString(params, "version");
	}

	public static String resolveRollbackHash(Map<String, Object> params) {
		return extractParamString(params, "rollback_ver");
	}

	public static String resolveCommitHash(JSONObject params) {
		if (params == null) {
			return null;
		}
		String commitid = StringUtils.trimToNull(params.getStr("commitid"));
		if (StringUtils.isNotBlank(commitid)) {
			return commitid;
		}
		return StringUtils.trimToNull(params.getStr("version"));
	}

	public static String resolveRollbackHash(JSONObject params) {
		return params == null ? null : StringUtils.trimToNull(params.getStr("rollback_ver"));
	}

	public static JobOaReleaseVo resolveJob(AppJobOaReleaseVo vo, int index) {
		if (vo == null || vo.getJobList() == null || index >= vo.getJobList().size()) {
			return null;
		}
		return vo.getJobList().get(index);
	}

	private static String extractParamString(Map<String, Object> params, String key) {
		if (params == null || key == null) {
			return null;
		}
		Object val = params.get(key);
		return val == null ? null : StringUtils.trimToNull(String.valueOf(val));
	}

	private static String dashIfBlank(String value) {
		return StringUtils.isBlank(value) ? "-" : value;
	}

	public static final class ServiceTrace {
		private String jobName;
		private String jobId;
		private Integer pici;
		private String commitHash;
		private String rollbackHash;

		public String getJobName() {
			return jobName;
		}

		public void setJobName(String jobName) {
			this.jobName = jobName;
		}

		public String getJobId() {
			return jobId;
		}

		public void setJobId(String jobId) {
			this.jobId = jobId;
		}

		public Integer getPici() {
			return pici;
		}

		public void setPici(Integer pici) {
			this.pici = pici;
		}

		public String getCommitHash() {
			return commitHash;
		}

		public void setCommitHash(String commitHash) {
			this.commitHash = commitHash;
		}

		public String getRollbackHash() {
			return rollbackHash;
		}

		public void setRollbackHash(String rollbackHash) {
			this.rollbackHash = rollbackHash;
		}
	}
}
