package com.Tasks.PracticePackage;

import com.Tasks.Task2.BWT;
import com.Tasks.Task2.Entropy;
import com.Tasks.Task2.MTF;

import java.nio.file.Files;
import java.nio.file.Paths;



import com.Tasks.Task2.BWT;
import com.Tasks.Task2.Entropy;
import com.Tasks.Task2.MTF;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

public class BWTAndMTF {

    static int[] blockSizes = {64, 128, 256, 512, 1024, 2048, 4096};

    public static void main(String[] args) throws Exception {

        String[] testFiles = {
                "testData/englishText.txt",
                "testData/russianLanguage.txt",
                "testData/enwik7.txt",
                "testData/binaryFile.bin",
                "testData/bw.raw",
                "testData/color.raw",
                "testData/gray.raw"
        };

        for (String file : testFiles) {
            System.out.println("\nFILE: " + file);

            byte[] data = Files.readAllBytes(Paths.get(file));

            if (file.endsWith(".raw")) {
                if (data.length > 15) {
                    data = Arrays.copyOfRange(data, 15, data.length);
                }
            }

            double originalEntropy = Entropy.entropyCalculate(data, 1);
            System.out.println("Original entropy: " + originalEntropy);

            for (int block : blockSizes) {

                int[] primaryIndexes = new int[(data.length + block - 1) / block];

                byte[][] bwtBlocks = BWT.directBWTBlocks(data, block, primaryIndexes);

                double totalEntropy = 0;
                int count = 0;

                for (byte[] bwtBlock : bwtBlocks) {
                    byte[] mtf = MTF.encoderMTF(bwtBlock);
                    totalEntropy += Entropy.entropyCalculate(mtf, 1);
                    count++;
                }

                double avgEntropy = totalEntropy / count;

                System.out.printf("block=%4d  entropy(BWT+MTF)=%.5f\n", block, avgEntropy);
            }
        }
    }
}
