package com.aegis.cocrypto.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import org.json.JSONObject;

import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpThread extends Thread {
    private String url;
    private String reqType;
    private ReqMethod method;
    private String req_body;
    private Handler handler;

    public enum ReqMethod {
        AUTHCODE(1, "/emails/code"),
        LOGIN(2, "/login"),
        Regist(3, "/register"),
        USERINFO(4, "/userInfo");

        private int type;
        private String name;

        private ReqMethod(int type, String name) {
            this.type = type;
            this.name = name;
        }
        public int getVal() {
            return this.type;
        }
        public String getName() {
            return this.name;
        }
        public static ReqMethod getByValue(int value) {
            for (int i = 0; i < ReqMethod.values().length; i++) {
                ReqMethod method = ReqMethod.values()[i];
                if (method.getVal() == value) {
                    return method;
                }
            }
            return null;
        }
    }

    public HttpThread(String url, String reqType, ReqMethod method, String req_body, Handler handler) {
        this.url = url;
        this.reqType = reqType;
        this.method = method;
        this.req_body = req_body;
        this.handler = handler;
    }

    @Override
    public void run() {
        try {
            String resp_body = "";
            URL url = new URL(this.url + this.method.getName());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(this.reqType);
            connection.setDoOutput(true);
            connection.setDoInput(true);
            connection.setUseCaches(false);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.connect();
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream(), "UTF-8"));
            writer.write(this.req_body);
            writer.close();
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                InputStream inputStream = connection.getInputStream();
                JSONObject json = Json.streamToJson(inputStream);
                resp_body = json.toString();
                System.out.println("Response body: " + resp_body);
            }
            connection.disconnect();

            Message msg = new Message();
            Bundle data = new Bundle();
            data.putString("value", resp_body);
            msg.setData(data);
            msg.what = method.getVal();
            handler.sendMessage(msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
