package com.gojek.exception;

public class ParkingException extends Exception {
    private static final long serialVersionUID= -1;
    private String errorCode;
    private Object errorParams[];


    public ParkingException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public ParkingException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ParkingException(String message, Throwable cause) {
        super(message, cause);
    }
    public ParkingException(Throwable cause, String errorCode) {
        super(cause);
        this.errorCode = errorCode;
    }

    public ParkingException(String message) {
        super(message);
    }
    public ParkingException(String errorCode, String message, Object[] errorParameters)
    {
        super(message);
        this.setErrorCode(errorCode);
        this.setErrorParams(errorParameters);
    }
    public ParkingException(String errorCode, String message, Object[] errorParameters, Throwable throwable)
    {
        super(message, throwable);
        this.setErrorCode(errorCode);
        this.setErrorParams(errorParameters);
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public Object[] getErrorParams() {
        return errorParams;
    }

    public void setErrorParams(Object[] errrorParams) {
        this.errorParams = errrorParams;
    }
}
