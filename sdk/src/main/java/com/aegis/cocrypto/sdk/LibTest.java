package com.aegis.cocrypto.sdk;

import android.app.Application;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.function.ToLongBiFunction;

import com.aegis.cocrypto.sdk.cosign.*;
import com.aegis.cocrypto.sdk.utils.Tools;

public class LibTest {
    final static String sm3UserId = "1234567812345678";
    final static String svrCACert = "-----BEGIN CERTIFICATE-----\n" +
            "MIIBszCCAVegAwIBAgIIaeL+wBcKxnswDAYIKoEcz1UBg3UFADAuMQswCQYDVQQG\n" +
            "EwJDTjEOMAwGA1UECgwFTlJDQUMxDzANBgNVBAMMBlJPT1RDQTAeFw0xMjA3MTQw\n" +
            "MzExNTlaFw00MjA3MDcwMzExNTlaMC4xCzAJBgNVBAYTAkNOMQ4wDAYDVQQKDAVO\n" +
            "UkNBQzEPMA0GA1UEAwwGUk9PVENBMFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAE\n" +
            "MPCca6pmgcchsTf2UnBeL9rtp4nw+itk1Kzrmbnqo05lUwkwlWK+4OIrtFdAqnRT\n" +
            "V7Q9v1htkv42TsIutzd126NdMFswHwYDVR0jBBgwFoAUTDKxl9kzG8SmBcHG5Yti\n" +
            "W/CXdlgwDAYDVR0TBAUwAwEB/zALBgNVHQ8EBAMCAQYwHQYDVR0OBBYEFEwysZfZ\n" +
            "MxvEpgXBxuWLYlvwl3ZYMAwGCCqBHM9VAYN1BQADSAAwRQIgG1bSLeOXp3oB8H7b\n" +
            "53W+CKOPl2PknmWEq/lMhtn25HkCIQDaHDgWxWFtnCrBjH16/W3Ezn7/U/Vjo5xI\n" +
            "pDoiVhsLwg==\n" +
            "-----END CERTIFICATE-----\n" +
            "-----BEGIN CERTIFICATE-----\n" +
            "MIICpjCCAkqgAwIBAgIQHzXZGQVs5o0CLlHzinoINzAMBggqgRzPVQGDdQUAMC4x\n" +
            "CzAJBgNVBAYTAkNOMQ4wDAYDVQQKDAVOUkNBQzEPMA0GA1UEAwwGUk9PVENBMB4X\n" +
            "DTEzMTIyMTAyNDY0MVoXDTMzMTIxNjAyNDY0MVowUjELMAkGA1UEBhMCQ04xLzAt\n" +
            "BgNVBAoMJlpoZWppYW5nIERpZ2l0YWwgQ2VydGlmaWNhdGUgQXV0aG9yaXR5MRIw\n" +
            "EAYDVQQDDAlaSkNBIE9DQTEwWTATBgcqhkjOPQIBBggqgRzPVQGCLQNCAATp48tm\n" +
            "okIXIRCe6x9O5iaVViNlv1Yjwt1YbF9DpX63uSuuq2BioZhy+SWwNdXIYroR4zAV\n" +
            "DQoPMSzrFJ1SmEyfo4IBIjCCAR4wHwYDVR0jBBgwFoAUTDKxl9kzG8SmBcHG5Yti\n" +
            "W/CXdlgwDwYDVR0TAQH/BAUwAwEB/zCBugYDVR0fBIGyMIGvMEGgP6A9pDswOTEL\n" +
            "MAkGA1UEBhMCQ04xDjAMBgNVBAoMBU5SQ0FDMQwwCgYDVQQLDANBUkwxDDAKBgNV\n" +
            "BAMMA2FybDAqoCigJoYkaHR0cDovL3d3dy5yb290Y2EuZ292LmNuL2FybC9hcmwu\n" +
            "Y3JsMD6gPKA6hjhsZGFwOi8vbGRhcC5yb290Y2EuZ292LmNuOjM4OS9DTj1hcmws\n" +
            "T1U9QVJMLE89TlJDQUMsQz1DTjAOBgNVHQ8BAf8EBAMCAQYwHQYDVR0OBBYEFKfT\n" +
            "sSSQIB09tFTuSzcoUpGuLGoiMAwGCCqBHM9VAYN1BQADSAAwRQIhAJLutfL7dLEb\n" +
            "M7EP0QCwN5g0WMLBI/MG5He9N6oREaYZAiAbWypQB34bhGNSqUQs+RQIYpct4yN5\n" +
            "UIufisb9BHWQIQ==\n" +
            "-----END CERTIFICATE-----";
    final static String codeSignCert = "MIIEIjCCA8agAwIBAgIIdMEAmQKFebgwDAYIKoEcz1UBg3UFADBSMQsw" +
            "CQYDVQQGEwJDTjEvMC0GA1UECgwmWmhlamlhbmcgRGlnaXRhbCBDZXJ0aWZpY2F0ZSBBdXRob3JpdHkxEjA" +
            "QBgNVBAMMCVpKQ0EgT0NBMTAeFw0yMjAzMjQwMjIzMTRaFw0yMzAzMjQwMjIzMTRaMFwxCzAJBgNVBAYTAk" +
            "NOMQswCQYDVQQIDAJ6ajELMAkGA1UEBwwCaHoxMzAxBgNVBAMMKuadreW3nuWkqeiwt+S/oeaBr+enkeaKg" +
            "OaciemZkOWFrOWPuOa1i+ivlTBZMBMGByqGSM49AgEGCCqBHM9VAYItA0IABF36G6Hpz0sNg3F65ti3PMzX" +
            "0K2xTa+412prD7sXVKFpku9UYipMQRG90epQbgPiTaOUIqHqxVDTXm7kAaP6ytKjggJ4MIICdDAMBgNVHRM" +
            "EBTADAQEAMB0GA1UdJQQWMBQGCCsGAQUFBwMCBggrBgEFBQcDBDAOBgNVHQ8BAf8EBAMCAMAwagYDVR0gBG" +
            "MwYTBfBgkqgRyG7z0BAQEwUjBQBggrBgEFBQcCARZEaHR0cHM6Ly93d3cuempjYS5jb20uY24vd2ViL3dlY" +
            "nMvZG93bmxvYWRzL290aGVyL0NQJkNQUy9aSkNBX2NwMS5wZGYwEQYJYIZIAYb4QgEBBAQDAgCAMB0GByqB" +
            "HIbvPQUEEjkxMzMwMTA4NzQ1ODMwNjA3NzAfBgNVHSMEGDAWgBSn07EkkCAdPbRU7ks3KFKRrixqIjCBsQY" +
            "DVR0fBIGpMIGmMIGjoIGgoIGdhoGabGRhcDovL2xkYXAuempjYS5jb20uY24vQ049WkpDQSBPQ0ExZ3JvdX" +
            "A0MjMwLENOPVpKQ0EgT0NBMSwgT1U9Q1JMRGlzdHJpYnV0ZVBvaW50cywgbz16amNhP2NlcnRpZmljYXRlU" +
            "mV2b2NhdGlvbkxpc3Q/YmFzZT9vYmplY3RjbGFzcz1jUkxEaXN0cmlidXRpb25Qb2ludDCBogYIKwYBBQUH" +
            "AQEEgZUwgZIwgY8GCCsGAQUFBzAChoGCbGRhcDovL2xkYXAuempjYS5jb20uY24vQ049WkpDQSBPQ0ExLEN" +
            "OPVpKQ0EgT0NBMSwgT1U9Y0FDZXJ0aWZpY2F0ZXMsIG89empjYT9jQUNlcnRpZmljYXRlP2Jhc2U/b2JqZW" +
            "N0Q2xhc3M9Y2VydGlmaWNhdGlvbkF1dGhvcml0eTAdBgNVHQ4EFgQUrqdvLOur2AckIJSicZtmZOXPz+MwD" +
            "AYIKoEcz1UBg3UFAANIADBFAiAlGmtZeTvN3FS/SWQqf1ICZf8ZiEeT4gKAQzGuSoa0FAIhAPfJurJi+Tdc" +
            "gjf5toDLz9C4iKvh8teiaWrHsTxx9I1f";
    public final static int TEST_ROUND = 3;

