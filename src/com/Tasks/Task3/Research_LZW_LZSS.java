package com.Tasks.Task3;

/*
Исследовать как меняется коэффициент сжатия и время работы программы
в зависимости от размера буфера и размера словаря для алгоритмов LZSS и LZW.
*/

import java.util.ArrayList;

public class Research_LZW_LZSS {
    public static void main(String[] args) {

        byte[] input = ("ABCABCABCDABCABEABCABCABCDABCABEABCABCABCDABCABE"
                + "ABCABCABCDABCABEABCABCABCDABCABE" +
                "ABCABCABCDABCABEABCABCABCDABCABEABCABCABCDABCABE\"\n" +
                "                + \"ABCABCABCDABCABEABCABCABCDABCABE" +
                "ABCABCABCDABCABEABCABCABCDABCABEABCABCABCDABCABE\"\n" +
                "                + \"ABCABCABCDABCABEABCABCABCDABCABE" +
                "ABCABCABCDABCABEABCABCABCDABCABEABCABCABCDABCABE\"\n" +
                "                + \"ABCABCABCDABCABEABCABCABCDABCABE" +
                "ABCABCABCDABCABEABCABCABCDABCABEABCABCABCDABCABE\"\n" +
                "                + \"ABCABCABCDABCABEABCABCABCDABCABE").getBytes();

        System.out.println("LZSS TESTS");
        int[] buffers = {4, 8, 16, 32, 64, 128, 256, 512};
        for (int b : buffers) {
            testLZSS(input, b);
        }

        System.out.println("\nLZW TESTS");
        int[] dicts = {256, 512, 1024, 2048, 4096, 8192, 16384};
        for (int d : dicts) {
            testLZW(input, d);
        }
    }
    public static int sizeOfLZSS(ArrayList<int[]> encoded) { // расчет размера LZSS
        int size = 0;
        for (int[] meta : encoded) {
            if (meta[0] == 0) {
                size += 1 + 1; // flag + symbol
            } else {
                size += 1 + 4 + 4; // flag + offset + length
            }
        }
        return size;
    }
    public static void testLZSS(byte[] input, int bufferSize) {
        long start = System.nanoTime();
        ArrayList<int[]> encoded = null;
        for (int i = 0; i < 1000; i++) {
            encoded = LZSS.encodeLZSS(input, bufferSize);
        }
        long end = System.nanoTime();
        long timeMs = (end - start) / 1_000_000;
        int inputSize = input.length;
        int outputSize = sizeOfLZSS(encoded);
        double ratio = (double) inputSize / outputSize;
        System.out.printf("LZSS | buffer=%4d | time=%6d ms | ratio=%.3f\n", bufferSize, timeMs, ratio);
    }

    public static void testLZW(byte[] input, int maxDictSize) {
        long start = System.nanoTime();
        ArrayList<Integer> encoded = null;
        for (int i = 0; i < 1000; i++) {
            encoded = LZW.encodeLZWLimitedDictionary(input, maxDictSize);
        }
        long end = System.nanoTime();
        long timeMs = (end - start) / 1_000_000;
        int inputSize = input.length;
        int outputSize = encoded.size() * 4; // int = 4 bytes
        double ratio = (double) inputSize / outputSize;
        System.out.printf("LZW  | dict=%5d | time=%6d ms | ratio=%.3f\n", maxDictSize, timeMs, ratio);
    }
}
