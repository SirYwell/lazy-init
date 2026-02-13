package de.sirywell.lazy;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class LazyTest {

    @Test
    void testLazySimple() {
        Lazy<String> lazy = assertDoesNotThrow(() -> Lazy.lazy(String.class, () -> "x"));
        String res = assertDoesNotThrow(lazy::get);
        assertEquals("x", res);
    }
}
