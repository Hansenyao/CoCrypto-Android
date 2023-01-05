package com.aegis.cocrypto.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.aegis.cocrypto.sdk.CoCryptoLib;
import com.aegis.cocrypto.sdk.LibTest;

public class PerformanceTestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance_test);

        this.setTitle("性能测试");

        // 测试生成用户密钥对的性能
        final Button btn_keypair = (Button) findViewById(R.id.button_performanceTest_keyPair);
        btn_keypair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_times = 1000;
                LibTest.TestResult result = LibTest.gmPerformanceTestKeyPair(test_times);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：生成SM2协同密钥对");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalRound);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试协同签名的性能
        final Button btn_coSign = (Button) findViewById(R.id.button_performanceTest_coSign);
        btn_coSign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_times = 1000;
                LibTest.TestResult result = LibTest.gmPerformanceTestCoSign(test_times);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM2协同签名");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalRound);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试验证签名的性能
        final Button btn_verify = (Button) findViewById(R.id.button_performanceTest_verify);
        btn_verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_times = 1000;
                LibTest.TestResult result = LibTest.gmPerformanceTestVerify(test_times);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM2签名验证");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalRound);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试SM2加密算法性能
        final Button btn_sm2Encrypt = (Button) findViewById(R.id.button_performanceTest_Sm2Encrypt);
        btn_sm2Encrypt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_size = 128*1024*1024; // 128MB
                LibTest.TestResult result = LibTest.gmPerformanceTestSm2Encrypt(test_size);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM2加密算法");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalSize);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试SM3杂凑的性能
        final Button btn_sm3 = (Button) findViewById(R.id.button_performanceTest_sm3);
        btn_sm3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_size = 128*1024*1024; // 128MB
                LibTest.TestResult result = LibTest.gmPerformanceTestSm3(test_size);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM3数据杂凑");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalSize);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试SM4-ECB加密的性能
        final Button btn_sm4_ecb_enc = (Button) findViewById(R.id.button_performanceTest_sm4_ecb_encrypt);
        btn_sm4_ecb_enc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_size = 128*1024*1024; // 128MB
                LibTest.TestResult result = LibTest.gmPerformanceTestSm4(test_size, CoCryptoLib.SYMM_ALG.SM4_ECB, true);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM4-ECB加密");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalSize);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试SM4-CBC加密的性能
        final Button btn_sm4_cbc_enc = (Button) findViewById(R.id.button_performanceTest_sm4_cbc_encrypt);
        btn_sm4_cbc_enc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_size = 128*1024*1024; // 128MB
                LibTest.TestResult result = LibTest.gmPerformanceTestSm4(test_size, CoCryptoLib.SYMM_ALG.SM4_CBC, true);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM4-CBC加密");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalSize);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试SM4-ECB解密的性能
        final Button btn_sm4_ecb_dec = (Button) findViewById(R.id.button_performanceTest_sm4_ecb_decrypt);
        btn_sm4_ecb_dec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_size = 128*1024*1024; // 128MB
                LibTest.TestResult result = LibTest.gmPerformanceTestSm4(test_size, CoCryptoLib.SYMM_ALG.SM4_ECB, false);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM4-ECB解密");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalSize);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });

        // 测试SM4-CBC解密的性能
        final Button btn_sm4_cbc_cbc = (Button) findViewById(R.id.button_performanceTest_sm4_cbc_decrypt);
        btn_sm4_cbc_cbc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final int test_size = 128*1024*1024; // 128MB
                LibTest.TestResult result = LibTest.gmPerformanceTestSm4(test_size, CoCryptoLib.SYMM_ALG.SM4_CBC, false);
                ((TextView)findViewById(R.id.textView_performanceTest_info)).setText("测试项目：SM4-CBC解密");
                ((TextView)findViewById(R.id.textView_performanceTest_count)).setText(result.totalSize);
                ((TextView)findViewById(R.id.textView_performanceTest_time)).setText(result.totalTime);
                ((TextView)findViewById(R.id.textView_performanceTest_tps)).setText(result.tps_speed);
            }
        });
    }
}