package com.Tasks.Task3;

import java.util.Arrays;

public class FastBWTWithSUffArray {
    public static void main(String[] args) {
        byte[] input = "BANANA".getBytes();
        byte[] bwt = directBWT(input);

        System.out.println("input: " + new String(input));
        System.out.print("BWT:   ");
        for (byte b : bwt) {
            System.out.print((char) (b & 0xFF));
        }
        System.out.println();
    }

    public static byte[] directBWT(byte[] inputLine) {
        int[] intArray = new int[inputLine.length];
        for (int i = 0; i < inputLine.length; i++) {
            intArray[i] = inputLine[i] & 0xFF;
        }

        int[] sa = buildSuffixArray(intArray);
        return suffixArrayToBWT(intArray, sa);
    }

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

    //O(n log^2 n), алгоритм удвоения
    public static int[] buildSuffixArray(int[] s) {
        int n = s.length;
        Integer[] sa = new Integer[n];
        int[] rnk = new int[n];
        int[] tmp = new int[n];
        for (int i = 0; i < n; i++) {
            sa[i] = i;
            rnk[i] = s[i];
        }
        for (int k = 1; k < n; k <<= 1) {
            final int kk = k;
            Arrays.sort(sa, (a, b) -> {
                if (rnk[a] != rnk[b]) {
                    return Integer.compare(rnk[a], rnk[b]);
                }
                int ra = (a + kk < n) ? rnk[a + kk] : -1;
                int rb = (b + kk < n) ? rnk[b + kk] : -1;
                return Integer.compare(ra, rb);
            });
            tmp[sa[0]] = 0;
            for (int i = 1; i < n; i++) {
                int a = sa[i - 1];
                int b = sa[i];
                boolean same =
                        rnk[a] == rnk[b] &&
                                ((a + k < n ? rnk[a + k] : -1) ==
                                        (b + k < n ? rnk[b + k] : -1));
                tmp[b] = tmp[a] + (same ? 0 : 1);
            }
            System.arraycopy(tmp, 0, rnk, 0, n);
            if (rnk[sa[n - 1]] == n - 1) break;
        }
        int[] result = new int[n];
        for (int i = 0; i < n; i++) result[i] = sa[i];
        return result;
    }


}
