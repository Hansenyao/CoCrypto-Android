package com.aegis.cocrypto.sdk;

import android.util.Base64;
import android.util.JsonWriter;

import com.aegis.cocrypto.sdk.cocert.CertUserInfo;
import com.aegis.cocrypto.sdk.cocert.SM2CertReqInfo;
import com.aegis.cocrypto.sdk.cosign.Sm2CoSignCalcResult;
import com.aegis.cocrypto.sdk.utils.Json;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;

class CoService {
    private static String svrUrl;
    private static String svrCerts;
    private static String appCode;
    private static String appSecret;
    private static JNIHttps jni = JNIHttps.getInstance();

    final private static String HTTPS_METHOD_GEN_RANDOM       = "/randNum";
    final private static String HTTPS_METHOD_GEN_CSRINFO      = "/generalThresholdCertReqInfo";
    final private static String HTTPS_METHOD_SEND_CSR_SIG     = "/cert";
    final private static String HTTPS_METHOD_CO_SIGN          = "/thresholdSign";
    final private static String HTTPS_METHOD_AUTH_REQ         = "/nonceToken";
    final private static String HTTPS_METHOD_AUTH             = "/checkNonceToken";
    final private static String HTTPS_METHOD_SSL_TEST         = "/sslTest";

    /**
     * To add the common headers for HTTP request
     *
     * httpClt: the HTTP connection context
     * processId: this request process id
     *
     * */
    private static void addReqHeaders(long httpClt, String userCode, String processId) {
        try {
            if (0 != httpClt) {
                jni.https_add_header(httpClt, "appKey: " + appCode);
                jni.https_add_header(httpClt, "userCode: " + userCode);
                jni.https_add_header(httpClt, "processId: " + processId);
                jni.https_add_header(httpClt, "Content-Type: application/json;charset=utf-8");
            }
        }
        catch (JNIException e) {
            e.printStackTrace();
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    /**
     * To initialize co-service for HTTP connection
     *
     * svrUrl: the server url for co-service
     * svrCerts: the server https certificate and chains, only for https url
     * appCode: application code
     * appSecret: application secret key
     * useLog: enable log or not
     *
     * */
    public static boolean init(String svrUrl, String svrCerts, String appCode, String appSecret, ILogCallback ILog) {
        if (svrUrl.length() <= 0) {
            throw new IllegalArgumentException("Parameter svrUrl is null!");
        }
        if (appCode.length() <= 0) {
            throw new IllegalArgumentException("Parameter appCode is null!");
        }
        if (appSecret.length() <= 0) {
            throw new IllegalArgumentException("Parameter appSecret is null!");
        }
        CoService.svrUrl = svrUrl;
        CoService.svrCerts = svrCerts;
        CoService.appCode = appCode;
        CoService.appSecret = appSecret;

        jni.setLogCallback(ILog);

        return true;
    }

    /**
     * To generate a random from co-service
     *
     * */
    public static String genRandom(String processId, int size) throws CryptoException  {
        long https = 0;
        String resp_body = "";

        try {
            JSONObject reqRoot = new JSONObject();
            reqRoot.put("size", size);
            System.out.println("genRandom: req_body:" + reqRoot.toString());

            // create HTTP object
            String req_body = reqRoot.toString();
            https = jni.https_client_create(svrUrl + HTTPS_METHOD_GEN_RANDOM, svrCerts);
            if (https == 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_CREATE_FAILED, "jni.https_client_create() return null!");
            }

            // add common header items
            addReqHeaders(https, "", processId);

            // send a GET request
            resp_body = jni.https_get_req(https, req_body);
            System.out.println("genRandom: resp:" + resp_body);

            // parse response body
            if (resp_body == null || resp_body.length() <= 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_IS_NULL,"Server response a null!");
            }
            JSONObject root = Json.stringToJson(resp_body);
            if (root == null) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_INVALID,"Server's response is unknown! resp_body:" + resp_body);
            }

