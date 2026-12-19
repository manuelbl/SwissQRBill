//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

import net.codecrete.qrbill.canvas.Canvas;

import java.io.IOException;

/**
 * Layout and draw QR bill payment slip
 */
class BillLayout {

    private static final double PT_TO_MM = 25.4 / 72;
    private static final double MM_TO_PT = 72 / 25.4;
    private static final int FONT_SIZE_TITLE = 11; // pt
    private static final double SLIP_WIDTH = QRBill.QR_BILL_WIDTH; // mm
    private static final double SLIP_HEIGHT = QRBill.QR_BILL_HEIGHT; // mm
    private static final double MARGIN = 5; // mm
    private static final double RECEIPT_WIDTH = 62; // mm
    private static final double RECEIPT_TEXT_WIDTH = 52; // mm
    private static final double PP_AMOUNT_SECTION_WIDTH = 46; // mm
    private static final double PP_INFO_SECTION_WIDTH = 87; // mm
    private static final double AMOUNT_SECTION_TOP = 37; // mm (from bottom)
    private static final double BOX_TOP_PADDING = 2 * PT_TO_MM; // mm
    private static final double DEBTOR_BOX_WIDTH_PP = 65; // mm
    private static final double DEBTOR_BOX_HEIGHT_PP = 25; // mm
    private static final double DEBTOR_BOX_HEIGHT_RC = 20; // mm


    private final Bill bill;
    private final QRCode qrCode;
    private final Canvas graphics;

    private final BillTextFormatter formatter;

    // left margin of the receipt (in mm), between 5 mm and 12 mm
    private final double receiptLeftMargin;
    // available text width (in mm) of the receipt and the payment part's information section,
    // reduced by the part of the left and right margins exceeding the standard 5 mm
    private final double receiptTextWidth;
    private final double ppInfoSectionWidth;

    private String accountPayableTo;
    private String reference;
    private String additionalInfo;
    private String payableBy;
    private String amount;

    private String[] accountPayableToLines;
    private String[] additionalInfoLines;
    private String[] payableByLines;

    private double yPos;

    private int labelFontSize;
    private double labelAscender;
    private int textFontSize;
    private double textAscender;
    private double lineSpacing;
    private double extraSpacing;
    private final double paymentPartHoriOffset;


    BillLayout(Bill bill, Canvas graphics) {
        this.bill = bill;
        this.qrCode = new QRCode(bill);
        this.graphics = graphics;
        this.formatter = new BillTextFormatter(bill, true);
        this.receiptLeftMargin = Math.min(Math.max(bill.getFormat().getMarginLeft(), MARGIN), 12.0);
        double ppRightMargin = Math.min(Math.max(bill.getFormat().getMarginRight(), MARGIN), 12.0);
        this.receiptTextWidth = RECEIPT_TEXT_WIDTH - (receiptLeftMargin - MARGIN);
        this.ppInfoSectionWidth = PP_INFO_SECTION_WIDTH - (ppRightMargin - MARGIN);
        this.paymentPartHoriOffset = bill.getFormat().getOutputSize() == OutputSize.PAYMENT_PART_ONLY ? 0 : RECEIPT_WIDTH;
    }

    void draw() throws IOException {

        prepareText();

        // payment part

        final int PP_LABEL_PREF_FONT_SIZE = 8; // pt
        final int PP_TEXT_PREF_FONT_SIZE = 10; // pt
        final int PP_TEXT_MIN_FONT_SIZE = 8; // pt

        labelFontSize = PP_LABEL_PREF_FONT_SIZE;
        textFontSize = PP_TEXT_PREF_FONT_SIZE;

        while (true) {
            breakLines(ppInfoSectionWidth);
            var isTooTight = computePaymentPartSpacing();
            if (!isTooTight || textFontSize == PP_TEXT_MIN_FONT_SIZE)
                break;
            labelFontSize--;
            textFontSize--;
        }
        drawPaymentPart();

        if (bill.getFormat().getOutputSize() == OutputSize.PAYMENT_PART_ONLY)
            return;

        // receipt

        final int RC_LABEL_PREF_FONT_SIZE = 6; // pt
        final int RC_TEXT_PREF_FONT_SIZE = 8; // pt

        labelFontSize = RC_LABEL_PREF_FONT_SIZE;
        textFontSize = RC_TEXT_PREF_FONT_SIZE;
        // if too tight, reduce payable by (step 1), then payable to as well (step 2)
        for (int reduction = 0; ; reduction++) {
            breakLines(receiptTextWidth);
            var isTooTight = computeReceiptSpacing();
            if (!isTooTight || reduction == 2)
                break;
            prepareReducedReceiptText(reduction == 1);
        }
        drawReceipt();

        // border
        drawBorder();
    }

