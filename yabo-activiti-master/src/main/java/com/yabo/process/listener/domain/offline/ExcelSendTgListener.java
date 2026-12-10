package com.yabo.process.listener.domain.offline;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.response.SendResponse;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.TelegramBotUtil;
import com.yabo.util.UnicodeUtils;
import com.yabo.vo.DomainInfoVO;
import com.yabo.vo.ResultVo;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.Expression;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.repository.ProcessDefinition;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: TODO
 * @author leiz
 * @date 2022/8/17 13:46
 */
public class ExcelSendTgListener implements ExecutionListener {
	private static final long serialVersionUID = 1L;
	UserService userService = ApplicationContextUtil.getObject(UserService.class);
	private Expression chatCode;
	private Logger logger = LoggerFactory.getLogger(ExcelSendTgListener.class);

	@Override
	public void notify(DelegateExecution delegateTask) throws IOException {
		String chatCodeValue = chatCode == null ? "" : (String) chatCode.getValue(delegateTask);
		ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);
		RepositoryService repositoryService = ApplicationContextUtil.getObject(RepositoryService.class);
		String token = ConfigurationPrestrain.configurations.get("domainoffline.excel.telegram.bot.token") == null ?
				"" :
				ConfigurationPrestrain.configurations.get("domainoffline.excel.telegram.bot.token");
		long chatId =
				chatCodeValue == null ? 0L : Long.valueOf(ConfigurationPrestrain.configurations.get(chatCodeValue));
//		TelegramBot bot = TelegramBotUtil.getBot(token);
		String processInstanceId = delegateTask.getProcessInstanceId();

