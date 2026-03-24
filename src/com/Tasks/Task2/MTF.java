package com.Tasks.Task2;

import java.util.ArrayList;

public class MTF {
    public static byte[] encoderMTF(byte[] byteLine) {
        ArrayList<Integer> myAlphabet = new ArrayList<>();
        for (int i = 0; i < 256; ++i) {
            myAlphabet.add(i);
        }
        byte[] newByteLine = new byte[byteLine.length];
        for (int i = 0; i < byteLine.length; ++i) {
            int index = myAlphabet.indexOf(byteLine[i] & 0xFF);
            newByteLine[i] = (byte) index;
            myAlphabet.remove(index);
            myAlphabet.addFirst(byteLine[i] & 0xFF);
        }
        return newByteLine;
   }

    public static byte[] decoderMTF (byte[] byteLine) {
        ArrayList<Integer> myAlphabet = new ArrayList<>();
        for (int i = 0; i < 256; ++i) {
            myAlphabet.add(i);
        }
        byte[] decodedLine = new byte[byteLine.length];
        for (int i = 0; i < byteLine.length; ++i) {
            int index = byteLine[i] & 0xFF;
            int value = myAlphabet.get(index);
            decodedLine[i] = (byte) value;
            myAlphabet.remove(index);
            myAlphabet.addFirst(value);
        }
        return decodedLine;
   }
}



