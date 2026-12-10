package com.yabo.configuration;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Data
@Component
public class GitlabConfiguration {
//    @Value("${gitlab.host}")
    private String host;

//    @Value("${gitlab.accessToken}")
    private String accessToken;

//    @Value("${gitlab.namespace}")
    private String namespace;

//    @Value("${gitlab.projectName}")
    private String projectName;

//    @Value("${gitlab.branch}")
    private String branch;

    public String getHost() {
        return host;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getNamespace() {
        return namespace;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getBranch() {
        return branch;
    }
}
