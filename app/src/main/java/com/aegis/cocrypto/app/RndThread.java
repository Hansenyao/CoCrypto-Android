package com.aegis.cocrypto.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RndThread extends Thread {
    private String rndFilePath = "";
    private int rndFileSize = 0;
    private int rndFileCount = 0;
    private boolean isBinString = false;
    private Handler handler;


    public RndThread(String path, int size, int cout, boolean isBinStr, Handler handler) {
        this.rndFilePath = path;
        this.rndFileSize = size * 1024; //KBytes -> bytes
        this.rndFileCount = cout;
        this.isBinString = isBinStr;
        this.handler = handler;
    }

    @Override
    public void run() {
        try {
            final int MAX_RND_BYTES_PER_TIME = 32;
            for (int i = 0; i < rndFileCount; i++) {
                String fileName = String.format("%04d.txt", i + 1);
                File file = new File(rndFilePath + fileName);
                file.deleteOnExit();
                file.createNewFile();
                RandomAccessFile raf = new RandomAccessFile(file, "rwd");

                // send message for current index
                Message msg = new Message();
                Bundle data = new Bundle();
                data.putString("value", String.format("%d", i+1));
                msg.setData(data);
                msg.what = 1;
                boolean b = handler.sendMessage(msg);

                // generate rand number and write to file
                int rand_len = 0;
                int left_size = rndFileSize;
                do {
                    rand_len = (left_size > MAX_RND_BYTES_PER_TIME) ? MAX_RND_BYTES_PER_TIME : left_size;
                    byte[] rnd = MainActivity.coCryptoLib.genRandNum(rand_len, false);
                    if (isBinString) {
                        String binString = Tools.BytesToBinString(rnd);
                        raf.write(binString.getBytes());
                    }
                    else {
                        raf.write(rnd);
                    }
                    left_size -= rand_len;
                } while (left_size > 0);
                raf.close();
            }
        }catch (IOException e) {
            e.printStackTrace();

            // send exception message
            Message msg = new Message();
            Bundle data = new Bundle();
            data.putString("value", e.getMessage());
            msg.setData(data);
            msg.what = 0;
            handler.sendMessage(msg);
            return;
        }

        // send OK message
        Message msg = new Message();
        Bundle data = new Bundle();
        data.putString("value", "OK");
        msg.setData(data);
        msg.what = 2;
        handler.sendMessage(msg);
    }
}
