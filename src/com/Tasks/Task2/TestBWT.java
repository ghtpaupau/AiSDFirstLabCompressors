package com.Tasks.Task2;

public class TestBWT {
    public static void main(String[] args) {
        byte[] startByteLine = {0x62, 0x61, 0x6e, 0x61, 0x6e, 0x61};
        int[] primaryIndex = new int[1];
        System.out.println("startByteLine:");
        for (byte val : startByteLine) {
            System.out.print(val + " ");
        }
        System.out.println();

        byte[] encodedStartByteLine = BWT.directBWT(startByteLine, primaryIndex);
        System.out.println("encodedStartByteLine:");
        for (byte val : encodedStartByteLine) {
            System.out.print(val + " ");
        }
        System.out.println();

        byte[] decoded = BWT.reverseBWT(encodedStartByteLine, primaryIndex[0]);
        System.out.println("encodedStartByteLine:");
        if (decoded != null) {
            for (byte val : decoded) {
                System.out.print(val + " ");
            }
        } else {
            System.out.print("bwtSize = 0");
        }

        System.out.println();
        System.out.println();
        System.out.println();

        System.out.println("Test LF-BWT:");
        System.out.println("startByteLine:");
        for (byte val : startByteLine) {
            System.out.print(val + " ");
        }
        System.out.println();
        System.out.println("encodedStartByteLine:");
        for (byte val : encodedStartByteLine) {
            System.out.print(val + " ");
        }
        System.out.println();
        byte[] decodedLF = BWT.reverseBWTCountingSort(encodedStartByteLine, primaryIndex[0]);
        System.out.println("decodedLF:");
        for (byte val : decodedLF) {
            System.out.print(val + " ");
        }

    }
}
