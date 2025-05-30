package util;

import java.util.UUID;

public class CodeGenerator {
    private static final int RANDOM_PART_LENGTH = 6;

    public static String generateUniqueCodeWithPrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("Prefix cannot be null or empty for code generation.");
        }
        String uniquePart = UUID.randomUUID().toString()
                .replaceAll("-", "")
                .substring(0, RANDOM_PART_LENGTH)
                .toUpperCase();
        return prefix.toUpperCase() + "_" + uniquePart;
    }
}
