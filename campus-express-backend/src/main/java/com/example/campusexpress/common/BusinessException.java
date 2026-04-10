package com.example.campusexpress.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {

    private final int code;
    private final HttpStatus httpStatus;
    private final Object data;

    public BusinessException(HttpStatus httpStatus, int code, String message) {
        this(httpStatus, code, message, null);
    }

    public BusinessException(HttpStatus httpStatus, int code, String message, Object data) {
        super(message);
        this.httpStatus = httpStatus;
        this.code = code;
        this.data = data;
    }
}
