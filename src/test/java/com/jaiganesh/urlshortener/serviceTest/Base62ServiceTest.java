package com.jaiganesh.urlshortener.serviceTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.jaiganesh.urlshortener.service.Base62Service;

class Base62ServiceTest {

    private final Base62Service service = new Base62Service();

    @Test
    void encodesKnownValues() {
        assertEquals("0", service.encode(0));
        assertEquals("Z", service.encode(61));
        assertEquals("10", service.encode(62));
    }

    @Test
    void decodeReversesEncode() {
        for (long n : new long[] {1, 61, 62, 3844, 1_000_000, Long.MAX_VALUE}) {
            assertEquals(n, service.decode(service.encode(n)));
        }
    }
}