    private void drawPaymentPart() throws IOException {

        final double QR_CODE_BOTTOM = 42; // mm

        // title section
        graphics.setTransformation(paymentPartHoriOffset + MARGIN, 0, 0, 1, 1);
        yPos = SLIP_HEIGHT - MARGIN - graphics.getAscender(FONT_SIZE_TITLE);
        graphics.putText(getText(MultilingualText.KEY_PAYMENT_PART), 0, yPos, FONT_SIZE_TITLE, true);

        // Swiss QR code section
        qrCode.draw(graphics, paymentPartHoriOffset + MARGIN, QR_CODE_BOTTOM);

        // amount section
        drawPaymentPartAmountSection();

        // information section
        drawPaymentPartInformationSection();

        // further information section
        drawFurtherInformationSection();
    }

    private void drawPaymentPartAmountSection() throws IOException {

        final double CURRENCY_WIDTH_PP = 15; // mm
        final double AMOUNT_BOX_WIDTH_PP = 40; // mm
        final double AMOUNT_BOX_HEIGHT_PP = 15; // mm

        graphics.setTransformation(paymentPartHoriOffset + MARGIN, 0, 0, 1, 1);
        var y = drawCurrencyAndAmount(CURRENCY_WIDTH_PP);

        // box below the amount label
        if (amount == null) {
            y -= -textAscender + AMOUNT_BOX_HEIGHT_PP;
            drawCorners(PP_AMOUNT_SECTION_WIDTH + MARGIN - AMOUNT_BOX_WIDTH_PP, y, AMOUNT_BOX_WIDTH_PP, AMOUNT_BOX_HEIGHT_PP);
        }
    }

    private void drawPaymentPartInformationSection() throws IOException {
        graphics.setTransformation(paymentPartHoriOffset + PP_AMOUNT_SECTION_WIDTH + 2 * MARGIN, 0, 0, 1, 1);
        yPos = SLIP_HEIGHT - MARGIN - labelAscender;
        drawInformationSection(true, DEBTOR_BOX_WIDTH_PP, DEBTOR_BOX_HEIGHT_PP);
    }

    private void drawFurtherInformationSection() throws IOException {

        final int FONT_SIZE = 7;
        final int LINE_SPACING = 8;
        final double FURTHER_INFORMATION_SECTION_TOP = 15; // mm

        if (bill.getAlternativeSchemes() == null || bill.getAlternativeSchemes().length == 0)
            return;

        graphics.setTransformation(paymentPartHoriOffset + MARGIN, 0, 0, 1, 1);
        var y = FURTHER_INFORMATION_SECTION_TOP - graphics.getAscender(FONT_SIZE);
        // spans amount and information section
        var maxWidth = PP_AMOUNT_SECTION_WIDTH + MARGIN + ppInfoSectionWidth;

        for (AlternativeScheme scheme : bill.getAlternativeSchemes()) {
            var boldTextWidth = graphics.getTextWidth(scheme.getName(), FONT_SIZE, true);
            graphics.putText(scheme.getName(), 0, y, FONT_SIZE, true);

            var normalText = truncateText(scheme.getInstructionWithoutName(), maxWidth - boldTextWidth, FONT_SIZE);
            graphics.putText(normalText, boldTextWidth, y, FONT_SIZE, false);
            y -= LINE_SPACING * PT_TO_MM;
        }
    }

