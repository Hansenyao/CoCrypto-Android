package com.aegis.cocrypto.sdk;

import com.aegis.cocrypto.sdk.cosign.*;

class JNICrypto {
    private static ILogCallback ILog = null;

    static  {
        System.loadLibrary( "aegis-cocrypto");
    }
    public static JNICrypto getInstance(){
        JNICrypto jni = new JNICrypto();
        return jni;
    }
    /**
     * Log print function, it'll be called by JNI C++ code.
     * */
    public static int printLog(int level, String tag, String text) {
        if (ILog != null) {
            return ILog.printLog(level, tag, text);
        }
        return 0;
    }
    /**
     * Set log output callback function
     * */
    public void setLogCallback(ILogCallback callback) {
        this.ILog = callback;
    }
    public native byte[] gen_random(int size) throws JNIException;
    public native boolean random_poker_detect(byte[] rnd, int M) throws JNIException;
    public native Sm2Keypair gen_sm2_keypair() throws JNIException;
    public native byte[] gen_sm2_prikey_D() throws JNIException;
    public native byte[] calc_sm2_pubkey_P1(byte[] d1) throws JNIException;
    public native byte[] calc_sm2_pubkey_P(byte[] d2, byte[] P1) throws JNIException;
    public native Sm2CoSignInitResult sm2_cosign_calc_Q1() throws JNIException;
    public native Sm2CoSignCalcResult sm2_cosign_calc_r(byte[] d2, byte[] Q1, byte[] e) throws JNIException;
    public native byte[] sm2_cosign_calc_s(byte[] d1, byte[] k1, byte[] r, byte[] s2, byte[]s3) throws JNIException;
    public native byte[] sm2_ext_prikey_sign(byte[] prikey, byte[] e) throws JNIException;
    public native boolean sm2_verify_sign(byte[] pubkey, byte[] e, byte[] der_sig) throws JNIException;
    public native byte[] sm2_sign_encode(byte[] r, byte[] s) throws JNIException;
    public native Sm2SigResult sm2_sign_decode(byte[] der_sig) throws JNIException;
    public native byte[] sm2_ext_prikey_decrypt(byte[] prikey, byte[] cipher, boolean der) throws JNIException;
    public native byte[] sm2_pubkey_encrypt(byte[] pubkey, byte[] plain, boolean der) throws JNIException;
    public native byte[] digest( int alg, byte[] data, byte[] pubkey, byte[] id ) throws JNIException;
    public native long digest_init( int alg,  byte[] pubkey, byte[] id ) throws JNIException;
    public native void digest_update( long ctx, byte[] data ) throws JNIException;
    public native byte[] digest_finish( long ctx ) throws JNIException;
    public native void digest_ctx_free( long ctx ) throws JNIException;
    public native byte[] digest_kdf( int alg, byte[] secret, byte[] salt, int req_size) throws JNIException;
    public native byte[] symm_encrypt( int alg, byte[] key, byte[] iv, int pad, byte[] data ) throws JNIException;
    public native byte[] symm_decrypt( int alg, byte[] key, byte[] iv, int pad, byte[] data ) throws JNIException;
    public native long symm_init( int alg, boolean enc, byte[] key, byte[] iv, int pad ) throws JNIException;
    public native byte[] symm_update( long ctx, byte[] data ) throws JNIException;
    public native byte[] symm_finish( long ctx ) throws JNIException;
    public native void symm_ctx_free( long ctx ) throws JNIException;
    public native boolean random_self_test() throws JNIException;
    public native boolean sm2_sign_self_test() throws JNIException;
    public native boolean digest_self_test( int alg ) throws JNIException;
    public native boolean symm_self_test( int alg ) throws JNIException;
    public native long x509_decode( byte[] cert ) throws JNIException;
    public native String x509_get_info( long handle ) throws JNIException;
    public native byte[] x509_get_pubkey( long handle ) throws JNIException;
    public native String x509_get_value_by_oid( long handle, String oid ) throws JNIException;
    public native boolean x509_verify_sign_md( long handle, int alg, byte[] md, byte[] sig ) throws JNIException;
    public native void x509_free( long handle ) throws JNIException;
    public native void test_show() throws JNIException;
}
