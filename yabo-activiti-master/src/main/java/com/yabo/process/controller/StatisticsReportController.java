package com.yabo.process.controller;

import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.PublishHistoryEntity;
import com.yabo.process.service.PublishHistoryService;
import com.yabo.process.service.WorkOrderService;
import com.yabo.process.service.WorkloadStatisticsService;
import com.yabo.util.CMDBUtil;
import com.yabo.util.DateFormateUtil;
import com.yabo.util.ExportExcelUtil;
import com.yabo.util.ExportExcelWrapper;
import com.yabo.util.ResultUtil;
import com.yabo.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

import java.text.SimpleDateFormat;
import java.util.*;


@RestController
@RequestMapping("/statisticsReport")
@Api(value = "statistics report API", tags = "统计报表")
public class StatisticsReportController extends BaseController {

	public static Logger log = LoggerFactory.getLogger(StatisticsReportController.class);

	@Autowired
	private WorkOrderService workOrderService;

	@Autowired
	private PublishHistoryService publishHistoryService;

	@Autowired
	private WorkloadStatisticsService workloadStatisticsService;

	@ApiOperation("工单耗时统计")
	@PostMapping("/workOrderTimeOut")
	public ResultVo<Page<WorkOrderTimeOutVo>> findAllWorkOrderTimeOut(WorkOrderTimeOutReq workOrderTimeOutReq,
								@PageableDefault(sort = {"startTime"}, size = 10, direction = Sort.Direction.DESC) Pageable pageable) {
		Page<WorkOrderTimeOutVo> workOrderTimeOutPage = workOrderService.findPageWorkOrderTimeOut(workOrderTimeOutReq,pageable);
		return ResultVo.success(workOrderTimeOutPage);
	}

	@ApiOperation("工单耗时统计导出")
	@PostMapping("/workOrderTimeOutExcel")
	public void workOrderTimeOutExcel(HttpServletResponse response, WorkOrderTimeOutReq workOrderTimeOutReq){
		try {
			List<WorkOrderTimeOutVo> workOrderTimeOutList = workOrderService.findAllWorkOrderTimeOut(workOrderTimeOutReq);
			String[] columnNames = { "流程编号","所属流程", "流程发起时间", "期望时间","工单响应人","工单响应时间","工单处理人", "工单预计完成时间",
					"工单处理完成时间", "流程结束时间","工单响应耗时","工单处理耗时","流程验收耗时", "流程总耗时","当前状态","超时统计"};
			String fileName = "workOrderTimeOut";
			ExportExcelWrapper<WorkOrderTimeOutVo> util = new ExportExcelWrapper<>();
			util.exportExcel(fileName, fileName, columnNames, workOrderTimeOutList, response, ExportExcelUtil.EXCEl_FILE_2007);
		}catch(Exception e) {
			log.error("=====workOrderTimeOutExcel error======{}",e.getMessage());
		}
	}

	@SuppressWarnings("unchecked")
	@ApiOperation(value = "发布系统报表概览", notes = "查询日期段需默认本月")
	@PostMapping("/publishReportOverview")
	public Result<String> publishReportOverview(@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
																	@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate) {
		if(ObjectUtils.allNotNull(beginDate,endDate)){
			String url = "/publish/rollback/oa/publishReportOverview?beginDate="+beginDate+"&endDate="+endDate;
			String resultMsg = CMDBUtil.getApiValue("publish-new-java", url);
			return ResultUtil.success(resultMsg,ResponseCodeEnum.SUCCESS);
		}
		return  ResultUtil.success(ResponseCodeEnum.DATE_CANNOT_NULL);
	}

	@ApiOperation(value = "获取发布系统报表所有的项目")
	@GetMapping("/getPublishReportAllProject")
	public ResultVo<List<String>> getPublishReportAllProject() {
		List<String> allProject = publishHistoryService.getAllProject();
		return ResultVo.success(allProject);
	}

	@ApiOperation(value = "按项目统计报表", notes = "查询日期段需默认本月")
	@PostMapping("/publishReportByProject")
	public ResultVo<List<PublishHistoryEntity>> publishReportOverview(@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
																   @ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate,
																   @ApiParam(required = false, value = "项目名;全部:空") @RequestParam(name = "project", required = false) String project) {
		Date begin = DateFormateUtil.parseStringToDate(beginDate);
		Date end = DateFormateUtil.parseStringToDate(endDate);
		if(ObjectUtils.allNotNull(begin,end)){
			//按项目名称查询统计各类字段总数
			List<PublishHistoryEntity> publishHistoryList = publishHistoryService.countTotalGroupByProject(begin, end, project);
			return ResultVo.success(publishHistoryList);
		}
		return ResultVo.error(ResponseCodeEnum.DATE_FORMAT_FAIL);
	}

