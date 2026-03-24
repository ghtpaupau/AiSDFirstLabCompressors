package com.Tasks.Task1;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

public class SecondInitialClassFile {
    public static void main(String[] args) throws IOException {
        String[] testFiles = {
                "testData/enwik7.txt",
                "testData/russianLanguage.txt",
                "testData/binaryFile.bin",
                "testData/bw.raw",
                "testData/gray.raw",
                "testData/color.raw"
        };
        int[][] params = {
                {8, 8}, // enwik7
                {8, 8}, // русский
                {8, 8}, // бинарник
                {8, 8}, // чб
                {8, 8}, // gray
                {24, 8} // color
        };
        for (int i = 0; i < testFiles.length; i++) {
            testFileCycleFromDisk(testFiles[i], params[i][0], params[i][1]);
        }
    }

    public static void testFileCycle(String fileName, byte[] original, int Ms, int Mc) throws IOException {
        System.out.println("\nТест: " + fileName);
        System.out.println("Оригинал: " + original.length + " байт");

        byte[] compressed = RLE.encoderWithMsMc(original, Ms, Mc);
        System.out.println("Сжато: " + compressed.length + " байт");
        System.out.printf("Коэф. сжатия: %.2f\n", (double)original.length / compressed.length);

        String compressedFile = fileName + ".rle";
        saveToFile(compressedFile, compressed, Ms, Mc);

        int[] loadedMs = new int[1];
        int[] loadedMc = new int[1];
        byte[] loadedCompressed = loadFileForCheck(compressedFile, loadedMs, loadedMc);

        byte[] decompressed = RLE.decoderWithMsMc(loadedCompressed, loadedMs[0], loadedMc[0]);

        boolean checkSize = Arrays.equals(original, decompressed);
        System.out.println("Восстановлено: " + (checkSize ? "true" : "false"));
    }

    public static void testFileCycleFromDisk(String inputFile, int Ms, int Mc) throws IOException {
        byte[] original = Files.readAllBytes(Paths.get(inputFile));
        testFileCycle(inputFile, original, Ms, Mc);
    }

    public static void saveToFile(String file, byte[] byteLine, int Ms, int Mc) throws IOException {
        try (DataOutputStream outFile = new DataOutputStream(new FileOutputStream(file))) {
            outFile.writeInt(Ms);
            outFile.writeInt(Mc);
            outFile.writeInt(byteLine.length);
            outFile.write(byteLine);
        }
    }

    public static byte[] loadFileForCheck(String file, int[] Ms, int[] Mc) throws IOException {
        try (DataInputStream inFile = new DataInputStream(new FileInputStream(file))) {
            Ms[0] = inFile.readInt();
            Mc[0] = inFile.readInt();
            int dataSize = inFile.readInt();
            byte[] compressedByteLine = new byte[dataSize];
            inFile.readFully(compressedByteLine);

            System.out.println("FileName: " + file);
            System.out.println("Ms= " + Ms[0] + ",Mc= " + Mc[0] + ",размер= " + dataSize);
            return compressedByteLine;
        }
    }
}
