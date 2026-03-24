package com.Tasks.Task3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LZ77 {
    public static void main(String[] args) {
        byte[] input = "ABCABCABCDABCABE".getBytes();
        System.out.println("input: ");
        System.out.println(Arrays.toString(input));
        int bufferSize = 6;

        ArrayList<int[]> encoded = LZ77.encodeLZ77(input, bufferSize);
        System.out.println("encoded: ");
        for (int[] val : encoded) {
            System.out.println(Arrays.toString(val) + ", ");
        }

        byte[] decoded = LZ77.decodeLZ77(encoded);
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


    public static ArrayList<int[]> encodeLZ77(byte[] byteLine, int bufferSize) {
        ArrayList<int[]> metaData = new ArrayList<>();
        int pos = 0;
        while (pos < byteLine.length) {
            int bestOffset = 0;
            int bestLength = 0;
            int start = Math.max(0, pos - bufferSize);

            for (int i = pos - 1; i >= start; i--) { // поиск самого длинного совпадения
                // идем с конца буфера, чтобы получить минимальный offset
                int length = 0;
                while (pos + length < byteLine.length &&
                        byteLine[i + length] == byteLine[pos + length]) {

                    length++;
                    if (i + length >= pos) { // проверка, не вышли ли за границу буфера
                        break;
                    }
                }
                if (length > bestLength) {
                    bestLength = length;
                    bestOffset = pos - i;
                }
            }
            if (bestLength == 0) { // нет совпадений
                metaData.add(new int[]{0, 0, byteLine[pos] & 0xFF});
                pos++;
            } else { // совпадения есть
                int next = (pos + bestLength < byteLine.length) ? (byteLine[pos + bestLength] & 0xFF) : 256;
                metaData.add(new int[]{bestOffset, bestLength, next});
                pos += bestLength + 1;
            }
        }
        return metaData;
    }

    public static byte[] decodeLZ77(ArrayList<int[]> metaData) {
        ArrayList<Byte> finalByteLine = new ArrayList<>();

        for (int[] meta : metaData) {
            int offset = meta[0];
            int length = meta[1];
            int next = meta[2];

            if (offset == 0 && length == 0) {
                finalByteLine.add((byte) next);
                continue;
            }
            int startIndex = finalByteLine.size() - offset;
            for (int i = 0; i < length; i++) {
                finalByteLine.add(finalByteLine.get(startIndex + i));
            }
            if (next == 256) {
                break;
            }
            finalByteLine.add((byte) next);
        }
        byte[] res = new byte[finalByteLine.size()];
        for (int i = 0; i < finalByteLine.size(); i++) {
            res[i] = finalByteLine.get(i);
        }
        return res;
    }
}
