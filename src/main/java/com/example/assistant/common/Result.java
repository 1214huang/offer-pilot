package com.example.assistant.common;

/**
 * 统一 API 返回结构。
 * code=0 表示成功，非 0 表示失败；前端只需要处理这一种结构。
 */
public record Result<T>(int code, String message, T data) {

    /** 成功并返回数据 */
    public static <T> Result<T> ok(T data) {
        return new Result<>(0, "ok", data);
    }

    /** 成功但不返回数据 */
    public static <T> Result<T> ok() {
        return new Result<>(0, "ok", null);
    }

    /** 失败并返回错误码和提示 */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}
