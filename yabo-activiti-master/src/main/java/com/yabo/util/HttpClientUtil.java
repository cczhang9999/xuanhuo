package com.yabo.util;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.yabo.vo.ImSend;
import org.apache.http.*;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.*;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class HttpClientUtil {
    public static Logger logger = LoggerFactory.getLogger(HttpClientUtil.class);
    static PoolingHttpClientConnectionManager manager = null;
    static CloseableHttpClient httpClient = null;


    /**
     * 发送Json消息
     *
     * @param url
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String sendPost(String url, Map<String, Object> params) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", "eXwdrXrvrjsHDs7F");
            httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
            StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
            se.setContentType("application/json");
            httpPost.setEntity(se);
            response = getHttpClient().execute(httpPost);
           // int code = response.getStatusLine().getStatusCode();
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (codeResult != 0&& codeResult != 200) {
                logger.info(result + "-----------------------------------发送信息异常------------------------------------------" + params);
            }
            response.close();
            return result;

        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;

    }

    /**
     * 发送Json消息
     *
     * @param url
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String sendPostButton(String url, Map<String, Object> params) throws ClientProtocolException, IOException {
        url = "https://restapi3.rezffb.com/rest-api/v1/manage/organization/handle-organization-request";
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Authorization", System.getenv().getOrDefault("MANGO_AUTHORIZATION", ""));
        httpPost.setHeader("organization-token", System.getenv().getOrDefault("MANGO_ORGANIZATION_TOKEN", ""));
        httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
        logger.debug("sendPostButton {}", JSONObject.toJSONString(params));
        StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
        se.setContentType("application/json");
        httpPost.setEntity(se);
        CloseableHttpResponse response = getHttpClient().execute(httpPost);
        String result = EntityUtils.toString(response.getEntity());
        response.close();
        return result;

    }

    /**
     * @param url
     * @param entity
     * @return
     */
    public static String sendFilePost(String url, HttpEntity entity) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Authorization", System.getenv().getOrDefault("MANGO_AUTHORIZATION", ""));
            httpPost.setEntity(entity);
            response = getHttpClient().execute(httpPost);
            //int code = response.getStatusLine().getStatusCode();
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (codeResult != 0&& codeResult != 200) {
                logger.info(result + "-----------------------------------发送信息异常------------------------------------------" + entity);
            }
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
	public static String sendPostWithContentLength(String url, Map<String, Object> params, Header[] headers) {
		CloseableHttpResponse response = null;
		try {
			System.setProperty("sun.net.http.allowRestrictedHeaders", "true");
			HttpPost httpPost = new HttpPost(url);
			if(headers!=null&&headers.length>0) {
				httpPost.setHeaders(headers);
			}
			StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
			httpPost.setEntity(se);
			response = getHttpClient().execute(httpPost);
			// int code = response.getStatusLine().getStatusCode();
			String result = EntityUtils.toString(response.getEntity());
			JSONObject jb = JSONObject.parseObject(result);
			int codeResult = jb == null ? -1 : jb.getIntValue("code");
			if (codeResult != 0&& codeResult != 200) {
				logger.info(result + "-----------------------------------发送信息异常------------------------------------------" + params);
			}
			response.close();
			return result;
		} catch (ClientProtocolException ex) {
			logger.error("http请求异常 ClientProtocolException，{}", url, ex);
		} catch (IOException e) {
			logger.error("http请求异常，{}", url, e);
		} finally {
			try {
				if (response != null) {
					response.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return null;

	}
    /**
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws ClientProtocolException
     * @throws IOException
     */
    public static String sendPost(String url, Map<String, Object> params, Header[] headers) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            if(headers!=null&&headers.length>0) {
				httpPost.setHeaders(headers);
			}
            StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
            se.setContentType("application/json");
            httpPost.setEntity(se);
            response = getHttpClient().execute(httpPost);
           // int code = response.getStatusLine().getStatusCode();
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (codeResult != 0&& codeResult != 200) {
                logger.info(result + "-----------------------------------发送信息异常------------------------------------------" + params);
            }
            response.close();
            return result;
        } catch (ClientProtocolException ex) {
			logger.error("http请求异常 ClientProtocolException，{}", url, ex);
		} catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;

    }

    /**
     * @param url
     * @param bodyObject
     * @param headers
     * @return
     */
    public static String sendPost(String url, Object bodyObject,
                                  Header[] headers) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeaders(headers);
            StringEntity se = new StringEntity(JSONObject.toJSONString(bodyObject), Consts.UTF_8);
            se.setContentType("application/json");
            httpPost.setEntity(se);
            response = getHttpClient().execute(httpPost);
           // int code = response.getStatusLine().getStatusCode();
            String result = EntityUtils.toString(response.getEntity());
            logger.info("远程调用响应内容：" + result);
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (codeResult != 0&& codeResult != 200) {
                logger.info(result +
                        "-----------------------------------发送信息异常------------------------------------------" + JSONUtil.toJsonStr(bodyObject));
            }
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
            throw new RuntimeException(e.getMessage());
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }

    /**
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws ClientProtocolException
     * @throws IOException
     */
    public static String sendPut(String url, Map<String, Object> params, Header[] headers) {
        CloseableHttpResponse response = null;
        try {
            HttpPut httpPut = new HttpPut(url);
            httpPut.setHeaders(headers);
            StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
            se.setContentType("application/json");
            httpPut.setEntity(se);
            response = getHttpClient().execute(httpPut);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws URISyntaxException
     * @throws ParseException
     * @throws IOException
     */
    public static String get(String url, List<NameValuePair> params, Header[] headers) {
        URI uri = null;
        HttpGet httpGet = null;
        CloseableHttpResponse response = null;
        try {
            uri = new URIBuilder(url).setParameters(params).build();
            httpGet = new HttpGet(uri);
            httpGet.setHeaders(headers);
            response = getHttpClient().execute(httpGet);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (Exception e) {
            logger.error("http请求异常，{}", url, e);
            throw new RuntimeException(e.getMessage());
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static int getStatusCode(String url,List<NameValuePair> params, Header[] headers) {
        URI uri = null;
        HttpGet httpGet = null;
        CloseableHttpResponse response = null;
        try {
            uri = new URIBuilder(url).setParameters(params).build();
            httpGet = new HttpGet(uri);
//            httpGet.setHeaders(headers);
            response = getHttpClient().execute(httpGet);
            int code = response.getStatusLine().getStatusCode();
            response.close();
            return code;
        } catch (Exception e) {
            logger.error("http请求异常，{}", url, e);
            throw new RuntimeException(e.getMessage());
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws ClientProtocolException
     * @throws IOException
     */
    public static String delete(String url, Map<String, Object> params, Header[] headers) {
        CloseableHttpResponse response = null;
        try {
            CustomerHttpDelete httpDelete = new CustomerHttpDelete(url);
            httpDelete.setHeaders(headers);
            StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
            se.setContentType("application/json");
            httpDelete.setEntity(se);
            response = getHttpClient().execute(httpDelete);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;

    }

    /**
     * @param url
     * @param params
     * @return
     * @throws ClientProtocolException
     * @throws IOException
     */
    public static String cmdbLogin(String url, Map<String, Object> params) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
            StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
            se.setContentType("application/json");
            httpPost.setEntity(se);
            response = getHttpClient().execute(httpPost);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 发送普通消息
     *
     * @param url
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String sendPost(String url, List<NameValuePair> params) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            UrlEncodedFormEntity entity = new UrlEncodedFormEntity(params, Consts.UTF_8);
            httpPost.setEntity(entity);
            response = getHttpClient().execute(httpPost);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 发送普通消息
     *
     * @param url
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String sendPost(String url, List<NameValuePair> params, Header[] headers) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeaders(headers);
            UrlEncodedFormEntity entity = new UrlEncodedFormEntity(params, Consts.UTF_8);
            httpPost.setEntity(entity);
            response = getHttpClient().execute(httpPost);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 发送Json消息
     *
     * @param url
     * @param params
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    public static String sendImPost(String url, Map<String, Object> params, ImSend imSend) {
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
            httpPost.setHeader("uid", imSend.getUid());
            httpPost.setHeader("nonce", imSend.getNonce());
            httpPost.setHeader("timestamp", imSend.getTimestamp());
            httpPost.setHeader("sign", imSend.getSign());
            StringEntity se = new StringEntity(JSONObject.toJSONString(params), Consts.UTF_8);
            se.setContentType("application/json");
            httpPost.setEntity(se);
            response = getHttpClient().execute(httpPost);
            int code = response.getStatusLine().getStatusCode();
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jb = JSONObject.parseObject(result);
            int codeResult = jb == null ? -1 : jb.getIntValue("code");
            if (code != 200 || codeResult != 10000) {
                logger.info(result + "-----------------------------------发送im信息异常------------------------------------------" + params);
            }
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;

    }

    /**
     * httpclient patch
     *
     * @param url
     * @param paramMap
     * @param headers
     * @return
     * @throws IOException
     */
    public static String sendPatch(String url, Map<String, Object> paramMap, Header[] headers) throws IOException {
        CloseableHttpResponse response = null;
        try {
            HttpPatch httpPatch = new HttpPatch(url);
            httpPatch.setHeaders(headers);
            StringEntity entity = new StringEntity(JSONObject.toJSONString(paramMap), StandardCharsets.UTF_8);
            httpPatch.setEntity(entity);
            response = getHttpClient().execute(httpPatch);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 目前没有系统使用该方式
     *
     * @param url
     * @param headers
     * @return 请求状态0-成功，-1-失败
     */
    public static int sendOptions(String url, Header[] headers) {
        CloseableHttpResponse response = null;
        try {
            HttpOptions httpOptions = new HttpOptions(url);
            httpOptions.setHeaders(headers);
            response = getHttpClient().execute(httpOptions);
            logger.info("-----------------------response:{}",response);
            int code = response.getStatusLine().getStatusCode();
            logger.info("-----------------------response.getStatusLine():{}",response.getStatusLine());
            response.close();
            return code;
        } catch (IOException e) {
            logger.error("http options请求异常，{}", url, e);
            return -1;
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 目前没有系统使用该方式
     *
     * @param url
     * @param paramMap
     * @param headers
     * @return
     * @throws IOException
     */
    public static String sendTrace(String url, Map<String, Object> paramMap, Header[] headers) throws IOException {
        CloseableHttpResponse response = null;
        try {
            HttpTrace httpTrace = new HttpTrace(url);
            httpTrace.setHeaders(headers);
            response = getHttpClient().execute(httpTrace);
            String result = EntityUtils.toString(response.getEntity());
            response.close();
            return result;
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * @param url
     * @param filepath
     * @throws IOException
     */
    public static void sendGetDownload(String url, String filepath, Header[] headers) throws IOException {
        try {
            HttpGet httpget = new HttpGet(url);
            httpget.setHeaders(headers);
            HttpResponse response = getHttpClient().execute(httpget);
            HttpEntity entity = response.getEntity();
            InputStream is = entity.getContent();
            File file = new File(filepath);
            file.getParentFile().mkdirs();
            FileOutputStream fileout = new FileOutputStream(file);
            byte[] buffer = new byte[2048];
            int ch = 0;
            while ((ch = is.read(buffer)) != -1) {
                fileout.write(buffer, 0, ch);
            }
            is.close();
            fileout.flush();
            fileout.close();
        } catch (IOException e) {
            logger.error("http请求异常，{}", url, e);
        }
    }

    public static synchronized CloseableHttpClient getHttpClient() {
        if (httpClient == null) {
            //注册访问协议相关的Socket工厂
            Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create().register("http", PlainConnectionSocketFactory.INSTANCE)
//					.register("https", SSLConnectionSocketFactory.getSystemSocketFactory()).build();
                    .register(
                            "https",
                            new SSLConnectionSocketFactory(SSLContexts.createSystemDefault(), NoopHostnameVerifier.INSTANCE)
                    ).build();
            //HttpConnection工厂：配置写请求/解析响应处理器
            HttpConnectionFactory<HttpRoute, ManagedHttpClientConnection> connFactory = new ManagedHttpClientConnectionFactory(DefaultHttpRequestWriterFactory.INSTANCE, DefaultHttpResponseParserFactory.INSTANCE);
            //DNS解析器
            DnsResolver dnsResolver = SystemDefaultDnsResolver.INSTANCE;
            //创建池化连接管理器
            manager = new PoolingHttpClientConnectionManager(socketFactoryRegistry, connFactory, dnsResolver);
            //默认为Socket配置
            SocketConfig defaultSocketConfig =
                    SocketConfig.custom().setTcpNoDelay(true).build();
            manager.setDefaultSocketConfig(defaultSocketConfig);
            manager.setMaxTotal(300);//设置整个连接池的最大连接数
            //每个路由的默认最大连接，每个路由实际 最大连接数默认为
            //DefaultMaxPerRoute控制，而MaxTotal是控制整个池子最大数
            //设置过小无法支持大并发（ConnectionPoolTimeoutException:
            //Timeout wating for connection from pool),路由是对maxTotal的细分
            manager.setDefaultMaxPerRoute(200);//每个路由最大连接数
            //在人连接池获取连接时，连接不活跃多长时间后需要进行一次验证，默认为2s
            manager.setValidateAfterInactivity(5 * 1000);

            //默认请求配置
            RequestConfig defaultRequestConfig =
//                    RequestConfig.custom().setConnectTimeout(3 * 1000)
//                            //设置连接超时时间，2s
//                            .setSocketTimeout(7 * 1000)//设置等待数据超时时间，5s
                    RequestConfig.custom().setConnectTimeout(120 * 1000)
                            //设置连接超时时间，30s
                            .setSocketTimeout(120 * 1000)//设置等待数据超时时间，30s
                            .setConnectionRequestTimeout(2000)//设置从连接池获取连接的等待超时时间
                            .build();

            //创建HttpClient
            httpClient = HttpClients.custom()
                    .setConnectionManager(manager)
                    .setConnectionManagerShared(false)//连接池不是共享模式
                    .evictIdleConnections(120, TimeUnit.SECONDS)//定期回收空闲连接
                    .evictExpiredConnections()//定期回收过期连接
                    .setConnectionTimeToLive(120, TimeUnit.SECONDS)//连接存活时间，如果不设置，则根据长连接信息决定
                    .setDefaultRequestConfig(defaultRequestConfig)//设置默认请求配置
                    .setConnectionReuseStrategy(DefaultConnectionReuseStrategy.INSTANCE)//连接重用策略，即是否能keepAlive
                    .setKeepAliveStrategy(DefaultConnectionKeepAliveStrategy.INSTANCE)//长连接配置，即获取长连接生产多长时间
                    .setRetryHandler(new DefaultHttpRequestRetryHandler(
                            3,
                            true
                    ))//设置重试次数，默认是3次;当前是禁用掉（根据 需要开启）
                    .build();

            //JVM停止或重启时，关闭连接池释放掉连接（跟数据库连接池类似）
            Runtime.getRuntime().addShutdownHook(new Thread() {
                @Override
                public void run() {
                    try {
                        httpClient.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
        }
        return httpClient;
    }
}
