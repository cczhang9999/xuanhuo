package com.yabo.process.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.interceptor.OperLog;
import com.yabo.process.entity.DomainOfflineEntity;
import com.yabo.process.entity.DomainOnlineEntity;
import com.yabo.process.service.DomainOfflineService;
import com.yabo.process.service.DomainOnlineService;
import com.yabo.process.service.ServerOfflineService;
import com.yabo.process.service.ServerOnlineService;
import com.yabo.system.entity.UserEntity;
import com.yabo.util.*;
import com.yabo.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jline.internal.Log;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

@Api(value = "batch import API", tags = "批量导入接口")
@RestController
@RequestMapping("/batch")
public class BatchImportController extends BaseController {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private DomainOfflineService domainOfflineService;

	@Autowired
	private DomainOnlineService domainOnlineService;

	@Autowired
	private ServerOfflineService serverOfflineService;

	@Autowired
	private ServerOnlineService serverOnlineService;

	@ApiOperation(value = "模板下载")
	@GetMapping(value = "/downloadTemplate/{type}")
	public void downloadTemplate(HttpServletResponse response, @PathVariable String type) throws IOException {
		File file = null;
		String filePath = ConfigurationPrestrain.configurations.get("upload.dir");
		switch (type) {
			case "machineOnline":
				file = new File(filePath + "服务器上线列表.xlsx");
				break;
			case "machineOffline":
				file = new File(filePath + "服务器下线列表.xlsx");
				break;
			case "onlineService":
				file = new File(filePath + "服务器上线初始列表.xlsx");
				break;
			case "domainOnline":
				file = new File(filePath + "域名上线列表.xlsx");
				break;
			case "networkApply":
				file = new File(filePath + "访问公网申请模板.xlsx");
				break;
			case "intranetThrough":
				file = new File(filePath + "内网网段打通模板.xlsx");
				break;
			case "outNetWhitening":
				file = new File(filePath + "出网加白申请模板.xlsx");
				break;
			case "intNetWhitening":
				file = new File(filePath + "进网加白申请模板.xlsx");
				break;
			case "portMapping":
				file = new File(filePath + "端口映射申请模板.xlsx");
				break;
			case "exportMapping":
				file = new File(filePath + "出口映射申请模板.xlsx");
				break;
			case "test":
				file = new File(filePath + "访问公网申请模板.xlsx");
				break;
			case "networkResourceApply":
				file = new File(filePath + "机房申请物理机资源模板.xlsx");
			default:
				break;
		}

		response.setContentType("application/octet-stream;charset=UTF-8");
		//	response.setContentType("application/vnd.ms-excel;charset=utf-8");
		response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
		response.setCharacterEncoding("UTF-8");
		response.setHeader("Content-Length", "" + file.length());
		byte[] buffer = new byte[1024];
		FileInputStream fis = null;
		BufferedInputStream bis = null;
		OutputStream os = null;//输出流
		os = response.getOutputStream();
		fis = new FileInputStream(file);
		bis = new BufferedInputStream(fis);
		int i = 0;
		while ((i = bis.read(buffer)) != -1) {
			os.write(buffer, 0, i);
		}
		os.flush();
		bis.close();
		fis.close();
		os.close();
	}