    public static class TestResult {
        public String totalRound;
        public String totalTime;
        public String totalSize;
        public String tps_speed;
        public TestResult(){};
    }

    /**
     *  随机数自检函数-使用扑克检测法对随机数进行自检
     *
     *  返回：
     *      当计算的显著性水平alpha >= 0.01时返回1，否则返回0。
     *
     * */
    public static boolean selfTestForRand() {
        final int M = 2;
        final int RND_SIZE = 32;    // 256bits
        RandGenerator randGenerator = new RandGenerator();

        try {
            // 初始化随机数发生器
            randGenerator.initialize("selfTestForRand", SensorMngr.getInstance());

            // 采集随机数
            byte[] rnd = randGenerator.genRand(RND_SIZE, "selfTestForRand");

            // 采用poker检测
            return CoCrypto.jni.random_poker_detect(rnd, M);
        }
        catch (CryptoException e) {
            e.printStackTrace();
            return false;
        }
        catch (JNIException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     *  完整性校验函数，验证整个软件包的代码签名
     *  验证证书使用全局静态变量codeSignCert预置
     *
     *  selfFileName：待验签的二进制文件名
     *  signFileName：签名文件，内容为sm3WithSM2算法的签名值，DER编码的Base64字符串
     *
     *  返回：验证它通过返回true，否则返回false。
     * */
    public static boolean codeSignTest(String selfFileName, String signFileName) throws IOException {
        long x509Ctx = 0;
        long mdCtx = 0;
        RandomAccessFile selfFile = null;
        RandomAccessFile signFile = null;
        try {
            // get public key from code sign certificate
            byte[] x509 = Base64.getDecoder().decode(codeSignCert);
            x509Ctx = CoCrypto.jni.x509_decode(x509);
            byte[] pubKey = CoCrypto.jni.x509_get_pubkey(x509Ctx);
            CoCrypto.jni.x509_free(x509Ctx);

            // initialize md
            mdCtx = CoCrypto.jni.digest_init(CoCryptoLib.DIGEST_ALG.SM3.getVal(), pubKey, sm3UserId.getBytes());

            // read signature size
            signFile = new RandomAccessFile(signFileName,"r");
            long signSize = signFile.length();
            if (signSize < 0x70 || signSize > 0x74) { //DER sign size
                return false;
            }

            // read signature
            byte[] fileSign = new byte[(int)signSize];
            signFile.read(fileSign);

            // read file content, and do SM3 with it
            selfFile = new RandomAccessFile(selfFileName,"r");
            long readSize = 0;
            long fileSize = selfFile.length();
            while(readSize < fileSize) {
                byte[] data = null;
                long leftSize = fileSize - readSize;
                if (leftSize > 1024) {
                    data = new byte[1024];
                    selfFile.read(data);
                    readSize += 1024;
                }
                else {
                    data = new byte[(int)leftSize];
                    selfFile.read(data);
                    readSize += leftSize;
                }
                CoCrypto.jni.digest_update(mdCtx, data);
            }
            byte[] md = CoCrypto.jni.digest_finish(mdCtx);
            CoCrypto.jni.digest_ctx_free(mdCtx);
            selfFile.close();

            // verify signature
            return CoCrypto.jni.sm2_verify_sign(pubKey, md, fileSign);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        finally {
            if (selfFile != null) {
                selfFile.close();
            }
            CoCrypto.jni.x509_free(x509Ctx);
            CoCrypto.jni.digest_ctx_free(mdCtx);
        }
        return false;
    }

    /**
     *  SM2协同签名算法正确性测试
     * */
    public static boolean selfTestForSM2CoSign() {
        // 预置参数
        final String pubkey_hex = "7C5299852C8EBD92358C2D2C5556F8A361511C3CC610405F44C87C4D990F4D58" +
                "BC824CF58C9AA1784B7CC127FC8A85AFAFE9329F2694E044E4C88774AD38A782";
        final String prikey_clt_hex = "ABCCD2C60ADD602C5170D64F195DB4A9DDD9FE6B04D693B9E751CBFEFDA25F92";
        final String prikey_svr_hex = "3AE31278A957EC80B4E83C0E1232738205DE83001F8B2FB56D287BB51F35F344";
        final String md_hex = "1EC39CA0FDC96A2F57E8B2AF0B93DF343455526287619B316CA515158697388F";
        final String sig_hex = "B468A92795859EC8555C93FBA7F4F27EE1ED75127DC772DDF06CFA2C3A55E63DC30" +
                "8FACCF34E26BAE36280560BE30551EEB2D5BDB5071CA076CC33F7CB6B3C59";
        //
        byte[] pubkey = Tools.hexToBytes(pubkey_hex);
        byte[] d1 = Tools.hexToBytes(prikey_clt_hex);
        byte[] d2 = Tools.hexToBytes(prikey_svr_hex);
        byte[] md = Tools.hexToBytes(md_hex);
        byte[] sig = Tools.hexToBytes(sig_hex);
        //
        byte[] P = new byte[65];
        byte[] r = new byte[32];
        byte[] s = new byte[32];
        P[0] = 0x04;
        System.arraycopy(pubkey, 0, P, 1, 64);
        System.arraycopy(sig, 0, r, 0, 32);
        System.arraycopy(sig, 32, s, 0, 32);

        try {
            // 验证签名算法的正确性
            byte[] sig_der = CoCrypto.jni.sm2_sign_encode(r, s);
            boolean pass = CoCrypto.jni.sm2_verify_sign(P, md, sig_der);
            if (!pass) {
                System.out.println("SM2验签算法测试失败！");
                return false;
            }

            // 使用私钥分量进行协同签名
            Sm2CoSignInitResult initResult = CoCrypto.jni.sm2_cosign_calc_Q1();
            Sm2CoSignCalcResult calcResult = CoCrypto.jni.sm2_cosign_calc_r(d2, initResult.Q1, md);
            byte[] sig_s = CoCrypto.jni.sm2_cosign_calc_s(d1, initResult.k1, calcResult.r, calcResult.s2, calcResult.s3);

            // 验证签名结果，通过则说明协同签名算法测试通过
            sig_der = CoCrypto.jni.sm2_sign_encode(calcResult.r, sig_s);
            pass = CoCrypto.jni.sm2_verify_sign(P, md, sig_der);
            if (!pass) {
                System.out.println("SM2签名算法测试失败！");
                return false;
            }
            return true;
        }
        catch (JNIException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     *  SM2验签算法正确性测试
     * */
    public static boolean selfTestForSM2Verify() {
        // 预置参数
        final String pubkey_whole_hex = "EF629FED0E2F8F1F78A75F832AC9523F868FB54B8A2BA117AC54A8983846ED9B" +
                "D2A3E746C933B4F3E34E6BE3EBC62ECA9E50151CBF2E0E797A85AC31478DF9A1";
        final String prikey_whole_hex = "A47CC5DA689BE096B8EFF58D290E03D8756FE3366D55A72DF9F28323CBA579CC";
        final String md_whole_hex = "ED992922DA41B33D9013D7335720382AABE30D4461B1B537B98DFAE7C3F097A4";
        final String sig_whole_hex = "AC16CCEE2BA62609B554CE7F8440DE4DD6E6A9CF2346B0B855521803F1917F6B"+
                "61E34C64C68F0B10351E0C37391AA23A0AF7A4CEFEAD489AF4A438A31204182A";
        //
        byte[] pubkey = Tools.hexToBytes(pubkey_whole_hex);
        byte[] prikey = Tools.hexToBytes(prikey_whole_hex);
        byte[] md = Tools.hexToBytes(md_whole_hex);
        byte[] sig = Tools.hexToBytes(sig_whole_hex);
        //
        byte[] P = new byte[65];
        byte[] r = new byte[32];
        byte[] s = new byte[32];
        P[0] = 0x04;
        System.arraycopy(pubkey, 0, P, 1, 64);
        System.arraycopy(sig, 0, r, 0, 32);
        System.arraycopy(sig, 32, s, 0, 32);

        try {
            // 验证签名算法的正确性
            byte[] sig_der = CoCrypto.jni.sm2_sign_encode(r, s);
            boolean pass = CoCrypto.jni.sm2_verify_sign(P, md, sig_der);
            if (!pass) {
                System.out.println("SM2验签算法测试失败！");
                return false;
            }

            return true;
        }
        catch (JNIException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     *  SM2加密算法正确性测试
     * */
    public static boolean selfTestForSM2Encrypt() {
        // 预置参数
        final String pubkey_hex = "C65997BCA59BB03B14CC50E43712743EEF80D75EA0A20363F9610928B5BD7BE8" +
                "DF6ED328A28107A5F6BE1A572796423F2E99FF954679D52FFAE2A659992523AC";
        final String prikey_hex = "C74B626C5959F2842F501E0EBD7930D72A8898D0F6AD62DAE0C3BAF96DE533A2";
        final String data_hex = "8EA6E0A7D1B099743D49BEAA5DCDA896";
        final String cip_hex = "EEFCB29B2D265267A2DCA1EF1C53A42C57C705249D3E30BDB2BE88844ABF830A" +
                "4EDD3D33E844D09B000248355DF772F3C11417DF34406D67ACA5831269C94776" +
                "823B73EA4F658AC296E5602CA9ECCC8D25E9D752682CF5F088D356C09039D40E" +
                "A50FA92797B51007756462850C2E45ED";
        //
        byte[] pubkey = Tools.hexToBytes(pubkey_hex);
        byte[] prikey = Tools.hexToBytes(prikey_hex);
        byte[] data = Tools.hexToBytes(data_hex);
        byte[] cip = Tools.hexToBytes(cip_hex);
        //
        byte[] P = new byte[65];
        P[0] = 0x04;
        System.arraycopy(pubkey, 0, P, 1, 64);

        try {
            // 验证解密算法的正确性
            byte[] decrypted1 = CoCrypto.jni.sm2_ext_prikey_decrypt(prikey, cip, false);
            if (!Arrays.equals(decrypted1, data)) {
                System.out.println("SM2解密算法测试失败！");
                return false;
            }

            // 验证加密算法
            byte[] encrypted = CoCrypto.jni.sm2_pubkey_encrypt(P, data, false);
            byte[] decrypted2 = CoCrypto.jni.sm2_ext_prikey_decrypt(prikey, encrypted, false);
            if (!Arrays.equals(decrypted2, data)) {
                System.out.println("SM2加密算法测试失败！");
                return false;
            }

            return true;
        }
        catch (JNIException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     *  SM3算法正确性测试
     * */
    public static boolean selfTestForSM3() {
        // 预置参数
        final int TEST_CNT = 3;
        final String test_data[] = {"0101010101010101010101010101010101010101",
                        "3131313131313131313131313131313131313131313131313131313131313131",
                        "6162636461626364616263646162636461626364616263646162636461626364" +
                        "6162636461626364616263646162636461626364616263646162636461626364"};
        final String test_md[] = {"CE72129552795E3AF13E8DE284DB33B1A70267EDC4DF40A69D7B276E1F9FC881",
                        "0576F7381BB249D3CFE69981CAF1EC8E82BCA0F0976F8A60A97657ECBD3699C4",
                        "DEBE9FF92275B8A138604889C18E5A4D6FDB70E5387E5765293DCBA39C0C5732"};

        try {
            for (int i = 0; i < TEST_CNT; i++) {
                // SM3运算
                byte[] data = Tools.hexToBytes(test_data[i]);
                byte[] std_md = Tools.hexToBytes(test_md[i]);
                long ctx = CoCrypto.jni.digest_init(CoCryptoLib.DIGEST_ALG.SM3.getVal(), null, null);
                CoCrypto.jni.digest_update(ctx, data);
                byte[] md = CoCrypto.jni.digest_finish(ctx);
                CoCrypto.jni.digest_ctx_free(ctx);

                // 对比已知的结果
                if (!Arrays.equals(md, std_md)) {
                    System.out.println("SM3签名算法测试失败！");
                    System.out.println("预置原文：" + test_data[i]);
                    System.out.println("预置结果：" + test_md[i]);
                    System.out.println("计算结果：" + Tools.bytesToHex(md));
                    return false;
                }
            }
            return true;
        }
        catch (JNIException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     *  SM4-ECB算法正确性测试
     * */
    public static boolean selfTestForSM4_ECB() {
        final String key_hex = "84D40A4A904819E27C075C5D6E2BA2A7";
        final String data_hex = "31313131313131313131313131313131";
        final String c_ecb_hex = "40E795AED2374BBA495DFC7C7ADD56AC";
        //
        byte[] key = Tools.hexToBytes(key_hex);
        byte[] plain = Tools.hexToBytes(data_hex);
        byte[] std_cipher = Tools.hexToBytes(c_ecb_hex);
        try {
            // SM4-ECB加密
            long symm_ctx = CoCrypto.jni.symm_init(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(), true,
                    key, null, CoCryptoLib.SYMM_PADDING.NONE.getVal() );
            byte[] cipher1 = CoCrypto.jni.symm_update(symm_ctx, plain);
            byte[] cipher2 = CoCrypto.jni.symm_finish(symm_ctx);
            CoCrypto.jni.symm_ctx_free(symm_ctx);
            byte[] cipher = new byte[cipher1.length + cipher2.length];
            System.arraycopy(cipher1, 0, cipher, 0, cipher1.length);
            System.arraycopy(cipher2, 0, cipher, cipher1.length, cipher2.length);

            // 对比加密结果，如果与预置的密文不一致则判定加密算法测试失败
            if (!Arrays.equals(cipher, std_cipher)) {
                System.out.println("SM4-ECB加密算法测试失败！");
                System.out.println("预置密钥：" + key_hex);
                System.out.println("预置原文：" + data_hex);
                System.out.println("预置密文：" + c_ecb_hex);
                System.out.println("加密结果：" + Tools.bytesToHex(cipher));
                return false;
            }

            // SM4-ECB解密
            symm_ctx = CoCrypto.jni.symm_init(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(), false,
                    key, null, CoCryptoLib.SYMM_PADDING.NONE.getVal() );
            byte[] decrypt1 = CoCrypto.jni.symm_update(symm_ctx, std_cipher);
            byte[] decrypt2 = CoCrypto.jni.symm_finish(symm_ctx);
            CoCrypto.jni.symm_ctx_free(symm_ctx);
            byte[] decrypt = new byte[decrypt1.length + decrypt2.length];
            System.arraycopy(decrypt1, 0, decrypt, 0, decrypt1.length);
            System.arraycopy(decrypt2, 0, decrypt, decrypt1.length, decrypt2.length);

            // 对比解密结果，如果与预置的明文不一致则判定加密算法测试失败
            if (!Arrays.equals(decrypt, plain)) {
                System.out.println("SM4-ECB解密算法测试失败！");
                System.out.println("预置密钥：" + key_hex);
                System.out.println("预置密文：" + c_ecb_hex);
                System.out.println("预置原文：" + data_hex);
                System.out.println("解密结果：" + Tools.bytesToHex(decrypt));
                return false;
            }

            return true;
        }
        catch (JNIException e) {
            e.printStackTrace();
            return false;
        }
    }
    /**
     *  SM4-CBC算法正确性测试
     * */
    public static boolean selfTestForSM4_CBC() {
        final String key_hex = "84D40A4A904819E27C075C5D6E2BA2A7";
        final String iv_hex = "8A4E3616856BDB339B3F364EDB3D3F65";
        final String data_hex = "31313131313131313131313131313131";
        final String c_ecb_hex = "6C6247037E33C6D019BEAB225942038B";
        //
        byte[] key = Tools.hexToBytes(key_hex);
        byte[] iv = Tools.hexToBytes(iv_hex);
        byte[] plain = Tools.hexToBytes(data_hex);
        byte[] std_cipher = Tools.hexToBytes(c_ecb_hex);
        try {
            // SM4-CBC加密
            long symm_ctx = CoCrypto.jni.symm_init(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(), true,
                    key, iv, CoCryptoLib.SYMM_PADDING.NONE.getVal() );
            byte[] cipher1 = CoCrypto.jni.symm_update(symm_ctx, plain);
            byte[] cipher2 = CoCrypto.jni.symm_finish(symm_ctx);
            CoCrypto.jni.symm_ctx_free(symm_ctx);
            byte[] cipher = new byte[cipher1.length + cipher2.length];
            System.arraycopy(cipher1, 0, cipher, 0, cipher1.length);
            System.arraycopy(cipher2, 0, cipher, cipher1.length, cipher2.length);

            // 对比加密结果，如果与预置的密文不一致则判定加密算法测试失败
            if (!Arrays.equals(cipher, std_cipher)) {
                System.out.println("SM4-CBC加密算法测试失败！");
                System.out.println("预置密钥：" + key_hex);
                System.out.println("预置IV：" + iv_hex);
                System.out.println("预置原文：" + data_hex);
                System.out.println("预置密文：" + c_ecb_hex);
                System.out.println("加密结果：" + Tools.bytesToHex(cipher));
                return false;
            }

            // SM4-CBC解密
            symm_ctx = CoCrypto.jni.symm_init(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(), false,
                    key, iv, CoCryptoLib.SYMM_PADDING.NONE.getVal() );
            byte[] decrypt1 = CoCrypto.jni.symm_update(symm_ctx, std_cipher);
            byte[] decrypt2 = CoCrypto.jni.symm_finish(symm_ctx);
            CoCrypto.jni.symm_ctx_free(symm_ctx);
            byte[] decrypt = new byte[decrypt1.length + decrypt2.length];
            System.arraycopy(decrypt1, 0, decrypt, 0, decrypt1.length);
            System.arraycopy(decrypt2, 0, decrypt, decrypt1.length, decrypt2.length);

            // 对比解密结果，如果与预置的明文不一致则判定加密算法测试失败
            if (!Arrays.equals(decrypt, plain)) {
                System.out.println("SM4-CBC解密算法测试失败！");
                System.out.println("预置密钥：" + key_hex);
                System.out.println("预置IV：" + iv_hex);
                System.out.println("预置密文：" + c_ecb_hex);
                System.out.println("预置原文：" + data_hex);
                System.out.println("解密结果：" + Tools.bytesToHex(decrypt));
                return false;
            }

            return true;
        }
        catch (JNIException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     *  SM2完整密钥对生成测试
     * */
    public static void gmTestSm2KeyPair() {
        final int GRP_CNT = 10;
        final byte[] md = {0};
        byte[] pubKey = new byte[64];

        System.out.println("/******************SM2算法密钥对生成***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成完整的SM2密钥对
            Sm2Keypair sm2Keypair = CoCrypto.jni.gen_sm2_keypair();

            // 测试配对性
            byte[] sig_der = CoCrypto.jni.sm2_ext_prikey_sign(sm2Keypair.d, md);
            boolean pass = CoCrypto.jni.sm2_verify_sign(sm2Keypair.P, md, sig_der);
            if (!pass) {
                System.out.println("SM2密钥对配对性测试失败！");
                return;
            }

            // 输出结果
            Arrays.fill(pubKey, (byte) 0);
            System.arraycopy(sm2Keypair.P, 1, pubKey, 0, sm2Keypair.P.length - 1);
            System.out.println("公钥= " + Tools.bytesToHex(pubKey));
            System.out.println("私钥= " + Tools.bytesToHex(sm2Keypair.d));
        }
        System.out.println("/******************SM2算法密钥对生成***************/\n");
    }
    /**
     *  SM2完整签名测试-未处理
     * */
    public static void gmTestSm2SignData()
    {
        final int GRP_CNT = 10;
        final int[] DATA_SIZE = {0x10, 0x20, 0x30, 0x40, 0x50, 0x10, 0x20, 0x30, 0x40, 0x50};
        byte[] pubKey = new byte[64];
        byte[] priKey = new byte[32];
        byte[] sig = new byte[64];

        System.out.println("/******************SM2算法完整签名-未处理***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数作为输入的明文数据和签名过程中的userID
            byte[]data = CoCrypto.jni.gen_random(DATA_SIZE[i]);
            byte[]userID = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // 生成密钥对
            Sm2Keypair sm2Keypair = CoCrypto.jni.gen_sm2_keypair();

            // 对原文数据进行杂凑
            byte[] md = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), data, sm2Keypair.P, userID);

            // 私钥签名
            byte[] sig_der = CoCrypto.jni.sm2_ext_prikey_sign(sm2Keypair.d, md);
            Sm2SigResult sm2Sig = CoCrypto.jni.sm2_sign_decode(sig_der);

            // 验证签名-对数据进行自检
            boolean pass = CoCrypto.jni.sm2_verify_sign(sm2Keypair.P, md, sig_der);
            if (!pass) {
                System.out.println("验签失败！！！i: " + i);
                System.out.println("P: " + Tools.bytesToHex(sm2Keypair.P));
                System.out.println("d: " + Tools.bytesToHex(sm2Keypair.d));
                System.out.println("userID: " + Tools.bytesToHex(userID));
                System.out.println("e: " + Tools.bytesToHex(md));
                return;
            }

            // 输出测试数据
            Arrays.fill(pubKey, (byte) 0);
            Arrays.fill(priKey, (byte) 0);
            Arrays.fill(sig, (byte) 0);
            System.arraycopy(sm2Keypair.P, 1, pubKey, 0, sm2Keypair.P.length - 1);
            System.arraycopy(sm2Keypair.d, 0, priKey, 32 - sm2Keypair.d.length, sm2Keypair.d.length);
            System.arraycopy(sm2Sig.r, 0, sig, 32 - sm2Sig.r.length, sm2Sig.r.length);
            System.arraycopy(sm2Sig.s, 0, sig, 32 + (32 - sm2Sig.s.length), sm2Sig.s.length);
            //
            System.out.println("公钥= " + Tools.bytesToHex(pubKey));
            System.out.println("私钥= " + Tools.bytesToHex(priKey));
            System.out.println("签名者ID= " + Tools.bytesToHex(userID));
            System.out.println(String.format("签名数据长度= %08X", data.length));
            System.out.println("签名数据= " + Tools.bytesToHex(data));
            System.out.println("签名结果= " + Tools.bytesToHex(sig));
            System.out.println("");
        }
        System.out.println("/******************SM2算法完整签名-未处理***************/\n");
    }
    /**
     *  SM2完整签名测试-处理后
     * */
    public static void gmTestSm2SignDigest()
    {
        final int GRP_CNT = 10;
        byte[] pubKey = new byte[64];
        byte[] priKey = new byte[32];
        byte[] sig = new byte[64];

        System.out.println("/******************SM2算法完整签名-处理后***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数作为输入的杂凑数据
            byte[]md = CoCrypto.jni.gen_random(32);

            // 生成密钥对
            Sm2Keypair sm2Keypair = CoCrypto.jni.gen_sm2_keypair();

            // 私钥签名
            byte[] sig_der = CoCrypto.jni.sm2_ext_prikey_sign(sm2Keypair.d, md);
            Sm2SigResult sm2Sig = CoCrypto.jni.sm2_sign_decode(sig_der);

            // 验证签名-对数据进行自检
            boolean pass = CoCrypto.jni.sm2_verify_sign(sm2Keypair.P, md, sig_der);
            if (!pass) {
                System.out.println("验签失败！！！i: " + i);
                System.out.println("P: " + Tools.bytesToHex(sm2Keypair.P));
                System.out.println("d: " + Tools.bytesToHex(sm2Keypair.d));
                System.out.println("e: " + Tools.bytesToHex(md));
                return;
            }

            // 输出测试数据
            Arrays.fill(pubKey, (byte) 0);
            Arrays.fill(priKey, (byte) 0);
            Arrays.fill(sig, (byte) 0);
            System.arraycopy(sm2Keypair.P, 1, pubKey, 0, sm2Keypair.P.length - 1);
            System.arraycopy(sm2Keypair.d, 0, priKey, 32 - sm2Keypair.d.length, sm2Keypair.d.length);
            System.arraycopy(sm2Sig.r, 0, sig, 32 - sm2Sig.r.length, sm2Sig.r.length);
            System.arraycopy(sm2Sig.s, 0, sig, 32 + (32 - sm2Sig.s.length), sm2Sig.s.length);
            //
            System.out.println("公钥= " + Tools.bytesToHex(pubKey));
            System.out.println("私钥= " + Tools.bytesToHex(priKey));
            System.out.println("签名数据e= " + Tools.bytesToHex(md));
            System.out.println("签名结果= " + Tools.bytesToHex(sig));
            System.out.println("");
        }
        System.out.println("/******************SM2算法完整签名-处理后***************/\n");
    }

    /**
     *  SM2完整密钥对生成测试
     * */
    public static void gmTestSm2CoKeyPair() {
        final int GRP_CNT = 10;
        byte[] pubKey = new byte[64];
        byte[] cltKey = new byte[32];
        byte[] svrKey = new byte[32];

        System.out.println("/******************SM2算法协同密钥对生成***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            byte[] d1 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P1 = CoCrypto.jni.calc_sm2_pubkey_P1(d1);
            //
            byte[] d2 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P = CoCrypto.jni.calc_sm2_pubkey_P(d2, P1);
            //
            Arrays.fill(pubKey, (byte) 0);
            Arrays.fill(cltKey, (byte) 0);
            Arrays.fill(svrKey, (byte) 0);
            System.arraycopy(P, 1, pubKey, 0, P.length - 1);
            System.arraycopy(d1, 0, cltKey, 32 - d1.length, d1.length);
            System.arraycopy(d2, 0, svrKey, 32 - d2.length, d2.length);
            //
            System.out.println("公钥= " + Tools.bytesToHex(pubKey));
            System.out.println("私钥分量d1= " + Tools.bytesToHex(cltKey));
            System.out.println("私钥分量d2= " + Tools.bytesToHex(svrKey));
        }
        System.out.println("/******************SM2算法协同密钥对生成***************/\n");
    }

    /**
     *  SM2协同签名测试-未处理
     * */
    public static void gmTestSm2CoSignData()
    {
        final int GRP_CNT = 10;
        final int[] DATA_SIZE = {0x10, 0x20, 0x30, 0x40, 0x50, 0x10, 0x20, 0x30, 0x40, 0x50};
        byte[] pubKey = new byte[64];
        byte[] cltKey = new byte[32];
        byte[] svrKey = new byte[32];
        byte[] sig = new byte[64];

        System.out.println("/******************SM2算法协同签名-未处理***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数作为输入的明文数据和签名过程中的userID
            byte[]data = CoCrypto.jni.gen_random(DATA_SIZE[i]);
            byte[]userID = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // 生成密钥对
            byte[] d1 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P1 = CoCrypto.jni.calc_sm2_pubkey_P1(d1);
            byte[] d2 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P = CoCrypto.jni.calc_sm2_pubkey_P(d2, P1);

            // 对原文数据进行杂凑
            byte[] md = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), data, P, userID);

            // 协同签名
            Sm2CoSignInitResult step1 = CoCrypto.jni.sm2_cosign_calc_Q1();
            Sm2CoSignCalcResult step2 = CoCrypto.jni.sm2_cosign_calc_r(d2, step1.Q1, md);
            byte[] s = CoCrypto.jni.sm2_cosign_calc_s(d1, step1.k1, step2.r, step2.s2, step2.s3);

            // 验证签名-对数据进行自检
            byte[] der_sig = CoCrypto.jni.sm2_sign_encode(step2.r, s);
            boolean pass = CoCrypto.jni.sm2_verify_sign(P, md, der_sig);
            if (!pass) {
                System.out.println("验签失败！！！i: " + i);
                System.out.println("P: " + Tools.bytesToHex(P));
                System.out.println("d1: " + Tools.bytesToHex(d1));
                System.out.println("d2: " + Tools.bytesToHex(d2));
                System.out.println("userID: " + Tools.bytesToHex(userID));
                System.out.println("e: " + Tools.bytesToHex(md));
                return;
            }

            // 输出测试数据
            Arrays.fill(pubKey, (byte) 0);
            Arrays.fill(cltKey, (byte) 0);
            Arrays.fill(svrKey, (byte) 0);
            Arrays.fill(sig, (byte) 0);
            System.arraycopy(P, 1, pubKey, 0, P.length - 1);
            System.arraycopy(d1, 0, cltKey, 32 - d1.length, d1.length);
            System.arraycopy(d2, 0, svrKey, 32 - d2.length, d2.length);
            System.arraycopy(step2.r, 0, sig, 32 - step2.r.length, step2.r.length);
            System.arraycopy(s, 0, sig, 32 + (32 - s.length), s.length);
            //
            System.out.println("公钥= " + Tools.bytesToHex(pubKey));
            System.out.println("私钥分量d1= " + Tools.bytesToHex(cltKey));
            System.out.println("私钥分量d2= " + Tools.bytesToHex(svrKey));
            System.out.println("签名者ID= " + Tools.bytesToHex(userID));
            System.out.println(String.format("签名数据长度= %08X", data.length));
            System.out.println("签名数据= " + Tools.bytesToHex(data));
            System.out.println("签名结果= " + Tools.bytesToHex(sig));
            System.out.println("");
        }
        System.out.println("/******************SM2算法协同签名-未处理***************/\n");
    }

    /**
     *  SM2协同签名测试-处理后
     * */
    public static void gmTestSm2CoSignDigest()
    {
        final int GRP_CNT = 10;
        byte[] pubKey = new byte[64];
        byte[] cltKey = new byte[32];
        byte[] svrKey = new byte[32];
        byte[] sig = new byte[64];

        System.out.println("/******************SM2算法协同签名-处理后***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数作为待签名的杂凑
            byte[]md = CoCrypto.jni.gen_random(32);

            // 生成密钥对
            byte[] d1 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P1 = CoCrypto.jni.calc_sm2_pubkey_P1(d1);
            byte[] d2 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P = CoCrypto.jni.calc_sm2_pubkey_P(d2, P1);

            // 协同签名
            Sm2CoSignInitResult step1 = CoCrypto.jni.sm2_cosign_calc_Q1();
            Sm2CoSignCalcResult step2 = CoCrypto.jni.sm2_cosign_calc_r(d2, step1.Q1, md);
            byte[] s = CoCrypto.jni.sm2_cosign_calc_s(d1, step1.k1, step2.r, step2.s2, step2.s3);

            // 验证签名-对数据进行自检
            byte[] der_sig = CoCrypto.jni.sm2_sign_encode(step2.r, s);
            boolean pass = CoCrypto.jni.sm2_verify_sign(P, md, der_sig);
            if (!pass) {
                System.out.println("验签失败！！！i: " + i);
                System.out.println("P: " + Tools.bytesToHex(P));
                System.out.println("d1: " + Tools.bytesToHex(d1));
                System.out.println("d2: " + Tools.bytesToHex(d2));
                System.out.println("e: " + Tools.bytesToHex(md));
                return;
            }

            // 输出测试数据
            Arrays.fill(pubKey, (byte) 0);
            Arrays.fill(cltKey, (byte) 0);
            Arrays.fill(svrKey, (byte) 0);
            Arrays.fill(sig, (byte) 0);
            System.arraycopy(P, 1, pubKey, 0, P.length - 1);
            System.arraycopy(d1, 0, cltKey, 32 - d1.length, d1.length);
            System.arraycopy(d2, 0, svrKey, 32 - d2.length, d2.length);
            System.arraycopy(step2.r, 0, sig, 32 - step2.r.length, step2.r.length);
            System.arraycopy(s, 0, sig, 32 + (32 - s.length), s.length);
            //
            System.out.println("公钥= " + Tools.bytesToHex(pubKey));
            System.out.println("私钥分量d1= " + Tools.bytesToHex(cltKey));
            System.out.println("私钥分量d2= " + Tools.bytesToHex(svrKey));
            System.out.println("签名数据e= " + Tools.bytesToHex(md));
            System.out.println("签名结果= " + Tools.bytesToHex(sig));
            System.out.println("");
        }
        System.out.println("/******************SM2算法协同签名-处理后***************/\n");
    }

    /**
     *  SM4加密算法测试
     * */
    public static void gmTestSm4Encrypt()
    {
        final int GRP_CNT = 10;
        final int[] DATA_SIZE = {0x10, 0x20, 0x30, 0x40, 0x50, 0x10, 0x20, 0x30, 0x40, 0x50};

        // for ECB
        System.out.println("/******************SM4-ECB算法-加密***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数，作为密钥Key和原文数据
            byte[] key = CoCrypto.jni.gen_random(16);
            byte[] data = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // SM4-ECB加密
            byte[] cipher = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(), key,null,0, data);

            // 通过解密验证数据的正确性
            byte[] decrypted = CoCrypto.jni.symm_decrypt(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(), key,null,0, cipher);
            if (decrypted.length != data.length || !Arrays.equals(decrypted, data)) {
                System.out.println("解密失败！！！i: " + i);
                System.out.println("密钥= " + Tools.bytesToHex(key));
                System.out.println(String.format("明文长度= %08X", data.length));
                System.out.println("明文= " + Tools.bytesToHex(data));
                System.out.println("密文= " + Tools.bytesToHex(cipher));
                return;
            }

            // 输出测试数据
            System.out.println("密钥= " + Tools.bytesToHex(key));
            System.out.println(String.format("明文长度= %08X", data.length));
            System.out.println("明文= " + Tools.bytesToHex(data));
            System.out.println("密文= " + Tools.bytesToHex(cipher));
            System.out.println("");
        }
        System.out.println("/******************SM4-ECB算法-加密***************/\n");

        // for CBC
        System.out.println("/******************SM4-CBC算法-加密***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数，作为密钥Key,IV和原文数据
            byte[] key = CoCrypto.jni.gen_random(16);
            byte[] iv = CoCrypto.jni.gen_random(16);
            byte[] data = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // SM4-CBC加密
            byte[] cipher = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(), key, iv,0, data);

            // 通过解密验证数据的正确性
            byte[] decrypted = CoCrypto.jni.symm_decrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(), key, iv,0, cipher);
            if (decrypted.length != data.length || !Arrays.equals(decrypted, data)) {
                System.out.println("解密失败！！！i: " + i);
                System.out.println("密钥= " + Tools.bytesToHex(key));
                System.out.println("IV= " + Tools.bytesToHex(iv));
                System.out.println(String.format("明文长度= %08X", data.length));
                System.out.println("明文= " + Tools.bytesToHex(data));
                System.out.println("密文= " + Tools.bytesToHex(cipher));
                return;
            }

            // 输出测试数据
            System.out.println("密钥= " + Tools.bytesToHex(key));
            System.out.println("IV= " + Tools.bytesToHex(iv));
            System.out.println(String.format("明文长度= %08X", data.length));
            System.out.println("明文= " + Tools.bytesToHex(data));
            System.out.println("密文= " + Tools.bytesToHex(cipher));
            System.out.println("");
        }
        System.out.println("/******************SM4-CBC算法-加密***************/\n");
    }

    /**
     *  SM4解密算法测试
     * */
    public static void gmTestSm4Decrypt()
    {
        final int GRP_CNT = 10;
        final int[] DATA_SIZE = {0x10, 0x20, 0x30, 0x40, 0x50, 0x10, 0x20, 0x30, 0x40, 0x50};

        // for ECB
        System.out.println("/******************SM4-ECB算法-解密***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数，作为密钥Key和原文数据
            byte[] key = CoCrypto.jni.gen_random(16);
            byte[] data = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // SM4-ECB加密
            byte[] cipher = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(), key,null,0, data);

            // 通过解密验证数据的正确性
            byte[] decrypted = CoCrypto.jni.symm_decrypt(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(), key,null,0, cipher);
            if (decrypted.length != data.length || !Arrays.equals(decrypted, data)) {
                System.out.println("解密失败！！！i: " + i);
                System.out.println("密钥= " + Tools.bytesToHex(key));
                System.out.println(String.format("密文长度= %08X", cipher.length));
                System.out.println("密文= " + Tools.bytesToHex(cipher));
                System.out.println("明文= " + Tools.bytesToHex(data));
                return;
            }

            // 输出测试数据
            System.out.println("密钥= " + Tools.bytesToHex(key));
            System.out.println(String.format("密文长度= %08X", cipher.length));
            System.out.println("密文= " + Tools.bytesToHex(cipher));
            System.out.println("明文= " + Tools.bytesToHex(data));
            System.out.println("");
        }
        System.out.println("/******************SM4-ECB算法-解密***************/\n");

        // for CBC
        System.out.println("/******************SM4-CBC算法-解密***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数，作为密钥Key,IV和原文数据
            byte[] key = CoCrypto.jni.gen_random(16);
            byte[] iv = CoCrypto.jni.gen_random(16);
            byte[] data = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // SM4-CBC加密
            byte[] cipher = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(), key, iv,0, data);

            // 通过解密验证数据的正确性
            byte[] decrypted = CoCrypto.jni.symm_decrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(), key, iv,0, cipher);
            if (decrypted.length != data.length || !Arrays.equals(decrypted, data)) {
                System.out.println("解密失败！！！i: " + i);
                System.out.println("密钥= " + Tools.bytesToHex(key));
                System.out.println("IV= " + Tools.bytesToHex(iv));
                System.out.println(String.format("密文长度= %08X", cipher.length));
                System.out.println("密文= " + Tools.bytesToHex(cipher));
                System.out.println("明文= " + Tools.bytesToHex(data));
                return;
            }

            // 输出测试数据
            System.out.println("密钥= " + Tools.bytesToHex(key));
            System.out.println("IV= " + Tools.bytesToHex(iv));
            System.out.println(String.format("密文长度= %08X", cipher.length));
            System.out.println("密文= " + Tools.bytesToHex(cipher));
            System.out.println("明文= " + Tools.bytesToHex(data));
            System.out.println("");
        }
        System.out.println("/******************SM4-CBC算法-解密***************/\n");
    }

    /**
     *  SM3算法测试
     * */
    public static void gmTestSm3Digest()
    {
        final int GRP_CNT = 10;
        final int[] DATA_SIZE = {0x10, 0x20, 0x30, 0x40, 0x50, 0x10, 0x20, 0x30, 0x40, 0x50};

        System.out.println("/******************SM3算法-无参数***************/\n");
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数作为待处理的原文数据
            byte[] data = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // SM3杂凑
            byte[] md = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), data, null, null);

            // 输出参数
            System.out.println(String.format("消息长度= %08X", data.length));
            System.out.println("消息= " + Tools.bytesToHex(data));
            System.out.println("杂凑值= " + Tools.bytesToHex(md));
            System.out.println("");
        }
        System.out.println("/******************SM3算法-无参数***************/\n");

        System.out.println("/******************SM3算法-带id***************/\n");
        byte[] pubKey = new byte[64];
        byte[] cltKey = new byte[32];
        byte[] svrKey = new byte[32];
        for (int i = 0; i < GRP_CNT; i++) {
            // 生成随机数作为待处理的原文数据和userID
            byte[] data = CoCrypto.jni.gen_random(DATA_SIZE[i]);
            byte[] userID = CoCrypto.jni.gen_random(DATA_SIZE[i]);

            // 生成密钥对
            byte[] d1 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P1 = CoCrypto.jni.calc_sm2_pubkey_P1(d1);
            byte[] d2 = CoCrypto.jni.gen_sm2_prikey_D();
            byte[] P = CoCrypto.jni.calc_sm2_pubkey_P(d2, P1);

            // SM3杂凑
            byte[] md = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), data, P, userID);

