package com.Tasks.Task1;


public class InitialClaas {
    public static void main(String[] args) {

        byte[] startArray = {(byte) 0xCF, 0x05, (byte) 0xCF, (byte) 0xCF, (byte) 0xCF, (byte) 0xCF};
        byte[] encodeArray = RLE.encoder(startArray);
        byte[] decodeArray = RLE.decoder(encodeArray);

        System.out.print("start: ");
        for (byte val : startArray) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println();
        System.out.print("encode: ");
        printByteLine(encodeArray, false,8,8);

        System.out.println();
        System.out.print("decode: ");
        for (byte val : decodeArray) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println("\n===========================================\n");

        byte[] test1 = {(byte)0xCF, (byte)0xCF, (byte)0xCF, (byte)0xCF, (byte)0xCF};
        byte[] test1Encode = RLE.newEncoderWithOlderBit(test1);
        byte[] test1Decode = RLE.newDecoderWithOlderBit(test1Encode);

        System.out.print("test1: ");
        for (byte val : test1) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println();
        System.out.print("test1Encode: ");
        printByteLine(test1Encode, true,8,8);

        System.out.println();
        System.out.print("test1Decode: ");
        for (byte val : test1Decode) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println("\n===========================================\n");


        byte[] test2 = {(byte)0xCF, (byte)0xCE, (byte)0xCF, (byte)0xCE, (byte)0xCF};
        byte[] test2Encode = RLE.newEncoderWithOlderBit(test2);
        byte[] test2Decode = RLE.newDecoderWithOlderBit(test2Encode);


        System.out.print("test2: ");
        for (byte val : test2) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println();
        System.out.print("test2Encode: ");
        printByteLine(test2Encode, true, 8,8);

        System.out.println();
        System.out.print("test2Decode: ");
        for (byte val : test2Decode) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println("\n===========================================\n");

        byte[] test3 = {(byte)0xCF, (byte)0xCE, (byte)0xCF, (byte)0xCE,
                (byte)0xCF, (byte)0xCF, (byte)0xCF, (byte)0xCF,
                (byte)0xCF, (byte)0xCF};

        byte[] test3Encode = RLE.newEncoderWithOlderBit(test3);
        byte[] test3Decode = RLE.newDecoderWithOlderBit(test3Encode);

        System.out.print("test3: ");
        for (byte val : test3) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println();
        System.out.print("test3Encode: ");
        printByteLine(test3Encode, true,8,8);

        System.out.println();
        System.out.print("test3Decode: ");
        for (byte val : test3Decode) {
            System.out.printf("0x%02X ", val & 0xFF);
        }

        System.out.println("\n===========================================\n");

        System.out.println("testMsMc1: Ms=16, Mc=8");
        byte[] testMsMc1 = {(byte)0xCF, (byte)0xCE, (byte)0xCF, (byte)0xCE, (byte)0xCF, (byte)0xCE};

        byte[] testMsMc1Encode = RLE.encoderWithMsMc(testMsMc1, 16, 8);
        byte[] testMsMc1Decode = RLE.decoderWithMsMc(testMsMc1Encode, 16, 8);

        System.out.print("testMsMc1: ");
        for (byte val : testMsMc1) {
            System.out.printf("0x%02X ", val & 0xFF);
        }
        System.out.println();
        System.out.print("testMsMc1Encode:  ");
        printByteLine(testMsMc1Encode,true,16,8);
        System.out.println();
        System.out.print("testMsMc1Decode:  ");
        for (byte val : testMsMc1Decode) {
            System.out.printf("0x%02X ", val & 0xFF);
        }
        System.out.println("\n===========================================\n");
        System.out.println("testMsMc2: Ms=24, Mc=8");
        byte[] testMsMc2 = {(byte)0xCF, (byte)0xCE, (byte)0xCF, (byte)0xCF, (byte)0xCE, (byte)0xCF};

        byte[] testMsMc2Encode = RLE.encoderWithMsMc(testMsMc2, 24, 8);
        byte[] testMsMc2Decode = RLE.decoderWithMsMc(testMsMc2Encode, 24, 8);

        System.out.print("testMsMc2: ");
        for (byte val : testMsMc2) {
            System.out.printf("0x%02X ", val & 0xFF);
        }
        System.out.println();
        System.out.print("testMsMc2Encode:  ");
        printByteLine(testMsMc2Encode,true,24,8);
        System.out.println();
        System.out.print("testMsMc2Decode:  ");
        for (byte val : testMsMc2Decode) {
            System.out.printf("0x%02X ", val & 0xFF);
        }
        System.out.println("\n===========================================\n");

    }

    public static void printByteLine(byte[] byteLine, boolean flag, int Ms, int Mc) {
        if (!flag) { // дефолт RLE
            for (int i = 0; i < byteLine.length - 1; i += 2) {
                int count = byteLine[i] & 0xFF;
                int val = byteLine[i + 1] & 0xFF;
                System.out.printf("[0x%02X 0x%02X] ", count, val);
            }
            return;
        }

        int bytesMc = Mc / 8;
        int bytesMs = Ms / 8;

        int i = 0;
        int flagMask = 1 << (Mc - 1);

        while (i < byteLine.length) {
            if (i + bytesMc > byteLine.length) {
                System.out.print("[BROKEN_FLAG] ");
                break;
            }
            int flagValue = 0;
            for (int b = 0; b < bytesMc; b++) {
                flagValue = (flagValue << 8) | (byteLine[i + b] & 0xFF);
            }
            i += bytesMc;
            boolean isUnique = (flagValue & flagMask) != 0;
            if (!isUnique) { // повторки
                int count = flagValue;
                if (i + bytesMs > byteLine.length) {
                    System.out.printf("[0x%02X ...] ", count);
                    break;
                }
                System.out.printf("[0x%02X ", count);
                for (int b = 0; b < bytesMs; b++) {
                    int val = byteLine[i + b] & 0xFF;
                    if (val == 0x00) {
                        System.out.print("??");
                    } else {
                        System.out.printf("0x%02X", val);
                    }
                    if (b < bytesMs - 1) System.out.print(" ");
                }
                System.out.print("] ");
                i += bytesMs;
            } else { // уникальные
                int length = flagValue & (flagMask - 1);
                System.out.printf("[0x%02X [", length);
                for (int j = 0; j < length; j++) {
                    if (i + bytesMs > byteLine.length) {
                        System.out.print("...");
                        break;
                    }
                    for (int b = 0; b < bytesMs; b++) {
                        System.out.printf("0x%02X", byteLine[i + b] & 0xFF);
                        if (b < bytesMs - 1) System.out.print(" ");
                    }

                    if (j < length - 1) System.out.print(" ");
                    i += bytesMs;
                }
                System.out.print("]] ");
            }
        }
    }
}

