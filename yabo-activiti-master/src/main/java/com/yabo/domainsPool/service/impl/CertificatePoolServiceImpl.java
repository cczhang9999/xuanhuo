package com.yabo.domainsPool.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.domainsPool.entity.CertificateEntity;
import com.yabo.domainsPool.repository.CertificatePoolRepository;
import com.yabo.domainsPool.service.CertificatePoolService;
import com.yabo.ipAddWhite.entity.IpAddWhiteLog;
import com.yabo.process.entity.DomainResultEntity;
import com.yabo.process.service.DomainResultService;
import com.yabo.util.CMDBUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class CertificatePoolServiceImpl extends BaseServiceImpl<CertificateEntity> implements CertificatePoolService {


    @Autowired
    private CertificatePoolRepository certificatePoolRepository;

    @Autowired
    private DomainResultService domainResultService;

    /**
     * 根据状态查询
     *
     * @param i
     * @return
     */
    @Override
    public int findByStatus(int i, String type) {
        int count = certificatePoolRepository.findByStatus(i, type);
        return count;
    }

    @Override
    public List<CertificateEntity> saveAll(List<CertificateEntity> cerEntityListAll) {
        List<CertificateEntity> certificateEntities = certificatePoolRepository.saveAll(cerEntityListAll);

        log.info("********************证书池持久化完成：" + certificateEntities);
        return certificateEntities;
    }

    @Override
    public List<CertificateEntity> findListByStatus(int i, int certCount, String domainType) {
        List<CertificateEntity> certificateEntityList = certificatePoolRepository.findListByStatus(i, certCount, domainType);

        return certificateEntityList;
    }

    @Override
    public List<CertificateEntity> findListByStatusAndProcessInstanceId(int i, String processInstanceId) {
        List<CertificateEntity> list = certificatePoolRepository.findListByStatusAndProcessInstanceId(i, processInstanceId);
        return list;
    }

    @Override
    public CertificateEntity findByHostDomain(String domain) {
        CertificateEntity certificateEntity = certificatePoolRepository.findByHostDomain(domain);
        return certificateEntity;
    }


    @Override
    public List<CertificateEntity> findAll() {
        List<CertificateEntity> list = certificatePoolRepository.findAll();
        return list;
    }

    @Override
    public List<CertificateEntity> findByProcessInstanceId(String processInstanceId) {
        List<CertificateEntity> list = certificatePoolRepository.findByProcessInstanceId(processInstanceId);
        return list;
    }

    @Override
    public String getSize(String code) {
        String size = certificatePoolRepository.getSize(code);
        return size;
    }

    @Override
    public int updateByIdList(List<String> list, int status) {
        list.stream().forEach(x -> {
            Optional<CertificateEntity> certificateEntityOptional = certificatePoolRepository.findById(x);
            CertificateEntity certificateEntity = certificateEntityOptional.get();
            Integer entityStatus = certificateEntity.getStatus();
            //查询购买单号
            String orderId = certificateEntity.getProcessInstanceId();
            // 0-可使用  1-进行中  2-已完成  3-异常  4-购买中
            if (entityStatus == 4 && status == 0) {
                //更改购买中的证书状态为可使用
                getSync(certificateEntity, orderId);
            }else if ((entityStatus == 3 && status == 2) || (entityStatus == 1 && status == 2)){
                //  流程异常 或 流程中断 修改恢复域名状态
                //  查询流程单号 和 域名名称
                String processInstanceId = certificateEntity.getProcessInstanceId();
                String domain = certificateEntity.getHostDomain();

                //  ** 修改证书池状态以及 域名结果表失败集合域名 **
                certificateEntity.setStatus(status);
                certificatePoolRepository.save(certificateEntity);

                //  根据流程单号查询 域名结果表对应信息
                List<DomainResultEntity> domainResultList = domainResultService.findByProcessInstanceId(processInstanceId);
                if (domainResultList.size() > 0){
                    // 注:正常只有一个数据
                    for (DomainResultEntity domainResultEntity : domainResultList) {
                        //查询出  成功与失败的所有域名
                        String failList = domainResultEntity.getFailList();
                        String successList = domainResultEntity.getSuccessList();
                        List<String> failDomainList = new ArrayList<>(Arrays.asList(failList.split(",")));
                        List<String> successDomainList = new ArrayList<>(Arrays.asList(successList.split(",")));

                        //  判断失败集合中是否包含
                        boolean contains = failDomainList.contains(domain);
                        if (contains){
                            //失败集合移除当前域名
                            failDomainList.remove(domain);
                            //成功集合添加当前域名
                            successDomainList.add(domain);
                            //如果失败集合中已经没有任何域名了  内容置空
                            if (failDomainList.size() <= 0){
                                domainResultEntity.setFailList("");
                            }else {
                                domainResultEntity.setFailList(String.join(",",failDomainList));
                            }
                            domainResultEntity.setSuccessList(String.join(",",successDomainList));

                            domainResultService.save(domainResultEntity);
                        }
                    }
                }

            } else {
                certificateEntity.setStatus(status);
                certificatePoolRepository.save(certificateEntity);
                log.info("证书备用域名池修改成功！！！1");
            }
        });
        return 1;
    }

    /**
     * 更改购买中的证书状态为可使用
     */
    private void getSync(CertificateEntity certificateEntity, String orderId) {
        try{
            String url = "/v1/to_order/?id=" + orderId;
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

                            //查询证书Id
                            String url2 = "/v1/ssl_cert/?to_order_id=" + orderId;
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
                                    certificatePoolRepository.save(certificateEntity);
                                    log.info("-----------" + hostDomain + "证书修改成功！！");
                                }
                            }

                        }
                    }
                }
            } else {
                log.info("证书修改失败！！");
            }
        }catch (Exception e){
            log.info("更改购买中的证书状态为可使用 方法调用异常");
        }
    }

    /**
     * 保存购买单号
     */
    @Override
    public void saveByAll(Map<String, String> orderIdAndDomainMap, String type) {
        for (Map.Entry<String, String> entry : orderIdAndDomainMap.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            CertificateEntity certificateEntity = new CertificateEntity();
            certificateEntity.setHostDomain(key);
            certificateEntity.setCertificateId("");
            certificateEntity.setCertificateName("");
            certificateEntity.setDomain("");

            //日期默认值
            String dateString = "1000-01-01 00:00:00";
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = null;
            try {
                date = format.parse(dateString);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            certificateEntity.setCreateTime(new Date());
            certificateEntity.setExpirationTime(date);
            certificateEntity.setUseTime(date);
            certificateEntity.setType(type);
            certificateEntity.setStatus(4);
            certificateEntity.setProcessInstanceId(value);
            certificatePoolRepository.save(certificateEntity);
        }
    }

    @Override
    public List<String> findHostDomainByDomain(String domain) {
        List<String> domainList = certificatePoolRepository.findHostDomainByDomain(domain);
        return domainList;
    }

    @Override
    public List findAllByStatus(int i) {
        List<CertificateEntity> allByStatus = certificatePoolRepository.findAllByStatus(i);
        return allByStatus;
    }
}
