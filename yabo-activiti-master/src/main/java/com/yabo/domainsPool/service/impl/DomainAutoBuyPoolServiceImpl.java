package com.yabo.domainsPool.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.service.impl.BaseServiceImpl;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.DomainPoolStatusEnum;
import com.yabo.domainsPool.entity.DomainAutoBuyPool;
import com.yabo.domainsPool.entity.DomainPoolVo;
import com.yabo.domainsPool.forest.TkClient;
import com.yabo.domainsPool.repository.DomainAutoBuyRepository;
import com.yabo.domainsPool.service.DomainAutoBuyPoolService;
import com.yabo.process.listener.domain.buy.DomainBuyUtil;
import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.service.ConfigurationService;
import com.yabo.util.CMDBUtil;
import com.yabo.util.DomainsGenerateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DomainAutoBuyPoolServiceImpl extends BaseServiceImpl<DomainAutoBuyPool> implements DomainAutoBuyPoolService {

    @Resource
    private DomainAutoBuyRepository domainAutoBuyRepository;

    @Autowired
    private ConfigurationService configurationService;

    @Resource
    private TkClient tkClient;




    /**
     * 域名购买
     *
     * @return
     */
    @Override
    public DomainPoolVo domainBuy(Integer domainType) {

        String tkUrl = configurationService.getValueByCode("tk.url");
        String token = configurationService.getValueByCode("cmdb.fetch.token");
        String count = configurationService.getValueByCode("tk.domains.count");

        log.info("***************自动购买域名开始");

        DomainPoolVo domainPoolVo = new DomainPoolVo();

        String domainsPoolAccount = getDomainsPoolAccount();

        Integer accountId = Integer.valueOf(domainsPoolAccount);  //供应商 207

        String domainsPoolLableId = getDomainsPoolLableId();

        Integer domainLableId = Integer.valueOf(domainsPoolLableId);       //域名标签  ZF-DC 1453;

        String domainsPoolHoster = getDomainsPoolHoster();

        Integer hosterAccountId = Integer.valueOf(domainsPoolHoster);       //托管商 route53  21

        Integer parsingModelId = null;

        String starterName = "ywzb_cade";

        List<String> listNS = new ArrayList<>();    //域名NS 指定该域名由哪个DNS服务器来进行解析

        listNS.add("123");

        listNS.add("321");

        try {

            Map<String, List<String>> domainMap = new HashMap<>(); //域名主机头对应关系

            List<String> domainValList = new ArrayList<>();

            List<String> domainList = new ArrayList<>();

            log.info("***************域名类型：" + domainType);
            // 域名列表-自动生成
            if (DomainPoolStatusEnum.DOMAIN_TYPE_WWW.getCode() == domainType) {

                domainList = getValidWWWDomains();

            } else if (DomainPoolStatusEnum.DOMAIN_TYPE_WWW_YBF.getCode() == domainType) {

                domainList = getValidWWW_YBF_Domains();

            } else if (DomainPoolStatusEnum.DOMAIN_TYPE_TK_CC.getCode() == domainType){

                domainList = getValidTKDomains(domainType);

            } else if (DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode() == domainType){

                domainList = getValidTKDomains(domainType);

            } else {

                domainList = getValidDomains();

            }

//            log.info("*************域名池-域名生成{}", domainList);

            if (CollectionUtils.isEmpty(domainList)) {

                return null;
            }

            // Tk的域名
            if (DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode() == domainType || DomainPoolStatusEnum.DOMAIN_TYPE_TK_CC.getCode() == domainType){
                int prices = 0;
                //域名价格上限值
                if (DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode() == domainType){
                    prices = Integer.valueOf(configurationService.getValueByCode("tk.pool.me.size"));
                }else {
                    prices = Integer.valueOf(configurationService.getValueByCode("tk.pool.cc.size"));
                }
                int realPrices = prices;
                Map<String, List<String>> map = new HashMap<>(domainList.size());

                map.put("domains", domainList);
                Map<String, Object> tkDomainListMap = null;

                //  获取合适的域名
                try {

                    tkDomainListMap = tkClient.getTkDomainList(map, token, tkUrl);
                }catch (Exception e){
                    log.info("获取域名价格异常，请排查！！");
                    throw new RuntimeException(e.getMessage());
                }


                Integer code = Integer.parseInt(tkDomainListMap.get("code").toString());

                if (code != 0){
                    log.info("TK域名价格获取失败！！");
                    return null;
                }
                Map data = (Map) tkDomainListMap.get("data");
                List<Map<String,Object>> availableList = (List) data.get("available_list");
                //  过滤符合条件的
                List<Map<String, Object>> price = availableList.stream()
                        .filter(x -> Integer.parseInt(x.get("price").toString()) < (realPrices * 1000000)
                        && Boolean.parseBoolean(x.get("available").toString()) == true )
                        .sorted(Comparator.comparingInt(x -> Integer.parseInt(x.get("price").toString())))  //升序
                        .limit(Integer.parseInt(count))
                        .collect(Collectors.toList());
                if (price.size() == 0){
                    log.info("TK域名集合价格不存在符合条件！！！");
                    return null;
                }


                List<String> list = price.stream().map(x -> x.get("domain").toString()).collect(Collectors.toList());

                log.info("符合条件的TK域名" + list);
                //存入可使用的域名
                domainValList.addAll(list);

                List<String> domainFull = new ArrayList<>();
                list.stream().forEach(x->{
                    domainFull.add(x);
                    domainMap.put(x,domainFull);
                });

            }else {
                //非TK域名
                domainList.forEach(domain -> {

                    //去掉主机头
                    if (domain.indexOf(".") != -1) {

                        List<String> domainFull = new ArrayList<>();

                        //去掉主机头后的域名
                        String domainStr = domain.substring(domain.indexOf(".") + 1);
                        //过滤重复域名
                        if (!domainValList.contains(domainStr)) {
                            domainValList.add(domainStr);
                        }

                        if (domainMap.containsKey(domainStr)) {
                            domainFull = domainMap.get(domainStr);
                        }
                        if (!domainFull.contains(domain)) {
                            domainFull.add(domain);
                        }
                        domainMap.put(domainStr, domainFull);
                    }

                });
            }

            log.info("*****************域名主机头对应关系" + domainMap);

            //1.购买域名
            String buyOrderNo = DomainBuyUtil.domainBuy(starterName, domainValList, accountId, listNS, domainLableId, hosterAccountId, parsingModelId);

            log.info("******************购买域名单号：" + buyOrderNo);

            if (StringUtils.isBlank(buyOrderNo)) {

                log.info("******************1.域名自动购买失败！");

                return null;
            }

            domainPoolVo.setBuyOrderNo(buyOrderNo);

            domainPoolVo.setDomainMap(domainMap);

            domainPoolVo.setListNS(listNS);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return domainPoolVo;
    }

    /*
     *3.NS流程处理
     *
     * */
    @Override
    public List<DomainAutoBuyPool> getDomainNS(List<String> listNS, Map<String, Object> params, Map<String, List<String>> domainMap, Integer domainType) {

        log.info("***************NS处理");

        List<String> buyFailList = Arrays.asList(String.valueOf(params.get("domainBuyErrorContent")).trim().split(",").clone());

        List<String> nsErrorList = Arrays.asList(String.valueOf(params.get("domainNSErrorContent")).trim().split(",").clone());

        List<String> hostErrorList = Arrays.asList(String.valueOf(params.get("domainHosterErrorContent")).trim().split(",").clone());

        log.info("-----------buyFailList:" + buyFailList);
        log.info("-----------nsErrorList:" + nsErrorList);
        log.info("-----------hostErrorList:" + hostErrorList);
//
        List<String> successDomainList = new ArrayList<>();

        List<String> failDomainList = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : domainMap.entrySet()) {
            boolean check = true;
            log.info("--------------entry:{}", entry);
            if (buyFailList.contains(entry.getKey()) || nsErrorList.contains(entry.getKey()) || hostErrorList.contains(entry.getKey())) {
                check = false;
            }

            log.info("----------------------check状态：" + check);

            if (check) {
                successDomainList.add(entry.getKey());
            } else {
                failDomainList.add(entry.getKey());
            }
        }

        log.info("------------------------successDomainList:" + successDomainList);

        //带主机头的域名列表
        List<String> hostDomainList = new ArrayList<>();

        //接入ns
        String nsUrl = "/v2/bulk_nameservers2/";

        Map<String, Object> nsParamMap = new HashMap<>();
        nsParamMap.put("domains", successDomainList);
        nsParamMap.put("nameservers", listNS);

        // 发送并配置NS  附加重试机制
        String nsResult = sendNs(nsUrl, nsParamMap, "", 20);

        log.info("----nsResult:{}", nsResult);
        params.put("remarks", params.get("remarks") + ", " + nsResult);

        JSONObject nsJsonObject = JSON.parseObject(nsResult);

        int domainNSSuccessNum = 0;

        int domainNSErrorNum = 0;

        List<String> domainNSSuccessList = new ArrayList<>();
        List<String> domainNSFailList = new ArrayList<>();

        if (nsJsonObject.getIntValue("code") == 0) {
            JSONArray nsResultArray = JSON.parseArray(nsJsonObject.getString("data"));
            for (int i = 0; i < nsResultArray.size(); i++) {
                JSONObject nsJsonObject2 = JSON.parseObject(nsResultArray.get(i).toString());
                if (nsJsonObject2.getIntValue("code") == 0) {//
                    domainNSSuccessNum++;
                    domainNSSuccessList.add(nsJsonObject2.getString("domain"));
                } else {
                    domainNSErrorNum++;
                    domainNSFailList.add(nsJsonObject2.getString("domain"));
                }

                log.info("-------------------nsJsonObject2:{},{}", nsJsonObject2, nsJsonObject2.getString("msg"));

            }
        } else if (nsJsonObject.getIntValue("code") == -1) {
            domainNSErrorNum = successDomainList.size();
        }

        log.info("**************domainNSSuccessNum:" + domainNSSuccessNum);
        log.info("**************domainNSErrorNum" + domainNSErrorNum);
        log.info("**************domainNSErrorContent" + StringUtils.join(domainNSFailList, ","));

        //购买与配置成功的域名
        List<String> domainSuccessList = new ArrayList<>();

        List<DomainAutoBuyPool> domainAutoBuyPools = new ArrayList<>();

        //生成主机头
        for (String domain : domainNSSuccessList) {

            List<String> tmpHostDomainList = domainMap.get(domain);

            for (String hostDomain : tmpHostDomainList) {
                if (!hostDomainList.contains(hostDomain)) {

                    hostDomainList.add(hostDomain);

                    domainSuccessList.add(domain);
                    //持久化准备
                    DomainAutoBuyPool domainAutoBuyPool = new DomainAutoBuyPool();

                    domainAutoBuyPool.setDomain(hostDomain);    //保存包含主机头的域名

                    domainAutoBuyPool.setCreateTime(new Date());

                    //状态为已购买
                    domainAutoBuyPool.setStatus(DomainPoolStatusEnum.DOMAIN_BUY.getCode());

                    domainAutoBuyPool.setDomainType(domainType);

                    domainAutoBuyPools.add(domainAutoBuyPool);
                }
            }
        }

        log.info("------------------------domainSuccessList:" + domainSuccessList);

        log.info("------------------------params:" + params);

        return domainAutoBuyPools;
    }

    /*
     * 2.域名结果查询
     *
     * */
    @Override
    public Map<String, Object> getDomainResult(String buyOrderNo) {
        Integer tryCount = 0;

        Boolean tryStatus = true;

        String reusltData = "";

        Map<String, Object> params = new HashMap<>();
        //TODO  调整查询等待次数与时间
        while (tryCount < 10 && tryStatus) {

            //远程调用结果查询
            reusltData = DomainBuyUtil.getDomainBuyResult(buyOrderNo);

            log.info("--------------2.域名结果查询 reusltData: " + reusltData);

            int result = DomainBuyUtil.formatDomainBuyResult(buyOrderNo, reusltData);

            log.info("--------------result: " + result);

            if (result == 0) {

                tryCount++;

                // 1分钟后再进行结果查询
                try {
                    Thread.sleep(1000 * 60);

                    log.info("****************域名查询第{}次尝试", tryCount);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                continue;
            }

            tryStatus = false;
        }

        //获取成功节点数据
        params = DomainBuyUtil.getDomainBuySuccessResultMap(reusltData);

        log.info("**************最终域名结果查询：" + params);

        return params;
    }


    /**
     * 发送并配置NS  附加重试机制
     *
     * @param nsUrl
     * @param nsParamMap
     * @param mes
     * @param times
     * @return
     */
    public static String sendNs(String nsUrl, Map<String, Object> nsParamMap, String mes, int times) {
        if (times <= 0) {
            return mes;
        }
        try {
            String nsResult = CMDBUtil.executeApiRequest("domain2", nsUrl, "POST", nsParamMap);
            JSONObject nsJsonObject = JSON.parseObject(nsResult);
            if (nsJsonObject.getIntValue("code") == -1) {
                throw new RuntimeException(nsResult);
            }
            return nsResult;
        } catch (Exception e) {

            try {
                log.info("***********NS配置失败间隔3分钟");

                Thread.sleep(30000);

                String s = sendNs(nsUrl, nsParamMap, e.toString(), times - 1);
                return s;
            } catch (InterruptedException interruptedException) {
                throw new RuntimeException("NS配置调用异常，请管理员检查----------");
            }
        }
    }

    public List<String> getValidDomains() {

        List<String> domainList = new ArrayList<>();

        for (int i = 0; i < 10; i++) {

            String domain = DomainsGenerateUtil.getDomain();

            domainList.add(domain);
        }

        return domainList;
    }


    public List<String> getValidWWWDomains() {

        List<String> domainList = new ArrayList<>();

        for (int i = 0; i < 10; i++) {

            String domain = DomainsGenerateUtil.getWWW_Domain();

            domainList.add(domain);
        }

        return domainList;
    }

    public List<String> getValidWWW_YBF_Domains() {

        List<String> domainList = new ArrayList<>();

        for (int i = 0; i < 10; i++) {

            String domain = DomainsGenerateUtil.getWWW_YBF_Domain();

            domainList.add(domain);
        }

        return domainList;
    }

    /**
     * 获取TK相关域名集合
     * @param domainType
     * @return
     */
    private List<String> getValidTKDomains(Integer domainType) {

        List<String> domainList = new ArrayList<>();
        int i = 0;
        while (i < 10){
            String domain = "";
            if (DomainPoolStatusEnum.DOMAIN_TYPE_TK_CC.getCode() == domainType){
                domain = DomainsGenerateUtil.getTKCcDomain();
            }
            if (DomainPoolStatusEnum.DOMAIN_TYPE_TK_ME.getCode() == domainType){
                domain = DomainsGenerateUtil.getTKMeDomain();
            }
            Integer count = domainAutoBuyRepository.findByDomainAndDomainType(domain, domainType);
            if (count > 0){
                continue;
            }
            i++;
            domainList.add(domain);
        }
        return domainList;
    }

    @Override
    public List<DomainAutoBuyPool> saveAll(List<DomainAutoBuyPool> domainAutoBuyPoolList) {

        List<DomainAutoBuyPool> domainAutoBuyPools = domainAutoBuyRepository.saveAll(domainAutoBuyPoolList);

        log.info("********************域名池持久化完成：" + domainAutoBuyPools);

        return domainAutoBuyPools;
    }

    @Override
    public List<DomainAutoBuyPool> findByStatusLimit(int status, int type) {
        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyRepository.findByStatusLimit(status, type);
        return domainAutoBuyPoolList;
    }

    @Override
    public DomainAutoBuyPool findByDomain(String domain) {

        return domainAutoBuyRepository.findByDomain(domain);
    }

    @Override
    public Integer countByStatus(int status, int domainType) {
        return domainAutoBuyRepository.countByStatusAndDomainType(status, domainType);
    }

    @Override
    public List<DomainAutoBuyPool> findByStatusAndDomainType(int status, int domainType) {

        List<DomainAutoBuyPool> domainAutoBuyPoolList = domainAutoBuyRepository.findByStatusAndDomainType(status, domainType);

        return domainAutoBuyPoolList;
    }

    /**
     * 获取域名池大小
     */
    @Override
    public String getDomainsPoolSize() {
        return configurationService.getValueByCode("domain.pool.size");
    }

    @Override
    public DomainAutoBuyPool getDomainByName(String domain) {

        return domainAutoBuyRepository.findByDomain(domain);
    }

    @Override
    public String getMeDomainsPoolSize() {
        return configurationService.getValueByCode("domain.pool.tkme.size");
    }

    @Override
    public String getCcDomainsPoolSize() {
        return configurationService.getValueByCode("domain.pool.tkcc.size");
    }

    /**
     * 获取域名池大小
     */
    @Override
    public String getWWWDomainsPoolSize() {
        return configurationService.getValueByCode("domain.pool.www.size");
    }

    @Override
    public String getWWWYBFDomainsPoolSize() {
        return configurationService.getValueByCode("domain.pool.www.ybf.size");
    }

    /**
     * 获取域名池供应商
     */
    public String getDomainsPoolAccount() {
        return configurationService.getValueByCode("domain.pool.account");
    }

    /**
     * 获取域名池域名标签
     */
    public String getDomainsPoolLableId() {
        return configurationService.getValueByCode("domain.pool.lableid");
    }

    /**
     * 获取域名池托管商
     */
    public String getDomainsPoolHoster() {
        return configurationService.getValueByCode("domain.pool.hoster");
    }

}

