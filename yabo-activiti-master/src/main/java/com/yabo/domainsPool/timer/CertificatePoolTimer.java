package com.yabo.domainsPool.timer;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.entity.DomainAutoBuyPool;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.domainsPool.service.DomainAutoBuyPoolService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.CMDBUtil;
import com.yabo.util.RedisLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CertificatePoolTimer {
    private static String lockKey = "CertificateBuyKey";

    //证书账号
    @Value("${certificate.account}")
    private String certAccount;
    //证书产品
    @Value("${certificate.pid}")
    private String certPid;
    //证书时期
    @Value("${certificate.period}")
    private String certPeriod;
    //证书分组
    @Value("${certificate.group}")
    private String certGroupId;


    @Autowired
    private CertificatePoolService certificatePoolService;

    @Autowired
    private DomainAutoBuyPoolService domainAutoBuyPoolService;


    /**
     * 定时器执行task
     * cron 秒 分 时 日 月 年
     */
    @Scheduled(cron = "0 0/10 * * * *")
    public void executeTask() {
        log.info("**********证书池定时器启动**********");

        //判断证书池中是否有充足的可用证书
        String type = "0";
        int count = certificatePoolService.findByStatus(0, type);
        log.info("当前证书池有{}个可用证书",count);
        buyCertificateDomain(count, type);
    }


    @Scheduled(cron = "0 0/10 * * * *")
    public void executeTask2() {
        log.info("**********www证书池定时器启动**********");

        //判断证书池中是否有充足的www可用证书
        String type = "1";
        int count = certificatePoolService.findByStatus(0, type);
        log.info("当前www证书池有{}个可用证书",count);
        buyCertificateDomain(count, type);
    }

    @Scheduled(cron = "0 0/10 * * * *")
    public void executeTask3() {
        log.info("**********wwwybf证书池定时器启动**********");

        //判断证书池中是否有充足的www可用证书
        String type = "5";
        int count = certificatePoolService.findByStatus(0, type);
        log.info("当前wwwybf证书池有{}个可用证书",count);
        buyCertificateDomain(count, type);
    }

//    @Scheduled(cron = "0 0/10 * * * *")
    public void executeTask4() {
        log.info("**********TK me证书池定时器启动**********");

        //判断证书池中是否有充足的me可用证书
        String type = "6";
        int count = certificatePoolService.findByStatus(0, type);
        log.info("当前TK me证书池有{}个可用证书",count);
        buyCertificateDomain(count, type);
    }

//    @Scheduled(cron = "0 0/10 * * * *")
    public void executeTask5() {
        log.info("**********TK cc证书池定时器启动**********");

        //判断证书池中是否有充足的cc可用证书
        String type = "7";
        int count = certificatePoolService.findByStatus(0, type);
        log.info("当前TK cc证书池有{}个可用证书",count);
        buyCertificateDomain(count, type);
    }



    private void buyCertificateDomain(int count, String type) {
        String size = "";
        //获取证书池大小
        if(type.equals("0")){
            size = certificatePoolService.getSize("certificate.pool.size");
        }
        if(type.equals("1")){
            size = certificatePoolService.getSize("certificate.www.ebpay.size");
        }
        if(type.equals("5")){
            size = certificatePoolService.getSize("certificate.www.ybf.size");
        }
        if(type.equals("6")){
            size = certificatePoolService.getSize("certificate.tk.me.size");
        }
        if(type.equals("7")){
            size = certificatePoolService.getSize("certificate.tk.cc.size");
        }
        //判断是否有足够的有证书的域名
        int sizeI = Integer.parseInt(size);
        if (count < sizeI) {

            Random random = new Random();
            int randomNumber = random.nextInt(900) + 100;
            try {
                Thread.sleep(randomNumber);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            //尝试取锁
            RedisLock redisLock = ApplicationContextUtil.getObject(RedisLock.class);
            boolean lock = redisLock.tryLock(lockKey, String.valueOf(randomNumber));
            if (lock) {
                try {
                    List<DomainAutoBuyPool> domainAutoBuyPoolList = null;
                    List<String> domainList = null;
                    if (type.equals("1")){
                        //从域名池中获取
                        domainAutoBuyPoolList = domainAutoBuyPoolService.findByStatusLimit(0, Integer.parseInt(type));
                        domainList = domainAutoBuyPoolList.stream().map(x -> x.getDomain()).collect(Collectors.toList());
                        log.info("获取wwwebpay证书集合：" + domainList);
                    }
                    if (type.equals("0")){
                        //从域名池中获取
                        domainAutoBuyPoolList = domainAutoBuyPoolService.findByStatusLimit(0, Integer.parseInt(type));
                        domainList = domainAutoBuyPoolList.stream().map(x -> x.getDomain()).collect(Collectors.toList());
                        log.info("获取证书集合：" + domainList);
                    }
                    if (type.equals("5")){
                        //从域名池中获取
                        domainAutoBuyPoolList = domainAutoBuyPoolService.findByStatusLimit(0, Integer.parseInt(type));
                        domainList = domainAutoBuyPoolList.stream().map(x -> x.getDomain()).collect(Collectors.toList());
                        log.info("获取wwwybf证书集合：" + domainList);
                    }
                    if (type.equals("6")){
                        //从域名池中获取
                        domainAutoBuyPoolList = domainAutoBuyPoolService.findByStatusLimit(0, Integer.parseInt(type));
                        domainList = domainAutoBuyPoolList.stream().map(x -> x.getDomain()).collect(Collectors.toList());
                        log.info("获取TK me证书集合：" + domainList);
                    }
                    if (type.equals("7")){
                        //从域名池中获取
                        domainAutoBuyPoolList = domainAutoBuyPoolService.findByStatusLimit(0, Integer.parseInt(type));
                        domainList = domainAutoBuyPoolList.stream().map(x -> x.getDomain()).collect(Collectors.toList());
                        log.info("获取TK cc证书集合：" + domainList);
                    }

                    //判断域名池中是否有可用域名
                    if (domainList.size() > 0) {
                        List<CertificateEntity> successCertEntityList = new ArrayList<>();
                        List<String> certBuySuccessList = new ArrayList<>();
                        List<String> certBuyFailList = new ArrayList<>();


                        // 修改状态为1
                        domainAutoBuyPoolList.stream().forEach(x -> {x.setStatus(1);x.setUpdateTime(new Date());});
                        domainAutoBuyPoolService.saveAll(domainAutoBuyPoolList);
                        log.info("修改域名数据库状态成功 1 -------");
                        log.info("----证书池---开始购买证书" + domainList);

                        /** ----购买证书-----  **/
                        List<String> certBuyNoList = buyCertificate(domainList);
                        if (certBuyNoList.size() == 0) {
                            return;
                        }

                        log.info("----证书池---开始查询购买结果");
                        /** ----查询证书购买结果---- **/
                        Map<String, List> certResult = getCertResult(certBuyNoList, domainList, successCertEntityList, certBuySuccessList, certBuyFailList, type);
                        List<String> certBuyProcessList =  certResult.get("certBuyProcessList");//购买进行中的集合
                        List<String> buyOrderList = certResult.get("buyOrderList");             //购买进行中的订单号
                        certBuySuccessList = certResult.get("certBuySuccessList");              //购买成功的证书集合
                        certBuyFailList = certResult.get("certBuyFailList");                    //购买失败的证书集合
                        successCertEntityList = certResult.get("successCertEntityList");        //成功的证书对象

                        Boolean flag = true;
                        int times = 0;
                        while (flag) {
                            times++;
                            if (times > 6){
                                flag = false;
                                log.info("重试已经超过六次");
                            }
                            log.info("------循环体------");
                            log.info("cerBuyProcessList:" + certBuyProcessList + "    -------    " + "buyOrderList:" + buyOrderList);
                            //如果有存在进行中的集合，那么再次查询
                            if (!certBuyProcessList.isEmpty() && !buyOrderList.isEmpty()) {
                                //查询前先等待2分钟
                                try {
                                    Thread.sleep(60 * 1000 * 2);
                                } catch (Exception e) {
                                }
                                certResult = getCertResult(buyOrderList, certBuyProcessList, successCertEntityList, certBuySuccessList, certBuyFailList, type);
                                log.info("循环查询的结果：" + certResult);
                                certBuyProcessList = certResult.get("certBuyProcessList");   //购买进行中的集合
                                buyOrderList = certResult.get("buyOrderList");             //购买进行中的订单号
                                certBuySuccessList = certResult.get("certBuySuccessList");              //购买成功的证书集合
                                certBuyFailList = certResult.get("certBuyFailList");                    //购买失败的证书集合
                                successCertEntityList = certResult.get("successCertEntityList");        //成功的证书对象
                            }
                            //如果进行中集合为空 那么结束循环
                            if (certBuyProcessList.isEmpty()) {
                                flag = false;
                            }
                        }
                        //入库
                        if (!successCertEntityList.isEmpty()) {

                            try {
                                certificatePoolService.saveAll(successCertEntityList);
                            }catch (Exception e){
                                log.info("************************持久化异常："+successCertEntityList);
                                e.printStackTrace();
                            }


                            log.info("购买证书域名入库成功-------" + certBuySuccessList);
                            //修改域名池域名状态
                            for (String domain : certBuySuccessList) {
                                DomainAutoBuyPool domainEntity = domainAutoBuyPoolService.findByDomain(domain);
                                domainEntity.setStatus(2);
                                domainEntity.setUpdateTime(new Date());
                                domainAutoBuyPoolService.save(domainEntity);
                                log.info("-------修改域名数据库状态成功-------" + domain);
                            }
                            log.info("------------修改成功的证书集合状态：" + certBuySuccessList);
                        }
                        if (!certBuyFailList.isEmpty()) {
                            for (String domain : certBuyFailList) {
                                DomainAutoBuyPool domainEntity = domainAutoBuyPoolService.findByDomain(domain);
                                domainEntity.setStatus(0);
                                domainEntity.setUpdateTime(new Date());
                                domainAutoBuyPoolService.save(domainEntity);
                                log.info("-------修改失败的域名状态：" + domain);
                            }
                            log.info("------------修改失败的域名集合状态：" + certBuyFailList);
                        }

                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //解锁
                    redisLock.releaseLock(lockKey, String.valueOf(randomNumber));
                }
            }
        }
    }

    /**
     * 购买证书
     */
    private List<String> buyCertificate(List<String> domainList) {
        ArrayList<String> buyOrderNoList = new ArrayList<>();

        //调用接口购买证书
        /**  证书购买  **/
        try {
            //收费证书传入参数
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("vendor_id", certAccount);
            paramMap.put("pid", certPid);
            paramMap.put("period", certPeriod);
            paramMap.put("group_id", certGroupId);
            paramMap.put("retry", 1);
            paramMap.put("interval", 10);

            domainList.stream().forEach(domain -> {
                List<String> tmpList = new ArrayList<>();
                tmpList.add(domain);
                paramMap.put("domains", tmpList);
                log.info("----------------------证书购买参数：{}", paramMap);
//				String result ="{\"code\":0,\"msg\":\"\\u521b\\u5efa\\u6210\\u529f\",\"data\":{\"id\":49}}";

                String result = CMDBUtil.executeApiRequest("cert", "/v1/to_order/", "POST", paramMap);

                log.info("---------------------result:{}", result);
                JSONObject jsonObject = JSON.parseObject(result);

                log.info("---------------------jsonObject:{}", jsonObject);
                if (jsonObject.getIntValue("code") == 0) {
                    JSONObject resultObject = JSON.parseObject(jsonObject.getString("data"));
                    if (StringUtils.isNotEmpty(resultObject.getString("id"))) {
                        String id = resultObject.getString("id");
                        buyOrderNoList.add(id);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.info("证书购买订单集合：" + buyOrderNoList);
        return buyOrderNoList;
    }


    /**
     * 证书结果查询
     *
     * @param buyOrderNoList
     * @return
     */
    private Map<String, List> getCertResult(List<String> buyOrderNoList,
                                            List<String> domainList,
                                            List<CertificateEntity> successCertEntityList,
                                            List<String> certBuySuccessList,
                                            List<String> certBuyFailList,
                                            String type
    ) {
        Map<String, List> map = new HashMap<>();

        //证书购买进行中的集合
        List<String> certBuyProcessList = new ArrayList();

        //购买进行中的订单集合
        List<String> buyOrderList = new ArrayList();



        /**  查询购买结果  **/
        log.info("----开始查询购买证书结果-----");
        buyOrderNoList.stream().forEach(no -> {
            //url
            log.info("no参数：" + no);
            String url = "/v1/to_order/?id=" + no;
            String result = CMDBUtil.getApiValue("cert", url);
            log.info("---------------------查询证书购买结果 result:{}", result);

            JSONObject jsonObject = JSON.parseObject(result);

            log.info("---------------------jsonObject:{}", jsonObject);

            if (jsonObject.getIntValue("code") == 0) {
                JSONArray objArray = JSON.parseArray(jsonObject.getString("data"));
                for (Object obj : objArray) {
                    Map<String, Object> paramForm = JSON.parseObject(obj.toString(), Map.class);

                    log.info("----------------paramForm:{}", paramForm);
                    if (StringUtils.equals("成功", paramForm.get("status").toString())) {
                        //判断哪个域名购买证书成功
                        List<String> domains = (List<String>) paramForm.get("domains");
                        log.info("---------------domains:{}", domains);

                        for (String hostDomain : domains) {
                            if (domainList.contains(hostDomain) && !certBuySuccessList.contains(hostDomain)) {
//                                certBuySuccessList.add(hostDomain);

                                //查询证书Id
                                String url2 = "/v1/ssl_cert/?to_order_id=" + no;
                                String result2 = CMDBUtil.getApiValue("cert", url2);

                                JSONObject jsonObject2 = JSON.parseObject(result2);
                                if (jsonObject2.getIntValue("code") == 0) {

                                    JSONArray jsonArray2 = JSON.parseArray(jsonObject2.getString("data"));

                                    log.info("----------------证书ID查询成功 -jsonArray2:{}", jsonArray2);

                                    for (Object obj2 : jsonArray2) {
                                        Map<String, Object> paramForm3 = JSON.parseObject(obj2.toString(), Map.class);
                                        //证书id
                                        String certId = paramForm3.get("id").toString();
                                        //过期时间
                                        String endDate = paramForm3.get("end_date").toString();
                                        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                                        Date date = null;
                                        try {
                                            date = dateFormat.parse(endDate);
                                        } catch (ParseException e) {
                                            e.printStackTrace();
                                        }
                                        //构建存储参数  证书
                                        CertificateEntity certificateEntity = new CertificateEntity();
                                        certificateEntity.setCertificateName(hostDomain + ":" + certId);
                                        certificateEntity.setCertificateId(certId);

                                        int firstDotIndex = hostDomain.indexOf('.'); // 获取第一个句号的索引位置
                                        String domain = hostDomain.substring(firstDotIndex + 1).trim(); // 获取第一个句号后面的部分，并去除首尾空格
                                        certificateEntity.setDomain(domain);
                                        certificateEntity.setProcessInstanceId("0");
                                        certificateEntity.setHostDomain(hostDomain);
                                        certificateEntity.setStatus(0);
                                        certificateEntity.setCreateTime(new Date());
                                        certificateEntity.setExpirationTime(date);
                                        certificateEntity.setType(type);
//                                        certificatePoolService.save(certificateEntity);
                                        successCertEntityList.add(certificateEntity);
                                        log.info("购买成功的证书对象：" + certificateEntity);
                                        if (!certBuySuccessList.contains(hostDomain)){
                                            certBuySuccessList.add(hostDomain);
                                        }
                                        log.info("购买成功的域名：" + hostDomain);
                                    }
                                }

                            }
                        }
                    } else if (StringUtils.equals("失败", paramForm.get("status").toString())) {

                        //判断哪个域名购买证书失败
                        List<String> domainLists = (List<String>) paramForm.get("domains");
                        log.info("------------购买证书失败域名:{}", domainLists);
                        for (String domain : domainLists) {
                            certBuyFailList.add(domain);
                            log.info("购买失败的域名：" + domain);
                        }

                    } else if (StringUtils.equals("进行中", paramForm.get("status").toString())) {

                        if (!buyOrderList.contains(no)) {
                            buyOrderList.add(no);
                        }
                        log.info("-------------进行中no:{}", no);
                        List<String> domainLists = (List<String>) paramForm.get("domains");

                        log.info("-------------进行中domainLists:{}", domainLists);
                        for (String domain : domainLists) {
                            if (domainList.contains(domain) && !certBuyProcessList.contains(domain)) {
                                certBuyProcessList.add(domain);
                            }
                        }
                    }
                }

            } else {
                log.info("证书购买失败！！");
            }

        });

        log.info("进行中的域名集合为:{}", certBuyProcessList);
        log.info("进行中的域名订单号集合为:{}", buyOrderList);
        //局部
        map.put("certBuyProcessList", certBuyProcessList);
        map.put("buyOrderList", buyOrderList);
        //全局
        map.put("successCertEntityList", successCertEntityList);
        map.put("certBuySuccessList", certBuySuccessList);
        map.put("certBuyFailList", certBuyFailList);
        return map;
    }


}
