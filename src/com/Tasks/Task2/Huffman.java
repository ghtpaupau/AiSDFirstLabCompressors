package com.Tasks.Task2;

import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Huffman {
    public static byte[] encoder(byte[] byteLine, Map<Byte, Integer> byteFrequency) {
        HuffmanNode huffmanNode = buildHuffmanTree(byteFrequency); // создали дерево (вернули корень)
        Map<Byte, String> codesMap = new HashMap<>();
        buildCodes(huffmanNode, "", codesMap);

        ArrayList<String> byteLineInCodes = new ArrayList<>(); // сохраняем входные данные в виде их кодов
        for (Byte value : byteLine) {
            byteLineInCodes.add(codesMap.get(value));
        }

        ArrayList<Integer> byteLineInCodesInBits = new ArrayList<>();
        for (String value : byteLineInCodes) {
            for (char val : value.toCharArray()) {
                byteLineInCodesInBits.add(val == '0' ? 0 : 1);
            }
        }
        int size = ((byteLineInCodesInBits.size() % 8 == 0) ?
                (byteLineInCodesInBits.size() / 8) : (byteLineInCodesInBits.size() / 8 + 1));
        byte[] encodedByteLine = new byte[size];
        int byteValue = 0;
        int byteLength = 0;
        int index = 0;
        for (int bitValue : byteLineInCodesInBits) {
            byteValue = (byteValue << 1) | bitValue;
            byteLength++;
            if (byteLength == 8) {
                encodedByteLine[index] = (byte) byteValue;
                index++;
                byteValue = 0;
                byteLength = 0;
            }
        }
        if (byteLength != 0) {
            for (int i = 0; i < 8 - byteLength; ++i) {
                byteValue = (byteValue << 1);
            }
            encodedByteLine[index] = (byte) byteValue;
        }
        return encodedByteLine;
    }

    public static byte[] decoder(byte[] encodedByteLine, Map<Byte, Integer> byteFrequency,
                                 int startLengthOfData) {
        HuffmanNode huffmanNode = buildHuffmanTree(byteFrequency); // создали дерево (вернули корень)
        HuffmanNode tmpNode = huffmanNode;
        int index = 0;
        byte[] finalDecoded = new byte[startLengthOfData];

        // просто спускаемся вниз по дереву
        for (byte val : encodedByteLine) {
            for (int i = 7; i >= 0; i--) { // слева направо
                int bit = (val >> i) & 1; // получаем бит
                tmpNode = (bit == 0) ? tmpNode.left : tmpNode.right;

                if (tmpNode.isLeaf()) {
                    finalDecoded[index] = tmpNode.value;
                    tmpNode = huffmanNode;
                    index++;
                    if (index == startLengthOfData) {
                        return finalDecoded;
                    }
                }
            }
        }
        return finalDecoded;
    }


    // метод заполняет мапу (ключ - значение байта, значение - строка = последовательность 0 и 1)
    private static void buildCodes(HuffmanNode huffmanNode, String code, Map<Byte, String> codes) {
        if (huffmanNode == null) {
            System.out.println("дерево пустое");
            return;
        }
        if (huffmanNode.isLeaf()) {
            codes.put(huffmanNode.value, code);
            return;
        }
        buildCodes(huffmanNode.left, code + "0", codes);
        buildCodes(huffmanNode.right, code + "1", codes);
    }

    public static Map<Byte, Integer> getFrequency(byte[] byteLine) { // метод возвращает map частот
        Map<Byte, Integer> byteFrequency = new HashMap<>();

        for (byte val : byteLine) {
            byteFrequency.put(val, byteFrequency.getOrDefault(val, 0) + 1);
        }
        return byteFrequency;
    }

    public static HuffmanNode buildHuffmanTree(Map<Byte, Integer> byteFrequency) {
        PriorityQueue<HuffmanNode> priorityQueue = new PriorityQueue<>();

        for (Map.Entry<Byte, Integer> entyValue : byteFrequency.entrySet()) {
            priorityQueue.add(new HuffmanNode(entyValue.getKey(), entyValue.getValue()));
        }

        while (priorityQueue.size() > 1) {
            HuffmanNode left = priorityQueue.poll();
            HuffmanNode right = priorityQueue.poll();
            HuffmanNode parent = new HuffmanNode(null, left.frequency + right.frequency);
            parent.left = left;
            parent.right = right;
            priorityQueue.add(parent);
        }

        return priorityQueue.poll();
    }

    // запись сжатого сообщения в файл
    public static void writeToFile(String fileName, byte[] encodedByteLine) throws Exception {
        try (DataOutputStream file = new DataOutputStream(new FileOutputStream(fileName))) {
            for (byte val : encodedByteLine) {
                file.write(val);
            }
        }
    }

    // чтение сжатого сообщения из файла
    public static byte[] readFromFile(String fileName) throws IOException {
        return Files.readAllBytes(Paths.get(fileName));
    }

}