    private void drawReceipt() throws IOException {

        // "Receipt" title
        graphics.setTransformation(receiptLeftMargin, 0, 0, 1, 1);
        yPos = SLIP_HEIGHT - MARGIN - graphics.getAscender(FONT_SIZE_TITLE);
        graphics.putText(getText(MultilingualText.KEY_RECEIPT), 0, yPos, FONT_SIZE_TITLE, true);

        // information section
        drawReceiptInformationSection();

        // amount section
        drawReceiptAmountSection();

        // acceptance point
        drawReceiptAcceptancePointSection();
    }

    private void drawReceiptInformationSection() throws IOException {

        final double TITLE_HEIGHT = 7; // mm

        yPos = SLIP_HEIGHT - MARGIN - TITLE_HEIGHT - labelAscender;
        drawInformationSection(false, receiptTextWidth, DEBTOR_BOX_HEIGHT_RC);
    }

    private void drawReceiptAmountSection() throws IOException {

        final double CURRENCY_WIDTH_RC = 12; // mm
        final double AMOUNT_BOX_WIDTH_RC = 30; // mm
        final double AMOUNT_BOX_HEIGHT_RC = 10; // mm

        drawCurrencyAndAmount(CURRENCY_WIDTH_RC);

        // box to the right of the amount label
        if (amount == null) {
            // The box's right edge is aligned with the text width. Its left edge stays in place so
            // that, for larger left margins, the box shrinks instead of overlapping the amount label.
            var boxX = RECEIPT_TEXT_WIDTH - AMOUNT_BOX_WIDTH_RC;
            drawCorners(boxX, AMOUNT_SECTION_TOP - AMOUNT_BOX_HEIGHT_RC,
                    receiptTextWidth - boxX, AMOUNT_BOX_HEIGHT_RC);
        }
    }

    // Draws the information section (payable to, reference, additional information, payable by)
    // starting at yPos. Additional information is only drawn if includeAdditionalInfo is set.
    private void drawInformationSection(boolean includeAdditionalInfo, double debtorBoxWidth, double debtorBoxHeight)
            throws IOException {

        // account and creditor
        drawLabelAndTextLines(MultilingualText.KEY_ACCOUNT_PAYABLE_TO, accountPayableToLines);

        // reference
        if (reference != null)
            drawLabelAndText(MultilingualText.KEY_REFERENCE, reference);

        // additional information
        if (includeAdditionalInfo && additionalInfo != null)
            drawLabelAndTextLines(MultilingualText.KEY_ADDITIONAL_INFORMATION, additionalInfoLines);

        // payable by
        if (payableBy != null) {
            drawLabelAndTextLines(MultilingualText.KEY_PAYABLE_BY, payableByLines);
        } else {
            drawLabel(MultilingualText.KEY_PAYABLE_BY_NAME_ADDRESS);
            yPos -= -textAscender + BOX_TOP_PADDING;
            yPos -= debtorBoxHeight;
            drawCorners(0, yPos, debtorBoxWidth, debtorBoxHeight);
        }
    }

    // Draws the currency and amount labels, the currency and the amount (if available).
    // Returns the baseline of the currency and amount text.
    private double drawCurrencyAndAmount(double currencyWidth) throws IOException {
        var labelY = AMOUNT_SECTION_TOP - labelAscender;
        var textY = labelY - (textFontSize + 3) * PT_TO_MM;

        graphics.putText(getText(MultilingualText.KEY_CURRENCY), 0, labelY, labelFontSize, true);
        graphics.putText(bill.getCurrency(), 0, textY, textFontSize, false);

        graphics.putText(getText(MultilingualText.KEY_AMOUNT), currencyWidth, labelY, labelFontSize, true);
        if (amount != null)
            graphics.putText(amount, currencyWidth, textY, textFontSize, false);

        return textY;
    }

