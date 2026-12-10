package com.yabo.process.entity;

import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;

import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author dennis
 */
@Entity
@Table(name = "model_category")
@ApiModel("模型分类")
public class ModelCategoryEntity extends BaseEntity implements Comparable<ModelCategoryEntity> {
    private String categoryName;
    private String categoryKey;
    private String description;
    private int rangId;

    public int getRangId() {
		return rangId;
	}

	public void setRangId(int rangId) {
		this.rangId = rangId;
	}

	@Override
    public int compareTo(ModelCategoryEntity modelCategoryEntity) {
        return this.getCategoryKey().compareTo(modelCategoryEntity.getCategoryKey());
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryKey() {
        return categoryKey;
    }

    public void setCategoryKey(String categoryKey) {
        this.categoryKey = categoryKey;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
