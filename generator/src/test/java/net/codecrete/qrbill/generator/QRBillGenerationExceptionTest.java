//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

package net.codecrete.qrbill.generator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link QRBillGenerationException} class
 */
@DisplayName("QRBillGenerationException exceptions")
class QRBillGenerationExceptionTest {

    @Test
    void messageOnly() {
        QRBillGenerationException e = assertThrows(QRBillGenerationException.class, () -> {
            throw new QRBillGenerationException("ABC");
        });
        assertEquals("ABC", e.getMessage());
        assertNull(e.getCause());
    }

    @Test
    void messageAndCause() {
        QRBillGenerationException e = assertThrows(QRBillGenerationException.class, QRBillGenerationExceptionTest::triggerNPE);
        assertEquals("QRS", e.getMessage());
        assertSame(NullPointerException.class, e.getCause().getClass());
    }

    @SuppressWarnings({"DataFlowIssue", "ResultOfMethodCallIgnored"})
    private static void triggerNPE() {
        try {
            ((String) null).length();
        } catch (Exception npe) {
            throw new QRBillGenerationException("QRS", npe);
        }
    }
}
