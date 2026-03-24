package com.Tasks.Compressors;

import com.Tasks.Task1.RLE;
import com.Tasks.Task2.Huffman;
import com.Tasks.Task3.LZSS;
import com.Tasks.Task3.LZW;

import java.io.ByteArrayOutputStream;
import java.nio.file.*;
import java.util.*;

public class CompressionStats {

    public static void main(String[] args) throws Exception {

        String[] files = {
                "testData/binaryFile.bin",
                "testData/bw.raw",
                "testData/gray.raw",
                "testData/color.raw",
                "testData/enwik7.txt",
                "testData/russianLanguage.txt"
        };

        System.out.printf("%-12s %-15s %-12s %-12s %-12s %-8s\n",
                "File", "Compressor", "Original", "Compressed", "Decompressed", "Ratio");

        for (String file : files) {
            byte[] data = Files.readAllBytes(Paths.get(file));
            int originalSize = data.length;

            // HA
            {
                Map<Byte, Integer> freq = Huffman.getFrequency(data);
                byte[] c = Huffman.encoder(data, freq);
                byte[] d = Huffman.decoder(c, freq, data.length);

                printRow(file, "HA", originalSize, c.length, d.length);
            }

            // RLE
            {
                byte[] c = RLE.newEncoderWithOlderBit(data);
                byte[] d = RLE.newDecoderWithOlderBit(c);

                printRow(file, "RLE", originalSize, c.length, d.length);
            }

            // BWT+RLE
            {
                Object[] packed = User.BWT_RLE_Encode(data);
                int[] primary = (int[]) packed[0];
                byte[][] blocks = (byte[][]) packed[1];

                int compressedSize = 0;
                for (byte[] b : blocks) compressedSize += b.length;

                byte[] d = User.BWT_RLE_Decode(packed);

                printRow(file, "BWT+RLE", originalSize, compressedSize, d.length);
            }

            // BWT+MTF+HA
            {
                Object[] packed = User.BWT_MTF_HA_Encode(data);
                byte[][] haBlocks = (byte[][]) packed[3];

                int compressedSize = 0;
                for (byte[] b : haBlocks) compressedSize += b.length;

                byte[] d = User.BWT_MTF_HA_Decode(packed);

                printRow(file, "BWT+MTF+HA", originalSize, compressedSize, d.length);
            }

            // BWT+MTF+RLE+HA
            {
                Object[] packed = User.BWT_MTF_RLE_HA_Encode(data);
                byte[][] haBlocks = (byte[][]) packed[3];

                int compressedSize = 0;
                for (byte[] b : haBlocks) compressedSize += b.length;

                byte[] d = User.BWT_MTF_RLE_HA_Decode(packed);

                printRow(file, "BWT+MTF+RLE+HA", originalSize, compressedSize, d.length);
            }

            // LZSS
            {
                ArrayList<int[]> meta = LZSS.encodeLZSS(data, 2048);

                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                for (int[] m : meta) {
                    if (m[0] == 0) {
                        raw.write(0);
                        raw.write(m[1]);
                    } else {
                        raw.write(1);
                        raw.write(m[1]);
                        raw.write(m[2]);
                    }
                }
                byte[] c = raw.toByteArray();
                byte[] d = LZSS.decodeLZSS(meta);

                printRow(file, "LZSS", originalSize, c.length, d.length);
            }

            // LZSS+HA
            {
                Object[] packed = User.LZSS_HA_Encode(data, 2048);
                byte[] c = (byte[]) packed[2];
                byte[] d = User.LZSS_HA_Decode(packed);

                printRow(file, "LZSS+HA", originalSize, c.length, d.length);
            }

            // LZW
            {
                int maxDictSize = 16384;
                ArrayList<Integer> codes = LZW.encodeLZWLimitedDictionary(data, maxDictSize);

                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                for (int code : codes) {
                    int hi = (code / 256) & 0xFF;
                    int lo = code % 256;
                    raw.write(hi);
                    raw.write(lo);
                }
                byte[] c = raw.toByteArray();
                byte[] d = LZW.decodeLZWLimitedDictionary(codes, maxDictSize);

                printRow(file, "LZW", originalSize, c.length, d.length);
            }

            // LZW+HA
            {
                Object[] packed = User.LZW_HA_Encode(data);
                byte[] c = (byte[]) packed[2];
                byte[] d = User.LZW_HA_Decode(packed);

                printRow(file, "LZW+HA", originalSize, c.length, d.length);
            }
        }
    }

    private static void printRow(String file, String name,
                                 int original, int compressed, int decompressed) {
        double ratio = compressed == 0 ? 0.0 : (double) original / compressed;
        System.out.printf("%-12s %-15s %-12d %-12d %-12d %-8.3f\n",
                file, name, original, compressed, decompressed, ratio);
    }
}
