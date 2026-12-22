//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

package net.codecrete.qrbill.generator;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Formatting properties for the QR bill.
 */
public class BillFormat implements Serializable {

    /**
     * Default width of the left and right margins, in mm.
     */
    public static final double DEFAULT_MARGIN_WIDTH = 5.0;

    @Serial
    private static final long serialVersionUID = -2874086922578292745L;

    /** Output size */
    private OutputSize outputSize = OutputSize.QR_BILL_ONLY;
    /** Language */
    private Language language = Language.EN;
    /** Separator type */
    private SeparatorType separatorType = SeparatorType.DASHED_LINE_WITH_SCISSORS;
    /** Font family */
    private String fontFamily = "Helvetica,Arial,\"Liberation Sans\"";
    /** Graphics format */
    private GraphicsFormat graphicsFormat = GraphicsFormat.SVG;
    /** Resolution, in dpi */
    private int resolution = 144;
    /** Left margin, in mm */
    private double marginLeft = DEFAULT_MARGIN_WIDTH;
    /** Right margin, in mm */
    private double marginRight = DEFAULT_MARGIN_WIDTH;
    /** ISO country code of local country */
    private String localCountryCode = "CH";

    /**
     * Creates a new instance with default values.
     */
    public BillFormat() {
        // default constructor
    }

    /**
     * Copy constructor: creates a copy of the specified format.
     *
     * @param format the format to copy
     */
    public BillFormat(BillFormat format) {
        outputSize = format.outputSize;
        language = format.language;
        separatorType = format.separatorType;
        fontFamily = format.fontFamily;
        graphicsFormat = format.graphicsFormat;
        resolution = format.resolution;
        marginLeft = format.marginLeft;
        marginRight = format.marginRight;
        localCountryCode = format.localCountryCode;
    }

    /**
     * Gets the output size of the generated QR bill.
     * <p>
     * Defaults to {@link OutputSize#QR_BILL_ONLY}, i.e., the QR bill only (about 210 by 105 mm).
     * </p>
     *
     * @return the output size
     * @see <a href="https://github.com/manuelbl/SwissQRBill/wiki/Output-Sizes">Output Sizes (in Wiki)</a>
     */
    public OutputSize getOutputSize() {
        return outputSize;
    }

    /**
     * Sets the output size of the generated QR bill.
     *
     * @param outputSize the output size
     * @see <a href="https://github.com/manuelbl/SwissQRBill/wiki/Output-Sizes">Output Sizes (in Wiki)</a>
     */
    public void setOutputSize(OutputSize outputSize) {
        this.outputSize = outputSize;
    }

    /**
     * Gets the bill language.
     * <p>
     * Defaults to EN (English).
     * </p>
     *
     * @return the language
     */
    public Language getLanguage() {
        return language;
    }

    /**
     * Sets the bill language.
     *
     * @param language the language
     */
    public void setLanguage(Language language) {
        this.language = language;
    }

    /**
     * Gets the type of separator drawn above and between the payment part and the receipt.
     * <p>
     * Defaults to {@link SeparatorType#DASHED_LINE_WITH_SCISSORS}.
     * </p>
     *
     * @return the separator type
     */
    public SeparatorType getSeparatorType() {
        return separatorType;
    }

    /**
     * Sets the type of separator drawn above and between the payment part and the receipt.
     *
     * @param separatorType the separator type
     */
    public void setSeparatorType(SeparatorType separatorType) {
        this.separatorType = separatorType;
    }

    /**
     * Gets the font family used for the text.
     * <p>
     * According to the implementation guidelines, Arial, Frutiger, Helvetica and Liberation Sans
     * are the only permitted fonts.
     * </p>
     * <p>
     * Two styles of the font are used: normal/regular and bold.
     * </p>
     * <p>
     * Defaults to "Helvetica".
     * </p>
     *
     * @return the font family name
     */
    public String getFontFamily() {
        return fontFamily;
    }

