package com.amc.common.iotdb.excetion;

public class IotDbException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public IotDbException(String message) {
        super(message);
    }

    public IotDbException(Throwable throwable) {
        super(throwable);
    }

    public IotDbException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
