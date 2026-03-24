package com.Tasks.Task2;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class EntropyTest {
    public static void main(String[] args) throws IOException {
        String testLine = "Hello my best friend!!!";
        byte[] testLineInBytes = testLine.getBytes(StandardCharsets.UTF_8);
        System.out.println("entropy testLine: " + Entropy.entropyCalculate(testLineInBytes,2));
        System.out.println("===");
        System.out.println("EntropyTest with my english file:\n");
        StringBuilder myEnglishFile = filterOut("testData/englishText.txt");
        byte[] myEnglishFileFiltered = myEnglishFile.toString().getBytes(StandardCharsets.UTF_8);
        System.out.println("Result entropyTest with my english file (symbolSize = 1 Byte): "
                + Entropy.entropyCalculate(myEnglishFileFiltered, 1));
        System.out.println("Result entropyTest with my english file (symbolSize = 2 Byte): "
                + Entropy.entropyCalculate(myEnglishFileFiltered, 2));
        System.out.println("Result entropyTest with my english file (symbolSize = 3 Byte): "
                + Entropy.entropyCalculate(myEnglishFileFiltered, 3));
        System.out.println("Result entropyTest with my english file (symbolSize = 4 Byte): "
                + Entropy.entropyCalculate(myEnglishFileFiltered, 4));


        byte[] binF = Files.readAllBytes(Paths.get("testData/binaryFile.bin"));
        System.out.println("===");
        System.out.println("Result entropyTest with my binaryFile  (symbolSize = 1 Byte): "
                + Entropy.entropyCalculate(binF, 1));
        System.out.println("===");

    }

    public static StringBuilder filterOut(String fileName) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        try {
            String fileInfo = Files.readString(Paths.get(fileName));
            for (int i = 0; i < fileInfo.length(); i++) {
                if (fileInfo.charAt(i) <= 127) {
                    stringBuilder.append(fileInfo.charAt(i));
                }
            }

        } catch (IOException e) {
            System.out.println("Error with file: " + e.getMessage());
        }
        return stringBuilder;
    }
}
