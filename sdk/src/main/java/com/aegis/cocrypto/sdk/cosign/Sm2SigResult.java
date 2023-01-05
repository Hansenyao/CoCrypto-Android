package com.aegis.cocrypto.sdk.cosign;

public class Sm2SigResult {
    public byte[] r;
    public byte[] s;
    public Sm2SigResult(){
    }
    public Sm2SigResult(byte[] r, byte[] s){
        this.r = r;
        this.s = s;
    }
}