            // 输出测试数据
            Arrays.fill(pubKey, (byte) 0);
            Arrays.fill(cltKey, (byte) 0);
            Arrays.fill(svrKey, (byte) 0);
            System.arraycopy(P, 1, pubKey, 0, P.length - 1);
            System.arraycopy(d1, 0, cltKey, 32 - d1.length, d1.length);
            System.arraycopy(d2, 0, svrKey, 32 - d2.length, d2.length);
            System.out.println("公钥= " + Tools.bytesToHex(pubKey));
            System.out.println("私钥分量d1= " + Tools.bytesToHex(cltKey));
            System.out.println("私钥分量d2= " + Tools.bytesToHex(svrKey));
            System.out.println("签名者ID= " + Tools.bytesToHex(userID));
            System.out.println(String.format("消息长度= %08X", data.length));
            System.out.println("消息= " + Tools.bytesToHex(data));
            System.out.println("杂凑值= " + Tools.bytesToHex(md));
            System.out.println("");
        }
        System.out.println("/******************SM3算法-带id***************/\n");
    }

    /**
     *  The performance test for user keypair generating
     * */
    public static TestResult gmPerformanceTestKeyPair(int test_times)
    {
        float total_time = 0;
        String time_str = "时间: ";

        for (int j = 0; j < LibTest.TEST_ROUND; j++) {
            long start = new Date().getTime();
            for (int i = 0; i < test_times; i++) {
                byte[] d1 = CoCrypto.jni.gen_sm2_prikey_D();
                byte[] P1 = CoCrypto.jni.calc_sm2_pubkey_P1(d1);
                //
                byte[] d2 = CoCrypto.jni.gen_sm2_prikey_D();
                byte[] P = CoCrypto.jni.calc_sm2_pubkey_P(d2, P1);
            }
            long end = new Date().getTime();
            float time = (end - start) / 1000.0f;
            time_str += String.format("%.4f秒 ", time);
            total_time += time;
        }
        float pvg_time = total_time / 3;

        TestResult result = new TestResult();
        result.totalRound = String.format("次数: %d(次)", test_times);
        result.totalTime = time_str;
        result.tps_speed = String.format("TPS: %.2f", test_times / pvg_time);
        //
        System.out.println("/**************************SM2 协同密钥生成*********************/");
        System.out.println(result.totalRound);
        System.out.println(result.totalTime);
        System.out.println(result.tps_speed);
        System.out.println("/**************************SM2 协同密钥生成*********************/");
        System.out.println("");
        return result;
    }

    /**
     *  The performance test for co-sign
     * */
    public static TestResult gmPerformanceTestCoSign(int test_times)
    {
        float total_time = 0;
        String time_str = "时间: ";

        final byte[] md = new byte[32];

        byte[] d1 = CoCrypto.jni.gen_sm2_prikey_D();
        byte[] P1 = CoCrypto.jni.calc_sm2_pubkey_P1(d1);
        //
        byte[] d2 = CoCrypto.jni.gen_sm2_prikey_D();
        byte[] P = CoCrypto.jni.calc_sm2_pubkey_P(d2, P1);

        for (int j = 0; j < LibTest.TEST_ROUND; j++) {
            long start = new Date().getTime();
            for (int i = 0; i < test_times; i++) {
                Sm2CoSignInitResult initResult = CoCrypto.jni.sm2_cosign_calc_Q1();
                Sm2CoSignCalcResult calcResult = CoCrypto.jni.sm2_cosign_calc_r(d2, initResult.Q1, md);
                byte[] s = CoCrypto.jni.sm2_cosign_calc_s(d1, initResult.k1, calcResult.r, calcResult.s2, calcResult.s3);
            }
            long end = new Date().getTime();
            float time = (end - start) / 1000.0f;
            time_str += String.format("%.4f秒 ", time);
            total_time += time;
        }
        float pvg_time = total_time / 3;

        TestResult result = new TestResult();
        result.totalRound = String.format("次数: %d(次)", test_times);
        result.totalTime = time_str;
        result.tps_speed = String.format("TPS: %.2f", test_times / pvg_time);
        //
        System.out.println("/**************************SM2 协同签名*********************/");
        System.out.println(result.totalRound);
        System.out.println(result.totalTime);
        System.out.println(result.tps_speed);
        System.out.println("/**************************SM2 协同签名*********************/");
        System.out.println("");
        return result;
    }

    /**
     *  The performance test for verify signature
     * */
    public static TestResult gmPerformanceTestVerify(int test_times)
    {
        float total_time = 0;
        String time_str = "时间: ";

        final byte[] md = new byte[32];

        byte[] d1 = CoCrypto.jni.gen_sm2_prikey_D();
        byte[] P1 = CoCrypto.jni.calc_sm2_pubkey_P1(d1);
        //
        byte[] d2 = CoCrypto.jni.gen_sm2_prikey_D();
        byte[] P = CoCrypto.jni.calc_sm2_pubkey_P(d2, P1);
        //
        Sm2CoSignInitResult initResult = CoCrypto.jni.sm2_cosign_calc_Q1();
        Sm2CoSignCalcResult calcResult = CoCrypto.jni.sm2_cosign_calc_r(d2, initResult.Q1, md);
        byte[] s = CoCrypto.jni.sm2_cosign_calc_s(d1, initResult.k1, calcResult.r, calcResult.s2, calcResult.s3);
        byte[] sig_der = CoCrypto.jni.sm2_sign_encode(calcResult.r, s);

        for (int j = 0; j < LibTest.TEST_ROUND; j++) {
            long start = new Date().getTime();
            for (int i = 0; i < test_times; i++) {
                CoCrypto.jni.sm2_verify_sign(P, md, sig_der);
            }
            long end = new Date().getTime();
            float time = (end - start) / 1000.0f;
            time_str += String.format("%.4f秒 ", time);
            total_time += time;
        }
        float pvg_time = total_time / 3;

        TestResult result = new TestResult();
        result.totalRound = String.format("次数: %d(次)", test_times);
        result.totalTime = time_str;
        result.tps_speed = String.format("TPS: %.2f", test_times / pvg_time);
        //
        System.out.println("/**************************SM2 验证签名*********************/");
        System.out.println(result.totalRound);
        System.out.println(result.totalTime);
        System.out.println(result.tps_speed);
        System.out.println("/**************************SM2 验证签名*********************/");
        System.out.println("");
        return result;
    }

    /**
     *  The performance test for SM2 Encrypt
     * */
    public static TestResult gmPerformanceTestSm2Encrypt(int test_size)
    {
        final int bytes_per_time = 32*1024; //32K
        int times = test_size / bytes_per_time;
        float total_time = 0;   // s
        String time_str = "时间: ";

        Sm2Keypair keypair = CoCrypto.jni.gen_sm2_keypair();
        byte[] data = CoCrypto.genRandom(bytes_per_time);

        for (int j = 0; j < LibTest.TEST_ROUND; j ++) {
            long start = new Date().getTime();
            for (int i = 0; i < times; i++) {
                byte[] cipher = CoCrypto.jni.sm2_pubkey_encrypt(keypair.P, data, true);
            }
            long end = new Date().getTime();
            float time = (end - start) / 1000.0f;
            time_str += String.format("%.4f秒 ", time);

            total_time += time;
        }
        float pvg_time = total_time / 3;

        float speed = (8 * test_size / pvg_time) / (1000 * 1000.0f); // in Mbps
        TestResult result = new TestResult();
        result.totalSize = String.format("大小: %d(MB)", test_size / 1024 / 1024);
        result.totalTime = time_str;
        result.tps_speed = String.format("速率: %.2f(Mbps)", speed);
        //
        System.out.println("/**************************SM2 数据加密*********************/");
        System.out.println(result.totalSize);
        System.out.println(result.totalTime);
        System.out.println(result.tps_speed);
        System.out.println("/**************************SM2 数据加密*********************/");
        System.out.println("");
        return result;
    }

    /**
     *  The performance test for SM3
     * */
    public static TestResult gmPerformanceTestSm3(int test_size)
    {
        final int bytes_per_time = 128*1024; //128K
        int times = test_size / bytes_per_time;
        float total_time = 0;   // s
        String time_str = "时间: ";

        for (int j = 0; j < LibTest.TEST_ROUND; j ++) {
            long start = new Date().getTime();
            byte[] data = CoCrypto.genRandom(bytes_per_time);
            for (int i = 0; i < times; i++) {
                byte[] md = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), data, null, null);
            }
            long end = new Date().getTime();
            float time = (end - start) / 1000.0f;
            time_str += String.format("%.4f秒 ", time);

            total_time += time;
        }
        float pvg_time = total_time / 3;

        float speed = (8 * test_size / pvg_time) / (1000 * 1000.0f); // in Mbps
        TestResult result = new TestResult();
        result.totalSize = String.format("大小: %d(MB)", test_size / 1024 / 1024);
        result.totalTime = time_str;
        result.tps_speed = String.format("速率: %.2f(Mbps)", speed);
        //
        System.out.println("/**************************SM3 数据杂凑*********************/");
        System.out.println(result.totalSize);
        System.out.println(result.totalTime);
        System.out.println(result.tps_speed);
        System.out.println("/**************************SM3 数据杂凑*********************/");
        System.out.println("");
        return result;
    }

    /**
     *  The performance test for SM4
     * */
    public static TestResult gmPerformanceTestSm4(int test_size, CoCryptoLib.SYMM_ALG alg, boolean enc)
    {
        final int bytes_per_time = 128*1024; //128K
        int times = test_size / bytes_per_time;
        float total_time = 0;   // s
        String time_str = "时间: ";

        final byte[] key = new byte[16];
        final byte[] iv = new byte[16];
        byte[] data = CoCrypto.genRandom(bytes_per_time);
        byte[] cipher_ecb = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(),
                key, null, CoCryptoLib.SYMM_PADDING.NONE.getVal(), data);
        byte[] cipher_cbc = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(),
                key, iv, CoCryptoLib.SYMM_PADDING.NONE.getVal(), data);

        String line_str = "";
        for (int j = 0; j < LibTest.TEST_ROUND; j ++) {
            long start = new Date().getTime();
            for (int i = 0; i < times; i++) {
                if (enc) {
                    // ECB encrypt
                    if (alg == CoCryptoLib.SYMM_ALG.SM4_ECB) {
                        line_str = "/**************************SM4-ECB加密*********************/";
                        byte[] tmp = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(),
                                key, null, CoCryptoLib.SYMM_PADDING.NONE.getVal(), data);
                    }
                    // CBC encrypt
                    else {
                        line_str = "/**************************SM4-CBC加密*********************/";
                        byte[] tmp = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(),
                                key, iv, CoCryptoLib.SYMM_PADDING.NONE.getVal(), data);
                    }
                } else {
                    // ECB decrypt
                    line_str = "/**************************SM4-ECB解密*********************/";
                    if (alg == CoCryptoLib.SYMM_ALG.SM4_ECB) {
                        byte[] tmp = CoCrypto.jni.symm_decrypt(CoCryptoLib.SYMM_ALG.SM4_ECB.getVal(),
                                key, null, CoCryptoLib.SYMM_PADDING.NONE.getVal(), cipher_ecb);
                    }
                    // CBC decrypt
                    else {
                        line_str = "/**************************SM4-CBC解密*********************/";
                        byte[] tmp = CoCrypto.jni.symm_decrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(),
                                key, iv, CoCryptoLib.SYMM_PADDING.NONE.getVal(), cipher_cbc);
                    }
                }
            }
            long end = new Date().getTime();
            float time = (end - start) / 1000.0f;
            time_str += String.format("%.4f秒 ", time);

            total_time += time;
        }
        float pvg_time = total_time / 3;
        //
        TestResult result = new TestResult();
        float speed = (8 * test_size / pvg_time) / (1000 * 1000.0f); // in Mbps
        result.totalSize = String.format("大小: %d(MB)", test_size / 1024 / 1024);
        result.totalTime = time_str;
        result.tps_speed = String.format("速率: %.2f(Mbps)", speed);
        //
        System.out.println(line_str);
        System.out.println(result.totalSize);
        System.out.println(result.totalTime);
        System.out.println(result.tps_speed);
        System.out.println(line_str);
        System.out.println("");
        return result;
    }

    /**
     * do a test for user keypair
     * */
    public static boolean verifyUserKeyPair(String userCode, String secretPin, String d1, String certId, String cert) {
        final byte[] md = Tools.hexToBytes("00112233445566778899AABBCCDDEEFF00112233445566778899AABBCCDDEEFF");
        final String processId = Tools.getProcessId(userCode);

        try {
            Sm2CoSignInitResult coSignInitResult = CoCrypto.sm2CoSignInit();
            String mdBase64 = Base64.getEncoder().encodeToString(md);
            String q1Base64 = Base64.getEncoder().encodeToString(coSignInitResult.Q1);
            Sm2CoSignCalcResult sm2CoSignCalcResult = CoService.sm2CoSign(userCode, processId, certId, secretPin, mdBase64, q1Base64);
            String k1Base64 = Base64.getEncoder().encodeToString(coSignInitResult.k1);
            Sm2SigResult sm2SigResult = CoCrypto.sm2CoSignFinal(d1, k1Base64, sm2CoSignCalcResult);
            byte[] sig_der = CoCrypto.jni.sm2_sign_encode(sm2SigResult.r, sm2SigResult.s);
            //
            long ctx = CoCrypto.jni.x509_decode(Base64.getDecoder().decode(cert));
            byte[] pubKey = CoCrypto.jni.x509_get_pubkey(ctx);
            CoCrypto.jni.x509_free(ctx);
            return CoCrypto.jni.sm2_verify_sign(pubKey, md, sig_der);
        }
        catch (CryptoException e) {
            e.printStackTrace();
            return false;
        }
    }
}
