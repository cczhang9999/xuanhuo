package com.yabo.system.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "encrypt_records")
@ApiModel("加密记录")
public class EncryptRecordsEntity extends BaseEntity {
	private String id; //id
	private String dataTable;//表名
	private String dataId;//被加密数据的id
	private String createTime; //创建时间


	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}


	public String getDataTable() {
		return dataTable;
	}

	public void setDataTable(String dataTable) {
		this.dataTable = dataTable;
	}

	public String getDataId() {
		return dataId;
	}

	public void setDataId(String dataId) {
		this.dataId = dataId;
	}


	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

}
