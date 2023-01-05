package com.aegis.cocrypto.sdk;

public class CryptoException extends RuntimeException{
    private int code;
    private String message;

    CryptoException(int code, String message){
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return this.code;
    }
    public String getMessage() {
        return this.message;
    }
}
