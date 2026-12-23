//
// Swiss QR Bill Generator
// Copyright (c) 2018 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//

package net.codecrete.qrbill.generator;

import net.codecrete.qrbill.testhelper.SampleData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test for the debtor data validation
 */
@DisplayName("Debtor validation")
class DebtorValidationTest extends BillDataValidationBase {

    @Test
    void validDebtor() {
        bill = SampleData.getExample1();

        Address address = createValidPerson();
        bill.setDebtor(address);
        validate();
        assertNoMessages();
        assertNotNull(validatedBill.getDebtor());
        assertEquals("Zuppinger AG", validatedBill.getDebtor().getName());
        assertEquals("Industriestrasse", validatedBill.getDebtor().getStreet());
        assertEquals("34a", validatedBill.getDebtor().getHouseNo());
        assertEquals("9548", validatedBill.getDebtor().getPostalCode());
        assertEquals("Matzingen", validatedBill.getDebtor().getTown());
        assertEquals("CH", validatedBill.getDebtor().getCountryCode());
    }

    @Test
    void emptyDebtor() {
        bill = SampleData.getExample1();
        var emptyAddress = new Address();
        bill.setDebtor(emptyAddress);
        validate();
        assertNoMessages();
        assertNull(validatedBill.getDebtor());
    }

    @Test
    void emptyDebtorWithSpaces() {
        bill = SampleData.getExample1();
        var emptyAddress = new Address();
        emptyAddress.setName("  ");
        bill.setDebtor(emptyAddress);
        validate();
        assertNoMessages();
        assertNull(validatedBill.getDebtor());
    }

    @Test
    void missingName() {
        bill = SampleData.getExample1();
        Address address = createValidPerson();
        address.setName("  ");
        bill.setDebtor(address);
        validate();
        assertSingleErrorMessage(ValidationConstants.FIELD_DEBTOR_NAME, ValidationConstants.KEY_FIELD_VALUE_MISSING);
    }

    @Test
    void missingTown() {
        bill = SampleData.getExample1();
        Address address = createValidPerson();
        address.setTown(null);
        bill.setDebtor(address);
        validate();
        assertSingleErrorMessage(ValidationConstants.FIELD_DEBTOR_TOWN, ValidationConstants.KEY_FIELD_VALUE_MISSING);
    }

    @Test
    void openDebtor() {
        bill = SampleData.getExample1();

        bill.setDebtor(null);
        validate();
        assertNoMessages();
        assertNull(validatedBill.getDebtor());
    }

    @Test
    void debtorWithInvalidCountryCode() {
        bill = SampleData.getExample1();
        Address address = createValidPerson();
        address.setCountryCode("00");
        bill.setDebtor(address);
        validate();
        assertSingleErrorMessage(ValidationConstants.FIELD_DEBTOR_COUNTRY_CODE, ValidationConstants.KEY_COUNTRY_CODE_INVALID);
    }

    @Test
    void debtorWithCombinedAddress() {
        bill = SampleData.getExample1();
        bill.setDebtor(createCombinedAddress());
        validate();
        assertSingleWarningMessage("debtor.addressLine2", ValidationConstants.KEY_ADDRESS_TYPE_COMBINED);
        assertEquals(createCombinedAddress(), validatedBill.getDebtor());
    }

    @Test
    void creditorWithInvalidCountryCode2() {
        bill = SampleData.getExample1();
        Address address = createValidPerson();
        address.setCountryCode("aà");
        bill.setCreditor(address);
        validate();
        assertSingleErrorMessage(ValidationConstants.FIELD_CREDITOR_COUNTRY_CODE, ValidationConstants.KEY_COUNTRY_CODE_INVALID);
    }
}
