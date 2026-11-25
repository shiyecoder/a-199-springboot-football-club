package com.football.common;

import lombok.Data;

/**
 * 统一响应结果封装类
 * 用于规范化API接口的返回数据格式
 */
@Data
public class Result<T> {
    /** 响应码：200-成功，其他-失败 */
    private int code;
    /** 响应消息 */
    private String message;
    /** 响应数据 */
    private T data;

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
