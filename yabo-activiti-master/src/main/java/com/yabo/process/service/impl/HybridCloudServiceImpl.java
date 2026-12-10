package com.yabo.process.service.impl;

import com.yabo.process.forest.HybridCloudClient;
import com.yabo.process.service.HybridCloudService;
import com.yabo.system.service.ConfigurationService;
import com.yabo.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sun.security.krb5.internal.APRep;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class HybridCloudServiceImpl implements HybridCloudService {

    public final static String hybridCloudToken = "hybrid_cloud_token";

    @Value("${hybridCloud.name}")
    private String userName;
    @Value("${hybridCloud.password}")
    private String password;

    @Resource
    private HybridCloudClient hybridCloudClient;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private ConfigurationService configurationService;

    public String login(String url) {
        Map<String, String> map = new HashMap<>();
        map.put("password", password);
        map.put("user_name", userName);
        Map<String, Object> result = hybridCloudClient.login(url, map);
        String code = result.get("code").toString();
        if ("200".equals(code)) {
            Map<String, String> data = (Map<String, String>) result.get("data");
            String token = data.get("token");
            redisUtils.setObject(hybridCloudToken, token, 3000L);

            return token;
        } else {
            throw new RuntimeException("混会云获取token异常");
        }

    }

    @Override
    public List<Map<String, Object>> getDepartmentList() {
        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }

        Map<String, Object> result = hybridCloudClient.getDepartmentList(url, token);
        if (result.get("code").toString().equals("200")) {
            Map<String, Object> data = (Map<String, Object>) result.get("data");
            List<Map<String, Object>> dictGroups = (List<Map<String, Object>>) data.get("dict_groups");
            return dictGroups;
        }
        throw new RuntimeException("混会云获取部门异常");
    }


    @Override
    public List<Map<String, Object>> getProgramList(String groupId) {
        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }
        Map<String, Object> list = hybridCloudClient.getProgramList(url, token, groupId);

        if (list.get("code").toString().equals("200")) {
            Map<String, Object> data = (Map<String, Object>) list.get("data");
            List<Map<String, Object>> dictProjects = (List<Map<String, Object>>) data.get("dict_projects");
            return dictProjects;
        }
        throw new RuntimeException("混会云获取项目异常");
    }


    @Override
    public List<Map<String, Object>> getIpsList(String projectId) {
        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }
        Map<String, Object> list = hybridCloudClient.getIpList(url, token, projectId);

        if (list.get("code").toString().equals("200")) {
            Map<String, Object> data = (Map<String, Object>) list.get("data");
            List<Map<String, Object>> dictIps = (List<Map<String, Object>>) data.get("dict_ips");
            return dictIps;
        }
        throw new RuntimeException("混会云获取网段异常");
    }


    @Override
    public List<Map<String, Object>> getScriptList() {
        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }
        Map<String, Object> list = hybridCloudClient.getScriptTemplates(url, token);
        log.info("list:" + list);
        if (list.get("code").toString().equals("200")) {
            Map<String, Object> data = (Map<String, Object>) list.get("data");
            List<Map<String, Object>> scriptTemplates = (List<Map<String, Object>>) data.get("script_templates");
            return scriptTemplates;
        }
        throw new RuntimeException("混会云获取脚本异常");
    }


    @Override
    public List<Map<String, Object>> getTemplates() {

        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }
        Map<String, Object> list = hybridCloudClient.getTemplates(url, token);
        log.info("list:" + list);
        if (list.get("code").toString().equals("200")) {
            Map<String, Object> data = (Map<String, Object>) list.get("data");
            List<Map<String, Object>> scriptTemplates = (List<Map<String, Object>>) data.get("templates");
            return scriptTemplates;
        }
        throw new RuntimeException("混会云获取模版异常");
    }

    @Override
    public boolean check(String message) {
        if (message.isEmpty()) {
            return false;
        }
        List<String> list = Arrays.asList(message.split("\\n"));
        if (list.size() <= 0){
            return false;
        }


        for (String mess : list) {
            List<String> data = Arrays.asList(mess.split(","));
            if (data.size() != 8){
                return false;
            }

        }
        return true;
    }

    @Override
    public List<Integer> createVms(Map<String, Object> param) {
        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }
        try {
            Map<String, Object> list = hybridCloudClient.createVms(url, token, param);
            System.out.println(list);
            if (list.get("code").toString().equals("200")) {
                Map<String, Object> data = (Map<String, Object>) list.get("data");
                List<Integer> ids = (List<Integer>) data.get("ids");
                return ids;
            }else {
                return null;
            }
        }catch (Exception e){
            log.info("混合云装机异常：" + e.getMessage());
            return null;
        }

    }

    @Override
    public List<Map<String, Object>> getVMSByName(Map<String, Object> param) {
        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }
        try {
            Map<String, Object> list = hybridCloudClient.getVMSByName(url, token, param);

            if (list.get("code").toString().equals("200")) {
                Map<String, Object> data = (Map<String, Object>) list.get("data");
                List<Map<String, Object>> vms = (List<Map<String, Object>>) data.get("vms");
                return vms;
            }else {
                return null;
            }
        }catch (Exception e){
            log.info("混合云获取虚机信息异常：" + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean updateVm(HashMap<String, Object> pm) {
        String url = configurationService.getValueByCode("hybridCloud.url");
        String token = (String) redisUtils.getObject(hybridCloudToken);

        if (token == null || token.isEmpty()) {
            token = this.login(url);
        }
        try {
            Map<String, Object> list = hybridCloudClient.updateVm(url, token, pm);

            if (list.get("code").toString().equals("200")) {
                return true;
            }else {
                return false;
            }
        }catch (Exception e){
            log.info("混合云修改虚机异常：" + e.getMessage());
            return false;
        }
    }
}
