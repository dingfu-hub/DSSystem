package com.globalfashion.common.exception;

import com.globalfashion.common.result.ResultCode;

/**
 * 参数验证异常
 * 
 * @author GlobalFashion
 */
public class ValidationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    public ValidationException() {
        super(ResultCode.BAD_REQUEST);
    }

    public ValidationException(String message) {
        super(ResultCode.BAD_REQUEST.getCode(), message);
    }

    public ValidationException(String field, String message) {
        super(ResultCode.BAD_REQUEST.getCode(), String.format("参数验证失败: %s %s", field, message));
    }
}