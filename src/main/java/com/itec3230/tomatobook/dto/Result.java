package com.itec3230.tomatobook.entity;

import lombok.Data;

@Data
public class Result<T> {
    private static final int SUCCESS_CODE = 1;
    private static final int ERROR_CODE = 0;

    private Integer code;
    private String msg;
    private T data;


    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.code = SUCCESS_CODE;
        result.msg = "success";
        return result;
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = SUCCESS_CODE;
        result.msg = "success";
        result.data = data;
        return result;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.code = ERROR_CODE;
        result.msg = msg;
        return result;
    }
}
