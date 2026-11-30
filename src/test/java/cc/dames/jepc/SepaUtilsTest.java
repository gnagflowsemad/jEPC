package cc.dames.jepc;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static cc.dames.jepc.SepaUtils.*;
import static cc.dames.jepc.SepaUtils.validateSCOR;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SepaUtilsTest {

    @Test
    void containsLineBreakTest() {
        assertFalse(containsLineBreak("Wikimedia Foerdergesellschaft"));
        assertFalse(containsLineBreak("C&D Musterwerk IT-Beratung GmbH_42"));
        assertTrue(containsLineBreak("Line1\nLine2"));
        assertTrue(containsLineBreak("Line1\rLine2"));
        assertTrue(containsLineBreak("Line1\r\nLine2"));
    }

    @Test
    void isEncodableTest() {
        assertTrue(isEncodable("Wikimedia Foerdergesellschaft", StandardCharsets.UTF_8));
        assertTrue(isEncodable("C&D Musterwerk IT-Beratung GmbH_42", StandardCharsets.ISO_8859_1));
        assertTrue(isEncodable("Wikimedia Fördergesellschaft", StandardCharsets.UTF_8));
        assertTrue(isEncodable("Wikimedia Fördergesellschaft", StandardCharsets.ISO_8859_1));
        assertFalse(isEncodable("Wikimedia Fördergesellschaft €", StandardCharsets.ISO_8859_1));
        assertTrue(isEncodable("Wikimedia Fördergesellschaft €", StandardCharsets.UTF_8));
        assertTrue(isEncodable("Wikimedia Fördergesellschaft €", Charset.forName("ISO-8859-15")));
    }

    @Test
    void ibanPatternTest() {
        assertFalse(IBAN_PATTERN.matcher("").matches());
        assertTrue(IBAN_PATTERN.matcher("DE19200411330823122700").matches());
        assertTrue(IBAN_PATTERN.matcher("DE89500105179394767432").matches());
        assertTrue(IBAN_PATTERN.matcher("DE44500105173481939824").matches());
        assertTrue(IBAN_PATTERN.matcher("NL79RABO2423554788").matches());
        assertTrue(IBAN_PATTERN.matcher("CH8589144649296413173").matches());
        assertTrue(IBAN_PATTERN.matcher("AT835400037618454391").matches());
    }

    @Test
    void repeatedPrefixTest() {
        // the first four characters occur a second time
        assertTrue(validateSCOR("RF55RF55"));
        assertTrue(validateIBAN("CH0200762CH0200000050"));
    }

    @Test
    void ibanPerCountryTest() {
        for (String iban : List.of(
                "AD1200012030200359100100", "AL47212110090000000235698741", "AT611904300234573201",
                "BE68539007547034", "BG80BNBG96611020345678", "CH9300762011623852957",
                "CY17002001280000001200527600", "CZ6508000000192000145399", "DE89370400440532013000",
                "DK5000400440116243", "EE382200221020145685", "ES9121000418450200051332",
                "FI2112345600000785", "FO6264600001631634", "FR1420041010050500013M02606",
                "GB29NWBK60161331926819", "GI75NWBK000000007099453", "GR1601101250000000012300695",
                "HR1210010051863000160", "HU42117730161111101800000000", "IE29AIBK93115212345678",
                "IS140159260076545510730339", "IT60X0542811101000000123456", "LI21088100002324013AA",
                "LT121000011101001000", "LU280019400644750000", "LV80BANK0000435195001",
                "MC5811222000010123456789030", "MD24AG000225100013104168", "ME25505000012345678951",
                "MK07250120000058984", "MT84MALT011000012345MTLCAST001S", "NL91ABNA0417164300",
                "NO9386011117947", "PL61109010140000071219812874", "PT50000201231234567890154",
                "RO49AAAA1B31007593840000", "RS35260005601001611379", "SE4550000000058398257466",
                "SI56263300012039086", "SK3112000000198742637541", "SM86U0322509800000000270100",
                "VA59001123000012345678")) {
            assertTrue(validateIBAN(iban), iban);
            assertFalse(validateIBAN(iban + "0"), iban);
        }
    }

    @Test
    void ibanStructureTest() {
        // letter in a numeric part of the BBAN
        assertFalse(IBAN_PATTERN.matcher("DE8937040044053201300A").matches());
        assertFalse(IBAN_PATTERN.matcher("FR14200410100505000130260A").matches());
        // unknown country
        assertFalse(IBAN_PATTERN.matcher("XX89370400440532013000").matches());
    }

    @Test
    void bicPatternTest() {
        assertFalse(BIC_REGEX_PATTERN.matcher("").matches());
        assertTrue(BIC_REGEX_PATTERN.matcher("COBADEHD001").matches());
        assertTrue(BIC_REGEX_PATTERN.matcher("COBADEFF060").matches());
        assertTrue(BIC_REGEX_PATTERN.matcher("GEBABEBB").matches());
        assertTrue(BIC_REGEX_PATTERN.matcher("ZUNOCZPP").matches());
    }

    @Test
    void maxAmountTest() {
        assertFalse(exceedAmount(new BigDecimal("0.01")));
        assertFalse(exceedAmount(new BigDecimal("999999999.99")));
        assertTrue(exceedAmount(new BigDecimal("-0.01")));
        assertTrue(exceedAmount(new BigDecimal("0")));
        assertTrue(exceedAmount(new BigDecimal("0.00")));
        assertTrue(exceedAmount(new BigDecimal("0.009")));
        assertTrue(exceedAmount(BigDecimal.ZERO));
        assertTrue(exceedAmount(null));
        assertTrue(exceedAmount(new BigDecimal("1000000000")));
    }

    @Test
    void strEmptyTest() {
        assertTrue(strEmpty(""));
        assertFalse(strEmpty("A"));
        assertTrue(strEmpty(null));
    }

    @Test
    void strNotEmptyTest() {
        assertTrue(strNotEmpty(" "));
        assertTrue(strNotEmpty("A"));
        assertFalse(strNotEmpty(""));
    }

    @Test
    void validateSCORTest() {
        assertFalse(validateSCOR(""));
        assertFalse(validateSCOR(null));
        assertFalse(validateSCOR("RF214377"));
        assertFalse(validateSCOR("Rv45G72UUR"));
        assertFalse(validateSCOR("rv45G72UUR"));
        assertTrue(validateSCOR("RF45G72UUR"));
        assertTrue(validateSCOR("RF6518K5"));
        assertFalse(validateSCOR("RF35C4"));
        assertTrue(validateSCOR("RF18 5390 0754 7034"));
        assertTrue(validateSCOR("RF18000000000539007547034"));
        assertTrue(validateSCOR("RF48XNO3G76VUE05CW1CC0FWK"));
        assertTrue(validateSCOR("RF9157QT3D9OD"));
        assertTrue(validateSCOR("RF29Z"));
        assertTrue(validateSCOR("RF89M"));
        assertTrue(validateSCOR("RF13HO6YZPQJ27"));
        assertTrue(validateSCOR("RF29B99"));
        assertTrue(validateSCOR("RF42U0SR08RDVSXQEAUQCQJ0R"));
        assertTrue(validateSCOR("RF2290897867TREKKERTJE"));
        assertTrue(validateSCOR("RF35WOLFGANG"));
        assertTrue(validateSCOR("RF4714508655422864"));
        assertTrue(validateSCOR("RF794723M108"));
    }

    @Test
    void createSCORTest() {
        assertEquals("RF794723M108", createSCOR("4723M108"));
    }

    @Test
    void validateIBANTest() {
        assertFalse(validateIBAN(""));
        assertFalse(validateIBAN(null));
        assertFalse(validateIBAN("DE19200411330823122700"));
        assertTrue(validateIBAN("DE18200411330823122700"));
        assertTrue(validateIBAN("DE89500105179394767432"));
        assertTrue(validateIBAN("DE44500105173481939824"));
        assertTrue(validateIBAN("NL79RABO2423554788"));
        assertTrue(validateIBAN("CH8589144649296413173"));
        assertTrue(validateIBAN("AT835400037618454391"));
    }
}