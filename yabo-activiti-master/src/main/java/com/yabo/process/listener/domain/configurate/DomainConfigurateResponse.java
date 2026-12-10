package com.yabo.process.listener.domain.configurate;

import lombok.Data;

/**
 * @author leiz
 */
@Data
public class DomainConfigurateResponse<T> {

    private Integer code;

    private String msg;

    private T data;
}
