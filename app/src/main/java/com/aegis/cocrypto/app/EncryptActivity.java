package com.aegis.cocrypto.app;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;
import com.aegis.cocrypto.sdk.CryptoException;

import java.util.Base64;

public class EncryptActivity extends AppCompatActivity {
    private CoCryptoLib.SYMM_ALG symmAlg = CoCryptoLib.SYMM_ALG.SM4_ECB;
    private boolean isHexEncode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_encrypt);

        this.setTitle("对称加密算法");

        // 选择加密算法
        Spinner sp_alg = (Spinner) findViewById(R.id.spinner_symm_alg);
        sp_alg.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selSymmAlg = parent.getItemAtPosition(position).toString();
                if (selSymmAlg.compareTo("SM4-ECB") == 0) {
                    symmAlg = CoCryptoLib.SYMM_ALG.SM4_ECB;
                    findViewById(R.id.textView_symm_iv).setEnabled(false);
                    findViewById(R.id.editText_symm_iv).setEnabled(false);
                }
                else if (selSymmAlg == "SM4-CBC") {
                    symmAlg = CoCryptoLib.SYMM_ALG.SM4_CBC;
                    findViewById(R.id.textView_symm_iv).setEnabled(true);
                    findViewById(R.id.editText_symm_iv).setEnabled(true);
                }
                else {
                    Toast.makeText(getApplicationContext(), "错误的算法名称！alg_name: " + selSymmAlg, Toast.LENGTH_LONG).show();
                    return;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        // 选择编码方式
        RadioGroup radgroup = (RadioGroup) findViewById(R.id.radioGroup_symm_encode);
        radgroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton radbtn = (RadioButton) findViewById(checkedId);
                if ( checkedId == R.id.radioButton_symm_b64) {
                    onEncodeChanged(false);
                }
                else {
                    onEncodeChanged(true);
                }
            }
        });

        // 加密数据
        Button btn_encrypt = (Button) findViewById(R.id.button_symm_encrypt);
        btn_encrypt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String dataStr = ((EditText)findViewById(R.id.editText_symm_data)).getText().toString();
                String keyStr = ((EditText)findViewById(R.id.editText_symm_key)).getText().toString();
                String ivStr = ((EditText)findViewById(R.id.editText_symm_iv)).getText().toString();
                if (dataStr.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入原文数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (keyStr.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入密钥数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (symmAlg == CoCryptoLib.SYMM_ALG.SM4_CBC && ivStr.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入IV数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                String cipher = onEncrypt(symmAlg, isHexEncode, dataStr, keyStr, ivStr);
                ((EditText)findViewById(R.id.editText_symm_encrypted)).setText(cipher);
            }
        });

        // 解密数据
        Button btn_decrypt = (Button) findViewById(R.id.button_symm_decrypt);
        btn_decrypt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cipherStr = ((EditText)findViewById(R.id.editText_symm_encrypted)).getText().toString();
                String keyStr = ((EditText)findViewById(R.id.editText_symm_key)).getText().toString();
                String ivStr = ((EditText)findViewById(R.id.editText_symm_iv)).getText().toString();
                if (cipherStr.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入密文数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (keyStr.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入密钥数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (symmAlg == CoCryptoLib.SYMM_ALG.SM4_CBC && ivStr.length() <= 0) {
                    Toast.makeText(getApplicationContext(), "请输入IV数据！", Toast.LENGTH_LONG).show();
                    return;
                }
                String decrypted = onDecrypt(symmAlg, isHexEncode, cipherStr, keyStr, ivStr);
                ((EditText)findViewById(R.id.editText_symm_decrypted)).setText(decrypted);
            }
        });
    }


    private void onEncodeChanged(boolean isHexEncode) {
        this.isHexEncode = isHexEncode;
        if ( !isHexEncode) {
            byte[] data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_symm_data)).getText().toString());
            if (data != null) {
                String base64 = Base64.getEncoder().encodeToString(data);
                ((EditText) findViewById(R.id.editText_symm_data)).setText(base64);
            }
            //
            data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_symm_key)).getText().toString());
            if (data != null) {
                String base64 = Base64.getEncoder().encodeToString(data);
                ((EditText) findViewById(R.id.editText_symm_key)).setText(base64);
            }
            //
            data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_symm_iv)).getText().toString());
            if (data != null) {
                String base64 = Base64.getEncoder().encodeToString(data);
                ((EditText) findViewById(R.id.editText_symm_iv)).setText(base64);
            }
            //
            data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_symm_encrypted)).getText().toString());
            if (data != null) {
                String base64 = Base64.getEncoder().encodeToString(data);
                ((EditText) findViewById(R.id.editText_symm_encrypted)).setText(base64);
            }
            //
            data = Tools.HexStringToBytes(((EditText)findViewById(R.id.editText_symm_decrypted)).getText().toString());
            if (data != null) {
                String base64 = Base64.getEncoder().encodeToString(data);
                ((EditText) findViewById(R.id.editText_symm_decrypted)).setText(base64);
            }
        }
        else {
            byte[] data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_symm_data)).getText().toString());
            String hex = Tools.BytesToHexString(data);
            ((EditText)findViewById(R.id.editText_symm_data)).setText(hex);
            //
            data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_symm_key)).getText().toString());
            hex = Tools.BytesToHexString(data);
            ((EditText)findViewById(R.id.editText_symm_key)).setText(hex);
            //
            data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_symm_iv)).getText().toString());
            hex = Tools.BytesToHexString(data);
            ((EditText)findViewById(R.id.editText_symm_iv)).setText(hex);
            //
            data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_symm_encrypted)).getText().toString());
            hex = Tools.BytesToHexString(data);
            ((EditText)findViewById(R.id.editText_symm_encrypted)).setText(hex);
            //
            data = Base64.getDecoder().decode(((EditText)findViewById(R.id.editText_symm_decrypted)).getText().toString());
            hex = Tools.BytesToHexString(data);
            ((EditText)findViewById(R.id.editText_symm_decrypted)).setText(hex);
        }
    }

    private String onEncrypt(CoCryptoLib.SYMM_ALG alg, boolean isHexEncode, String dataStr, String keyStr, String ivStr) {
        byte[] data = (isHexEncode) ? Tools.HexStringToBytes(dataStr) : Base64.getDecoder().decode(dataStr);
        if (data == null) {
            Toast.makeText(getApplicationContext(), "输入的原文数据格式错误！", Toast.LENGTH_LONG).show();
            return "";
        }
        byte[] setKey = (isHexEncode) ? Tools.HexStringToBytes(keyStr) : Base64.getDecoder().decode(keyStr);
        if (setKey == null) {
            Toast.makeText(getApplicationContext(), "输入的密钥数据格式错误！", Toast.LENGTH_LONG).show();
            return "";
        }
        byte[] setIV = (isHexEncode) ? Tools.HexStringToBytes(ivStr) : Base64.getDecoder().decode(ivStr);
        if (setIV == null && ivStr.length() > 0) {
            Toast.makeText(getApplicationContext(), "输入的IV数据格式错误！", Toast.LENGTH_LONG).show();
            return "";
        }

        // 如果输入的密钥/IV长度不足算法要求长度，则后面用0补齐！
        int keySize = alg.getKeySize();
        byte[] key = new byte[keySize];
        if(setKey != null & setKey.length > keySize) {
            System.arraycopy(setKey, 0, key, 0, keySize);
        } else {
            System.arraycopy(setKey, 0, key, 0, setKey.length);
        }

        byte[] iv = new byte[0];
        int ivSize = alg.getIVSize();
        if (ivSize > 0) {
            iv = new byte[ivSize];
            if(setIV != null && setIV.length > ivSize) {
                System.arraycopy(setIV, 0, iv, 0, ivSize);
            } else {
                System.arraycopy(setIV, 0, iv, 0, setIV.length);
            }
        }

        try {
            byte[] cipher = MainActivity.coCryptoLib.symmEncrypt(alg, data, key, iv,
                    CoCryptoLib.SYMM_PADDING.PKCS7);
            return (isHexEncode) ? Tools.BytesToHexString(cipher) : Base64.getEncoder().encodeToString(cipher);
        }
        catch (CryptoException e) {
            Toast.makeText(getApplicationContext(),
                    "操作失败！error code: " + e.getCode() + ", message: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
        return "";
    }

    private String onDecrypt(CoCryptoLib.SYMM_ALG alg, boolean isHexEncode, String cipherStr, String keyStr, String ivStr) {
        byte[] cipher = (isHexEncode) ? Tools.HexStringToBytes(cipherStr) : Base64.getDecoder().decode(cipherStr);
        if (cipher == null) {
            Toast.makeText(getApplicationContext(), "输入的密文数据格式错误！", Toast.LENGTH_LONG).show();
            return "";
        }
        byte[] setKey = (isHexEncode) ? Tools.HexStringToBytes(keyStr) : Base64.getDecoder().decode(keyStr);
        if (setKey == null) {
            Toast.makeText(getApplicationContext(), "输入的密钥数据格式错误！", Toast.LENGTH_LONG).show();
            return "";
        }
        byte[] setIV = (isHexEncode) ? Tools.HexStringToBytes(ivStr) : Base64.getDecoder().decode(ivStr);
        if (setIV == null && ivStr.length() > 0) {
            Toast.makeText(getApplicationContext(), "输入的IV数据格式错误！", Toast.LENGTH_LONG).show();
            return "";
        }

        // 如果输入的密钥/IV长度不足算法要求长度，则后面用0补齐！
        int keySize = alg.getKeySize();
        byte[] key = new byte[keySize];
        if(setKey != null & setKey.length > keySize) {
            System.arraycopy(setKey, 0, key, 0, keySize);
        } else {
            System.arraycopy(setKey, 0, key, 0, setKey.length);
        }

        byte[] iv = new byte[0];
        int ivSize = alg.getIVSize();
        if (ivSize > 0) {
            iv = new byte[ivSize];
            if(setIV != null && setIV.length > ivSize) {
                System.arraycopy(setIV, 0, iv, 0, ivSize);
            } else {
                System.arraycopy(setIV, 0, iv, 0, setIV.length);
            }
        }

        try {
            byte[] decrypted = MainActivity.coCryptoLib.symmDecrypt(alg, cipher, key, iv,
                    CoCryptoLib.SYMM_PADDING.PKCS7);
            return (isHexEncode) ? Tools.BytesToHexString(decrypted) : Base64.getEncoder().encodeToString(decrypted);
        }
        catch (CryptoException e) {
            Toast.makeText(getApplicationContext(),
                    "操作失败！error code: " + e.getCode() + ", message: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
        return "";
    }
}