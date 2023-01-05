package com.aegis.cocrypto.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;
import com.aegis.cocrypto.sdk.CryptoException;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class SelfTestActivity extends AppCompatActivity {
    private static final int MAX_RAND_FILE_SIZE = 256;
    private static final int MAX_RAND_FILE_COUNT = 200;
    private static final int FILE_REQUEST_CODE = 100;
    private boolean createRandFile;
    private int rand_file_size = 128;   //128K
    private int rand_file_count = 1000;

    @SuppressLint("HandlerLeak")
    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            String m = msg.getData().get("value").toString();
            switch (msg.what) {
                case 0: // error
                    findViewById(R.id.button_selfTest_create).setEnabled(true);
                    ((TextView)findViewById(R.id.textView_selfTest_rndStatus)).setText("");
                    Toast.makeText(getApplicationContext(), "发生异常！message:" + m, Toast.LENGTH_LONG).show();
                    break;
                case 1: // process file index
                    String txt = String.format("正在创建第 %s 个文件...", m);
                    ((TextView)findViewById(R.id.textView_selfTest_rndStatus)).setText(txt);
                    break;
                case 2:
                    findViewById(R.id.button_selfTest_create).setEnabled(true);
                    ((TextView)findViewById(R.id.textView_selfTest_rndStatus)).setText("");
                    Toast.makeText(getApplicationContext(), "随机数文件生成成功!", Toast.LENGTH_LONG).show();
                    break;
                default:
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_self_test);

        setTitle("自检测试");
        ((EditText)findViewById(R.id.editText_selfTest_size)).setText(String.format("%d", rand_file_size));
        ((EditText)findViewById(R.id.editText_selfTest_count)).setText(String.format("%d", rand_file_count));

        // 完整性自检
        Button btn_test_codesign = (Button) findViewById(R.id.button_selfTest_codeSign);
        btn_test_codesign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    boolean passed = MainActivity.coCryptoLib.selfTestCodeSign();
                    if (passed) {
                        Toast.makeText(getApplicationContext(), "完整性自检通过！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "完整性自检失败！", Toast.LENGTH_LONG).show();
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(), "操作失败！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // 随机数自检
        Button btn_test_rand = (Button) findViewById(R.id.button_selfTest_rand);
        btn_test_rand.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    boolean passed = MainActivity.coCryptoLib.selfTestRand();
                    if (passed) {
                        Toast.makeText(getApplicationContext(), "随机数自检通过！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "随机数自检失败！", Toast.LENGTH_LONG).show();
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(), "操作失败！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // SM2签名自检
        Button btn_test_sm2 = (Button) findViewById(R.id.button_selfTest_Sm2);
        btn_test_sm2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    boolean passed = MainActivity.coCryptoLib.selfTestSm2();
                    if (passed) {
                        Toast.makeText(getApplicationContext(), "SM2签名/验签自检通过！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "SM2签名/验签自检失败！", Toast.LENGTH_LONG).show();
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(), "操作失败！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // SM3自检
        Button btn_test_sm3 = (Button) findViewById(R.id.button_selfTest_Sm3);
        btn_test_sm3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    boolean passed = MainActivity.coCryptoLib.selfTestDigest(CoCryptoLib.DIGEST_ALG.SM3);
                    if (passed) {
                        Toast.makeText(getApplicationContext(), "SM3算法自检通过！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "SM3算法自检失败！", Toast.LENGTH_LONG).show();
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(), "操作失败！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // SM4自检
        Button btn_test_sm4 = (Button) findViewById(R.id.button_selfTest_Sm4);
        btn_test_sm4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    boolean passed1 = MainActivity.coCryptoLib.selfTestSymm(CoCryptoLib.SYMM_ALG.SM4_ECB);
                    if (passed1) {
                        Toast.makeText(getApplicationContext(), "SM4-ECB算法自检通过！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "SM4-ECB算法自检失败！", Toast.LENGTH_LONG).show();
                    }
                    boolean passed2 = MainActivity.coCryptoLib.selfTestSymm(CoCryptoLib.SYMM_ALG.SM4_CBC);
                    if (passed2) {
                        Toast.makeText(getApplicationContext(), "SM4-CBC算法自检通过！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "SM4-CBC算法自检失败！", Toast.LENGTH_LONG).show();
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(), "操作失败！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // SM2加密算法自检
        Button btn_test_sm2_enc = (Button) findViewById(R.id.button_selfTest_Sm2Encrypt);
        btn_test_sm2_enc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    boolean passed = MainActivity.coCryptoLib.selfTestSm2Encrypt();
                    if (passed) {
                        Toast.makeText(getApplicationContext(), "SM2加密算法自检通过！", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getApplicationContext(), "SM2加密算法自检失败！", Toast.LENGTH_LONG).show();
                    }
                }
                catch (CryptoException e) {
                    Toast.makeText(getApplicationContext(), "操作失败！code: " + e.getCode() + ", message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // 选择"生成随机数测试文件"
        CheckBox cb_create_rand = (CheckBox) findViewById(R.id.checkbox_selfTest_createRand);
        cb_create_rand.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createRandFile = !createRandFile;
                if (createRandFile) {
                    findViewById(R.id.textView_selfTest_size).setEnabled(true);
                    findViewById(R.id.editText_selfTest_size).setEnabled(true);
                    findViewById(R.id.textView_selfTest_sizeUnit).setEnabled(true);
                    findViewById(R.id.textView_selfTest_count).setEnabled(true);
                    findViewById(R.id.editText_selfTest_count).setEnabled(true);
                    findViewById(R.id.button_selfTest_create).setEnabled(true);
                }
                else {
                    findViewById(R.id.textView_selfTest_size).setEnabled(false);
                    findViewById(R.id.editText_selfTest_size).setEnabled(false);
                    findViewById(R.id.textView_selfTest_sizeUnit).setEnabled(false);
                    findViewById(R.id.textView_selfTest_count).setEnabled(false);
                    findViewById(R.id.editText_selfTest_count).setEnabled(false);
                    findViewById(R.id.button_selfTest_create).setEnabled(false);
                }
            }
        });

        // 生成随机数文件
        Button btn_create_file = (Button) findViewById(R.id.button_selfTest_create);
        btn_create_file.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Toast.makeText(getApplicationContext(), "该功能未实现！", Toast.LENGTH_LONG).show();
                rand_file_size = Integer.parseInt(((EditText) findViewById(R.id.editText_selfTest_size)).getText().toString());
                rand_file_count = Integer.parseInt(((EditText) findViewById(R.id.editText_selfTest_count)).getText().toString());
                if (rand_file_size <= 0 || rand_file_size > MAX_RAND_FILE_SIZE) {
                    Toast.makeText(getApplicationContext(), "随机数文件大小错误！", Toast.LENGTH_LONG).show();
                    return;
                }
                if (rand_file_count <= 0 || rand_file_count > MAX_RAND_FILE_COUNT) {
                    Toast.makeText(getApplicationContext(), "随机数文件个数错误！", Toast.LENGTH_LONG).show();
                    return;
                }

                // request write file permissions if necessary
                if (ContextCompat.checkSelfPermission(SelfTestActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED) {
                    ActivityCompat.requestPermissions(SelfTestActivity.this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, FILE_REQUEST_CODE);
                }
                else {
                    onGenRandNumFiles();
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == FILE_REQUEST_CODE) {
            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) { //用户已授权
                    onGenRandNumFiles();
                }
            }
        }
    }

    // 生成随机数文件
    private void onGenRandNumFiles() {
        // make sure folder "aegis_rnd_files" is exist!
        String filePath = Environment.getExternalStorageDirectory().getPath() + "/aegis_rnd_files/";
        File path = new File(filePath);
        if (!path.exists()) {
            if (!path.mkdirs()) {
                Toast.makeText(getApplicationContext(), String.format("创建目录:%s 失败！",filePath), Toast.LENGTH_LONG).show();
                return;
            }
        }

        // create thread for rand number generating
        new RndThread(filePath, rand_file_size, rand_file_count, false, mHandler).start();
        findViewById(R.id.button_selfTest_create).setEnabled(false);
    }
}