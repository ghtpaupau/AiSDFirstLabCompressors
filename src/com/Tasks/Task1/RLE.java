package com.Tasks.Task1;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

public class RLE {

    public static byte[] encoder(byte[] byteLine) {
        ByteArrayOutputStream finalSetOfNum = new ByteArrayOutputStream();

        for (int index = 0; index < byteLine.length; ) {
            byte byteValue = byteLine[index];
            int counter = 1;

            for (int tmpIndex = index + 1; tmpIndex < byteLine.length
                    && byteValue == byteLine[tmpIndex] && counter < 255; tmpIndex++) {
                counter++;
            }

            finalSetOfNum.write(counter);
            finalSetOfNum.write(byteValue);

            index = index + counter;
        }

        return finalSetOfNum.toByteArray();
    }

    public static byte[] decoder(byte[] byteLine) {
        ByteArrayOutputStream finalSerOfNum = new ByteArrayOutputStream();

        for (int index = 0; index < byteLine.length - 1; index += 2) {
            //int count = byteLine[index];
            int count = byteLine[index] & 0xFF;
            byte byteValue = byteLine[index + 1];
            for (int j = 0; j < count; j++) {
                finalSerOfNum.write(byteValue);
            }
        }
        return finalSerOfNum.toByteArray();
    }

    public static byte[] newEncoderWithOlderBit(byte[] byteLine) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int index = 0;

