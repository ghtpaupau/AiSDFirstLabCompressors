package com.Tasks.Task2;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ArithmeticCoding {
    public static double arithmeticEncoder(byte[] byteLine, Map<Byte, Integer> byteFrequency) {
        // создаем мапу вероятностей
        Map<Byte, Double> mapProbabilities = new HashMap<>();
        for (byte value : byteFrequency.keySet()) {
            mapProbabilities.put(value, byteFrequency.get(value) / (double) byteLine.length);
        }

        //получаем мапу интервалов
        Map<Byte, double[]> mapRanges = getMapRanges(mapProbabilities);

        double low = 0.0;
        double high = 1.0;
        double range, valueLow, valueHigh, newLow, newHigh;
        for (byte value : byteLine) {
            valueLow = mapRanges.get(value)[0];
            valueHigh = mapRanges.get(value)[1];
            range = high - low;
            newLow = low + range * valueLow;
            newHigh = low + range * valueHigh;
            low = newLow;
            high = newHigh;
            if (Math.abs(high - low) < 1e-16) { // вспомогательное условие, чтобы определить,
                                // при каких длинах строки полуинтервалы схлопываются
                return -999.999;
            }
        }
        // в итоге получили [low; high) - итоговый интервал
        return (low + high) / 2;
    }

    public static Map<Byte, double[]> getMapRanges(Map<Byte, Double> mapProbabilities) {
        Map<Byte, double[]> mapRanges = new HashMap<>();
        double low = 0.0;
        for (byte value : mapProbabilities.keySet()) {
            double[] ranges = new double[2];
            ranges[0] = low;
            ranges[1] = mapProbabilities.get(value) + low;
            mapRanges.put(value, ranges);
            low = ranges[1];
        }
        return mapRanges;
    }


    public static Map<Byte, Integer> getFrequency(byte[] byteLine) { // метод возвращает map частот
        Map<Byte, Integer> byteFrequency = new HashMap<>();

        for (byte val : byteLine) {
            byteFrequency.put(val, byteFrequency.getOrDefault(val, 0) + 1);
        }
        return byteFrequency;
    }
}
