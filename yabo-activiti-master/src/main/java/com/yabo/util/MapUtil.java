package com.yabo.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.system.entity.ProjectEntity;
import com.yabo.system.entity.UserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static java.util.Map.Entry.comparingByValue;
import static java.util.stream.Collectors.toMap;

public class MapUtil {

	static Logger logger = LoggerFactory.getLogger(MapUtil.class);
	/**
	 * 按顺序截取指定长度的Map
	 *
	 * @param <T>
	 * @param originMap 待处理Map
	 * @param order     升序或降序
	 * @param length    截取长度
	 * @return
	 */
	public static <T> Map<String, Object> subMapByOrderAndNum(Map<String, T> originMap, String order, int length) {
		Map<String, Object> result = new TreeMap<String, Object>((String o1, String o2) -> {
			if ("ASC".equals(order)) {
				return o1.compareTo(o2);
			} else {
				return o2.compareTo(o1);
			}
		});
		originMap.keySet().stream().sorted((String o1, String o2) -> {
			if ("ASC".equals(order)) {
				return o1.compareTo(o2);
			} else {
				return o2.compareTo(o1);
			}
		}).limit(length).forEach(key -> {
			result.put(key, originMap.get(key));
		});

		return result;
	}

	public static List<Object> publishRollbackJson(String jsonStr, String project_name,
			ProcessApplyEntity processApplyEntity, UserEntity user) {
		//		jsonStr="  [\r\n"
		//				+ "        [\r\n"
		//				+ "            {\r\n"
		//				+ "                \"job_id\": 1664,\r\n"
		//				+ "                \"name\": \"go/kkcloud-agent-redirect-go_uat\",\r\n"
		//				+ "                \"project_name\": \"y0\",\r\n"
		//				+ "                \"parameters\": {\r\n"
		//				+ "                    \"file_path\": \"33333\",\r\n"
		//				+ "                    \"action\": \"deploy\",\r\n"
		//				+ "                    \"md5_sum\": \"\",\r\n"
		//				+ "                    \"node_list\": [\r\n"
		//				+ "                        \"zy-tw-bw2-uat-agent01\",\r\n"
		//				+ "                        \"zy-tw-bw2-uat-agent02\"\r\n"
		//				+ "                    ],\r\n"
		//				+ "                    \"canRollback\": \"支持\", \n" +
		//					"                  \"rollback_ver\": \"2aa39bc55696b8e0b84646e2cb2b9e7fe836b7b3_20211102170453\", \n" +
		//					"                \"commitid\": \"wefwef\""
		//				+ "                }\r\n"
		//				+ "            },\r\n"
		//				+ "            {\r\n"
		//				+ "                \"job_id\": 1665,\r\n"
		//				+ "                \"name\": \"go/kkcloud-contact-us-go_uat\",\r\n"
		//				+ "                \"project_name\": \"y0\",\r\n"
		//				+ "                \"parameters\": {\r\n"
		//				+ "                    \"file_path\": \"5555\",\r\n"
		//				+ "                    \"action\": \"deploy\",\r\n"
		//				+ "                    \"md5_sum\": \"\",\r\n"
		//
		//				+ "                    \"canRollback\": \"支持\", \n" +
		//				"                  \"rollback_ver\": \"2aa39bc55696b8e0b84646e2cb2b9e7fe836b7b3_20211102170453\", \n" +
		//				"                \"commitid\": \"wefwef\""
		//				+ "                }\r\n"
		//				+ "            }\r\n"
		//				+ "        ],\r\n"
		//				+ "        [\r\n"
		//				+ "            {\r\n"
		//				+ "                \"job_id\": 1666,\r\n"
		//				+ "                \"name\": \"go/kkcloud-game-callbackserver_uat\",\r\n"
		//				+ "                \"project_name\": \"y0\",\r\n"
		//				+ "                \"parameters\": {\r\n"
		//				+ "                    \"file_path\": \"dddfasdfa\",\r\n"
		//				+ "                    \"check_commit\": \"no\",\r\n"
		//				+ "                    \"action\": \"deploy\",\r\n"
		//				+ "                    \"md5_sum\": \"\",\r\n"
		//				+ "                    \"node_list\": [\r\n"
		//				+ "                        \"zy-tw-bw2-uat-game01\",\r\n"
		//				+ "                        \"zy-tw-bw2-uat-game02\"\r\n"
		//				+ "                    ],\r\n"
		//
		//				+ "                    \"canRollback\": \"支持\", \n" +
		//				"                  \"rollback_ver\": \"2aa39bc55696b8e0b84646e2cb2b9e7fe836b7b3_20211102170453\", \n" +
		//				"                \"commitid\": \"wefwef\""
		//				+ "                }\r\n"
		//				+ "            }\r\n"
		//				+ "        ]\r\n"
		//				+ "    ]";

		List<Object> detailJson = JSONArray.parseArray(jsonStr);
		List<Object> publishJson = new ArrayList<Object>();
		for (int i = 0; i < detailJson.size(); i++) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(i);// 开始节点
			List<Map<String, Object>> publishList = new ArrayList<Map<String, Object>>();
			for (int j = 0; j < detailListMap.size(); j++) {
				String strPoject = detailListMap.get(j).get("project_name").toString();
				String parameters = detailListMap.get(j).get("parameters").toString();
				detailListMap.get(j).put("batch", i + 1);
				detailListMap.get(j).put("processInstanceId", processApplyEntity.getProcessInstanceId());
				detailListMap.get(j).put("title", processApplyEntity.getTitle());
				detailListMap.get(j).put("env", processApplyEntity.getEnvironment().equals("预发环境") ? "UAT" : "PRD");
				detailListMap.get(j).put("userName", user.getName());
				detailListMap.get(j).put("userId", user.getId());
				if (processApplyEntity.getProjectName().equals("前端组")) {
					detailListMap.get(j).put("appType", "1");
				} else if (processApplyEntity.getProjectName().equals("后端组")) {
					detailListMap.get(j).put("appType", "2");
				}
				HashMap parameterMap = JSONObject.parseObject(parameters, HashMap.class);
				String canRollback = parameterMap.get("canRollback").toString();
				if (canRollback.equals("不支持")) {
					continue;
				}
				parameterMap.put("action", "rollback");
				detailListMap.get(j).put("parameters", JSONObject.toJSON(parameterMap));
				if ("SKG".equals(strPoject)) {
					strPoject = "S站";
				}
				if ("Y5".equals(strPoject)) {
					strPoject = "K站";
				}
				if ("PG".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PG站".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PS站".equals(strPoject)) {
					strPoject = "JPS站";
				}
				if (strPoject.equalsIgnoreCase(project_name)) {
					publishList.add(detailListMap.get(j));
				}
			}

			if (publishList.size() > 0) {
				publishJson.add(publishList);
				publishList = null;
			}
		}
		// System.out.println(JSONObject.toJSONString(publishJson));
		// return JSONObject.toJSONString(publishJson);
		return publishJson;
	}

	public static List<Object> publishJson(String jsonStr, String project_name) {
		List<Object> detailJson = JSONArray.parseArray(jsonStr);
		List<Object> publishJson = new ArrayList<Object>();
		for (int i = 0; i < detailJson.size(); i++) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(i);// 开始节点
			List<Map<String, Object>> publishList = new ArrayList<Map<String, Object>>();
			for (int j = 0; j < detailListMap.size(); j++) {
				String strPoject = detailListMap.get(j).get("project_name").toString();
				if ("SKG".equals(strPoject)) {
					strPoject = "S站";
				}
				if ("Y5".equals(strPoject)) {
					strPoject = "K站";
				}
				if ("PG".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PG站".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PS站".equals(strPoject)) {
					strPoject = "JPS站";
				}
				if (strPoject.equalsIgnoreCase(project_name)) {
					publishList.add(detailListMap.get(j));
				}
			}

			if (publishList.size() > 0) {
				publishJson.add(publishList);
				publishList = null;
			}
		}
		// System.out.println(JSONObject.toJSONString(publishJson));
		// return JSONObject.toJSONString(publishJson);
		return publishJson;
	}


	public static List<Object> publishDC(String jsonStr, String projectName) {
		List<Object> detailJson = JSONArray.parseArray(jsonStr);
		List<Object> publishJson = new ArrayList<Object>();
		for (int i = 0; i < detailJson.size(); i++) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(i);// 开始节点
			List<Map<String, Object>> publishList = new ArrayList<Map<String, Object>>();
			for (int j = 0; j < detailListMap.size(); j++) {
				String strPoject = detailListMap.get(j).get("project_name").toString();
				if (strPoject.equalsIgnoreCase(projectName)) {
					publishList.add(detailListMap.get(j));
				}
			}

			if (publishList.size() > 0) {
				publishJson.add(publishList);
				publishList = null;
			}
		}
		// System.out.println(JSONObject.toJSONString(publishJson));
		// return JSONObject.toJSONString(publishJson);
		return publishJson;
	}




	public static List<ProjectEntity> publishProject(String jsonStr) {
		// 获取最新项目
		Map<String, Integer> pojectMap = getAllProject();
		List<Object> detailJson = JSONArray.parseArray(jsonStr);
		Map<String, Integer> map = new HashMap<String, Integer>();
		for (int i = 0; i < detailJson.size(); i++) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(i);// 开始节点
			for (int j = 0; j < detailListMap.size(); j++) {
				String strPoject = detailListMap.get(j).get("project_name").toString();
				// 修改项目名后，如果是复制流程，不转换会有BUG
				if ("SKG".equals(strPoject)) {
					strPoject = "S站";
				}
				if ("Y5".equals(strPoject)) {
					strPoject = "K站";
				}
				if ("PG".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PG站".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PS站".equals(strPoject)) {
					strPoject = "JPS站";
				}
				map.put(strPoject.toUpperCase(), pojectMap.get(strPoject.toUpperCase()));
			}
		}
		// 排序
		Map<String, Integer> sorted = map.entrySet().stream().sorted(comparingByValue())
				.collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e2, LinkedHashMap::new));
		// System.out.println(JSONObject.toJSONString(sorted));
		List<ProjectEntity> list = new ArrayList<>();
		for (Map.Entry<String, Integer> entry : sorted.entrySet()) {
			ProjectEntity projectEntity = new ProjectEntity();
			projectEntity.setName(entry.getKey());
			projectEntity.setSort(entry.getValue());
			list.add(projectEntity);
		}

		return list;
	}

	public static List<ProjectEntity> publishRollbackProject(String jsonStr) {
		// 获取最新项目
		Map<String, Integer> pojectMap = getAllProject();
		List<Object> detailJson = JSONArray.parseArray(jsonStr);
		Map<String, Integer> map = new HashMap<String, Integer>();
		for (int i = 0; i < detailJson.size(); i++) {
			@SuppressWarnings("unchecked") List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson
					.get(i);// 开始节点
			for (int j = 0; j < detailListMap.size(); j++) {
				String strPoject = detailListMap.get(j).get("project_name").toString();
				String parameters = detailListMap.get(j).get("parameters").toString();
				HashMap parameterMap = JSONObject.parseObject(parameters, HashMap.class);
				String canRollback = parameterMap.get("canRollback").toString();
				if (canRollback.equals("不支持")) {
					continue;
				}
				// 修改项目名后，如果是复制流程，不转换会有BUG
				if ("SKG".equals(strPoject)) {
					strPoject = "S站";
				}
				if ("Y5".equals(strPoject)) {
					strPoject = "K站";
				}
				if ("PG".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PG站".equals(strPoject)) {
					strPoject = "JPG站";
				}
				if ("PS站".equals(strPoject)) {
					strPoject = "JPS站";
				}
				map.put(strPoject.toUpperCase(), pojectMap.get(strPoject.toUpperCase()));
			}
		}
		// 排序
		Map<String, Integer> sorted = map.entrySet().stream().sorted(comparingByValue())
				.collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e2, LinkedHashMap::new));
		// System.out.println(JSONObject.toJSONString(sorted));
		List<ProjectEntity> list = new ArrayList<>();
		for (Map.Entry<String, Integer> entry : sorted.entrySet()) {
			ProjectEntity projectEntity = new ProjectEntity();
			projectEntity.setName(entry.getKey());
			projectEntity.setSort(entry.getValue());
			list.add(projectEntity);
		}

		return list;
	}

	public static Map<String, Integer> getAllProject() {
		Map<String, Integer> pojectMap = new HashMap<String, Integer>();
		List<ProjectEntity> list = CMDBUtil.getPublishProject();
		for (ProjectEntity projectEntity : list) {
			pojectMap.put(projectEntity.getName().toUpperCase(), projectEntity.getSort());
		}
		return pojectMap;
	}

	/**
	 * 满足前端要求，转换格式
	 *
	 * @param processKey
	 * @param orderStatics
	 * @param mapAll
	 */
	public static void getChangeData(String processKey, Map<String, Object> orderStatics,
			Map<String, Map<String, String>> mapAll) {
		for (Map.Entry<String, Object> entry : orderStatics.entrySet()) {
			String mapKey = entry.getKey();
			String dataStr = "";
			if (mapKey.length() > 6) {
				dataStr = mapKey.substring(0, 4) + "-" + mapKey.substring(4, 6) + "-" + mapKey
						.substring(6, mapKey.length());
			} else {
				dataStr = mapKey.substring(0, 4) + "-" + mapKey.substring(4, 6);
			}
			String mapValue = entry.getValue().toString();
			if (mapAll.get(mapKey) != null) {
				Map<String, String> mapSon = mapAll.get(mapKey);
				mapSon.put(processKey, mapValue);
			} else {
				Map<String, String> mapSon = new HashMap<String, String>();
				mapSon.put("日期", dataStr);
				mapSon.put(processKey, mapValue);
				mapAll.put(mapKey, mapSon);
			}
		}
	}
}
