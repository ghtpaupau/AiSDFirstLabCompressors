package com.Tasks.Task2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;


public class BwtWithRleTestRunner {
    public static void main(String[] args) throws IOException {
        byte[] startByteLine = {0x62, 0x61, 0x6e, 0x61, 0x6e, 0x61};
        testMethod(startByteLine, "first present test");
        System.out.println();

        byte[] startByteLineEnwik = Files.readAllBytes(Paths.get("testData/enwik7.txt"));
        testMethod(startByteLineEnwik, "enwik7");
        System.out.println();

        byte[] startByteLineRussian = Files.readAllBytes(Paths.get("testData/russianLanguage.txt"));
        testMethod(startByteLineRussian, "russianLanguage");
        System.out.println();
    }

    private static void testMethod(byte[] startByteLine, String fileNme) {

        int blockSize = 64;
        int numBlocks = startByteLine.length % blockSize == 0 ?
                startByteLine.length / blockSize :
                startByteLine.length / blockSize + 1;
        int[] primaryIndexes = new int[numBlocks]; // храним индексы исходной строки для каждого блока
        byte[][] bwtBlocks = BWT.directBWTBlocks(startByteLine, blockSize, primaryIndexes);
        byte[][] compressedBlocks = BWT.BWTWithRLE(bwtBlocks);
        double ratio = BWT.compressionRatio(startByteLine, compressedBlocks);
        System.out.println("fileNme: " + fileNme);
        System.out.println("Коэффициент сжатия: " + ratio);

        byte[][] decompressedBlocks = BWT.reverseBWTWithRLE(compressedBlocks, primaryIndexes);
        byte[] decodedStartByteLine = BWT.getStartByteLine(decompressedBlocks);
        boolean check = Arrays.equals(startByteLine, decodedStartByteLine);
        System.out.println("Восстановлено корректно: " + check);


    }
}