package com.globalfashion.common.exception;

import com.globalfashion.common.result.ResultCode;

/**
 * 数据不存在异常
 * 
 * @author GlobalFashion
 */
public class DataNotFoundException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public DataNotFoundException() {
        super(ResultCode.DATA_NOT_EXIST);
    }

    public DataNotFoundException(String message) {
        super(ResultCode.DATA_NOT_EXIST.getCode(), message);
    }

    public DataNotFoundException(String entity, Object id) {
        super(ResultCode.DATA_NOT_EXIST.getCode(), String.format("%s不存在: %s", entity, id));
    }
}