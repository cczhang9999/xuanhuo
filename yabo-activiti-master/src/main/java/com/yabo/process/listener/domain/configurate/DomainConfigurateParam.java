package com.yabo.process.listener.domain.configurate;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.List;

/**
 * @author leiz
 */
@Data
public class DomainConfigurateParam {
    @JSONField(name = "from_system")
    private Integer fromSystem;
    @JSONField(name = "from_user")
    private String fromUser;

    private List<String> projects;
    @JSONField(name = "domains")
    private List<String> domainList;
    @JSONField(name = "name_servers")
    private List<String> nameServers;
    @JSONField(name = "hoster_id")
    private Integer hosterId;
    @JSONField(name = "tag_id")
    private Integer tagId;
    @JSONField(name = "template_id")
    private Integer templateId;

}
