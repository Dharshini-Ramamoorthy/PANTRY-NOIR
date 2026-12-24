package com.pantrynoir.recipe.util;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public final class IngredientMatcher {

    private static final Set<String> DESCRIPTORS = Set.of(
            "fresh", "organic", "raw", "ripe", "chopped", "sliced", "diced",
            "minced", "dried", "frozen", "baby", "large", "small", "medium",
            "whole", "ground", "crushed", "extra", "virgin", "unsalted",
            "salted", "low-fat", "lean", "boneless", "skinless"
    );

    private IngredientMatcher() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.isEmpty()) {
            return "";
        }
        String filtered = Arrays.stream(cleaned.split(" "))
                .filter(t -> !DESCRIPTORS.contains(t))
                .collect(Collectors.joining(" "))
                .trim();
        return filtered.isEmpty() ? cleaned : filtered;
    }

    /**
     * Singularizes only the final token carefully to handle common plural variations
     * (e.g., tomatoes -> tomato, eggs -> egg, berries -> berry) without substring matching.
     */
    public static String canonicalize(String normalized) {
        if (normalized == null || normalized.isBlank()) {
            return "";
        }
        String[] parts = normalized.split(" ");
        int last = parts.length - 1;
        parts[last] = singularizeWord(parts[last]);
        return String.join(" ", parts);
    }

    public static boolean matches(String pantryNormalized, String recipeNormalized) {
        if (pantryNormalized == null || recipeNormalized == null) {
            return false;
        }
        String p = canonicalize(normalize(pantryNormalized));
        String r = canonicalize(normalize(recipeNormalized));
        if (p.isEmpty() || r.isEmpty()) {
            return false;
        }
        return p.equals(r);
    }

    private static String singularizeWord(String word) {
        if (word.length() <= 3) {
            return word;
        }
        if (word.endsWith("ies") && word.length() > 4) {
            return word.substring(0, word.length() - 3) + "y";
        }
        if (word.endsWith("oes") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("es") && (word.endsWith("shes") || word.endsWith("ches") || word.endsWith("xes") || word.endsWith("sses"))) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("s") && !word.endsWith("ss") && !word.endsWith("us")) {
            return word.substring(0, word.length() - 1);
        }
        return word;
    }
}
