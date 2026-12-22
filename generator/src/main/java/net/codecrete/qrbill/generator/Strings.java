//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

package net.codecrete.qrbill.generator;

import java.util.regex.Pattern;

/**
 * Helper functions for processing strings.
 */
class Strings {

    /** Whitespace: ASCII whitespace and Unicode space separators (incl. no-break space) */
    private static final Pattern WHITESPACE = Pattern.compile("[\\s\\p{Z}]+");

    private Strings() {
        // Do not create instances
    }

    /**
     * Returns the string with leading and trailing whitespace removed.
     * <p>
     * For empty strings and {@code null}, {@code null} is returned.
     * </p>
     *
     * @param value the string to trim, or {@code null}
     * @return the trimmed string
     */
    public static String trimmed(String value) {
        if (value == null)
            return null;
        value = value.trim();
        if (value.isEmpty())
            return null;
        return value;
    }

    /**
     * Returns the string without whitespace.
     * <p>
     * Whitespace includes ASCII whitespace (such as spaces, tabs and line breaks) and
     * Unicode space separators (such as the no-break space). If the string contains
     * no whitespace, the same instance is returned.
     * </p>
     *
     * @param value the string to process (non-null)
     * @return the resulting string with all whitespace removed
     */
    public static String whiteSpaceRemoved(String value) {
        return WHITESPACE.matcher(value).replaceAll("");
    }

    /**
     * Tests if a string is {@code null} or empty.
     * <p>
     * A string consisting of whitespace only (see {@link String#isBlank()}) is considered empty.
     * </p>
     *
     * @param value the string to test
     * @return {@code true} if the string is {@code null} or empty, {@code false} otherwise
     */
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Returns a string without leading and trailing spaces and with all
     * consecutive space characters replaced by a single space.
     * <p>
     * Whitespace other than space characters is not cleaned.
     * </p>
     *
     * @param value the string to clean (non-null)
     * @return the cleaned string
     */
    public static String spacesCleaned(String value) {
        value = value.trim();

        int len = value.length();
        var inWhitespace = false;
        StringBuilder sb = null;

        for (int i = 0; i < len; i += 1) {
            char ch = value.charAt(i);
            if (ch == ' ' && inWhitespace && sb == null) {
                sb = new StringBuilder(value.length());
                sb.append(value, 0, i);
            } else if (ch != ' ' || !inWhitespace) {
                inWhitespace = ch == ' ';
                if (sb != null)
                    sb.append(ch);
            }
        }

        return sb != null ? sb.toString() : value;
    }
}
