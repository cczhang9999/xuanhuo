package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "gitlab_project_config")
@ApiModel("项目，应用和gitlab信息配置表")
public class GitlabConfigEntity extends BaseEntity {
	private int pkId; //新增主键列
	private String id; //id
	private String projectId; //项目id
	private String projectName; //项目名称
	private String env; //环境
	private String app; //应用
	private String gitlabAccount; //gitlab账号
	private String gitlabPassword; //gitlab密码
	private String gitlabPath; // gitlab目录
	private String validPath; // 验证路径
	private String remark; // 备注
	private String updateUser; // 更新人
	private String updateTime; // 更新时间
	private String createUser; // 创建人
	private String createTime; // 创建时间
	private String jobId;
	private String branch;
	private String namespace;
	private String gitlabProject;
	private String gitlabUrl;
	private String gitlabProjectId;

	public String getGitlabProjectId() {
		return gitlabProjectId;
	}

	public void setGitlabProjectId(String gitlabProjectId){
		this.gitlabProjectId = gitlabProjectId;
	}

	public String getBranch(){return branch;}
	public void setBranch(String branch){
		this.branch = branch;
	}

	public String getNamespace(){return namespace;}
	public void setNamespace(String namespace){
		this.namespace = namespace;
	}

	public String getGitlabProject(){return gitlabProject;}
	public void setGitlabProject(String gitlabProject){
		this.gitlabProject = gitlabProject;
	}

	public String getGitlabUrl(){return gitlabUrl;}
	public void setGitlabUrl(String gitlabUrl){
		this.gitlabUrl = gitlabUrl;
	}

	public int getPkId() {
		return pkId;
	}
	public void setPkId(int id) {
		this.pkId = pkId;
	}

	public String getId(){return id;}
	public void setId(String id){this.id = id;}

	public String getProjectId(){
		return projectId;
	}
	public void setProjectId(String projectId){
		this.projectId = projectId;
	}
	public String getProjectName(){
		return projectName;
	}
	public void setProjectName(String projectName){
		this.projectName = projectName;
	}
	public String getEnv(){
		return env;
	}
	public void setEnv(String env){
		this.env = env;
	}
	public  String getApp(){
		return app;
	}

	public void setApp(String app){
		this.app = app;
	}

	public String getGitlabAccount(){
		return gitlabAccount;
	}
	public void setGitlabAccount(String gitlabAccount){
		this.gitlabAccount = gitlabAccount;
	}
	public String getGitlabPassword(){
		return gitlabPassword;
	}
	public void setGitlabPassword(String gitlabPassword){
		this.gitlabPassword = gitlabPassword;
	}
	public String getGitlabPath(){
		return gitlabPath;
	}
	public void setGitlabPath(String gitlabPath){
		this.gitlabPath = gitlabPath;
	}


	public String getCreateUser(){return createUser;}
	public void setCreateUser(String createUser){this.createUser = createUser;}

	public String getCreateTime(){return createTime;}
	public void setCreateTime(String createTime){this.createTime = createTime;}

	public String getUpdateUser(){return updateUser;}
	public void setUpdateUser(String updateUser){this.updateUser = updateUser;}

	public String getUpdateTime(){return updateTime;}
	public void setUpdateTime(String updateTime){this.updateTime = updateTime;};

	public String getValidPath() {
		return validPath;
	}

	public void setValidPath(String validPath) {
		this.validPath = validPath;
	}

	public String getRemark(){return remark;}
	public void setRemark(String remark){this.remark = remark;}

	public String getJobId(){ return jobId;}
	public void setJobId(String jobId){this.jobId = jobId;}
	
}
