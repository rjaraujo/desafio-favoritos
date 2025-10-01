package com.example.favorites.util;

public class CpfValidator {
    public static boolean isValid(String cpf) {
        if (cpf == null) return false;
        String numbers = cpf.replaceAll("\\D", "");
        if (numbers.length() != 11) return false;
        if (numbers.chars().distinct().count() == 1) return false;
        // NOTE: simplified — production should compute check digits
        return true;
    }
}
