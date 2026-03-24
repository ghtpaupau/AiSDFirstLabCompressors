package com.Tasks.Compressors;

import com.Tasks.Task1.RLE;
import com.Tasks.Task2.BWT;
import com.Tasks.Task2.Huffman;
import com.Tasks.Task2.MTF;
import com.Tasks.Task3.LZSS;
import com.Tasks.Task3.LZW;

import java.io.ByteArrayOutputStream;
import java.util.*;

public class User {
    public static Object[] BWT_RLE_Encode(byte[] input) {

        int blockSize = 4096;

        // BWT по блокам
        int numBlocks = (input.length + blockSize - 1) / blockSize;
        int[] primaryIndexes = new int[numBlocks];
        byte[][] bwtBlocks = BWT.directBWTBlocks(input, blockSize, primaryIndexes);

        // RLE по блокам
        byte[][] rleBlocks = BWT.BWTWithRLE(bwtBlocks);

        // возвращаем как обжект
        return new Object[]{ primaryIndexes, rleBlocks };
    }

    public static byte[] BWT_RLE_Decode(Object[] packed) {

        int[] primaryIndexes = (int[]) packed[0];
        byte[][] rleBlocks = (byte[][]) packed[1];

        int numBlocks = rleBlocks.length;

        // RLE decode
        byte[][] bwtBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            bwtBlocks[i] = RLE.newDecoderWithOlderBit(rleBlocks[i]);
        }

        // reverse BWT
        byte[][] restored = BWT.reverseBWTWithRLE(rleBlocks, primaryIndexes);

