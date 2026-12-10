package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sensitive_words")
@ApiModel("敏感词表")
public class SensitiveWordsEntity extends BaseEntity {
	private int pkId; //新增主键列
	private String sensitiveWord; //敏感词（加密）
	private String replaceWord; //替换词（加密）
	private String createUser; //操作人
	private String createTime; //添加时间
	private String updateUser; //修改人
	private String updateTime; //修改时间
	private String remark; // 备注

	public int getPkId() {
		return pkId;
	}
	public void setId(int id) {
		this.pkId = pkId;
	}

	public String getId(){return id;}
	public void setId(String id){this.id = id;}

	public String getSensitiveWord(){return sensitiveWord;}
	public void setSensitiveWord(String sensitiveWord){this.sensitiveWord = sensitiveWord;}

	public String getReplaceWord(){return replaceWord;}
	public void setReplaceWord(String replaceWord){this.replaceWord = replaceWord;}

	public String getCreateUser(){return createUser;}
	public void setCreateUser(String createUser){this.createUser = createUser;}

	public String getCreateTime(){return createTime;}
	public void setCreateTime(String createTime){this.createTime = createTime;}

	public String getUpdateUser(){return updateUser;}
	public void setUpdateUser(String updateUser){this.updateUser = updateUser;}

	public String getUpdateTime(){return updateTime;}
	public void setUpdateTime(String updateTime){this.updateTime = updateTime;};

	public String getRemark(){return remark;}
	public void setRemark(String remark){this.remark = remark;}
	
}