    /**
     * Sets the font family used for the text.
     * <p>
     * According to the implementation guidelines, Arial, Frutiger, Helvetica and Liberation Sans
     * are the only permitted fonts. However, any string is accepted, as the font name might be
     * more elaborate, such as "Frutiger 55 Regular".
     * </p>
     * <p>
     * Two styles of the font are used: normal/regular and bold.
     * </p>
     * <p>
     * Defaults to "Helvetica".
     * </p>
     *
     * @param fontFamily the font family name
     */
    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }

    /**
     * Gets the graphics format of the generated QR bill.
     * <p>
     * Defaults to SVG.
     * </p>
     *
     * @return the graphics format
     */
    public GraphicsFormat getGraphicsFormat() {
        return graphicsFormat;
    }

    /**
     * Sets the graphics format of the generated QR bill.
     *
     * @param graphicsFormat the graphics format
     */
    public void setGraphicsFormat(GraphicsFormat graphicsFormat) {
        this.graphicsFormat = graphicsFormat;
    }

    /**
     * Gets the resolution for pixel graphics formats.
     * <p>
     * Defaults to 144 dpi.
     * </p>
     *
     * @return the graphics resolution, in dpi
     */
    public int getResolution() {
        return resolution;
    }

    /**
     * Sets the resolution for pixel graphics formats.
     *
     * @param resolution the graphics resolution, in dpi
     */
    public void setResolution(int resolution) {
        this.resolution = resolution;
    }

    /**
     * Gets the width of the left margin (from the edge of the paper to the start of the text).
     * <p>
     * Valid values are between 5 mm and 12 mm. The default is 5 mm.
     * </p>
     * <p>
     * Values other than 5 mm are not fully standard-compliant, as the fields in the receipt on the left-hand side
     * become narrower. This is especially obvious if <i>Payable by</i> or <i>Amount</i> are not pre-filled,
     * so that the black corner marks are printed instead of text. Yet values higher than 5 mm are more compatible
     * with typical office and home printers, which are not capable of printing up to the edge of the paper and
     * require a margin wider than 5 mm.
     * </p>
     *
     * @return the margin width, in mm
     */
    public double getMarginLeft() {
        return marginLeft;
    }

    /**
     * Sets the width of the left margin (from the edge of the paper to the start of the text).
     * <p>
     * Valid values are between 5 mm and 12 mm. The default is 5 mm.
     * </p>
     * <p>
     * Values other than 5 mm are not fully standard-compliant, as the fields in the receipt on the left-hand side
     * become narrower. This is especially obvious if <i>Payable by</i> or <i>Amount</i> are not pre-filled,
     * so that the black corner marks are printed instead of text. Yet values higher than 5 mm are more compatible
     * with typical office and home printers, which are not capable of printing up to the edge of the paper and
     * require a margin wider than 5 mm.
     * </p>
     *
     * @param marginLeft the margin width, in mm
     */
    public void setMarginLeft(double marginLeft) {
        this.marginLeft = marginLeft;
    }

    /**
     * Gets the width of the right margin (from the end of the text to the edge of the paper).
     * <p>
     * Valid values are between 5 mm and 12 mm. The default is 5 mm.
     * </p>
     * <p>
     * Values other than 5 mm are not fully standard-compliant, but are more compatible with typical office and home
     * printers, which are not capable of printing up to the edge of the paper and require a margin wider than 5 mm.
     * </p>
     *
     * @return the margin width, in mm
     */
    public double getMarginRight() {
        return marginRight;
    }

    /**
     * Sets the width of the right margin (from the end of the text to the edge of the paper).
     * <p>
     * Valid values are between 5 mm and 12 mm. The default is 5 mm.
     * </p>
     * <p>
     * Values other than 5 mm are not fully standard-compliant, but are more compatible with typical office and home
     * printers, which are not capable of printing up to the edge of the paper and require a margin wider than 5 mm.
     * </p>
     *
     * @param marginRight the margin width, in mm
     */
    public void setMarginRight(double marginRight) {
        this.marginRight = marginRight;
    }

    /**
     * Gets the local country code.
     * <p>
     * For postal addresses of this country, the country code is omitted. For all other
     * countries, the country code is prepended to the postal code and town.
     * </p>
     * <p>
     * Defaults to "CH".
     * </p>
     *
     * @return the country code (ISO 3166, two uppercase letters)
     */
    public String getLocalCountryCode() {
        return localCountryCode;
    }

    /**
     * Sets the local country code.
     * <p>
     * For postal addresses of this country, the country code is omitted. For all other
     * countries, the country code is prepended to the postal code and town.
     * </p>
     * <p>
     * Defaults to "CH".
     * </p>
     *
     * @param localCountryCode the country code (ISO 3166, two uppercase letters)
     */
    public void setLocalCountryCode(String localCountryCode) {
        this.localCountryCode = localCountryCode;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        var that = (BillFormat) o;
        return outputSize == that.outputSize &&
                language == that.language &&
                separatorType == that.separatorType &&
                Objects.equals(fontFamily, that.fontFamily) &&
                graphicsFormat == that.graphicsFormat &&
                resolution == that.resolution &&
                marginLeft == that.marginLeft &&
                marginRight == that.marginRight &&
                Objects.equals(localCountryCode, that.localCountryCode);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(outputSize, language, separatorType, fontFamily, graphicsFormat, resolution, marginLeft,
                marginLeft, localCountryCode);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "BillFormat{" +
                "outputSize=" + outputSize +
                ", language=" + language +
                ", separatorType=" + separatorType +
                ", fontFamily='" + fontFamily + '\'' +
                ", graphicsFormat=" + graphicsFormat +
                ", resolution=" + resolution +
                ", marginLeft=" + marginLeft +
                ", marginRight=" + marginRight +
                ", localCountryCode='" + localCountryCode + '\'' +
                '}';
    }
}
