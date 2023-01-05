package com.aegis.cocrypto.app;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;
import com.aegis.cocrypto.sdk.CryptoException;

import org.json.JSONException;
import org.json.JSONObject;

public class RegistActivity extends AppCompatActivity {
    private String usr_name = "朱瑾春";
    private int cred_type = 19;
    private String cred_id = "440113198708084605";
    private String usr_email = "41707352@qq.com";
    private String usr_tel = "13940487651";
    private String cert_pin = "12345678";

    @SuppressLint("HandlerLeak")
    private Handler mHandler = new Handler(){
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);

            HttpThread.ReqMethod method = HttpThread.ReqMethod.getByValue(msg.what);
            switch (method) {
                case AUTHCODE:
                    onAuthCodeIsSent(msg.getData().get("value").toString());
                    break;
                case Regist:
                    onRegisted(msg.getData().get("value").toString());
                    break;
                default:
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regist);

        this.setTitle("注册");
        ((EditText)findViewById(R.id.editText_regist_name)).setText(usr_name);
        ((EditText)findViewById(R.id.editText_regist_cred)).setText(cred_id);
        ((EditText)findViewById(R.id.editText_regist_usrEmail)).setText(usr_email);
        ((EditText)findViewById(R.id.editText_regist_usrTel)).setText(usr_tel);
        ((EditText)findViewById(R.id.editText_setPIN)).setText(cert_pin);
        ((EditText)findViewById(R.id.editText_confirmPIN)).setText(cert_pin);

        final Button btn_send = (Button) findViewById(R.id.button_regist_send);
        btn_send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                usr_email = ((EditText)findViewById(R.id.editText_regist_usrEmail)).getText().toString();
                if (usr_email.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入邮箱地址！", Toast.LENGTH_LONG).show();
                    return;
                }

                // 发送认证短信邮件
                String req_body = HttpReqParam.genAuthCodeReqParam(1, usr_email);
                new HttpThread(MainActivity.app_url, "POST", HttpThread.ReqMethod.AUTHCODE, req_body, mHandler).start();
            }
        });

        final Button btn_ok = (Button) findViewById(R.id.button_regist_ok);
        btn_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                usr_name = ((EditText)findViewById(R.id.editText_regist_name)).getText().toString();
                cred_id = ((EditText)findViewById(R.id.editText_regist_cred)).getText().toString();
                usr_email = ((EditText)findViewById(R.id.editText_regist_usrEmail)).getText().toString();
                usr_tel = ((EditText)findViewById(R.id.editText_regist_usrTel)).getText().toString();
                String auth_code = ((EditText)findViewById(R.id.editText_regist_verifyCode)).getText().toString();
                String setPin = ((EditText)findViewById(R.id.editText_setPIN)).getText().toString();
                String confirmPin = ((EditText)findViewById(R.id.editText_confirmPIN)).getText().toString();

                if (usr_name.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入姓名！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (cred_id.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入证件号码！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (usr_email.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入邮箱地址！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (auth_code.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入验证码！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (setPin.length() < 8) {
                    Toast.makeText(getApplicationContext(), "设置的证书密码长度错误，要求长度不少于8个字符！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (!setPin.equals(confirmPin)) {
                    Toast.makeText(getApplicationContext(), "两次输入的证书密码不一致！", Toast.LENGTH_LONG).show();
                    return;
                }
                cert_pin = setPin;

                // 发送注册请求
                String req_body = HttpReqParam.genRegistReqParam(usr_name, usr_tel, cred_type, cred_id, usr_email, auth_code);
                new HttpThread(MainActivity.app_url, "POST", HttpThread.ReqMethod.Regist, req_body, mHandler).start();
                //String resp = "{\"code\":0,\"msg\":\"true\",\"data\":{\"userCode\":\"6d946de1f5794c128ad12a51604e4663\"}}";
                //onRegisted(resp);
            }
        });

        final Button btn_cancel = (Button) findViewById(R.id.button_regist_cancel);
        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                finish();
            }
        });
    }

    private void onAuthCodeIsSent(String resp) {
        try {
            JSONObject root = Json.stringToJson(resp);
            if (root == null) {
                Toast.makeText(getApplicationContext(), "认证码邮件发送失败！resp is null!", Toast.LENGTH_LONG).show();
                return;
            }
            int code = root.getInt("code");
            String message = root.getString("msg");
            if (0 == code) {
                Toast.makeText(getApplicationContext(), "认证码邮件发送成功！", Toast.LENGTH_LONG).show();
            }
            else {
                Toast.makeText(getApplicationContext(), "认证码邮件发送失败！code: " + code + ", message:" + message, Toast.LENGTH_LONG).show();
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "发生异常！Info: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void onRegisted(String resp) {
        try {
            JSONObject root = Json.stringToJson(resp);
            if (root == null) {
                Toast.makeText(getApplicationContext(), "注册失败！resp is null!", Toast.LENGTH_LONG).show();
                return;
            }
            int code = root.getInt("code");
            String message = root.getString("msg");
            if (0 == code) {
                JSONObject data = root.getJSONObject("data");
                String usrCode = data.getString("userCode");
                String cert = MainActivity.coCryptoLib.applyCert(usrCode, CoCryptoLib.ASYMM_ALG.SM2, cert_pin, usr_name, cred_id, cred_type, usr_tel);
                System.out.println("User Cert: " + cert);

                CertActivity.usrCode = usrCode;
                CertActivity.usrPin = cert_pin;
                Intent intent = new Intent(RegistActivity.this, CertActivity.class);
                startActivity(intent);
                Toast.makeText(getApplicationContext(), "注册成功！user_code: " + usrCode, Toast.LENGTH_LONG).show();
            }
            else {
                Toast.makeText(getApplicationContext(), "注册失败！code: " + code + ", message:" + message, Toast.LENGTH_LONG).show();
            }
        }
        catch (CryptoException e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "发生异常！Info: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "发生异常！Info: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}