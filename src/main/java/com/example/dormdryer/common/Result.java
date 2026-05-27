package com.example.dormdryer.common;

/**
 * 统一返回结果类
 * 所有接口统一使用此类封装返回数据，方便前端处理
 *
 * @param <T> 返回数据的类型
 */
public class Result<T> {

    /** 状态码：200表示成功，其他表示失败 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 返回的数据，可以是任意类型 */
    private T data;

    // ==================== 构造方法 ====================

    private Result() {}

    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ==================== 成功返回 ====================

    /** 成功（无数据返回） */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /** 成功（带提示信息） */
    public static <T> Result<T> success(String message) {
        return new Result<>(200, message, null);
    }

    /** 成功（带返回数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /** 成功（带提示信息和返回数据） */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    // ==================== 失败返回 ====================

    /** 失败（带提示信息） */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /** 失败（自定义状态码和提示信息） */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    // ==================== Getter/Setter ====================

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
