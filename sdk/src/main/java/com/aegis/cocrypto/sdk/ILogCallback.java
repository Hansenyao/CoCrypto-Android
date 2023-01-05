package com.aegis.cocrypto.sdk;

public interface ILogCallback {
    public final static int LOG_INFO = 1;
    public final static int LOG_WARNING = 2;
    public final static int LOG_ERROR = 3;
    public final static int LOG_FATAL = 4;
    public int printLog(int level, String tag, String text);
}
