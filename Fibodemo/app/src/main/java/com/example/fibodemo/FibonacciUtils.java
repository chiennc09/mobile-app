package com.example.fibodemo;

import android.util.SparseArray;
import java.math.BigInteger;

public class FibonacciUtils {

    // --- 1. Đệ quy cơ bản (Rất chậm, O(2^n)) ---
    public static long algo1_RecursiveBasic(int n) {
        if (n > 1) {
            return algo1_RecursiveBasic(n - 2) + algo1_RecursiveBasic(n - 1);
        }
        return n;
    }

    // --- 2. Đệ quy "tối ưu" một phần (Giảm 1 nhánh gọi) ---
    public static long algo2_RecursiveWithLoop(int n) {
        if (n > 1) {
            long result = 1;
            do {
                result += algo2_RecursiveWithLoop(n - 2);
                n--;
            } while (n > 1);
            return result;
        }
        return n;
    }

    // --- 3. Vòng lặp cơ bản (O(n)) ---
    public static long algo3_Iterative(int n) {
        if (n > 1) {
            long a = 0, b = 1;
            do {
                long tmp = b;
                b += a;
                a = tmp;
            } while (--n > 1);
            return b;
        }
        return n;
    }

    // --- 4. Vòng lặp tối ưu bit (Nhanh hơn chút về toán tử) ---
    public static long algo4_IterativeFaster(int n) {
        if (n > 1) {
            long a, b = 1;
            n--;
            a = n & 1;
            n /= 2;
            while (n-- > 0) {
                a += b;
                b += a;
            }
            return b;
        }
        return n;
    }

    // --- 5. Vòng lặp tối ưu dùng BigInteger (Xử lý số cực lớn) ---
    public static BigInteger algo5_IterativeBigInteger(int n) {
        if (n > 1) {
            BigInteger a, b = BigInteger.ONE;
            n--;
            a = BigInteger.valueOf(n & 1);
            n /= 2;
            while (n-- > 0) {
                a = a.add(b);
                b = b.add(a);
            }
            return b;
        }
        return (n == 0) ? BigInteger.ZERO : BigInteger.ONE;
    }

    // --- 6. Đệ quy Fast Doubling (BigInt + Primitive) ---
    // Công thức: F(2n) = F(n)[2F(n+1) - F(n)] ...
    public static BigInteger algo6_RecursiveFastDoubling(int n) {
        if (n > 92) { // Nếu lớn hơn giới hạn Long, dùng công thức nhân đôi
            int m = (n / 2) + (n & 1);
            BigInteger fM = algo6_RecursiveFastDoubling(m);
            BigInteger fM_1 = algo6_RecursiveFastDoubling(m - 1);

            if ((n & 1) == 1) { // n lẻ
                return fM.pow(2).add(fM_1.pow(2));
            } else { // n chẵn
                return fM_1.shiftLeft(1).add(fM).multiply(fM);
            }
        }
        // Nếu nhỏ, dùng Long cho nhanh rồi ép kiểu về BigInteger
        return BigInteger.valueOf(algo4_IterativeFaster(n));
    }

    // --- 7. Đệ quy Fast Doubling + Cache (Tối ưu nhất cho n cực lớn) ---
    public static BigInteger algo7_RecursiveWithCache(int n) {
        SparseArray<BigInteger> cache = new SparseArray<>();
        return algo7_RecursiveWithCacheInternal(n, cache);
    }

    private static BigInteger algo7_RecursiveWithCacheInternal(int n, SparseArray<BigInteger> cache) {
        if (n > 92) {
            BigInteger fN = cache.get(n);
            if (fN == null) {
                int m = (n / 2) + (n & 1);
                BigInteger fM = algo7_RecursiveWithCacheInternal(m, cache);
                BigInteger fM_1 = algo7_RecursiveWithCacheInternal(m - 1, cache);

                if ((n & 1) == 1) {
                    fN = fM.pow(2).add(fM_1.pow(2));
                } else {
                    fN = fM_1.shiftLeft(1).add(fM).multiply(fM);
                }
                cache.put(n, fN);
            }
            return fN;
        }
        return BigInteger.valueOf(algo4_IterativeFaster(n));
    }
}