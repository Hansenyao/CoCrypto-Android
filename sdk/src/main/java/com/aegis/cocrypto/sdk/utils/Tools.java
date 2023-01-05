package com.aegis.cocrypto.sdk.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Tools {

    public static void resetBuffer(byte[] buff) {
        final byte[] COVER_BUF = hexToBytes("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF"); // 16 bytes

        int resetSize = 0;
        do {
            int leftSize = buff.length - resetSize;
            if (leftSize > COVER_BUF.length) {
                System.arraycopy(COVER_BUF, 0, buff, resetSize, COVER_BUF.length);
                resetSize += COVER_BUF.length;
            }
            else {
                System.arraycopy(COVER_BUF, 0, buff, resetSize, leftSize);
                resetSize += leftSize;
            }
        }while (resetSize < buff.length);
    }

    public static void printHex(byte[] buff) {
        for(int i=0;i<buff.length;i++){
            System.out.format( "%02X", buff[i] );
        }
    }

    public static String getProcessId(String usrCode) {
        long now = System.currentTimeMillis();
        SimpleDateFormat format=new SimpleDateFormat("yyyyMMDD-HH-mm-ss");
        Date date = new Date(now);
        return String.format("%s-%s", usrCode, format.format(date));
    }

    public static byte[] hexToBytes(String hex) {
        if (hex.length() < 1) {
            return null;
        } else {
            byte[] result = new byte[hex.length() / 2];
            int j = 0;
            for(int i = 0; i < hex.length(); i+=2) {
                result[j++] = (byte)Integer.parseInt(hex.substring(i,i+2), 16);
            }
            return result;
        }
    }

    public static String bytesToHex(byte[] b) {
        StringBuffer sb = new StringBuffer();
        for(int i = 0; i < b.length; i++) {
            String hex = Integer.toHexString(b[i] & 0xFF);
            if(hex.length() < 2) {
                hex = "0" + hex;
            }
            sb.append(hex.toUpperCase());
        }

        return sb.toString();
    }
}
