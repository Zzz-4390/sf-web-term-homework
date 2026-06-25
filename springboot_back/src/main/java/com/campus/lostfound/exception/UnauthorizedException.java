package com.campus.lostfound.exception;

/**
 * 未授权异常类
 */
public class UnauthorizedException extends RuntimeException {

    private int code;

    public UnauthorizedException(String message) {
        super(message);
        this.code = 401;
    }

    public UnauthorizedException(int code, String message) {
        super(message);
        this.code = code;
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
        this.code = 401;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

}
