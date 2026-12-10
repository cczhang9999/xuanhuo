package com.yabo.domainsPool.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.entity.CertificateVo;
import com.yabo.domainsPool.entity.DomainAutoBuyPool;
import com.yabo.domainsPool.entity.S3DomainVo;
import com.yabo.domainsPool.forest.TencentClient;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.domainsPool.service.DomainAutoBuyPoolService;
import com.yabo.util.*;
import com.yabo.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.persistence.criteria.Predicate;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/certPool")
public class CertificateBuyPoolController {
    //域名规则小写+数字
    public static String[] chars = new String[]{"a", "b", "c", "d", "e", "f",
            "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s",
            "t", "u", "v", "w", "x", "y", "z", "0", "1", "2", "3", "4", "5",
            "6", "7", "8", "9"};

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

    @Resource
    private TencentClient tencentClient;

    @Autowired
    private CertificatePoolService certificatePoolService;

    @Autowired
    private DomainAutoBuyPoolService domainAutoBuyPoolService;



    /**
     * 购买证书
     */
    private List<String> buyCertificate(List<String> domainList, HashMap<String,String> orderIdAndDomainMap) {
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
                        orderIdAndDomainMap.put(domain,id);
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
//                                        CertificateEntity certificateEntity = new CertificateEntity();
                                        CertificateEntity certificateEntity = certificatePoolService.findByHostDomain(hostDomain);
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
                                        if (!certBuySuccessList.contains(hostDomain)) {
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


    /**
     * 分页功能
     * 域名池，证书池看板
     */
    @GetMapping("/getCertMessage")
    public Result getCertMessage(CertificateEntity certificateEntity,
                                 @PageableDefault(sort = {"createTime"}, size = 10, direction = Sort.Direction.DESC) Pageable pageable){
        //分页功能
        Specification<CertificateEntity> spec = (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.isNoneBlank(certificateEntity.getProcessInstanceId()))
                predicates.add(criteriaBuilder.like(root.get("processInstanceId").as(String.class),"%" + certificateEntity.getProcessInstanceId() + "%"));
            if (StringUtils.isNoneBlank(certificateEntity.getDomain()))
                predicates.add(criteriaBuilder.like(root.get("domain").as(String.class),"%" + certificateEntity.getDomain() + "%"));
            if (StringUtils.isNoneBlank(certificateEntity.getHostDomain()))
                predicates.add(criteriaBuilder.like(root.get("hostDomain").as(String.class),"%" + certificateEntity.getHostDomain() + "%"));
            if (certificateEntity.getStatus() != null)
                predicates.add(criteriaBuilder.equal(root.get("status").as(Integer.class),certificateEntity.getStatus()));
            if (StringUtils.isNoneBlank(certificateEntity.getCertificateId()))
                predicates.add(criteriaBuilder.like(root.get("certificateId").as(String.class),"%" + certificateEntity.getCertificateId() + "%"));
            if (StringUtils.isNoneBlank(certificateEntity.getType()))
                predicates.add(criteriaBuilder.like(root.get("type").as(String.class),"%" + certificateEntity.getType() + "%"));
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<CertificateEntity> page = certificatePoolService.findAll(spec, pageable);
        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }

    /**
     * 修改数据库信息
     * @return
     */
    @PostMapping("/update")
    public Result update(@RequestBody CertificateVo certificateVo){
        if (certificateVo == null){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }
        List<String> list = Arrays.asList(certificateVo.getCertIdList().split(","));
        int status = certificateVo.getStatus();
        int i = certificatePoolService.updateByIdList(list, status);
        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }


    /**
     * 购买s3证书
     */
    @PostMapping("/buyS3Cert")
    public Result buyS3Cert(@RequestBody S3DomainVo s3DomainVo) {
        String type = s3DomainVo.getType();
        //购买录入网关
        if (type.equals("3")){
            insertAgy(s3DomainVo);
        }

        //购买录入S3
        if (type.equals("2")){
            insertS3(s3DomainVo);
        }

        return ResultUtil.success(ResponseCodeEnum.SUCCESS);
    }

    /**
     * 网关 录入
     * @param s3DomainVo
     */
    private void insertAgy(S3DomainVo s3DomainVo) {
        ArrayList<String> buyAgyCertList = new ArrayList<>();
        String type = s3DomainVo.getType();
        //原集合
        List<String> voDomainList = s3DomainVo.getDomainList();
        //去重
        List<String> vdList = voDomainList.stream().distinct().collect(Collectors.toList());
        log.info("独角兽录入域名集合：" + vdList);
        vdList.stream().forEach(voDomain->{
            if (!StringUtils.isBlank(voDomain)){
                for (int i = 1; i <= s3DomainVo.getNumber(); i++) {
                    String uuid = UUID.randomUUID().toString().replace("-", "");
                    String d = "agy" + uuid.substring(2,7) + "." + voDomain;
                    buyAgyCertList.add(d);
                }
            }

        });
        log.info("录入生成集合：" + buyAgyCertList);
        buyCert(buyAgyCertList, type);
    }

    /**
     * S3类型 录入
     * @param s3DomainVo
     */
    @Nullable
    private void insertS3(S3DomainVo s3DomainVo) {
        String type = s3DomainVo.getType();

        ArrayList<String> buyS3CertList = new ArrayList<>();
        //原集合
        List<String> voDomainList = s3DomainVo.getDomainList();


        //去重
        List<String> vdList = voDomainList.stream().distinct().collect(Collectors.toList());
        log.info("独角兽录入域名集合：" + vdList);
        vdList.stream().forEach(voDomain->{
            if (!StringUtils.isBlank(voDomain)){
                List<String> list = Arrays.asList(voDomain.split("\\."));
                if (list.size() < 3){
                    int number = s3DomainVo.getNumber();
                    int i = 0;
                    while (i < number){
                        //生成6位
                        StringBuilder hostBuffer = new StringBuilder();

                        String uuid = UUID.randomUUID().toString().replace("-", "");

                        for (int j = 0; j < 5; j++) {
                            String str = uuid.substring(j * 2, j * 2 + 4);
                            int x = Integer.parseInt(str, 16);
                            hostBuffer.append(chars[x % 0x24]);
                        }
                        String d = hostBuffer.replace(2, 3, "s3").toString();
                        List<String> domains = certificatePoolService.findHostDomainByDomain(voDomain);
                        List<String> collect = domains.stream().filter(x -> x.contains(d)).collect(Collectors.toList());
                        if (collect.size() > 0){
                            continue;
                        }
                        i++;
                        buyS3CertList.add(d + "." + voDomain);
                    }
                }else {
                    //查询数据库中是否存在当前域名
                    CertificateEntity domain = certificatePoolService.findByHostDomain(voDomain);
                    if (domain == null){
                        buyS3CertList.add(voDomain);
                    }
                }
            }

        });
        log.info("录入生成集合：" + buyS3CertList);
        buyCert(buyS3CertList, type);
    }

    private void buyCert(ArrayList<String> certList,String type){

        List<CertificateEntity> successCertEntityList = new ArrayList<>();
        List<String> certBuySuccessList = new ArrayList<>();
        List<String> certBuyFailList = new ArrayList<>();


        /** ----购买证书-----  **/
        HashMap<String,String> orderIdAndDomainMap = new HashMap<>();
        List<String> certBuyNoList = buyCertificate(certList, orderIdAndDomainMap);
        if (certBuyNoList.size() == 0) {
            log.info("S3域名证书购买失败！！！");
            return;
        }
        //购买流程单存储入库
        certificatePoolService.saveByAll(orderIdAndDomainMap,type);
        log.info("----购买订单号保存结束");

        log.info("----证书池---开始查询购买结果");
        /** ----查询证书购买结果---- **/
        Map<String, List> certResult = getCertResult(certBuyNoList, certList, successCertEntityList, certBuySuccessList, certBuyFailList, type);
        List<String> certBuyProcessList = certResult.get("certBuyProcessList");//购买进行中的集合
        List<String> buyOrderList = certResult.get("buyOrderList");             //购买进行中的订单号
        certBuySuccessList = certResult.get("certBuySuccessList");              //购买成功的证书集合
        certBuyFailList = certResult.get("certBuyFailList");                    //购买失败的证书集合
        successCertEntityList = certResult.get("successCertEntityList");        //成功的证书对象

        Boolean flag = true;
        int times = 0;
        while (flag) {
            times++;
            if (times > 10) {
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
        log.info("购买成功的证书集合：" + certBuySuccessList);
        log.info("购买失败的证书集合：" + certBuyFailList);

        //入库
        log.info("--------开始入库-------");
        if (!successCertEntityList.isEmpty()) {

            try {
                certificatePoolService.saveAll(successCertEntityList);
            } catch (Exception e) {
                log.info("************************持久化异常：" + successCertEntityList);
                e.printStackTrace();
            }
        }
        log.info("录入结束！！！");
    }

    /**
     * 判断是否过期
     *
     * @param dateParam
     */
    private Boolean compareTo(String dateParam) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = null;
        try {
            date = sdf.parse(dateParam);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        if (date.compareTo(new Date()) < 0) {
            return false;
        }
        return true;
    }

    private List<Map<String, Object>> sortByEndDate(List<Map<String, Object>> list) {
        List<Map<String, Object>> list1 = list.stream().sorted((o1, o2) -> {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                Date date1 = format.parse(o1.get("end_date").toString());
                Date date2 = format.parse(o2.get("end_date").toString());
                return Long.compare(date2.getTime(), date1.getTime());
            } catch (ParseException e) {
                e.printStackTrace();
            }
            return 0;
        }).collect(Collectors.toList());
        return list1;
    }

}
