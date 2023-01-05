package com.aegis.cocrypto.app;

public class Tools {
    private static byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }
    public static byte[] HexStringToBytes(String hex) {
        if ((hex == null) || (hex.equals(""))){
            return null;
        }
        else if (hex.length()%2 != 0){
            return null;
        }
        else{
            hex = hex.toUpperCase();
            int len = hex.length()/2;
            byte[] b = new byte[len];
            char[] hc = hex.toCharArray();
            for (int i=0; i<len; i++){
                int p=2*i;
                b[i] = (byte) (charToByte(hc[p]) << 4 | charToByte(hc[p+1]));
            }
            return b;
        }
    }

    public static String BytesToHexString(byte[] b) {
        String r = "";

        for (int i = 0; i < b.length; i++) {
            String hex = Integer.toHexString(b[i] & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            r += hex.toUpperCase();
        }

        return r;
    }

    public static String BytesToBinString(byte[] b) {
        String r = "";

        for (int i = 0; i < b.length; i++) {
            String bin = Integer.toBinaryString(b[i] & 0xFF);
            for (int j = 0; j < 8-bin.length(); j++) {  // padding to 8 bits
                r += "0";
            }
            r += bin;
        }
        return r;
    }
}
