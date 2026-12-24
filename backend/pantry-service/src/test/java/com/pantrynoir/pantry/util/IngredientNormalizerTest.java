package com.pantrynoir.pantry.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IngredientNormalizerTest {

    @Test
    void normalizesWhitespaceCaseAndFreshnessDescriptors() {
        assertEquals("spinach", IngredientNormalizer.normalize(" Fresh Spinach "));
        assertEquals("chicken breast", IngredientNormalizer.normalize("Organic Boneless Chicken Breast"));
        assertEquals("olive oil", IngredientNormalizer.normalize("Extra Virgin Olive Oil"));
    }

    @Test
    void preservesReadableDisplayName() {
        assertEquals("Fresh Spinach", IngredientNormalizer.formatDisplayName("  fresh   spinach  "));
    }
}
