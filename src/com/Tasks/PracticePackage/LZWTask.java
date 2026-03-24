package com.Tasks.PracticePackage;

import com.Tasks.Task3.LZW;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

public class LZWTask {
    static int[] dictSizes = {256, 512, 1024, 2048, 4096, 8192, 16384};

    public static void main(String[] args) throws Exception {

        String[] testFiles = {
                "testData/englishText.txt",
                "testData/russianLanguage.txt",
                "testData/enwik7.txt",
                "testData/binaryFile.bin",
                "testData/bw.raw",
                "testData/gray.raw",
                "testData/color.raw"
        };

        for (String file : testFiles) {
            System.out.println("\nFILE: " + file);

            byte[] data = Files.readAllBytes(Paths.get(file));

            // RAW: пропускаем 15 байт заголовка
            if (file.endsWith(".raw") && data.length > 15) {
                data = java.util.Arrays.copyOfRange(data, 15, data.length);
            }

            System.out.println("Original size: " + data.length);

            for (int dict : dictSizes) {

                ArrayList<Integer> encoded = LZW.encodeLZWLimitedDictionary(data, dict);

                // каждый код — 2 байта
                int encodedSize = encoded.size() * 2;

                double ratio = (double) data.length / encodedSize;

                System.out.printf("dict=%6d  ratio=%.5f\n", dict, ratio);
            }
        }
    }
}

