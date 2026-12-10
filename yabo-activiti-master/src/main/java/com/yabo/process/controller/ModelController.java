package com.yabo.process.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.exception.BusinessException;
import com.yabo.interceptor.OperLog;
import com.yabo.process.constant.ProcessConstant;
import com.yabo.process.entity.*;
import com.yabo.process.pagemodel.PageModel;
import com.yabo.process.service.*;
import com.yabo.process.vo.FlowElementExtendVO;
import com.yabo.process.vo.ModelVO;
import com.yabo.system.service.RoleProcessRelationService;
import com.yabo.util.DiagramUtil;
import com.yabo.util.ResultUtil;
import com.yabo.util.XmlUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.activiti.bpmn.converter.BpmnXMLConverter;
import org.activiti.bpmn.model.*;
import org.activiti.editor.language.json.converter.BpmnJsonConverter;
import org.activiti.engine.ActivitiException;
import org.activiti.engine.ProcessEngines;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.Deployment;
import org.activiti.engine.repository.Model;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Api(value = "activiti API", tags = "流程模型接口")
@RestController
@RequestMapping("/model")
public class ModelController extends BaseController {

	protected static final Logger logger = LoggerFactory.getLogger(ModelController.class);

	@Autowired
	RepositoryService repositoryService;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private FormService formService;

	@Autowired
	private FormPropertyService formPropertyService;

	@Autowired
	private EnumValueService enumValueService;

	@Autowired
	private ModelCategoryService modelCategoryService;

	@Autowired
	private ModelCategoryRelationService modelCategoryRelationService;

	@Autowired
	private RoleProcessRelationService roleProcessRelationService;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;

	@ApiOperation(value = "模型列表接口")
	@RequestMapping(value = "/pageList", method = RequestMethod.GET)
	//	@Cacheable(value="model", key="targetClass")
	public Result getPagelist(@PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) {
		List<Model> mList = repositoryService.createModelQuery().orderByCreateTime().desc()
				.listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
		int total = repositoryService.createModelQuery().list().size();
		List<PageModel> modelList = mList.parallelStream().map(model -> {
			return new PageModel(model.getId(), model.getName(), model.getKey(), model.getCategory(),
					model.getCreateTime(), model.getLastUpdateTime(), model.getVersion(), model.getMetaInfo(),
					model.getDeploymentId(), model.getTenantId(), model.hasEditorSource(), model.hasEditorSourceExtra(),
					DiagramUtil.generatePngByModelId(model.getId()));
		}).collect(Collectors.toList());
		Page<PageModel> modelPage = new PageImpl<PageModel>(modelList, pageable, total);
		return ResultUtil.success(modelPage, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "模型配置统计节点")
	@RequestMapping(value = "/statisticNodeConfig", method = RequestMethod.POST)
	public Result configModeNodeStatisticOperator(@RequestBody List<String> modelKeySids) {
		if (modelKeySids == null || modelKeySids.size() == 0) {
			if (stringRedisTemplate.hasKey(ProcessConstant.PROCESS_NODE_ASSIGN_STATISTIC_REDIS_KEY)) {
				Boolean result = stringRedisTemplate.delete(ProcessConstant.PROCESS_NODE_ASSIGN_STATISTIC_REDIS_KEY);
				if (result) {
					return ResultUtil.success(ResponseCodeEnum.SUCCESS);
				} else {
					return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE);
				}

			} else {
				return ResultUtil.error(ResponseCodeEnum.EXCEPTION_CODE);
			}
		} else {
			String redisValue = ArrayUtil.join(modelKeySids.stream().map(x -> x.trim()).toArray(), ",");
			stringRedisTemplate.opsForValue().set(ProcessConstant.PROCESS_NODE_ASSIGN_STATISTIC_REDIS_KEY, redisValue);
			return ResultUtil.success(ResponseCodeEnum.SUCCESS);
		}
	}

