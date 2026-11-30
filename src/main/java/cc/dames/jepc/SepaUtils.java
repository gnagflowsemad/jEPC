package cc.dames.jepc;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.text.CharacterIterator;
import java.text.StringCharacterIterator;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SepaUtils {

    private SepaUtils() {
    }

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.99");

    /*
     * Country code, check digits and BBAN structure as defined by the IBAN registry:
     * n = digits (\d), a = letters ([A-Z]), c = letters or digits ([A-Z0-9])
     */
    private static final String IBAN_REGEX = "^(?:"
            + "BE\\d{2}\\d{12}"
            + "|NO\\d{2}\\d{11}"
            + "|(?:DK|FI|FO)\\d{2}\\d{14}"
            + "|SI\\d{2}\\d{15}"
            + "|(?:AT|EE|LT)\\d{2}\\d{16}"
            + "|HR\\d{2}\\d{17}"
            + "|(?:DE|ME|RS|VA)\\d{2}\\d{18}"
            + "|(?:CZ|ES|SE|SK)\\d{2}\\d{20}"
            + "|PT\\d{2}\\d{21}"
            + "|IS\\d{2}\\d{22}"
            + "|(?:HU|PL)\\d{2}\\d{24}"
            + "|NL\\d{2}[A-Z]{4}\\d{10}"
            + "|(?:GB|IE)\\d{2}[A-Z]{4}\\d{14}"
            + "|LV\\d{2}[A-Z]{4}[A-Z0-9]{13}"
            + "|GI\\d{2}[A-Z]{4}[A-Z0-9]{15}"
            + "|RO\\d{2}[A-Z]{4}[A-Z0-9]{16}"
            + "|BG\\d{2}[A-Z]{4}\\d{6}[A-Z0-9]{8}"
            + "|MT\\d{2}[A-Z]{4}\\d{5}[A-Z0-9]{18}"
            + "|(?:IT|SM)\\d{2}[A-Z]\\d{10}[A-Z0-9]{12}"
            + "|AD\\d{2}\\d{8}[A-Z0-9]{12}"
            + "|(?:AL|CY)\\d{2}\\d{8}[A-Z0-9]{16}"
            + "|(?:CH|LI)\\d{2}\\d{5}[A-Z0-9]{12}"
            + "|LU\\d{2}\\d{3}[A-Z0-9]{13}"
            + "|MK\\d{2}\\d{3}[A-Z0-9]{10}\\d{2}"
            + "|(?:FR|MC)\\d{2}\\d{10}[A-Z0-9]{11}\\d{2}"
            + "|GR\\d{2}\\d{7}[A-Z0-9]{16}"
            + "|MD\\d{2}[A-Z0-9]{20}"
            + ")$";

    public static final Pattern IBAN_PATTERN = Pattern.compile(IBAN_REGEX, Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);

    private static final String BIC_REGEX = "([a-zA-Z]{4})([a-zA-Z]{2})(([2-9a-zA-Z])([0-9a-np-zA-NP-Z]))((([0-9a-wy-zA-WY-Z])([0-9a-zA-Z]{2}))|([xX]{3})|)";

    public static final Pattern BIC_REGEX_PATTERN = Pattern.compile(BIC_REGEX, Pattern.UNICODE_CASE | Pattern.MULTILINE);

    private static final String SCOR_PREFIX = "RF";

    // EU member states plus Iceland, Liechtenstein and Norway
    private static final Set<String> EEA_COUNTRIES = Set.of(
            "AT", "BE", "BG", "CY", "CZ", "DE", "DK", "EE", "ES", "FI", "FR", "GR", "HR", "HU", "IE",
            "IT", "LT", "LU", "LV", "MT", "NL", "PL", "PT", "RO", "SE", "SI", "SK",
            "IS", "LI", "NO");

    /**
     * @param iban IBAN with valid format
     * @return true if the country code of the IBAN belongs to a member of the European Economic Area
     */
    static boolean isEeaIban(final String iban) {
        return EEA_COUNTRIES.contains(iban.substring(0, 2).toUpperCase(Locale.ROOT));
    }

    public static boolean strNotEmpty(final String str) {
        return str != null && !str.isEmpty();
    }

    public static boolean strEmpty(final String str) {
        return !strNotEmpty(str);
    }

    /**
     * EPC069-12: the line feed (LF) or carriage return (CR) characters are used as element
     * separators in the QR code payload and must therefore not appear within a field's content.
     * @param value text to check
     * @return true if value contains a line feed or carriage return character
     */
    public static boolean containsLineBreak(final String value) {
        return value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0;
    }

    /**
     * EPC069-12 section 2.1: field content must be representable in the character set chosen for the QR code.
     * @param value text to check
     * @param charset character set selected via {@code withCharacterEncoding}
     * @return true if value can be encoded losslessly using charset
     */
    public static boolean isEncodable(final String value, final Charset charset) {
        return charset.newEncoder().canEncode(value);
    }

    public static boolean exceedAmount(BigDecimal amount) {
        if (amount == null) {
            return true;
        }
        return amount.compareTo(MIN_AMOUNT) < 0 || amount.compareTo(MAX_AMOUNT) > 0;
    }

    public static BigDecimal bankersRounding(BigDecimal value) {
        value = value != null ? value : new BigDecimal(0);
        return value.setScale(2, RoundingMode.HALF_EVEN);
    }

    public static String createSCOR(String reference) {
        if (strEmpty(reference)) {
            return "";
        }
        return SCOR_PREFIX + calculateCheckSum(reference) + reference;
    }

    /**
     * <a href="https://www.mobilefish.com/services/creditor_reference/creditor_reference.php">...</a>
     * @param scor value to validate
     * @return true if scor is valid creditor reference
     */
    public static boolean validateSCOR(String scor) {
        if (strEmpty(scor)) {
            return false;
        }
        if (!scor.startsWith(SCOR_PREFIX)) {
            return false;
        }

        scor = scor.replace(" ", "");
        if (scor.length() > 25) {
            return false;
        }
        if (!scor.matches("RF\\d{2}[0-9A-Z]+")) {
            return false;
        }

        String prefix = scor.substring(0, 4);
        String reference = scor.substring(4);

        BigInteger bi = new BigInteger(substituteCharWithNumber(reference + prefix));
        return bi.mod(BigInteger.valueOf(97L)).equals(BigInteger.ONE);
    }

    public static boolean validateIBAN(String iban) {
        if (strEmpty(iban)) {
            return false;
        }
        iban = iban.replace(" ", "");
        Matcher matcher = IBAN_PATTERN.matcher(iban);
        if (!matcher.matches()) {
            return false;
        }
        String prefix = iban.substring(0, 4);
        String reference = iban.substring(4);
        BigInteger bi = new BigInteger(substituteCharWithNumber(reference + prefix));
        return bi.mod(BigInteger.valueOf(97L)).equals(BigInteger.ONE);
    }

    private static int calculateCheckSum(String reference) {
        if (strEmpty(reference)) {
            return 0;
        }
        return
                BigInteger.valueOf(98L)
                .subtract(new BigInteger(substituteCharWithNumber(reference + SCOR_PREFIX + "00"))
                .mod(BigInteger.valueOf(97L)))
                .intValue();
    }

    private static String substituteCharWithNumber(String value) {
        if (strEmpty(value)) {
            return "";
        }
        CharacterIterator it = new StringCharacterIterator(value);
        StringBuilder decoded = new StringBuilder();
        while (it.current() != CharacterIterator.DONE) {
            if (isLetter(it.current())) {
                decoded.append(CharDigitTranslation.valueOf(String.valueOf(it.current()).toUpperCase()).getDigit());
            } else {
                decoded.append(it.current());
            }
            it.next();
        }
        return decoded.toString();
    }

    private static boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

}
