package com.Tasks.Task2;

import com.Tasks.Task1.RLE;

import java.util.ArrayList;
import java.util.Arrays;

public class BWT {

    public static byte[] directBWT(byte[] byteLine, int[] primaryIndex) {
        ArrayList<Byte> arrayList = new ArrayList<>(); // хранит байты в листе
        ArrayList<byte[]> bytesArrayList = new ArrayList<>(); // список для матрицы
        ArrayList<Integer> shifts = new ArrayList<>(); // список хранит кол-во сдвигов исходной строки
        for (Byte val : byteLine) {
            arrayList.add(val);
        }

        byte[] original = Arrays.copyOf(byteLine, byteLine.length);

        bytesArrayList.add(Arrays.copyOf(byteLine, byteLine.length));
        shifts.add(0);

        for (int i = 1; i < arrayList.size(); ++i) {
            byte[] tmpArr = new byte[byteLine.length];

            byte tmp = arrayList.get(0);
            arrayList.remove(0);
            arrayList.add(tmp);

            for (int j = 0; j < arrayList.size(); ++j) {
                tmpArr[j] = arrayList.get(j);
            }
            bytesArrayList.add(tmpArr);
            shifts.add(i);
        }

        for (int i = 0; i < bytesArrayList.size(); i++) { // делаем параллельную сортировку shifts сдвиговых строк
            for (int j = i + 1; j < bytesArrayList.size(); j++) {

                byte[] a = bytesArrayList.get(i);
                byte[] b = bytesArrayList.get(j);

                boolean swap = false;
                for (int k = 0; k < a.length; k++) {
                    int cmp = Byte.compare(a[k], b[k]);
                    if (cmp < 0) break;
                    if (cmp > 0) { swap = true; break; }
                }

                if (swap) {
                    byte[] tmpArr = bytesArrayList.get(i);
                    bytesArrayList.set(i, bytesArrayList.get(j));
                    bytesArrayList.set(j, tmpArr);
                    int tmpShift = shifts.get(i);
                    shifts.set(i, shifts.get(j));
                    shifts.set(j, tmpShift);
                }
            }
        }

        byte[] finalByteLine = new byte[byteLine.length];
        for (int i = 0; i < finalByteLine.length; ++i) {
            finalByteLine[i] = bytesArrayList.get(i)[byteLine.length - 1];
        }

        for (int i = 0; i < shifts.size(); i++) {
            if (shifts.get(i) == 0) {
                primaryIndex[0] = i;
                break;
            }
        }
        return finalByteLine;
    }

    public static byte[] reverseBWT(byte[] bwt, int primaryIndex) {
        int size = bwt.length;
        byte[][] matrix = new byte[size][0];

        for (int i = 0; i < size; i++) {

            byte[][] newMatrix = new byte[size][i + 1];

            for (int j = 0; j < size; j++) {
                newMatrix[j][0] = bwt[j];

                for (int k = 0; k < i; k++) {
                    newMatrix[j][k + 1] = matrix[j][k];
                }
            }

            Arrays.sort(newMatrix, (a, b) -> {
                for (int val = 0; val < a.length; val++) {
                    int cmp = Byte.compare(a[val], b[val]);
                    if (cmp != 0) return cmp;
                }
                return 0;
            });

            matrix = newMatrix;
        }

        if (matrix.length != 0) {
            return matrix[primaryIndex];
        }
        return null;
    }

    public static byte[] reverseBWTCountingSort(byte[] L, int primaryIndex) {
        byte[] F = countingSort(L);

        int[] indexL = new int[L.length];
        int[] count = new int[256]; // для подсчета номера вхождения
        for (int i = 0; i < L.length; i++) {
            int val = L[i] & 0xFF;
            indexL[i] = count[val];
            count[val]++;
        }

        int[] indexF = new int[F.length];
        count = new int[256]; // для подсчета номера вхождения
        for (int i = 0; i < F.length; i++) {
            int val = F[i] & 0xFF;
            indexF[i] = count[val];
            count[val]++;
        }

        int[] LF = new int[L.length];

        for (int i = 0; i < L.length; ++i) { // тут заполнили LF
            byte val = L[i];
            int indexInL = indexL[i];

            for (int j = 0; j < F.length; ++j) {
                if (val == F[j] && indexInL == indexF[j]) {
                    LF[i] = j;
                    break;
                }
            }
        }

        byte[] finalByteLine = new byte[L.length]; // начальная строка

        int flagIndex = primaryIndex;

        for (int i = L.length - 1; i >= 0; i--) { // восстановление исходной строки
            finalByteLine[i] = L[flagIndex];
            flagIndex = LF[flagIndex]; // переход к тому, кто стоял перед этим символом в исходной строке
        }
        return finalByteLine;
    }

    public static byte[] countingSort(byte[] byteLine) {
        int[] count = new int[256];

        for (byte b : byteLine) {
            count[b & 0xFF]++;
        }

        byte[] sorted = new byte[byteLine.length];
        int index = 0;
        for (int i = 0; i < 256; i++) {
            while (count[i] > 0) {
                sorted[index] = (byte) i;
                count[i]--;
                index++;
            }
        }

        return sorted;
    }



    public static byte[][] directBWTBlocks(byte[] byteLine, int blockSize, int[] primaryIndexes) {
        int n = byteLine.length;
        int numBlocks = n % blockSize == 0 ? n / blockSize : n / blockSize + 1;
        byte[][] blocks = new byte[numBlocks][];
        for (int i = 0; i < numBlocks; i++) {
            int[] tmpArrOfpI = new int[1];
            int start = i * blockSize;
            int end = Math.min(start + blockSize, n);
            byte[] block = Arrays.copyOfRange(byteLine, start, end);
            blocks[i] = BWT.directBWT(block, tmpArrOfpI);
            primaryIndexes[i] = tmpArrOfpI[0];
        }
        return blocks;
    }

    public static byte[][] BWTWithRLE(byte[][] blocks) {
        byte[][] compressedBlocks = new byte[blocks.length][];
        for (int i = 0; i < blocks.length; i++) {
            compressedBlocks[i] = RLE.newEncoderWithOlderBit(blocks[i]);
        }
        return compressedBlocks;
    }

    public static double compressionRatio(byte[] startByteLine, byte[][] compressedBlocks) {
        int compressedSize = 0;
        for (byte[] block : compressedBlocks) {
            compressedSize += block.length;
        }
        return (double) startByteLine.length / compressedSize;
    }

    public static byte[][] reverseBWTWithRLE(byte[][] compressedBlocks, int[] primaryIndex) {
        byte[][] decompressedBlocks = new byte[compressedBlocks.length][];

        for (int i = 0; i < compressedBlocks.length; i++) {
            byte[] rleDecoded = RLE.newDecoderWithOlderBit(compressedBlocks[i]);
//            byte[] decodedBlock = BWT.reverseBWT(rleDecoded, primaryIndex[i]);
            byte[] decodedBlock = BWT.reverseBWT(rleDecoded, primaryIndex[i]);
            decompressedBlocks[i] = decodedBlock;
        }

        return decompressedBlocks;
    }

    public static byte[] getStartByteLine(byte[][] blocks) {
        int totalLength = 0;
        for (byte[] block : blocks) totalLength += block.length;

        byte[] startByteLine = new byte[totalLength];
        int pos = 0;
        for (byte[] block : blocks) {
            System.arraycopy(block, 0, startByteLine, pos, block.length);
            pos += block.length;
        }
        return startByteLine;
    }

}