        // собираем обратно
        return BWT.getStartByteLine(restored);
    }



    public static Object[] BWT_MTF_HA_Encode(byte[] input) {
        int blockSize = 4096;
        // BWT
        int numBlocks = (input.length + blockSize - 1) / blockSize;
        int[] primaryIndexes = new int[numBlocks];
        byte[][] bwtBlocks = BWT.directBWTBlocks(input, blockSize, primaryIndexes);
        // MTF
        byte[][] mtfBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            mtfBlocks[i] = MTF.encoderMTF(bwtBlocks[i]);
        }
        // HA
        byte[][] haBlocks = new byte[numBlocks][];
        Map<Byte, Integer>[] freqs = new Map[numBlocks];
        int[] lengths = new int[numBlocks];

        for (int i = 0; i < numBlocks; i++) {
            freqs[i] = Huffman.getFrequency(mtfBlocks[i]);
            haBlocks[i] = Huffman.encoder(mtfBlocks[i], freqs[i]);
            lengths[i] = mtfBlocks[i].length;
        }

        return new Object[]{ primaryIndexes, freqs, lengths, haBlocks };
    }

    public static byte[] BWT_MTF_HA_Decode(Object[] packed) {

        int[] primaryIndexes = (int[]) packed[0];
        Map<Byte, Integer>[] freqs = (Map<Byte, Integer>[]) packed[1];
        int[] lengths = (int[]) packed[2];
        byte[][] haBlocks = (byte[][]) packed[3];

        int numBlocks = haBlocks.length;

        // HA decode
        byte[][] mtfBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            mtfBlocks[i] = Huffman.decoder(haBlocks[i], freqs[i], lengths[i]);
        }
        // MTF decode
        byte[][] bwtBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            bwtBlocks[i] = MTF.decoderMTF(mtfBlocks[i]);
        }
        // reverse BWT
        byte[][] restored = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            restored[i] = BWT.reverseBWTCountingSort(bwtBlocks[i], primaryIndexes[i]);
        }
        // собираем обратно
        return BWT.getStartByteLine(restored);
    }

    public static Object[] BWT_MTF_RLE_HA_Encode(byte[] input) {

        int blockSize = 4096;

        // BWT по блокам
        int numBlocks = (input.length + blockSize - 1) / blockSize;
        int[] primaryIndexes = new int[numBlocks];
        byte[][] bwtBlocks = BWT.directBWTBlocks(input, blockSize, primaryIndexes);
        // MTF
        byte[][] mtfBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            mtfBlocks[i] = MTF.encoderMTF(bwtBlocks[i]);
        }
        // RLE
        byte[][] rleBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            rleBlocks[i] = RLE.newEncoderWithOlderBit(mtfBlocks[i]);
        }
        // HA
        byte[][] haBlocks = new byte[numBlocks][];
        Map<Byte, Integer>[] freqs = new Map[numBlocks];
        int[] lengths = new int[numBlocks];

        for (int i = 0; i < numBlocks; i++) {
            freqs[i] = Huffman.getFrequency(rleBlocks[i]);
            haBlocks[i] = Huffman.encoder(rleBlocks[i], freqs[i]);
            lengths[i] = rleBlocks[i].length;
        }
        // ретерним как обжект
        return new Object[]{ primaryIndexes, freqs, lengths, haBlocks };
    }

    public static byte[] BWT_MTF_RLE_HA_Decode(Object[] packed) {

        int[] primaryIndexes = (int[]) packed[0];
        Map<Byte, Integer>[] freqs = (Map<Byte, Integer>[]) packed[1];
        int[] lengths = (int[]) packed[2];
        byte[][] haBlocks = (byte[][]) packed[3];

        int numBlocks = haBlocks.length;
        // HA decode
        byte[][] rleBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            rleBlocks[i] = Huffman.decoder(haBlocks[i], freqs[i], lengths[i]);
        }
        // RLE decode
        byte[][] mtfBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            mtfBlocks[i] = RLE.newDecoderWithOlderBit(rleBlocks[i]);
        }
        // MTF decode
        byte[][] bwtBlocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            bwtBlocks[i] = MTF.decoderMTF(mtfBlocks[i]);
        }
        // reverse BWT
        byte[][] restored = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            restored[i] = BWT.reverseBWTCountingSort(bwtBlocks[i], primaryIndexes[i]);
        }
        // собрать обратно
        return BWT.getStartByteLine(restored);
    }

    public static Object[] LZSS_HA_Encode(byte[] input, int bufferSize) {
        // LZSS
        ArrayList<int[]> meta = LZSS.encodeLZSS(input, bufferSize);

        // мета превращаются в байты
        ByteArrayOutputStream raw = new ByteArrayOutputStream();

        for (int[] m : meta) {
            if (m[0] == 0) {
                // одиночный символ
                raw.write(0);
                raw.write(m[1]);
            } else {
                // серия
                raw.write(1);
                raw.write(m[1]); // offset
                raw.write(m[2]); // length
            }
        }

        byte[] lzssBytes = raw.toByteArray();
        // HA
        Map<Byte, Integer> freq = Huffman.getFrequency(lzssBytes);
        byte[] haEncoded = Huffman.encoder(lzssBytes, freq);
        // ретерним как обжект
        return new Object[]{ freq, lzssBytes.length, haEncoded };
    }

    public static byte[] LZSS_HA_Decode(Object[] encode) {

        Map<Byte, Integer> freq = (Map<Byte, Integer>) encode[0];
        int originalLength = (int) encode[1];
        byte[] haEncoded = (byte[]) encode[2];

        // HA decode
        byte[] lzssBytes = Huffman.decoder(haEncoded, freq, originalLength);

        // превращаем байты обратно в метаданные
        ArrayList<int[]> meta = new ArrayList<>();

        int i = 0;
        while (i < lzssBytes.length) {
            int flag = lzssBytes[i++] & 0xFF;

            if (flag == 0) {
                int value = lzssBytes[i++] & 0xFF;
                meta.add(new int[]{0, value});
            } else {
                int offset = lzssBytes[i++] & 0xFF;
                int length = lzssBytes[i++] & 0xFF;
                meta.add(new int[]{1, offset, length});
            }
        }
        // LZSS decode
        return LZSS.decodeLZSS(meta);
    }

    public static Object[] LZW_HA_Encode(byte[] input) {
        // LZW
        int maxDictSize = 16384;
        ArrayList<Integer> codes = LZW.encodeLZWLimitedDictionary(input, maxDictSize);

        // превращаем коды в байты (2 байта на код, без сдвигов)
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        for (int code : codes) {
            int hi = (code / 256) & 0xFF;
            int lo = code % 256;
            raw.write(hi);
            raw.write(lo);
        }
        byte[] lzwBytes = raw.toByteArray();
        // HA
        Map<Byte, Integer> freq = Huffman.getFrequency(lzwBytes);
        byte[] haEncoded = Huffman.encoder(lzwBytes, freq);
        // возвращаем все в виде обжект
        return new Object[]{ freq, lzwBytes.length, haEncoded };
    }

    public static byte[] LZW_HA_Decode(Object[] packed) {
        int maxDictSize = 16384;
        Map<Byte, Integer> freq = (Map<Byte, Integer>) packed[0];
        int originalLength = (int) packed[1];
        byte[] haEncoded = (byte[]) packed[2];
        // HA decode
        byte[] lzwBytes = Huffman.decoder(haEncoded, freq, originalLength);
        // байты превращаем в коды LZW (индексы из словарика)
        ArrayList<Integer> codes = new ArrayList<>();
        for (int i = 0; i + 1 < lzwBytes.length; i += 2) {
            int hi = lzwBytes[i] & 0xFF;
            int lo = lzwBytes[i + 1] & 0xFF;
            int code = hi * 256 + lo;
            codes.add(code);
        }
        // LZW decode
        return LZW.decodeLZWLimitedDictionary(codes, maxDictSize);
    }

}