	@ApiOperation(value = "按项目统计报表导出", notes = "查询日期段需默认本月")
	@PostMapping("/publishReportByProjectExcel")
	public void publishReportByProjectExcel(HttpServletResponse response,
									      @ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
										  @ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate,
										  @ApiParam(required = false, value = "项目名;全部:空") @RequestParam(name = "project", required = false) String project) {
		Date begin = DateFormateUtil.parseStringToDate(beginDate);
		Date end = DateFormateUtil.parseStringToDate(endDate);
		if(ObjectUtils.allNotNull(begin,end)){
			List<PublishReportByProjectExcelVo> publishHistoryExcelVoList = new ArrayList<>();
			try {
				//按项目名称查询统计各类字段总数
				List<PublishHistoryEntity> publishHistoryList = publishHistoryService.countTotalGroupByProject(begin, end, project);
				publishHistoryList.forEach(publishHistory -> {
					publishHistoryExcelVoList.add(new PublishReportByProjectExcelVo(publishHistory));
				});
				String[] columnNames = { "项目","发布总数", "预发环境", "预发占比","生产环境","生产占比","发布操作数", "发布占比","回滚操作数", "回滚占比"};
				String fileName = "publishHistoryByProject";
				ExportExcelWrapper<PublishReportByProjectExcelVo> util = new ExportExcelWrapper<>();
				util.exportExcel(fileName, fileName, columnNames, publishHistoryExcelVoList, response, ExportExcelUtil.EXCEl_FILE_2007);
			}catch(Exception e) {
				log.error("=====publishReportByProjectExcel error======{}",e.getMessage());
			}
		}
	}

	@ApiOperation(value = "按环境统计报表", notes = "查询日期段需默认本月")
	@PostMapping("/publishReportByEnv")
	public ResultVo<List<PublishReportByEnvExcelVo>> publishReportByEnv(@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
																   @ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate) {
		Date begin = DateFormateUtil.parseStringToDate(beginDate);
		Date end = DateFormateUtil.parseStringToDate(endDate);
		if(ObjectUtils.allNotNull(begin,end)){
			//按环境查询统计各类字段总数
			List<PublishReportByEnvExcelVo> voList = publishHistoryService.countPublishHistoryByEnv(begin, end);
			return ResultVo.success(voList);
		}
		return ResultVo.error(ResponseCodeEnum.DATE_FORMAT_FAIL);
	}

	@ApiOperation(value = "按环境统计报表导出", notes = "查询日期段需默认本月")
	@PostMapping("/publishReportByEnvExcel")
	public void publishReportByEnvExcel(HttpServletResponse response,
										@ApiParam(required = true, value = "起始日期;格式:yyyy-MM-dd") @RequestParam(name = "beginDate") String beginDate,
										@ApiParam(required = true, value = "截止日期;格式:yyyy-MM-dd") @RequestParam(name = "endDate") String endDate) {
		Date begin = DateFormateUtil.parseStringToDate(beginDate);
		Date end = DateFormateUtil.parseStringToDate(endDate);
		if(ObjectUtils.allNotNull(begin,end)){
			try {
				//按环境查询统计各类字段总数
				List<PublishReportByEnvExcelVo> voList = publishHistoryService.countPublishHistoryByEnv(begin, end);
				String[] columnNames = { "环境类型","发布数", "环境占比", "发布操作数","发布占比","回滚操作数","回滚占比"};
				String fileName = "publishHistoryByEnv";
				ExportExcelWrapper<PublishReportByEnvExcelVo> util = new ExportExcelWrapper<>();
				util.exportExcel(fileName, fileName, columnNames, voList, response, ExportExcelUtil.EXCEl_FILE_2007);
			}catch(Exception e) {
				log.error("=====publishReportByEnvExcel error======{}",e.getMessage());
			}
		}
	}



	/**
	 *  工作量统计
	 */
	@ApiOperation(value = "工作量统计", notes = "工作量统计")
	@PostMapping("/workloadStatistics")
	public Result getWorkloadStatistics(@RequestBody Map<String,Object> param) {

		Map<String, Map<String, Map<String, Integer>>> data = workloadStatisticsService.findWordload(param);
		return ResultUtil.success(data, ResponseCodeEnum.GET_SUCCESS);
	}


	@ApiOperation(value = "按环境统计报表导出", notes = "查询日期段需默认本月")
	@GetMapping("/exportExcel")
	public void exportExcel(HttpServletResponse response, @RequestParam String startDate, @RequestParam String endDate, @RequestParam String groupId){

		HashMap<String , Object> param = new HashMap<>();
		List<String> groupIdList = new ArrayList<>();
		groupIdList.add(groupId);
		param.put("startDate", startDate);
		param.put("endDate", endDate);
		param.put("groupIdList", groupIdList);
		workloadStatisticsService.exportExcel(response, param, groupId);

	}



	/**
	 *  工作量统计 -- 仅供工作量系统调用
	 */
	@ApiOperation(value = "工作量系统-工作量统计", notes = "工作量系统-工作量统计")
	@GetMapping("/workloadMessage")
	public Result getWorkloadMessage(@RequestParam String startDate,@RequestParam String endDate) {

		List<Map<String, Object>> list = workloadStatisticsService.getWorkloadMessage(startDate, endDate);
		return ResultUtil.success(list,ResponseCodeEnum.GET_SUCCESS);
	}
}
