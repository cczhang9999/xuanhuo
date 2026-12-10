package com.yabo.process.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.yabo.constant.ProcessStatusConstant;
import com.yabo.process.entity.ProcessApplyEntity;
import com.yabo.process.pagemodel.ProcessModel;
import com.yabo.process.service.GroupProcessService;
import com.yabo.process.service.ProcessApplyService;
import com.yabo.process.service.ReleaseTimesService;
import com.yabo.process.vo.ReleaseTimesVo;
import jodd.util.StringUtil;
import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.NativeHistoricProcessInstanceQuery;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReleaseTimesServiceImpl implements ReleaseTimesService {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private HistoryService historyService;

    @Autowired
    private ProcessApplyService processApplyService;

    @Autowired
    private GroupProcessService groupProcessService;

    /**
     * DC  ZF  CW  BIB
     * @param processGroup
     */
    @Override
    public Map getReleaseTimes(String processGroup, String startTime, String endTime) {
        LocalDateTime ss = LocalDateTime.now();
        List<String> groups = new ArrayList<>();
        if (StringUtil.isEmpty(processGroup)){
            groups = groupProcessService.findGroupByGroupName();
        }else {
            groups.add(processGroup);
        }
        //返回值集合
        HashMap<String, Object> map = new HashMap<>();


        for (String group : groups) {
            ArrayList<ReleaseTimesVo> allUat = new ArrayList<>();
            int allUatCount = 0;
            ArrayList<ReleaseTimesVo> allPro = new ArrayList<>();
            int allProCount = 0;
            //查询对应组的 流程定义
            List<String> proList = groupProcessService.findByGroupName(group);

            for (String proKey : proList) {   //prokey -- dcReleaseProcess
                StringBuffer sql = new StringBuffer();
                //参数集合
                Map<String,Object> parameters = new HashMap<>();
                LocalDateTime aa = LocalDateTime.now();
//                sql.append("select a.* from ACT_HI_PROCINST a inner join process_apply b on a.PROC_INST_ID_=b.process_instance_id where 1=1 and b.type = #{processDefinitionKey} AND END_TIME_ is not null ");
//                parameters.put("processDefinitionKey", proKey);
//                if (StringUtil.isNotEmpty(startTime) && StringUtil.isNotEmpty(endTime)){
//                    sql.append(" AND END_TIME_ BETWEEN #{startTime} AND #{endTime}");
//                    parameters.put("startTime", startTime);
//                    parameters.put("endTime", endTime);
//                }
//                NativeHistoricProcessInstanceQuery query = historyService.createNativeHistoricProcessInstanceQuery().sql(sql.toString());
//                for (String parameterName : parameters.keySet()) {
//                    query.parameter(parameterName, parameters.get(parameterName));
//                }
//                List<HistoricProcessInstance> processInstancesHistory = query.list();
//                List<ProcessModel> list = convertEntityToModel(processInstancesHistory);


                //获取这个时间段的所有组的域名下线流程
                List<Map<String,String>> list = processApplyService.findByTimeNoDetail(startTime, endTime, proKey);
                List<ReleaseTimesVo> releaseTimesVoList = list.stream().map(x -> {
                    ReleaseTimesVo releaseTimesVo = new ReleaseTimesVo();
                    releaseTimesVo.setProcessInstanceId(x.get("processInstanceId"));
                    releaseTimesVo.setProcessInstanceKey(x.get("type"));
                    releaseTimesVo.setProcessTitle(x.get("title"));
                    releaseTimesVo.setEndActId(x.get("endActId"));
                    releaseTimesVo.setStartActId(x.get("startActId"));
                    releaseTimesVo.setStartTime(x.get("startTime"));
                    releaseTimesVo.setEndTime(x.get("endTime"));
                    releaseTimesVo.setProcessStatus(x.get("processStatus"));
                    releaseTimesVo.setEnvironment(x.get("environment"));
                    releaseTimesVo.setEndType(x.get("endType"));
                    return releaseTimesVo;
                }).collect(Collectors.toList());


                LocalDateTime bb = LocalDateTime.now();
                Duration duration = Duration.between(aa, bb);
                logger.info("sql运行时间:"+proKey+":"+ duration.toMillis());
                //获取正常结束的流程单
                List<ReleaseTimesVo> successList = releaseTimesVoList.stream().
                        filter(x -> ProcessStatusConstant.FINISH_PROCESS_USER.equals(x.getEndType()) ||
                                ProcessStatusConstant.FINISH_PROCESS_AUTO.equals(x.getEndType())).collect(Collectors.toList());
                //再获取同意的流程单

                //获取预发灰度
                List<ReleaseTimesVo> yfHdList = successList.stream().
                        filter(x -> ProcessStatusConstant.UAT_HD.equals(x.getEnvironment())).collect(Collectors.toList());
                int yfHdCount = yfHdList.size();
                //获取生产灰度
                List<ReleaseTimesVo> scHdList = successList.stream().
                        filter(x -> ProcessStatusConstant.PRO_HD.equals(x.getEnvironment())).collect(Collectors.toList());
                int scHdCount = scHdList.size();

                //获取预发环境的集合
                // 报token无效
                List<ReleaseTimesVo> yfList = successList.stream().
                        filter(x -> ProcessStatusConstant.UAT_CN.equals(x.getEnvironment())).collect(Collectors.toList());

                int yfCount = yfList.size();
                allUatCount += yfCount;
                allUatCount += yfHdCount;
                allUat.addAll(yfList);
                allUat.addAll(yfHdList);

                //获取生产环境的集合
                List<ReleaseTimesVo> scList = successList.stream().
                        filter(x -> ProcessStatusConstant.PRD_CN.equals(x.getEnvironment())).collect(Collectors.toList());
                int scCount = scList.size();
                allProCount += scCount;
                allProCount += scHdCount;
                allPro.addAll(scList);
                allPro.addAll(scHdList);

            }
            map.put(group+"_uatList",allUat);
            map.put(group+"_proList",allPro);
            map.put(group+"_uatCount",allUatCount);
            map.put(group+"_proCount",allProCount);

        }
        LocalDateTime ee = LocalDateTime.now();
        Duration duration = Duration.between(ss, ee);
        logger.info("LocalDateTime方式代码运行时间:"+ duration.toMillis());
        return map;

    }


    /**
     * 模型转换
     *
     * @param <T>
     * @param objList
     * @return
     */
    private <T> List<ProcessModel> convertEntityToModel(List<T> objList) {
        if (objList == null || objList.size() == 0)
            return new ArrayList<ProcessModel>();
        List<ProcessModel> list = objList.stream().map(obj -> {
            ProcessModel processModel = null;
            HistoricProcessInstance processInstance = (HistoricProcessInstance) obj;
            ProcessApplyEntity processApply = processApplyService.findByProcessInstanceId(processInstance.getId());
            if (processApply == null) {
                throw new RuntimeException("流程模型转换错误，流程ID为" + processInstance.getId() + "的记录不存在！");
            }
            processModel = new ProcessModel(processApply.getTitle(),
                    processInstance.getId(), processInstance.getId(),
                    processInstance.getProcessDefinitionId(),
                    processInstance.getProcessDefinitionKey(),
                    processInstance.getProcessDefinitionName(),
                    processInstance.getStartTime(), processInstance.getEndTime(),
                    processInstance.getBusinessKey(), "", processApply,
                    processInstance.getEndTime() != null
            );
            return processModel;
        }).collect(Collectors.toList());
        return list;
    }


    /**
     * 域名下线展示
     * @param startTime
     * @param endTime
     */
    @Override
    public Map getDomainOfflineCount(String startTime, String endTime) {
        String type = "domainOfflineProcess";
        //获取这个时间段的所有组的域名下线流程
        List<Map<String,String>> vos = processApplyService.findByTime(startTime, endTime, type);
        //根据每个流程的detail里domainTagBelong字段判断归属于哪个组
        ArrayList<String> zf = new ArrayList<>();
        ArrayList<String> dc = new ArrayList<>();
        ArrayList<String> bib = new ArrayList<>();
        ArrayList<String> cw = new ArrayList<>();
        for (Map<String,String> vo : vos) {
            String endType = vo.get("endType");
            if (!"0".equals(endType) && !"1".equals(endType)){
                continue;
            }
            String detail = vo.get("detail");
            List listParent = JSONArray.parseArray(detail);
            List<Map<String,String>> list =(List<Map<String, String>>) listParent.get(0);

            String domainList = "";
            String domainTagBelong = "";
            for (Map<String, String> params : list) {
                String id = (String) params.get("id");
                if ("domain".equals(id)){
                    domainList = params.get("value");
                }
                if ("domainTagBelong".equals(id)){
                    domainTagBelong = params.get("value");
                }
            }
            if ("ZF".equals(domainTagBelong)){
                String[] s = domainList.split("[\\s,]+");
                List<String> list1 = Arrays.asList(s);
                zf.addAll(list1);
            }
            if ("DC".equals(domainTagBelong)){
                String[] s = domainList.split("[\\s,]+");
                List<String> list1 = Arrays.asList(s);
                dc.addAll(list1);
            }
            if ("BIB".equals(domainTagBelong)){
                String[] s = domainList.split("[\\s,]+");
                List<String> list1 = Arrays.asList(s);
                bib.addAll(list1);
            }
            if ("CW".equals(domainTagBelong)){
                String[] s = domainList.split("[\\s,]+");
                List<String> list1 = Arrays.asList(s);
                cw.addAll(list1);
            }
        }

        HashMap<String, Object> map = new HashMap<>();
        map.put("ZF",zf.size());
        map.put("DC",dc.size());
        map.put("BIB",bib.size());
        map.put("CW",cw.size());
        return map;
    }


    /**
     * 域名上线展示
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public Map getDomainOnlineCount(String startTime, String endTime) {
        String type = "domainOnlineProcess";
        List<Map<String, String>> vos = processApplyService.findByTime(startTime, endTime, type);
//        logger.info("查询的参数：" + vos);
        ArrayList<String> zf = new ArrayList<>();
        ArrayList<String> dc = new ArrayList<>();
        ArrayList<String> bib = new ArrayList<>();
        ArrayList<String> cw = new ArrayList<>();
        for (Map<String,String> vo : vos) {
            String project = "";
            String group = "";
            String domainList = "";
            String endType = vo.get("endType");
            if (!"0".equals(endType) && !"1".equals(endType)) {
                continue;
            }
            String detail = vo.get("detail");
            List listParent = JSONArray.parseArray(detail);
            List<Map<String,Object>> list =(List<Map<String, Object>>) listParent.get(0);
            for (Map<String, Object> map : list) {
                if ("domainList".equals((String) map.get("id"))){
                    List<List> children =(List<List>) map.get("children");
//                    logger.info("children的值："+ children.size());
                    if (children != null && children.size()>0){
                        List<Map<String, Object>> o = (List<Map<String, Object>>) children.get(0);
                        for (Map<String, Object> params : o) {
                            String id = (String) params.get("id");
                            String label = (String) params.get("label");
                            if ("domainTagBelong".equals(id)){
                                project = label;
                            }
                            if ("domainUse".equals(id)){
                                group = label;
                            }
                            if ("domainKey".equals(id)){
                                String value = (String) params.get("value");
                                domainList = value;
                            }
                        }
                    }
                }
                if ("ZF".equals(project)) {
                    if ("ZF".equals(group)) {
                        List<String> zfList = Arrays.asList(domainList.split("[\\s,]+"));
                        zf.addAll(zfList);
                    }
                    if ("ZF-DC".equals(group)) {
                        List<String> dcList = Arrays.asList(domainList.split("[\\s,]+"));
                        dc.addAll(dcList);
                    }
                    if ("ZF-BIB".equals(group)) {
                        List<String> bibList = Arrays.asList(domainList.split("[\\s,]+"));
                        bib.addAll(bibList);
                    }
                    if ("ZF-CW".equals(group)) {
                        List<String> cwList = Arrays.asList(domainList.split("[\\s,]+"));
                        cw.addAll(cwList);
                    }
                }
            }
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("ZF",zf.size());
        map.put("DC",dc.size());
        map.put("BIB",bib.size());
        map.put("CW",cw.size());
        return map;
    }

    /**
     * 服务器上线流程
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public Map getServerOnlineCount(String startTime, String endTime) {
        String type = "zfServerOnlineProcess";
        List<Map<String, String>> vos = processApplyService.findByTime(startTime, endTime, type);
        //总map
        HashMap resultMap = new HashMap();

        //对应每个组4种不同情况
        List zftest = new ArrayList();
        List zfyf = new ArrayList();
        List zfpro = new ArrayList();
        List zfpub = new ArrayList();
        List dctest = new ArrayList();
        List dcyf = new ArrayList();
        List dcpro = new ArrayList();
        List dcpub = new ArrayList();
        List bibtest = new ArrayList();
        List bibyf = new ArrayList();
        List bibpro = new ArrayList();
        List bibpub = new ArrayList();
        List cwtest = new ArrayList();
        List cwyf = new ArrayList();
        List cwpro = new ArrayList();
        List cwpub = new ArrayList();
        for (Map<String,String> vo : vos) {
            String project = "";
            String group = "";
            String evn = "";
            String serviceList = "";
            String endType = vo.get("endType");
            if (!"0".equals(endType) && !"1".equals(endType)) {
                continue;
            }
            String detail = vo.get("detail");
            List listParent = JSONArray.parseArray(detail);
            List<Map<String,Object>> list =(List<Map<String, Object>>) listParent.get(0);
            for (Map<String, Object> serviceMap : list) {
                String id = (String) serviceMap.get("id");
                if ("project".equals(id)){
                    project = (String) serviceMap.get("value");
                }
                if ("ambience".equals(id)){
                    evn = (String) serviceMap.get("value");
                }
                //TODO 前端需要修改字段 ZF子分组 serviceTagBelong
                if ("domainTagBelong".equals(id)){
                    group = (String) serviceMap.get("value");
                }
                //机器配置
                if ("content".equals(id)){
                    List<List<Map>> c = (List<List<Map>>) serviceMap.get("children");
                    for (List<Map> maps : c) {
                        for (Map map : maps) {
                            String host =(String) map.get("id");
                            if ("host".equals(host)){
                                String serviceHost =(String) map.get("value");
                                serviceList = serviceList + serviceHost + ",";
                                break;
                            }
                        }
                    }
                }
            }
            if ("ZF".equals(project)){
                /** 服务器上下线 第一步 根据项目组获取对应的结果集 **/
                if ("ZF".equals(group)){
                    getEvn(zftest, zfyf, zfpro, zfpub, evn, serviceList);
                }
                if ("DC".equals(group)){
                    getEvn(dctest, dcyf, dcpro, dcpub, evn, serviceList);
                }
                if ("BIB".equals(group) || "chainup".equals(group)){
                    getEvn(bibtest, bibyf, bibpro, bibpub, evn, serviceList);
                }
                if ("CW".equals(group)){
                    getEvn(cwtest, cwyf, cwpro, cwpub, evn, serviceList);
                }
            }
        }
        return getResult(resultMap, zftest, zfyf, zfpro, zfpub, dctest, dcyf, dcpro, dcpub, bibtest, bibyf, bibpro, bibpub, cwtest, cwyf, cwpro, cwpub);
    }


    /** 服务器上下线 第二步 根据环境获取对应的结果集 **/
    private void getEvn(List test, List yf, List pro, List pub, String evn, String serviceList) {
        if ("测试".equals(evn) || "测试环境".equals(evn)){
            getCollect(test, serviceList);
        }
        if ("预发".equals(evn) || "预发环境".equals(evn)){
            //去除最后一个逗号
            getCollect(yf, serviceList);
        }
        if ("生产".equals(evn) || "生产环境".equals(evn)){
            //去除最后一个逗号
            getCollect(pro, serviceList);
        }
        if ("公共".equals(evn) || "开发环境".equals(evn)){
            //去除最后一个逗号
            getCollect(pub, serviceList);
        }
    }




    /** 服务器上下线 第三步 获取结果集 **/
    private void getCollect(List list, String serviceList) {
        //去除最后一个逗号
        if (serviceList.endsWith(",")) {
            serviceList = serviceList.substring(0, serviceList.length() - 1);
            List result = Arrays.asList(serviceList.split(","));
            list.addAll(result);
        }
    }

    /** 服务器上下线最后一步  收集返回结果 **/
    private Map getResult(HashMap resultMap, List zftest, List zfyf, List zfpro, List zfpub, List dctest, List dcyf, List dcpro, List dcpub, List bibtest, List bibyf, List bibpro, List bibpub, List cwtest, List cwyf, List cwpro, List cwpub) {
        resultMap.put("ZF-测试",zftest.size());
        resultMap.put("ZF-预发",zfyf.size());
        resultMap.put("ZF-生产",zfpro.size());
        resultMap.put("ZF-公共",zfpub.size());
        resultMap.put("BIB-测试",bibtest.size());
        resultMap.put("BIB-预发",bibyf.size());
        resultMap.put("BIB-生产",bibpro.size());
        resultMap.put("BIB-公共",bibpub.size());
        resultMap.put("DC-测试",dctest.size());
        resultMap.put("DC-预发",dcyf.size());
        resultMap.put("DC-生产",dcpro.size());
        resultMap.put("DC-公共",dcpub.size());
        resultMap.put("CW-测试",cwtest.size());
        resultMap.put("CW-预发",cwyf.size());
        resultMap.put("CW-生产",cwpro.size());
        resultMap.put("CW-公共",cwpub.size());
        return resultMap;
    }


    /**
     * 服务器下线展示
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public Map getServerOfflineCount(String startTime, String endTime) {
        String type = "zfserviceOfflineProcess";
        List<Map<String, String>> vos = processApplyService.findByTime(startTime, endTime, type);
        //总map
        HashMap resultMap = new HashMap();

        //对应每个组4种不同情况
        List zftest = new ArrayList();
        List zfyf = new ArrayList();
        List zfpro = new ArrayList();
        List zfpub = new ArrayList();
        List dctest = new ArrayList();
        List dcyf = new ArrayList();
        List dcpro = new ArrayList();
        List dcpub = new ArrayList();
        List bibtest = new ArrayList();
        List bibyf = new ArrayList();
        List bibpro = new ArrayList();
        List bibpub = new ArrayList();
        List cwtest = new ArrayList();
        List cwyf = new ArrayList();
        List cwpro = new ArrayList();
        List cwpub = new ArrayList();
        for (Map<String,String> vo : vos) {
            String project = "";
            String group = "";
            String evn = "";
            String serviceList = "";
            String endType = vo.get("endType");
            if (!"0".equals(endType) && !"1".equals(endType)){
                continue;
            }
            String detail = vo.get("detail");
            List listParent = JSONArray.parseArray(detail);
            List<Map<String,Object>> list =(List<Map<String, Object>>) listParent.get(0);
            for (Map<String, Object> serviceMap : list) {
                String id = (String) serviceMap.get("id");
                if ("project".equals(id)){
                    project = (String) serviceMap.get("value");
                }
                if ("ambience".equals(id)){
                    evn = (String) serviceMap.get("value");
                }
                //TODO 前端需要修改字段 ZF子分组 serviceTagBelong
                if ("domainTagBelong".equals(id)){
                    group = (String) serviceMap.get("value");
                }
                if ("details".equals(id)){
                    List<List<Map>> c = (List<List<Map>>) serviceMap.get("children");
                    for (List<Map> maps : c) {
                        for (Map map : maps) {
                            String host =(String) map.get("id");
                            if ("domainName".equals(host)){
                                String serviceHost =(String) map.get("value");
                                serviceList = serviceList + serviceHost + ",";
                                break;
                            }
                        }
                    }
                }
            }
            /** 获取ZF组 **/
            if ("ZF".equals(project)){
                if ("ZF".equals(group)){
                    getEvn(zftest, zfyf, zfpro, zfpub, evn, serviceList);
                }
                if ("DC".equals(group)){
                    getEvn(dctest, dcyf, dcpro, dcpub, evn, serviceList);
                }
                if ("BIB".equals(group) || "chainup".equals(group)){
                    getEvn(bibtest, bibyf, bibpro, bibpub, evn, serviceList);
                }
                if ("CW".equals(group)){
                    getEvn(cwtest, cwyf, cwpro, cwpub, evn, serviceList);
                }
            }
        }
        return getResult(resultMap, zftest, zfyf, zfpro, zfpub, dctest, dcyf, dcpro, dcpub, bibtest, bibyf, bibpro, bibpub, cwtest, cwyf, cwpro, cwpub);
    }


}
