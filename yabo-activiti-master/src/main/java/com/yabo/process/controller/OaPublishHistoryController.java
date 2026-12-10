package com.yabo.process.controller;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.service.ProcessPublishHisService;
import com.yabo.process.vo.ConsoleLogVO;
import com.yabo.process.vo.CustomPlusPageVO;
import com.yabo.process.vo.JenkinsJobHistoryNewVO;
import com.yabo.process.vo.QueryHistoryDTO;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.CMDBUtil;
import com.yabo.util.ResultUtil;
import com.yabo.vo.JenkinsJobHistoryVO;
import com.yabo.vo.Result;
import com.yabo.vo.ResultVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/9/14 9:46
 */
@Api(value = "publish history", tags = "OA流程发布历史接口")
@RestController
@RequestMapping("/publish/hisitory")
public class OaPublishHistoryController extends BaseController {
	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private ProcessPublishHisService processPublishHisService;

	@PostMapping("/pageOa")
	@ApiOperation(value = "OA分页查询发布历史列表")
	ResultVo pageOaHistory(@RequestBody QueryHistoryDTO dto) {
		if ("1".equals(dto.getType())) {
			UserEntity user = getUser().orElse(null);
			if (user != null) {
				dto.setOperator(user.getName());
			} else {
				return ResultVo.error(ResponseCodeEnum.ERROR);
			}
		}
		CustomPlusPageVO page = dto.getPage();
		long pages = page.getPages();
		page.setCurrent(pages);
		String resultMsg = CMDBUtil.postApiValue("publish-new-java", "/publish/history/pageOa", dto);
		ResultVo<CustomPlusPageVO<JenkinsJobHistoryNewVO>> infoVOResult = JSONUtil.parseObj(resultMsg)
				.toBean(new TypeReference<ResultVo<CustomPlusPageVO<JenkinsJobHistoryNewVO>>>() {
				});
		return infoVOResult;
	}

	@GetMapping("/releaseLog")
	@ApiOperation(value = "获取日志")
	ResultVo<ConsoleLogVO> releaseLog(@RequestParam("id") String id,
			@RequestParam(value = "bufferSize", required = false) Integer bufferSize) {
		bufferSize = bufferSize == null ? 0 : bufferSize;
		String url = "/publish/history/log/" + id + "?bufferSize=" + bufferSize;
		String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
		ResultVo<ConsoleLogVO> infoVOResult = JSONUtil.parseObj(resultMsg).toBean(new TypeReference<ResultVo<ConsoleLogVO>>() {
		});
		return infoVOResult;
	}

	@GetMapping("/buildDetail")
	@ApiOperation(value = "获取发布历史详情")
	public ResultVo<JenkinsJobHistoryVO> findHistoryDetailsById(@RequestParam(name = "id", required = true) Integer id) {
		String url = "/publish/history/detail/" + id;
		String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);

		ResultVo<JenkinsJobHistoryVO> infoVOResult = JSONUtil.parseObj(resultMsg)
				.toBean(new TypeReference<ResultVo<JenkinsJobHistoryVO>>() {
				});
		return infoVOResult;
	}

	@GetMapping("/getReleaseId")
	@ApiOperation(value = "获取发布ID")
	public Result find(@RequestParam("proId") String proId) {
		List<String> hisId = processPublishHisService.findHistoryIdByProId(proId);
		return ResultUtil.success(hisId, ResponseCodeEnum.SUCCESS);
	}


}

