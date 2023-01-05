package com.aegis.cocrypto.sdk;

import java.math.BigInteger;
import java.util.Base64;

/**
 *  软件随机数发生器，基于《GM/T 0105-2021软件随机数发生器设计指南》中的SM3随机数生成器实现。
 *
 *  主要常量：
 *      seedlen = 440
 *      outlen = 256
 *      min_entropy = 256
 *
 *  每次生成的随机数长度，最大不超过256比特(32字节)
 * */
public class RandGenerator {
    private SensorMngr sensorMngr;
    private RandStatus randStatus = new RandStatus();
    final private int seedlen = 440;
    final static public int MAX_RAND_BITS_SIZE = 256;
    private class RandStatus {
        public String V;
        public String C;
        public int reseed_counter;
        public int last_reseed_time;
        final public int reseed_interval_in_counter = 2^10;
        final public int reseed_interval_in_time = 60;  //in S
    };

    /**
     *  公共的初始化函数，应用通过调用该函数对随机数发生器进行初始化
     *
     *  initString: 初始化输入，可选
     *
     * */
    public boolean initialize(String initString, SensorMngr sensorMngr) {
        this.sensorMngr = sensorMngr;
        String currentTime = String.format("%d", System.currentTimeMillis());
        return SM3_RNG_Instantiate(initString, currentTime);
    }

    /**
     *  公共的随机数生成函数，应用通过调用该函数从随机数发生器获取最终的随机数
     *
     *  randSize: 生成随机数的长度，in bytes
     *  initString: 初始化输入，可选
     *
     * */
    public byte[] genRand(int randSize, String saltString) {
        return SM3_RNG_Generate(8 * randSize, saltString);
    }

    /**
     *  初始化函数，用来初始化随机数发生的初始状态
     * */
    private boolean SM3_RNG_Instantiate(String personalization_string, String nonce) {
        final int minEntropy = 512;
        final int minLength = 512;
        final int maxLength = 1024;

        if (nonce.isEmpty()) {
            return false;
        }

        // get entropy input data
        String entropy = Get_entropy(minEntropy, minLength, maxLength);

        // calc initialize seed
        String seed = SM3_df(entropy+nonce+personalization_string, seedlen);

        // update status
        randStatus.V = seed;
        randStatus.C = SM3_df(Integer.toString(0) + seed, seedlen);
        randStatus.reseed_counter = 1;
        randStatus.last_reseed_time = (int)System.currentTimeMillis()/1000;

        return true;
    }

    /**
     *  重播种子函数，用来生成新的种子、更新内部状态
     * */
    private boolean SM3_RNG_Reseed(String entropy_input, String additional_input) {
        if (entropy_input.isEmpty()) {
            return false;
        }

        // get new seed
        String seed = SM3_df(Integer.toString(1) + entropy_input + randStatus.V + additional_input, seedlen);

        // update status
        randStatus.V = seed;
        randStatus.C = SM3_df(Integer.toString(0) + seed, seedlen);
        randStatus.reseed_counter = 1;
        randStatus.last_reseed_time = (int)System.currentTimeMillis()/1000;

        return true;
    }

    /**
     *  输出函数，用来生成最终的随机数
     * */
    private byte[] SM3_RNG_Generate(int requested_number_of_bits, String additional_input) {
        if (requested_number_of_bits <= 0 || requested_number_of_bits > MAX_RAND_BITS_SIZE) {
            return null;
        }

        // need to reseed
        long currentTime = System.currentTimeMillis() / 1000;
        if (randStatus.reseed_counter > randStatus.reseed_interval_in_counter ||
                (currentTime - randStatus.last_reseed_time) > randStatus.reseed_interval_in_time) {
            String entropy_input = Get_entropy(512,512,1024);
            if (!SM3_RNG_Reseed(entropy_input, additional_input)) {
                return null;
            }
        }

        try {
            // calc rand numbers
            byte[] data = new byte[1 + randStatus.V.getBytes().length + additional_input.getBytes().length];
            data[0] = 0x02;
            System.arraycopy(randStatus.V.getBytes(), 0, data, 1, randStatus.V.getBytes().length);
            System.arraycopy(additional_input.getBytes(), 0, data, 1 + randStatus.V.getBytes().length, additional_input.getBytes().length);
            byte[] W = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), data, null, null);

            // calc V = (V + W) mod 2^seedlen
            BigInteger bigW = new BigInteger(W);
            BigInteger bigV = new BigInteger(randStatus.V.getBytes());
            BigInteger tmp1 = bigV.add(bigW);
            BigInteger tmp2 = (BigInteger.valueOf(2)).pow(seedlen);
            BigInteger tmp3 = tmp1.mod(tmp2);
            randStatus.V = tmp3.toString();