	@ApiOperation(value = "单文件上传")
	@PostMapping(value = "/upload")
	public Result upload(@RequestParam("file") MultipartFile file) throws Exception {
		if (file.isEmpty())
			return ResultUtil.error(ResponseCodeEnum.ERROR);
		String fileName = file.getOriginalFilename();
		String filePath = ConfigurationPrestrain.configurations.get("upload.dir");
		File f = new File(filePath);
		if (!f.exists())
			f.mkdirs();
		File dest = new File(filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName);
		try {
			file.transferTo(dest);
			return ResultUtil
					.success(filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName,
							ResponseCodeEnum.SUCCESS);
		} catch (IllegalStateException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.error(ResponseCodeEnum.ERROR);
	}

	/**
	 * IDC网络对接流程模板上传
	 * @param file
	 * @param type
	 * @return
	 * @throws Exception
	 */

	@ApiOperation(value = "根据类型上传文件，用于IDC网络需求流程")
	@PostMapping(value = "/uploadIdc/{type}")
	public Result uploadIdc(@RequestParam("file") MultipartFile file, @PathVariable String type) throws Exception {
		Optional<UserEntity> user = getUser();
		if(!StringUtils.equals("92", user.get().getId()) && !StringUtils.equals("5091", user.get().getId())){
			return ResultUtil.error(ResponseCodeEnum.INTERFACE_PERMISSION_NONE);
		}
		if (file.isEmpty())
			return ResultUtil.error(ResponseCodeEnum.ERROR);
		String fileName = "";
		switch (type) {
			case "1":
				fileName = "NAT申请.xlsx";
				break;
			case "2":
				fileName = "机房访问加白.xlsx";
				break;
			case "3":
				fileName = "项目互访.xlsx";
				break;
			case "4":
				fileName = "临时或永久上网申请.xlsx";
				break;
			case "5":
				fileName = "WAF GCP需求.xlsx";
				break;
			case "6":
				fileName = "线路切换.xlsx";
				break;
			case "7":
				fileName = "域名及公网加白.xlsx";
				break;
			case "8":
				fileName = "NAT线路删除申请.xlsx";
				break;
			case "9":
				fileName = "服务器上线明细.xlsx";
				break;
			case "10":
				fileName = "机房申请物理机资源模板.xlsx";
			default:
				break;
		}
		String filePath = ConfigurationPrestrain.configurations.get("upload.dir");
		File f = new File(filePath);
		if (!f.exists())
			f.mkdirs();
		File dest = new File(filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName);
		try {
			file.transferTo(dest);
			return ResultUtil
					.success(filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName,
							ResponseCodeEnum.SUCCESS);
		} catch (IllegalStateException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.error(ResponseCodeEnum.ERROR);
	}

	/**
	 * IDC网络对接流程模板下载
	 * @param response
	 * @param type
	 * @throws IOException
	 */
	@OperLog(operModul = "IDC网络对接流程模板下载", operType = "IDC网络对接流程模板下载", operDesc = "IDC网络对接流程模板下载", operFlag = false)
	@ApiOperation(value = "IDC网络对接流程模板下载")
	@GetMapping(value = "/downloadIdc/{type}")
	public void downloadIdc(HttpServletResponse response, @PathVariable String type) throws IOException {
		File file = null;
		String filePath = ConfigurationPrestrain.configurations.get("upload.dir");
		switch (type) {
			case "1":
				file = new File(filePath + "NAT申请.xlsx");
				break;
			case "2":
				file = new File(filePath + "机房访问加白.xlsx");
				break;
			case "3":
				file = new File(filePath + "项目互访.xlsx");
				break;
			case "4":
				file = new File(filePath + "临时或永久上网申请.xlsx");
				break;
			case "5":
				file = new File(filePath + "WAF GCP需求.xlsx");
				break;
			case "6":
				file = new File(filePath + "线路切换.xlsx");
				break;
			case "7":
				file = new File(filePath + "域名及公网加白.xlsx");
				break;
			case "8":
				file = new File(filePath + "NAT线路删除申请.xlsx");
				break;
			case "9":
				file = new File(filePath + "服务器上线明细.xlsx");
				break;
			default:
				break;
		}
		response.setContentType("application/octet-stream;charset=UTF-8");
		response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
		response.setCharacterEncoding("UTF-8");
		response.setHeader("Content-Length", "" + file.length());
		byte[] buffer = new byte[1024];
		FileInputStream fis = null;
		BufferedInputStream bis = null;
		OutputStream os = null;//输出流
		os = response.getOutputStream();
		fis = new FileInputStream(file);
		bis = new BufferedInputStream(fis);
		int i = 0;
		while ((i = bis.read(buffer)) != -1) {
			os.write(buffer, 0, i);
		}
		os.flush();
		bis.close();
		fis.close();
		os.close();
	}

	@ApiOperation(value = "服务器上线批量导入")
	@PostMapping(value = "/machineOnline")
	public Result machineOnline(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (!ObjectUtils.isEmpty(row.getCell(0))) { //主机名必须是字符串并且不为空
					rowMap.put("host", row.getCell(0).getStringCellValue());
					if (!row.getCell(0).getCellType().equals(CellType.STRING)||ObjectUtils.isEmpty(row.getCell(0).getStringCellValue())) {
						break;
					}
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(1))) {
					rowMap.put("ipClaim", row.getCell(1).getCellType().equals(CellType.STRING) ?
							row.getCell(1).getStringCellValue() :
							row.getCell(1).getNumericCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(2))) {
					rowMap.put("CPU", row.getCell(2).getCellType().equals(CellType.STRING) ?
							row.getCell(2).getStringCellValue() :
							row.getCell(2).getNumericCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(3))) {
					rowMap.put("ram", row.getCell(3).getCellType().equals(CellType.STRING) ?
							row.getCell(3).getStringCellValue() :
							row.getCell(3).getNumericCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(4))) {
					rowMap.put("disk", row.getCell(4).getCellType().equals(CellType.STRING) ?
							row.getCell(4).getStringCellValue() :
							row.getCell(4).getNumericCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(5))) {
					rowMap.put("plateform", row.getCell(5).getCellType().equals(CellType.STRING) ?
							row.getCell(5).getStringCellValue() :
							row.getCell(5).getNumericCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(6))) {
					rowMap.put("number", row.getCell(6).getCellType().equals(CellType.STRING) ?
							row.getCell(6).getStringCellValue() :
							row.getCell(6).getNumericCellValue());
				}
				if (!ObjectUtils.isEmpty(row.getCell(7))) {
					rowMap.put("area", row.getCell(7).getStringCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(8))) {
					rowMap.put("system", row.getCell(8).getStringCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(9))) {
					rowMap.put("load", row.getCell(9).getCellType().equals(CellType.STRING) ?
							row.getCell(9).getStringCellValue() :
							row.getCell(9).getNumericCellValue());
				}
					
				if (!ObjectUtils.isEmpty(row.getCell(10))) {
					rowMap.put("other", row.getCell(10).getStringCellValue());
				}
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "服务器上线批量导入")
	@PostMapping(value = "/onlineService")
	public Result onlineService(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			logger.info("服务器上线批量导入:excel解析开始");
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			logger.info("服务器上线批量导入:获取第一个表单页");
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();
			logger.info("服务器上线批量导入:跳过第一行，表头行");
			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (ObjectUtils.isEmpty(row.getCell(0))) {
					break;
				}
				if (!ObjectUtils.isEmpty(row.getCell(0))) {
					rowMap.put("domainName", row.getCell(0).getStringCellValue());
				    logger.info("主机名："+row.getCell(0).getStringCellValue());
					//校验主机名是否重复
					String content = CMDBUtil.searchServerByInfo(row.getCell(0).getStringCellValue(),null,null);
					logger.info("cmdb内容："+content);
					if (StringUtils.isNoneBlank(content)) {
						JSONObject obj = JSON.parseObject(content);
						if (obj.getIntValue("code") == 0) {
							@SuppressWarnings("unchecked") List<Map<String, Object>> serverList = obj
									.getObject("data", ArrayList.class);
							if (serverList.size() > 0) {
								rowMap.put("domainNameRepeat", true);
							}
						}
					}

				}
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("domainInnerIP", row.getCell(1).getStringCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("domainOuterIP", row.getCell(2).getStringCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(3)))
					rowMap.put("plateform", row.getCell(3).getStringCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(4)))
					rowMap.put("remark", row.getCell(4).getStringCellValue());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
				
			}
		} catch (NotOfficeXmlFileException e) {
			return ResultUtil.error(ResponseCodeEnum.ERROR, "无法识别文件");
		} catch (Exception e) {
			return ResultUtil.error(ResponseCodeEnum.ERROR, e.getMessage());
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}


	@ApiOperation(value = "服务器下线批量导入")
	@PostMapping(value = "/machineOffline")
	public Result machineOffline(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (!ObjectUtils.isEmpty(row.getCell(0)))
					rowMap.put("domainName", row.getCell(0).toString());
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("innerIP", row.getCell(1).toString());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("outerIP", row.getCell(2).toString());
				if (!ObjectUtils.isEmpty(row.getCell(3)))
					rowMap.put("remark", row.getCell(3).toString());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "域名上线批量导入")
	@PostMapping(value = "/domainOnline")
	public Result domainOnline(@RequestParam("file") MultipartFile file) {
		List<List<Map<String, Object>>> listMap = new ArrayList<List<Map<String, Object>>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				List<Map<String, Object>> valueMap = new ArrayList<Map<String, Object>>();
				XSSFRow row = sheet.getRow(i);
				if (!ObjectUtils.isEmpty(row.getCell(0))) {
					Map<String, Object> columnMap = new HashMap<String, Object>();
					columnMap.put("id", "domainKey");
					columnMap.put("name", "域名列表");
					columnMap.put("value", row.getCell(0).toString());
					valueMap.add(columnMap);
				}
				if (!ObjectUtils.isEmpty(row.getCell(1))) {
					Map<String, Object> columnMap = new HashMap<String, Object>();
					columnMap.put("id", "originIP");
					columnMap.put("name", "回源地址");
					columnMap.put("value", row.getCell(1).toString());
					valueMap.add(columnMap);
				}
				if (!ObjectUtils.isEmpty(row.getCell(2))) {
					Map<String, Object> columnMap = new HashMap<String, Object>();
					columnMap.put("id", "originProtocol");
					columnMap.put("name", "回源协议");
					columnMap.put("value", row.getCell(2).toString());
					valueMap.add(columnMap);
				}
				if (!ObjectUtils.isEmpty(row.getCell(3))) {
					Map<String, Object> columnMap = new HashMap<String, Object>();
					columnMap.put("id", "originPort");
					columnMap.put("name", "回源端口");
					columnMap.put("value", row.getCell(3).toString());
					valueMap.add(columnMap);
				}
				if (valueMap.size() > 0) {
					listMap.add(valueMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "访问公网申请批量导入")
	@PostMapping(value = "/networkApply")
	public Result networkApply(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (ObjectUtils.isEmpty(row.getCell(1))) {
					break;
				}
				if (!ObjectUtils.isEmpty(row.getCell(0)))
					rowMap.put("project", row.getCell(0).getCellType().equals(CellType.STRING) ?
							row.getCell(0).getStringCellValue() :
							row.getCell(0).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("engine_room", row.getCell(1).getCellType().equals(CellType.STRING) ?
							row.getCell(1).getStringCellValue() :
							row.getCell(1).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("openIP", row.getCell(2).getCellType().equals(CellType.STRING) ?
							row.getCell(2).getStringCellValue() :
							row.getCell(2).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(3))) {
					//  java.util.Date date = sdf.parse(row.getCell(3).getDateCellValue());
					SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					// dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8"));
					rowMap.put("applicationTime", dateFormat.format(row.getCell(3).getDateCellValue()));
				}
				if (!ObjectUtils.isEmpty(row.getCell(4)))
					rowMap.put("applicationDate", row.getCell(4).getCellType().equals(CellType.STRING) ?
							row.getCell(4).getStringCellValue() :
							row.getCell(4).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(5)))
					rowMap.put("remark", row.getCell(5).getCellType().equals(CellType.STRING) ?
							row.getCell(5).getStringCellValue() :
							row.getCell(5).getNumericCellValue());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "内网网段打通批量导入")
	@PostMapping(value = "/intranetThrough")
	public Result intranetThrough(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (ObjectUtils.isEmpty(row.getCell(1))) {
					break;
				}
				if (!ObjectUtils.isEmpty(row.getCell(0)))
					rowMap.put("project", row.getCell(0).getCellType().equals(CellType.STRING) ?
							row.getCell(0).getStringCellValue() :
							row.getCell(0).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("engine_room", row.getCell(1).getCellType().equals(CellType.STRING) ?
							row.getCell(1).getStringCellValue() :
							row.getCell(1).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("protocol", row.getCell(2).getCellType().equals(CellType.STRING) ?
							row.getCell(2).getStringCellValue() :
							row.getCell(2).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(3)))
					rowMap.put("intranetIP", row.getCell(3).getCellType().equals(CellType.STRING) ?
							row.getCell(3).getStringCellValue() :
							row.getCell(3).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(4)))
					rowMap.put("sourcePort", row.getCell(4).getCellType().equals(CellType.STRING) ?
							row.getCell(4).getStringCellValue() :
							row.getCell(4).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(5)))
					rowMap.put("targetIP", row.getCell(5).getCellType().equals(CellType.STRING) ?
							row.getCell(5).getStringCellValue() :
							row.getCell(5).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(6)))
					rowMap.put("purposePort", row.getCell(6).getCellType().equals(CellType.STRING) ?
							row.getCell(6).getStringCellValue() :
							row.getCell(6).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(7)))
					rowMap.put("mutualVisits", row.getCell(7).getCellType().equals(CellType.STRING) ?
							row.getCell(7).getStringCellValue() :
							row.getCell(7).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(8)))
					rowMap.put("explanation", row.getCell(8).getCellType().equals(CellType.STRING) ?
							row.getCell(8).getStringCellValue() :
							row.getCell(8).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(9)))
					rowMap.put("remark", row.getCell(9).getCellType().equals(CellType.STRING) ?
							row.getCell(9).getStringCellValue() :
							row.getCell(9).getNumericCellValue());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "出网加白批量导入")
	@PostMapping(value = "/outNetWhitening")
	public Result outNetWhitening(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (ObjectUtils.isEmpty(row.getCell(1))) {
					break;
				}
				if (!ObjectUtils.isEmpty(row.getCell(0)))
					rowMap.put("project", row.getCell(0).getCellType().equals(CellType.STRING) ?
							row.getCell(0).getStringCellValue() :
							row.getCell(0).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("engine_room", row.getCell(1).getCellType().equals(CellType.STRING) ?
							row.getCell(1).getStringCellValue() :
							row.getCell(1).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("protocol", row.getCell(2).getCellType().equals(CellType.STRING) ?
							row.getCell(2).getStringCellValue() :
							row.getCell(2).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(3)))
					rowMap.put("intranetIP", row.getCell(3).getCellType().equals(CellType.STRING) ?
							row.getCell(3).getStringCellValue() :
							row.getCell(3).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(4)))
					rowMap.put("networkIP", row.getCell(4).getCellType().equals(CellType.STRING) ?
							row.getCell(4).getStringCellValue() :
							row.getCell(4).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(5)))
					rowMap.put("purposePort", row.getCell(5).getCellType().equals(CellType.STRING) ?
							row.getCell(5).getStringCellValue() :
							row.getCell(5).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(6)))
					rowMap.put("sourceIntranet", row.getCell(6).getCellType().equals(CellType.STRING) ?
							row.getCell(6).getStringCellValue() :
							row.getCell(6).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(7)))
					rowMap.put("natStrategy", row.getCell(7).getCellType().equals(CellType.STRING) ?
							row.getCell(7).getStringCellValue() :
							row.getCell(7).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(8)))
					rowMap.put("explanation", row.getCell(8).getCellType().equals(CellType.STRING) ?
							row.getCell(8).getStringCellValue() :
							row.getCell(8).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(9)))
					rowMap.put("remark", row.getCell(9).getCellType().equals(CellType.STRING) ?
							row.getCell(9).getStringCellValue() :
							row.getCell(9).getNumericCellValue());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "进网加白批量导入")
	@PostMapping(value = "/intNetWhitening")
	public Result intNetWhitening(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (ObjectUtils.isEmpty(row.getCell(1))) {
					break;
				}
				if (!ObjectUtils.isEmpty(row.getCell(0)))
					rowMap.put("project", row.getCell(0).getCellType().equals(CellType.STRING) ?
							row.getCell(0).getStringCellValue() :
							row.getCell(0).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("engine_room", row.getCell(1).getCellType().equals(CellType.STRING) ?
							row.getCell(1).getStringCellValue() :
							row.getCell(1).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("protocol", row.getCell(2).getCellType().equals(CellType.STRING) ?
							row.getCell(2).getStringCellValue() :
							row.getCell(2).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(3)))
					rowMap.put("lineType", row.getCell(3).getCellType().equals(CellType.STRING) ?
							row.getCell(3).getStringCellValue() :
							row.getCell(3).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(4)))
					rowMap.put("networkIP", row.getCell(4).getCellType().equals(CellType.STRING) ?
							row.getCell(4).getStringCellValue() :
							row.getCell(4).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(5)))
					rowMap.put("accessIP", row.getCell(5).getCellType().equals(CellType.STRING) ?
							row.getCell(5).getStringCellValue() :
							row.getCell(5).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(6)))
					rowMap.put("purposePort", row.getCell(6).getCellType().equals(CellType.STRING) ?
							row.getCell(6).getStringCellValue() :
							row.getCell(6).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(7)))
					rowMap.put("whitelist", row.getCell(7).getCellType().equals(CellType.STRING) ?
							row.getCell(7).getStringCellValue() :
							row.getCell(7).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(8)))
					rowMap.put("explanation", row.getCell(8).getCellType().equals(CellType.STRING) ?
							row.getCell(8).getStringCellValue() :
							row.getCell(8).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(9)))
					rowMap.put("remark", row.getCell(9).getCellType().equals(CellType.STRING) ?
							row.getCell(9).getStringCellValue() :
							row.getCell(9).getNumericCellValue());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "端口映射批量导入")
	@PostMapping(value = "/portMapping")
	public Result portMapping(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (ObjectUtils.isEmpty(row.getCell(1))) {
					break;
				}
				if (!ObjectUtils.isEmpty(row.getCell(0)))
					rowMap.put("project", row.getCell(0).getCellType().equals(CellType.STRING) ?
							row.getCell(0).getStringCellValue() :
							row.getCell(0).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("engine_room", row.getCell(1).getCellType().equals(CellType.STRING) ?
							row.getCell(1).getStringCellValue() :
							row.getCell(1).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("protocol", row.getCell(2).getCellType().equals(CellType.STRING) ?
							row.getCell(2).getStringCellValue() :
							row.getCell(2).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(3)))
					rowMap.put("innerIP", row.getCell(3).getCellType().equals(CellType.STRING) ?
							row.getCell(3).getStringCellValue() :
							row.getCell(3).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(4)))
					rowMap.put("innerPort", row.getCell(4).getCellType().equals(CellType.STRING) ?
							row.getCell(4).getStringCellValue() :
							row.getCell(4).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(5)))
					rowMap.put("purposePort", row.getCell(5).getCellType().equals(CellType.STRING) ?
							row.getCell(5).getStringCellValue() :
							row.getCell(5).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(6)))
					rowMap.put("whiteList", row.getCell(6).getCellType().equals(CellType.STRING) ?
							row.getCell(6).getStringCellValue() :
							row.getCell(6).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(7)))
					rowMap.put("doubleLine", row.getCell(7).getCellType().equals(CellType.STRING) ?
							row.getCell(7).getStringCellValue() :
							row.getCell(7).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(8)))
					rowMap.put("permanent", row.getCell(8).getCellType().equals(CellType.STRING) ?
							row.getCell(8).getStringCellValue() :
							row.getCell(8).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(9))) {
					SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					rowMap.put("closeTime", dateFormat.format(row.getCell(9).getDateCellValue()));
				}
				if (!ObjectUtils.isEmpty(row.getCell(10)))
					rowMap.put("remark", row.getCell(10).getCellType().equals(CellType.STRING) ?
							row.getCell(10).getStringCellValue() :
							row.getCell(10).getNumericCellValue());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "专用出口映射批量导入")
	@PostMapping(value = "/exportMapping")
	public Result exportMapping(@RequestParam("file") MultipartFile file) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		try {
			XSSFWorkbook sheets = new XSSFWorkbook(file.getInputStream());
			XSSFSheet sheet = sheets.getSheetAt(0);//获取第一个表单页
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {//跳过第一行，表头行
				Map<String, Object> rowMap = new HashMap<String, Object>();
				XSSFRow row = sheet.getRow(i);
				if (ObjectUtils.isEmpty(row.getCell(0))) {
					break;
				}
				if (!ObjectUtils.isEmpty(row.getCell(0)))
					rowMap.put("innerIP", row.getCell(0).getCellType().equals(CellType.STRING) ?
							row.getCell(0).getStringCellValue() :
							row.getCell(0).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(1)))
					rowMap.put("doubleLine", row.getCell(1).getCellType().equals(CellType.STRING) ?
							row.getCell(1).getStringCellValue() :
							row.getCell(1).getNumericCellValue());
				if (!ObjectUtils.isEmpty(row.getCell(2)))
					rowMap.put("remark", row.getCell(2).getCellType().equals(CellType.STRING) ?
							row.getCell(2).getStringCellValue() :
							row.getCell(2).getNumericCellValue());
				if (rowMap.size() > 0) {
					listMap.add(rowMap);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return ResultUtil.success(listMap, ResponseCodeEnum.SUCCESS);
	}

	/**
	 * 导出域名下线信息
	 * @param request
	 * @param response
	 * @param startTime
	 * @param endTime
	 */

	@RequestMapping(value = "/get/domainOfflineExcel", method = RequestMethod.GET)
	public void domainOfflineExcel(HttpServletRequest request, HttpServletResponse response,
			DomainOfflineEntity domainOffline, Date startTime, Date endTime) {
		try {
			List<Map<String, String>> list = domainOfflineService
					.selectDomainOfflineTimeExcel(domainOffline.getProject(), domainOffline.getTagGroup(),
							domainOffline.getDomain(), domainOffline.getTag(), startTime, endTime);
			List<DomainOfflineInfo> list1 = new ArrayList<DomainOfflineInfo>();
			for (Map<String, String> map : list) {
				DomainOfflineInfo domainOfflineInfo = new DomainOfflineInfo();
				domainOfflineInfo.setDomain(map.get("domain"));
				domainOfflineInfo.setOfflineTime(DateFormateUtil.getTimeZoneDateStr(map.get("offlineTime")));
				domainOfflineInfo.setProject(map.get("project"));
				domainOfflineInfo.setRemark(map.get("remark"));
				domainOfflineInfo.setTag(map.get("tag"));
				domainOfflineInfo.setTagGroup(map.get("tagGroup"));
				list1.add(domainOfflineInfo);

			}
			String[] columnNames = {"下线域名", "下线时间", "所属项目", "所属标签", "所属标签分组", "下线原因"};
			String fileName = "domainOfflineInfo";
			ExportExcelWrapper<DomainOfflineInfo> util = new ExportExcelWrapper<DomainOfflineInfo>();
			util.exportExcel(fileName, fileName, columnNames, list1, response, ExportExcelUtil.EXCEl_FILE_2007);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 导出域名上线信息
	 * @param request
	 * @param response
	 * @param startTime
	 * @param endTime
	 */

	@RequestMapping(value = "/get/domainOnlineExcel", method = RequestMethod.GET)
	public void domainOnlineExcel(HttpServletRequest request, HttpServletResponse response,
			DomainOnlineEntity domainOnline, Date startTime, Date endTime) {
		try {
			List<Map<String, String>> list = domainOnlineService
					.selectDomainOnlineTimeExcel(domainOnline.getProject(), domainOnline.getDomain(),
							domainOnline.getTag(), startTime, endTime);
			List<DomainOnlineInfo> list1 = new ArrayList<DomainOnlineInfo>();
			for (Map<String, String> map : list) {
				DomainOnlineInfo domainOnlineInfo = new DomainOnlineInfo();
				domainOnlineInfo.setDomain(map.get("domain"));
				domainOnlineInfo.setOfflineTime(DateFormateUtil.getTimeZoneDateStr(map.get("onlineTime")));
				domainOnlineInfo.setProject(map.get("project"));
				domainOnlineInfo.setRemark(map.get("remark"));
				domainOnlineInfo.setTag(map.get("tag"));
				list1.add(domainOnlineInfo);

			}

			String[] columnNames = {"上线域名", "上线时间", "所属项目", "所属标签", "备注"};
			String fileName = "domainOnlineInfo";
			ExportExcelWrapper<DomainOnlineInfo> util = new ExportExcelWrapper<DomainOnlineInfo>();
			util.exportExcel(fileName, fileName, columnNames, list1, response, ExportExcelUtil.EXCEl_FILE_2007);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 导出服务器下线信息
	 * @param request
	 * @param response
	 * @param startTime
	 * @param endTime
	 */
	@RequestMapping(value = "/get/serviceOfflineExcel", method = RequestMethod.GET)
	public void serviceOfflineExcel(HttpServletRequest request, HttpServletResponse response,
			ServerOfflineInfo serverOfflineInfo, Date startTime, Date endTime) {
		try {
			List<Map<String, String>> list = serverOfflineService
					.selectServerOfflineTimeExcel(serverOfflineInfo.getServerName(), startTime, endTime);
			List<ServerOfflineInfo> list1 = new ArrayList<ServerOfflineInfo>();
			for (Map<String, String> map : list) {
				ServerOfflineInfo serverOfflineInfo1 = new ServerOfflineInfo();
				serverOfflineInfo1.setServerName(map.get("serverName"));
				serverOfflineInfo1.setOfflineTime(DateFormateUtil.getTimeZoneDateStr(map.get("offlineTime")));
				serverOfflineInfo1.setInnerIP(map.get("innerIP"));
				serverOfflineInfo1.setOuterIP(map.get("outerIP"));
				list1.add(serverOfflineInfo1);

			}

			String[] columnNames = {"服务器主机名", "服务器内网IP", "服务器外网IP", "服务器下线时间"};
			String fileName = "ServerOfflineInfo";
			ExportExcelWrapper<ServerOfflineInfo> util = new ExportExcelWrapper<ServerOfflineInfo>();
			util.exportExcel(fileName, fileName, columnNames, list1, response, ExportExcelUtil.EXCEl_FILE_2007);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 导出服务器上线信息
	 * @param request
	 * @param response
	 * @param startTime
	 * @param endTime
	 */
	@RequestMapping(value = "/get/serverOnlineExcel", method = RequestMethod.GET)
	public void serverOnlineExcel(HttpServletRequest request, HttpServletResponse response,
			ServerOnlineInfo serverOnlineInfo, Date startTime, Date endTime) {
		try {
			List<Map<String, String>> list = serverOnlineService
					.selectServerOnlineTimeExcel(serverOnlineInfo.getServerName(), startTime, endTime);
			List<ServerOnlineInfo> list1 = new ArrayList<ServerOnlineInfo>();
			for (Map<String, String> map : list) {
				ServerOnlineInfo serverOnlineInfo1 = new ServerOnlineInfo();
				serverOnlineInfo1.setServerName(map.get("serverName"));
				serverOnlineInfo1.setOfflineTime(DateFormateUtil.getTimeZoneDateStr(map.get("offlineTime")));
				serverOnlineInfo1.setInnerIP(map.get("innerIP"));
				serverOnlineInfo1.setOuterIP(map.get("outerIP"));
				list1.add(serverOnlineInfo1);
			}
			String[] columnNames = {"服务器主机名", "服务器内网IP", "服务器外网IP", "服务器下线时间"};
			String fileName = "serverOnlineInfo";
			ExportExcelWrapper<ServerOnlineInfo> util = new ExportExcelWrapper<ServerOnlineInfo>();
			util.exportExcel(fileName, fileName, columnNames, list1, response, ExportExcelUtil.EXCEl_FILE_2007);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
