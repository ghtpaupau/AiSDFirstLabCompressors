package com.Tasks.Compressors;

import com.Tasks.Task1.RLE;
import com.Tasks.Task2.BWT;
import com.Tasks.Task2.Huffman;
import com.Tasks.Task2.MTF;
import com.Tasks.Task3.LZSS;
import com.Tasks.Task3.LZW;

import java.util.*;

public class TestAllCompressors {

    public static void main(String[] args) {


        byte[] data = "hello hello hello, тестируем все компрессоры 1234567890".getBytes();

        {
            int blockSize = 4096;
            int numBlocks = (data.length + blockSize - 1) / blockSize;
            int[] primaryIndexes = new int[numBlocks];

            byte[][] bwtBlocks = BWT.directBWTBlocks(data, blockSize, primaryIndexes);

            byte[][] mtfBlocks = new byte[numBlocks][];
            for (int i = 0; i < numBlocks; i++) {
                mtfBlocks[i] = MTF.encoderMTF(bwtBlocks[i]);
            }

            byte[][] bwtBack = new byte[numBlocks][];
            for (int i = 0; i < numBlocks; i++) {
                bwtBack[i] = MTF.decoderMTF(mtfBlocks[i]);
            }

            byte[][] restored = new byte[numBlocks][];
            for (int i = 0; i < numBlocks; i++) {
                restored[i] = BWT.reverseBWTCountingSort(bwtBack[i], primaryIndexes[i]);
            }

            byte[] d = BWT.getStartByteLine(restored);
            System.out.println("BWT+MTF (без HA): " + Arrays.equals(data, d));
        }

        // 1. HA
        {
            Map<Byte, Integer> freq = Huffman.getFrequency(data);
            byte[] c = Huffman.encoder(data, freq);
            byte[] d = Huffman.decoder(c, freq, data.length);
            System.out.println("HA: " + Arrays.equals(data, d));
        }

        // 2. RLE
        {
            byte[] c = RLE.newEncoderWithOlderBit(data);
            byte[] d = RLE.newDecoderWithOlderBit(c);
            System.out.println("RLE: " + Arrays.equals(data, d));
        }

        // 3. BWT + RLE (через отдельный компрессор)
        {
            Object[] packed = User.BWT_RLE_Encode(data);
            byte[] d = User.BWT_RLE_Decode(packed);
            System.out.println("BWT+RLE: " + Arrays.equals(data, d));
        }

        // 4. BWT + MTF + HA
        {
            Object[] packed = User.BWT_MTF_HA_Encode(data);
            byte[] d = User.BWT_MTF_HA_Decode(packed);
            System.out.println("BWT+MTF+HA: " + Arrays.equals(data, d));
            byte[] mtf = MTF.encoderMTF(data);
            byte[] back = MTF.decoderMTF(mtf);

            System.out.println("MTF: " + Arrays.equals(data, back));

        }

        // 5. BWT + MTF + RLE + HA
        {
            Object[] packed = User.BWT_MTF_RLE_HA_Encode(data);
            byte[] d = User.BWT_MTF_RLE_HA_Decode(packed);
            System.out.println("BWT+MTF+RLE+HA: " + Arrays.equals(data, d));
        }

        // 6. LZSS
        {
            ArrayList<int[]> meta = LZSS.encodeLZSS(data, 2048);
            byte[] d = LZSS.decodeLZSS(meta);
            System.out.println("LZSS: " + Arrays.equals(data, d));
        }

        // 7. LZSS + HA
        {
            Object[] packed = User.LZSS_HA_Encode(data, 2048);
            byte[] d = User.LZSS_HA_Decode(packed);
            System.out.println("LZSS+HA: " + Arrays.equals(data, d));
        }

        // 8. LZW
        {
            int maxDictSize = 16384;
            ArrayList<Integer> codes = LZW.encodeLZWLimitedDictionary(data, maxDictSize);
            byte[] d = LZW.decodeLZWLimitedDictionary(codes, maxDictSize);
            System.out.println("LZW: " + Arrays.equals(data, d));
        }


        // 9. LZW + HA
        {
            Object[] packed = User.LZW_HA_Encode(data);
            byte[] d = User.LZW_HA_Decode(packed);
            System.out.println("LZW+HA: " + Arrays.equals(data, d));
        }
    }
}

