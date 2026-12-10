package com.yabo.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yabo.exception.BusinessException;
import com.yabo.vo.ImSend;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.IOUtils;
import org.apache.http.*;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.config.SocketConfig;
import org.apache.http.conn.DnsResolver;
import org.apache.http.conn.HttpConnectionFactory;
import org.apache.http.conn.ManagedHttpClientConnection;
import org.apache.http.conn.routing.HttpRoute;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.DefaultConnectionReuseStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultConnectionKeepAliveStrategy;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.DefaultHttpResponseParserFactory;
import org.apache.http.impl.conn.ManagedHttpClientConnectionFactory;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.impl.conn.SystemDefaultDnsResolver;
import org.apache.http.impl.io.DefaultHttpRequestWriterFactory;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author piking
 */
public class HttpClientUtils {

	public static Logger logger = LoggerFactory.getLogger(HttpClientUtils.class);

	private static PoolingHttpClientConnectionManager connMgr;
	private static RequestConfig requestConfig;
	private static final int MAX_TIMEOUT = 120*1000;
	private static CloseableHttpClient httpclient;



	static {
		// 设置连接池
		connMgr = new PoolingHttpClientConnectionManager();
		// 设置连接池大小
		connMgr.setMaxTotal(100);
		connMgr.setDefaultMaxPerRoute(connMgr.getMaxTotal());

		RequestConfig.Builder configBuilder = RequestConfig.custom();
		// 设置连接超时
		configBuilder.setConnectTimeout(MAX_TIMEOUT);
		// 设置读取超时
		configBuilder.setSocketTimeout(MAX_TIMEOUT);
		// 设置从连接池获取连接实例的超时
		configBuilder.setConnectionRequestTimeout(MAX_TIMEOUT);
		// 在提交请求之前 测试连接是否可用
		//configBuilder.setStaleConnectionCheckEnabled(true);

		requestConfig = configBuilder.build();
		httpclient= HttpClients.custom().setConnectionManager(connMgr).build();
	}
	/**
	 * post请求
	 * @param url    请求地址
	 * @param params 请求参数
	 * @param headers  请求头部参数
	 * @return
	 */
	public static String sendPost(String url,Object params,
								  Map<String,String> headers){

		logger.info("HttpClientUtils.sendPost params--> url:{},paramas:{},headers:{}",url,JSON.toJSONString(params),JSON.toJSONString(headers));
		CloseableHttpResponse response = null;
		try {
			CloseableHttpClient httpClient = HttpClients.createDefault();
			HttpPost httpPost = new HttpPost(url);
			httpPost.setConfig(requestConfig);
			StringEntity stringEntity = new StringEntity(JSON.toJSONString(params),Consts.UTF_8);//解决中文乱码问题
			stringEntity.setContentEncoding("UTF-8");
			stringEntity.setContentType("application/json;charset=utf-8");
			httpPost.setEntity(stringEntity);
			if(MapUtils.isNotEmpty(headers)) {
				Iterator it = headers.keySet().iterator();
				while (it.hasNext()) {
					String key = (String) it.next();
					String value = String.valueOf(headers.get(key));
					httpPost.addHeader(key, value);
				}
			}
			response = httpClient.execute(httpPost);
			logger.info("HttpClientUtils.sendPost result--> url:{},response:{}",url,response);
			if(ObjectUtils.isEmpty(response)){
				return null;
			}
			int statusCode = response.getStatusLine().getStatusCode();
			logger.info("请求返回状态：{}",statusCode);
			if(statusCode== HttpStatus.SC_OK) {
				HttpEntity entity = response.getEntity();
				String httpStr = EntityUtils.toString(entity, Consts.UTF_8.toString());
				logger.info("请求返回内容：{}",httpStr);
				return httpStr;
			}
		} catch (IOException e) {
			logger.error("请求接口 {} 参数 {} 头部 {} 异常 {}",url,params,headers,e);
		} finally {
			if (response != null) {
				try {
					EntityUtils.consume(response.getEntity());
				} catch (IOException e) {
					logger.error("请求接口 {} 参数 {} 头部 {} 异常 {}",url,params,headers,e);
				}
			}
		}
		return null;
	}


