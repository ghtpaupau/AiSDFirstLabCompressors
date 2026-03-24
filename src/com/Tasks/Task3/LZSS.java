package com.Tasks.Task3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LZSS {
    public static void main(String[] args) {
        byte[] input = "ABCABCABCDABCABE".getBytes();
        System.out.println("input: ");
        System.out.println(Arrays.toString(input));
        int bufferSize = 6;

        ArrayList<int[]> encoded = LZSS.encodeLZSS(input, bufferSize);
        System.out.println("encoded: ");
        for (int[] val : encoded) {
            System.out.println(Arrays.toString(val) + ", ");
        }

        byte[] decoded = LZSS.decodeLZSS(encoded);
        System.out.println("decoded: ");
        System.out.println(Arrays.toString(decoded));

        boolean flag = true;
        for (int i = 0; i < decoded.length; ++i) {
            if (input[i] != decoded[i]) {
                flag = false;
            }
        }

        System.out.println("inputArray equals decoded: " + flag);


    }

    private static final int MIN_LEN_OF_MATCH = 2;

    public static ArrayList<int[]> encodeLZSS(byte[] byteLine, int bufferSize) {
        ArrayList<int[]> metaData = new ArrayList<>();
        int pos = 0;

        while (pos < byteLine.length) {
            int bestOffset = 0;
            int bestLength = 0;
            int start = Math.max(0, pos - bufferSize);

            for (int i = pos - 1; i >= start; i--) {
                int length = 0;
                while (pos + length < byteLine.length &&
                        byteLine[i + length] == byteLine[pos + length]) {

                    length++;
                    if (i + length >= pos)
                        break;
                }
                if (length > bestLength) {
                    bestLength = length;
                    bestOffset = pos - i;
                }
            }
            if (bestLength < MIN_LEN_OF_MATCH) { // совпадение короткое, выгоднее один символ, флаг = 0
                metaData.add(new int[]{0, byteLine[pos] & 0xFF});
                pos++;
            } else { // совпадение длины >= MIN_LEN_OF_MATCH
                metaData.add(new int[]{1, bestOffset, bestLength});
                pos += bestLength;
            }
        }
        return metaData;
    }

    public static byte[] decodeLZSS(ArrayList<int[]> metaData) {
        ArrayList<Byte> finalByteLine = new ArrayList<>();

        for (int[] meta : metaData) {
            int flag = meta[0];

            if (flag == 0) { // единичный символ
                finalByteLine.add((byte) meta[1]);
            } else { // серия
                int offset = meta[1];
                int length = meta[2];
                int start = finalByteLine.size() - offset;
                for (int i = 0; i < length; i++) {
                    finalByteLine.add(finalByteLine.get(start + i));
                }
            }
        }
        byte[] res = new byte[finalByteLine.size()];
        for (int i = 0; i < finalByteLine.size(); i++)
            res[i] = finalByteLine.get(i);
        return res;
    }



}
