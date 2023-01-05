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

import org.json.JSONException;
import org.json.JSONObject;
import com.aegis.cocrypto.app.HttpThread;
import com.aegis.cocrypto.sdk.CryptoException;


public class LoginActivity extends AppCompatActivity {
    private String usr_email = "41707352@qq.com";
    private String auth_code = "123456";
    private String usr_pin = "12345678";

    @SuppressLint("HandlerLeak")
    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            HttpThread.ReqMethod method = HttpThread.ReqMethod.getByValue(msg.what);
            switch (method) {
                case AUTHCODE:
                    onAuthCodeIsSent(msg.getData().get("value").toString());
                    break;
                case LOGIN:
                case USERINFO:
                    onLogined(msg.getData().get("value").toString());
                    break;
                default:
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        this.setTitle("登录");
        ((EditText)findViewById(R.id.editText_usrEmail)).setText(usr_email);
        //((EditText)findViewById(R.id.editText_verifyCode)).setText(auth_code);
        ((EditText)findViewById(R.id.editText_login_pin)).setText(usr_pin);
/*
        // 发送验证码
        final Button btn_send = (Button) findViewById(R.id.button_login_send);
        btn_send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                usr_email = ((EditText)findViewById(R.id.editText_usrEmail)).getText().toString();
                if (usr_email.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入邮箱地址！", Toast.LENGTH_LONG).show();
                    return;
                }

                // 发送认证短信邮件请求
                String req_body = HttpReqParam.genAuthCodeReqParam(2, usr_email);
                new HttpThread(MainActivity.app_url, "POST", HttpThread.ReqMethod.AUTHCODE, req_body, mHandler).start();
            }
        });
 */

        // 登录
        final Button btn_ok = (Button) findViewById(R.id.button_login_ok);
        btn_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                usr_email = ((EditText)findViewById(R.id.editText_usrEmail)).getText().toString();
                if (usr_email.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入邮箱地址！", Toast.LENGTH_LONG).show();
                    return;
                }
                usr_pin = ((EditText)findViewById(R.id.editText_login_pin)).getText().toString();
                if (usr_pin.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入密码！", Toast.LENGTH_LONG).show();
                    return;
                }

                // 发送获取用户信息请求
                String req_body = HttpReqParam.genUserInfoReqParam(usr_email);
                new HttpThread(MainActivity.app_url, "POST", HttpThread.ReqMethod.USERINFO, req_body, mHandler).start();
                //String resp = "{\"code\":0,\"msg\":\"true\",\"data\":{\"userCode\":\"6d946de1f5794c128ad12a51604e4663\"}}";
                //String resp = "{\"code\":0,\"msg\":\"true\",\"data\":{\"userCode\":\"6d946de1f5794c128ad12a51604e4662\"}}";
                //onLogined(resp);

                //Intent intent = new Intent(LoginActivity.this, CertActivity.class);
                //startActivity(intent);
            }
        });

        // 取消
        final Button btn_cancel = (Button) findViewById(R.id.button_login_cancel);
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
            if (0 != code) {
                String message = root.getString("msg");
                Toast.makeText(getApplicationContext(), "认证码邮件发送失败！code: " + code + ", message:" + message, Toast.LENGTH_LONG).show();
            }
            else {
                Toast.makeText(getApplicationContext(), "认证码邮件发送成功！", Toast.LENGTH_LONG).show();
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "发生异常！Info: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void onLogined(String resp) {
        try {
            // checking
            JSONObject root = Json.stringToJson(resp);
            if (root == null) {
                Toast.makeText(getApplicationContext(), "获取用户UserCode失败！resp is null!", Toast.LENGTH_LONG).show();
                return;
            }
            int code = root.getInt("code");
            if (0 != code) {
                String message = root.getString("msg");
                Toast.makeText(getApplicationContext(), "获取用户UserCode失败！code: " + code + ", message:" + message, Toast.LENGTH_LONG).show();
                return;
            }

            // get user code from server
            JSONObject data = root.getJSONObject("data");
            String usrCode = data.getString("userCode");

            // login to co-crypto server
            if (!MainActivity.coCryptoLib.userLogin(usrCode, usr_pin)) {
                Toast.makeText(getApplicationContext(), "用户登录失败！", Toast.LENGTH_LONG).show();
                return;
            }

            // go to user cert page
            CertActivity.usrCode = usrCode;
            CertActivity.usrPin = usr_pin;
            Intent intent = new Intent(LoginActivity.this, CertActivity.class);
            startActivity(intent);
            //Toast.makeText(getApplicationContext(), "登录成功！User Code: " + userCode, Toast.LENGTH_LONG).show();
        }
        catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "发生异常！Info: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        catch (CryptoException e) {
            Toast.makeText(getApplicationContext(), "用户登录失败！\n" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}