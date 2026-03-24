package com.Tasks.Task3;

import java.util.ArrayList;
import java.util.Arrays;

public class LZW {
    public static void main(String[] args) {
        byte[] input = "ABCABCABCDABCABE".getBytes();
        System.out.println("input: ");
        System.out.println(Arrays.toString(input));

        ArrayList<Integer> encoded = LZW.encodeLZW(input);
        System.out.println("encoded: ");
        for (int val : encoded) {
            System.out.print(val + ", ");
        }
        System.out.println();
        byte[] decoded = LZW.decodeLZW(encoded);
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

    public static ArrayList<Integer> encodeLZW(byte[] byteLine) {
        ArrayList<Integer> metaData = new ArrayList<>();
        ArrayList<String> dictionary = new ArrayList<>();

        for (int i = 0; i < 256; i++) { // делаем словарик со всеми возможными символами
            dictionary.add("" + (char) i);
        }

        String currentLine = ""; // текущая строка

        for (byte val : byteLine) {
            char tmp = (char) (val & 0xFF); // новый считанный символ
            String curTmp = currentLine + tmp; // склеиваем текущую и новый

            if (dictionary.contains(curTmp)) {
                currentLine = curTmp;
            } else { // если нет в словаре, то кидаем
                metaData.add(dictionary.indexOf(currentLine));
                dictionary.add(curTmp);
                currentLine = "" + tmp;
            }
        }

        if (!currentLine.isEmpty()) { // проверка: остался ли не добавленный индекс символа из словаря
            metaData.add(dictionary.indexOf(currentLine));
        }

        return metaData;
    }

    public static byte[] decodeLZW(ArrayList<Integer> metaData) {
        ArrayList<String> dictionary = new ArrayList<>();

        for (int i = 0; i < 256; i++) { // снова делаем словарик
            dictionary.add("" + (char) i);
        }

        ArrayList<Byte> finalByteLine = new ArrayList<>();

        int last = metaData.get(0);
        String lastEntry = dictionary.get(last);

        for (byte val : lastEntry.getBytes())
        {
            finalByteLine.add(val);
        }

        for (int i = 1; i < metaData.size(); i++) {
            int code = metaData.get(i);
            String entry;

            if (code < dictionary.size()) {
                entry = dictionary.get(code);
            } else { // если взятого индекса еще нет в словаре
                entry = lastEntry + lastEntry.charAt(0);
            }
            for (byte b : entry.getBytes()) {
                finalByteLine.add(b);
            }
            dictionary.add(lastEntry + entry.charAt(0));

            lastEntry = entry;
        }

        byte[] res = new byte[finalByteLine.size()];
        for (int i = 0; i < finalByteLine.size(); i++) {
            res[i] = finalByteLine.get(i);
        }
        return res;
    }

    public static ArrayList<Integer> encodeLZWLimitedDictionary(byte[] byteLine, int maxDictSize) {
        ArrayList<Integer> metaData = new ArrayList<>();
        ArrayList<String> dictionary = new ArrayList<>();

        for (int i = 0; i < 256; i++) { // делаем словарик со всеми возможными символами
            dictionary.add("" + (char) i);
        }

        String currentLine = ""; // текущая строка

        for (byte val : byteLine) {
            char tmp = (char) (val & 0xFF); // новый считанный символ
            String curTmp = currentLine + tmp; // склеиваем текущую и новый

            if (dictionary.contains(curTmp)) {
                currentLine = curTmp;
            } else { // если нет в словаре, то кидаем
                metaData.add(dictionary.indexOf(currentLine));
                if (dictionary.size() < maxDictSize) {
                    dictionary.add(curTmp);
                }
                currentLine = "" + tmp;
            }
        }

        if (!currentLine.isEmpty()) { // проверка: остался ли не добавленный индекс символа из словаря
            metaData.add(dictionary.indexOf(currentLine));
        }

        return metaData;
    }

    public static byte[] decodeLZWLimitedDictionary(ArrayList<Integer> metaData, int maxDictSize) {
        ArrayList<String> dictionary = new ArrayList<>();

        for (int i = 0; i < 256; i++) { // снова делаем словарик
            dictionary.add("" + (char) i);
        }

        ArrayList<Byte> finalByteLine = new ArrayList<>();

        int last = metaData.get(0);
        String lastEntry = dictionary.get(last);

        for (byte val : lastEntry.getBytes())
        {
            finalByteLine.add(val);
        }

        for (int i = 1; i < metaData.size(); i++) {
            int code = metaData.get(i);
            String entry;

            if (code < dictionary.size()) {
                entry = dictionary.get(code);
            } else { // если взятого индекса еще нет в словаре
                entry = lastEntry + lastEntry.charAt(0);
            }
            for (byte b : entry.getBytes()) {
                finalByteLine.add(b);
            }
            if (dictionary.size() < maxDictSize) {
                dictionary.add(lastEntry + entry.charAt(0));
            }

            lastEntry = entry;
        }

        byte[] res = new byte[finalByteLine.size()];
        for (int i = 0; i < finalByteLine.size(); i++) {
            res[i] = finalByteLine.get(i);
        }
        return res;
    }


}
