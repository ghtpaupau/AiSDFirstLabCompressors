package com.Tasks.Task3;

import java.util.ArrayList;
import java.util.Arrays;

public class LZ78 {
    public static void main(String[] args) {
        byte[] input = "ABCABCABCDABCABE".getBytes();
        System.out.println("input: ");
        System.out.println(Arrays.toString(input));

        ArrayList<int[]> encoded = LZ78.encodeLZ78(input);
        System.out.println("encoded: ");
        for (int[] val : encoded) {
            System.out.println(Arrays.toString(val) + ", ");
        }

        byte[] decoded = LZ78.decodeLZ78(encoded);
        System.out.println("decoded: ");
        System.out.println(Arrays.toString(decoded));

        boolean flag = true;
        for (int i = 0; i < decoded.length; ++i) {
            if (input[i] != decoded[i]) {
                flag = false;
            }
        }

        System.out.println("inputArray equals decoded: " + flag);

        System.out.println();
        System.out.println("Test with limited dictionary: ");
        System.out.println();
        byte[] input1 = "ABCABCABCDABCABE".getBytes();
        System.out.println("input: ");
        System.out.println(Arrays.toString(input1));

        ArrayList<int[]> encoded1 = LZ78.encodeLZ78LimitedDictionary(input);
        System.out.println("encoded: ");
        for (int[] val : encoded1) {
            System.out.println(Arrays.toString(val) + ", ");
        }

        byte[] decoded1 = LZ78.decodeLZ78LimitedDictionary(encoded1);
        System.out.println("decoded: ");
        System.out.println(Arrays.toString(decoded1));

        flag = true;
        for (int i = 0; i < decoded.length; ++i) {
            if (input[i] != decoded[i]) {
                flag = false;
            }
        }

        System.out.println("inputArray equals decoded: " + flag);

    }

    public static ArrayList<int[]> encodeLZ78(byte[] byteLine) {
        ArrayList<int[]> metaData = new ArrayList<>();
        ArrayList<String> dictionary = new ArrayList<>();
        dictionary.add("");

        int pos = 0;

        while (pos < byteLine.length) {
            int index = 0;
            StringBuilder currentLine = new StringBuilder();

            while (pos < byteLine.length) {
                currentLine.append((char) byteLine[pos]);
                String s = currentLine.toString();

                if (dictionary.contains(s)) {
                    index = dictionary.indexOf(s);
                    pos++;
                } else {
                    dictionary.add(s);
                    metaData.add(new int[]{index, byteLine[pos] & 0xFF});
                    pos++;
                    break;
                }
            }
        }
        return metaData;
    }

    public static byte[] decodeLZ78(ArrayList<int[]> metaData) {
        ArrayList<String> dictionary = new ArrayList<>();
        dictionary.add("");

        ArrayList<Byte> finalByteLine = new ArrayList<>();

        for (int[] meta : metaData) {
            int index = meta[0];
            int next = meta[1];

            String entry = dictionary.get(index) + (char) next;
            dictionary.add(entry);

            for (byte b : entry.getBytes()) {
                finalByteLine.add(b);
            }
        }

        byte[] res = new byte[finalByteLine.size()];
        for (int i = 0; i < finalByteLine.size(); i++)
            res[i] = finalByteLine.get(i);

        return res;
    }

    private static final int MAX_DICTIONARY_LIMIT = 10; // макс лимит словаря


    public static ArrayList<int[]> encodeLZ78LimitedDictionary(byte[] byteLine) {
        ArrayList<int[]> metaData = new ArrayList<>();
        ArrayList<String> dictionary = new ArrayList<>();
        dictionary.add("");

        int pos = 0;

        while (pos < byteLine.length) {
            int index = 0;
            StringBuilder currentLine = new StringBuilder();

            while (pos < byteLine.length) {
                currentLine.append((char) byteLine[pos]);
                String s = currentLine.toString();

                if (dictionary.contains(s)) {
                    index = dictionary.indexOf(s);
                    pos++;
                } else {
                    if (dictionary.size() == MAX_DICTIONARY_LIMIT) {
                        dictionary.clear();
                        dictionary.add("");
                    }
                    dictionary.add(s);
                    metaData.add(new int[]{index, byteLine[pos] & 0xFF});
                    pos++;
                    break;
                }
            }
        }
        return metaData;
    }


    public static byte[] decodeLZ78LimitedDictionary(ArrayList<int[]> metaData) {
        ArrayList<String> dictionary = new ArrayList<>();
        dictionary.add("");

        ArrayList<Byte> finalByteLine = new ArrayList<>();

        for (int[] meta : metaData) {
            int index = meta[0];
            int next = meta[1];

            String entry = dictionary.get(index) + (char) next;
            if (dictionary.size() == MAX_DICTIONARY_LIMIT) {
                dictionary.clear();
                dictionary.add("");
            }
            dictionary.add(entry);

            for (byte b : entry.getBytes()) {
                finalByteLine.add(b);
            }
        }

        byte[] res = new byte[finalByteLine.size()];
        for (int i = 0; i < finalByteLine.size(); i++)
            res[i] = finalByteLine.get(i);

        return res;
    }


}
