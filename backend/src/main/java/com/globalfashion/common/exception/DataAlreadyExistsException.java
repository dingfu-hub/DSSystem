package com.globalfashion.common.exception;

import com.globalfashion.common.result.ResultCode;

/**
 * 数据已存在异常
 * 
 * @author GlobalFashion
 */
public class DataAlreadyExistsException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public DataAlreadyExistsException() {
        super(ResultCode.DATA_ALREADY_EXIST);
    }

    public DataAlreadyExistsException(String message) {
        super(ResultCode.DATA_ALREADY_EXIST.getCode(), message);
    }

    public DataAlreadyExistsException(String entity, String field, Object value) {
        super(ResultCode.DATA_ALREADY_EXIST.getCode(), 
              String.format("%s已存在: %s = %s", entity, field, value));
    }
}