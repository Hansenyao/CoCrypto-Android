package com.aegis.cocrypto.app;

import android.util.JsonWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;

public class HttpReqParam {
    public static String genAuthCodeReqParam(int type, String email) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonWriter jsonWriter = new JsonWriter(new OutputStreamWriter(out, "UTF-8"));
            jsonWriter.beginObject();
            jsonWriter.name("type").value(type);
            jsonWriter.name("email").value(email);
            jsonWriter.endObject();
            jsonWriter.close();
            return out.toString();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String genLoginReqParam(String email, String authCode) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonWriter jsonWriter = new JsonWriter(new OutputStreamWriter(out, "UTF-8"));
            jsonWriter.beginObject();
            jsonWriter.name("email").value(email);
            jsonWriter.name("code").value(authCode);
            jsonWriter.endObject();
            jsonWriter.close();
            return out.toString();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String genRegistReqParam(String name, String tel, int credType, String credId, String email, String authCode) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonWriter jsonWriter = new JsonWriter(new OutputStreamWriter(out, "UTF-8"));
            jsonWriter.beginObject();
            jsonWriter.name("name").value(name);
            jsonWriter.name("phone").value(tel);
            jsonWriter.name("credentialType").value(credType);
            jsonWriter.name("credentialNumber").value(credId);
            jsonWriter.name("email").value(email);
            jsonWriter.name("code").value(authCode);
            jsonWriter.endObject();
            jsonWriter.close();
            return out.toString();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String genUserInfoReqParam(String email) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonWriter jsonWriter = new JsonWriter(new OutputStreamWriter(out, "UTF-8"));
            jsonWriter.beginObject();
            jsonWriter.name("email").value(email);
            jsonWriter.endObject();
            jsonWriter.close();
            return out.toString();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}
