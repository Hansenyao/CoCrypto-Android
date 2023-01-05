package com.aegis.cocrypto.sdk;

class JNIException extends RuntimeException{
    public int code;
    public String message;

    JNIException(int code, String message){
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
