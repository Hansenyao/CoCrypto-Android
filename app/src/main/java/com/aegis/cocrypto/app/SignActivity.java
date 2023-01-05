package com.aegis.cocrypto.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;
import com.aegis.cocrypto.sdk.CryptoException;
import com.aegis.cocrypto.sdk.X509;

import org.json.JSONException;

import java.io.IOException;
import java.util.Base64;

public class SignActivity extends AppCompatActivity {
    public static String usrCode;
    private boolean isHexEncode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);

        this.setTitle("签名/验签算法");

        RadioGroup radgroup = (RadioGroup) findViewById(R.id.radioGroup_sign_encode);
        radgroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton radbtn = (RadioButton) findViewById(checkedId);
                if ( checkedId == R.id.radioButton_sign_b64) {
                    isHexEncode = false;
                    byte[] data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_sign_data)).getText().toString());
                    if (data != null) {
                        String base64 = Base64.getEncoder().encodeToString(data);
                        ((EditText) findViewById(R.id.editText_sign_data)).setText(base64);
                    }
                    //
                    data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_sign_result)).getText().toString());
                    if (data != null) {
                        String base64 = Base64.getEncoder().encodeToString(data);
                        ((EditText) findViewById(R.id.editText_sign_result)).setText(base64);
                    }
                }
                else {
                    isHexEncode = true;
                    byte[] data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_sign_data)).getText().toString());
                    String hex = Tools.BytesToHexString(data);
                    ((EditText)findViewById(R.id.editText_sign_data)).setText(hex);
                    //
                    data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_sign_result)).getText().toString());
                    hex = Tools.BytesToHexString(data);
                    ((EditText)findViewById(R.id.editText_sign_result)).setText(hex);
                }
            }
        });

        Button btn_sign = ((Button) findViewById(R.id.button_sign_sign));
        btn_sign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String srcData = ((EditText)findViewById(R.id.editText_sign_data)).getText().toString();
                if (srcData.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入原文数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                String usrPin = ((EditText)findViewById(R.id.editText_sign_pin)).getText().toString();
                if (usrPin.length() < 8) {
                    Toast.makeText(getApplicationContext(), "请输入密码长度错误，长度应不少于8个字符！", Toast.LENGTH_LONG).show();
                    return;
                }

                byte[] data = isHexEncode ? Tools.HexStringToBytes(srcData) : Base64.getDecoder().decode(srcData);
                try {
                    byte[] md = MainActivity.coCryptoLib.digestData(CoCryptoLib.DIGEST_ALG.SM3, data, null, null);
                    byte[] sign = MainActivity.coCryptoLib.signDigest(usrCode, usrPin, md, CoCryptoLib.SIGN_ALG.sm3WithSM2, CoCryptoLib.SIGN_TYPE.ASN1);
                    if (isHexEncode) {
                        ((EditText)findViewById(R.id.editText_sign_result)).setText(Tools.BytesToHexString(sign));
                    }
                    else {
                        ((EditText)findViewById(R.id.editText_sign_result)).setText(Base64.getEncoder().encodeToString(sign));
                    }
                }
                catch (CryptoException e) {
                    e.printStackTrace();
                    Toast.makeText(getApplicationContext(), "操作失败！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        Button btn_verify = ((Button) findViewById(R.id.button_sign_verify));
        btn_verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String srcData = ((EditText)findViewById(R.id.editText_sign_data)).getText().toString();
                if (srcData.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入原文数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                String sigData = ((EditText)findViewById(R.id.editText_sign_result)).getText().toString();
                if (srcData.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入签名结果！", Toast.LENGTH_LONG).show();
                    return;
                }

                try {
                    byte[] data = isHexEncode ? Tools.HexStringToBytes(srcData) : Base64.getDecoder().decode(srcData);
                    byte[] sign = isHexEncode ? Tools.HexStringToBytes(sigData) : Base64.getDecoder().decode(sigData);
                    byte[] md = MainActivity.coCryptoLib.digestData(CoCryptoLib.DIGEST_ALG.SM3, data, null, null);
                    String certBase64 = MainActivity.coCryptoLib.getUserCert(usrCode, CoCryptoLib.ASYMM_ALG.SM2, true);

                    X509 x509 = new X509();
                    x509.decode(certBase64);
                    byte[] pubKey = x509.getPublicKey();
                    boolean passed = MainActivity.coCryptoLib.verifyDigestSign(md, sign, pubKey, CoCryptoLib.SIGN_ALG.sm3WithSM2);
                    if (passed) {
                        Toast.makeText(getApplicationContext(), "验签成功！", Toast.LENGTH_LONG).show();
                    }
                    else {
                        Toast.makeText(getApplicationContext(), "验签失败！", Toast.LENGTH_LONG).show();
                    }
                }
                catch (CryptoException e) {
                    e.printStackTrace();
                    Toast.makeText(getApplicationContext(), "异常错误！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}