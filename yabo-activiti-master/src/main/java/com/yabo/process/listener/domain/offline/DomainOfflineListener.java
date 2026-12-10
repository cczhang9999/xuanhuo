package com.yabo.process.listener.domain.offline;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.*;
import com.yabo.process.service.*;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.UserService;
import com.yabo.util.ApplicationContextUtil;
import com.yabo.util.HttpClientUtil;
import org.activiti.engine.ActivitiException;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class DomainOfflineListener implements ExecutionListener {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    /**
     * 调用第三方接口获取下线域名所属项目及标签，标签类型，插入数据库，方便展示
     */
    private static final long serialVersionUID = 1L;

    @Override
    public void notify(DelegateExecution execution) throws Exception {
        UserService userService = ApplicationContextUtil.getObject(UserService.class);
        DomainOfflineService domainOfflineService = ApplicationContextUtil.getObject(DomainOfflineService.class);
        DomainOfflineProjectService domainOfflineProjectService = ApplicationContextUtil.getObject(DomainOfflineProjectService.class);
        DomainOfflineTagGroupService domainOfflineTagGroupService = ApplicationContextUtil.getObject(DomainOfflineTagGroupService.class);
        DomainOfflineTagService domainOfflineTagService = ApplicationContextUtil.getObject(DomainOfflineTagService.class);
        ProcessApplyService processApplyService = ApplicationContextUtil.getObject(ProcessApplyService.class);

        String processInstanceId = execution.getProcessInstanceId();
        Map<String, VariableInstance> map = execution.getVariableInstances();
        String userId = map.get("userId") == null ? null : map.get("userId").getTextValue();
        String domainType = map.get("domainType") == null ? null : map.get("domainType").getTextValue();
        String domain = map.get("domain") == null ? null : map.get("domain").getTextValue();
        if (StringUtils.isBlank(domain)) {
            try {
                Thread.sleep(7000);//延迟读取
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            ProcessApplyEntity processApplyEntity = processApplyService.findByProcessInstanceId(processInstanceId);
            //设置流程启动表单参数
            String detail = processApplyEntity.getDetail();
            List<Object> detailJson = JSONArray.parseArray(detail);
            if (detailJson.size() == 1) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> detailListMap = (List<Map<String, Object>>) detailJson.get(0);//开始节点
                for (Map<String, Object> mapDetail : detailListMap) {
                    //获取发布项目信息
                    if ("domain".equals(mapDetail.get("id"))) {//获取发布项目信息
                        domain = mapDetail.get("value").toString();
                        break;
                    }
                }
            }
        }
        String domains = domain.replaceAll(" ", ",").replaceAll("[\\t\\n\\r]", ",").replaceAll("，", ",");
        //String remark = map.get("sourceRemark")==null?null:map.get("sourceRemark").getTextValue();
        Optional<UserEntity> user = userService.findById(userId);
        //	String content = CMDBUtil.getApiValue("domain2","/v2/domain_tag_group/?name="+domains);
        String content = "";
        String userToken = ConfigurationPrestrain.configurations.get("cmdb.fetch.token");
        Header[] headers = new BasicHeader[]{new BasicHeader("Auth-Token", userToken)};
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("name", domains.split(","));
        try {
            content = HttpClientUtil.sendPost(ConfigurationPrestrain.configurations.get("domain2") + "/v2/domain_tag_group/", params, headers);
            logger.info("DomainOfflineListener domain response:{}", content);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();

        }
        //content="{\"data\":[{\"id\":912333,\"name\":\"054y2d.com\",\"s_domain_id\":\"332794095\",\"s_purchase_at\":null,\"s_expire_at\":null,\"s_subaccount_id\":null,\"h_domain_id\":\"7e27008f76af43aa8c645cd9110e93b9\",\"white_lock\":0,\"h_state\":0,\"h_userlock\":0,\"h_adminlock\":0,\"h_view_type\":\"1\",\"created_at\":\"2020-10-30 04:39:15\",\"updated_at\":\"2021-04-09 15:23:20\",\"is_default\":false,\"description\":\"\",\"use_state\":3,\"h_group_id\":null,\"supplier_id\":6,\"hoster_id\":null,\"dns_instance_id\":null,\"supplier\":\"godaddy\",\"supplier_account\":\"yabotiyu2020\",\"tags\":[\"\\u4e9a\\u535a-\\u4e8c\\u7ea7\\u9632\\u5c01\\u57df\\u540d\",\"\\u5df2\\u4e0b\\u7ebf\\u57df\\u540d\"],\"projects\":[\"\\u4e9a\\u535a\",\"\\u9ed8\\u8ba4\"]},{\"id\":1194406,\"name\":\"056e28.com\",\"s_domain_id\":\"8651dcab9f9c4e90ac5869c60f690474\",\"s_purchase_at\":null,\"s_expire_at\":null,\"s_subaccount_id\":null,\"h_domain_id\":\"8651dcab9f9c4e90ac5869c60f690474\",\"white_lock\":0,\"h_state\":0,\"h_userlock\":0,\"h_adminlock\":0,\"h_view_type\":\"1\",\"created_at\":\"2021-01-14 15:06:43\",\"updated_at\":\"2021-03-30 09:54:21\",\"is_default\":false,\"description\":null,\"use_state\":2,\"h_group_id\":401,\"supplier_id\":85,\"hoster_id\":9,\"dns_instance_id\":null,\"h_group\":\"\\u5907\\u6848\\u57df\\u540d\",\"hoster\":\"aliyun\",\"hoster_account\":\"yabotiyu666\",\"supplier\":\"aliyun\",\"supplier_account\":\"yabotiyu666\",\"tags\":[\"\\u5df2\\u4f7f\\u7528\\u5907\\u6848\\u57df\\u540d\",\"\\u556a\\u556a-\\u76f4\\u64ad\\u70b9\\u64ad\\u57df\\u540d\"],\"projects\":[\"\\u5907\\u6848\\u57df\\u540d\",\"\\u556a\\u556a\"]}],\"count\":2,\"code\":0,\"not_exist_domain\":[],\"msg\":\"\\u6210\\u529f\"}";
        if (StringUtils.isBlank(content)) {
            throw new ActivitiException("调用域名系统接口失败！");
        }
        Map<?, ?> jsonMap = (Map<?, ?>) JSON.parse(content);
        if (!jsonMap.get("code").toString().equals("0")) {
            throw new ActivitiException("域名系统接口响应错误！");
        }
        JSONArray jSONArray = JSON.parseArray(jsonMap.get("data").toString());
        if (jSONArray.size() == 0) {
            throw new ActivitiException("下线域名不存在！");
        }
        Date date = new Date();//统一时间
        List<DomainOfflineEntity> domainOfflineList = new ArrayList<DomainOfflineEntity>();
        List<DomainOfflineProjectEntity> domainOfflineProjectList = new ArrayList<DomainOfflineProjectEntity>();
        List<DomainOfflineTagGroupEntity> domainOfflineTagGroupList = new ArrayList<DomainOfflineTagGroupEntity>();
        List<DomainOfflineTagEntity> domainOfflineTagList = new ArrayList<DomainOfflineTagEntity>();
        for (int i = 0; i < jSONArray.size(); i++) {
            String projects = jSONArray.getJSONObject(i).get("projects") == null ? "" : jSONArray.getJSONObject(i).get("projects").toString();//所属项目
            String tags = jSONArray.getJSONObject(i).get("tags") == null ? "" : jSONArray.getJSONObject(i).get("tags").toString();//所属标签
            String name = jSONArray.getJSONObject(i).get("name") == null ? "" : jSONArray.getJSONObject(i).get("name").toString();//域名
            String tagGroup = jSONArray.getJSONObject(i).get("tag_group") == null ? "" : jSONArray.getJSONObject(i).get("tag_group").toString();//所属标签分类
            JSONArray projectsArray = JSON.parseArray(projects);
            JSONArray tagsArray = JSON.parseArray(tags);
            JSONArray tagGroupArray = JSON.parseArray(tagGroup);
            //下面是域名基本信息

            DomainOfflineEntity domainOffline = new DomainOfflineEntity();
            domainOffline.setDomain(name);
            domainOffline.setDomainType(domainType);
            domainOffline.setOfflineTime(date);
            domainOffline.setProcessInstanceId(processInstanceId);
            domainOffline.setRemark("");
            domainOffline.setUserId(userId);
            domainOffline.setUserName(user.map(UserEntity::getName).orElse(""));
            domainOffline.setTag(arrayToStrWithComma(tagsArray));
            domainOffline.setStatus(ProcessStatusConstant.PROCESSING);
            domainOfflineList.add(domainOffline);
            //下面是域名所属项目信息
            if (projectsArray != null && projectsArray.size() > 0) {
                for (int j = 0; j < projectsArray.size(); j++) {
                    DomainOfflineProjectEntity domainOfflineProject = new DomainOfflineProjectEntity();
                    domainOfflineProject.setDomain(name);
                    domainOfflineProject.setOfflineTime(date);
                    domainOfflineProject.setProject(projectsArray.get(j).toString());
                    domainOfflineProject.setProcessInstanceId(processInstanceId);
                    domainOfflineProject.setStatus(ProcessStatusConstant.PROCESSING);
                    domainOfflineProjectList.add(domainOfflineProject);
                }
            }
            if (tagGroupArray != null && tagGroupArray.size() > 0) {
                for (int j = 0; j < tagGroupArray.size(); j++) {
                    DomainOfflineTagGroupEntity domainOfflineTagGroup = new DomainOfflineTagGroupEntity();
                    domainOfflineTagGroup.setDomain(name);
                    domainOfflineTagGroup.setOfflineTime(date);
                    domainOfflineTagGroup.setTagGroup(tagGroupArray.get(j).toString());
                    domainOfflineTagGroup.setProcessInstanceId(processInstanceId);
                    domainOfflineTagGroup.setStatus(ProcessStatusConstant.PROCESSING);
                    domainOfflineTagGroupList.add(domainOfflineTagGroup);
                }
            }
            if (tagsArray != null && tagsArray.size() > 0) {
                for (int j = 0; j < tagsArray.size(); j++) {
                    DomainOfflineTagEntity domainOfflineTag = new DomainOfflineTagEntity();
                    domainOfflineTag.setDomain(name);
                    domainOfflineTag.setOfflineTime(date);
                    domainOfflineTag.setTag(tagsArray.get(j).toString());
                    domainOfflineTag.setProcessInstanceId(processInstanceId);
                    domainOfflineTag.setStatus(ProcessStatusConstant.PROCESSING);
                    domainOfflineTagList.add(domainOfflineTag);
                }
            }
        }
        if (domainOfflineList.size() > 0) {
            domainOfflineService.batchInsert(domainOfflineList);
        }
        if (domainOfflineProjectList.size() > 0) {
            domainOfflineProjectService.batchInsert(domainOfflineProjectList);
        }
        if (domainOfflineTagGroupList.size() > 0) {
            domainOfflineTagGroupService.batchInsert(domainOfflineTagGroupList);
        }
        if (domainOfflineTagList.size() > 0) {
            domainOfflineTagService.batchInsert(domainOfflineTagList);
        }

    }

    /**
     * 将数组转换成以逗号分隔的字符串
     *
     * @param needChange 需要转换的数组
     * @return 以逗号分割的字符串
     */
    public static String arrayToStrWithComma(JSONArray needChange) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < needChange.size(); i++) {
            sb.append(needChange.get(i).toString());
            if ((i + 1) != needChange.size()) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

}

