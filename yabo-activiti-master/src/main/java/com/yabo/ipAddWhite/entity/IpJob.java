package com.yabo.ipAddWhite.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.List;

@Data
@ApiModel("ip加白访问日志表")
public class IpJob {
    @JsonProperty("project_id")
    private int projectId;
    @JsonProperty("ips")
    private List ips;
    @JsonProperty("file_path")
    private String filePath;
    @JsonProperty("code_comment")
    private String codeComment;
    @JsonProperty("remark")
    private String remark;

}
