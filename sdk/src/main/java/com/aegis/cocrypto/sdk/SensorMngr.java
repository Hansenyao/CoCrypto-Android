package com.aegis.cocrypto.sdk;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class SensorMngr implements SensorEventListener {
    private SensorManager sm;
    private String lightValues;
    private String accelValues;
    private String orientValues;
    private static SensorMngr sensorMngr = new SensorMngr();

    public static SensorMngr getInstance() {
        return sensorMngr;
    }

    public void init(Context ctx) {
        sm =  (SensorManager) ctx.getSystemService(ctx.SENSOR_SERVICE);

        // 注册光线传感器
        sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_LIGHT), SensorManager.SENSOR_DELAY_FASTEST);
        // 注册加速度传感器
        sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_FASTEST);
        // 注册方向传感器
        sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_ORIENTATION), SensorManager.SENSOR_DELAY_FASTEST);
    }

    public void release() {
        sm.unregisterListener(this);
    }

    /**
     *  return current light values
     * */
    public String getLightValues() {
        return lightValues;
    }

    /**
     *  return current accel values
     * */
    public String getAccelValues() {
        return accelValues;
    }

    /**
     *  return current orient values
     * */
    public String getOrientValues() {
        return orientValues;
    }

    /**
     *  use device's rand factors to encrypt raw rand number
     * */
    public byte[] encryptRandNum(byte[] rand) {
        final int ENCRYPT_ROUND = 64;
        String timeValues = Long.toString(System.currentTimeMillis());
        String totalValues = "Time Values:" + timeValues +
                ";Light Values：" + lightValues +
                ";Accel Values：" + accelValues +
                ";Orient Values：" + orientValues;

        // use md as SM4_CBC key and iv
        byte[] sm4_key = new byte[16];
        byte[] sm4_iv = new byte[16];
        byte[] md = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), totalValues.getBytes(), null, null);
        System.arraycopy(md, 0, sm4_key, 0, 16);
        System.arraycopy(md, 16, sm4_iv, 0, 16);

        // do encrypt
        byte[] result = rand;
        byte[] inputData = new byte[rand.length + (16-rand.length%16)];
        int currentRound = 0;
        do {
            System.arraycopy(result, 0, inputData, 0, result.length);
            result = CoCrypto.jni.symm_encrypt(CoCryptoLib.SYMM_ALG.SM4_CBC.getVal(),
                                sm4_key, sm4_iv, CoCryptoLib.SYMM_PADDING.NONE.getVal(), inputData);
        } while (currentRound++ < ENCRYPT_ROUND);
        return result;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {
            case Sensor.TYPE_LIGHT:     // 处理光线传感器传回的数据
                lightValues = "L:" + event.values[0];
                break;
            case Sensor.TYPE_ACCELEROMETER: // 处理加速度传感器传回的数据
                accelValues = "X:" + event.values[0]  + ";Y:" + event.values[1] + ";Z:" + event.values[2];
                break;
            case Sensor.TYPE_ORIENTATION: // 处理方向传感器传回的数据
                orientValues = "X:" + event.values[0]  + ";Y:" + event.values[1] + ";Z:" + event.values[2];
                break;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }
}
