package com.yabo.process.service;

import java.util.Map;

public interface RotaChangeService {


    boolean update(String processInstanceId);


    Map getRotaMessage(String userId, String date);
}
