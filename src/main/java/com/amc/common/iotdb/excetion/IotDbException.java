package com.amc.common.iotdb.excetion;

public class IotDbException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * @param message 异常信息
     */
    public IotDbException(String message) {
        super(message);
    }

    /**
     * 构造函数
     * @param throwable 异常
     */
    public IotDbException(Throwable throwable) {
        super(throwable);
    }

    /**
     * 构造函数
     * @param message 错误信息
     * @param throwable 异常
     */
    public IotDbException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