	@ApiOperation(value = "模型节点统计审批人配置树")
	@RequestMapping(value = "/statisticNodeTree", method = RequestMethod.GET)
	@OperLog(operModul = "模型管理-获取模型节点统计配置树", operType = "查询", operDesc = "查询配置树信息")
	public Result<List<PageModel>> modelStatisticNodeTree() {
		try {
			long startTime = System.currentTimeMillis();

			List<Model> mList = repositoryService.createModelQuery().orderByCreateTime().desc().list();
			String assignModelKeyNode = stringRedisTemplate.opsForValue()
					.get(ProcessConstant.PROCESS_NODE_ASSIGN_STATISTIC_REDIS_KEY);
			long endTime = System.currentTimeMillis();
			//处理时间
			long costTime = endTime - startTime;
			logger.info("请求createModelQuery assignModelKeyNode=========={}", costTime);
			Map<String, List<String>> modelConfigNodeMap = Optional.ofNullable(assignModelKeyNode)
					.map(x -> Arrays.stream(x.split(",")).collect(Collectors
							.toMap(k -> k.split(":")[0], v -> Arrays.stream(v.split(":")).collect(Collectors.toList()),
									(x1, x2) -> x2))).orElse(new HashMap<>());
			List<PageModel> modelList = mList.stream().map(model -> {
				PageModel pageModel = new PageModel(model.getId(), model.getName(), model.getKey(), model.getCategory(),
						model.getCreateTime(), model.getLastUpdateTime(), model.getVersion(), model.getDeploymentId(),
						model.getTenantId());
				Map<String, Object> modelElementsMap = getMainAndSubNodesByKey(model.getKey());
				List<HashMap<String, Object>> mainNodes = modelElementsMap.get("main") != null ?
						(List<HashMap<String, Object>>) modelElementsMap.get("main") :
						Collections.emptyList();
				List<HashMap<String, Object>> subNodes = modelElementsMap.get("sub") != null ?
						(List<HashMap<String, Object>>) modelElementsMap.get("sub") :
						Collections.emptyList();
				List<FlowElement> mainFlowElements = mainNodes.stream().map(x -> (FlowElement) x.get("node"))
						.collect(Collectors.toList());
				Map<String, List<FlowElementExtendVO>> subNodeMap = new HashMap<>();
				for (HashMap<String, Object> entry : subNodes) {
					String subName = entry.get("title").toString();
					List<HashMap<String, Object>> nodes = (List<HashMap<String, Object>>) entry.get("nodes");
					List<FlowElementExtendVO> elements = new ArrayList<>();
					for (HashMap<String, Object> entryNode : nodes) {
						FlowElementExtendVO vo = BeanUtil
								.copyProperties((FlowElement) entryNode.get("node"), FlowElementExtendVO.class);
						elements.add(vo);
					}
					subNodeMap.put(subName, elements);
				}

				List<FlowElementExtendVO> mainFlowElementVOS = new ArrayList<>();
				if (modelConfigNodeMap.containsKey(model.getKey())) {
					pageModel.setStatisticAssign(true);
				}
				for (FlowElement element : mainFlowElements) {
					List<String> nodeElementsSid = modelConfigNodeMap.get(model.getKey());
					FlowElementExtendVO mainFlowElementVO = BeanUtil.copyProperties(element, FlowElementExtendVO.class);
					if (nodeElementsSid != null && nodeElementsSid.contains(element.getId())) {
						mainFlowElementVO.setStatisticAssign(true);
					}
					mainFlowElementVOS.add(mainFlowElementVO);
				}

				for (Map.Entry<String, List<FlowElementExtendVO>> elementEntry : subNodeMap.entrySet()) {
					if (elementEntry == null) {
						continue;
					}
					List<String> nodeElementsSid = modelConfigNodeMap.get(model.getKey());
					elementEntry.getValue().forEach(x -> {
						if (nodeElementsSid != null && nodeElementsSid.contains(x.getId())) {
							x.setStatisticAssign(true);
						}
					});
				}
				pageModel.setMainFlowElements(mainFlowElementVOS);
				pageModel.setSubNodes(subNodeMap);

				return pageModel;
			}).collect(Collectors.toList());
			//结束时间
			long endTime1 = System.currentTimeMillis();
			//处理时间
			long costTime1 = endTime - endTime1;
			logger.info("请求pageModel====={}", costTime1);
			return ResultUtil.success(modelList, ResponseCodeEnum.SUCCESS);
		} catch (Exception ex) {
			logger.error("query node statistic operator error for 【】", ex.getMessage());
			return ResultUtil.error(ResponseCodeEnum.ERROR);
		}
	}

	@ApiOperation(value = "查询所有模型")
	@RequestMapping(value = "/all", method = RequestMethod.GET)
	public Result getAll() {
		List<Model> mList = repositoryService.createModelQuery().orderByCreateTime().desc().list();
		List<ModelVO> models = mList.stream().map(model -> new ModelVO(model.getId(), model.getName(), model.getKey())).collect(Collectors.toList());
		return ResultUtil.success(models, ResponseCodeEnum.SUCCESS);
	}

	@ApiOperation(value = "模型列表接口")
	@RequestMapping(value = "/list", method = RequestMethod.GET)
	public Result getlist2(@PageableDefault(sort = {"createTime"}, size = 12, direction = Direction.DESC) Pageable pageable,@RequestParam(value = "modelName",required = false) String modelName ) {
		long count;
		List<Model> pageList;
		if (StringUtils.isEmpty(modelName)) {
			 count = repositoryService.createModelQuery().count();
			 pageList = repositoryService.createModelQuery().orderByCreateTime().desc().listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
		} else {

			count = repositoryService.createModelQuery().modelNameLike("%" + modelName.toUpperCase() + "%").count();
			pageList = repositoryService.createModelQuery().modelNameLike("%" + modelName.toUpperCase() + "%").orderByCreateTime().desc().listPage(pageable.getPageNumber() * pageable.getPageSize(), pageable.getPageSize());
		}
		List<PageModel> modelPageList = pageList.parallelStream().map(model -> new PageModel(model.getId(), model.getName(), model.getKey(), model.getCategory(),
				model.getCreateTime(), model.getLastUpdateTime(), model.getVersion(), model.getMetaInfo(),
				model.getDeploymentId(), model.getTenantId(), model.hasEditorSource(), model.hasEditorSourceExtra(),
				DiagramUtil.generatePngByModelId(model.getId()))).collect(Collectors.toList());

		Page<PageModel> modelPage = new PageImpl<>(modelPageList, pageable, count);
		return ResultUtil.success(modelPage, ResponseCodeEnum.GET_SUCCESS);
	}

