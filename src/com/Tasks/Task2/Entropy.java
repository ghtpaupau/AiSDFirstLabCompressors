package com.Tasks.Task2;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;

public class Entropy {

    public static double entropyCalculate(byte[] byteLine, int symbolLen) {
        int countSymbols = byteLine.length / symbolLen;
        String[] symbols = new String[countSymbols]; // массив итоговых символов symbolLen длины
        byte[] tmpArrBytes = new byte[symbolLen]; // временный массив текущих считанных symbolLen байтов
        int counter = 0;
        int counterSF = 0;
        for (int i = 0; i < byteLine.length && counterSF < countSymbols; i++) {
            tmpArrBytes[counter] = byteLine[i];
            counter++;
            if (counter == symbolLen) {
                counter = 0;
                symbols[counterSF] = bytesToString(tmpArrBytes);
                counterSF++;
            }
        }
        ArrayList<String> uniqueSymbols = new ArrayList<>();
        for (int i = 0; i < symbols.length; i++) {
            String tmpSymbol = symbols[i];
            if (!uniqueSymbols.contains(tmpSymbol)) {
                uniqueSymbols.add(tmpSymbol);
            }
        }
        ArrayList<Double> symbolFrequency = new ArrayList<>();
        for (int i = 0; i < uniqueSymbols.size(); i++) {
            int curr = 0;
            for (int j = 0; j < symbols.length; j++) {
                if (uniqueSymbols.get(i).equals(symbols[j])) {
                    curr++;
                }
            }
            symbolFrequency.add(getFrequency(countSymbols, curr));
        }
        double entropyValue = 0.0;
        for (double val : symbolFrequency) {
            entropyValue = entropyValue + (val * Math.log10(val) / Math.log10(2.0));
        }
        return (-1) * entropyValue == -0.0 ? 0.0 : (-1) * entropyValue;
    }

    private static String bytesToString(byte[] bytes) {
        //return new String(bytes, StandardCharsets.UTF_8);
        return Arrays.toString(bytes);
    }

    public static double getFrequency(int length, int count) {
        return (double) count / length;
    }

}
