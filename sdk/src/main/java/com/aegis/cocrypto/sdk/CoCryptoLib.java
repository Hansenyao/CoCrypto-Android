package com.aegis.cocrypto.sdk;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;

import com.aegis.cocrypto.sdk.cocert.CertUserInfo;
import com.aegis.cocrypto.sdk.cocert.SM2CertReqInfo;
import com.aegis.cocrypto.sdk.cosign.Sm2CoSignCalcResult;
import com.aegis.cocrypto.sdk.cosign.Sm2CoSignInitResult;
import com.aegis.cocrypto.sdk.cosign.Sm2SigResult;
import com.aegis.cocrypto.sdk.utils.Json;
import com.aegis.cocrypto.sdk.utils.Tools;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Base64;
import java.util.Date;
import java.util.Locale;

/**
* The main class for aegis-cocrypto-sdk library
*
* We should call this library functions just like below:
*
* CoCryptoLib coCryptoLib = CoCryptoLib.getInstance();
* coCryptoLib.init();
* coCryptoLib.XXXXXX();
* ......
* coCryptoLib.release();
*
* */
public class CoCryptoLib {
    public enum ASYMM_ALG{
        UNKNOWN(0, "Unknown"),
        SM2(1, "SM2");

        final private int val;
        final private String name;
        ASYMM_ALG(int val, String name) {
            this.val = val;
            this.name = name;
        }
        public int getVal() {
            return this.val;
        }
        public String getName() {return this.name; }
    }
    public enum DIGEST_ALG{
        UNKNOWN(0),
        SM3(1);

        final private int val;
        DIGEST_ALG(int val) {
            this.val = val;
        }
        public int getVal() {
            return this.val;
        }
    }
    public enum SIGN_ALG {
        UNKNOWN(0, "Unknown"),
        sm3WithSM2(1, "sm3WithSM2");

        final private int val;
        final private String name;
        SIGN_ALG(int val, String name) {
            this.val = val;
            this.name = name;
        }
        public int getVal() { return this.val;}
        public String getName() { return this.name;}
        ASYMM_ALG getAsymmAlg() {
            switch (this) {
                case sm3WithSM2:
                    return ASYMM_ALG.SM2;
                default:
                    return ASYMM_ALG.UNKNOWN;
            }
        }
        DIGEST_ALG getDigestAlg() {
            switch (this) {
                case sm3WithSM2:
                    return DIGEST_ALG.SM3;
                default:
                    return DIGEST_ALG.UNKNOWN;
            }
        }
    }
    public enum SYMM_ALG{
        UNKNOWN(0),
        SM4_ECB(1),
        SM4_CBC(2);

        private int val;
        private SYMM_ALG(int val) {
            this.val = val;
        }
        public int getVal() {
            return this.val;
        }
        public int getKeySize() {
            switch (this) {
                case SM4_ECB:
                case SM4_CBC:
                    return 16;
                default:
                    return 0;
            }
        }
        public int getIVSize() {
            switch (this) {
                case SM4_CBC:
                    return 16;
                default:
                    return 0;
            }
        }
    }
    public enum SYMM_PADDING{
        NONE(0),
        PKCS7(1),
        ZERO(2);

        private int val;
        private SYMM_PADDING(int val) {
            this.val = val;
        }
        public int getVal() {
            return this.val;
        }
    }
    public enum SIGN_TYPE {
        ASN1(1, "asn.1"),
        GM(2, "GM");

        private int val;
        private String name;
        private SIGN_TYPE(int val, String name) {
            this.val = val;
            this.name = name;
        }
        public int getVal() {return this.val;}
        public String getName() {return this.name;}
    }
    private enum WORK_STATUS {
        ERROR(0, "Error"),
        LAUNCH(1, "Launching"),
        SELFTEST(2, "SelfTesting"),
        NORMAL(3, "Normal");
        private int val;
        private String name;
        private WORK_STATUS(int val, String name) {
            this.val = val;
            this.name = name;
        }
        public int getVal() {return this.val;}
        public String getName() {return this.name;}
    }