	@OperLog(operModul = "模型管理-新增模型信息", operType = "新增", operDesc = "新增模型信息")
	@ApiOperation(value = "创建模型接口")
	@GetMapping(value = "/create")
	@CacheEvict(value = "model", allEntries = true)
	public Result createModel(@RequestParam("description") String description, @RequestParam("name") String name,
			@RequestParam("key") String key,
			@RequestParam(name = "modelCategoryId", required = true) String modelCategoryId) {
		RepositoryService repositoryService = ProcessEngines.getDefaultProcessEngine().getRepositoryService();
		//初始化一个空模型
		Model model = repositoryService.newModel();

		//设置一些默认信息
		int revision = 1;

		ObjectNode modelNode = objectMapper.createObjectNode();
		modelNode.put("name", name);
		modelNode.put("description", description);
		modelNode.put("revision", revision);

		// 根据ID找到选择的分类
		ModelCategoryEntity modelCategoryEntity = modelCategoryService.findById(modelCategoryId);
		String category = modelCategoryEntity.getCategoryKey();
		modelNode.put("category", category);

		model.setName(name);
		model.setKey(key);
		model.setCategory(category);
		model.setMetaInfo(modelNode.toString());

		repositoryService.saveModel(model);
		String id = model.getId();

		// 填充 模型-模型分类 关系数据
		ModelCategoryRelationEntity modelCategoryRelationEntity = new ModelCategoryRelationEntity();
		modelCategoryRelationEntity.setModelId(model.getId());
		modelCategoryRelationEntity.setModelName(name);
		modelCategoryRelationEntity.setModelCategoryId(modelCategoryId);
		modelCategoryRelationEntity.setModelCategoryName(modelCategoryEntity.getCategoryName());
		int currentMaxSerialNumber = modelCategoryRelationService.getMaxModelSerialNumber(modelCategoryId);
		modelCategoryRelationEntity.setModelSerialNumber(currentMaxSerialNumber + 1);
		modelCategoryRelationService.save(modelCategoryRelationEntity);

		//完善ModelEditorSource
		ObjectNode editorNode = objectMapper.createObjectNode();
		editorNode.put("id", "canvas");
		editorNode.put("resourceId", "canvas");
		ObjectNode stencilSetNode = objectMapper.createObjectNode();
		stencilSetNode.put("namespace", "http://b3mn.org/stencilset/bpmn2.0#");
		editorNode.set("stencilset", stencilSetNode);
		try {
			logger.info("id:"+id +",editorNode"+editorNode.toString());
			byte[] bytes = editorNode.toString().getBytes("utf-8");
			logger.info("bytes:"+bytes);
			repositoryService.addModelEditorSource(id, bytes);
//			repositoryService.addModelEditorSource(id, editorNode.toString().getBytes("utf-8"));
			logger.info("执行完成");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

		return ResultUtil.success("modeler.html?modelId=" + id, ResponseCodeEnum.SUCCESS);
	}

	@OperLog(operModul = "模型管理-删除模型信息", operType = "删除", operDesc = "删除模型信息")
	@ApiOperation(value = "删除模型接口")
	@DeleteMapping(value = "/delete/{id}")
	@CacheEvict(value = "model", allEntries = true)
	@Transactional
	public Result deleteModel(@PathVariable(required = true) String id) {
		Model model = repositoryService.createModelQuery().modelId(id).singleResult();
		if(ObjectUtils.isEmpty(model)){
			return ResultUtil.error(ResponseCodeEnum.MODEL_CATEGORY_RELATION_MODEL_ID_ERROR);
		}
		//删除角色与流程的关联关系
		roleProcessRelationService.deleteByProcessId(model.getKey());
		Optional.ofNullable(StringUtils.isNotBlank(model.getDeploymentId()))
				.map(deploymentId -> repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey(model.getKey()).list()).filter(pds -> pds.size() > 0).ifPresent(
				processDefinitions -> processDefinitions.stream()
						.map(processDefinition -> processDefinition.getDeploymentId())
						.forEach(deployId -> repositoryService.deleteDeployment(deployId, true)));

		repositoryService.deleteModel(id);

		// 如果模型部署过，同时删除节点表单信息
		if (model.getDeploymentId() != null) {
			formService.removeByModelKey(model.getKey());
		}

		// 删除 模型-模型关系 数据
		modelCategoryRelationService.removeByModelId(id);
		return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
	}

	@OperLog(operModul = "模型管理-修改模型信息", operType = "修改", operDesc = "修改模型信息")
	@ApiOperation(value = "更新模型接口")
	@PostMapping(value = "/update/{id}")
	public Result updateModel(@PathVariable(required = true) String id) {
		return ResultUtil.success("modeler.html?modelId=" + id, ResponseCodeEnum.SUCCESS);
	}

	/**
	 * 模型部署
	 * @param id
	 * @return
	 */
	@OperLog(operModul = "模型管理-部署模型信息", operType = "部署", operDesc = "部署模型信息")
	@ApiOperation(value = "部署模型接口")
	@PostMapping(value = "/deploy/{id}")
	public Result deployModel(@PathVariable(required = true) String id) {
		Model model = repositoryService.getModel(id);
		Result result = new Result();
		try {
			ObjectNode modelNode = (ObjectNode) new ObjectMapper()
					.readTree(repositoryService.getModelEditorSource(model.getId()));
			byte[] bpmnBytes = null;
			BpmnModel bpmnModel = new BpmnJsonConverter().convertToBpmnModel(modelNode);

			Collection<FlowElement> flowElements = bpmnModel.getMainProcess().getFlowElements();

			for (FlowElement e : flowElements) {
				if (e instanceof StartEvent || e instanceof UserTask) {
					if (!passExam(e, model.getKey())) {
						return ResultUtil.error(ResponseCodeEnum.MODEL_FORM_CONFIG_ERROR);
					}
				}
				if (e instanceof SubProcess) {
					Collection<FlowElement> subFlowElements = ((SubProcess) e).getFlowElements();
					for (FlowElement ele : subFlowElements) {
						if (ele instanceof UserTask) {
							if (!passExam(e, model.getKey())) {
								return ResultUtil.error(ResponseCodeEnum.MODEL_FORM_CONFIG_ERROR);
							}
						}
					}

				}
			}

			bpmnBytes = new BpmnXMLConverter().convertToXML(bpmnModel);
			String processName = model.getName() + ".bpmn20.xml";
			//部署模型
			Deployment deployment = repositoryService.createDeployment().name(model.getName())
					.addString(processName, new String(bpmnBytes, "utf-8")).deploy();
			model.setDeploymentId(deployment.getId());
			repositoryService.saveModel(model);
			result = ResultUtil.success(ResponseCodeEnum.DEPLOY_SUCCESS);
		} catch (Exception e) {
			e.printStackTrace();
			result = ResultUtil.error(ResponseCodeEnum.DEPLOY_MODEL_FAIL);
		}
		return result;
	}

	private boolean passExam(FlowElement e, String modelKey) {
		FormEntity form = null;
		List<FormProperty> formPropertys = new ArrayList<FormProperty>();
		if (e instanceof StartEvent) {
			form = formService.findByModelKeyAndNodeId(modelKey, e.getId());
			if (form == null) {
				return false;
			}
			StartEvent startEvent = (StartEvent) e;
			formPropertys = startEvent.getFormProperties();
		} else if (e instanceof UserTask) {
			form = formService.findByModelKeyAndNodeId(modelKey, e.getId());
			if (form == null) {
				return false;
			}
			UserTask userTask = (UserTask) e;
			formPropertys = userTask.getFormProperties();
		} else if (e instanceof SubProcess) {
			Collection<FlowElement> subFlowElements = ((SubProcess) e).getFlowElements();
			for (FlowElement ele : subFlowElements) {
				if (ele instanceof UserTask) {
					form = formService.findByModelKeyAndNodeId(modelKey, ele.getId());
					if (form == null) {
						return false;
					}
					UserTask userTask = (UserTask) ele;
					formPropertys = userTask.getFormProperties();
				}
			}
		}

		String configuration = form.getConfiguration();
		List<Object> configs = JSONArray.parseArray(configuration);
		List<String> fields = new ArrayList<String>();
		if (configs.size() > 0) {
			for (Object obj : configs) {
				@SuppressWarnings("unchecked") Map<String, Object> config = (Map<String, Object>) obj;
				fields.add((String) config.get("idField"));
			}
		}
		for (FormProperty formProperty : formPropertys) {
			if (!fields.contains(formProperty.getId())) {
				return false;
			}
		}
		return true;
	}

	@ApiOperation(value = "模型查看")
	@RequestMapping(value = "/{modelId}/json", method = RequestMethod.GET, produces = "application/json")
	public ObjectNode getEditorJson(@PathVariable String modelId) {

		ObjectNode modelNode = null;

		Model model = repositoryService.getModel(modelId);
		log.info("模型信息： " + model);
		if (model != null) {
			try {
				if (StringUtils.isNotEmpty(model.getMetaInfo())) {
					modelNode = (ObjectNode) objectMapper.readTree(model.getMetaInfo());
				} else {
					modelNode = objectMapper.createObjectNode();
					modelNode.put("name", model.getName());
				}
				logger.info("modelNode:" + modelNode);
				modelNode.put("modelId", model.getId());
				ObjectNode editorJsonNode = (ObjectNode) objectMapper
						.readTree(new String(repositoryService.getModelEditorSource(model.getId()), "utf-8"));
				modelNode.set("model", editorJsonNode);
			} catch (Exception e) {
				log.error("Error creating model JSON", e);
				throw new ActivitiException("Error creating model JSON", e);
			}
		}

		return modelNode;
	}

	@OperLog(operModul = "模型管理-新增流程定义", operType = "新增", operDesc = "新增流程定义")
	@ApiOperation(value = "保存流程定义")
	@RequestMapping(value = "/{modelId}/save", method = RequestMethod.PUT)
	@ResponseStatus(value = HttpStatus.OK)
	@CacheEvict(value = "model", allEntries = true)
	public Result saveModel(@PathVariable String modelId, HttpServletRequest req) {
		try {
			Model model = repositoryService.getModel(modelId);

			ObjectNode modelJson = (ObjectNode) objectMapper.readTree(model.getMetaInfo());

			String name = req.getParameter("name");
			String description = req.getParameter("description");
			String json_xml = req.getParameter("json_xml");
			String svg_xml = req.getParameter("svg_xml");
			modelJson.put("name", name);
			modelJson.put("description", description);
			model.setMetaInfo(modelJson.toString());
			model.setName(name);
			repositoryService.saveModel(model);
			repositoryService.addModelEditorSource(model.getId(), json_xml.getBytes("utf-8"));
			InputStream svgStream = new ByteArrayInputStream(svg_xml.getBytes("utf-8"));
			TranscoderInput input = new TranscoderInput(svgStream);

			PNGTranscoder transcoder = new PNGTranscoder();
			// Setup output
			ByteArrayOutputStream outStream = new ByteArrayOutputStream();
			TranscoderOutput output = new TranscoderOutput(outStream);

			// Do the transformation
			transcoder.transcode(input, output);
			final byte[] result = outStream.toByteArray();
			repositoryService.addModelEditorSourceExtra(model.getId(), result);
			outStream.close();
			return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
		} catch (Exception e) {
			logger.error("Error saving model", e);
			return ResultUtil.error(ResponseCodeEnum.SAVE_MODEL_FAIL);
		}
	}

	/**
	 * 同步模型表单跟自定义表单
	 *
	 * @param modelKey
	 * @param bpmnModel
	 */
	@SuppressWarnings("unused")
	private void updateForm(String modelKey, BpmnModel bpmnModel) {
		Collection<FlowElement> flowElements = bpmnModel.getMainProcess().getFlowElements();
		flowElements.stream().filter(element -> (element instanceof StartEvent) || (element instanceof UserTask)
				|| (element instanceof SubProcess)).forEach(element -> {
			if (element instanceof StartEvent) {
				StartEvent startEvent = (StartEvent) element;
				List<FormProperty> formPropertys = startEvent.getFormProperties();//获取模型里面的表单属性
				FormEntity form = formService.findByModelKeyAndNodeId(modelKey, startEvent.getId());//获取自定义配置表单的所有自属性
				syncNodeProperties(form, formPropertys, modelKey, startEvent.getId());
			} else if (element instanceof UserTask) {
				UserTask usesTask = (UserTask) element;
				FormEntity form = formService.findByModelKeyAndNodeId(modelKey, usesTask.getId());
				List<FormProperty> formPropertys = usesTask.getFormProperties();
				syncNodeProperties(form, formPropertys, modelKey, usesTask.getId());
			} else if (element instanceof SubProcess) {
				Collection<FlowElement> subFlowElements = ((SubProcess) element).getFlowElements();
				for (FlowElement ele : subFlowElements) {
					if (ele instanceof UserTask) {
						UserTask usesTask = (UserTask) ele;
						FormEntity form = formService.findByModelKeyAndNodeId(modelKey, usesTask.getId());
						List<FormProperty> formPropertys = usesTask.getFormProperties();
						syncNodeProperties(form, formPropertys, modelKey, usesTask.getId());
					}
				}
			}
		});
	}

	/**
	 * 同步模型表单属性
	 *
	 * @param form
	 * @param formPropertys
	 * @param modelKey
	 * @param nodeId
	 */
	private void syncNodeProperties(FormEntity form, List<FormProperty> formPropertys, String modelKey, String nodeId) {
		List<FormPropertyEntity> modelProperties = new ArrayList<FormPropertyEntity>();
		if (form == null) {
			FormEntity formEntity = new FormEntity(modelKey, nodeId);
			FormEntity fe = formService.save(formEntity);
			for (FormProperty fp : formPropertys) {
				FormPropertyEntity formProperty = formPropertyService
						.save(new FormPropertyEntity(fp.getName(), fp.getId(), fp.getType(), fp.isRequired(), 0, fe));
				if (fp.getFormValues().size() > 0) {
					fp.getFormValues().stream().forEach(em -> {
						enumValueService.save(new EnumValueEntity(em.getId(), em.getName(), formProperty));
					});
				}
			}
		} else {
			List<FormPropertyEntity> formProperties = form.getProperties();
			if (formProperties.size() > 0) {//自定义表单属性个数大于0
				modelProperties = formProperties.parallelStream().filter(propertie -> propertie.getSource() == 0)
						.collect(Collectors.toList());//筛选所有来自模型的属性
				//判断模型属性在自定义属性中是否已存在，存在判断其属性是否有变动-有变动更新，不存在则添加
				for (FormProperty fp : formPropertys) {
					boolean existsFlag = false;//默认不存在
					for (FormPropertyEntity fpe : modelProperties) {
						if (StringUtils.equals(fp.getId(), fpe.getField())) {
							boolean updateFlag = false;
							if (!StringUtils.equals(fp.getName(), fpe.getName())) {
								fpe.setName(fp.getName());
								updateFlag = true;
							}
							if (!StringUtils.equals(fp.getType(), fpe.getType())) {
								fpe.setType(fp.getType());
								updateFlag = true;
							}
							if (fp.isRequired() != fpe.isRequired()) {
								fpe.setRequired(fp.isRequired());
								updateFlag = true;
							}

							if (StringUtils.equals(fp.getType(), "enum") && !StringUtils
									.equals(fpe.getType(), "enum")) {//添加enum枚举值
								if (fp.getFormValues().size() > 0) {
									fp.getFormValues().stream().forEach(em -> {
										enumValueService.save(new EnumValueEntity(em.getId(), em.getName(), fpe));
									});
								}
							}

							if (!StringUtils.equals(fp.getType(), "enum") && StringUtils
									.equals(fpe.getType(), "enum")) {
								fpe.getEnumValues().clear();
							}
							existsFlag = true;
							//存在
							if (updateFlag) {
								formPropertyService.update(fpe);
							}
							break;
							//找到退出循环
						}
					}
					if (!existsFlag) {
						//模型属性不存在自定义属性中
						FormPropertyEntity formProperty = formPropertyService
								.save(new FormPropertyEntity(fp.getName(), fp.getId(), fp.getType(), fp.isRequired(), 0,
										form));
						if (fp.getFormValues().size() > 0) {
							fp.getFormValues().stream().forEach(em -> {
								enumValueService.save(new EnumValueEntity(em.getId(), em.getName(), formProperty));
							});
						}
					}
				}
				//判断自定义属性是否存在于模型属性中，不存在删除
				for (FormPropertyEntity fpe : modelProperties) {
					boolean delFlag = true;
					for (FormProperty fp : formPropertys) {
						if (StringUtils.equals(fp.getId(), fpe.getField())) {
							delFlag = false;
							break;
						}
					}
					if (delFlag) {
						form.getProperties().remove(fpe);
					}
					formPropertyService.delete(fpe);
				}
			} else {//无自定义表单属性
				for (FormProperty fp : formPropertys) {
					FormPropertyEntity formProperty = formPropertyService
							.save(new FormPropertyEntity(fp.getName(), fp.getId(), fp.getType(), fp.isRequired(), 0,
									form));
					if (fp.getFormValues().size() > 0) {
						fp.getFormValues().stream().forEach(em -> {
							enumValueService.save(new EnumValueEntity(em.getId(), em.getName(), formProperty));
						});
					}
				}
				;
			}
		}
	}

	/**
	 * 模型表单配置节点列表
	 * @param modelKey
	 * @return
	 */
	@OperLog(operModul = "获取模型表单配置节点", operType = "获取模型表单配置节点", operDesc = "获取模型表单配置节点", operFlag = false)
	@SuppressWarnings("unchecked")
	@ApiOperation(value = "获取模型表单配置节点")
	@GetMapping(value = "/flow/{modelKey}")
	public Result getNodeList(@PathVariable(required = true) String modelKey) {
		return ResultUtil.success(getMainAndSubNodesByKey(modelKey), ResponseCodeEnum.GET_SUCCESS);
	}

	private Map<String, Object> getMainAndSubNodesByKey(String modelKey) {
		try {
			//获取model模型
			Model mode = repositoryService.createModelQuery().modelKey(modelKey).singleResult();
			ObjectNode modelNode = null;
			try {
				modelNode = (ObjectNode) new ObjectMapper()
						.readTree(repositoryService.getModelEditorSource(mode.getId()));
			} catch (IOException e1) {
				e1.printStackTrace();
			}
			//转为bpmn xml文件格式
			BpmnModel bpmnModel = new BpmnJsonConverter().convertToBpmnModel(modelNode);
			Map<String, Object> result = new HashMap<String, Object>();
			//主流程元素集合
			List<FlowElement> mainProcesses = new ArrayList<FlowElement>();
			//子流程元素集合
			List<Map<String, Object>> subProcesses = new ArrayList<Map<String, Object>>();
			//从bpmn文件中获取节点（StartEvent，userTask，流程线等）
			if (bpmnModel != null) {
				Collection<FlowElement> flowElements = bpmnModel.getMainProcess().getFlowElements();
				for (FlowElement e : flowElements) {
					if ((e instanceof StartEvent || e instanceof UserTask) && !mainProcesses.contains(e)) {
						//把StartEvent和UserTask添加到主流程节点集合中
						mainProcesses.add(e);
					}
					//子流程
					if (e instanceof SubProcess) {
						Map<String, Object> map = new HashMap<String, Object>();
						List<FlowElement> sub = new ArrayList<FlowElement>();
						Collection<FlowElement> subFlowElements = ((SubProcess) e).getFlowElements();
						for (FlowElement ele : subFlowElements) {
							if ((ele instanceof UserTask) && !sub.contains(ele)) {
								sub.add(ele);
							}
						}
						sub.sort(Comparator.comparing(FlowElement::getId));
						map.put("title", e.getName());
						map.put("nodes", sub);
						subProcesses.add(map);
					}
				}
			}
			//主流程元素集合排序
			mainProcesses.sort(Comparator.comparing(FlowElement::getId));
			//主节点集合
			List<Map<String, Object>> mainNodes = new ArrayList<Map<String, Object>>();
			//把主流程元素集合中的节点放到主节点集合中，并添加config字段
			mainProcesses.forEach(process -> {
				Map<String, Object> map = new HashMap<String, Object>();
				map.put("config", false);
				FormEntity form = formService.findByModelKeyAndNodeId(modelKey, process.getId());
				if (form != null) {
					map.put("config", true);
				}
				map.put("node", process);
				mainNodes.add(map);
			});
			////把子流程元素集合中的节点放到子节点集合中，并添加config字段
			List<Map<String, Object>> subNodes = new ArrayList<Map<String, Object>>();
			subProcesses.forEach(process -> {
				Map<String, Object> subMap = new HashMap<String, Object>();
				List<Map<String, Object>> subN = new ArrayList<Map<String, Object>>();
				subMap.put("title", process.get("title"));

				((List<FlowElement>) process.get("nodes")).forEach(node -> {
					Map<String, Object> map = new HashMap<String, Object>();
					map.put("config", false);
					FormEntity form = formService.findByModelKeyAndNodeId(modelKey, node.getId());
					if (form != null) {
						map.put("config", true);
					}
					map.put("node", node);
					subN.add(map);
				});
				subMap.put("nodes", subN);
				subNodes.add(subMap);
			});
			//返回主节点集合和子节点集合
			result.put("main", mainNodes);
			result.put("sub", subNodes);
			return result;
		} catch (Exception ex) {
			logger.error("=============获取模型节点信息失败:" + ex.getMessage());
		}
		throw new BusinessException(ResponseCodeEnum.EXCEPTION_CODE);
	}

	/**
	 * 导出模型定义到xml文件
	 *
	 * @param modelId
	 * @return
	 */
	@ApiOperation("导出模型定义xml文件")
	@GetMapping(value = "/exportModel/{modelId}")
	public void exportModel(@PathVariable(name = "modelId") String modelId, HttpServletResponse response) {

		BufferedOutputStream bos = null;
		try {
			try {
				Model modelData = repositoryService.getModel(modelId);

				// xml 格式化
				JsonNode editorNode = new ObjectMapper()
						.readTree(repositoryService.getModelEditorSource(modelData.getId()));
				BpmnJsonConverter jsonConverter = new BpmnJsonConverter();
				BpmnModel model = jsonConverter.convertToBpmnModel(editorNode);
				byte[] bpmnBytes = new BpmnXMLConverter().convertToXML(model);

				// 设置header
				String filename = modelData.getKey() + ".bpmn20.xml";
				response.setCharacterEncoding("utf-8");
				response.setContentType("application/xml;");
				response.setHeader("Content-Disposition", "attachment; filename=" + filename);
				response.flushBuffer();

				// 封装输出流
				bos = new BufferedOutputStream(response.getOutputStream());
				bos.write(bpmnBytes);

			} finally {
				bos.flush();
				bos.close();
			}

		} catch (Exception e) {
			System.out.println("模型导出失败");
			e.printStackTrace();
		}
	}

	/**
	 * 根据导入xml自动生成模型
	 *
	 * @param file
	 * @return
	 * @throws IOException
	 * @throws XMLStreamException
	 */
	@OperLog(operModul = "模型管理-导入模型定义", operType = "导入模型定义", operDesc = "导入模型定义")
	@ApiOperation(value = "导入模型定义xml文件")
	@PostMapping(value = "/importModel")
	public Result importModel(MultipartFile file) throws IOException, XMLStreamException {

		String modelName = "";
		String modelKey = "";
		String category = "";

		XMLInputFactory xif = XmlUtil.createSafeXmlInputFactory();
		InputStreamReader in = new InputStreamReader(file.getInputStream());
		XMLStreamReader xtr = xif.createXMLStreamReader(in);
		BpmnModel bpmnModel = new BpmnXMLConverter().convertToBpmnModel(xtr);

		if (StringUtils.isNotEmpty(bpmnModel.getTargetNamespace())) {
			category = bpmnModel.getTargetNamespace();
		}

		// 模型分类不存在，终止导入
		String ctype = category.split(" ")[0];
		ModelCategoryEntity modelCategoryEntity = modelCategoryService.getByCategoryKey(ctype);
		if (null == modelCategoryEntity) {
			return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_NOT_EXISTS);
		}

		// 模型Key重复,终止导入
		Model model = repositoryService.createModelQuery().modelKey(bpmnModel.getMainProcess().getId()).singleResult();
		if (null != model) {
			return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_KEY_EXISTS);
		}