            // result = SM3(V)
            byte[] result = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), randStatus.V.getBytes(), null, null);
            byte[] rand = new byte[requested_number_of_bits / 8];
            System.arraycopy(result, 0, rand, 0, requested_number_of_bits / 8);

            // update status
            String temp = Integer.toString(3) + randStatus.V;
            byte[] H = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), temp.getBytes(), null, null);
            BigInteger bigH = new BigInteger(H);
            BigInteger bigC = new BigInteger(randStatus.C.getBytes());
            bigV = new BigInteger(randStatus.V.getBytes());
            tmp1 = bigV.add(bigH);
            tmp1 = tmp1.add(bigC);
            tmp1 = tmp1.add(BigInteger.valueOf(randStatus.reseed_counter));
            tmp3 = tmp1.mod(tmp2);
            randStatus.V = tmp3.toString();
            randStatus.reseed_counter += 1;

            return rand;
        }
        catch (JNIException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * 获取熵源数据
     * entropy_input = sys_rand||sensor_data||hardware_rand
     * 其中：sensor_data为传感器数据，具体为：sensor_data=L||A||O
     *
     * min_entropy: 最小熵值要求，本发生器取值256比特
     * min_length: 熵源数据的最小长度
     * min_length: 熵源数据的最大长度
     *
     * 返回: 熵源数据
     * */
    private String Get_entropy(int min_entropy, int min_length, int max_length) {
        String senseorData = "";
        final int MAX_ENTROPY_INPUT_LEN = 1024;
        final int MIN_ENTROPY_VALUE = 256;

        if (min_entropy < MIN_ENTROPY_VALUE) {
            return "";
        }
        if (min_length < MIN_ENTROPY_VALUE || min_length > max_length) {
            return "";
        }
        if (max_length > MAX_ENTROPY_INPUT_LEN) {
            return "";
        }

        // 获取传感器随机性数据(可选)
        senseorData = sensorMngr.getLightValues();
        senseorData += sensorMngr.getAccelValues();
        senseorData += sensorMngr.getOrientValues();

        byte[] sysRand;
        try {
            // 获取系统随机数，不少于256bits
            int sysRandByteSize = Math.max(min_length / 8 - senseorData.getBytes().length, MIN_ENTROPY_VALUE / 8);
            sysRand = CoCrypto.jni.gen_random(sysRandByteSize);
        }
        catch (JNIException e) {
            e.printStackTrace();
            return "";
        }

        // 获取服务端硬件随机数(可选)
        String hwRandStr = "";
        try {
            String hwRandB64 = CoService.genRandom("Get_entropy", MIN_ENTROPY_VALUE / 8);
            byte[] hwRand = Base64.getDecoder().decode(hwRandB64);
            hwRandStr = new String(hwRand);
        }
        catch (CryptoException e) {
            e.printStackTrace();
        }

        return new String(sysRand) + senseorData + hwRandStr;
    }

    /**
     *  SM3派生函数
     *
     *  input_string: 派生的原数据
     *  no_of_bits_to_return: 设置的派生数据结果长度，in bytes
     *
     *  返回: 结果数据
     * */
    private String SM3_df(String input_string, int number_of_bits_to_return) {
        byte[] returnSize = new byte[4];
        byte[] counter = new byte[4];
        byte[] data = new byte[4 + 4 + input_string.getBytes().length];
        int leftBytes = number_of_bits_to_return / 8;
        String outString = "";
        final int MD_BYTE_SIZE = 256 / 8;

        if (input_string.isEmpty()) {
            return "";
        }

        returnSize[3] = (byte) (number_of_bits_to_return & 0xFF);
        returnSize[2] = (byte) ((number_of_bits_to_return >> 8) & 0xFF);
        returnSize[1] = (byte) ((number_of_bits_to_return >> 16) & 0xFF);
        returnSize[0] = (byte) ((number_of_bits_to_return >> 24) & 0xFF);

        try {
            String tmp_string;
            for (int i = 1; ; i++) {
                counter[3] = (byte) (i & 0xFF);
                counter[2] = (byte) ((i >> 8) & 0xFF);
                counter[1] = (byte) ((i >> 16) & 0xFF);
                counter[0] = (byte) ((i >> 24) & 0xFF);

                //SM3(counter||returnSize||input_string)
                System.arraycopy(counter, 0, data, 0, 4);
                System.arraycopy(returnSize, 0, data, 4, 4);
                System.arraycopy(input_string.getBytes(), 0, data, 4 + 4, input_string.getBytes().length);
                byte[] tmp = CoCrypto.jni.digest(CoCryptoLib.DIGEST_ALG.SM3.getVal(), data, null, null);

                if (leftBytes > MD_BYTE_SIZE) {
                    tmp_string = new String(tmp, 0, MD_BYTE_SIZE);
                    outString += tmp_string;
                    leftBytes -= MD_BYTE_SIZE;
                } else {
                    tmp_string = new String(tmp, 0, leftBytes);
                    outString += tmp_string;
                    break;
                }
            }
        }
        catch (JNIException e) {
            e.printStackTrace();
        }

        return outString;
    }
}
