# Swiss QR Bill for Java

[![javadoc](https://javadoc.io/badge2/net.codecrete.qrbill/qrbill-generator/javadoc.svg)](https://javadoc.io/doc/net.codecrete.qrbill/qrbill-generator)

Open-source Java library to generate and decode Swiss QR bills (developed jointly with the [.NET version](https://github.com/manuelbl/SwissQRBill.NET)).

Try it yourself and [create a QR bill](https://www.codecrete.net/qrbill). The code for this demo (React UI and RESTful service) is also available on [GitHub](https://github.com/manuelbl/SwissQRBillDemo).

This library implements:

- *Swiss Implementation Guidelines QR-bill*, version 2.3 (21 November 2025) and version 2.4 (14 November 2026)
- *Swico Syntax Definition (S1)* (23 November 2018)

> [!IMPORTANT]
> With the decommissioning of euroSIC by the end of 2027, a QR-IBAN (and thus a QR reference) can no
> longer be combined with the currency EUR. EUR payments must use a regular IBAN with either a
> creditor reference (ISO 11649 / SCOR) or no reference at all.
> This library cannot validate this restriction, as the bill data does not include the payment date.

## Introduction

The Swiss QR bill is the QR code–based payment format introduced on 30 June 2020. In most cases, the payment slip is sent electronically or presented online. It can still be printed at the bottom of an invoice or added to the invoice as a separate sheet. The payer scans the QR code with their mobile banking app to initiate the payment and then only needs to confirm it.

If the invoicing party adds structured bill information (VAT rates, payment conditions etc.) to the QR bill, the payer can automate the booking in accounts payable. The invoicing party can automate accounts receivable processing as well, since the payment includes all relevant data, including a reference number. The Swiss QR bill is convenient for both payer and payee.

![QR Bill](https://raw.githubusercontent.com/wiki/manuelbl/SwissQRBill/images/qr-invoice-e1.svg?sanitize=true)

*More [examples](https://github.com/manuelbl/SwissQRBill/wiki/Swiss-QR-Invoice-Examples) can be found in the [Wiki](https://github.com/manuelbl/SwissQRBill/wiki).*


## Features

The Swiss QR bill library:

- generates QR bills as PDF, SVG and PNG files
- adds QR bills to existing PDF files
- generates payment slips (210 mm × 105 mm), payment parts (148 mm × 105 mm), A4 sheets or the QR code only
- is multilingual: German, French, Italian, English, Romansh
- validates the invoice data and provides detailed validation information
- adds and retrieves structured bill information (according to Swico S1)
- parses the invoice data embedded in the QR code
- is easy to use (see example below)
- is small and fast
- is free – even for commercial use (MIT License)
- has only two dependencies (PDFBox and [QR Code Press](https://github.com/manuelbl/qr-code-press))
- is available on Maven Central
- requires Java 17 or later


## Getting started

The QR bill generator is available on Maven Central. To use it, add it to your Maven or Gradle project.

For *Maven*, add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>net.codecrete.qrbill</groupId>
    <artifactId>qrbill-generator</artifactId>
    <version>[4.0.0,3.999999]</version>
</dependency>
```

For *Gradle*, add the following dependency to your `build.gradle` file:

```groovy
implementation "net.codecrete.qrbill:qrbill-generator:4.0.0+"
```

To generate a QR bill, fill in the `Bill` data structure and then call `QRBill.generate`:

```java
package net.codecrete.qrbill.examples;

import net.codecrete.qrbill.generator.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class QRBillExample {

    public static void main(String[] args) {

        // Set up bill
        Bill bill = new Bill();
        bill.setAccount("CH4431999123000889012");
        bill.setAmountFromDouble(199.95);
        bill.setCurrency("CHF");

        // Set creditor
        Address creditor = new Address();
        creditor.setName("Robert Schneider AG");
        creditor.setStreet("Rue du Lac");
        creditor.setHouseNo("1268/2/22");
        creditor.setPostalCode("2501");
        creditor.setTown("Biel");
        creditor.setCountryCode("CH");
        bill.setCreditor(creditor);

        // More bill data
        bill.setReference("210000000003139471430009017");
        bill.setUnstructuredMessage("Abonnement für 2020");

        // Set debtor
        Address debtor = new Address();
        debtor.setName("Pia-Maria Rutschmann-Schnyder");
        debtor.setStreet("Grosse Marktgasse");
        debtor.setHouseNo("28");
        debtor.setPostalCode("9400");
        debtor.setTown("Rorschach");
        debtor.setCountryCode("CH");
        bill.setDebtor(debtor);

        // Set output format
        BillFormat format = new BillFormat();
        format.setGraphicsFormat(GraphicsFormat.SVG);
        format.setOutputSize(OutputSize.QR_BILL_ONLY);
        format.setLanguage(Language.DE);
        bill.setFormat(format);

        // Generate QR bill
        byte[] svg = QRBill.generate(bill);

        // Save QR bill
        Path path = Paths.get("qrbill.svg");
        try {
            Files.write(path, svg);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("QR bill saved at " + path.toAbsolutePath());
    }
}
```

More code examples can be found in the [examples](examples) directory.


## API documentation

[Javadoc API documentation](https://javadoc.io/doc/net.codecrete.qrbill/qrbill-generator):

- [QRBill](https://javadoc.io/doc/net.codecrete.qrbill/qrbill-generator/latest/net/codecrete/qrbill/generator/QRBill.html) class – generates Swiss QR bills
- [Bill](https://javadoc.io/doc/net.codecrete.qrbill/qrbill-generator/latest/net/codecrete/qrbill/generator/Bill.html) class – holds bill data
- [Address](https://javadoc.io/doc/net.codecrete.qrbill/qrbill-generator/latest/net/codecrete/qrbill/generator/Address.html) class – holds address data
- [BillFormat](https://javadoc.io/doc/net.codecrete.qrbill/qrbill-generator/latest/net/codecrete/qrbill/generator/BillFormat.html) class – controls QR bill formatting
- and many more


## Migrating from version 3.x to 4.x

Version 4 requires Java 17 or later. Most applications only need to update the version number of the dependency. Code changes are needed if you use any of the following:

| Version 3.x | Version 4.x |
|---|---|
| `new AlternativeScheme(name, instruction)` | `new AlternativeScheme(instruction)` |
| `AlternativeScheme.setName(name)` | Removed. The name is the first word of the instruction. |
| `new PDFCanvas(contentStream)` | `new PDFCanvas(document, contentStream, fontSettings)`, throws `IOException` |
| `LineStyle.Solid`, `LineStyle.Dashed`, `LineStyle.Dotted` | `LineStyle.SOLID`, `LineStyle.DASHED`, `LineStyle.DOTTED` |
| `QRBill.PAYMENT_PART_WDITH` | `QRBill.PAYMENT_PART_WIDTH` |

The generated output changes as well:

- SVG output no longer starts with a `DOCTYPE` line.
- `PDFCanvas` constructors without font settings use the embedded *Liberation Sans* font instead of *Helvetica*. To continue using *Helvetica*, pass `PDFFontSettings.standardHelvetica()`.
- The generated files are not byte-identical to those of version 3.x. If your tests compare them with reference files, regenerate the reference files.

Validation is stricter:

- If a combined address is used, any bill validation returns a warning for each combined address. To get rid of the warning, use a structured address instead.

If you are upgrading from a version before 3.4, also see [Swiss Payment Standards 2025](#swiss-payment-standards-2025).


## GraalVM native image

The library ships with its GraalVM native-image configuration, including the configuration needed for PDFBox. Applications need no QR bill–specific configuration.

- SVG output works without further setup.
- PDF and PNG output require AWT support in the native image (e.g. the `quarkus-awt` extension for Quarkus): PNGs are rendered with AWT classes, and PDFBox initializes AWT classes.
- Custom fonts embedded in PDF documents are read from the file system and need no configuration.


## More information

More information can be found in the [Wiki](https://github.com/manuelbl/SwissQRBill/wiki), which is shared by the .NET and the Java version.


## Swiss Payment Standards 2025

The Swiss Payment Standards 2025 and the associated QR bill specification, effective 21 November 2025,
introduced two changes relevant to QR bills:

- Payments may no longer use *combined address elements* .
  If they do, the bank may reject the payment or require the payer to enter the address manually.
  The related methods in the library are deprecated but still work. They will be removed in release 5.0.
  `QRBill.validate()` returns a warning for each address using them.

- QR bills now support an extended character set (*Extended Latin* instead of a subset of *Latin-1*).
  Since version 3.4 of the library, this is the default. To switch back to the more limited
  character set, use `bill.setCharacterSet(SPSCharacterSet.LATIN_1_SUBSET)`.

With the extended character set, PDF output can no longer use the PDF standard font *Helvetica*, as it is
limited to the smaller *WinAnsi* character set. Instead, the library automatically switches to the
*Liberation Sans* font and embeds the subset of characters actually used. SVG and PNG output can
continue to use other fonts.


## Font license

The library includes the [*Liberation Sans*](https://github.com/liberationfonts/liberation-fonts) font (regular and bold). It is provided free of charge by Google and Red Hat under the [SIL Open Font License, Version 1.1](https://github.com/liberationfonts/liberation-fonts/blob/main/LICENSE). You will likely need to include their copyright and license information in your product. See the [license](https://github.com/liberationfonts/liberation-fonts/blob/main/LICENSE) for details.


## QR codes

The QR code itself is generated with [QR Code Press](https://github.com/manuelbl/qr-code-press), a high-performance library for generating QR codes.


## Other programming languages

A [.NET version](https://github.com/manuelbl/SwissQRBill.NET) of this library is also available. If you are looking for a library for another programming language, or for a library with professional services, check out [Services & Tools](https://www.moneytoday.ch/iso20022/movers-shakers/software-hersteller/services-tools/) on [MoneyToday.ch](https://www.moneytoday.ch).
