package com.Tasks.Task2;

import java.util.Arrays;
import java.util.Map;

public class ArithmeticCodingLineLengthTest {
    public static void main(String[] args) {
        String testLine = "ABACABACABACABACABACABACABACABACABACABACABACABACABACABACABACABACABACABACABACABACABAC";
        byte[] byteLineTest = testLine.getBytes();



        for (int len = 1; len <= testLine.length(); ++len) {
            byte[] byteLine = Arrays.copyOfRange(byteLineTest, 0, len);
            Map<Byte, Integer> frequencyMap = ArithmeticCoding.getFrequency(byteLine);
            if (ArithmeticCoding.arithmeticEncoder(byteLine, frequencyMap) == -999.999) {
                System.out.println("Found line length = " + len);
                break;
            }
        }
    }
}
