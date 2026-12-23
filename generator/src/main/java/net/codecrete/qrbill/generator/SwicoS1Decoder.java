//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

package net.codecrete.qrbill.generator;

import net.codecrete.qrbill.generator.SwicoBillInformation.PaymentCondition;
import net.codecrete.qrbill.generator.SwicoBillInformation.RateDetail;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;

/**
 * Decodes structured bill information according to the Swico S1 syntax.
 * <p>
 * The encoded bill information can be found in a Swiss QR bill in the field {@code StrdBkgInf}.
 * </p>
 * <p>
 * Also see <a href="http://swiss-qr-invoice.org/downloads/qr-bill-s1-syntax-de.pdf">Syntaxdefinition S1</a>.
 * </p>
 */
public class SwicoS1Decoder {

    private static final int INVOICE_NUMBER_TAG = 10;

    private static final int INVOICE_DATE_TAG = 11;

    private static final int CUSTOMER_REFERENCE_TAG = 20;

    private static final int VAT_NUMBER_TAG = 30;

    private static final int VAT_DATE_TAG = 31;

    private static final int VAT_RATE_DETAILS_TAG = 32;

    private static final int VAT_IMPORT_TAXES_TAG = 33;

    private static final int PAYMENT_CONDITIONS_TAG = 40;


    private NumberFormat numberFormat;


    private SwicoS1Decoder() {
    }

    /**
     * Decodes the specified text.
     * <p>
     * As much data as possible is decoded. Invalid data is silently ignored.
     * </p>
     *
     * @param billInfoText the encoded structured bill information text
     * @return the decoded bill information (or {@code null} if no valid Swico bill information is found)
     */
    static SwicoBillInformation decode(String billInfoText) {
        return new SwicoS1Decoder().decodeIt(billInfoText);
    }

    private SwicoBillInformation decodeIt(String billInfoText) {
        if (billInfoText == null || !billInfoText.startsWith("//S1/"))
            return null;

        // Split text at slashes
        List<String> parts = split(billInfoText.substring(5));

        // Process the pairs (tag, value) and assign them to bill information
        var billInformation = new SwicoBillInformation();
        var len = parts.size();
        for (int i = 0; i < len - 1; i += 2) {
            int tag;
            try {
                tag = Integer.parseInt(parts.get(i));
            } catch (NumberFormatException e) {
                continue; // ignore invalid tags
            }
            decodeElement(billInformation, tag, parts.get(i + 1));
        }

        return billInformation;
    }

    private void decodeElement(SwicoBillInformation billInformation, int tag, String value) {
        if (value.isEmpty())
            return;

        switch (tag) {
            case INVOICE_NUMBER_TAG -> billInformation.setInvoiceNumber(value);
            case INVOICE_DATE_TAG -> billInformation.setInvoiceDate(getDateValue(value));
            case CUSTOMER_REFERENCE_TAG -> billInformation.setCustomerReference(value);
            case VAT_NUMBER_TAG -> billInformation.setVatNumber(value);
            case VAT_DATE_TAG -> setVatDates(billInformation, value);
            case VAT_RATE_DETAILS_TAG -> setVatRateDetails(billInformation, value);
            case VAT_IMPORT_TAXES_TAG -> billInformation.setVatImportTaxes(parseDetailList(value));
            case PAYMENT_CONDITIONS_TAG -> setPaymentConditions(billInformation, value);
            default -> {
                // ignore unknown tags
            }
        }
    }

    private static void setVatDates(SwicoBillInformation billInformation, String value) {
        if (value.length() == 6) {
            // Single VAT date
            var date = getDateValue(value);
            if (date != null) {
                billInformation.setVatDate(date);
                billInformation.setVatStartDate(null);
                billInformation.setVatEndDate(null);
            }
        } else if (value.length() == 12) {
            // VAT date range
            var startDate = getDateValue(value.substring(0, 6));
            var endDate = getDateValue(value.substring(6, 12));
            if (startDate != null && endDate != null) {
                billInformation.setVatStartDate(startDate);
                billInformation.setVatEndDate(endDate);
                billInformation.setVatDate(null);
            }
        }
    }

    private void setVatRateDetails(SwicoBillInformation billInformation, String value) {
        // Test for single VAT rate vs list of tuples
        if (!value.contains(":") && !value.contains(";")) {
            billInformation.setVatRate(getDecimalValue(value));
            billInformation.setVatRateDetails(null);
        } else {
            billInformation.setVatRateDetails(parseDetailList(value));
            billInformation.setVatRate(null);
        }
    }

