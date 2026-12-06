//
// Swiss QR Bill Generator
// Copyright (c) 2017 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

import net.codecrete.qrcodepress.QrRectangle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for subtracting the central square from QR code rectangles.
 * The square spans from 10 to 15 on both axes.
 */
@DisplayName("QR code square subtraction")
class QRCodeSquareTest {

    private static final int START = 10;
    private static final int END = 15;

    private static List<QrRectangle> subtract(int x, int y, int width, int height) {
        return QRCode.subtractSquare(new QrRectangle(x, y, width, height), START, END);
    }

    @Test
    void noOverlap() {
        assertEquals(List.of(new QrRectangle(0, 0, 10, 10)), subtract(0, 0, 10, 10));
        assertEquals(List.of(new QrRectangle(15, 10, 3, 5)), subtract(15, 10, 3, 5));
        assertEquals(List.of(new QrRectangle(10, 15, 5, 2)), subtract(10, 15, 5, 2));
    }

    @Test
    void fullyInside() {
        assertEquals(List.of(), subtract(11, 12, 2, 1));
        assertEquals(List.of(), subtract(10, 10, 5, 5));
    }

    @Test
    void overlapsTop() {
        assertEquals(List.of(new QrRectangle(11, 8, 2, 2)), subtract(11, 8, 2, 4));
    }

    @Test
    void overlapsBottom() {
        assertEquals(List.of(new QrRectangle(11, 15, 2, 2)), subtract(11, 13, 2, 4));
    }

    @Test
    void overlapsLeft() {
        assertEquals(List.of(new QrRectangle(8, 11, 2, 1)), subtract(8, 11, 4, 1));
    }

    @Test
    void overlapsRight() {
        assertEquals(List.of(new QrRectangle(15, 11, 2, 1)), subtract(13, 11, 4, 1));
    }

    @Test
    void overlapsCorner() {
        assertEquals(List.of(
                new QrRectangle(8, 8, 4, 2),
                new QrRectangle(8, 10, 2, 2)
        ), subtract(8, 8, 4, 4));
    }

    @Test
    void crossesHorizontally() {
        assertEquals(List.of(
                new QrRectangle(5, 12, 5, 2),
                new QrRectangle(15, 12, 5, 2)
        ), subtract(5, 12, 15, 2));
    }

    @Test
    void crossesVertically() {
        assertEquals(List.of(
                new QrRectangle(12, 5, 1, 5),
                new QrRectangle(12, 15, 1, 5)
        ), subtract(12, 5, 1, 15));
    }

    @Test
    void enclosesSquare() {
        assertEquals(List.of(
                new QrRectangle(8, 8, 9, 2),
                new QrRectangle(8, 15, 9, 2),
                new QrRectangle(8, 10, 2, 5),
                new QrRectangle(15, 10, 2, 5)
        ), subtract(8, 8, 9, 9));
    }
}