		// 模型名称重复,终止导入
		Model model1 = repositoryService.createModelQuery().modelName(bpmnModel.getMainProcess().getName())
				.singleResult();
		if (null != model1) {
			return ResultUtil.success(ResponseCodeEnum.MODEL_CATEGORY_NAME_EXISTS);
		}

		if (StringUtils.isNotEmpty(bpmnModel.getMainProcess().getName())) {
			modelName = bpmnModel.getMainProcess().getName();
		} else {
			modelName = bpmnModel.getMainProcess().getId();
		}

		if (StringUtils.isNotEmpty(bpmnModel.getMainProcess().getId())) {
			modelKey = bpmnModel.getMainProcess().getId();
		}

		ObjectNode modelObjectNode = new ObjectMapper().createObjectNode();
		modelObjectNode.put("name", modelName);
		modelObjectNode.put("description", modelName);
		modelObjectNode.put("category", category);
		modelObjectNode.put("revision", 1);

		Model newModel = repositoryService.newModel();
		newModel.setKey(modelKey);
		newModel.setName(modelName);
		newModel.setCategory(category);
		newModel.setMetaInfo(modelObjectNode.toString());

		repositoryService.saveModel(newModel);

		// 填充 模型-模型分类 关系数据
		ModelCategoryRelationEntity modelCategoryRelationEntity = new ModelCategoryRelationEntity();
		modelCategoryRelationEntity.setModelId(newModel.getId());
		modelCategoryRelationEntity.setModelName(newModel.getName());
		modelCategoryRelationEntity.setModelCategoryId(modelCategoryEntity.getId());
		modelCategoryRelationEntity.setModelCategoryName(modelCategoryEntity.getCategoryName());
		int currentMaxSerialNumber = modelCategoryRelationService.getMaxModelSerialNumber(modelCategoryEntity.getId());
		modelCategoryRelationEntity.setModelSerialNumber(currentMaxSerialNumber + 1);
		modelCategoryRelationService.save(modelCategoryRelationEntity);

