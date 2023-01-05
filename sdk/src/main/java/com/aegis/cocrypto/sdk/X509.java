package com.aegis.cocrypto.sdk;

import java.util.Base64;

public class X509 {
    private long handle = 0;

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        if (handle != 0) {
            CoCrypto.jni.x509_free(handle);
            handle = 0;
        }
    }

    public int decode(String b64)
    {
        try {
            byte[] x509Cert = Base64.getDecoder().decode(b64);
            handle = CoCrypto.jni.x509_decode(x509Cert);
            return IErrorCode.ERR_OK;
        }
        catch (JNIException e) {
            e.printStackTrace();
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    public String getInfo()
    {
        if (handle == 0) {
            throw new CryptoException(IErrorCode.ERR_INVALID_CALL, "handle is null!");
        }
        try {
            return CoCrypto.jni.x509_get_info(handle);
        }
        catch (JNIException e) {
            e.printStackTrace();
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }

    public byte[] getPublicKey()
    {
        if (handle == 0) {
            throw new CryptoException(IErrorCode.ERR_INVALID_CALL, "handle is null!");
        }
        try {
            return CoCrypto.jni.x509_get_pubkey(handle);
        }
        catch (JNIException e) {
            e.printStackTrace();
            throw new CryptoException(e.getCode(), e.getMessage());
        }
    }
}
