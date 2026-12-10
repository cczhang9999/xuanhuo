package com.yabo.ipAddWhite.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yabo.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;


import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Data
@Entity
@Table(name = "ip_add_white_log")
@ApiModel("ip加白访问日志表")
public class IpAddWhiteLog extends BaseEntity {
    //用户id
    private String userId;
    //用户名称
    private String userName;
    //流程id
    private String processInstanceId;
    //操作类型
    private String type;
    //操作内容
    private String message;
    //访问时间
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reqTime;//访问时间
    //
    private String mes;
    private String exception;

    //发布id/加白id
    private int pushId;



    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getReqTime() {
        return reqTime;
    }

    public void setReqTime(Date reqTime) {
        this.reqTime = reqTime;
    }
}
