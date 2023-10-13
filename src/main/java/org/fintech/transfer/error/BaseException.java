package org.fintech.transfer.error;

import lombok.Getter;

@Getter
public class BaseException extends RuntimeException {
    private final ErrorCode errorCode;

    public BaseException(ErrorCode errorCode) {
        this(errorCode,null,null);
    }

    public BaseException(ErrorCode errorCode, String message) {
        this(errorCode,message,null);
    }

    public BaseException(ErrorCode errorCode, Throwable e) {
        this(errorCode, null, e);
    }

    public BaseException(ErrorCode errorCode, String message, Throwable e) {
        super(message, e);
        this.errorCode = errorCode;
    }

}
