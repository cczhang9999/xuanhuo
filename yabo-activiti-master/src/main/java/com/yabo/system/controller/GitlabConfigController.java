package com.yabo.system.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yabo.base.controller.BaseController;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.process.entity.AppReleaseEntity;
import com.yabo.process.listener.onlineCmdb.buy.SyncCMDBListener;
import com.yabo.system.entity.GitlabConfigEntity;
import com.yabo.system.entity.SensitiveWordsEntity;
import com.yabo.system.entity.UserEntity;
import com.yabo.system.service.GitlabConfigService;
import com.yabo.util.*;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.apache.commons.lang3.StringUtils;

import org.gitlab4j.api.GitLabApi;
import org.gitlab4j.api.models.Project;
import org.gitlab4j.api.models.TreeItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Api(value = "gitlab API", tags = "配置项目的gitlab相关信息")
@RestController
@RequestMapping("/gitlabConfig")
public class GitlabConfigController extends BaseController {
    @Autowired
    private GitlabConfigService gitlabConfigService;

    private Logger logger = LoggerFactory.getLogger(SyncCMDBListener.class);

    private final String encryptKey = "8E24712FCDFCB265";
    @Autowired
    private RepositoryService repositoryService;


    @ApiOperation(value = "流程id接口")
    @RequestMapping(value = "/getProcessId", method = RequestMethod.GET)
    public Result getProcessId(String id) {
        String SQL = "SELECT * FROM ACT_RE_PROCDEF WHERE KEY_ = '"+ id +"' ORDER BY VERSION_ DESC  LIMIT 1";
        ProcessDefinition processDefinition = repositoryService.createNativeProcessDefinitionQuery().sql(SQL).singleResult();
        return ResultUtil.success(processDefinition.getId(),ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "gitlab列表接口")
    @RequestMapping(value = "/getJenkinsProject", method = RequestMethod.GET)
    public Result getJenkinsProject(String id) throws Exception {
        String result = CMDBUtil
                .getApiValue("publish-new-java", "/publish/jenkinsJob/" + id);
        logger.info("----resultMsg:{}",result);
//        result = "{\n" +
//                "    \"code\": 0,\n" +
//                "    \"mesg\": \"处理成功\",\n" +
//                "    \"timestamp\": \"2023-07-03T08:34:04.557Z\",\n" +
//                "    \"data\": {\n" +
//                "        \"id\": 46320,\n" +
//                "        \"createdAt\": \"2022-07-06 19:28:53\",\n" +
//                "        \"updatedAt\": \"2023-07-03 01:21:24\",\n" +
//                "        \"name\": \"pro/pro-txzf-nginx\",\n" +
//                "        \"jobUrl\": \"http://new-jenkinstxpay.itcom888.com/job/pro/job/pro-txzf-nginx/\",\n" +
//                "        \"parameters\": \"[{\\\"name\\\":\\\"project\\\",\\\"description\\\":\\\"项目与ansible host中对应的服务器\\\\njptx_nginx                          日本天下\\\\njiantx_nginx                       台湾柬天下\\\\nskgtx_nginx                       台湾SKG天下\\\\njpqm_nginx                       日本全民\\\\ntwqm_nginx                      台湾全民\\\\njpfastpay_nginx                 日本极速支付\\\\ntwfastpay_nginx                台湾极速支付\\\\njprisk_nginx                       风控系统\\\\njporderthree_nginx           工单系统\\\\ntwwallet_nginx                  台湾钱包系统\\\\ngcp_forum_nginx                 日本论坛\\\\njp_gcp_aws_proxy             日本备用云代理\\\\ntw_gcp_aws_proxy            台湾备用云代理\\\\nxiaoyaoji_nginx                  小幺鸡\\\\nuat_twqm_nginx                全民预发\\\\nuat_twfastpay_nginx          极速预发\\\\nuat_jprisk_nginx                日本风控预发\\\\nuat_twtx_nginx                  台湾天下预发\\\\nuat_orderthree_nginx       日本工单三期预发\\\\nuat_twwallet_nginx           台湾钱包预发\\\",\\\"_class\\\":\\\"hudson.model.ChoiceParameterDefinition\\\",\\\"type\\\":\\\"ChoiceParameterDefinition\\\",\\\"choices\\\":[\\\"jptx_nginx\\\",\\\"jiantx_nginx\\\",\\\"skgtx_nginx\\\",\\\"jpqm_nginx\\\",\\\"twqm_nginx\\\",\\\"jpfastpay_nginx\\\",\\\"twfastpay_nginx\\\",\\\"jprisk_nginx\\\",\\\"jporderthree_nginx\\\",\\\"twwallet_nginx\\\",\\\"gcp_forum_nginx\\\",\\\"jp_gcp_aws_proxy\\\",\\\"tw_gcp_aws_proxy\\\",\\\"xiaoyaoji_nginx\\\",\\\"uat_twqm_nginx\\\",\\\"uat_twfastpay_nginx \\\",\\\"uat_jprisk_nginx\\\",\\\"uat_twtx_nginx \\\",\\\"uat_orderthree_nginx\\\",\\\"uat_twwallet_nginx\\\"],\\\"defaultParameterValue\\\":{\\\"name\\\":\\\"project\\\",\\\"_class\\\":\\\"hudson.model.StringParameterValue\\\",\\\"value\\\":\\\"jptx_nginx\\\"}},{\\\"name\\\":\\\"inventory\\\",\\\"_class\\\":\\\"hudson.model.ChoiceParameterDefinition\\\",\\\"type\\\":\\\"ChoiceParameterDefinition\\\",\\\"choices\\\":[\\\"/data/ansible/inventory/nginx-proxy\\\"],\\\"defaultParameterValue\\\":{\\\"name\\\":\\\"inventory\\\",\\\"_class\\\":\\\"hudson.model.StringParameterValue\\\",\\\"value\\\":\\\"/data/ansible/inventory/nginx-proxy\\\"}}]\",\n" +
//                "        \"remark\": \"\",\n" +
//                "        \"accountId\": 34,\n" +
//                "        \"buildable\": true,\n" +
//                "        \"syncStatus\": \"同步完成\",\n" +
//                "        \"pubHistory\": null\n" +
//                "    }\n" +
//                "}";

        JSONObject jsonObject = JSON.parseObject(result);
        JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));
        return ResultUtil.success(jsonObject2,ResponseCodeEnum.SUCCESS);
    }


    @ApiOperation(value = "gitlab列表接口")
    @RequestMapping(value = "/getGitlabFile", method = RequestMethod.GET)
    public Result getGitlabFile(String id,String directory) throws Exception {
        GitlabConfigEntity configEntity = gitlabConfigService.findById(id);
        logger.info("-------configEntity:{}",configEntity);
        if(null == configEntity){
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        String path = configEntity.getGitlabPath();
        String account = configEntity.getGitlabAccount();
        String pwd = configEntity.getGitlabPassword();

        String url = configEntity.getGitlabUrl();
        logger.info("-------path:{}",path);
        List<TreeItem> treeList = new ArrayList<>();

        //密码解密
        String decryptPwd = AesUtils.decrypt(pwd,encryptKey);
        GitLabApi gitLabApi =  GitLabApi.oauth2Login(url, account,decryptPwd);

        String namespace = configEntity.getNamespace();
        String projectName = configEntity.getGitlabProject();

        String branch = configEntity.getBranch();
        logger.info("-------namespace:{}",namespace);
        logger.info("-------branch:{}",branch);
        logger.info("-------projectName:{}",projectName);
        List<TreeItem> filterTreeList = new ArrayList<>();
        try {
//            final Project project = gitLabApi.getProjectApi().getProject(namespace, projectName);
//            logger.info("-------project:{}",project.getId());
//            long projectId = project.getId();
            Long projectId = Long.parseLong(configEntity.getGitlabProjectId());
            treeList = gitLabApi.getRepositoryApi().getTree(projectId, directory, branch);

            for(TreeItem tree:treeList){
                logger.info("------tree:{}",tree);
                if((tree.getName().lastIndexOf(".conf") == -1 && tree.getName().lastIndexOf(".list") == -1 )&& !StringUtils.equals("tree",tree.getType().toString())){
                    continue;
                }
                filterTreeList.add(tree);
            }


        }catch (Exception e) {

            e.printStackTrace();
        }

//        JSONArray resultArray = JSON.parseArray(treeList);
        return ResultUtil.success(filterTreeList,ResponseCodeEnum.SUCCESS);

    }

    @ApiOperation(value = "gitlab列表接口")
    @RequestMapping(value = "/projectList", method = RequestMethod.GET)
    public Result getProjectList(@PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) throws Exception {
        String result = CMDBUtil
                .getApiValue("publish-new-java", "/publish/project?current=1&size=100");
        logger.info("----resultMsg:{}",result);
        JSONObject jsonObject = JSON.parseObject(result);
        JSONObject jsonObject2 = JSON.parseObject(jsonObject.getString("data"));
        logger.info("---------------------jsonObject2:{}",jsonObject2);
        logger.info("---------------------jsonObject.getString(\"records\"):{}",jsonObject2.getString("records"));
        JSONArray resultArray = JSON.parseArray(jsonObject2.getString("records"));

        for(int i = 0 ; i<resultArray.size();i ++){
            Map<String,Object> paramForm = JSON.parseObject(resultArray.get(i).toString(),Map.class);
            logger.info("------------------paramForm:{}",paramForm);
        }
        return ResultUtil.success(resultArray, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "gitlab列表接口")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result getPageList(GitlabConfigEntity gitlabConfigEntity, @PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) throws Exception {
        Specification<GitlabConfigEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(StringUtils.isNoneBlank(gitlabConfigEntity.getApp())){
                predicates.add(criteriaBuilder.like(root.get("app").as(String.class), "%"+gitlabConfigEntity.getApp()+"%"));
            }
            if(StringUtils.isNoneBlank(gitlabConfigEntity.getEnv())){
                predicates.add( criteriaBuilder.equal(root.get("env").as(String.class), gitlabConfigEntity.getEnv()) );
            }
            if(StringUtils.isNoneBlank(gitlabConfigEntity.getProjectName())){
                predicates.add( criteriaBuilder.equal(root.get("projectName").as(String.class), gitlabConfigEntity.getProjectName()) );
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };


        Page<GitlabConfigEntity> page = gitlabConfigService.findAll(spec, pageable);
        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "添加gitlab配置接口")
    @RequestMapping(value = "/addConfig", method = RequestMethod.POST)
    public Result addConfig(@RequestBody  GitlabConfigEntity gitlabConfigEntity) throws Exception {
        //检查参数
        if(!checkParams(gitlabConfigEntity,"add")){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }

        //解析gitlabPath
        String gitlabPath = gitlabConfigEntity.getGitlabPath();
        String[] pathArr =  gitlabPath.split("/");
        if(pathArr.length != 5){
            return ResultUtil.error(ResponseCodeEnum.INVALID_GITLAB_PATH);
        }
        String gitlabProject = pathArr[4].substring(0,pathArr[4].length() - 4);
        logger.info("----gitlabProject:{}",gitlabProject);
        gitlabConfigEntity.setNamespace(pathArr[3]);
        gitlabConfigEntity.setGitlabProject(gitlabProject);
        gitlabConfigEntity.setGitlabUrl(pathArr[0] + "//" + pathArr[2]);
        logger.info("------pathArr：{}",pathArr);
        for(String path:pathArr){
            logger.info("------path：{}",path);
        }

        logger.info("----pathArr.length:{}",pathArr.length);

        //查询数据库是否存在配置
      /*  GitlabConfigEntity config = gitlabConfigService.findByProjectName(gitlabConfigEntity.getProjectName());
        if (config != null) {
            return ResultUtil.error(ResponseCodeEnum.PROJECT_EXISTS);
        }*/
        // 修改判断逻辑：根据项目、环境、分支三个参数去校验
        GitlabConfigEntity config = gitlabConfigService.findByProjectNameAndEnvAndBranch(gitlabConfigEntity.getProjectName(),gitlabConfigEntity.getEnv(),gitlabConfigEntity.getBranch());
        if (config != null) {
            return ResultUtil.error(ResponseCodeEnum.PROJECT_EXISTS);
        }


        //检查app是否存在
        if(StringUtils.isEmpty(checkApp(gitlabConfigEntity.getEnv(),gitlabConfigEntity.getProjectId(),gitlabConfigEntity.getApp()))){
            return ResultUtil.error(ResponseCodeEnum.INVALID_APP);
        }

        //检查app是否存在
        String jobId = checkApp(gitlabConfigEntity.getEnv(),gitlabConfigEntity.getProjectId(),gitlabConfigEntity.getApp());
        if(StringUtils.isEmpty(jobId)){
            return ResultUtil.error(ResponseCodeEnum.INVALID_APP);
        } else {
            gitlabConfigEntity.setJobId(jobId);
        }



        //加密密码
        String pwd = AesUtils.encrypt(gitlabConfigEntity.getGitlabPassword(), encryptKey);
        Optional<UserEntity> user = getUser();
        gitlabConfigEntity.setCreateTime(DateFormateUtil.getTime());
        gitlabConfigEntity.setCreateUser(user.get().getName());
        gitlabConfigEntity.setGitlabPassword(pwd);
        gitlabConfigService.save(gitlabConfigEntity);

        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    private boolean checkParams(GitlabConfigEntity gitlabConfigEntity,String method){
        boolean check = true;
        if(StringUtils.isEmpty(gitlabConfigEntity.getProjectId()) || StringUtils.isEmpty(gitlabConfigEntity.getProjectName()) ||
                StringUtils.isEmpty(gitlabConfigEntity.getEnv()) || StringUtils.isEmpty(gitlabConfigEntity.getApp()) ||
                StringUtils.isEmpty(gitlabConfigEntity.getGitlabAccount())  || StringUtils.isEmpty(gitlabConfigEntity.getGitlabPath()) ||
                StringUtils.isEmpty(gitlabConfigEntity.getBranch()) ||  StringUtils.isEmpty(gitlabConfigEntity.getGitlabProjectId())){
            check = false;
        }
        if(StringUtils.equals("update",method) && check){
            if(StringUtils.isEmpty(gitlabConfigEntity.getId())){
                check = false;
            }
        }
        if(StringUtils.equals("add",method) && check){
            if(StringUtils.isEmpty(gitlabConfigEntity.getGitlabPassword())){
                check = false;
            }
        }
        return check;
    }

    private String checkApp(String env,String projectId,String app){
        String result = CMDBUtil
                .getApiValue("publish-new-java", "/publish/jenkinsJob/all?environment=" + env + "&projectId=" + projectId);
        logger.info("----resultMsg:{}",result);
//        result = "{\"code\":\"0\",\"mesg\":\"处理成功\",\"data\":[{\"jobName\":\"pro/pro-txzf-nginx\",\"jobId\":\"46320\"},{\"jobName\":\"pro/pro-jp-orderthree-TyPayV2CustomerH5IM\",\"jobId\":\"46321\"}]}";
//        logger.info("----resultMsg2:{}",result);
        JSONObject jsonObject = JSON.parseObject(result);
        JSONArray resultArray = JSON.parseArray(jsonObject.getString("data"));
        String jobId = "";
        for(int i = 0 ; i<resultArray.size();i ++){
            Map<String,Object> paramForm = JSON.parseObject(resultArray.get(i).toString(),Map.class);
            if(paramForm.get("jobName").toString().contains(app)){
                jobId = paramForm.get("jobId").toString();
            }
        }
        return jobId;
    }


    @ApiOperation(value = "配置修改接口")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(GitlabConfigEntity gitlabConfigEntity) throws Exception {

        //检查参数
        if(!checkParams(gitlabConfigEntity,"update")){
            return ResultUtil.error(ResponseCodeEnum.PARAMS_NOT_NULL);
        }


        GitlabConfigEntity configEntity = gitlabConfigService.findById(gitlabConfigEntity.getId());
        if(configEntity == null){
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }

        // 如果修改了gitlabPath，解析gitlabPath
        if(!StringUtils.equals(gitlabConfigEntity.getGitlabPath(),configEntity.getGitlabPath())){
            String gitlabPath = gitlabConfigEntity.getGitlabPath();
            String[] pathArr =  gitlabPath.split("/");
            if(pathArr.length != 5){
                return ResultUtil.error(ResponseCodeEnum.INVALID_GITLAB_PATH);
            }
            String gitlabProject = pathArr[4].substring(0,pathArr[4].length() - 4);
            logger.info("----gitlabProject:{}",gitlabProject);
            configEntity.setNamespace(pathArr[3]);
            configEntity.setGitlabProject(gitlabProject);
            configEntity.setGitlabUrl(pathArr[0] + "//" + pathArr[2]);
            logger.info("------pathArr：{}",pathArr);
            for(String path:pathArr){
                logger.info("------path：{}",path);
            }

            logger.info("----pathArr.length:{}",pathArr.length);
        }


        // 如果修改了app，要验证app是否存在
//        if(!StringUtils.equals(gitlabConfigEntity.getApp(),configEntity.getApp())){
            //检查app是否存在
            String jobId = checkApp(gitlabConfigEntity.getEnv(),gitlabConfigEntity.getProjectId(),gitlabConfigEntity.getApp());
            if(StringUtils.isEmpty(jobId)){
                return ResultUtil.error(ResponseCodeEnum.INVALID_APP);
            }else{
                configEntity.setJobId(jobId);
            }

//        }
        if(!StringUtils.isEmpty(gitlabConfigEntity.getGitlabPassword())){
            //加密密码
            String pwd = AesUtils.encrypt(gitlabConfigEntity.getGitlabPassword(), encryptKey);
            configEntity.setGitlabPassword(pwd);
        }



        Optional<UserEntity> user = getUser();
        configEntity.setUpdateTime(DateFormateUtil.getTime());
        configEntity.setUpdateUser(user.get().getName());

        configEntity.setProjectId(gitlabConfigEntity.getProjectId());
        configEntity.setProjectName(gitlabConfigEntity.getProjectName());
        configEntity.setEnv(gitlabConfigEntity.getEnv());
        configEntity.setApp(gitlabConfigEntity.getApp());
        configEntity.setValidPath(gitlabConfigEntity.getValidPath());
        configEntity.setRemark(gitlabConfigEntity.getRemark());
        configEntity.setGitlabAccount(gitlabConfigEntity.getGitlabAccount());
        configEntity.setBranch(gitlabConfigEntity.getBranch());
        configEntity.setGitlabPath(gitlabConfigEntity.getGitlabPath());
        configEntity.setGitlabProjectId(gitlabConfigEntity.getGitlabProjectId());
        gitlabConfigService.update(configEntity);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }
    @ApiOperation(value = "配置删除接口")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id){

        GitlabConfigEntity gitlabConfigEntity = gitlabConfigService.findById(id);

        if(gitlabConfigEntity == null){
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        gitlabConfigService.delete(gitlabConfigEntity);

        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }


}
