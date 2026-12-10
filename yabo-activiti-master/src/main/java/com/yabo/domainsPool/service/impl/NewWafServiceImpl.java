package com.yabo.domainsPool.service.impl;

import com.yabo.domainsPool.forest.NewWafClient;
import com.yabo.domainsPool.service.NewWafService;
import com.yabo.system.entity.ConfigurationEntity;
import com.yabo.system.service.ConfigurationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

@Slf4j
@Service
public class NewWafServiceImpl implements NewWafService {

    @Resource
    private NewWafClient newWafClient;

    @Autowired
    private ConfigurationService configurationService;
    @Override
    public Map getCloudGroups() {
        String url = configurationService.getValueByCode("new-waf.url");
        String token = configurationService.getValueByCode("cmdb.fetch.token");
        Map<String, Object> cloudGroups = newWafClient.getCloudGroups(token, url);
        Map items = null;

        if (!cloudGroups.isEmpty() && Integer.parseInt(cloudGroups.get("code").toString()) == 200){
            items = (Map)cloudGroups.get("items");
        }else {
            log.info("数据异常！！！！！---" + cloudGroups.size());
        }
        return items;
    }

    @Override
    public Map getWafAccounts() {
        String url = configurationService.getValueByCode("new-waf.url");
        String token = configurationService.getValueByCode("cmdb.fetch.token");
        Map<String, Object> wafAccounts = newWafClient.getWafAccounts(token, url);

        return wafAccounts;
    }
}
