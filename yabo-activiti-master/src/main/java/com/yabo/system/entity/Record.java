package com.yabo.system.entity;

public class Record {
    private String groupType;
    private String enviroment;


    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    private int count;
    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }

    public String getEnviroment() {
        return enviroment;
    }

    public void setEnviroment(String enviroment) {
        this.enviroment = enviroment;
    }

    public Record(String groupType, String enviroment) {
        this.groupType = groupType;
        this.enviroment = enviroment;
    }

    public Record() {

    }
}
