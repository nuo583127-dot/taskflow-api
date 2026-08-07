package com.chennuo.taskflow.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("未登录或登录已过期");
    }
}