        while (index < byteLine.length) { // повторки
            if (index + 1 < byteLine.length && byteLine[index] == byteLine[index + 1]) {
                byte value = byteLine[index];
                int count = 2;
                int tmp = index + 2;
                while (tmp < byteLine.length && byteLine[tmp] == value && count < 127) {
                    count++;
                    tmp++;
                }
                output.write(count);
                output.write(value);
                index += count;

            } else { // уникальные
                int start = index;
                while (index < byteLine.length) {
                    if (index + 1 < byteLine.length &&
                            byteLine[index] == byteLine[index + 1]) // стопаем, если следующие два байта одинаковы
                    {
                        break;
                    }
                    if ((index - start) >= 127) {
                        break;
                    }
                    index++;
                }
                int length = index - start;
                output.write(0x80 | length);
                for (int i = start; i < index; i++) output.write(byteLine[i]);
            }
        }
        return output.toByteArray();
    }

    public static byte[] newDecoderWithOlderBit(byte[] byteLine) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int index = 0;

        while (index < byteLine.length) {
            int flag = byteLine[index++] & 0xFF;
            if ((flag & 0x80) == 0) { // повторки
                int count = flag;
                byte value = byteLine[index++];
                for (int i = 0; i < count; i++) {
                    output.write(value);
                }
            } else { // уникалки
                int length = flag & 0x7F;
                int remaining = byteLine.length - index;
                if (length > remaining) {
                    length = remaining; // безопасно обрезаем до оставшихся байтов
                }
                for (int i = 0; i < length; i++) {
                    output.write(byteLine[index++]);
                }
            }
        }
        return output.toByteArray();
    }

    public static byte[] encoderWithMsMc(byte[] byteLine, int Ms, int Mc) {
        ByteArrayOutputStream finalSetOfNum = new ByteArrayOutputStream();

        int bytesMs = Ms / 8;
        int bytesMc = Mc / 8;
        int maxLenForCounter = (1 << (Mc - 1)) - 1; // -1 после скобки чтобы не выйти за рамки макс длины последоват.

        int index = 0;
        while (index < byteLine.length) { // обрубок
            if (index + bytesMs - 1 >= byteLine.length) {
                int smallerPart = byteLine.length - index; // ост
                byte[] flagValue = intToBytes((1 << (Mc - 1)) | smallerPart, bytesMc);
                finalSetOfNum.write(flagValue, 0, flagValue.length);
                finalSetOfNum.write(byteLine, index, smallerPart);
                break;
                // больше не надо данные закончились
            }
            if (index + 2 * bytesMs - 1 < byteLine.length) { // повторки
                byte[] current = Arrays.copyOfRange(byteLine, index, index + bytesMs);
                byte[] next = Arrays.copyOfRange(byteLine, index + bytesMs, index + 2 * bytesMs);

                if (Arrays.equals(current, next)) {
                    int counter = 2;
                    int nextPos = index + 2 * bytesMs;
                    while (nextPos + bytesMs - 1 < byteLine.length && counter < maxLenForCounter) {
                        byte[] nextNext = Arrays.copyOfRange(byteLine, nextPos, nextPos + bytesMs);
                        if (Arrays.equals(current, nextNext)) {
                            counter++;
                            nextPos += bytesMs;
                        } else {
                            break;
                        }
                    }
                    byte[] control = intToBytes(counter, bytesMc);
                    finalSetOfNum.write(control, 0, control.length);
                    finalSetOfNum.write(current, 0, current.length);
                    index = nextPos;
                    continue;
                }
            }
            int start = index; // уникальная
            while (index + bytesMs - 1 < byteLine.length &&
                    index + 2 * bytesMs - 1 < byteLine.length &&
                    (index - start) / bytesMs < maxLenForCounter) {

                byte[] current = Arrays.copyOfRange(byteLine, index, index + bytesMs);
                byte[] next = Arrays.copyOfRange(byteLine, index + bytesMs, index + 2 * bytesMs);
                if (Arrays.equals(current, next)) {
                    break;
                }
                index += bytesMs;
            }
            int length = (index - start) / bytesMs;
            if (length == 0) {
                length = 1;
                index += bytesMs;
            }
            byte[] control = intToBytes((1 << (Mc - 1)) | length, bytesMc);
            finalSetOfNum.write(control, 0, control.length);
            finalSetOfNum.write(byteLine, start, index - start);
        }
        return finalSetOfNum.toByteArray();
    }

    // метод ретернит массив байтов (представление длины/счетчика в виде Mc байтов)
    private static byte[] intToBytes(int value, int numBytes) {
        byte[] result = new byte[numBytes];
        for (int i = 0; i < numBytes; i++) {
            int byteValue = (value >> (i * 8)) & 0xFF;
            result[numBytes - 1 - i] = (byte) byteValue;
        }
        return result;
    }

    public static byte[] decoderWithMsMc(byte[] byteLine, int Ms, int Mc) {
        ByteArrayOutputStream finalSerOfNum = new ByteArrayOutputStream();

        int bytesMs = Ms / 8;
        int bytesMc = Mc / 8;

        int index = 0;
        while (index < byteLine.length) {

            int flagValue = bytesToInt(byteLine, index, bytesMc);
            index += bytesMc;


            if ((flagValue & (1 << (Mc - 1))) == 0) { // повторки
                int counter = flagValue;
                byte[] symbol = Arrays.copyOfRange(byteLine, index, index + bytesMs);
                index += bytesMs;
                for (int i = 0; i < counter; i++) {
                    finalSerOfNum.write(symbol, 0, symbol.length);
                }

            } else { // уникальная
                int length = flagValue & ((1 << (Mc - 1)) - 1);
                if (index + bytesMs - 1 >= byteLine.length) { // обрубок
                    int smallPart = byteLine.length - index;
                    finalSerOfNum.write(byteLine, index, smallPart);
                    break; // бьльше ничего не осталось
                }
                for (int i = 0; i < length; i++) { // не обрубки
                    byte[] symbol = Arrays.copyOfRange(byteLine, index, index + bytesMs);
                    index += bytesMs;
                    finalSerOfNum.write(symbol, 0, symbol.length);
                }
            }
        }
        return finalSerOfNum.toByteArray();
    }

    // метод ретернит int сделанный из массива байтов (представление длины/счетчика в виде Mc байтов)
    private static int bytesToInt(byte[] bytes, int start, int numBytes) {
        int result = 0;
        for (int i = 0; i < numBytes; i++) {
            int byteValue = bytes[start + i] & 0xFF;
            result = (result << 8) | byteValue;
        }
        return result;
    }
}
