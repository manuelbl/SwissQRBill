//
// Swiss QR Bill Generator
// Copyright (c) 2017 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

import net.codecrete.qrbill.canvas.Canvas;
import net.codecrete.qrcodepress.Ecc;
import net.codecrete.qrcodepress.Eci;
import net.codecrete.qrcodepress.QrCode;
import net.codecrete.qrcodepress.QrRectangle;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates the QR code for the Swiss QR bill.
 * <p>
 * Also provides functions to generate and decode the string embedded in the QR
 * code.
 * </p>
 */
class QRCode {

    static final double SIZE = QRBill.QR_CODE_WIDTH; // mm

    private final String embeddedText;

    /**
     * Creates an instance of the QR code for the specified bill data.
     * <p>
     * The bill data must have been validated and cleaned.
     * </p>
     *
     * @param bill bill data
     */
    QRCode(Bill bill) {
        embeddedText = QRCodeText.create(bill);
    }

    /**
     * Draws the QR code to the specified graphics context (canvas). The QR code is
     * always 46 mm by 46 mm.
     *
     * @param graphics graphics context
     * @param offsetX  x offset
     * @param offsetY  y offset
     * @throws IOException exception thrown in case of error in graphics context
     */
    void draw(Canvas graphics, double offsetX, double offsetY) throws IOException {
        QrCode qrCode = QrCode.builder()
                .text(embeddedText)
                .errorCorrection(Ecc.MEDIUM)
                .boostErrorCorrection(false)
                .eci(Eci.UTF_8)
                .build();
        int size = qrCode.getSize();

        // Scale the coordinate system such that a module has the size of one point (1/72 inch).
        // As canvases internally convert mm to points, the module coordinates become integers,
        // resulting in compact SVG and PDF output.
        final double unit = 25.4 / 72;
        double scale = SIZE / size / unit;
        graphics.setTransformation(offsetX, offsetY, 0, scale, scale);

        // Square in the center left free of modules to make room for the Swiss cross.
        // It covers at least 6.8 by 6.8 mm and is aligned with the modules.
        int start = (int) Math.floor((SIZE - 6.8) / 2 * size / SIZE);
        int end = size - start;

        // QR code modules (the canvas y-axis points up, the rectangles' y-axis points down)
        graphics.startPath();
        for (QrRectangle rect : qrCode.toRectangles()) {
            for (QrRectangle piece : subtractSquare(rect, start, end))
                graphics.addRectangle(piece.x() * unit, (size - piece.y() - piece.height()) * unit,
                        piece.width() * unit, piece.height() * unit);
        }
        graphics.fillPath(0, false);

        // Use mm units
        graphics.setTransformation(offsetX, offsetY, 0, 1, 1);

        // Swiss cross
        graphics.startPath();
        graphics.addRectangle(20, 20, 6, 6);
        graphics.fillPath(0, false);
        final double BAR_WIDTH = 7 / 6.0;
        final double BAR_LENGTH = 35 / 9.0;
        graphics.startPath();
        //       A----B
        //       |    |
        //       |    |
        // K-----L    C-----D
        // |                |
        // |                |
        // J-----I    F-----E
        //       |    |
        //       |    |
        //       H----G

        // Center is (23;23)
        // Start in A
        graphics.moveTo(23 - BAR_WIDTH / 2, 23 - BAR_LENGTH / 2);

        // Line to B
        graphics.lineTo(23 + BAR_WIDTH / 2, 23 - BAR_LENGTH / 2);

        // Line to C
        graphics.lineTo(23 + BAR_WIDTH / 2, 23 - BAR_WIDTH / 2);

        // Line to D
        graphics.lineTo(23 + BAR_LENGTH / 2, 23 - BAR_WIDTH / 2);

        // Line to E
        graphics.lineTo(23 + BAR_LENGTH / 2, 23 + BAR_WIDTH / 2);

        // Line to F
        graphics.lineTo(23 + BAR_WIDTH / 2, 23 + BAR_WIDTH / 2);

        // Line to G
        graphics.lineTo(23 + BAR_WIDTH / 2, 23 + BAR_LENGTH / 2);

        // Line to H
        graphics.lineTo(23 - BAR_WIDTH / 2, 23 + BAR_LENGTH / 2);

        // Line to I
        graphics.lineTo(23 - BAR_WIDTH / 2, 23 + BAR_WIDTH / 2);

        // Line to J
        graphics.lineTo(23 - BAR_LENGTH / 2, 23 + BAR_WIDTH / 2);

        // Line to K
        graphics.lineTo(23 - BAR_LENGTH / 2, 23 - BAR_WIDTH / 2);

        // Line to K
        graphics.lineTo(23 - BAR_WIDTH / 2, 23 - BAR_WIDTH / 2);

        graphics.fillPath(0xffffff, false);
    }

    /**
     * Subtracts a square from a rectangle.
     * <p>
     * The square spans from {@code start} (inclusive) to {@code end} (exclusive)
     * on both axes. The result consists of up to four non-overlapping rectangles:
     * the parts above and below the square at the rectangle's full width, and the
     * parts left and right of the square limited to the rows the square covers.
     * </p>
     *
     * @param rect  rectangle
     * @param start start of square (x and y)
     * @param end   end of square (x and y)
     * @return remaining parts of the rectangle (empty if it lies within the square)
     */
    static List<QrRectangle> subtractSquare(QrRectangle rect, int start, int end) {
        int left = rect.x();
        int right = left + rect.width();
        int top = rect.y();
        int bottom = top + rect.height();

        if (right <= start || left >= end || bottom <= start || top >= end)
            return List.of(rect);

        var pieces = new ArrayList<QrRectangle>(4);
        int midTop = Math.max(top, start);
        int midBottom = Math.min(bottom, end);
        if (top < start)
            pieces.add(new QrRectangle(left, top, rect.width(), start - top));
        if (bottom > end)
            pieces.add(new QrRectangle(left, end, rect.width(), bottom - end));
        if (left < start)
            pieces.add(new QrRectangle(left, midTop, start - left, midBottom - midTop));
        if (right > end)
            pieces.add(new QrRectangle(end, midTop, right - end, midBottom - midTop));
        return pieces;
    }
}
