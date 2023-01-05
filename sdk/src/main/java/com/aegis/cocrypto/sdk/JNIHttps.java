package com.aegis.cocrypto.sdk;

class JNIHttps {
    private static ILogCallback ILog = null;

    static  {
        System.loadLibrary( "aegis-https");
    }
    public static JNIHttps getInstance(){
        JNIHttps jni = new JNIHttps();
        return jni;
    }
    /**
     * Log print function, it'll be called by JNI C++ code.
     * */
    public static int printLog(int level, String tag, String text) {
        if (ILog != null) {
            return ILog.printLog(level, tag, text);
        }
        return 0;
    }
    /**
     * Set log output callback function
     * */
    public void setLogCallback(ILogCallback callback) {
        this.ILog = callback;
    }

    public native long https_client_create(String url, String ca_crt) throws JNIException;
    public native void https_add_header(long clt, String header_item) throws JNIException;
    public native String https_get_req(long clt, String req_body) throws JNIException;
    public native String https_post_req(long clt, String req_body) throws JNIException;
    public native void https_client_release(long clt) throws JNIException;
}
