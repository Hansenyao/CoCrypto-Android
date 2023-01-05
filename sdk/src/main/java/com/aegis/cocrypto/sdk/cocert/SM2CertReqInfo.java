package com.aegis.cocrypto.sdk.cocert;

import com.aegis.cocrypto.sdk.cosign.Sm2CoSignCalcResult;

import java.security.PublicKey;

public class SM2CertReqInfo {
    public String encReqInfo;       // a encrypted req info data returned by server
    public Sm2CoSignCalcResult signBlock;        // (r, s2, s3) for CSR returned by server
    public String k1ForCoSign;
    public String certificateId;    // certificate id returned by server

    public SM2CertReqInfo(String reqInfo, String k1, Sm2CoSignCalcResult signBlock, String certId) {
        this.encReqInfo = reqInfo;
        this.k1ForCoSign = k1;
        this.signBlock = signBlock;
        this.certificateId = certId;
    }
    public String getEncReqInfo() {
        return this.encReqInfo;
    }
    public String getK1ForCoSign() {
        return this.k1ForCoSign;
    }
    public Sm2CoSignCalcResult getSignBlock() {
        return this.signBlock;
    }
    public String getCertificateId() {
        return this.certificateId;
    }
}