    private void drawReceiptAcceptancePointSection() throws IOException {

        final double ACCEPTANCE_POINT_SECTION_TOP = 23; // mm (from bottom)

        var label = getText(MultilingualText.KEY_ACCEPTANCE_POINT);
        var y = ACCEPTANCE_POINT_SECTION_TOP - labelAscender;
        var w = graphics.getTextWidth(label, labelFontSize, true);
        graphics.putText(label, receiptTextWidth - w, y, labelFontSize, true);
    }

    private boolean computePaymentPartSpacing() {

        final double PP_INFO_SECTION_MAX_HEIGHT = 85; // mm

        // extra spacing line if there are alternative schemes
        var hasAlternativeSchemes = bill.getAlternativeSchemes() != null && bill.getAlternativeSchemes().length > 0;
        return computeInformationSectionSpacing(PP_INFO_SECTION_MAX_HEIGHT, true, DEBTOR_BOX_HEIGHT_PP,
                hasAlternativeSchemes ? 1 : 0);
    }

    private boolean computeReceiptSpacing() {

        final double RECEIPT_MAX_HEIGHT = 56; // mm

        return computeInformationSectionSpacing(RECEIPT_MAX_HEIGHT, false, DEBTOR_BOX_HEIGHT_RC, 1);
    }

    // Computes the spacing for the information section as drawn by drawInformationSection().
    // numTrailingExtraLines: number of extra spacing lines after the section
    private boolean computeInformationSectionSpacing(double maxHeight, boolean includeAdditionalInfo,
                                                     double debtorBoxHeight, int numTrailingExtraLines) {
        // numExtraLines: the number of lines between text blocks
        var numTextLines = 0;
        var numExtraLines = numTrailingExtraLines;
        var fixedHeight = 0.0;

        numTextLines += 1 + accountPayableToLines.length;
        if (reference != null) {
            numExtraLines++;
            numTextLines += 2;
        }
        if (includeAdditionalInfo && additionalInfo != null) {
            numExtraLines++;
            numTextLines += 1 + additionalInfoLines.length;
        }
        numExtraLines++;
        if (payableBy != null) {
            numTextLines += 1 + payableByLines.length;
        } else {
            numTextLines += 1;
            fixedHeight += debtorBoxHeight;
        }

        return computeSpacing(maxHeight, fixedHeight, numTextLines, numExtraLines);
    }

    private boolean computeSpacing(double maxHeight, double fixedHeight, int numTextLines, int numExtraLines) {

        lineSpacing = (textFontSize + 1) * PT_TO_MM;
        extraSpacing = (maxHeight - fixedHeight - numTextLines * lineSpacing) / numExtraLines;
        extraSpacing = Math.min(Math.max(extraSpacing, 0), lineSpacing);

        labelAscender = graphics.getAscender(labelFontSize);
        textAscender = graphics.getAscender(textFontSize);

        return extraSpacing / lineSpacing < 0.8;
    }

