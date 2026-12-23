//
// Swiss QR Bill Generator
// Copyright (c) 2017 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.qrbill.generator;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Address of the creditor or debtor.
 * <p>
 * You should set the street, house number, postal code and town, resulting in a <i>structured address</i>.
 * If you set address lines 1 and 2 instead, the result is a <i>combined address</i>
 * (called <i>combined address elements</i> in the Swiss Implementation Guidelines).
 * </p>
 * <p>
 * The address type is set automatically once any of these fields is set. Before any of the fields is set, the address
 * type is <i>undetermined</i>. If fields of both types are set, the address type becomes <i>conflicting</i>.
 * The name and country code must always be set unless all fields are empty.
 * </p>
 * <p>
 * Since November 21, 2025, combined addresses are no longer allowed. A bank will either reject such
 * a QR bill, or it will ask the payer to fill in the address manually. Validating a bill
 * with a combined address results in a warning. Version 5 of this library will remove support
 * for combined addresses.
 * </p>
 */
public class Address implements Serializable {

    /**
     * Address type.
     * <p>
     * Since November 21, 2025, combined addresses are no longer accepted by banks.
     * </p>
     */
    public enum Type {
        /**
         * Undetermined.
         * <p>
         * This is a temporary state and not suitable for a valid payment.
         * </p>
         */
        UNDETERMINED,
        /**
         * Structured address.
         */
        STRUCTURED,
        /**
         * Combined address.
         * <p>
         * No longer accepted by banks.
         * </p>
         */
        COMBINED_ELEMENTS,
        /**
         * Conflicting.
         * <p>
         * This is an invalid state and prevents the generation of a QR bill.
         * </p>
         */
        CONFLICTING
    }

    @Serial
    private static final long serialVersionUID = -8833174154173397772L;

    /** Address type */
    private Type type = Type.UNDETERMINED;
    /** Name of person or company */
    private String name;
    /** Address line 1 */
    private String addressLine1;
    /** Address line 2 */
    private String addressLine2;
    /** Street */
    private String street;
    /** House or building number */
    private String houseNo;
    /** Postal code */
    private String postalCode;
    /** Town */
    private String town;
    /** ISO country code */
    private String countryCode;

    /**
     * Creates an empty address.
     */
    public Address() {
        // default constructor, for JavaDoc documentation
    }

    /**
     * Gets the address type.
     * <p>
     * The address type is set automatically when either the street, house number, postal code or town,
     * or address lines 1 and 2 are set. Before any of the fields is set, the address type is <i>undetermined</i>.
     * If fields of both types are set, the address type becomes <i>conflicting</i>.
     * </p>
     * <p>
     * The address type can be reset by calling {@link #clear}.
     * </p>
     *
     * @return the address type
     */
    public Type getType() {
        return type;
    }

    /**
     * Calls the setter if the value is neither {@code null} nor empty.
     * <p>
     * As the setters update the address type, {@code null} and empty values are skipped
     * to leave the address type unchanged.
     * </p>
     *
     * @param setter setter of an address field, e.g. {@code address::setTown}
     * @param value  value to set
     */
    static void setIfPresent(Consumer<String> setter, String value) {
        if (value != null && !value.isEmpty())
            setter.accept(value);
    }

    private void changeType(Type desiredType) {
        if (type == desiredType)
            return;
        if (type == Type.UNDETERMINED)
            type = desiredType;
        else
            type = Type.CONFLICTING;
    }

    /**
     * Gets the name, either the first and last name of a natural person or the
     * company name of a legal person.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name, either the first and last name of a natural person or the
     * company name of a legal person.
     * <p>
     * The name is mandatory unless the entire address contains {@code null} or
     * empty values.
     * </p>
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets address line 1.
     * <p>
     * Address line 1 contains the street name and house number, or the P.O. box.
     * </p>
     * <p>
     * This field is only used for combined addresses and is optional.
     * Since November 21, 2025, combined addresses are no longer accepted by banks.
     * </p>
     *
     * @return address line 1
     * @deprecated Use a structured address instead. Will be removed in release 5.
     */
    @Deprecated(forRemoval = true)
    @SuppressWarnings({"DeprecatedIsStillUsed", "java:S1133"})
    public String getAddressLine1() {
        return addressLine1;
    }

