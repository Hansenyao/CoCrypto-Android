package com.aegis.cocrypto.app;

import android.util.Log;
import com.aegis.cocrypto.sdk.ILogCallback;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Locale;

import android.content.Context;

/**
 * 实现aegis-cocrypto库的日志输出回调函数，用来收集aegis-cocrypto库的日志信息
 * 可以根据具体的需求，在该函数内将日志信息输出到控制台或文件。
 * */
public class LogHelper implements ILogCallback {
    private FileOutputStream logFile = null;
    public boolean initLogFile(String file) {
        try {
            logFile = new FileOutputStream(file);
            return true;
        }
        catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }
    public void endLogFile() {
        try {
            if (logFile != null) {
                logFile.close();
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int printLog(int level, String tag, String text) {
        long timecurrentTimeMillis = System.currentTimeMillis();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String time = format.format(timecurrentTimeMillis);

        String log = tag + ":" + time + " " + text;
        try {
            switch (level) {
                case ILogCallback.LOG_INFO:
                    if (logFile != null) {
                        logFile.write(log.getBytes());
                        logFile.flush();
                    }
                    else {
                        //Log.i(tag, text);
                        System.out.println(tag + ":" + text);
                    }
                    break;
                case ILogCallback.LOG_WARNING:
                    if (logFile != null) {
                        logFile.write(log.getBytes());
                        logFile.flush();
                    }
                    else {
                        Log.w(tag, text);
                    }
                    break;
                case ILogCallback.LOG_ERROR:
                    if (logFile != null) {
                        logFile.write(log.getBytes());
                        logFile.flush();
                    }
                    else {
                        Log.e(tag, text);
                    }
                    break;
                case ILogCallback.LOG_FATAL:
                    if (logFile != null) {
                        logFile.write(log.getBytes());
                        logFile.flush();
                    }
                    else {
                        Log.wtf(tag, text);
                    }
                    break;
                default:
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }
}