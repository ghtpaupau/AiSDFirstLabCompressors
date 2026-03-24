package com.Tasks.PracticePackage;

import com.Tasks.Task3.LZSS;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

public class LZSSTask {

    static int[] bufferSizes = {32, 64, 128, 256, 512, 1024, 2048};

    public static void main(String[] args) throws Exception {

        String[] testFiles = {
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

            // RAW: пропускаем 15 байт метаданных
            if (file.endsWith(".raw") && data.length > 15) {
                data = java.util.Arrays.copyOfRange(data, 15, data.length);
            }

            System.out.println("Original size: " + data.length);

            for (int buf : bufferSizes) {

                ArrayList<int[]> encoded = LZSS.encodeLZSS(data, buf);

                int encodedSize = calculateEncodedSize(encoded);

                double ratio = (double) data.length / encodedSize;

                System.out.printf("buffer=%4d  ratio=%.5f\n", buf, ratio);
            }
        }
    }

    private static int calculateEncodedSize(ArrayList<int[]> encoded) {
        int size = 0;
        for (int[] meta : encoded) {
            if (meta[0] == 0) {
                size += 1 + 1; // flag + byte
            } else {
                size += 1 + 2 + 2; // flag + offset + length
            }
        }
        return size;
    }
}
