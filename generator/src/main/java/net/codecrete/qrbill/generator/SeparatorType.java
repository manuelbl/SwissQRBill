//
// Swiss QR Bill Generator
// Copyright (c) 2017 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

/**
 * Type of separator lines drawn above and between the payment part and the receipt.
 */
public enum SeparatorType {
    /**
     * No separators are drawn (e.g., because the paper is perforated).
     */
    NONE,
    /**
     * Solid lines are drawn.
     */
    SOLID_LINE,
    /**
     * Solid lines with a scissors symbol are drawn.
     */
    SOLID_LINE_WITH_SCISSORS,
    /**
     * Dashed lines are drawn.
     */
    DASHED_LINE,
    /**
     * Dashed lines with a scissors symbol are drawn.
     */
    DASHED_LINE_WITH_SCISSORS,
    /**
     * Dotted lines are drawn.
     */
    DOTTED_LINE,
    /**
     * Dotted lines with a scissors symbol are drawn.
     */
    DOTTED_LINE_WITH_SCISSORS,
}