    private void setPaymentConditions(SwicoBillInformation billInformation, String value) {
        // tuples of (discount, days)
        var paymentConditions = parseTupleList(value, (discountText, daysText) -> {
            var discount = getDecimalValue(discountText);
            var days = getIntValue(daysText);
            return discount != null && days != null ? new PaymentCondition(discount, days) : null;
        });

        if (paymentConditions != null)
            billInformation.setPaymentConditions(paymentConditions);
    }

    private List<RateDetail> parseDetailList(String text) {
        // tuples of (rate, amount)
        return parseTupleList(text, (rateText, amountText) -> {
            var rate = getDecimalValue(rateText);
            var amount = getDecimalValue(amountText);
            return rate != null && amount != null ? new RateDetail(rate, amount) : null;
        });
    }

    /**
     * Parses a list of tuples of the form "a:b;c:d".
     * <p>
     * Invalid tuples (wrong number of elements or rejected by the parser) are skipped.
     * </p>
     *
     * @param text        the text to parse
     * @param tupleParser function creating an element from the two tuple values, or returning {@code null} if invalid
     * @param <T>         element type
     * @return list of elements, or {@code null} if it would be empty
     */
    private static <T> List<T> parseTupleList(String text, BiFunction<String, String, T> tupleParser) {
        var list = new ArrayList<T>();
        for (String tuple : text.split(";")) {
            var values = tuple.split(":");
            if (values.length != 2)
                continue;

            T element = tupleParser.apply(values[0], values[1]);
            if (element != null)
                list.add(element);
        }
        return list.isEmpty() ? null : list;
    }

    private static final DateTimeFormatter SWICO_DATE_FORMAT_SPECIFICATION
            = DateTimeFormatter.ofPattern("yyMMdd", Locale.UK);
    private static final DateTimeFormatter SWICO_DATE_FORMAT_WILDERNESS_1
            = DateTimeFormatter.ofPattern("yyMMddHHmmss", Locale.UK);
    private static final DateTimeFormatter SWICO_DATE_FORMAT_WILDERNESS_2
            = DateTimeFormatter.ofPattern("yyMMddHHmm", Locale.UK);

    private static LocalDate getDateValue(String dateText) {
        var formatter = switch (dateText.length()) {
            // consistent with specification
            case 6 -> SWICO_DATE_FORMAT_SPECIFICATION;
            // not consistent with specifications but seen in production (year, month, day, hour, minute, second)
            case 12 -> SWICO_DATE_FORMAT_WILDERNESS_1;
            // not consistent with specifications but seen in production (year, month, day, hour, minute)
            case 10 -> SWICO_DATE_FORMAT_WILDERNESS_2;
            default -> null;
        };
        if (formatter == null)
            return null;

        try {
            return LocalDate.parse(dateText, formatter);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static Integer getIntValue(String intText) {
        try {
            return Integer.parseInt(intText);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal getDecimalValue(String decimalText) {
        if (numberFormat == null) {
            var format = new DecimalFormat("0.###", new DecimalFormatSymbols(Locale.UK));
            format.setParseBigDecimal(true);
            numberFormat = format;
        }

        var position = new ParsePosition(0);
        var decimal = (BigDecimal) numberFormat.parse(decimalText, position);
        return (position.getIndex() == decimalText.length()) ? decimal : null;
    }

    /**
     * Splits the text at slash characters.
     * <p>
     * Additionally, the escaping with backslashes is undone: {@code \\} becomes a backslash
     * and {@code \/} a slash that does not split the text. Other backslashes are taken literally.
     * </p>
     *
     * @param text the text to split
     * @return list of substrings
     */
    private static List<String> split(String text) {
        var parts = new ArrayList<String>();
        var part = new StringBuilder();
        var len = text.length();
        var i = 0;
        while (i < len) {
            var ch = text.charAt(i);
            i++;
            if (ch == '\\' && i < len && (text.charAt(i) == '\\' || text.charAt(i) == '/')) {
                part.append(text.charAt(i));
                i++;
            } else if (ch == '/') {
                parts.add(part.toString());
                part.setLength(0);
            } else {
                part.append(ch);
            }
        }
        parts.add(part.toString());
        return parts;
    }
}
