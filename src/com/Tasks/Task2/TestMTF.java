package com.Tasks.Task2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

public class TestMTF {
    public static void main(String[] args) throws IOException {
        String line = "Hello world";
        byte[] byteLine = line.getBytes();
        byte[] encoded = MTF.encoderMTF(byteLine);
        byte[] decoded = MTF.decoderMTF(encoded);
        System.out.println("Start: " + line);
        System.out.println("byteLine: " + Arrays.toString(byteLine));
        System.out.println("encoded: " + Arrays.toString(encoded));
        System.out.println("decoded: " + Arrays.toString(decoded));
        System.out.println("Finally: " + new String(decoded));


        System.out.println("==============\nEntropy test:\n==============");
        byte[] byteLineFromFile = Files.readAllBytes(Paths.get("testData/englishText.txt"));
//        byte[] byteLineFromFile = "Hello worldHello worldHello worldHello worldHello worldHello worldHello worldHello world".getBytes();
        System.out.println("Start entropy: " + Entropy.entropyCalculate(byteLineFromFile, 1));
        byte[] encodeMTF = MTF.encoderMTF(byteLineFromFile);
        System.out.println("Finish entropy: " + Entropy.entropyCalculate(encodeMTF, 1));


    }
}