            // get result from JSON
            int code = root.getInt("code");
            if (0 == code) {
                String rand_base64 = root.getString("data");
                System.out.println("genRandom: rand_base64:" + rand_base64);
                return rand_base64;
            }
            else {
                System.out.println("genRandom: response failed! code:" + root.getInt("code")
                            + ", message: " + root.getString("message"));
            }
        }
        catch (JNIException e) {
            System.out.println("genRandom: Call JNI failed! ret: " + e.getCode() + " message: " + e.getMessage() );
            throw new CryptoException(e.getCode(), "genRandom: Call JNI failed! Error message: " + e.getMessage());
        }
        catch (JSONException e){
            System.out.println("genRandom: JSON parse response failed! resp_body:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + resp_body);
        }
        catch (Exception e) {
            e.printStackTrace();
            System.out.println("genSM2Cert: HTTP request failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, e.getMessage() );
        }
        finally {
            if (https != 0) {
                jni.https_client_release(https);
            }
        }
        return "";
    }

    /**
     * The first step of certificate apply: To generate a CSR with signature from co-service
     *
     * */
    public static SM2CertReqInfo genSM2CertReqInfo(String userCode, String processId, CertUserInfo usrInfo,
                                                   String P1, String d1Cipher, String usrPin) throws CryptoException {
        long https = 0;
        String resp_body = "";

        try {
            JSONObject req_root = new JSONObject();
            JSONObject userInfo = new JSONObject(usrInfo.encodeToJSONString());
            req_root.put("algorithm", "SM2");
            req_root.put("userCode", userCode);
            req_root.put("clientPubKey", P1);
            req_root.put("clientEncPriKey", d1Cipher);
            req_root.put("secretPin", usrPin);
            req_root.put("userInfo", userInfo);
            System.out.println("genSM2CertReqInfo: req_body:" + req_root.toString());

            // create HTTP object
            String req_body = req_root.toString();
            https = jni.https_client_create(svrUrl + HTTPS_METHOD_GEN_CSRINFO, svrCerts);
            if (https == 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_CREATE_FAILED, "jni.https_client_create() return null!");
            }

            // add common header items
            addReqHeaders(https, userCode, processId);

            // send request in POST method
            resp_body = jni.https_post_req(https, req_body);
            System.out.println("genSM2CertReqInfo: resp: " + resp_body);

            // parse response body
            if (resp_body == null || resp_body.length() <= 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_IS_NULL,"Server response a null!");
            }
            JSONObject root = Json.stringToJson(resp_body);
            if (root == null) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_INVALID,"Server's response is unknown! resp_body:" + resp_body);
            }

            // get result from JSON
            int code = root.getInt("code");
            if (0 == code ) {
                JSONObject dataNode = root.getJSONObject("data");
                JSONObject signBlock = dataNode.getJSONObject("signBlock");
                String encReqInfo = dataNode.getString("encReqInfo");
                String certificateId = dataNode.getString("certificateId");
                String k1ForCoSign = signBlock.getString("randNumk");
                Sm2CoSignCalcResult sm2SignBlock = new Sm2CoSignCalcResult(signBlock.toString());
                return new SM2CertReqInfo(encReqInfo, k1ForCoSign, sm2SignBlock, certificateId);
            }
            else {
                System.out.println("genSM2CertReqInfo: response failed! code:" + root.getInt("code")
                        + ", message: " + root.getString("message"));
                throw new CryptoException(code, root.getString("message"));
            }
        }
        catch (JNIException e) {
            System.out.println("genSM2CertReqInfo: Call JNI failed! ret: " + e.getCode() + " message: " + e.getMessage() );
            throw new CryptoException(e.getCode(), "genSM2CertReqInfo: Call JNI failed! Error message: " + e.getMessage());
        }
        catch (JSONException e) {
            e.printStackTrace();
            System.out.println("genSM2CertReqInfo: JSON parse response failed! resp_body:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + resp_body);
        }
        catch (Exception e) {
            e.printStackTrace();
            System.out.println("genSM2Cert: HTTP request failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, e.getMessage() );
        }
        finally {
            if (https != 0) {
                jni.https_client_release(https);
            }
        }
    }

    /**
     * The second step of certificate apply: Send CSR's signature to co-service and get the certificate in response
     *
     * */
    public static String genSM2Cert(String userCode, String processId, SM2CertReqInfo reqInfo, String signForCRS) throws CryptoException{
        long https = 0;
        String resp_body = "";

        try {
            JSONObject reqRoot = new JSONObject();
            reqRoot.put("algorithm", "SM2");
            reqRoot.put("certificateId", reqInfo.certificateId);
            reqRoot.put("encReqInfo", reqInfo.encReqInfo);
            reqRoot.put("signData", signForCRS);
            System.out.println("genSM2Cert: req_body:" + reqRoot.toString());

            // create HTTP object
            String req_body = reqRoot.toString();
            https = jni.https_client_create(svrUrl + HTTPS_METHOD_SEND_CSR_SIG, svrCerts);
            if (https == 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_CREATE_FAILED, "jni.https_client_create() return null!");
            }

            // add common header items
            addReqHeaders(https, userCode, processId);

            // send the request in POST method
            resp_body = jni.https_post_req(https, req_body);
            System.out.println("genSM2Cert: resp: " + resp_body);

            // parse response body
            if (resp_body == null || resp_body.length() <= 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_IS_NULL,"Server response a null!");
            }
            JSONObject root = Json.stringToJson(resp_body);
            if (root == null) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_INVALID,"Server's response is unknown! resp_body:" + resp_body);
            }

            // get result from JSON
            int code = root.getInt("code");
            if (0 == code) {
                String cert = root.getString("data");
                System.out.println("genSM2Cert: cert: " + cert);
                return cert;
            }
            else {
                System.out.println("genSM2Cert: response failed! code:" + root.getInt("code")
                        + ", message: " + root.getString("message"));
                throw new CryptoException(code, root.getString("message"));
            }
        }
        catch (JNIException e) {
            System.out.println("genSM2Cert: Call JNI failed! ret: " + e.getCode() + " message: " + e.getMessage() );
            throw new CryptoException(e.getCode(), "genSM2Cert: Call JNI failed! Error message: " + e.getMessage());
        }
        catch (JSONException e){
            e.printStackTrace();
            System.out.println("genSM2Cert: JSON parse response failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + resp_body);
        }
        catch (Exception e) {
            e.printStackTrace();
            System.out.println("genSM2Cert: HTTP request failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, e.getMessage() );
        }
        finally {
            if (https != 0) {
                jni.https_client_release(https);
            }
        }
    }

    /**
     *  SM2 co-sign with co-service
     *
     * */
    public static Sm2CoSignCalcResult sm2CoSign(String userCode, String processId, String certId,
                                                String usrPin, String mdBase64, String q1Base64) throws CryptoException  {
        long https = 0;
        String resp_body = "";

        try {
            JSONObject reqRoot = new JSONObject();
            reqRoot.put("algorithm", "SM2");
            reqRoot.put("userCode", userCode);
            reqRoot.put("certificateId", certId);
            reqRoot.put("secretPin", usrPin);
            reqRoot.put("mdBase64", mdBase64);
            reqRoot.put("randNumQ", q1Base64);

            System.out.println("sm2CoSign: req_body:" + reqRoot.toString());

            // create HTTP object
            String req_body = reqRoot.toString();
            https = jni.https_client_create(svrUrl + HTTPS_METHOD_CO_SIGN, svrCerts);
            if (https == 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_CREATE_FAILED, "jni.https_client_create() return null!");
            }

            // add common header items
            addReqHeaders(https, userCode, processId);

            // send the request in GET method
            resp_body = jni.https_get_req(https, req_body);
            System.out.println("sm2CoSign: resp: " + resp_body);

            // parse response body
            if (resp_body == null || resp_body.length() <= 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_IS_NULL,"Server response a null!");
            }
            JSONObject root = Json.stringToJson(resp_body);
            if (root == null) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_INVALID,"Server's response is unknown! resp_body:" + resp_body);
            }

            // get result from JSON
            int code = root.getInt("code");
            if (0 == code) {
                JSONObject signData = root.getJSONObject("data");
                Sm2CoSignCalcResult signCalcResult = new Sm2CoSignCalcResult(signData.toString());
                System.out.println("sm2CoSign: signCalcResult: " + signCalcResult);
                return signCalcResult;
            }
            else {
                System.out.println("sm2CoSign: response failed! code:" + root.getInt("code")
                        + ", message: " + root.getString("message"));
                throw new CryptoException(code, root.getString("message"));
            }
        }
        catch (JNIException e) {
            System.out.println("sm2CoSign: Call JNI failed! ret: " + e.getCode() + " message: " + e.getMessage() );
            throw new CryptoException(e.getCode(), "sm2CoSign: Call JNI failed! Error message: " + e.getMessage());
        }
        catch (JSONException e){
            e.printStackTrace();
            System.out.println("sm2CoSign: JSON parse response failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + resp_body);
        }
        catch (Exception e) {
            e.printStackTrace();
            System.out.println("sm2CoSign: HTTP request failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, e.getMessage() );
        }
        finally {
            if (https != 0) {
                jni.https_client_release(https);
            }
        }
    }

    /**
     * get an auth code from server
     * */
    public static String genAuthCode(String userCode, String processId) throws CryptoException {
        long https = 0;
        String resp_body = "";

        try {
            JSONObject reqRoot = new JSONObject();
            reqRoot.put("userCode", userCode);
            System.out.println("genAuthCode: req_body:" + reqRoot.toString());

            // create HTTP object
            String req_body = reqRoot.toString();
            https = jni.https_client_create(svrUrl + HTTPS_METHOD_AUTH_REQ, svrCerts);
            if (https == 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_CREATE_FAILED, "jni.https_client_create() return null!");
            }

            // add common header items
            addReqHeaders(https, userCode, processId);

            // send the request in GET method
            resp_body = jni.https_get_req(https, req_body);
            System.out.println("genAuthCode: resp: " + resp_body);

            // parse response body
            if (resp_body == null || resp_body.length() <= 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_IS_NULL, "Server response a null!");
            }
            JSONObject root = Json.stringToJson(resp_body);
            if (root == null) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_INVALID, "Server's response is unknown! resp_body:" + resp_body);
            }

            // get result from JSON
            int code = root.getInt("code");
            if (0 == code) {
                String nonce = root.getString("data");
                System.out.println("genAuthCode: nonce: " + nonce);
                return nonce;
            } else {
                System.out.println("genAuthCode: response failed! code:" + root.getInt("code")
                        + ", message: " + root.getString("message"));
                throw new CryptoException(code, root.getString("message"));
            }
        } catch (JNIException e) {
            System.out.println("genAuthCode: Call JNI failed! ret: " + e.getCode() + " message: " + e.getMessage());
            throw new CryptoException(e.getCode(), "genAuthCode: Call JNI failed! Error message: " + e.getMessage());
        } catch (JSONException e) {
            e.printStackTrace();
            System.out.println("genAuthCode: JSON parse response failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + resp_body);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("genAuthCode: HTTP request failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, e.getMessage());
        } finally {
            if (https != 0) {
                jni.https_client_release(https);
            }
        }
    }

    /**
     * do an auth
     * */
    public static String doAuth(String userCode, String processId, String clientRnd, String nonce, String text, String sig) throws CryptoException {
        long https = 0;
        String resp_body = "";

        try {
            JSONObject reqRoot = new JSONObject();
            reqRoot.put("userCode", userCode);
            reqRoot.put("r", clientRnd);
            reqRoot.put("nonceToken", nonce);
            reqRoot.put("s", sig);
            System.out.println("doAuth: req_body:" + reqRoot.toString());

            // create HTTP object
            String req_body = reqRoot.toString();
            https = jni.https_client_create(svrUrl + HTTPS_METHOD_AUTH, svrCerts);
            if (https == 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_CREATE_FAILED, "jni.https_client_create() return null!");
            }

            // add common header items
            addReqHeaders(https, userCode, processId);

            // send the request in GET method
            resp_body = jni.https_get_req(https, req_body);
            System.out.println("doAuth: resp: " + resp_body);

            // parse response body
            if (resp_body == null || resp_body.length() <= 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_IS_NULL, "Server response a null!");
            }
            JSONObject root = Json.stringToJson(resp_body);
            if (root == null) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_INVALID, "Server's response is unknown! resp_body:" + resp_body);
            }

            // return response from server
            return resp_body;
        } catch (JNIException e) {
            System.out.println("doAuth: Call JNI failed! ret: " + e.getCode() + " message: " + e.getMessage());
            throw new CryptoException(e.getCode(), "doAuth: Call JNI failed! Error message: " + e.getMessage());
        } catch (JSONException e) {
            e.printStackTrace();
            System.out.println("doAuth: JSON parse response failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + resp_body);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("doAuth: HTTP request failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, e.getMessage());
        } finally {
            if (https != 0) {
                jni.https_client_release(https);
            }
        }
    }

    /**
     * do an auth
     * */
    public static boolean doSSLTest(String userCode, String processId) throws CryptoException {
        long https = 0;
        String resp_body = "";
        final int intParam = 199;
        final String strParam = "A SSL Request Test String!";
        final boolean boolParam = true;
        final int respIntParam = 991;
        final String respStrParam = "A SSL Response Test String!";
        final boolean respBoolParam = false;

        try {
            JSONObject reqRoot = new JSONObject();
            reqRoot.put("userCode", userCode);
            reqRoot.put("intParam", intParam);
            reqRoot.put("strParam", strParam);
            reqRoot.put("boolParam", boolParam);
            System.out.println("doSSLTest: req_body:" + reqRoot.toString());

            // create HTTP object
            String req_body = reqRoot.toString();
            https = jni.https_client_create(svrUrl + HTTPS_METHOD_SSL_TEST, svrCerts);
            if (https == 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_CREATE_FAILED, "jni.https_client_create() return null!");
            }

            // add common header items
            addReqHeaders(https, userCode, processId);

            // send the request in GET method
            resp_body = jni.https_get_req(https, req_body);
            System.out.println("doSSLTest: resp: " + resp_body);

            // parse response body
            if (resp_body == null || resp_body.length() <= 0) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_IS_NULL, "Server response a null!");
            }
            JSONObject root = Json.stringToJson(resp_body);
            if (root == null) {
                throw new CryptoException(IErrorCode.ERR_HTTP_RESPONSE_INVALID, "Server's response is unknown! resp_body:" + resp_body);
            }

            // get result from JSON
            int code = root.getInt("code");
            if (0 != code) {
                System.out.println("doSSLTest: response failed! code:" + root.getInt("code")
                        + ", message: " + root.getString("message"));
                return false;
            }

            // check response data
            int respInt = root.getInt("respInt");
            String respStr = root.getString("respString");
            Boolean respBool = root.getBoolean("respBool");
            return (respInt == respIntParam) && respStr.equals(respStrParam) && (respBool == respBoolParam);
        } catch (JNIException e) {
            System.out.println("doSSLTest: Call JNI failed! ret: " + e.getCode() + " message: " + e.getMessage());
            throw new CryptoException(e.getCode(), "doSSLTest: Call JNI failed! Error message: " + e.getMessage());
        } catch (JSONException e) {
            e.printStackTrace();
            System.out.println("doSSLTest: JSON parse response failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_PARSE_JSON_FAILED, "JSON parse response failed! resp_body:" + resp_body);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("doSSLTest: HTTP request failed! resp:" + resp_body);
            throw new CryptoException(IErrorCode.ERR_ENCOUNTER_AN_EXCEPTION, e.getMessage());
        } finally {
            if (https != 0) {
                jni.https_client_release(https);
            }
        }
    }
}
