package com.aegis.cocrypto.sdk;

import android.util.Log;

class Logger implements ILogCallback {
    private static String LOG_TAG = "aegis-cocrypto-sdk";
    //
    private static Logger logger = null;
    private Boolean logEnabled = false;
    private ILogCallback ILog = null;
    /**
     *  返回唯一的日志类实例
     *
     * */
    public static Logger getInstance() {
        if (Logger.logger == null) {
            Logger.logger = new Logger();
        }
        return Logger.logger;
    }
    /**
     *  获取调用LOGI()/LOGW()/LOGE()/LOGF()日志函数的代码所在的文件名
     * */
    private static String __FILE__() {
        return Thread.currentThread().getStackTrace()[4].getFileName();
    }
    /**
     *  获取调用LOGI()/LOGW()/LOGE()/LOGF()日志函数的代码所在的函数名
     * */
    private static String __FUNCTION__() {
        return Thread.currentThread().getStackTrace()[4].getMethodName();
    }
    /**
     *  获取调用LOGI()/LOGW()/LOGE()/LOGF()日志函数的代码所在的行号
     * */
    private static int __LINE__() {
        return Thread.currentThread().getStackTrace()[4].getLineNumber();
    }
    /**
     *  输出LOG_INFO级别的日志
     * */
    public static void LOGI(String fmt, Object ... args) {
        String log = String.format(fmt, args);
        String text = String.format("%s:%s()[%d]: %s", __FILE__(), __FUNCTION__(), __LINE__(), log);
        Logger.getInstance().printLog(ILogCallback.LOG_INFO, LOG_TAG, text);
    }
    /**
     *  输出LOG_WARNING级别的日志
     * */
    public static void LOGW(String fmt, Object ... args) {
        String log = String.format(fmt, args);
        String text = String.format("%s:%s()[%d]: %s", __FILE__(), __FUNCTION__(), __LINE__(), log);
        Logger.getInstance().printLog(ILogCallback.LOG_WARNING, LOG_TAG, text);
    }
    /**
     *  输出LOG_ERROR级别的日志
     * */
    public static void LOGE(String fmt, Object ... args) {
        String log = String.format(fmt, args);
        String text = String.format("%s:%s()[%d]: %s", __FILE__(), __FUNCTION__(), __LINE__(), log);
        Logger.getInstance().printLog(ILogCallback.LOG_ERROR, LOG_TAG, text);
    }
    /**
     *  输出LOG_FATAL级别的日志
     * */
    public static void LOGF(String fmt, Object ... args) {
        String log = String.format(fmt, args);
        String text = String.format("%s:%s()[%d]: %s", __FILE__(), __FUNCTION__(), __LINE__(), log);
        Logger.getInstance().printLog(ILogCallback.LOG_FATAL, LOG_TAG, text);
    }
    /**
     *  设置上级日志收集回调函数
     *
     * */
    public void setLogCallback(Boolean logEnabled, ILogCallback callback) {
        this.logEnabled = logEnabled;
        this.ILog = callback;
    }
    /**
     *  日志输出函数
     *
     * */
    public int printLog(int level, String tag, String text) {
        if (!logEnabled) {
            return 0;
        }
        // 如果设置了日志输出函数，则向上层输出日志
        if (ILog != null) {
            return ILog.printLog(level, tag, text);
        }
        // 否则利用系统控制台输出日志
        else {
            switch (level) {
                case ILogCallback.LOG_INFO:
                    Log.i(tag, text);
                    break;
                case ILogCallback.LOG_WARNING:
                    Log.w(tag, text);
                    break;
                case ILogCallback.LOG_ERROR:
                    Log.e(tag, text);
                    break;
                case ILogCallback.LOG_FATAL:
                    Log.wtf(tag, text);
                    break;
                default:
            }
        }
        return 0;
    }
}
