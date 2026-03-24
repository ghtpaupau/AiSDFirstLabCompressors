package com.Tasks.Task3;

public class BWTSuffixArray {
    public static byte[] suffixArrayToBWT(int[] intArray, int[] suffixArray) {
        byte[] res = new byte[intArray.length];
        for (int i = 0; i < intArray.length; ++i) {
            int tmp = suffixArray[i];
            if (tmp != 0) {
                res[i] = (byte) intArray[tmp - 1];
            } else {
                res[i] =  (byte) intArray[intArray.length - 1];
            }
        }
        return res;
    }

    public static int[] buildSuffixArray(int[] intArray) {
        int[] suffixArray = new int[intArray.length];
        for (int i = 0; i < intArray.length; i++) {
            suffixArray[i] = i;
        }

        for (int i = 0; i < intArray.length; i++) {
            for (int j = i + 1; j < intArray.length; j++) {
                if (compareSuf(intArray, suffixArray[i], suffixArray[j]) > 0) {
                    int tmp = suffixArray[i];
                    suffixArray[i] = suffixArray[j];
                    suffixArray[j] = tmp;
                }
            }
        }

        return suffixArray;
    }

    public static int compareSuf(int[] intArray, int index1, int index2) {
        while (index1 < intArray.length && index2 < intArray.length) {
            if (intArray[index1] != intArray[index2]) {
                return intArray[index1] < intArray[index2] ? -1 : 1;
            }
            index1++;
            index2++;
        }
        if (index1 == intArray.length && index2 == intArray.length)
        {
            return 0;
        }
        return index1 == intArray.length ? -1 : 1;
    }
}
