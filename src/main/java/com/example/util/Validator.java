package com.example.util;

/*
1️⃣ SIMPLE VALIDATION HELPERS
*/

public class Validator {

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