    void drawBorder() throws IOException {
        var separatorType = bill.getFormat().getSeparatorType();
        var outputSize = bill.getFormat().getOutputSize();

        if (separatorType == SeparatorType.NONE)
            return;

        var hasScissors = separatorType == SeparatorType.SOLID_LINE_WITH_SCISSORS
                || separatorType == SeparatorType.DASHED_LINE_WITH_SCISSORS
                || separatorType == SeparatorType.DOTTED_LINE_WITH_SCISSORS;

        Canvas.LineStyle lineStyle;
        double lineWidth;
        switch (separatorType) {
            case DASHED_LINE, DASHED_LINE_WITH_SCISSORS -> {
                lineStyle = Canvas.LineStyle.DASHED;
                lineWidth = 0.6;
            }
            case DOTTED_LINE, DOTTED_LINE_WITH_SCISSORS -> {
                lineStyle = Canvas.LineStyle.DOTTED;
                lineWidth = 0.75;
            }
            // NONE, SOLID_LINE, SOLID_LINE_WITH_SCISSORS (default required for definite assignment)
            default -> {
                lineStyle = Canvas.LineStyle.SOLID;
                lineWidth = 0.5;
            }
        }

        graphics.setTransformation(0, 0, 0, 1, 1);

        // draw vertical separator line between receipt and payment part
        graphics.startPath();
        graphics.moveTo(RECEIPT_WIDTH, 0);
        if (hasScissors) {
            graphics.lineTo(RECEIPT_WIDTH, SLIP_HEIGHT - 8);
            graphics.moveTo(RECEIPT_WIDTH, SLIP_HEIGHT - 5);
        }
        graphics.lineTo(RECEIPT_WIDTH, SLIP_HEIGHT);

        // draw horizontal separator line between bill and rest of A4 sheet
        if (outputSize != OutputSize.QR_BILL_ONLY) {
            graphics.moveTo(0, SLIP_HEIGHT);
            if (hasScissors) {
                graphics.lineTo(5, SLIP_HEIGHT);
                graphics.moveTo(8, SLIP_HEIGHT);
            }
            graphics.lineTo(SLIP_WIDTH, SLIP_HEIGHT);
        }
        graphics.strokePath(lineWidth, 0, lineStyle, false);

        // draw scissors
        if (hasScissors) {
            drawScissors(RECEIPT_WIDTH, SLIP_HEIGHT - 5, 0);
            if (outputSize != OutputSize.QR_BILL_ONLY)
                drawScissors(5, SLIP_HEIGHT, Math.PI / 2.0);
        }
    }

    private void drawScissors(double x, double y, double angle) throws IOException {
        drawScissorsBlade(x, y, 3, angle, false);
        drawScissorsBlade(x, y, 3, angle, true);
    }

    @SuppressWarnings("SameParameterValue")
    private void drawScissorsBlade(double x, double y, double size, double angle, boolean mirrored) throws IOException {
        var scale = size / 476.0;
        var xOffset = 0.36 * size;
        var yOffset = -1.05 * size;
        // translation of translate(x, y) -> rotate(angle) -> translate(dx, yOffset)
        var dx = mirrored ? xOffset : -xOffset;
        var tx = x + dx * Math.cos(angle) - yOffset * Math.sin(angle);
        var ty = y + dx * Math.sin(angle) + yOffset * Math.cos(angle);
        graphics.setTransformation(tx, ty, angle, mirrored ? -scale : scale, scale);

        graphics.startPath();
        graphics.moveTo(46.48, 126.784);
        graphics.cubicCurveTo(34.824, 107.544, 28.0, 87.924, 28.0, 59.0);
        graphics.cubicCurveTo(28.0, 36.88, 33.387, 16.436, 42.507, -0.124);
        graphics.lineTo(242.743, 326.63);
        graphics.cubicCurveTo(246.359, 332.53, 254.836, 334.776, 265.31, 328.678);
        graphics.cubicCurveTo(276.973, 321.89, 290.532, 318.0, 305.0, 318.0);
        graphics.cubicCurveTo(348.63, 318.0, 384.0, 353.37, 384.0, 397.0);
        graphics.cubicCurveTo(384.0, 440.63, 348.63, 476.0, 305.0, 476.0);
        graphics.cubicCurveTo(278.066, 476.0, 254.28, 462.521, 240.02, 441.94);
        graphics.lineTo(46.48, 126.785);
        graphics.closeSubpath();
        graphics.moveTo(303.5, 446.0);
        graphics.cubicCurveTo(330.286, 446.0, 352.0, 424.286, 352.0, 397.5);
        graphics.cubicCurveTo(352.0, 370.714, 330.286, 349.0, 303.5, 349.0);
        graphics.cubicCurveTo(276.714, 349.0, 255.0, 370.714, 255.0, 397.5);
        graphics.cubicCurveTo(255.0, 424.286, 276.714, 446.0, 303.5, 446.0);
        graphics.closeSubpath();
        graphics.fillPath(0, true);
    }

