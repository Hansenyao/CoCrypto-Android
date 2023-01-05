package com.aegis.cocrypto.sdk.utils;

import android.util.JsonReader;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;

public class Json {
    public static JSONObject streamToJson(InputStream inputStream) throws Exception {
        try {
            String temp = "";
            StringBuilder stringBuilder = new StringBuilder();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
            while ((temp = bufferedReader.readLine()) != null) {
                stringBuilder.append(temp);
            }
            JSONObject json = new JSONObject(stringBuilder.toString().trim());
            return json;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static JSONObject stringToJson(String jsonString) {
        try {
            String temp = "";
            StringBuilder stringBuilder = new StringBuilder();
            BufferedReader bufferedReader = new BufferedReader(new StringReader(jsonString));
            while ((temp = bufferedReader.readLine()) != null) {
                stringBuilder.append(temp);
            }
            JSONObject json = new JSONObject(stringBuilder.toString().trim());
            return json;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
