package com.yabo.configuration;

import com.yabo.interceptor.ValidateLoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootConfiguration
public class WebMvcConfig implements WebMvcConfigurer {
    @Autowired
    private ValidateLoginInterceptor validateLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(validateLoginInterceptor)
                .addPathPatterns("/index", "/user/**", "/role/**","/draft/**", "/permission/**", "/group/**","/rollback/**",
                        "/model/**", "/process/**", "/task/**", "/server/**", "/actLog/**","/customAssignee/**",
                        "/communication/**","/form/**","/portMapping/**","/button/**","/configuration/**","/operateType/**",
                        "/counterSign/**","/operationLog/**","/actCopyTask/**","/statisticsReport/**","/approval/msg/**","/subSysOperate/**",
                        "/messageTemplate/**","/sensitiveWords/**")
                .excludePathPatterns("/model/*/json", "/file/**", "/model/*/save", "/editor/stencilset", "/user/list", "/group/list","/process/list","/task/robot/approval","/task/publish/taskInfo");
    }
}
