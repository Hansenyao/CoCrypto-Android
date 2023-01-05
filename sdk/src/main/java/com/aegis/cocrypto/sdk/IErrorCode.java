package com.aegis.cocrypto.sdk;

/*
* Error codes definition for aegis-cocrypto-sdk library
* */
public interface IErrorCode {
    static int ERR_BASE = 31904;

    static int ERROR_CODE(int subCode) {
        return Integer.parseInt(String.format("%d%03d", ERR_BASE, subCode));
    }

    int ERR_OK = 0;
    int ERR_INVALID_PARAM = ERROR_CODE(1);
    int ERR_INVALID_CALL = ERROR_CODE(2);
    int ERR_FAILED_TO_MALLOC = ERROR_CODE(3);
    int ERR_MEET_AN_EXCEPTION = ERROR_CODE(4);
    int ERR_BUFF_TOO_SMALL = ERROR_CODE(5);
    int ERR_FUNCTION_NOT_SUPPORT = ERROR_CODE(6);
    int ERR_ALG_NOT_SUPPORTED = ERROR_CODE(7);
    int ERR_ENCOUNTER_AN_EXCEPTION = ERROR_CODE(6);
    int ERR_PARSE_JSON_FAILED = ERROR_CODE(7);
    int ERR_HTTP_CREATE_FAILED = ERROR_CODE(8);
    int ERR_HTTP_REQUEST_FAILED = ERROR_CODE(9);
    int ERR_HTTP_RESPONSE_IS_NULL = ERROR_CODE(10);
    int ERR_HTTP_RESPONSE_INVALID = ERROR_CODE(11);
    int ERR_NO_PRIKEY_IN_LOCAL = ERROR_CODE(12);
    int ERR_NO_CERTIFICATE_IN_LOCAL = ERROR_CODE(13);
    int ERR_DECRYPT_PRIKEY_FAILED = ERROR_CODE(14);
    int ERR_INCORRECT_PIN = ERROR_CODE(15);
    int ERR_USER_NOT_EXIST = ERROR_CODE(16);

}
