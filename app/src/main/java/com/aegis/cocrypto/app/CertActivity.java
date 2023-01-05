package com.aegis.cocrypto.app;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;
import com.aegis.cocrypto.sdk.CryptoException;

import org.json.JSONException;
import org.json.JSONObject;

public class CertActivity extends AppCompatActivity {
    public static String usrCode;
    public static String usrPin;
    private String[] certItems = new String[6];
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cert);

        this.setTitle("用户证书");

        final Button btn_test = (Button) findViewById(R.id.button_cert_selfTest);
        btn_test.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                Intent intent =new Intent(CertActivity.this, SelfTestActivity.class);
                startActivity(intent);
            }
        });

        final Button btn_sign = (Button) findViewById(R.id.button_cert_sign);
        btn_sign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                SignActivity.usrCode = usrCode;
                Intent intent =new Intent(CertActivity.this, SignActivity.class);
                startActivity(intent);
            }
        });

        final Button btn_digest = (Button) findViewById(R.id.button_cert_digest);
        btn_digest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                Intent intent =new Intent(CertActivity.this, DigestActivity.class);
                startActivity(intent);
            }
        });
/*
        final Button btn_symm = (Button) findViewById(R.id.button_cert_symm);
        btn_symm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                Intent intent =new Intent(CertActivity.this, EncryptActivity.class);
                startActivity(intent);
            }
        });
*/
        final Button btn_performanceTest = (Button) findViewById(R.id.button_cert_performanceTest);
        btn_performanceTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Perform action on click
                Intent intent =new Intent(CertActivity.this, PerformanceTestActivity.class);
                startActivity(intent);
            }
        });

        final Button btn_status = (Button) findViewById(R.id.button_cert_status);
        btn_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int status = MainActivity.coCryptoLib.getStatus();
                switch (status) {
                    case 0:
                        Toast.makeText(getApplicationContext(), "当前状态：错误状态", Toast.LENGTH_LONG).show();
                        break;
                    case 1:
                        Toast.makeText(getApplicationContext(), "当前状态：初始化状态", Toast.LENGTH_LONG).show();
                        break;
                    case 2:
                        Toast.makeText(getApplicationContext(), "当前状态：自测试状态", Toast.LENGTH_LONG).show();
                        break;
                    case 3:
                        Toast.makeText(getApplicationContext(), "当前状态：核准的状态", Toast.LENGTH_LONG).show();
                        break;
                    default:
                        Toast.makeText(getApplicationContext(), "当前状态：未知状态！", Toast.LENGTH_LONG).show();
                }
            }
        });

        final Button btn_reset = (Button) findViewById(R.id.button_cert_reset);
        btn_reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    boolean success = MainActivity.coCryptoLib.reset(usrCode, CoCryptoLib.ASYMM_ALG.SM2, usrPin);
                    if (success) {
                        Toast.makeText(getApplicationContext(), "模块置零成功，已恢复到初始化状态！" , Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(CertActivity.this, MainActivity.class);
                        startActivity(intent);
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(), "模块置零失败! code: " + e.getCode() +
                            "message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // get certificate from local
        showUsrCertInfo(usrCode);
    }

    private void showUsrCertInfo(String usrCode) {
        try {
            String usrCert = MainActivity.coCryptoLib.getUserCert(usrCode, CoCryptoLib.ASYMM_ALG.SM2, true);
            if (usrCert.length() == 0) {
                System.out.println("No Certificates!");
                return;
            }
            long certCtx = MainActivity.coCryptoLib.decodeCert(usrCert);
            String certInfo = MainActivity.coCryptoLib.getCertInfo(certCtx);
            MainActivity.coCryptoLib.releaseCert(certCtx);
            System.out.println(certInfo);

            JSONObject root = new JSONObject(certInfo);
            int alg = root.getInt("certAlg");
            String sn =  root.getString("sn");
            String startTime = root.getString("notBefore");
            String endTime = root.getString("notAfter");
            String subject = root.getString("subject");
            String issuer = root.getString("issuer");
            subject = subject.substring(subject.indexOf("CN="));
            if (subject.indexOf(",") > 0 ) {
                subject = subject.substring(3, subject.indexOf(","));
            }
            else {
                subject = subject.substring(3);
            }
            issuer = issuer.substring(issuer.indexOf("CN="));
            if (issuer.indexOf(",") > 0 ) {
                issuer = issuer.substring(3, issuer.indexOf(","));
            }
            else {
                issuer = issuer.substring(3);
            }
            //
            certItems[0] = new String("使用者：" + subject);
            certItems[1] = new String("序列号：" + sn);
            certItems[2] = new String("生效时间：" + startTime);
            certItems[3] = new String("失效时间：" + endTime);
            certItems[4] = new String("颁发者：" + issuer);
            certItems[5] = new String("算法：" + ((1==alg) ? "SM2" : "RSA"));
            listView = ((ListView) findViewById(R.id.listView_cert_info));
            listView.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, certItems));
        }
        catch (CryptoException e) {
            System.out.println("Failed! code: " + e.getCode() + "message: " + e.getMessage());
        }
        catch (JSONException e) {
            System.out.println("Failed! message: " + e.getMessage());
        }
    }
}