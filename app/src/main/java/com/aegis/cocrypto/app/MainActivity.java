package com.aegis.cocrypto.app;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;

import java.io.File;

public class MainActivity extends AppCompatActivity {
    //public static String app_url = "http://192.168.0.66:8081/venus/v1";
    public static String app_url = "http://192.168.22.77:8080/venus/v1";
    public static String app_code = "app_code";
    public static String app_secret = "app_secret";
    public static String sdk_url = "https://192.168.22.77/aegis-api-deploy";
    //public static String sdk_url = "https://192.168.0.66/aegis-api-deploy";
    public static String sdk_code = "sdk_code";
    public static String sdk_secret = "sdk_secret";
    public static CoCryptoLib coCryptoLib = CoCryptoLib.getInstance();
    public static LogHelper logHelper = new LogHelper();
    private static boolean show_setting = false;
    private final String PRODUCT_NAME = "协同签名客户端密码模块";
    private final String PRODUCT_MODEL = "AEGIS-CLIENT-001";

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        this.setTitle("");
        ((EditText)findViewById(R.id.editText_main_appUrl)).setText(app_url);
        //((EditText)findViewById(R.id.editText_main_appCode)).setText(app_code);
        //((EditText)findViewById(R.id.editText_main_appSecret)).setText(app_secret);
        ((EditText)findViewById(R.id.editText_main_sdkUrl)).setText(sdk_url);
        //((EditText)findViewById(R.id.editText_main_sdkCode)).setText(sdk_code);
        //((EditText)findViewById(R.id.editText_main_sdkSecret)).setText(sdk_secret);

        // set log file name
        String logPath = Environment.getExternalStorageDirectory().getPath() + "/aegis_log_files/";
        File path = new File(logPath);
        if (!path.exists()) {
            if (path.mkdirs()) {
                logHelper.initLogFile(logPath + "/log.log");
                coCryptoLib.setLogCallback(false, logHelper);
            }
            else {
                coCryptoLib.setLogCallback(false, null);
            }
        }
        coCryptoLib.init(getApplicationContext(), sdk_code, sdk_secret, sdk_url);
        String versionInfo = coCryptoLib.getVersionInfo(getApplicationContext());
        ((TextView)findViewById(R.id.textView_main_verison)).setText(PRODUCT_NAME + "\n" + PRODUCT_MODEL + " " + versionInfo);
        //byte[] rnd = coCryptoLib.genRandNum(32, false);
        //rnd = coCryptoLib.genRandNum(32, true);
        //rnd = coCryptoLib.genRandNum(30, false);
        //rnd = coCryptoLib.genRandNum(30, true);

        // for GM test
        //coCryptoLib.selfTestDigest(CoCryptoLib.DIGEST_ALG.SM3);
        //coCryptoLib.gmTestCases();
        //coCryptoLib.gmPerformanceTest();

        final Button btn_test = (Button) findViewById(R.id.button_main_selfTest);
        btn_test.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent =new Intent(MainActivity.this, SelfTestActivity.class);
                startActivity(intent);
            }
        });

        final Button btn_login = (Button) findViewById(R.id.button_login);
        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                Intent intent =new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        final Button btn_regist = (Button) findViewById(R.id.button_regist);
        btn_regist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                Intent intent =new Intent(MainActivity.this, RegistActivity.class);
                startActivity(intent);
            }
        });

        final Button cb_btn_setting = (Button) findViewById(R.id.checkbox_main_setting);
        cb_btn_setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                show_setting = !show_setting;
                if (show_setting) {
                    findViewById(R.id.textView_main_appUrl).setVisibility(View.VISIBLE);
                    findViewById(R.id.editText_main_appUrl).setVisibility(View.VISIBLE);
                    //findViewById(R.id.textView_main_appCode).setVisibility(View.VISIBLE);
                    //findViewById(R.id.editText_main_appCode).setVisibility(View.VISIBLE);
                    //findViewById(R.id.textView_main_appSecret).setVisibility(View.VISIBLE);
                    //findViewById(R.id.editText_main_appSecret).setVisibility(View.VISIBLE);
                    findViewById(R.id.textView_main_sdkUrl).setVisibility(View.VISIBLE);
                    findViewById(R.id.editText_main_sdkUrl).setVisibility(View.VISIBLE);
                    //findViewById(R.id.textView_main_sdkCode).setVisibility(View.VISIBLE);
                    //findViewById(R.id.editText_main_sdkCode).setVisibility(View.VISIBLE);
                    //findViewById(R.id.textView_main_sdkSecret).setVisibility(View.VISIBLE);
                    //findViewById(R.id.editText_main_sdkSecret).setVisibility(View.VISIBLE);
                    findViewById(R.id.button_main_setting).setVisibility(View.VISIBLE);
                }
                else {
                    findViewById(R.id.textView_main_appUrl).setVisibility(View.INVISIBLE);
                    findViewById(R.id.editText_main_appUrl).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.textView_main_appCode).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.editText_main_appCode).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.textView_main_appSecret).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.editText_main_appSecret).setVisibility(View.INVISIBLE);
                    findViewById(R.id.textView_main_sdkUrl).setVisibility(View.INVISIBLE);
                    findViewById(R.id.editText_main_sdkUrl).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.textView_main_sdkCode).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.editText_main_sdkCode).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.textView_main_sdkSecret).setVisibility(View.INVISIBLE);
                    //findViewById(R.id.editText_main_sdkSecret).setVisibility(View.INVISIBLE);
                    findViewById(R.id.button_main_setting).setVisibility(View.INVISIBLE);
                }
            }
        });

        Button btn_setting = (Button) findViewById(R.id.button_main_setting);
        btn_setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                app_url = ((EditText)findViewById(R.id.editText_main_appUrl)).getText().toString();
                //app_code = ((EditText)findViewById(R.id.editText_main_appCode)).getText().toString();
                //app_secret = ((EditText)findViewById(R.id.editText_main_appSecret)).getText().toString();
                //
                sdk_url = ((EditText)findViewById(R.id.editText_main_sdkUrl)).getText().toString();
                //sdk_code = ((EditText)findViewById(R.id.editText_main_sdkCode)).getText().toString();
                //sdk_secret = ((EditText)findViewById(R.id.editText_main_sdkSecret)).getText().toString();
            }
        });
    }
}