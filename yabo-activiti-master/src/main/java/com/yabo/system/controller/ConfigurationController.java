package com.yabo.system.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.yabo.base.controller.BaseController;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.CommonConstants;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.ActLogEntity;
import com.yabo.process.entity.OperateTypeEntity;
import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.ConfigurationService;
import com.yabo.system.service.OperateTypeService;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import com.yabo.vo.ThirdApiReqVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HeaderElement;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.Predicate;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Api(value = "configuration", tags = "属性配置管理接口")
@RestController
@RequestMapping("/configuration")
public class ConfigurationController extends BaseController {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private ConfigurationService configurationService;

	@Autowired
	private ConfigurationPrestrain configurationPrestrain;
	@Autowired
	private OperateTypeService operateTypeService;


	@ApiOperation(value = "配置列表接口")
	@RequestMapping(value = "/pageList", method = RequestMethod.GET)
	public Result getPageList(ConfigurationEntity configuration,
			@PageableDefault(sort = {"updateTime"}, size = 10, direction = Direction.DESC) Pageable pageable) {
		Specification<ConfigurationEntity> spec = (root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (StringUtils.isNoneBlank(configuration.getCode()))
				predicates.add(criteriaBuilder
						.like(root.get("code").as(String.class), "%" + configuration.getCode() + "%"));

			if (StringUtils.isNoneBlank(configuration.getValue()))
				predicates.add(criteriaBuilder
						.like(root.get("value").as(String.class), "%" + configuration.getValue() + "%"));

			return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
		};
		Page<ConfigurationEntity> page = configurationService.findAll(spec, pageable);
		List<ConfigurationEntity> list = page.getContent();
		for (ConfigurationEntity entity : list) {
			if (entity.getCode().equals("cmdb.fetch.token")) {
				String token = entity.getValue();
				if (StrUtil.isNotEmpty(token) && token.length() > 4) {
					String tokenLastfix = token.substring(token.length() - 4, token.length());
					entity.setValue("**********" + tokenLastfix);
					break;
				} else {
					entity.setValue("**********");
				}
			}

		}
		Page<ConfigurationEntity> newPage = new PageImpl(list, pageable, page.getTotalElements());
		return ResultUtil.success(newPage, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "配置列表接口")
	@RequestMapping(value = "/list", method = RequestMethod.GET)
	public Result getList() {
		ConfigurationEntity ex = new ConfigurationEntity();
		Example<ConfigurationEntity> example = Example.of(ex);

		Sort sort =Sort.by("updateTime").descending().and(Sort.by("code").ascending());
		List<ConfigurationEntity> list = configurationService.findAll(example, sort);

		return ResultUtil.success(list, ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "配置管理-新增配置", operType = "新增", operDesc = "新增配置")
	@ApiOperation(value = "新增配置接口")
	@RequestMapping(value = "/add", method = RequestMethod.PUT)
	public Result addUser(ConfigurationEntity configuration) {
		Optional<UserEntity> user = getUser();
		//判断该配置在数据库中是否已存在
		ConfigurationEntity econfiguration = configurationService.findByCode(configuration.getCode());
		if (econfiguration != null)
			return ResultUtil.error(ResponseCodeEnum.CONFIG_EXISTS);
		configuration.setCreateTime(LocalDateTime.now());
		configuration.setCreateUser(user.get().getId());
		configurationService.save(configuration);

		configurationPrestrain.init();

		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}

	@OperLog(operModul = "配置管理-修改配置", operType = "修改", operDesc = "修改配置")
	@ApiOperation(value = "更新配置接口")
	@RequestMapping(value = "/update", method = RequestMethod.POST)
	public Result update(ConfigurationEntity configuration) {
		Optional<UserEntity> user = getUser();
		if (StringUtils.isBlank(configuration.getId()))
			return ResultUtil.error(ResponseCodeEnum.CONFIG_ID_CAN_NOT_EMPTY);
		ConfigurationEntity c = configurationService.findById(configuration.getId());
		if (StringUtils.isNotBlank(configuration.getValue()))
			c.setValue(configuration.getValue());
		if (StringUtils.isNotBlank(configuration.getCode()))
			c.setCode(configuration.getCode());
		c.setRemark(configuration.getRemark());
		c.setUpdateTime(LocalDateTime.now());
		c.setUpdateUser(user.get().getId());
		configurationService.update(c);
		configurationPrestrain.init();
		return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
	}

	@OperLog(operModul = "配置管理-删除配置", operType = "删除", operDesc = "删除配置")
	@ApiOperation(value = "删除配置接口")
	@RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
	public Result delete(@PathVariable(required = true) String id) {
		ConfigurationEntity configuration = configurationService.findById(id);
		configurationService.delete(configuration);

		configurationPrestrain.init();

		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}

	@ApiOperation(value = "根据code获取值")
	@RequestMapping(value = "/code", method = RequestMethod.GET)
	public Result getConfCode(ConfigurationEntity configuration) {
		ConfigurationEntity econfiguration = configurationService.findByCode(configuration.getCode());
		return ResultUtil.success(econfiguration, ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "根据参数获取第三方接口数据", operType = "根据参数获取第三方接口数据", operDesc = "根据参数获取第三方接口数据", operFlag = false)
	@ApiOperation(value = "根据参数获取第三方接口数据")
	@RequestMapping(value = "/api", method = RequestMethod.GET)
	public Result getApiValue(String code, String url) {
		if (StringUtils.isBlank(code) || StringUtils.isBlank(url)) {
			return ResultUtil.error(ResponseCodeEnum.ILLEGAL_PARAMETERS);
		}
		try {
			url = URLDecoder.decode(url, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(CMDBUtil.getApiValue(code, url), ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "根据参数获取第三方接口数据POST", operType = "根据参数获取第三方接口数据POST", operDesc = "根据参数获取第三方接口数据POST", operFlag = false)
	@ApiOperation(value = "根据参数获取第三方接口数据POST")
	@RequestMapping(value = "/apiPost", method = RequestMethod.POST)
	public Result postApiValue(@RequestBody ThirdApiReqVo thirdApiReqVo) {
		if (StringUtils.isBlank(thirdApiReqVo.getProjectCode()) || StringUtils.isBlank(thirdApiReqVo.getUrl())) {
			return ResultUtil.error(ResponseCodeEnum.ILLEGAL_PARAMETERS);
		}
		return ResultUtil.success(CMDBUtil.postApiValue(thirdApiReqVo.getProjectCode(),thirdApiReqVo.getUrl(), thirdApiReqVo.getParamMap()),ResponseCodeEnum.SUCCESS);
	}
	
	
	@ApiOperation(value = "调用线上环境数据，方便测试用")
	@RequestMapping(value = "/apiOnline", method = RequestMethod.GET)
	public Result getApiOnlineValue(String href, String url) {
		return ResultUtil.success(CMDBUtil.getApiOnlineValue(href, url), ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "查询第三方接口数据", operType = "查询第三方接口数据", operDesc = "查询第三方接口数据", operFlag = false)
	@ApiOperation(value = "查询第三方接口数据")
	@PostMapping(value = "/queryThirdApi")
	public Result getThirdApi(@RequestBody ThirdApiReqVo thirdApiReqVo) {
		OperateTypeEntity entity = null;
		if (thirdApiReqVo.getMethod().equals("GET")) {
			List<OperateTypeEntity> operateEntities = operateTypeService
					.listByMethodAndProject(thirdApiReqVo.getProjectCode(), thirdApiReqVo.getMethod());
			String apiUrl = thirdApiReqVo.getUrl();
			entity = findExistEntity(operateEntities, apiUrl);
		} else {
			entity = operateTypeService.findByActionCodeAndEnable(thirdApiReqVo.getActionCode());
		}
		String method = thirdApiReqVo.getMethod().toLowerCase();
		if (entity != null) {
			return ResultUtil.success(entity, ResponseCodeEnum.SYSTEM_API_NEED_APPROVELED);
		} else if (method.equals(CommonConstants.WS_TYPE_WS) || method.equals(CommonConstants.WS_TYPE_WSS)) {
			return ResultUtil.success(entity, ResponseCodeEnum.THIRD_API_WS);
		} else {
			return ResultUtil.success(CMDBUtil.executeApiRequest(thirdApiReqVo.getProjectCode(), thirdApiReqVo.getUrl(),
					thirdApiReqVo.getMethod(), thirdApiReqVo.getParamMap()), ResponseCodeEnum.SUCCESS);
		}
	}

	private String getFilePath(HttpResponse response) {
		String filepath = "";
		String filename = getFileName(response);

		if (filename != null) {
			filepath += filename;
		} else {
			filepath += getRandomFileName();
		}
		return filepath;
	}

	/**
	 * 获取response header中Content-Disposition中的filename值
	 *
	 * @param response
	 * @return
	 */
	private String getFileName(HttpResponse response) {
		Header contentHeader = response.getFirstHeader("Content-Disposition");
		String filename = null;
		if (contentHeader != null) {
			HeaderElement[] values = contentHeader.getElements();
			if (values.length == 1) {
				NameValuePair param = values[0].getParameterByName("filename");
				if (param != null) {
					try {
						//filename=URLDecoder.decode(param.getValue(),"utf-8");
						filename = param.getValue();
					} catch (Exception e) {
						logger.error("get HttpResponse file name error {}", e.getMessage());
					}
				}
			}
		}
		return filename;
	}

	/**
	 * 获取随机文件名
	 *
	 * @return
	 */
	private String getRandomFileName() {
		return String.valueOf(System.currentTimeMillis());
	}

	private OperateTypeEntity findExistEntity(List<OperateTypeEntity> operateEntities, String apiUrl) {
		String regApiPath = "[\\{\\}]+";
		String regIdPath = "^[1-9]\\d*$";
		String regUUID16Path = "[0-9a-z]{16,16}";
		String regUUID32Path = "[0-9a-z]{32,32}";
		Pattern patternApiPath = Pattern.compile(regApiPath);
		Pattern patternIdPath = Pattern.compile(regIdPath);
		Pattern patternUUId16Path = Pattern.compile(regUUID16Path);
		Pattern patternUUId32Path = Pattern.compile(regUUID32Path);
		OperateTypeEntity entityExist = null;
		for (OperateTypeEntity entity : operateEntities) {
			boolean same = false;
			String urlPath = entity.getInterfaceParam();
			String[] pathArray = Stream.of(urlPath.trim().split("/")).filter(StrUtil::isNotEmpty)
					.toArray(String[]::new);
			String[] apiPathArray = Stream.of(apiUrl.trim().split("/")).filter(StrUtil::isNotEmpty)
					.toArray(String[]::new);
			//包含{}请求
			if (urlPath.indexOf("{") != -1) {
				//api 长度一致
				if (pathArray.length == apiPathArray.length) {
					List<Boolean> allFlag = new ArrayList<Boolean>(pathArray.length);
					for (int i = 0; i < pathArray.length; i++) {
						if (pathArray[i].equals(apiPathArray[i])) {
							allFlag.add(Boolean.TRUE);
							continue;
						} else {
							if (pathArray[i].indexOf("{") != -1) {
								//非数字和uuid匹配则不匹配，跳出判断下一个对象是否匹配
								if (patternIdPath.matcher(apiPathArray[i]).matches()) {
									allFlag.add(Boolean.TRUE);
								} else if (patternUUId16Path.matcher(apiPathArray[i]).matches()) {
									allFlag.add(Boolean.TRUE);
								} else if (patternUUId32Path.matcher(apiPathArray[i]).matches()) {
									allFlag.add(Boolean.TRUE);
								} else {
									allFlag.add(Boolean.FALSE);
								}
							} else {
								allFlag.add(Boolean.FALSE);
							}
						}
					}
					//除path路径外 url各部分都匹配
					if (!allFlag.contains(Boolean.FALSE)) {
						return entity;
					}
				} else {
					continue;
				}
			} else {
				if (urlPath.equals(apiUrl)) {
					logger.info("api url is not approval thirdVo url: {}, apiEntiry: {}", apiUrl,
							JSONUtil.toJsonStr(entity));
					return entity;
				} else {
					continue;
				}
			}
		}
		return null;
	}

}
