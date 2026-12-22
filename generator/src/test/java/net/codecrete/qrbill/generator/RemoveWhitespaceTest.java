//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

package net.codecrete.qrbill.generator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Strings#whiteSpaceRemoved(String)}
 */
@DisplayName("White space removal")
class RemoveWhitespaceTest {

    @Test
    void emptyString() {
        assertEquals("", Strings.whiteSpaceRemoved(""));
    }

    @Test
    void oneSpace() {
        assertEquals("", Strings.whiteSpaceRemoved(" "));
    }

    @Test
    void severalSpaces() {
        assertEquals("", Strings.whiteSpaceRemoved("   "));
    }

    @Test
    void noWhitespace() {
        assertEquals("abcd", Strings.whiteSpaceRemoved("abcd"));
    }

    @Test
    void leadingSpace() {
        assertEquals("fggh", Strings.whiteSpaceRemoved(" fggh"));
    }

    @Test
    void multipleLeadingSpaces() {
        assertEquals("jklm", Strings.whiteSpaceRemoved("   jklm"));
    }

    @Test
    void trailingSpace() {
        assertEquals("nppo", Strings.whiteSpaceRemoved("nppo "));
    }

    @Test
    void multipleTrailingSpaces() {
        assertEquals("qrs", Strings.whiteSpaceRemoved("qrs    "));
    }

    @Test
    void leadingAndTrailingSpaces() {
        assertEquals("guj", Strings.whiteSpaceRemoved(" guj    "));
    }

    @Test
    void singleSpace() {
        assertEquals("abde", Strings.whiteSpaceRemoved("ab de"));
    }

    @Test
    void multipleSpaces() {
        assertEquals("cdef", Strings.whiteSpaceRemoved("cd    ef"));
    }

    @Test
    void multipleGroupsOfSpaces() {
        assertEquals("ghijkl", Strings.whiteSpaceRemoved("gh ij  kl"));
    }

    @Test
    void leadingAndMultipleGroupsOfSpaces() {
        assertEquals("opqrst", Strings.whiteSpaceRemoved("  op   qr s t"));
    }

    @Test
    void leadingAndTrailingAndMultipleGroupsOfSpaces() {
        assertEquals("uvxyz", Strings.whiteSpaceRemoved(" uv x  y z  "));
    }

    @Test
    void tabsAndLineBreaks() {
        assertEquals("abcdef", Strings.whiteSpaceRemoved("\tab\ncd\r\nef\t"));
    }

    @Test
    void formFeedAndVerticalTab() {
        assertEquals("abc", Strings.whiteSpaceRemoved("a\fb\u000bc"));
    }

    @Test
    void unicodeSpacesOnly() {
        assertEquals("", Strings.whiteSpaceRemoved("\u00a0\u2009\u202f\u3000"));
    }

    @Test
    void nonWhitespaceUnicodeKept() {
        // accented letters and zero-width space (format character, not a space separator)
        var value = "äöü\u200bé";
        assertSame(value, Strings.whiteSpaceRemoved(value));
    }

    @Test
    void unicodeSpaces() {
        // no-break space, narrow no-break space, thin space, ideographic space
        assertEquals("CH4431999123000889012", Strings.whiteSpaceRemoved("CH44\u00a03199\u202f9123\u20090008\u300089012"));
    }

    @Test
    void copyAvoidance() {
        var value = "qwerty";
        assertSame(value, Strings.whiteSpaceRemoved(value));
    }

    @Test
    void nullString() {
        assertThrows(NullPointerException.class, () -> Strings.whiteSpaceRemoved(null));
    }
}