package com.yabo.process.entity;

import com.yabo.base.entity.BaseEntity;

import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author dennis
 */
@Entity
@Table(name = "model_category_relation")
public class ModelCategoryRelationEntity extends BaseEntity {
    private String modelId;
    private String modelName;
    private String modelCategoryId;
    private String modelCategoryName;
    private int modelSerialNumber;
    private int display;//是否显示(1:显示 0:不显示)
    private int orderStatisticalSwitch; //工单统计开关
    private int timedEndSwitch; //定时结束开关

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getModelCategoryId() {
        return modelCategoryId;
    }

    public void setModelCategoryId(String modelCategoryId) {
        this.modelCategoryId = modelCategoryId;
    }

    public String getModelCategoryName() {
        return modelCategoryName;
    }

    public void setModelCategoryName(String modelCategoryName) {
        this.modelCategoryName = modelCategoryName;
    }

    public int getModelSerialNumber() {
        return modelSerialNumber;
    }

    public void setModelSerialNumber(int modelSerialNumber) {
        this.modelSerialNumber = modelSerialNumber;
    }

	public int getDisplay() {
		return display;
	}

	public void setDisplay(int display) {
		this.display = display;
	}

    public int getOrderStatisticalSwitch() {
        return orderStatisticalSwitch;
    }

    public void setOrderStatisticalSwitch(int orderStatisticalSwitch) {
        this.orderStatisticalSwitch = orderStatisticalSwitch;
    }

    public int getTimedEndSwitch() {
        return timedEndSwitch;
    }

    public void setTimedEndSwitch(int timedEndSwitch) {
        this.timedEndSwitch = timedEndSwitch;
    }
    
}
