package com.aegis.cocrypto.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;
import com.aegis.cocrypto.sdk.CryptoException;

import java.util.Base64;

public class DigestActivity extends AppCompatActivity {
    private boolean calcSm3WithZ = false;
    private boolean isHexEncode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_digest);

        this.setTitle("杂凑算法");

        CheckBox cb_UseZ = (CheckBox)findViewById(R.id.checkbox_digest_useZ);
        cb_UseZ.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calcSm3WithZ = !calcSm3WithZ;
                if (calcSm3WithZ) {
                    findViewById(R.id.textView_digest_id).setEnabled(true);
                    findViewById(R.id.editText_digest_id).setEnabled(true);
                    findViewById(R.id.textView_digest_pubKey).setEnabled(true);
                    findViewById(R.id.editText_digest_pubKey).setEnabled(true);
                }
                else {
                    findViewById(R.id.textView_digest_id).setEnabled(false);
                    findViewById(R.id.editText_digest_id).setEnabled(false);
                    findViewById(R.id.textView_digest_pubKey).setEnabled(false);
                    findViewById(R.id.editText_digest_pubKey).setEnabled(false);
                }
            }
        });

        RadioGroup radgroup = (RadioGroup) findViewById(R.id.radioGroup_digest_encode);
        radgroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton radbtn = (RadioButton) findViewById(checkedId);
                if ( checkedId == R.id.radioButton_digest_b64) {
                    isHexEncode = false;
                    byte[] data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_digest_data)).getText().toString());
                    if (data != null) {
                        String base64 = Base64.getEncoder().encodeToString(data);
                        ((EditText) findViewById(R.id.editText_digest_data)).setText(base64);
                    }
                    //
                    data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_digest_pubKey)).getText().toString());
                    if (data != null) {
                        String base64 = Base64.getEncoder().encodeToString(data);
                        ((EditText) findViewById(R.id.editText_digest_pubKey)).setText(base64);
                    }
                    //
                    data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_digest_result)).getText().toString());
                    if (data != null) {
                        String base64 = Base64.getEncoder().encodeToString(data);
                        ((EditText) findViewById(R.id.editText_digest_result)).setText(base64);
                    }
                }
                else {
                    isHexEncode = true;
                    byte[] data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_digest_data)).getText().toString());
                    String hex = Tools.BytesToHexString(data);
                    ((EditText)findViewById(R.id.editText_digest_data)).setText(hex);
                    //
                    data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_digest_pubKey)).getText().toString());
                    hex = Tools.BytesToHexString(data);
                    ((EditText)findViewById(R.id.editText_digest_pubKey)).setText(hex);
                    //
                    data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_digest_result)).getText().toString());
                    hex = Tools.BytesToHexString(data);
                    ((EditText)findViewById(R.id.editText_digest_result)).setText(hex);
                }
            }
        });

        Button btn_OK = (Button) findViewById(R.id.button_digest_calc);
        btn_OK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String pubkeyForZ = "";
                String idForZ = "";
                String srcData = "";
                byte[] pubKey;
                byte[] id;
                byte[] data;

                // check public key and id, if use Z
                if (calcSm3WithZ) {
                    pubkeyForZ = ((EditText)findViewById(R.id.editText_digest_pubKey)).getText().toString();
                    if (pubkeyForZ.length() <= 0) {
                        Toast.makeText(getApplicationContext(), "请输入公钥！", Toast.LENGTH_LONG).show();
                        return;
                    }
                    idForZ = ((EditText)findViewById(R.id.editText_digest_id)).getText().toString();
                    if (idForZ.length() <= 0) {
                        Toast.makeText(getApplicationContext(), "请输入ID！", Toast.LENGTH_LONG).show();
                        return;
                    }
                }
                srcData = ((EditText)findViewById(R.id.editText_digest_data)).getText().toString();
                if (srcData.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入原文数据！", Toast.LENGTH_LONG).show();
                    return;
                }

                if (isHexEncode) {
                    pubKey = Tools.HexStringToBytes(pubkeyForZ);
                    data = Tools.HexStringToBytes(srcData);
                }
                else {
                    pubKey = Base64.getDecoder().decode(pubkeyForZ);
                    data = Base64.getDecoder().decode(srcData);
                }
                id = idForZ.getBytes();
                if (calcSm3WithZ && pubKey == null) {
                    Toast.makeText(getApplicationContext(), "输入的公钥数据格式错误！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (calcSm3WithZ && id == null) {
                    Toast.makeText(getApplicationContext(), "输入的ID数据格式错误！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (data == null) {
                    Toast.makeText(getApplicationContext(), "输入的原文数据格式错误！", Toast.LENGTH_LONG).show();
                    return;
                }

                try {
                    byte[] md = MainActivity.coCryptoLib.digestData(CoCryptoLib.DIGEST_ALG.SM3, data, pubKey, id);
                    if (isHexEncode) {
                        String str = Tools.BytesToHexString(md);
                        ((EditText)findViewById(R.id.editText_digest_result)).setText(str);
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(),
                             "操作失败！error code: " + e.getCode() + ", message: " + e.getMessage(),
                                  Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}