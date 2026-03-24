package com.Tasks.Task3;

public class TextSuffArrToBWT {
    public static void main(String[] args) {
        int[] intArr = {3, 1, 4, 1, 5};

        int[] suffixArray = BWTSuffixArray.buildSuffixArray(intArr);

        byte[] bwt = BWTSuffixArray.suffixArrayToBWT(intArr, suffixArray);

        System.out.println("intArr Array: " + java.util.Arrays.toString(intArr));
        System.out.println("Suffix Array: " + java.util.Arrays.toString(suffixArray));
        System.out.println("BWT: " + java.util.Arrays.toString(bwt));
    }
}
