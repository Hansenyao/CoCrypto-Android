package com.aegis.cocrypto.sdk;

import android.content.Context;
import android.content.SharedPreferences;

class CoUserData {
    public static String UUID = "uuid";
    public static String CERT_ID = "CertId";     //服务端生成的CertID
    public static String SIGN_PRIV_KEY = "SignPriKey";  //客户端签名私钥
    public static String SIGN_PUB_KEY = "SignPubKey";   //客户端签名公钥
    public static String SVR_SIGN_PUB_KEY = "SvrSignPubKey";    //服务端签名公钥
    public static String SIGN_P = "SignP";      // SM2-完整的签名公钥P
    public static String EXCH_PRIV_KEY = "ExchPriKey";          //(暂未使用)
    public static String EXCH_PUB_KEY = "ExchPubKey";           //(暂未使用)
    public static String SVR_EXCH_PUB_KEY = "SvrExchPubKey";   //(暂未使用)
    public static String EXCH_P = "ExchP";                      //(暂未使用)
    public static String SIGN_CERT = "SignCert";                //(暂未使用)
    public static String EXCH_CERT = "ExchCert";                //(暂未使用)
    public static String EXCH_KEYPAIR = "ExchKeyPair";          //(暂未使用)
    //
    private Context context;
    private String userCode;
    private String keyAlg;

    public CoUserData(Context context, String userCode, String keyAlg) {
        this.context = context;
        this.userCode = userCode;
        this.keyAlg = keyAlg;
    }

    public static CoUserData getInstance(Context context, String usrCode, String keyAlg) {
        return new CoUserData(context, usrCode, keyAlg);
    }

    public boolean set(String key, String value) {
        String name = userCode + "_" + keyAlg;
        SharedPreferences sp = context.getSharedPreferences(name, Context.MODE_PRIVATE);
        sp.edit().putString(key, value).commit();
        return true;
    }

    public String get(String key) {
        String name = userCode + "_" + keyAlg;
        SharedPreferences sp = context.getSharedPreferences(name, Context.MODE_PRIVATE);
        return sp.getString(key, "");
    }
}
