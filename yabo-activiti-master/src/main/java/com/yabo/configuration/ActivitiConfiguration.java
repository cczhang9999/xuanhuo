package com.yabo.configuration;

import cn.hutool.core.collection.CollectionUtil;
import com.yabo.process.formType.FloatFormType;
import com.yabo.process.formType.TextAreaFormType;
import com.yabo.process.listener.GlobalTaskListener;
import org.activiti.engine.delegate.event.ActivitiEventListener;
import org.activiti.engine.delegate.event.ActivitiEventType;
import org.activiti.engine.form.AbstractFormType;
import org.activiti.spring.SpringProcessEngineConfiguration;
import org.activiti.spring.boot.ProcessEngineConfigurationConfigurer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class ActivitiConfiguration implements ProcessEngineConfigurationConfigurer {

    @Autowired
    private TextAreaFormType textAreaFormType;

    @Autowired
    private FloatFormType floatFormType;

    @Autowired
    private UUIDGenerator uuidGenerator;

    @Autowired
    private GlobalTaskListener globalTaskListener;

    @Override
    public void configure(SpringProcessEngineConfiguration processEngineConfiguration) {
        processEngineConfiguration.setIdGenerator(uuidGenerator);
        processEngineConfiguration.setJobExecutorActivate(true);
        processEngineConfiguration.setEnableDatabaseEventLogging(false);
//		processEngineConfiguration.setDatabaseSchemaUpdate("true");
        processEngineConfiguration.setMailServerHost("itcom888.com");
        processEngineConfiguration.setMailServerPort(465);
        processEngineConfiguration.setMailServerUsername("workflow@itcom888.com");
        processEngineConfiguration.setMailServerPassword("qazwsxedc123456");
        processEngineConfiguration.setMailServerDefaultFrom("workflow@itcom888.com");
        processEngineConfiguration.setMailServerUseSSL(true);

        Map<String, List<ActivitiEventListener>> typedListeners = new HashMap<>();
        typedListeners.put(ActivitiEventType.TASK_CREATED.name(), CollectionUtil.newArrayList(globalTaskListener));
        typedListeners.put(ActivitiEventType.TASK_COMPLETED.name(), CollectionUtil.newArrayList(globalTaskListener));
//		typedListeners.put(ActivitiEventType.TASK_ASSIGNED.name(), Lists.newArrayList(globalTaskListener));
        typedListeners.put(ActivitiEventType.ACTIVITY_CANCELLED.name(), CollectionUtil.newArrayList(globalTaskListener));
//		typedListeners.put(ActivitiEventType.ACTIVITY_COMPLETED.name(), Lists.newArrayList(globalTaskListener));
        processEngineConfiguration.setTypedEventListeners(typedListeners);

        List<AbstractFormType> formTypes = new ArrayList<AbstractFormType>();
        formTypes.add(floatFormType);
        formTypes.add(textAreaFormType);
        processEngineConfiguration.setCustomFormTypes(formTypes);

//		processEngineConfiguration.getFormTypes().parseFormPropertyType(null);

    }
}