    private String sdkCode;
    private String sdkSecret;
    private String svrUrl;
    private Context appContext;
    private SensorMngr sensorMngr = SensorMngr.getInstance();
    private RandGenerator randGenerator = new RandGenerator();
    static private WORK_STATUS workStatus = WORK_STATUS.LAUNCH;
    static private Logger logger = Logger.getInstance();
    static private String LIB_FILE_NAME = "aegis-cocrypto-sdk.v1.0.0.aar";
    static private String SIGN_FILE_NAME = "aegis-cocrypto-sign.dat";

    /**
     * get a instance of this library, it should be called at first.
     *
     * */
    public static CoCryptoLib getInstance() {
        CoCryptoLib lib = new CoCryptoLib();
        return lib;
    }

    /**
     * Get the version and status information of this library
     *
     * */
    public String getVersionInfo(Context ctx) throws CryptoException {
        return "V1.0.0";
    }

    /**
     * To initialize this library instance
     *
     * Field 'data' in ResultData is not used
     *
     * */
    public boolean init(Context ctx, String sdkCode, String sdkSecret, String sdkUrl)
            throws CryptoException{
        if (sdkCode.length() <= 0) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM,"Parameter sdkCode is null!");
        }
        if (sdkUrl.length() <= 0) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM,"Parameter sdkUrl is null!");
        }
        this.sdkCode = sdkCode;
        this.sdkSecret = sdkSecret;
        this.svrUrl = sdkUrl;
        this.appContext = ctx;

        try {
            // initialize sensors
            sensorMngr.init(ctx);

            // initialize crypto library
            CoCrypto.init(Logger.getInstance());

            // initialize http connect
            CoService.init(svrUrl, "", sdkCode, sdkSecret, Logger.getInstance());

            // initialize rand number generator, must be call in the end!!!
            randGenerator.initialize("aegis-cocrypt", sensorMngr);

            // do self testing
            workStatus = WORK_STATUS.SELFTEST;
            if (!selfTestRand()) {
                throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION, "Failed to do rand self test!");
            }
            if (!selfTestSm2()) {
                throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION, "Failed to do SM2 self test!");
            }
            if (!selfTestDigest(DIGEST_ALG.SM3)) {
                throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION, "Failed to do SM3 self test!");
            }
            if (!selfTestSymm(SYMM_ALG.SM4_ECB) || !selfTestSymm(SYMM_ALG.SM4_CBC)) {
                throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION, "Failed to do SM4 self test!");
            }

            // OK
            workStatus = WORK_STATUS.NORMAL;
            return true;
        }
        catch (IllegalArgumentException e) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, e.getMessage());
        }
        catch (CryptoException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * To release this library instance
     *
     * */
    public void release() throws CryptoException{
        sensorMngr.release();
    }

    /**
     * To get current status code
     * */
    public int getStatus() {
        return workStatus.getVal();
    }

    /**
     * To reset all data and status
     * */
    public boolean reset(String usrCode, ASYMM_ALG alg, String certPin) throws CryptoException{
        // do login at first
        userLogin(usrCode, certPin);

        // unregister
        // TODO: call unregister api of server to delete user account

        // reset all user data
        final String reset_data = "FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF";
        CoUserData coUserData = CoUserData.getInstance(appContext, usrCode, alg.getName());
        coUserData.set(CoUserData.UUID, reset_data);
        coUserData.set(CoUserData.CERT_ID, reset_data);
        coUserData.set(CoUserData.SIGN_PRIV_KEY, reset_data);
        coUserData.set(CoUserData.SIGN_PUB_KEY, reset_data);
        coUserData.set(CoUserData.SVR_SIGN_PUB_KEY, reset_data);
        coUserData.set(CoUserData.SIGN_P, reset_data);

        return true;
    }

    /**
     * 设置日志信息输出的回调函数
     *
     * logEnabled: 开启或关闭日志
     * callback: 日志输出的回调函数，如果为null且logEnabled=true，则将日志输出到系统的控制台
     */
    public void setLogCallback(boolean logEnabled, ILogCallback callback ) {
        logger.setLogCallback(logEnabled, callback);
    }

    /**
     * Generate a random number which length is size, bytes
     *
     * */
    public byte[] genRandNum(int size, boolean useHW) throws CryptoException{
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        if (size > RandGenerator.MAX_RAND_BITS_SIZE / 8) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM,
                    "The parameter size is wrong! size: " + Integer.toString(size));
        }

        try {
            byte[] rand;
            if (!useHW) {
                rand = randGenerator.genRand(size,"");
            }
            else {
                String processId = Tools.getProcessId("");
                String randBase64 = CoService.genRandom(processId, size);
                rand = Base64.getDecoder().decode(randBase64);
            }
            return rand;
        }
        catch (IllegalArgumentException e) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, e.getMessage());
        }
        catch (CryptoException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * Apply user certificate
     *
     * This API will do the following step for apply certificate
     * 1. generate client sub-private key: d1
     * 2. calculate client temp public key: P1
     * 3. send P1 and d1's cipher to server for generate CSR
     * 4. receive CSR without signature from server, and calculate s value of CSR's signature
     * 5. send CSR and s to server, receive user certificate from server
     * 6. save user sub-private key d1 and certificate in local
     *
     * */
    public String applyCert(String usrCode, ASYMM_ALG alg, String certPin,
            String usrName, String credentialNumber, int credentialType, String usrPhone )
            throws CryptoException{
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        if(usrCode.isEmpty()) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter usrCode is null!");
        }
        if(usrName.isEmpty()) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter usrName is null!");
        }
        if(credentialNumber.isEmpty()) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter credentialNumber is null!");
        }
        if(certPin.length() < 8) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter certPin length is wrong!");
        }

        String processId = Tools.getProcessId(usrCode);

        // generate client private key and public key
        String cltPriKey = CoCrypto.sm2GenCltPrivateKey();
        String cltPubKey = CoCrypto.sm2CalcCltPublicKey(cltPriKey);

        // encrypt d1 by key = SM3(usrPin,SM3(usrPin))
        String cltPriKeyCipher = CoCrypto.encryptCltPrivateKey(cltPriKey, certPin);

        // sm3 for user certificate pin
        byte[] pinMd = digestData(DIGEST_ALG.SM3, certPin.getBytes(), null, null);
        String pinMdBase64 = Base64.getEncoder().encodeToString(pinMd);

        // send P1 to server for CSR
        CertUserInfo usrInfo = new CertUserInfo(usrName, credentialType, credentialNumber, usrPhone);
        SM2CertReqInfo certReqInfo = CoService.genSM2CertReqInfo(usrCode, processId, usrInfo, cltPubKey, cltPriKeyCipher, pinMdBase64);

        // use d1 to calculate s for certReq' signature
        Sm2SigResult sigResult = CoCrypto.sm2CoSignFinal(cltPriKey, certReqInfo.k1ForCoSign, certReqInfo.signBlock);

        // send s to server
        byte[] sig = CoCrypto.jni.sm2_sign_encode(sigResult.r, sigResult.s);
        String csrSig = Base64.getEncoder().encodeToString(sig);
        String usrCert = CoService.genSM2Cert(usrCode, processId, certReqInfo, csrSig);

        // verify user keypair
        if (!LibTest.verifyUserKeyPair(usrCode, pinMdBase64, cltPriKey, certReqInfo.certificateId, usrCert)) {
            Tools.resetBuffer(cltPriKey.getBytes());
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, "Failed to verify user keypair!");
        }

        // save certificate and d1 in local
        CoUserData coUserData = CoUserData.getInstance(appContext, usrCode, alg.getName());
        coUserData.set("priKeyCipher", cltPriKeyCipher);
        coUserData.set("cerId", certReqInfo.certificateId);
        coUserData.set("signCert", usrCert);

        return usrCert;
    }

    /**
     * get user's certificate content in local
     *
     * */
    public String getUserCert(String usrCode, ASYMM_ALG alg, boolean isSign) throws CryptoException{
        CoUserData coUserData = CoUserData.getInstance(appContext, usrCode, alg.getName());
        if (isSign) {
            return coUserData.get("signCert");
        }
        else {
            return coUserData.get("exchCert");
        }
    }

    /**
     * user login
     * */
    public boolean userLogin(String userCode, String pin) throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }

        Logger.LOGI("userCode: %s", userCode);

        String result = "";
        try {
            String processId = Tools.getProcessId(userCode);

            // SM3 for user pin
            byte[] pinMd = digestData(DIGEST_ALG.SM3, pin.getBytes(), null, null);
            String secretPin = Base64.getEncoder().encodeToString(pinMd);

            // get nonce from server
            String nonce = CoService.genAuthCode(userCode, processId);

            // generate a rand number in client
            byte[] rnd = genRandNum(32, true);
            String clientR = Base64.getEncoder().encodeToString(rnd);

            // decrypt client private key
            String d1Base64 = "";
            String certId = "";
            try {
                CoUserData coUserData = CoUserData.getInstance(appContext, userCode, ASYMM_ALG.SM2.getName());
                String priKeyCipher = coUserData.get("priKeyCipher");
                certId = coUserData.get("cerId");
                if (priKeyCipher.length() <= 0) {
                    throw new CryptoException(IErrorCode.ERR_USER_NOT_EXIST, "用户不存在");
                }
                d1Base64  = CoCrypto.decryptCltPrivateKey(priKeyCipher, pin);
            }
            catch (CryptoException e) {
                // use a rand if decryption failed!
                // this is for defending Timing attack
                d1Base64 = Base64.getEncoder().encodeToString(genRandNum(32, false));
            }

            // calc SM3 of plain string: clientR||nonce||"auth"
            String plainText = clientR + nonce + "auth";
            byte[] md = digestData(DIGEST_ALG.SM3, plainText.getBytes(), null, null);
            String mdBase64 = Base64.getEncoder().encodeToString(md);

            // do co-sign for token
            Sm2CoSignInitResult coSignInitResult = CoCrypto.sm2CoSignInit();
            String q1Base64 = Base64.getEncoder().encodeToString(coSignInitResult.Q1);
            Sm2CoSignCalcResult sm2CoSignCalcResult = CoService.sm2CoSign(userCode, processId, certId, secretPin, mdBase64, q1Base64);
            String k1Base64 = Base64.getEncoder().encodeToString(coSignInitResult.k1);
            Sm2SigResult sm2SigResult = CoCrypto.sm2CoSignFinal(d1Base64, k1Base64, sm2CoSignCalcResult);
            byte[] sig = CoCrypto.jni.sm2_sign_encode(sm2SigResult.r, sm2SigResult.s);
            String sigB64 = Base64.getEncoder().encodeToString(sig);

            // request auth
            result = CoService.doAuth(userCode, processId, clientR, nonce, "auth", sigB64);
            JSONObject root = Json.stringToJson(result);
            if (root.getInt("code") != 0) {
                throw new CryptoException(root.getInt("code"), root.getString("message"));
            }
            return true;
        }
        catch (JSONException e) {
            e.printStackTrace();
            System.out.println("userLogin: JSON parse response failed! resp:" + result);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + result);
        }
        catch (JNIException e) {
            e.printStackTrace();
            throw new CryptoException(e.getCode(), e.getMessage());
        }
        catch (CryptoException e) {
            e.printStackTrace();
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * user logout
     * */
    public boolean userLogout(String userCode) throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        return true;
    }

    /**
     * change user pin
     * */
    public boolean changePin(String userCode, String oldPin, String newPin) throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        throw new CryptoException(IErrorCode.ERR_FUNCTION_NOT_SUPPORT, "Function not implemented!");
    }

    /**
     * use user private key to sign a plain data
     *
     * */
    public byte[] signData(String userCode, String userPin, byte[] data, SIGN_ALG signAlg, SIGN_TYPE sign_type, byte[] signParam)
            throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        throw new CryptoException(IErrorCode.ERR_FUNCTION_NOT_SUPPORT, "Function not implemented!");
    }

    /**
     * use user private key to sign a digest data
     *
     * */
    public byte[] signDigest(String usrCode, String certPin, byte[] md, SIGN_ALG signAlg, SIGN_TYPE signType)
            throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        if(usrCode.isEmpty()) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter usrCode is null!");
        }
        if(certPin.length() < 8) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter certPin length is wrong!");
        }
        String processId = Tools.getProcessId(usrCode);

        // sm3 for user certificate pin
        byte[] pinMd = digestData(DIGEST_ALG.SM3, certPin.getBytes(), null, null);
        String pinMdBase64 = Base64.getEncoder().encodeToString(pinMd);

        // get client partial private key, and decode it
        ASYMM_ALG asymmAlg = signAlg.getAsymmAlg();
        CoUserData coUserData = CoUserData.getInstance(appContext, usrCode, asymmAlg.getName());
        String priKeyCipher = coUserData.get("priKeyCipher");
        if (priKeyCipher.length() <= 0) {
            throw new CryptoException(IErrorCode.ERR_NO_PRIKEY_IN_LOCAL, "用户密钥分量不存在！");
        }
        String certId = coUserData.get("cerId");
        if (certId.length() <= 0) {
            throw new CryptoException(IErrorCode.ERR_NO_CERTIFICATE_IN_LOCAL, "用户证书不存在！");
        }
        String usrCert = coUserData.get("signCert");
        if (usrCert.length() <= 0) {
            throw new CryptoException(IErrorCode.ERR_NO_CERTIFICATE_IN_LOCAL, "用户证书不存在！");
        }
        String cltPriKey = CoCrypto.decryptCltPrivateKey(priKeyCipher, certPin);
        if (cltPriKey.length() <= 0) {
            throw new CryptoException(IErrorCode.ERR_DECRYPT_PRIKEY_FAILED, "解密用户私钥分量失败！");
        }

        // verify user keypair at first
        if (!LibTest.verifyUserKeyPair(usrCode, pinMdBase64, cltPriKey, certId, usrCert)) {
            Tools.resetBuffer(cltPriKey.getBytes());
            Tools.resetBuffer(pinMdBase64.getBytes());
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, "Failed to verify user keypair!");
        }

        Sm2CoSignInitResult coSignInitResult = CoCrypto.sm2CoSignInit();

        String mdBase64 = Base64.getEncoder().encodeToString(md);
        String q1Base64 = Base64.getEncoder().encodeToString(coSignInitResult.Q1);
        Sm2CoSignCalcResult sm2CoSignCalcResult = CoService.sm2CoSign(usrCode, processId, certId, pinMdBase64, mdBase64, q1Base64);

        String k1Base64 = Base64.getEncoder().encodeToString(coSignInitResult.k1);
        Sm2SigResult sm2SigResult = CoCrypto.sm2CoSignFinal(cltPriKey, k1Base64, sm2CoSignCalcResult);

        return CoCrypto.jni.sm2_sign_encode(sm2SigResult.r, sm2SigResult.s);
    }

    /**
     * use external private key to sign a digest data
     *
     * */
    public byte[] extPriKeySign(byte[] priKey, byte[] md, SIGN_ALG signAlg, SIGN_TYPE sign_type) throws CryptoException{
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        throw new CryptoException(IErrorCode.ERR_FUNCTION_NOT_SUPPORT, "Function not implemented!");
    }

    /**
     * use public key to verify plain data signature
     * */
    public boolean verifyDataSign(byte[] data, byte[] sign, byte[] pubKey, SIGN_ALG signAlg, String signParam) throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        throw new CryptoException(IErrorCode.ERR_FUNCTION_NOT_SUPPORT, "Function not implemented!");
    }

    /**
     * verify a digest data's signature with certificate
     *
     * */
    public boolean verifyDigestSign(byte[] md, byte[] sign, byte[] pubKey, SIGN_ALG signAlg) throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        if (pubKey == null || pubKey.length<= 0) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter pubKey is null!");
        }
        if (md == null || md.length <= 0) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter md is null!");
        }
        if (sign == null || sign.length <= 0) {
            throw new CryptoException(IErrorCode.ERR_INVALID_PARAM, "Parameter sig is null!");
        }

        try {
            return CoCrypto.jni.sm2_verify_sign(pubKey, md, sign);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * calculate the digest value for input data
     *
     * */
    public byte[] digestData(DIGEST_ALG alg, byte[] data, byte[] pubKey, byte[] id) throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        try {
            return CoCrypto.jni.digest(alg.getVal(), data, pubKey, id);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * calculate the digest value for input data
     *
     * */
    public byte[] symmEncrypt(SYMM_ALG alg, byte[] data, byte[] key, byte[] iv, SYMM_PADDING padding) throws CryptoException {
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        try {
            return CoCrypto.jni.symm_encrypt(alg.getVal(), key, iv, padding.getVal(), data);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * do symmetric encryption for input data
     *
     * */
    public byte[] symmDecrypt(SYMM_ALG alg, byte[] cipher, byte[] key, byte[] iv, SYMM_PADDING padding) throws CryptoException{
        // check current status
        if (WORK_STATUS.NORMAL != workStatus) {
            throw new CryptoException(IErrorCode.ERR_MEET_AN_EXCEPTION,
                    "Current work status is wrong! status: " + workStatus.getName());
        }
        try {
            return CoCrypto.jni.symm_decrypt(alg.getVal(), key, iv, padding.getVal(), cipher);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * To decode x509 certificate
     * */
    public long decodeCert(String certBase64) throws CryptoException{
        try {
            byte[] x509Cert = Base64.getDecoder().decode(certBase64);
            return CoCrypto.jni.x509_decode(x509Cert);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * To get certificate information
     * */
    public String getCertInfo(long certCtx) throws CryptoException{
        try {
            return CoCrypto.jni.x509_get_info(certCtx);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * To get public key from certificate
     * */
    public String getCertPubKey(long certCtx) throws CryptoException{
        try {
            byte[] pubKey = CoCrypto.jni.x509_get_pubkey(certCtx);
            return Base64.getEncoder().encodeToString(pubKey);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * To release a certificate context
     * */
    public void releaseCert(long certCtx) throws CryptoException{
        try {
            CoCrypto.jni.x509_free(certCtx);
        }
        catch (JNIException e) {
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }
    /**
     * do self test for random
     * */
    public boolean selfTestRand() {
        return LibTest.selfTestForRand();
    }
    /**
     * do self test for SM2 co-sign/verify
     * */
    public boolean selfTestSm2() {
        boolean pass1 =  LibTest.selfTestForSM2Verify();
        boolean pass2 =  LibTest.selfTestForSM2CoSign();
        return pass1 & pass2;
    }

    /**
     * do self test for SM2 encrypt
     * */
    public boolean selfTestSm2Encrypt() {
        return LibTest.selfTestForSM2Encrypt();
    }

    /**
     * do self test for digest (SM3)
     * */
    public boolean selfTestDigest(DIGEST_ALG alg) {
        return LibTest.selfTestForSM3();
    }

    /**
     * do self test for symmetric(SM4-ECB/SM4-CBC)
     * */
    public boolean selfTestSymm(SYMM_ALG alg) {
        if (SYMM_ALG.SM4_ECB == alg)
            return LibTest.selfTestForSM4_ECB();
        else if (SYMM_ALG.SM4_CBC == alg)
            return LibTest.selfTestForSM4_CBC();
        else return false;
    }

    /**
     * To verify code signature of this library
     *
     * */
    public boolean selfTestCodeSign() {
        try {
            boolean pass = LibTest.codeSignTest(LIB_FILE_NAME, SIGN_FILE_NAME);
            return true;
        }
        catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * do gm test cases
     * */
    public void gmTestCases() {
        LibTest.gmTestSm2KeyPair();
        LibTest.gmTestSm2SignData();
        LibTest.gmTestSm2SignDigest();
        LibTest.gmTestSm2CoKeyPair();
        LibTest.gmTestSm2CoSignData();
        LibTest.gmTestSm2CoSignDigest();
        LibTest.gmTestSm4Encrypt();
        LibTest.gmTestSm4Decrypt();
        LibTest.gmTestSm3Digest();
    }

    /**
     * do gm performance test cases
     * */
    public void gmPerformanceTest() {
        final int SM2_TEST_TIMES = 100;
        final int SM3_TEST_SIZE = 128*1024; //128KBytes
        final int SM4_TEST_SIZE = 128*1024; //128KBytes
        LibTest.gmPerformanceTestKeyPair(SM2_TEST_TIMES);
        LibTest.gmPerformanceTestCoSign(SM2_TEST_TIMES);
        LibTest.gmPerformanceTestVerify(SM2_TEST_TIMES);
        LibTest.gmPerformanceTestSm3(SM3_TEST_SIZE);
        LibTest.gmPerformanceTestSm4(SM4_TEST_SIZE, SYMM_ALG.SM4_ECB, true);
        LibTest.gmPerformanceTestSm4(SM4_TEST_SIZE, SYMM_ALG.SM4_CBC, true);
        LibTest.gmPerformanceTestSm4(SM4_TEST_SIZE, SYMM_ALG.SM4_ECB, false);
        LibTest.gmPerformanceTestSm4(SM4_TEST_SIZE, SYMM_ALG.SM4_CBC, false);
    }
}
