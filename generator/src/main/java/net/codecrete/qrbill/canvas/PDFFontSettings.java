package net.codecrete.qrbill.canvas;

import java.nio.file.Path;

/**
 * Font settings for a PDF canvas.
 * <p>
 * To render a QR bill to a PDF document, a regular and a bold font face are needed. According to the Swiss
 * QR bill specification, only the sans-serif fonts Helvetica, Arial, Liberation Sans and Frutiger are allowed.
 * </p>
 * <p>
 * There are three options for fonts:
 * </p>
 * <ul>
 *     <li>
 *     Use the standard Helvetica font. It does not need to be embedded in the PDF document
 *     as it is supported by all PDF viewers. However, it only covers the WinAnsi character set.
 *     This is sufficient for the <i>Latin-1 Subset</i> character set but not for the
 *     <i>Extended Latin</i> character set.
 *     </li>
 *     <li>
 *     Use the Liberation Sans font that comes with this library. It covers a wide range of characters and
 *     is sufficient for the <i>Extended Latin</i> character set. The subset of used characters will be
 *     embedded in the PDF document. The font has been published under the SIL Open Font License, Version 1.1,
 *     and is free to use.
 *     </li>
 *     <li>
 *     Provide paths to a regular and a bold font face in TrueType format. The subset of used characters will be
 *     embedded in the PDF document.
 *     </li>
 * </ul>
 */
public class PDFFontSettings {
    private final FontEmbedding fontEmbedding;
    private final String fontFamily;
    private final Path regularFontPath;
    private final Path boldFontPath;

    private PDFFontSettings(FontEmbedding fontEmbedding, String fontFamily, Path regularFontPath, Path boldFontPath) {
        this.fontEmbedding = fontEmbedding;
        this.fontFamily = fontFamily;
        this.regularFontPath = regularFontPath;
        this.boldFontPath = boldFontPath;
    }

    /**
     * Creates a font settings instance for the standard Helvetica font.
     * <p>
     * PDFBox looks up an installed font as a substitute for each non-embedded standard font.
     * For this, it scans all font files installed on the system the first time a standard font is used
     * in a JVM process. The first scan on a machine builds an on-disk font cache ({@code ~/.pdfbox.cache})
     * and can be slow on systems with many fonts. Later runs read the cache but still scan the font
     * directories. The substitute font is not needed for generating QR bills. To avoid the scan,
     * register a custom font mapper with {@code org.apache.pdfbox.pdmodel.font.FontMappers.set(FontMapper)}
     * before creating the first PDF. Note that the font mapper applies to all PDFBox usage in the JVM process.
     * </p>
     *
     * @return the font settings instance
     */
    public static PDFFontSettings standardHelvetica() {
        return new PDFFontSettings(FontEmbedding.STANDARD_HELVETICA, "Helvetica", null, null);
    }

    /**
     * Creates a font settings instance for the Liberation Sans font.
     *
     * @return the font settings instance
     */
    public static PDFFontSettings embeddedLiberationSans() {
        return new PDFFontSettings(FontEmbedding.EMBEDDED_LIBERATION_SANS, "Liberation Sans", null, null);
    }

    /**
     * Creates a font settings instance for a custom font.
     * <p>
     * The font family name determines which font metrics are used for calculating line breaks.
     * </p>
     *
     * @param fontFamily      the font family name
     * @param regularFontPath the path to the regular font face in TrueType format
     * @param boldFontPath    the path to the bold font face in TrueType format
     * @return the font settings instance
     */
    public static PDFFontSettings embeddedCustomFont(String fontFamily, Path regularFontPath, Path boldFontPath) {
        return new PDFFontSettings(FontEmbedding.EMBEDDED_CUSTOM, fontFamily, regularFontPath, boldFontPath);
    }

    /**
     * Gets the font embedding option.
     *
     * @return the font embedding option
     */
    public FontEmbedding getFontEmbedding() {
        return fontEmbedding;
    }

    /**
     * Gets the font family name used for calculating line breaks.
     *
     * @return the font family name
     */
    public String getFontFamily() {
        return fontFamily;
    }

    /**
     * Gets the path to the regular font face in TrueType format.
     *
     * @return the font path
     */
    public Path getRegularFontPath() {
        return regularFontPath;
    }

    /**
     * Gets the path to the bold font face in TrueType format.
     *
     * @return the font path
     */
    public Path getBoldFontPath() {
        return boldFontPath;
    }

    /**
     * Font embedding options.
     */
    public enum FontEmbedding {
        /**
         * Standard Helvetica font, without embedding.
         */
        STANDARD_HELVETICA,
        /**
         * Liberation Sans font included in this library, with embedding.
         */
        EMBEDDED_LIBERATION_SANS,
        /**
         * Custom font provided by the caller, with embedding.
         */
        EMBEDDED_CUSTOM
    }
}
