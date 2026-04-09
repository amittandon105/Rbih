package com.example.util;

import java.math.*;
public class EmiCalculator {

    public static BigDecimal calculateEmi(BigDecimal p, BigDecimal rate, int n) {

        BigDecimal r = rate.divide(BigDecimal.valueOf(1200), 10, BigDecimal.ROUND_HALF_UP);

        BigDecimal pow = (r.add(BigDecimal.ONE)).pow(n);

        BigDecimal num = p.multiply(r).multiply(pow);
        BigDecimal den = pow.subtract(BigDecimal.ONE);

        return num.divide(den, 2, BigDecimal.ROUND_HALF_UP);
    }
}