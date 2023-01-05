package com.aegis.cocrypto.sdk.cocert;

import android.util.JsonWriter;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;

public class CertUserInfo {
    public String usr_name;
    public int cred_type;
    public String cred_num;
    public String tel;
    public String email;

    public CertUserInfo(String name, int credType, String credNum, String tel) {
        this.usr_name = name;
        this.cred_type = credType;
        this.cred_num = credNum;
        this.tel = tel;
    }

    public String encodeToJSONString() {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonWriter jsonWriter = new JsonWriter(new OutputStreamWriter(out, "UTF-8"));
            jsonWriter.beginObject();
            jsonWriter.name("certName").value(this.usr_name);
            jsonWriter.name("licenseType").value(this.cred_type);
            jsonWriter.name("licenseNumber").value(this.cred_num);
            jsonWriter.name("mobile").value(this.tel);
            jsonWriter.endObject();
            jsonWriter.close();
            return out.toString();
        }
        catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public JSONObject encodeToJSONObj() {
        try {
            String jsonStr = encodeToJSONString();
            return new JSONObject(jsonStr);
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }
}
