package com.aegis.cocrypto.sdk.cosign;

import android.util.JsonReader;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.Base64;

public class Sm2CoSignCalcResult{
    public byte[] r;
    public byte[] s2;
    public byte[] s3;
    public Sm2CoSignCalcResult(){
    }
    public Sm2CoSignCalcResult(String json){
        try {
            JSONObject root = new JSONObject(json);
            this.r = Base64.getDecoder().decode(root.getString("r"));
            this.s2 = Base64.getDecoder().decode(root.getString("s2"));
            this.s3 = Base64.getDecoder().decode(root.getString("s3"));
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