    /**
     * Sets address line 1.
     * <p>
     * Address line 1 contains the street name and house number, or the P.O. box.
     * </p>
     * <p>
     * Setting this field sets the address type to {@link Type#COMBINED_ELEMENTS} unless it is already
     * {@link Type#STRUCTURED}, in which case it becomes {@link Type#CONFLICTING}.
     * </p>
     * <p>
     * This field is only used for combined addresses and is optional.
     * Since November 21, 2025, combined addresses are no longer accepted by banks.
     * </p>
     *
     * @param addressLine1 address line 1
     * @deprecated Use a structured address instead. Will be removed in release 5.
     */
    @Deprecated(forRemoval = true)
    @SuppressWarnings({"DeprecatedIsStillUsed", "java:S1133"})
    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
        changeType(Type.COMBINED_ELEMENTS);
    }

    /**
     * Gets address line 2.
     * <p>
     * Address line 2 contains the postal code and town.
     * </p>
     * <p>
     * This field is only used for combined addresses. For this type, it is mandatory.
     * Since November 21, 2025, combined addresses are no longer accepted by banks.
     * </p>
     *
     * @return address line 2
     * @deprecated Use a structured address instead. Will be removed in release 5.
     */
    @Deprecated(forRemoval = true)
    @SuppressWarnings({"DeprecatedIsStillUsed", "java:S1133"})
    public String getAddressLine2() {
        return addressLine2;
    }

    /**
     * Sets address line 2.
     * <p>
     * Address line 2 contains the postal code and town.
     * </p>
     * <p>
     * Setting this field sets the address type to {@link Type#COMBINED_ELEMENTS} unless it is already
     * {@link Type#STRUCTURED}, in which case it becomes {@link Type#CONFLICTING}.
     * </p>
     * <p>
     * This field is only used for combined addresses. For this type, it is mandatory.
     * Since November 21, 2025, combined addresses are no longer accepted by banks.
     * </p>
     *
     * @param addressLine2 address line 2
     * @deprecated Use a structured address instead. Will be removed in release 5.
     */
    @Deprecated(forRemoval = true)
    @SuppressWarnings({"DeprecatedIsStillUsed", "java:S1133"})
    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
        changeType(Type.COMBINED_ELEMENTS);
    }

    /**
     * Gets the street.
     * <p>
     * This field is only used for structured addresses and is optional.
     * </p>
     *
     * @return the street
     */
    public String getStreet() {
        return street;
    }

    /**
     * Sets the street.
     * <p>
     * This field must not contain the house or building number.
     * </p>
     * <p>
     * Setting this field sets the address type to {@link Type#STRUCTURED} unless it is already
     * {@link Type#COMBINED_ELEMENTS}, in which case it becomes {@link Type#CONFLICTING}.
     * </p>
     * <p>
     * This field is only used for structured addresses and is optional.
     * </p>
     *
     * @param street the street
     */
    public void setStreet(String street) {
        this.street = street;
        changeType(Type.STRUCTURED);
    }

    /**
     * Gets the house or building number.
     * <p>
     * This field is only used for structured addresses and is optional.
     * </p>
     *
     * @return the house number
     */
    public String getHouseNo() {
        return houseNo;
    }

    /**
     * Sets the house or building number.
     * <p>
     * Setting this field sets the address type to {@link Type#STRUCTURED} unless it is already
     * {@link Type#COMBINED_ELEMENTS}, in which case it becomes {@link Type#CONFLICTING}.
     * </p>
     * <p>
     * This field is only used for structured addresses and is optional.
     * </p>
     *
     * @param houseNo the house number
     */
    public void setHouseNo(String houseNo) {
        this.houseNo = houseNo;
        changeType(Type.STRUCTURED);
    }

    /**
     * Gets the postal code.
     * <p>
     * This field is only used for structured addresses. For this type, it is mandatory.
     * </p>
     *
     * @return the postal code
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Sets the postal code.
     * <p>
     * Setting this field sets the address type to {@link Type#STRUCTURED} unless it is already
     * {@link Type#COMBINED_ELEMENTS}, in which case it becomes {@link Type#CONFLICTING}.
     * </p>
     * <p>
     * This field is only used for structured addresses. For this type, it is mandatory.
     * </p>
     *
     * @param postalCode the postal code
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
        changeType(Type.STRUCTURED);
    }

    /**
     * Gets the town.
     * <p>
     * This field is only used for structured addresses. For this type, it is mandatory.
     * </p>
     *
     * @return the town
     */
    public String getTown() {
        return town;
    }

    /**
     * Sets the town.
     * <p>
     * Setting this field sets the address type to {@link Type#STRUCTURED} unless it is already
     * {@link Type#COMBINED_ELEMENTS}, in which case it becomes {@link Type#CONFLICTING}.
     * </p>
     * <p>
     * This field is only used for structured addresses. For this type, it is mandatory.
     * </p>
     *
     * @param town the town
     */
    public void setTown(String town) {
        this.town = town;
        changeType(Type.STRUCTURED);
    }

    /**
     * Gets the two-letter ISO country code.
     *
     * @return the ISO country code
     */
    public String getCountryCode() {
        return countryCode;
    }

    /**
     * Sets the two-letter ISO country code.
     * <p>
     * The country code is mandatory unless the entire address contains {@code null}
     * or empty values.
     * </p>
     *
     * @param countryCode the ISO country code
     */
    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    /**
     * Clears all fields and sets the address type to {@link Type#UNDETERMINED}.
     */
    public void clear() {
        type = Type.UNDETERMINED;
        name = null;
        addressLine1 = null;
        addressLine2 = null;
        street = null;
        houseNo = null;
        postalCode = null;
        town = null;
        countryCode = null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        var address = (Address) o;
        return Objects.equals(name, address.name) &&
                type == address.type &&
                Objects.equals(street, address.street) &&
                Objects.equals(houseNo, address.houseNo) &&
                Objects.equals(addressLine1, address.addressLine1) &&
                Objects.equals(addressLine2, address.addressLine2) &&
                Objects.equals(postalCode, address.postalCode) &&
                Objects.equals(town, address.town) &&
                Objects.equals(countryCode, address.countryCode);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, type, street, houseNo, addressLine1, addressLine2, postalCode, town, countryCode);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "Address{" +
                "type=" + type +
                ", name='" + name + '\'' +
                ", addressLine1='" + addressLine1 + '\'' +
                ", addressLine2='" + addressLine2 + '\'' +
                ", street='" + street + '\'' +
                ", houseNo='" + houseNo + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", town='" + town + '\'' +
                ", countryCode='" + countryCode + '\'' +
                '}';
    }
}
