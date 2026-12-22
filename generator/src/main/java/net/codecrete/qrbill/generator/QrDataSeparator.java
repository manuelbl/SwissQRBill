//
// Swiss QR Bill Generator
// Copyright (c) 2024 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

/**
 * Line separators allowed between the data fields of the text encoded in the QR code
 * (according to the Swiss Implementation Guidelines for the QR-bill, § 4.1.4 Separator element).
 */
public enum QrDataSeparator {
    /**
     * Separate lines with the line feed (␊) character, i.e. Unicode U+000A.
     */
    LF,
    /**
     * Separate lines with the carriage return (␍) and line feed (␊) characters, i.e. Unicode U+000D and U+000A.
     */
    CR_LF
}
