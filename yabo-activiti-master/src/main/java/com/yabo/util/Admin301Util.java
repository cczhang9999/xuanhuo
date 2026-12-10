package com.yabo.util;

import cn.hutool.crypto.digest.MD5;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.ParseException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.BufferedHttpEntity;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 连接CMDB服务的工具类
 *
 * @author Administrator
 */
@Component
public class Admin301Util {
	private static final Logger logger = LoggerFactory.getLogger(Admin301Util.class);

	public static void main(String[] args) throws UnsupportedEncodingException {
		TreeMap<String, Object> paramBody = new TreeMap<>();
		paramBody.put("limit", 99999);
		paramBody.put("host", null);
		paramBody.put("redirect", null);
		paramBody.put("startTime", null);
		paramBody.put("endTime", null);
		paramBody.put("page", 1);
		paramBody.put("timespan", Instant.now().getEpochSecond());
		String apiKey = System.getenv("ADMIN301_API_KEY");
		paramBody.put("key", apiKey);
		System.out.println(JSONObject.toJSONString(paramBody, SerializerFeature.MapSortField) + "\r\n");
		String sign = MD5.create().digestHex(JSONUtil.toJsonStr(paramBody).getBytes("utf-8"));
		paramBody.put("sign", sign);
		paramBody.remove("key");
		System.out.println(JSONObject.toJSONString(paramBody, SerializerFeature.MapSortField) + "\r\n");
		String apiUrl = "http://301admin.opsgod.com/api/v1/lists";
		Map<String, String> headerMap = new HashMap<>();
		headerMap.put("Content-Type", "application/json");
		String bodyStr = JSONObject.toJSONString(paramBody, SerializerFeature.MapSortField);
		String body = "{\"sign\":\"7c743ebad5676aca4e0f9be8490566e7\",\"timespan\":1661859725,\"limit\":99999,\"page\":1}";
		//String resp = post(apiUrl,body , headerMap);
		org.apache.http.client.HttpClient httpClient = HttpClients.createDefault();
		HttpResponse httpResponse = null;
		String result = "";
		String getUrl = "http://qps.abcmoreonline.com/overseaDomains.txt";

		HttpPost httpPost = new HttpPost(apiUrl);
		HttpGet httpGet = new HttpGet(getUrl);
		if (headerMap != null) {
			Set<String> keySet = headerMap.keySet();
			for (String s : keySet) {
				httpPost.addHeader(s, headerMap.get(s));
			}
		}

		try {
			StringEntity s = new StringEntity(JSONObject.toJSONString(paramBody, SerializerFeature.MapSortField),
					"utf-8");
			httpPost.setEntity(s);
			httpResponse = httpClient.execute(httpGet);
			HttpEntity httpEntity = httpResponse.getEntity();
			if (httpEntity != null) {
				httpEntity = new BufferedHttpEntity(httpEntity);
				// 通过流来获取数据
				InputStream inputStream = httpEntity.getContent();
				byte[] data = new byte[inputStream.available()];
				inputStream.read(data);
				System.out.println(
						Arrays.stream(new String(data, 0, data.length).split("\r\n")).collect(Collectors.toList()));
				inputStream.close(); // 这里切记要记得关闭资源
			}

		} catch (IOException e) {
			e.printStackTrace();

		}
		System.out.println(result);
		System.out.println(JSONUtil.toJsonStr(paramBody) + "\r\n");
		System.out.println(body + "\r\n");
	}

	/**
	 * http get
	 */
	public static List<String> getOverseaDomain(String url) {
		org.apache.http.client.HttpClient httpClient = HttpClients.createDefault();
		HttpResponse httpResponse = null;
		List<String> resultList = new ArrayList<>();
		HttpGet httpGet = new HttpGet(url);
		try {
			httpResponse = httpClient.execute(httpGet);
			HttpEntity httpEntity = httpResponse.getEntity();
			if (httpEntity != null) {
				httpEntity = new BufferedHttpEntity(httpEntity);
				// 通过流来获取数据
				InputStream inputStream = httpEntity.getContent();
				byte[] data = new byte[inputStream.available()];
				inputStream.read(data);
				resultList = Arrays.stream(new String(data, 0, data.length).split("\r\n")).collect(Collectors.toList());
				inputStream.close(); // 这里切记要记得关闭资源
			}
		} catch (IOException e) {
			logger.error("Admin301Util getOverseaDomain error:" + e.getMessage());
			throw new RuntimeException("调用getOverseaDomain异常");
		}
		return resultList;
	}

	/**
	 * http post
	 */
	public static String post(String url, String data, Map<String, String> heads) {

		org.apache.http.client.HttpClient httpClient = HttpClients.createDefault();
		HttpResponse httpResponse = null;
		String result = "";
		HttpPost httpPost = new HttpPost(url);
		if (heads != null) {
			Set<String> keySet = heads.keySet();
			for (String s : keySet) {
				httpPost.addHeader(s, heads.get(s));
			}
		}
		try {
			StringEntity s = new StringEntity(data, "utf-8");
			httpPost.setEntity(s);
			httpResponse = httpClient.execute(httpPost);
			HttpEntity httpEntity = httpResponse.getEntity();
			if (httpEntity != null) {
				result = EntityUtils.toString(httpEntity, "utf-8");
			}
		} catch (IOException e) {
			logger.error("Admin301Util post error:" + e.getMessage());
			throw new RuntimeException("调用admin301异常： " + e.getMessage());
		}
		return result;
	}

	/**
	 *
	 * @param url
	 * @param data
	 * @return
	 */
	public static String queryDomainList(String url, String data) {
		try {
			Map<String, String> headerMap = new HashMap<>();
			headerMap.put("Content-Type", "application/json");
			String response = post(url, data, headerMap);
			return response;
		} catch (ParseException e) {
			logger.error("调用admin301获取返回结果异常：【{}】", e.getMessage());
			throw new RuntimeException("调用admin301获取返回结果异常，无法提取信息！");
		} catch (Exception e) {
			throw new RuntimeException("调用admin301网络异常！");
		}
	}


	public static List<String> queryOverseaDomainsList(String url) {
		try {
			return getOverseaDomain(url);
		} catch (ParseException e) {
			logger.error("调用admin301获取返回结果异常：【{}】", e.getMessage());
			throw new RuntimeException("调用admin301获取返回结果异常，无法提取信息！");
		} catch (Exception e) {
			throw new RuntimeException("调用admin301网络异常！");
		}
	}
}
