//
// Swiss QR Bill Generator
// Copyright (c) 2020 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

import net.codecrete.qrbill.canvas.PDFCanvas;
import net.codecrete.qrbill.testhelper.FileComparison;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Unit tests for adding separator lines
 */
@DisplayName("PDF canvas test")
class AddSeparatorLinesTest {

    private Path qrBillPath;

    @SuppressWarnings("DataFlowIssue")
    @BeforeEach
    void init() throws URISyntaxException {
        qrBillPath = Paths.get(getClass().getResource("/bill_no_lines.pdf").toURI());
    }

    @Test
    void addBothSeparators() throws IOException {
        try (PDFCanvas canvas = new PDFCanvas(qrBillPath, 0)) {
            QRBill.drawSeparators(SeparatorType.DOTTED_LINE_WITH_SCISSORS, true, canvas);
            byte[] imageData = canvas.toByteArray();
            FileComparison.assertFileContentsEqual(imageData, "a4bill_postproc1.pdf");
        }
    }

    @Test
    void addVerticalSeparator() throws IOException {
        try (PDFCanvas canvas = new PDFCanvas(qrBillPath, 0)) {
            QRBill.drawSeparators(SeparatorType.DASHED_LINE_WITH_SCISSORS, false, canvas);
            byte[] imageData = canvas.toByteArray();
            FileComparison.assertFileContentsEqual(imageData, "a4bill_postproc2.pdf");
        }
    }
}
