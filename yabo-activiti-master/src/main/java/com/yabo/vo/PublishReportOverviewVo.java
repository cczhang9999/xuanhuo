package com.yabo.vo;

import com.yabo.process.entity.PublishHistoryEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

@ApiModel(value = "发布系统报表概览")
public class PublishReportOverviewVo {

    @ApiModelProperty(name="publishHistoryTotal", value = "数据概览")
    private PublishHistoryEntity publishHistoryTotal;

    @ApiModelProperty(name="publishHistoryList", value = "项目统计")
    private List<PublishHistoryEntity> publishHistoryList;

    public PublishHistoryEntity getPublishHistoryTotal() {
        return publishHistoryTotal;
    }

    public void setPublishHistoryTotal(PublishHistoryEntity publishHistoryTotal) {
        this.publishHistoryTotal = publishHistoryTotal;
    }

    public List<PublishHistoryEntity> getPublishHistoryList() {
        return publishHistoryList;
    }

    public void setPublishHistoryList(List<PublishHistoryEntity> publishHistoryList) {
        this.publishHistoryList = publishHistoryList;
    }
}
