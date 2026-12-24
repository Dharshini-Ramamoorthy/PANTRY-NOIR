package com.pantrynoir.pantry.util;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public final class IngredientNormalizer {

    private static final Set<String> DESCRIPTORS = Set.of(
            "fresh", "organic", "raw", "ripe", "chopped", "sliced", "diced",
            "minced", "dried", "frozen", "baby", "large", "small", "medium",
            "whole", "ground", "crushed", "extra", "virgin", "unsalted",
            "salted", "low-fat", "lean", "boneless", "skinless"
    );

    private IngredientNormalizer() {
    }

    public static String normalize(String rawName) {
        if (rawName == null) {
            return "";
        }
        String cleaned = rawName.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (cleaned.isEmpty()) {
            return "";
        }

        String filtered = Arrays.stream(cleaned.split(" "))
                .filter(token -> !DESCRIPTORS.contains(token))
                .collect(Collectors.joining(" "))
                .trim();

        return filtered.isEmpty() ? cleaned : filtered;
    }

    public static String formatDisplayName(String rawName) {
        if (rawName == null) {
            return "";
        }
        String trimmed = rawName.trim().replaceAll("\\s+", " ");
        if (trimmed.isEmpty()) {
            return "";
        }
        return Arrays.stream(trimmed.split(" "))
                .map(word -> word.isEmpty()
                        ? word
                        : Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }
}
