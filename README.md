# jEPC

jEPC is a Java library for generating up to 12 lines of text as described the content of a QR code that can be used to initiate SEPA credit transfer (SCT).
It contains all the necessary information in clear text.

see also: https://en.wikipedia.org/wiki/EPC_QR_code

Generated text is to be used to generate a QR-Code. jEPC does not create a QR-Code by itself.
Use https://github.com/zxing/zxing for example.

## Get started

Example of text looks like:

                BCD
                002
                1
                SCT

                Wikimedia Foerdergesellschaft
                DE33100205000001194700
                EUR123.45
                BONU

                Spende
                Bitte innerhalb der naechsten 14 Tage ueberweisen

How to consume:

        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withSepaPurpose(SepaPurpose.BONU)
                .withIntendedUse("Spende")
                .withMessage("Bitte innerhalb der naechsten 14 Tage ueberweisen");

        String generated = epc.build();

Empty lines at the end of the text are omitted.

## Rules

jEPC follows the guideline [EPC069-12](https://www.europeanpaymentscouncil.eu/document-library/guidance-documents/quick-response-code-guidelines-enable-data-capture-initiation) version 3.1.
`build()` throws an `EpcException` if a rule is violated.

| Field | Rule |
|---|---|
| Version | `001` or `002` (default) |
| BIC | mandatory for version `001` and for an IBAN from outside the European Economic Area |
| Name of the beneficiary | mandatory, max. 70 characters |
| IBAN | mandatory, structure and checksum are verified |
| Amount | optional, 0.01 to 999999999.99, max. 2 decimal places |
| Purpose | optional |
| Structured reference | optional, max. 35 characters. A value starting with `RF` and two digits must be a valid ISO 11649 Creditor Reference (max. 25 characters) |
| Intended use | optional, max. 140 characters, not allowed together with a structured reference |
| Message | optional, max. 70 characters |

The whole text is limited to 331 bytes.

The EEA check uses the country code of the IBAN only. Provide the BIC yourself for territories outside the
EEA which use the IBAN country code of an EEA member.

## Creating the QR code

When creating the QR code from the text

- use error correction level M,
- do not exceed QR code version 13,
- encode the text with the character set selected by `withCharacterEncoding` (default: UTF-8).

| Value | Character set |
|---|---|
| 1 | UTF-8 |
| 2 | ISO 8859-1 |
| 3 | ISO 8859-2 |
| 4 | ISO 8859-4 |
| 5 | ISO 8859-5 |
| 6 | ISO 8859-7 |
| 7 | ISO 8859-10 |
| 8 | ISO 8859-15 |

The JDK does not provide ISO 8859-10. Use the charset of jEPC to get the bytes:

        byte[] bytes = generated.getBytes(Iso885910.INSTANCE);