    // Draws a label at (0, yPos) and advances vertically.
    // yPos is taken as the baseline for the text.
    private void drawLabel(String labelKey) throws IOException {
        graphics.putText(getText(labelKey), 0, yPos, labelFontSize, true);
        yPos -= lineSpacing;
    }

    // Draws a label and a single line of text at (0, yPos) and advances vertically.
    // yPos is taken as the baseline for the text.
    @SuppressWarnings("SameParameterValue")
    private void drawLabelAndText(String labelKey, String text) throws IOException {
        drawLabel(labelKey);
        graphics.putText(text, 0, yPos, textFontSize, false);
        yPos -= lineSpacing + extraSpacing;
    }

    // Draws a label and a multiple lines of text at (0, yPos) and advances vertically.
    // yPos is taken as the baseline for the text.
    private void drawLabelAndTextLines(String labelKey, String[] textLines) throws IOException {
        drawLabel(labelKey);
        var leading = lineSpacing - graphics.getLineHeight(textFontSize);
        graphics.putTextLines(textLines, 0, yPos, textFontSize, leading);
        yPos -= textLines.length * lineSpacing + extraSpacing;
    }

    // Prepare the formatted text
    private void prepareText() {
        accountPayableTo = formatter.getPayableTo();
        reference = formatter.getReference();
        additionalInfo = formatter.getAdditionalInformation();
        payableBy = formatter.getPayableBy();
        amount = formatter.getAmount();
    }

    private void prepareReducedReceiptText(boolean reduceBoth) {
        if (reduceBoth)
            accountPayableTo = formatter.getPayableToReduced();

        payableBy = formatter.getPayableByReduced();
    }

    // Prepare the text (by breaking it into lines where necessary)
    private void breakLines(double maxWidth) {
        accountPayableToLines = graphics.splitLines(accountPayableTo, maxWidth * MM_TO_PT, textFontSize);
        if (additionalInfo != null)
            additionalInfoLines = graphics.splitLines(additionalInfo, maxWidth * MM_TO_PT, textFontSize);
        if (payableBy != null)
            payableByLines = graphics.splitLines(payableBy, maxWidth * MM_TO_PT, textFontSize);
    }


    private static final double CORNER_STROKE_WIDTH = 0.75;

    private void drawCorners(double x, double y, double width, double height) throws IOException {
        final var lwh = CORNER_STROKE_WIDTH * 0.5 * PT_TO_MM;
        final var s = 3.0;

        graphics.startPath();

        graphics.moveTo(x + lwh, y + s);
        graphics.lineTo(x + lwh, y + lwh);
        graphics.lineTo(x + s, y + lwh);

        graphics.moveTo(x + width - s, y + lwh);
        graphics.lineTo(x + width - lwh, y + lwh);
        graphics.lineTo(x + width - lwh, y + s);

        graphics.moveTo(x + width - lwh, y + height - s);
        graphics.lineTo(x + width - lwh, y + height - lwh);
        graphics.lineTo(x + width - s, y + height - lwh);

        graphics.moveTo(x + s, y + height - lwh);
        graphics.lineTo(x + lwh, y + height - lwh);
        graphics.lineTo(x + lwh, y + height - s);

        graphics.strokePath(CORNER_STROKE_WIDTH, 0, Canvas.LineStyle.SOLID, false);
    }

    // Truncates the text at a word boundary and appends an ellipsis if it is wider than maxWidth (in mm).
    @SuppressWarnings("SameParameterValue")
    private String truncateText(String text, double maxWidth, int fontSize) {
        if (graphics.getTextWidth(text, fontSize, false) < maxWidth)
            return text;

        var ellipsisWidth = graphics.getTextWidth("…", fontSize, false);
        var lines = graphics.splitLines(text, (maxWidth - ellipsisWidth) * MM_TO_PT, fontSize);
        return lines[0] + "…";
    }

    private String getText(String textKey) {
        return MultilingualText.getText(textKey, bill.getFormat().getLanguage());
    }
}