	/**
	 * post请求
	 * @param url    请求地址
	 * @param params 请求参数
	 * @param headers  请求头部参数
	 * @return
	 */
	public static String sendPost(String url,Map<String,Object> params,Map<String,String> headers){

		logger.info("HttpClientUtils.sendPost params--> url:{},paramas:{},headers:{}",url,JSON.toJSONString(params),JSON.toJSONString(headers));
		CloseableHttpResponse response = null;
		try {
			CloseableHttpClient httpClient = HttpClients.createDefault();
			HttpPost httpPost = new HttpPost(url);
			httpPost.setConfig(requestConfig);
			StringEntity stringEntity = new StringEntity(JSON.toJSONString(params),Consts.UTF_8);//解决中文乱码问题
			stringEntity.setContentEncoding("UTF-8");
			stringEntity.setContentType("application/json;charset=utf-8");
			httpPost.setEntity(stringEntity);
			if(MapUtils.isNotEmpty(headers)) {
				Iterator it = headers.keySet().iterator();
				while (it.hasNext()) {
					String key = (String) it.next();
					String value = String.valueOf(headers.get(key));
					httpPost.addHeader(key, value);
				}
			}
			response = httpClient.execute(httpPost);
			logger.info("HttpClientUtils.sendPost result--> url:{},response:{}",url,response);
			if(ObjectUtils.isEmpty(response)){
				return null;
			}
			int statusCode = response.getStatusLine().getStatusCode();
			logger.info("请求返回状态：{}",statusCode);
			if(statusCode== HttpStatus.SC_OK) {
				HttpEntity entity = response.getEntity();
				String httpStr = EntityUtils.toString(entity, Consts.UTF_8.toString());
				logger.info("请求返回内容：{}",httpStr);
				return httpStr;
			}
		} catch (IOException e) {
			logger.error("请求接口 {} 参数 {} 头部 {} 异常 {}",url,params,headers,e);
		} finally {
			if (response != null) {
				try {
					EntityUtils.consume(response.getEntity());
				} catch (IOException e) {
					logger.error("请求接口 {} 参数 {} 头部 {} 异常 {}",url,params,headers,e);
				}
			}
		}
		return null;
	}


	/**
	 * get请求
	 * @param url    请求地址
	 * @param params 请求参数
	 * @param headers  请求头部参数
	 * @return
	 */
	public static String sendGet(String url,Map<String,Object> params,Map<String,String> headers){

		logger.info("HttpClientUtils.sendGet params url:{},paramas:{},headers:{}",url,JSON.toJSONString(params),JSON.toJSONString(headers));
		CloseableHttpResponse response = null ;
		HttpGet httpGet = null;
		try {
			if(MapUtils.isNotEmpty(params)) {
				StringBuffer param = new StringBuffer();
				Iterator it = params.keySet().iterator();
				while (it.hasNext()) {
					String key = (String) it.next();
					String value = String.valueOf(params.get(key));
					param.append("&").append(key).append("=").append(value);
				}
				if (url.startsWith("&")) {
					url = url.concat(param.toString());
				} else {
					url = url.concat("?").concat(param.toString());
				}
			}
			logger.info("请求接口：{}",url);
			httpGet = new HttpGet(url);
			if(MapUtils.isNotEmpty(headers)) {
				Iterator it = headers.keySet().iterator();
				while (it.hasNext()) {
					String key = (String) it.next();
					String value = String.valueOf(headers.get(key));
					httpGet.addHeader(key, value);
				}
			}
			response = httpclient.execute(httpGet);
			logger.info("HttpClientUtils.sendGet result--> url:{},response:{}",url,response);
			if(ObjectUtils.isEmpty(response)){
				return null;
			}
			int statusCode = response.getStatusLine().getStatusCode();
			logger.info("请求返回状态：{}",statusCode);
			if(statusCode== HttpStatus.SC_OK){
				HttpEntity entity = response.getEntity();
				if (entity != null) {
					InputStream instream = entity.getContent();
					String httpStr = IOUtils.toString(instream, Consts.UTF_8.toString());
					logger.info("请求返回内容：{}",httpStr);
					return httpStr;
				}
			}

		} catch (Exception e) {
			logger.error("请求接口 {} 异常 {}",url,e);
		}finally {
			if (response != null) {
				try {
					response.close();
				} catch (IOException e) {
					logger.error("请求接口 {} 异常 {}",url,e);
				}
			}
			if(httpGet!=null){
				httpGet.abort();
			}
		}
		return null;
	}






}
