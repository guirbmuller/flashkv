package com.sidhvik.flashkv.test;

import com.sidhvik.flashkv.filter.MurmurHash3;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static com.sidhvik.flashkv.test.Asserts.assertEquals;

public final class MurmurHash3Test {

    public static void run() {
        // Python mmh3 (MurmurHash3 x86_32): mmh3.hash(bytes(range(128, 128 + n)), 1, signed=False)
        int[] expected = {
                0x514e28b7, 0x1a9ac5d9, 0xb152ae5e, 0x2cc03d8c, 0xf5d72c70,
                0x00c0b0c1, 0xe7216855, 0x36a0a549, 0x8f25af89
        };
        byte[] input = new byte[8];
        for (int i = 0; i < input.length; i++) {
            input[i] = (byte) (128 + i);
        }
        for (int n = 0; n <= input.length; n++) {
            assertEquals(expected[n], MurmurHash3.hash(Arrays.copyOf(input, n), 1), "length " + n);
        }
        assertEquals(0x248bfa47, MurmurHash3.hash("hello".getBytes(StandardCharsets.UTF_8), 0),
                "hello with seed zero");
    }

    private MurmurHash3Test() {
    }
}
