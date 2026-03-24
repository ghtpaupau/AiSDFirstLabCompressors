package com.Tasks.Task4;

import com.Tasks.Task2.HuffmanNode;

import java.util.*;

public class CanonicalHuffmanCode {
    public static void main(String[] args) {
        String testLine = "AAAAABBBABABABCC";
        System.out.println("testLine: " + testLine);

        Map<Byte, Integer> byteFrequency = getFrequency(testLine.getBytes());

        System.out.println("testByteLine: ");
        byte[] testByteLine = testLine.getBytes();
        System.out.println(Arrays.toString(testByteLine));
        System.out.println();
        System.out.println();

        System.out.println("Encoded: ");
        HashMap<Byte, Integer> symbolCodesLengths = new HashMap<>();
        byte[] encoded = encoder(testByteLine, byteFrequency, symbolCodesLengths);
        System.out.println(Arrays.toString(encoded));

        byte[] decoded = decoder(encoded, symbolCodesLengths, testByteLine.length);
        System.out.println(Arrays.toString(decoded));

    }

    public static byte[] encoder(byte[] byteLine, Map<Byte, Integer> byteFrequency,
                                 HashMap<Byte, Integer> symbolCodesLengths) {
        HuffmanNode huffmanNodeRoot = buildHuffmanTree(byteFrequency); // создали дерево (вернули корень)
        symbolCodesLengths.clear();
        symbolCodesLengths.putAll(getSymbolCodeLengths(huffmanNodeRoot)); // символ - длина кода
        Map<Byte, String> codesMap = canonicalCodes(symbolCodesLengths); // символ - код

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

    public static byte[] decoder(byte[] encodedByteLine, HashMap<Byte, Integer> symbolCodesLengths,
                                 int startLengthOfData) {
        Map<Byte, String> codesMap = canonicalCodes(symbolCodesLengths); // символ - код символа
        Map<String, Byte> reverseCodesMap = new HashMap<>(); // перевернутая мапа, теперь код - символ

        for (var val : codesMap.entrySet()) {
            reverseCodesMap.put(val.getValue(), val.getKey());
        }
        byte[] finalDecoded = new byte[startLengthOfData]; // декод байтовая строка итоговая

        String tmpCode = "";
        int index = 0;

        for (byte val : encodedByteLine) {
            for (int i = 7; i >= 0; i--) {
                int bit = (val >> i) & 1;

                tmpCode = tmpCode + (bit == 1 ? "1" : "0");
                if (reverseCodesMap.containsKey(tmpCode)) {
                    finalDecoded[index] = reverseCodesMap.get(tmpCode);
                    index++;
                    tmpCode = "";
                }
            }
        }
        return finalDecoded;
    }


    // чтоб частоты посчитать для построения дерева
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

    // метод ретернит мапу (символ - длина кода)
    public static HashMap<Byte, Integer> getSymbolCodeLengths(HuffmanNode root) {
        HashMap<Byte, Integer> symbolCodeLengths = new HashMap<>();
        getLengths(root, symbolCodeLengths, 0);
        return symbolCodeLengths;
    }

    // length - текущая длина кода
    private static void getLengths(HuffmanNode node, Map<Byte, Integer> lengthMap, int length) {
        if (node == null) return;

        if (node.isLeaf()) {
            lengthMap.put(node.value, length);
            return;
        }

        getLengths(node.left, lengthMap, length + 1);
        getLengths(node.right, lengthMap, length + 1);
    }

    // билдится мапа (символ - код)
    public static HashMap<Byte, String> canonicalCodes(HashMap<Byte, Integer> symbolCodesLengths) {
        // сортим по длине кода символа, а потом одинаковые длины сортируем по алфавиту
        List<Map.Entry<Byte, Integer>> listCodesLengths = new ArrayList<>(symbolCodesLengths.entrySet());
        listCodesLengths.sort((a, b) -> {
            int cmp = Integer.compare(a.getValue(), b.getValue());
            if (cmp != 0) return cmp;
            return Byte.compare(a.getKey(), b.getKey());
        });

        HashMap<Byte, String> symbolsAndRealCode = new HashMap<>();

        String lastCode = "";
        int lastLen = 0;
        for (var tmpVal : listCodesLengths) {
            byte symbol = tmpVal.getKey();
            int codeLength = tmpVal.getValue();
            String newCode = "";

            if (lastCode.isEmpty()) {
                for (int i = 0; i < codeLength; ++i) {
                    newCode = newCode.concat("0");
                }
            } else {
                int lastCodeInVal = Integer.parseInt(lastCode, 2);
                lastCodeInVal++;

                if (lastLen < codeLength) {
                    lastCodeInVal = lastCodeInVal << (codeLength - lastLen);
                }
                // перевод кода в строку
                newCode = String.format("%" + codeLength + "s", Integer.toBinaryString(lastCodeInVal))
                        .replace(' ', '0');
            }

            symbolsAndRealCode.put(symbol, newCode);
            lastCode = newCode;
            lastLen = lastCode.length();
        }
        return symbolsAndRealCode;
    }
}