		BpmnJsonConverter jsonConverter = new BpmnJsonConverter();
		ObjectNode editorNode = jsonConverter.convertToJson(bpmnModel);

		repositoryService.addModelEditorSource(newModel.getId(), editorNode.toString().getBytes("utf-8"));

		return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
	}


	@ApiOperation(value = "导出模型表单配置节点json文件")
	@GetMapping(value = "/exportUserTask/{modelKey}")
	public void exportUserTask(@PathVariable(required = true) String modelKey, HttpServletResponse response) {

		BufferedOutputStream bos = null;
		try {
			try {
				List<FormEntity> listFrom = formService.findByModelKey(modelKey);
				String result = JSON.toJSONString(listFrom);

				// 设置header
				String filename = modelKey + ".json";
				response.setCharacterEncoding("utf-8");
				response.setContentType("application/json;");
				response.setHeader("Content-Disposition", "attachment; filename=" + filename);
				response.flushBuffer();

				// 封装输出流
				bos = new BufferedOutputStream(response.getOutputStream());
				bos.write(result.getBytes("utf-8"));
			} finally {
				bos.flush();
				bos.close();
			}
		} catch (Exception e) {
			System.out.println("导出模型表单配置节点失败");
			e.printStackTrace();
		}
	}


	@OperLog(operModul = "模型管理-导入模型表单配置节点json文件", operType = "导入模型表单配置节点json文件", operDesc = "导入模型表单配置节点json文件")
	@ApiOperation(value = "导入模型表单配置节点")
	@PostMapping(value = "/importUserTask")
	public Result importUserTask(MultipartFile file) {
		logger.info("-----------节点导入开始---------");
		try {
			StringBuffer text = new StringBuffer();
			InputStreamReader inputStreamReader = new InputStreamReader(file.getInputStream(), "UTF-8");
			BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
			String line;
			while ((line = bufferedReader.readLine()) != null) {
				text.append(line);
				text.append(System.getProperty("line.separator"));
			}
			logger.info("-----------节点导入2---------");
			if (StringUtils.isBlank(text.toString())) {
				return ResultUtil.success(ResponseCodeEnum.FILE_NULL);
			}
			List<FormEntity> listFrom = JSONArray.parseArray(text.toString(), FormEntity.class);
			logger.info("--listFrom ：" + listFrom);
			if (!CollectionUtils.isEmpty(listFrom) && listFrom.size() > 0) {
				formService.removeByModelKey(listFrom.get(0).getModelKey());
			}
			for (FormEntity newForm : listFrom) {
				formService.saveAndFlush(newForm);
			}
			return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return ResultUtil.success(ResponseCodeEnum.FAIL);
	}


}
