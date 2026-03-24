package com.Tasks.Task2;

import java.util.Map;

public class TestRunnerForHuffan {
    public static void main(String[] args) throws Exception {
        String testLine = "AAAAABBBABABABCCCCABABABAAAANNNSDNASDJHBASDJHBAD";
        System.out.println("testLine: " + testLine);

        System.out.println("testByteLine: ");
        byte[] testByteLine = testLine.getBytes();
        for (byte val : testByteLine) {
            System.out.print(val + " ");
        }
        System.out.println();
        System.out.println();

        Map<Byte, Integer> byteFrequency = Huffman.getFrequency(testByteLine);
        System.out.println("encoded: ");
        byte[] encoded = Huffman.encoder(testByteLine, byteFrequency);
        for (byte val : encoded) {
            System.out.print(val + " ");
        }
        System.out.println();
        System.out.println();


        System.out.println("decoded: ");
        byte[] decoded = Huffman.decoder(encoded, byteFrequency, testByteLine.length);
        for (byte val : decoded) {
            System.out.print(val + " ");
        }
        System.out.println();
        System.out.println();





        System.out.println("\nTest with my HuffmanFile:\n");
        Huffman.writeToFile("testData/huffmanFile.txt", encoded);

        byte[] encodedFromFile = Huffman.readFromFile("testData/huffmanFile.txt");
        System.out.println("Read encoded from file:");
        for (byte val : encodedFromFile) {
            System.out.print(val + " ");
        }
        System.out.println();
        System.out.println();
        System.out.println("decoded with data from file: ");
        byte[] decodedFromFile = Huffman.decoder(encodedFromFile, byteFrequency, testByteLine.length);
        for (byte val : decodedFromFile) {
            System.out.print(val + " ");
        }
        System.out.println();
        System.out.println();


    }
}