		logger.info("------" + "chatCodeValue:{},------processInstanceId:{}", chatCodeValue, processInstanceId);
		ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
		LocalDateTime applyTime = processApplyEntity.getApplyTime();
		String applyUser = processApplyEntity.getUserName();
		String detail = processApplyEntity.getDetail();
		List<Object> detailJson = JSONArray.parseArray(detail);
		String domainContent = "";
		String domainType = "";
		if (detailJson.size() == 1) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(0);
			logger.info("获取域名下线流程业务参数：【{}】", JSONUtil.toJsonStr(detailListMap));
			for (Map<String, Object> mapDetail : detailListMap) {
				logger.info("域名下线流程变量【{}】", mapDetail);
				if ("domain".equals(mapDetail.get("id"))) {
					domainContent = mapDetail.get("value").toString();
					logger.info("域名【{}】", domainContent);

				}
				//domainType
				else if ("domainType".equals(mapDetail.get("id"))) {
					domainType = mapDetail.get("value").toString();
					logger.info("域名类型【{}】", domainType);
				} else {
					continue;
				}
			}
		}
		String[] domains = domainContent.replaceAll(" ", ",").replaceAll("[\\t\\n\\r]", ",").replaceAll("，", ",")
				.split(",");
		Map<String, VariableInstance> exeMap = delegateTask.getVariableInstances();
		logger.info("域名下线流程域名列表【{}】", JSONUtil.toJsonStr(domains));
		VariableInstance title = exeMap.get("processTitle");
		String processDefinitionId = delegateTask.getProcessDefinitionId();
		//找到当前流程定义最新的发布版本ID
		ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionId(processDefinitionId).singleResult();
		String processName = processDefinition.getName().replace(" ", "");
		logger.info("=============processName：{}", processName);
		if (title != null && StringUtils.isNotBlank(title.getTextValue())) {
			processName += "-" + title.getTextValue().replace(" ", "");
		}
		if (processName.contains(":")) {
			processName.replace(":", "");
		}
		logger.info("=============processName：{}", processName);
		String filePath = ConfigurationPrestrain.configurations.get("upload.dir");
		Path dir = Paths.get(filePath, processInstanceId);
		logger.info("=============文件路径：{}", dir);
		Boolean telegramIsOpen = ConfigurationPrestrain.configurations.containsKey("task.notify.telegram.open") ?
				StringUtils.isBlank(ConfigurationPrestrain.configurations.get("task.notify.telegram.open")) ?
						false :
						Boolean.valueOf(ConfigurationPrestrain.configurations.get("task.notify.telegram.open")) :
				false;
		if (Files.notExists(dir)) {
			logger.info("=============创建文件路径：{}", dir);
			Files.createDirectories(dir);
		}
		Path excelFilePath = Paths.get(dir.toString(), processName + ".xls");
		if (telegramIsOpen && StringUtils.isNotBlank(token)) {
			String domainParam = CollectionUtil.join(Arrays.asList(domains.clone()), ",");
			domainParam = "[" + domainParam + "]";
			String url = "/v2/domain_tag?domain_list=" + domainParam;
			String domainsInfo = CMDBUtil.getApiValue("domain2", url);
			ResultVo<List<DomainInfoVO>> infoVOResult = JSONUtil.parseObj(UnicodeUtils.unicodeToStr(domainsInfo))
					.toBean(new TypeReference<ResultVo<List<DomainInfoVO>>>() {
					});
			logger.info("调用cmdb接口【{}】响应【{}】", url, JSONUtil.toJsonStr(infoVOResult));
			if (infoVOResult.getCode() == 1) {
				return;
			}
			List<DomainInfoVO> domainInfoList = infoVOResult.getData();
			if (domains != null && domains.length > 5) {
				if (!Files.exists(excelFilePath)) {
					logger.info("=============创建文件：{}", excelFilePath);
					Path excelFile = Files.createFile(excelFilePath);
					Workbook workbook = null;
					FileOutputStream fileOutputStream = null;
					try {
						workbook = new HSSFWorkbook();
						//2、创建一个工作表
						Sheet sheet = workbook.createSheet("下线域名列表");
						//3、创建一个行（1,1）
						Row row1 = sheet.createRow(0);
						//4、创建一个单元格
						Cell cell11 = row1.createCell(0);
						cell11.setCellValue("域名");
						Cell cell12 = row1.createCell(1);
						cell12.setCellValue("域名类型");
						Cell cell13 = row1.createCell(2);
						cell13.setCellValue("关联项目");
						Cell cell14 = row1.createCell(3);
						cell14.setCellValue("关联标签分组");
						Cell cell15 = row1.createCell(4);
						cell15.setCellValue("标签名称");
						Cell cell16 = row1.createCell(5);
						cell16.setCellValue("申请人");
						Cell cell17 = row1.createCell(6);
						cell17.setCellValue("申请时间");
						Cell cell18 = row1.createCell(7);
						cell18.setCellValue("流程编号");
						int i = 1;
						for (String domainItem : domains) {
							DomainInfoVO domain = domainInfoList.stream()
									.filter(x -> x.getDomainName().equals(domainItem)).findFirst().orElse(null);
							if (domain != null) {
								Row rowDomain = sheet.createRow(i);
								//4、创建一个单元格
								Cell cellDomain1 = rowDomain.createCell(0);
								cellDomain1.setCellValue(domain.getDomainName());
								Cell cellDomain2 = rowDomain.createCell(1);
								cellDomain2.setCellValue(domainType);
								Cell cellDomain3 = rowDomain.createCell(2);
								cellDomain3.setCellValue(
										domain.getProjectName() == null || domain.getProjectName().size() == 0 ?
												"" :
												CollectionUtil.join(domain.getProjectName(), ","));
								Cell cellDomain4 = rowDomain.createCell(3);
								cellDomain4.setCellValue(
										domain.getGroupName() == null || domain.getGroupName().size() == 0 ?
												"" :
												CollectionUtil.join(domain.getGroupName(), ","));
								Cell cellDomain5 = rowDomain.createCell(4);
								cellDomain5.setCellValue(domain.getTags() == null || domain.getTags().size() == 0 ?
										"" :
										CollectionUtil.join(domain.getTags(), ","));
								Cell cellDomain6 = rowDomain.createCell(5);
								cellDomain6.setCellValue(applyUser);
								Cell cellDomain7 = rowDomain.createCell(6);
								cellDomain7.setCellValue(applyTime.toString());
								Cell cellDomain8 = rowDomain.createCell(7);
								cellDomain8.setCellValue(processInstanceId);
								i++;
							}
						}
						//生成一张表（IO流）03版本就是使用xls结尾，07版本就是使用xlsx结尾！
						fileOutputStream = new FileOutputStream(excelFile.toFile());
						//写入流
						workbook.write(fileOutputStream);
						//关闭流
						fileOutputStream.close();
					} catch (Exception ex) {
						logger.error("域名下线生成域名下线表格列表失败,【{}】", ex.getMessage());
					} finally {
						if (fileOutputStream != null) {
							fileOutputStream.close();
						}
						if (workbook != null) {
							workbook.close();
						}
					}
				}
				logger.info("域名列表文件已生成，发送域名下线列表文件【{}】", excelFilePath);
//				SendResponse sendResp = TelegramBotUtil.sendFile(bot, chatId, excelFilePath.toString());
//				logger.info("发送小飞机文件返回【{}】", JSONUtil.toJsonStr(sendResp));
//				if (sendResp.isOk()) {
//					logger.info("发送域名下线表格【{}】成功", excelFilePath);
//				} else {
//					logger.info("发送域名下线表格【{}】失败", excelFilePath);
//				}
			} else if (domains != null && domains.length < 6) {
//				StringBuilder strBuilder = new StringBuilder();
//				strBuilder.append("--------域名下线列表信息--------\n");
//				strBuilder.append("--下线域名---域名类型---关联项目-----\n");
//				for (String domainItem : domains) {
//					DomainInfoVO domain = domainInfoList.stream().filter(x -> x.getDomainName().equals(domainItem))
//							.findFirst().orElse(null);
//					if (domain != null) {
//						strBuilder.append(String
//								.format("  %s           %s             %s\n", domain.getDomainName(), domainType,
//										domain.getProjectName() == null || domain.getProjectName().size() == 0 ?
//												"" :
//												CollectionUtil.join(domain.getProjectName(), ",")));
//					}
//				}
//				strBuilder.append("\n");
//				TelegramBotUtil.sendMessage(bot, chatId, strBuilder.toString());
			} else {
				logger.error("域名下线列表为空=============");
			}
		}
	}
}