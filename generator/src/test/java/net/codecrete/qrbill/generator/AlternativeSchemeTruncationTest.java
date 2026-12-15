//
// Swiss QR Bill Generator
// Copyright (c) 2026 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

import net.codecrete.qrbill.testhelper.SampleData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for truncating long alternative scheme instructions in the payment part
 */
@DisplayName("Truncation of alternative schemes")
class AlternativeSchemeTruncationTest {

    private static final Pattern TRUNCATED_TEXT = Pattern.compile(">([^<>]*…)</text>");

    @Test
    void longInstruction_usesAvailableWidth() {
        Bill bill = SampleData.getExample1();
        bill.setAlternativeSchemes(new AlternativeScheme[] {
                new AlternativeScheme("Pay;" + "WWWW WWWW ".repeat(9))
        });
        bill.getFormat().setOutputSize(OutputSize.PAYMENT_PART_ONLY);
        bill.getFormat().setGraphicsFormat(GraphicsFormat.SVG);

        String svg = new String(QRBill.generate(bill), StandardCharsets.UTF_8);
        var matcher = TRUNCATED_TEXT.matcher(svg);
        assertTrue(matcher.find(), "truncated text with ellipsis expected");

        // The section is 138 mm wide, which fits roughly 50 of these wide characters at 7 pt.
        String truncated = matcher.group(1);
        assertTrue(truncated.length() > 35, "text truncated too early: " + truncated);
        assertTrue(truncated.length() < 85, "text not truncated: " + truncated);
    }
}
