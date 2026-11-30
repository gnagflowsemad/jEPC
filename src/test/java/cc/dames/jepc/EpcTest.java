package cc.dames.jepc;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class EpcTest {

    @Test
    void testMinimalEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende");

        String generated = epc.build();

        String expected = """
                BCD
                002
                1
                SCT

                Wikimedia Foerdergesellschaft
                DE33100205000001194700
                EUR123.45


                Spende""";

        assertEquals(expected, generated);
        assertEquals(11, generated.split("\n").length);
    }

    @Test
    void testStringAmountEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount("123.45")
                .withIntendedUse("Spende");

        String generated = epc.build();

        String expected = """
                BCD
                002
                1
                SCT

                Wikimedia Foerdergesellschaft
                DE33100205000001194700
                EUR123.45


                Spende""";

        assertEquals(expected, generated);
        assertEquals(11, generated.split("\n").length);
    }

    @Test
    void testNegativeAmountEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("-123.45"))
                .withIntendedUse("Spende");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("transfer amount is out of valid range"));
    }

    @Test
    void testAmountExceedEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("1000000000.01"))
                .withIntendedUse("Spende");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("transfer amount is out of valid range"));
    }

    @Test
    void testCharacterEncodingEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withCharacterEncoding(2)
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende");

        String generated = epc.build();

        String expected = """
                BCD
                002
                2
                SCT

                Wikimedia Foerdergesellschaft
                DE33100205000001194700
                EUR123.45


                Spende""";

        assertEquals(expected, generated);
        assertEquals(11, generated.split("\n").length);
    }

    @Test
    void testWrongCharacterEncodingEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withCharacterEncoding(9)
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("character encoding must be between 1 and 8"));
    }

    @Test
    void testSimpleEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende")
                .withMessage("Bitte innerhalb der naechsten 14 Tage ueberweisen");

        String generated = epc.build();

        String expected = """
                BCD
                002
                1
                SCT

                Wikimedia Foerdergesellschaft
                DE33100205000001194700
                EUR123.45


                Spende
                Bitte innerhalb der naechsten 14 Tage ueberweisen""";

        assertEquals(expected, generated);
        assertEquals(12, generated.split("\n").length);
    }

    @Test
    void testSepaPurposeEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withSepaPurpose(SepaPurpose.BONU)
                .withIntendedUse("Spende")
                .withMessage("Bitte innerhalb der naechsten 14 Tage ueberweisen");

        String generated = epc.build();

        String expected = """
                BCD
                002
                1
                SCT

                Wikimedia Foerdergesellschaft
                DE33100205000001194700
                EUR123.45
                BONU

                Spende
                Bitte innerhalb der naechsten 14 Tage ueberweisen""";

        assertEquals(expected, generated);
        assertEquals(12, generated.split("\n").length);
    }

    @Test
    void testCRLFEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withLineFeed(LineFeed.CRLF)
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende")
                .withMessage("Bitte innerhalb der naechsten 14 Tage ueberweisen");

        String generated = epc.build();

        assertEquals(12, generated.split("\r\n").length);
    }

    @Test
    void testUmlautsPositiveEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Fördergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende")
                .withMessage("Bitte innerhalb der nächsten 14 Tage überweisen");

        String generated = epc.build();

        String expected = """
                BCD
                002
                1
                SCT

                Wikimedia Fördergesellschaft
                DE33100205000001194700
                EUR123.45


                Spende
                Bitte innerhalb der nächsten 14 Tage überweisen""";

        assertEquals(expected, generated);
        assertEquals(12, generated.split("\n").length);
    }

    @Test
    void testSpecialCharactersEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("C&D Musterwerk IT-Beratung GmbH")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Rechnung_2024_Nr_42");

        String generated = epc.build();

        String expected = """
                BCD
                002
                1
                SCT

                C&D Musterwerk IT-Beratung GmbH
                DE33100205000001194700
                EUR123.45


                Rechnung_2024_Nr_42""";

        assertEquals(expected, generated);
    }

    @Test
    void testLineBreakInMessageEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende")
                .withMessage("Zeile1\nZeile2");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("message must not contain line break(s)"));
    }

    @Test
    void testNonEncodableCharacterEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withCharacterEncoding(2) // ISO 8859-1, does not contain the Euro sign
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende")
                .withMessage("Betrag: 5 €");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("message contains character(s) not encodable in the selected character set"));
    }

    @Test
    void testSCOREpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withScor("RF18000000000539007547034")
                .withIntendedUse("Spende")
                .withMessage("Bitte innerhalb der nächsten 14 Tage überweisen");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("either SCOR or intended use can be set"));
    }

    @Test
    void testInvalidSCOREpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withScor("RF180000000005390075470345")
                .withMessage("Bitte innerhalb der nächsten 14 Tage überweisen");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("SCOR has invalid format"));
    }

    @Test
    void testMissingIssuerEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"));

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("issuer can not be empty"));
    }

    @Test
    void testPayloadTooLargeEpc() {
        // issuer(70) + IBAN(22) + amount(9) + intendedUse(140) + message(70) + overhead = 332 bytes
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("A".repeat(70))
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("A".repeat(140))
                .withMessage("B".repeat(70));

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("payload exceeds maximum allowed size of 331 bytes"));
    }

    @Test
    void testVersionWithoutBICEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withVersion(Version.V001)
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withMessage("Bitte innerhalb der nächsten 14 Tage überweisen");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("BIC can not be empty if version is 001"));
    }

    @Test
    void testVersionWithBICEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withVersion(Version.V001)
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withBIC("BFSWDE33BER")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("Spende")
                .withMessage("Bitte innerhalb der naechsten 14 Tage ueberweisen");

        String generated = epc.build();

        String expected = """
                BCD
                001
                1
                SCT
                BFSWDE33BER
                Wikimedia Foerdergesellschaft
                DE33100205000001194700
                EUR123.45


                Spende
                Bitte innerhalb der naechsten 14 Tage ueberweisen""";

        assertEquals(expected, generated);
        assertEquals(12, generated.split("\n").length);
    }

    @Test
    void testNoTrailingSeparatorEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withLineFeed(LineFeed.CRLF)
                .withTransferAmount(new BigDecimal("123.45"))
                .withMessage("   ");

        String generated = epc.build();

        assertEquals("BCD\r\n002\r\n1\r\nSCT\r\n\r\nWikimedia Foerdergesellschaft\r\nDE33100205000001194700\r\nEUR123.45", generated);
    }

    @Test
    void testGuidelineExampleVersion1Epc() {
        String generated = new Epc.Builder()
                .withVersion(Version.V001)
                .withBIC("BHBLDEHHXXX")
                .withIssuer("Franz Mustermänn")
                .withIBAN("DE71110220330123456789")
                .withTransferAmount("12.3")
                .withSepaPurpose(SepaPurpose.GDDS)
                .withScor("RF18539007547034")
                .build();

        assertEquals("BCD\n001\n1\nSCT\nBHBLDEHHXXX\nFranz Mustermänn\nDE71110220330123456789\nEUR12.30\nGDDS\nRF18539007547034", generated);
    }

    @Test
    void testGuidelineExampleVersion2Epc() {
        String generated = new Epc.Builder()
                .withCharacterEncoding(2)
                .withIssuer("François D'Alsace S.A.")
                .withIBAN("FR1420041010050500013M02606")
                .withTransferAmount("12.3")
                .withIntendedUse("Client:Marie Louise La Lune")
                .build();

        assertEquals("BCD\n002\n2\nSCT\n\nFrançois D'Alsace S.A.\nFR1420041010050500013M02606\nEUR12.30\n\n\nClient:Marie Louise La Lune", generated);
    }

    @Test
    void testMaximumPayloadSizeEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("ä".repeat(70))
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withIntendedUse("ä".repeat(69) + "a".repeat(2));

        String generated = epc.build();

        assertEquals(331, generated.getBytes(StandardCharsets.UTF_8).length);
    }

    @Test
    void testCharacterEncoding7Epc() {
        String generated = new Epc.Builder()
                .withCharacterEncoding(7)
                .withIssuer("Ąžuolas")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount("1.00")
                .build();

        assertEquals("BCD\n002\n7\nSCT\n\nĄžuolas\nDE33100205000001194700\nEUR1.00", generated);
    }

    @Test
    void testNonEncodableCharacterEncoding7Epc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withCharacterEncoding(7)
                .withIssuer("Łukasz")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount("1.00");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("issuer contains character(s) not encodable"));
    }

    @Test
    void testWithoutAmountEpc() {
        String generated = new Epc.Builder()
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .build();

        assertEquals("BCD\n002\n1\nSCT\n\nWikimedia Foerdergesellschaft\nDE33100205000001194700", generated);
    }

    @Test
    void testWithoutAmountWithIntendedUseEpc() {
        String generated = new Epc.Builder()
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withIntendedUse("Spende")
                .build();

        assertEquals("BCD\n002\n1\nSCT\n\nWikimedia Foerdergesellschaft\nDE33100205000001194700\n\n\n\nSpende", generated);
    }

    @Test
    void testEmptyStringAmountEpc() {
        for (String amount : new String[]{null, "", "   "}) {
            String generated = new Epc.Builder()
                    .withIssuer("Wikimedia Foerdergesellschaft")
                    .withIBAN("DE33100205000001194700")
                    .withTransferAmount("123.45")
                    .withTransferAmount(amount)
                    .build();

            assertEquals("BCD\n002\n1\nSCT\n\nWikimedia Foerdergesellschaft\nDE33100205000001194700", generated);
        }
    }

    @Test
    void testCommaStringAmountEpc() {
        String generated = new Epc.Builder()
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(" 123,45 ")
                .build();

        assertTrue(generated.endsWith("\nEUR123.45"));
    }

    @Test
    void testInvalidStringAmountEpc() {
        Epc.Builder epc = new Epc.Builder();

        EpcException thrown = assertThrows(EpcException.class, () -> epc.withTransferAmount("abc"));
        assertTrue(thrown.getMessage().contains("transfer amount is not a valid number"));
    }

    @Test
    void testZeroAmountEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount("0");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("transfer amount is out of valid range"));
    }

    @Test
    void testNullBigDecimalAmountEpc() {
        String generated = new Epc.Builder()
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700")
                .withTransferAmount(new BigDecimal("123.45"))
                .withTransferAmount((BigDecimal) null)
                .build();

        assertEquals("BCD\n002\n1\nSCT\n\nWikimedia Foerdergesellschaft\nDE33100205000001194700", generated);
    }

    @Test
    void testInvalidIBANChecksumEpc() {
        Epc.Builder epc = new Epc.Builder();
        epc
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE34100205000001194700");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("IBAN has invalid checksum"));
    }

    @Test
    void testFormattedLowerCaseIBANEpc() {
        String generated = new Epc.Builder()
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withBIC("NWBKGB2L")
                .withIBAN("gb29 nwbk 6016 1331 9268 19")
                .build();

        assertTrue(generated.endsWith("\ngb29nwbk60161331926819"));
    }

    private static Epc.Builder defaultEpc() {
        return new Epc.Builder()
                .withIssuer("Wikimedia Foerdergesellschaft")
                .withIBAN("DE33100205000001194700");
    }

    @Test
    void testNonRfStructuredReferenceEpc() {
        String reference = "+++090/9337/55493+++ 1234567890123"; // 34 characters, with a space

        String generated = defaultEpc().withScor(reference).build();

        assertTrue(generated.endsWith("\n\n\n" + reference));
    }

    @Test
    void testStructuredReferenceLengthEpc() {
        assertTrue(defaultEpc().withScor("1".repeat(35)).build().endsWith("1".repeat(35)));

        Epc.Builder epc = defaultEpc().withScor("1".repeat(36));

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("structured reference exceeds allowed length, max. 35"));
    }

    @Test
    void testStructuredReferenceTextRulesEpc() {
        EpcException lineBreak = assertThrows(EpcException.class, defaultEpc().withScor("12\n34")::build);
        assertTrue(lineBreak.getMessage().contains("structured reference must not contain line break(s)"));

        EpcException encoding = assertThrows(EpcException.class,
                defaultEpc().withCharacterEncoding(2).withScor("12€34")::build);
        assertTrue(encoding.getMessage().contains("structured reference contains character(s) not encodable"));
    }

    @Test
    void testRfStructuredReferenceEpc() {
        assertTrue(defaultEpc().withScor("RF18 5390 0754 7034").build().endsWith("\nRF18539007547034"));

        for (String invalid : new String[]{"RF19539007547034", "RF19 5390 0754 7034", "rf18539007547034"}) {
            EpcException thrown = assertThrows(EpcException.class, defaultEpc().withScor(invalid)::build);
            assertTrue(thrown.getMessage().contains("SCOR has invalid format or checksum"), invalid);
        }
    }

    @Test
    void testStructuredReferenceAndIntendedUseEpc() {
        Epc.Builder epc = defaultEpc().withScor("1234567890").withIntendedUse("Spende");

        EpcException thrown = assertThrows(EpcException.class, epc::build);
        assertTrue(thrown.getMessage().contains("either SCOR or intended use can be set"));
    }

    @Test
    void testNonEeaIbanWithoutBICEpc() {
        for (String iban : new String[]{"CH9300762011623852957", "GB29NWBK60161331926819",
                "gb29nwbk60161331926819", "FO6264600001631634", "SM86U0322509800000000270100"}) {
            Epc.Builder epc = defaultEpc().withIBAN(iban);

            EpcException thrown = assertThrows(EpcException.class, epc::build, iban);
            assertTrue(thrown.getMessage().contains("BIC can not be empty for an IBAN from outside the EEA"), iban);
        }
    }

    @Test
    void testNonEeaIbanWithBICEpc() {
        String generated = defaultEpc()
                .withBIC("POFICHBEXXX")
                .withIBAN("CH9300762011623852957")
                .build();

        assertTrue(generated.contains("\nPOFICHBEXXX\n"));
    }

    @Test
    void testEeaIbanWithoutBICEpc() {
        for (String iban : new String[]{"IS140159260076545510730339", "LI21088100002324013AA",
                "NO9386011117947", "no9386011117947", "BG80BNBG96611020345678"}) {
            assertDoesNotThrow(() -> defaultEpc().withIBAN(iban).build(), iban);
        }
    }

    @Test
    void testTooManyDecimalPlacesEpc() {
        for (BigDecimal amount : new BigDecimal[]{new BigDecimal("1.005"), new BigDecimal("0.011"),
                new BigDecimal("999999999.989"), new BigDecimal(1.1)}) {
            Epc.Builder epc = defaultEpc().withTransferAmount(amount);

            EpcException thrown = assertThrows(EpcException.class, epc::build, amount.toString());
            assertTrue(thrown.getMessage().contains("transfer amount must not have more than 2 decimal places"));
        }
    }

    @Test
    void testInsignificantDecimalPlacesEpc() {
        assertTrue(defaultEpc().withTransferAmount("1.2300").build().endsWith("\nEUR1.23"));
        assertTrue(defaultEpc().withTransferAmount("1E+2").build().endsWith("\nEUR100.00"));
        assertTrue(defaultEpc().withTransferAmount(BigDecimal.valueOf(1.1)).build().endsWith("\nEUR1.10"));
    }

    @Test
    void testNullBICEpc() {
        String generated = defaultEpc()
                .withBIC("BFSWDE33BER")
                .withBIC(null)
                .build();

        assertEquals("BCD\n002\n1\nSCT\n\nWikimedia Foerdergesellschaft\nDE33100205000001194700", generated);
    }

}
