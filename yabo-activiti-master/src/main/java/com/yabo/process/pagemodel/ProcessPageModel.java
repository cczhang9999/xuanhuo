package com.yabo.process.pagemodel;

public class ProcessPageModel implements Comparable<ProcessPageModel> {
    String id;
    String DeploymentId;
    String name;
    String description;
    String category;
    String serialNumber;
    String ResourceName;
    String key;
    String diagramresourcename;
    int version;

    @Override
    public int compareTo(ProcessPageModel processPageModel) {
        return this.getSerialNumber().compareTo(processPageModel.getSerialNumber());
    }

    public ProcessPageModel(String id, String deploymentId, String name, String description,
                            String category, String serialNumber, String resourceName, String key, String diagramresourcename, int version) {
        super();
        this.id = id;
        DeploymentId = deploymentId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.serialNumber = serialNumber;
        ResourceName = resourceName;
        this.key = key;
        this.diagramresourcename = diagramresourcename;
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDeploymentId() {
        return DeploymentId;
    }

    public void setDeploymentId(String deploymentId) {
        DeploymentId = deploymentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getResourceName() {
        return ResourceName;
    }

    public void setResourceName(String resourceName) {
        ResourceName = resourceName;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getDiagramresourcename() {
        return diagramresourcename;
    }

    public void setDiagramresourcename(String diagramresourcename) {
        this.diagramresourcename = diagramresourcename;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

}
