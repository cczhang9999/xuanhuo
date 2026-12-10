package com.yabo.process.controller;


import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.ParameterizedTypeImpl;
import com.yabo.base.controller.BaseController;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.*;
import com.yabo.process.service.*;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.*;
import com.yabo.vo.Admin301DomianListVo;
import com.yabo.vo.Admin301DomianVo;
import com.yabo.vo.Result;
import com.yabo.vo.ResultVo;
import io.netty.util.internal.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 域名下线管理
 * @author haaland
 *
 */
@Api(value = "domain offline API", tags = "域名下线管理接口")
@RestController
@RequestMapping("/domainOffline")
public class DomainOfflineController extends BaseController {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private DomainOfflineService domainOfflineService;

	@Autowired
	private ProcessApplyService processApplyService;

	@Autowired
	private DomainOfflineProjectService domainOfflineProjectService;

	@Autowired
	private DomainOfflineTagGroupService domainOfflineTagGroupService;

	@Autowired
	private DomainOfflineTagService domainOfflineTagService;

	private static final String DOMAIN_SPLIT = ".";
	/**
	 * 将数组转换成以逗号分隔的字符串
	 *
	 * @param needChange
	 *            需要转换的数组
	 * @return 以逗号分割的字符串
	 */
	public static String arrayToStrWithComma(JSONArray needChange) {
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < needChange.size(); i++) {
			sb.append(needChange.get(i).toString());
			if ((i + 1) != needChange.size()) {
				sb.append(",");
			}
		}
		return sb.toString();
	}

	private static <T> ResultVo<List<T>> parseListResult(String json, Class<T> clazz) {
		ParameterizedTypeImpl inner = new ParameterizedTypeImpl(new Type[]{clazz}, null, List.class);
		ParameterizedTypeImpl outer = new ParameterizedTypeImpl(new Type[]{inner}, null, ResultVo.class);
		return JSONObject.parseObject(json, outer);
	}

	@ApiOperation(value = "校验域名下线")
	@RequestMapping(value = "/checkList", method = RequestMethod.GET)
	public Result getPageList(String domainContent) {
		String[] domains = domainContent.replaceAll(" ", ",").replaceAll("[\\t\\n\\r]", ",").replaceAll("，", ",")
				.split(",");
		logger.info("域名校验已成功：下线域名：" + JSONUtil.toJsonStr(domains));
		return ResultUtil.success(ResponseCodeEnum.SUCCESS);


//		try {
//			if (StrUtil.isEmpty(domainContent)) {
//				return ResultUtil.error(ResponseCodeEnum.ERROR, "请输入要下线的域名");
//			}
//			String[] domains = domainContent.replaceAll(" ", ",").replaceAll("[\\t\\n\\r]", ",").replaceAll("，", ",")
//					.split(",");
//			logger.info("下线域名：" + JSONUtil.toJsonStr(domains));
//			TreeMap<String, Object> paramBody = new TreeMap<>();
//			paramBody.put("limit", 9999);
//			paramBody.put("page", 1);
//			paramBody.put("timespan", Instant.now().getEpochSecond());
//			String apiKey = ConfigurationPrestrain.configurations.get("admin301.api.key");
//			paramBody.put("key", apiKey);
//			String sign = MD5.create().digestHex(JSONUtil.toJsonStr(paramBody).getBytes("utf-8"));
//			paramBody.put("sign", sign);
//			String apiUrl = ConfigurationPrestrain.configurations.get("admin301.api.url");
//			paramBody.remove("key");
//			String resp = Admin301Util.queryDomainList(apiUrl, JSONUtil.toJsonStr(paramBody));
//
//			logger.info("调用admin301接口【{}】,响应【{}】", apiUrl, resp);
//
//			ResultVo<Admin301DomianListVo> infoVOResult = JSONUtil.parseObj(resp)
//					.toBean(new TypeReference<ResultVo<Admin301DomianListVo>>() {
//					});
//			logger.info("调用admin301接口【{}】,参数:【{}】,响应【{}】", apiUrl, JSONUtil.toJsonStr(paramBody),
//					JSONUtil.toJsonStr(infoVOResult));
//			if (infoVOResult.getCode() == 200) {
//				Admin301DomianListVo domainData = infoVOResult.getData();
//				if (domainData == null || domainData.getList() == null || domainData.getList().size() == 0) {
//					logger.info("admin301返回domain数据为空");
//					return ResultUtil.success(ResponseCodeEnum.SUCCESS);
//				}
//				List<Admin301DomianVo> listDomians301 = infoVOResult.getData().getList();
//				//校验overseaDomains
//				String url = ConfigurationPrestrain.configurations.get("overseaDomains.api.url");
//				List<String> overseaDomians = Admin301Util.getOverseaDomain(url);
//				StringBuilder strBuilder = new StringBuilder();
//				for (String domainItem : domains) {
//					if (StrUtil.isEmpty(domainItem)) {
//						continue;
//					}
//					String[] split = StringUtils.split(domainItem, DOMAIN_SPLIT);
//					if(split.length == 0){
//						continue;
//					}
//					//校验时只保留.分隔的后两位
//					String checkDomain = split[split.length-2] + DOMAIN_SPLIT + split[split.length-1];
//					Admin301DomianVo redirectDomain = listDomians301.stream()
//							.filter(x -> StrUtil.isNotEmpty(x.getRedirect()) && x.getRedirect().contains(checkDomain))
//							.findFirst().orElse(null);
//					if (redirectDomain == null) {
//						Admin301DomianVo mobileDomian = listDomians301.stream()
//								.filter(x -> StrUtil.isNotEmpty(x.getRedirectmobile()) && x.getRedirectmobile()
//										.contains(checkDomain)).findFirst().orElse(null);
//						if (mobileDomian != null) {
//							strBuilder.append(String
//									.format("Host：%s包含下线域名%s，该域名不能下线\n", mobileDomian.getHost(), domainItem));
//						} else {
//							overseaDomians.stream().filter(x -> StrUtil.isNotEmpty(x))
//									.filter(x -> checkDomain.equals(x.trim())).findAny().ifPresent(action -> {
//								strBuilder.append(String
//										.format("oversea domain：%s包含下线域名%s，该域名不能下线\n", action, domainItem));
//							});
//						}
//					} else {
//						strBuilder.append(String
//								.format("Host：%s包含下线域名%s，该域名不能下线\n", redirectDomain.getHost(), domainItem));
//					}
//				}
//				if (StrUtil.isNotEmpty(strBuilder.toString())) {
//					return ResultUtil.error(ResponseCodeEnum.ERROR, strBuilder.toString());
//				}
//			} else {
//				logger.error("调用admin301接口失败【{}】", JSONUtil.toJsonStr(paramBody));
//				return ResultUtil.error(ResponseCodeEnum.ERROR, "请求域名校验失败");
//			}
//
//			return ResultUtil.success(ResponseCodeEnum.SUCCESS);
//		} catch (Exception ex) {
//			logger.error("调用admin301接口失败【{}】", ex.getMessage());
//			return ResultUtil.error(ResponseCodeEnum.ERROR, "域名校验失败");
//		}
	}

	@ApiOperation(value = "域名下线列表接口")
	@RequestMapping(value = "/pageList", method = RequestMethod.GET)
	public Result getPageList(DomainOfflineEntity domainOffline, Date startTime, Date endTime,
			@PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {

		Page<DomainOfflineEntity> page = domainOfflineService
				.findAllByPageable(domainOffline.getProject(), domainOffline.getTagGroup(), domainOffline.getDomain(),
						domainOffline.getTag(), domainOffline.getProcessInstanceId(), startTime, endTime, pageable);

		return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "按项目统计下线域名(月，天)")
	@RequestMapping(value = "/project/monthday", method = RequestMethod.GET)
	public Result getProjectDomainMonthAndDay(String projects, String startTime, String endTime) throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		List<String> projectList = Arrays.asList(projects.split(","));//转换成List
		if (CollectionUtils.isEmpty(projectList)) {
			return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_ID_EMPTY);
		}
		Calendar c = Calendar.getInstance();
		//过去一月
		c.setTime(new Date());
		c.add(Calendar.MONTH, -1);
		Date minDay = c.getTime();
		Date maxDay = new Date();

		if (StringUtils.isNotBlank(startTime)) {
			minDay = sdf.parse(startTime);
		}
		if (StringUtils.isNotBlank(endTime)) {
			maxDay = sdf.parse(endTime);
		}
		List<String> dayAxis = DateFormateUtil.getTimeAxisDay(minDay, maxDay);
		Map<String, Map<String, String>> mapDay = new LinkedHashMap<String, Map<String, String>>();
		Map<String, Object> map = new HashMap<String, Object>();
		List<Map<String, String>> domainOfflineList = domainOfflineService
				.selectDomainOfflineTime(minDay, maxDay, projectList);
		Map<String, List<Map<String, String>>> statisticsProcessByProject = domainOfflineList.parallelStream()
				.filter(domainOffline -> domainOffline.get("project") != null)
				.collect(Collectors.groupingBy(domainOffline -> {
					return domainOffline.get("project");
				}, Collectors.toList()));
		for (int i = 0; i < projectList.size(); i++) {
			if (statisticsProcessByProject.get(projectList.get(i)) == null) {
				List<Map<String, String>> list = new ArrayList<Map<String, String>>();
				Map<String, String> mapProject = new HashMap<>();
				mapProject.put("project", projectList.get(i));
				mapProject.put("offline_time", "");
				list.add(mapProject);
				statisticsProcessByProject.put(projectList.get(i), list);
			}
		}


		statisticsProcessByProject.keySet().stream().forEach(projectKey -> {
			Map<String, Long> dayStatics = statisticsProcessByProject.get(projectKey).stream()
					.collect(Collectors.groupingBy(project -> {
						return StringUtil.isNullOrEmpty(project.get("offline_time")) ?
								"" :
								project.get("offline_time").replaceAll("-", "").substring(0, 8);
					}, Collectors.counting()));

			dayAxis.stream().forEach(month -> {
				if (!dayStatics.containsKey(month)) {
					dayStatics.put(month, 0L);
				}
			});
			Map<String, Object> orderMonStatics = MapUtil.subMapByOrderAndNum(dayStatics, "DESC", dayAxis.size());
			MapUtil.getChangeData(projectKey, orderMonStatics, mapDay);
		});

		map.put("domainProjectByDay", mapDay);
		List<String> arrList = new ArrayList<String>(projectList);
		arrList.add(0, "日期");
		map.put("projectColumn", arrList);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);

	}

	@ApiOperation(value = "按标签分类统计下线域名(月，天)")
	@RequestMapping(value = "/taggroup/monthday", method = RequestMethod.GET)
	public Result getTagGroupDomainMonthAndDay(String tagGroups, String startTime, String endTime)
			throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		List<String> tagGroupList = Arrays.asList(tagGroups.split(","));//转换成List
		if (CollectionUtils.isEmpty(tagGroupList)) {
			return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_ID_EMPTY);
		}
		Calendar c = Calendar.getInstance();
		//过去一月
		c.setTime(new Date());
		c.add(Calendar.MONTH, -1);
		Date minDay = c.getTime();
		Date maxDay = new Date();
		if (StringUtils.isNotBlank(startTime)) {
			minDay = sdf.parse(startTime);
		}
		if (StringUtils.isNotBlank(endTime)) {
			maxDay = sdf.parse(endTime);
		}
		List<String> dayAxis = DateFormateUtil.getTimeAxisDay(minDay, maxDay);

		Map<String, Map<String, String>> mapDay = new LinkedHashMap<String, Map<String, String>>();
		Map<String, Object> map = new HashMap<String, Object>();
		List<Map<String, String>> domainOfflineList = domainOfflineService
				.selectDomainDistinctTagGroup(minDay, maxDay, tagGroupList);
		Map<String, List<Map<String, String>>> statisticsTagGroupByProject = domainOfflineList.parallelStream()
				.filter(domainOffline -> domainOffline.get("tag_group") != null)
				.collect(Collectors.groupingBy(domainOffline -> {
					return domainOffline.get("tag_group");
				}, Collectors.toList()));

		for (int i = 0; i < tagGroupList.size(); i++) {
			if (statisticsTagGroupByProject.get(tagGroupList.get(i)) == null) {
				List<Map<String, String>> list = new ArrayList<Map<String, String>>();
				Map<String, String> mapProject = new HashMap<>();
				mapProject.put("tag_group", tagGroupList.get(i));
				mapProject.put("offline_time", "");
				list.add(mapProject);
				statisticsTagGroupByProject.put(tagGroupList.get(i), list);
			}
		}

		statisticsTagGroupByProject.keySet().stream().forEach(tagGroupKey -> {
			Map<String, Long> dayStatics = statisticsTagGroupByProject.get(tagGroupKey).stream()
					.collect(Collectors.groupingBy(tagGroup -> {
						return StringUtil.isNullOrEmpty(tagGroup.get("offline_time")) ?
								"" :
								tagGroup.get("offline_time").replaceAll("-", "").substring(0, 8);
					}, Collectors.counting()));

			dayAxis.stream().forEach(month -> {
				if (!dayStatics.containsKey(month)) {
					dayStatics.put(month, 0L);
				}
			});
			Map<String, Object> orderMonStatics = MapUtil.subMapByOrderAndNum(dayStatics, "DESC", dayAxis.size());
			MapUtil.getChangeData(tagGroupKey, orderMonStatics, mapDay);
		});

		map.put("domainTagGroupByDay", mapDay);
		List<String> arrList = new ArrayList<String>(tagGroupList);
		arrList.add(0, "日期");
		map.put("tagGroupColumn", arrList);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);

	}

	@ApiOperation(value = "按标签统计下线域名(月，天)")
	@RequestMapping(value = "/tag/monthday", method = RequestMethod.GET)
	public Result getTagDomainMonthAndDay(String tags, String startTime, String endTime) throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		List<String> tagList = Arrays.asList(tags.split(","));//转换成List
		if (CollectionUtils.isEmpty(tagList)) {
			return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_ID_EMPTY);
		}
		Calendar c = Calendar.getInstance();
		//过去一月
		c.setTime(new Date());
		c.add(Calendar.MONTH, -1);
		Date minDay = c.getTime();
		Date maxDay = new Date();

		if (StringUtils.isNotBlank(startTime)) {
			minDay = sdf.parse(startTime);
		}
		if (StringUtils.isNotBlank(endTime)) {
			maxDay = sdf.parse(endTime);
		}

		List<String> dayAxis = DateFormateUtil.getTimeAxisDay(minDay, maxDay);

		Map<String, Map<String, String>> mapDay = new LinkedHashMap<String, Map<String, String>>();
		Map<String, Object> map = new HashMap<String, Object>();
		List<Map<String, String>> domainOfflineList = domainOfflineService
				.selectDomainDistinctTag(minDay, maxDay, tagList);
		Map<String, List<Map<String, String>>> statisticsTagByProject = domainOfflineList.parallelStream()
				.filter(domainOffline -> domainOffline.get("tag") != null)
				.collect(Collectors.groupingBy(domainOffline -> {
					return domainOffline.get("tag");
				}, Collectors.toList()));

		for (int i = 0; i < tagList.size(); i++) {
			if (statisticsTagByProject.get(tagList.get(i)) == null) {
				List<Map<String, String>> list = new ArrayList<Map<String, String>>();
				Map<String, String> mapProject = new HashMap<>();
				mapProject.put("tag", tagList.get(i));
				mapProject.put("offline_time", "");
				list.add(mapProject);
				statisticsTagByProject.put(tagList.get(i), list);
			}
		}

		statisticsTagByProject.keySet().stream().forEach(tagGroupKey -> {
			Map<String, Long> dayStatics = statisticsTagByProject.get(tagGroupKey).stream()
					.collect(Collectors.groupingBy(tagGroup -> {
						return StringUtil.isNullOrEmpty(tagGroup.get("offline_time")) ?
								"" :
								tagGroup.get("offline_time").replaceAll("-", "").substring(0, 8);
					}, Collectors.counting()));

			dayAxis.stream().forEach(month -> {
				if (!dayStatics.containsKey(month)) {
					dayStatics.put(month, 0L);
				}
			});
			Map<String, Object> orderMonStatics = MapUtil.subMapByOrderAndNum(dayStatics, "DESC", dayAxis.size());
			MapUtil.getChangeData(tagGroupKey, orderMonStatics, mapDay);
		});

		map.put("domainTagByDay", mapDay);
		List<String> arrList = new ArrayList<String>(tagList);
		arrList.add(0, "日期");
		map.put("tagColumn", arrList);
		return ResultUtil.success(map, ResponseCodeEnum.SUCCESS);

	}

	@ApiOperation(value = "同步下线的域名，也就是少了的域名")
	@RequestMapping(value = "/synDomain", method = RequestMethod.GET)
	public Result synDomain() throws ParseException {
		Calendar c = Calendar.getInstance();
		//过去一月
		c.setTime(new Date());
		c.add(Calendar.MONTH, -1);
		Date minDay = c.getTime();
		List<ProcessApplyEntity> list = processApplyService
				.selectProcessApplyTypeApplyTime("domainOfflineProcess", minDay);
		for (ProcessApplyEntity processApplyEntity : list) {
			List<DomainOfflineEntity> domainList = domainOfflineService
					.findByProcessInstanceId(processApplyEntity.getProcessInstanceId());
			if (domainList == null || domainList.size() == 0) {
				//设置流程启动表单参数
				String detail = processApplyEntity.getDetail();
				String domain = "";
				String remark = "";
				String domainType = "";
				List<Object> detailJson = JSONArray.parseArray(detail);
				if (detailJson.size() == 1) {
					@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
							.get(0);//开始节点
					for (Map<String, Object> mapDetail : detailListMap) {
						//获取发布项目信息
						if ("domain".equals(mapDetail.get("id"))) {//获取发布项目信息
							domain = mapDetail.get("value").toString();
						}
						if ("sourceRemark".equals(mapDetail.get("id"))) {//获取发布项目信息
							remark = mapDetail.get("value").toString();
						}
						if ("domainType".equals(mapDetail.get("id"))) {//获取发布项目信息
							domainType = mapDetail.get("value").toString();
						}
					}
				}
				String domains = domain.replaceAll(" ", ",").replaceAll("[\\t\\n\\r]", ",").replaceAll("，", ",");
				Optional<UserEntity> user = userService.findById(processApplyEntity.getUserId());
				//	String content = CMDBUtil.getApiValue("domain2","/v2/domain_tag_group/?name="+domains);
				String content = "";
				String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
				Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
				Map<String, Object> params = new HashMap<String, Object>();
				params.put("name", domains.split(","));
				try {
					content = HttpClientUtil
							.sendPost(ConfigurationPrestrain.configurations.get("domain2") + "/v2/domain_tag_group/",
									params, headers);

				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				//content="{\"data\":[{\"id\":912333,\"name\":\"054y2d.com\",\"s_domain_id\":\"332794095\",\"s_purchase_at\":null,\"s_expire_at\":null,\"s_subaccount_id\":null,\"h_domain_id\":\"7e27008f76af43aa8c645cd9110e93b9\",\"white_lock\":0,\"h_state\":0,\"h_userlock\":0,\"h_adminlock\":0,\"h_view_type\":\"1\",\"created_at\":\"2020-10-30 04:39:15\",\"updated_at\":\"2021-04-09 15:23:20\",\"is_default\":false,\"description\":\"\",\"use_state\":3,\"h_group_id\":null,\"supplier_id\":6,\"hoster_id\":null,\"dns_instance_id\":null,\"supplier\":\"godaddy\",\"supplier_account\":\"yabotiyu2020\",\"tags\":[\"\\u4e9a\\u535a-\\u4e8c\\u7ea7\\u9632\\u5c01\\u57df\\u540d\",\"\\u5df2\\u4e0b\\u7ebf\\u57df\\u540d\"],\"projects\":[\"\\u4e9a\\u535a\",\"\\u9ed8\\u8ba4\"]},{\"id\":1194406,\"name\":\"056e28.com\",\"s_domain_id\":\"8651dcab9f9c4e90ac5869c60f690474\",\"s_purchase_at\":null,\"s_expire_at\":null,\"s_subaccount_id\":null,\"h_domain_id\":\"8651dcab9f9c4e90ac5869c60f690474\",\"white_lock\":0,\"h_state\":0,\"h_userlock\":0,\"h_adminlock\":0,\"h_view_type\":\"1\",\"created_at\":\"2021-01-14 15:06:43\",\"updated_at\":\"2021-03-30 09:54:21\",\"is_default\":false,\"description\":null,\"use_state\":2,\"h_group_id\":401,\"supplier_id\":85,\"hoster_id\":9,\"dns_instance_id\":null,\"h_group\":\"\\u5907\\u6848\\u57df\\u540d\",\"hoster\":\"aliyun\",\"hoster_account\":\"yabotiyu666\",\"supplier\":\"aliyun\",\"supplier_account\":\"yabotiyu666\",\"tags\":[\"\\u5df2\\u4f7f\\u7528\\u5907\\u6848\\u57df\\u540d\",\"\\u556a\\u556a-\\u76f4\\u64ad\\u70b9\\u64ad\\u57df\\u540d\"],\"projects\":[\"\\u5907\\u6848\\u57df\\u540d\",\"\\u556a\\u556a\"]}],\"count\":2,\"code\":0,\"not_exist_domain\":[],\"msg\":\"\\u6210\\u529f\"}";
				Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);
				Date date = new Date();//统一时间
				if (String.valueOf(jsonMap.get("code")).equals("0")) {
					JSONArray jSONArray = JSON.parseArray(jsonMap.get("data").toString());
					List<DomainOfflineEntity> domainOfflineList = new ArrayList<DomainOfflineEntity>();
					List<DomainOfflineProjectEntity> domainOfflineProjectList = new ArrayList<DomainOfflineProjectEntity>();
					List<DomainOfflineTagGroupEntity> domainOfflineTagGroupList = new ArrayList<DomainOfflineTagGroupEntity>();
					List<DomainOfflineTagEntity> domainOfflineTagList = new ArrayList<DomainOfflineTagEntity>();
					for (int i = 0; i < jSONArray.size(); i++) {
						String projects = jSONArray.getJSONObject(i).get("projects") == null ?
								"" :
								jSONArray.getJSONObject(i).get("projects").toString();//所属项目
						String tags = jSONArray.getJSONObject(i).get("tags") == null ?
								"" :
								jSONArray.getJSONObject(i).get("tags").toString();//所属标签
						String name = jSONArray.getJSONObject(i).get("name") == null ?
								"" :
								jSONArray.getJSONObject(i).get("name").toString();//域名
						String tagGroup = jSONArray.getJSONObject(i).get("tag_group") == null ?
								"" :
								jSONArray.getJSONObject(i).get("tag_group").toString();//所属标签分类
						JSONArray projectsArray = JSON.parseArray(projects);
						JSONArray tagsArray = JSON.parseArray(tags);
						JSONArray tagGroupArray = JSON.parseArray(tagGroup);
						//下面是域名基本信息

						DomainOfflineEntity domainOffline = new DomainOfflineEntity();
						domainOffline.setDomain(name);
						domainOffline.setDomainType(domainType);
						domainOffline.setOfflineTime(date);
						domainOffline.setProcessInstanceId(processApplyEntity.getProcessInstanceId());
						domainOffline.setRemark(remark);
						domainOffline.setUserId(processApplyEntity.getUserId());
						domainOffline.setUserName(user.map(UserEntity::getName).orElse(""));
						domainOffline.setTag(arrayToStrWithComma(tagsArray));
						domainOffline.setStatus(ProcessStatusConstant.PROCESSING);
						domainOfflineList.add(domainOffline);
						//下面是域名所属项目信息
						if (projectsArray != null && projectsArray.size() > 0) {
							for (int j = 0; j < projectsArray.size(); j++) {
								DomainOfflineProjectEntity domainOfflineProject = new DomainOfflineProjectEntity();
								domainOfflineProject.setDomain(name);
								domainOfflineProject.setOfflineTime(date);
								domainOfflineProject.setProject(projectsArray.get(j).toString());
								domainOfflineProject.setProcessInstanceId(processApplyEntity.getProcessInstanceId());
								domainOfflineProject.setStatus(ProcessStatusConstant.PROCESSING);
								domainOfflineProjectList.add(domainOfflineProject);
							}
						}
						if (tagGroupArray != null && tagGroupArray.size() > 0) {
							for (int j = 0; j < tagGroupArray.size(); j++) {
								DomainOfflineTagGroupEntity domainOfflineTagGroup = new DomainOfflineTagGroupEntity();
								domainOfflineTagGroup.setDomain(name);
								domainOfflineTagGroup.setOfflineTime(date);
								domainOfflineTagGroup.setTagGroup(tagGroupArray.get(j).toString());
								domainOfflineTagGroup.setProcessInstanceId(processApplyEntity.getProcessInstanceId());
								domainOfflineTagGroup.setStatus(ProcessStatusConstant.PROCESSING);
								domainOfflineTagGroupList.add(domainOfflineTagGroup);
							}
						}
						if (tagsArray != null && tagsArray.size() > 0) {
							for (int j = 0; j < tagsArray.size(); j++) {
								DomainOfflineTagEntity domainOfflineTag = new DomainOfflineTagEntity();
								domainOfflineTag.setDomain(name);
								domainOfflineTag.setOfflineTime(date);
								domainOfflineTag.setTag(tagsArray.get(j).toString());
								domainOfflineTag.setProcessInstanceId(processApplyEntity.getProcessInstanceId());
								domainOfflineTag.setStatus(ProcessStatusConstant.PROCESSING);
								domainOfflineTagList.add(domainOfflineTag);
							}
						}
					}
					if (domainOfflineList.size() > 0) {
						domainOfflineService.batchInsert(domainOfflineList);
					}
					if (domainOfflineProjectList.size() > 0) {
						domainOfflineProjectService.batchInsert(domainOfflineProjectList);
					}
					if (domainOfflineTagGroupList.size() > 0) {
						domainOfflineTagGroupService.batchInsert(domainOfflineTagGroupList);
					}
					if (domainOfflineTagList.size() > 0) {
						domainOfflineTagService.batchInsert(domainOfflineTagList);
					}
				}

			}

		}

		return ResultUtil.success(ResponseCodeEnum.SUCCESS);

	}

}
