package cc.dames.jepc;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cc.dames.jepc.SepaUtils.*;

/**
 * SEPA Credit Transfer
 * SCT transaction data
 * QR code error level M (15% of code words can be restored)
 * <a href="https://www.europeanpaymentscouncil.eu/document-library/guidance-documents/quick-response-code-guidelines-enable-data-capture-initiation">Guidelines to Enable Data Capture for the Initiation of a SEPA Credit Transfer</a>
 * @author gnagflowsemad
 * @version 1.0
 */
public final class Epc {

    private Epc() {
    }

    public static class Builder {

        private static final Pattern RF_REFERENCE_PREFIX_PATTERN = Pattern.compile("RF\\d{2}", Pattern.CASE_INSENSITIVE);

        private LineFeed lf = LineFeed.LF;

        // row 1
        private static final String BCD = "BCD";

        // row 2
        private Version version = Version.V002;

        // row 3
        private int characterEncoding = 1; // UTF-8

        // row 4
        private static final String SCT = "SCT"; // SEPA Credit Transfer

        // row 5
        private String bic; // empty value is allowed if version is 002 and the IBAN is from the EEA

        // row 6
        private String issuer; // Beneficiary, 70 characters max, "Kontoinhaber", "Rechnungssteller"

        // row 7
        private String iban;

        // row 8
        private BigDecimal transferAmount = null;

        // row 9
        private SepaPurpose sepaPurpose; // optional

        // row 10
        private String scor; // structured reference, max. 35 characters, e.g. ISO 11649 (max. 25 characters)

        // row 11
        private String intendedUse; // "Verwendungszweck"

        // row 12
        private String message; // max. 70 characters

        /**
         * @param value line feed to use for whole document
         * @return Epc object
         * @since 0.0.1
         */
        public Builder withLineFeed(LineFeed value) {
            this.lf = value;
            return this;
        }

        /**
         * version, mandatory
         * @param value 001 or 002, BIC is mandatory if 001 is used
         * @return Epc object
         */
        public Builder withVersion(Version value) {
            this.version = value;
            return this;
        }

        /**
         * Character set, 1 default
         * <ul>
         * <li>UTF-8
         * <li>ISO 8859-1
         * <li>ISO 8859-2
         * <li>ISO 8859-4
         * <li>ISO 8859-5
         * <li>ISO 8859-7
         * <li>ISO 8859-10
         * <li>ISO 8859-15
         * </ul>
         * The JDK does not provide ISO 8859-10, use {@link Iso885910#INSTANCE} to encode the result.
         * @param value character encoding, 1-8
         * @return Epc object
         */
        public Builder withCharacterEncoding(int value) {
            this.characterEncoding = value;
            return this;
        }

        /**
         * mandatory for non-EEA countries
         * The BIC will continue to be mandatory for SEPA
         * payment transactions involving SCT scheme
         * participants from non-EEA countries.
         * @param value BIC, mandatory if version is 001 or the country code of the IBAN is not part of the EEA,
         * null removes the BIC
         * @return Epc object
         */
        public Builder withBIC(String value) {
            this.bic = value == null ? null : value.trim();
            return this;
        }

        /**
         * issuer of transfer, mandatory
         * @param value The name of the Beneficiary
         * @return Epc object
         */
        public Builder withIssuer(String value) {
            if (strEmpty(value)) {
                return this;
            }
            this.issuer = value.trim();
            return this;
        }

        /**
         * The IBAN of the account of the Beneficiary, mandatory
         * @param value IBAN
         * @return Epc object
         */
        public Builder withIBAN(String value) {
            this.iban = value == null ? "" : value.replace(" ", "").trim();
            return this;
        }

        /**
         * Amount of the SEPA Credit Transfer in euro, optional
         * If set, the amount must be larger than or equal to 0.01, and
         * cannot be larger than 999999999.99, with at most 2 decimal places
         * @param value amount, null removes the amount
         * @return Epc object
         */
        public Builder withTransferAmount(BigDecimal value) {
            this.transferAmount = value;
            return this;
        }

        /**
         * Amount of the SEPA Credit Transfer in euro, optional
         * If set, the amount must be larger than or equal to 0.01, and
         * cannot be larger than 999999999.99, with at most 2 decimal places
         * @param value amount with "." or "," as decimal separator, null or blank removes the amount
         * @return Epc object
         * @throws EpcException if value is not a number
         */
        public Builder withTransferAmount(String value) {
            if (value == null || value.isBlank()) {
                this.transferAmount = null;
                return this;
            }
            try {
                this.transferAmount = new BigDecimal(value.replace(",", ".").trim());
            } catch (NumberFormatException e) {
                throw new EpcException("transfer amount is not a valid number");
            }
            return this;
        }

        /**
         * Purpose of the SEPA Credit Transfer, optional
         * @param value purpose
         * @return Epc object
         */
        public Builder withSepaPurpose(SepaPurpose value) {
            if (value == null) {
                return this;
            }
            this.sepaPurpose = value;
            return this;
        }

        /**
         * The Remittance Information (Unstructured), "Verwendungszweck", optional
         * @param value intended use
         * @return Epc object
         */
        public Builder withIntendedUse(String value) {
            if (value == null) {
                return this;
            }
            this.intendedUse = value.trim();
            return this;
        }

        /**
         * The Remittance Information (Structured), optional, max. 35 characters.
         * A value starting with "RF" and two digits is treated as ISO 11649 Creditor Reference:
         * its checksum is verified and spaces are removed. Any other reference is used unchanged.
         * @param value structured reference, allows receiver to assign payment
         * <a href="https://en.wikipedia.org/wiki/Creditor_Reference">Creditor Reference</a>
         * @return Epc object
         */
        public Builder withScor(String value) {
            if (value == null) {
                return this;
            }
            this.scor = value.trim();
            return this;
        }

        /**
         * Beneficiary to Originator information, optional
         * @param value additional message
         * @return Epc object
         */
        public Builder withMessage(String value) {
            if (value == null) {
                return this;
            }
            this.message = value.trim();
            return this;
        }

        public String build() {

            final String CURRENCY = "EUR";

            if (Version.V001 == version && strEmpty(bic)) {
                throw new EpcException("BIC can not be empty if version is " + Version.V001.getCode());
            }

            if (strEmpty(issuer)) {
                throw new EpcException("issuer can not be empty");
            }

            if (strEmpty(iban)) {
                throw new EpcException("IBAN can not be empty");
            }

            if (strNotEmpty(scor) && strNotEmpty(intendedUse)) {
                throw new EpcException("either SCOR or intended use can be set");
            }

            final String checkedIban = checkIBAN(iban);

            // EPC069-12: the BIC stays mandatory for participants from non-EEA countries
            if (strEmpty(bic) && !isEeaIban(checkedIban)) {
                throw new EpcException("BIC can not be empty for an IBAN from outside the EEA");
            }

            final String lineFeedCode = lf.getCode();

            List<String> elements = new ArrayList<>(List.of(
                    BCD,
                    version.getCode(),
                    String.valueOf(checkCharacterEncoding(characterEncoding)),
                    SCT,
                    checkBIC(bic),
                    checkIssuer(issuer),
                    checkedIban,
                    transferAmount == null ? "" : CURRENCY + checkTransferAmount(transferAmount),
                    checkSepaPurpose(sepaPurpose),
                    checkSCOR(scor),
                    checkIntendedUse(intendedUse),
                    checkMessage(message)));

            // EPC069-12: the last populated element is not followed by any character or element separator
            while (elements.get(elements.size() - 1).isEmpty()) {
                elements.remove(elements.size() - 1);
            }

            String result = String.join(lineFeedCode, elements);
            if (result.getBytes(charsetForEncoding(characterEncoding)).length > 331) {
                throw new EpcException("payload exceeds maximum allowed size of 331 bytes");
            }
            return result;
        }

        private Charset charsetForEncoding(int encoding) {
            return switch (encoding) {
                case 2 -> StandardCharsets.ISO_8859_1;
                case 3 -> Charset.forName("ISO-8859-2");
                case 4 -> Charset.forName("ISO-8859-4");
                case 5 -> Charset.forName("ISO-8859-5");
                case 6 -> Charset.forName("ISO-8859-7");
                case 7 -> Iso885910.INSTANCE;
                case 8 -> Charset.forName("ISO-8859-15");
                default -> StandardCharsets.UTF_8;
            };
        }

        private int checkCharacterEncoding(int characterEncoding) {
            if (characterEncoding < 1 || characterEncoding > 8) {
                throw new EpcException("character encoding must be between 1 and 8");
            }
            return characterEncoding;
        }

        /**
         * EPC069-12: field content must not contain the row separator (LF/CR) and must be
         * representable in the character set selected via {@code withCharacterEncoding}.
         * @param value text to check
         * @param fieldName name of the field, used in the exception message
         */
        private void checkSepaText(String value, String fieldName) {
            if (containsLineBreak(value)) {
                throw new EpcException(fieldName + " must not contain line break(s)");
            }
            if (!isEncodable(value, charsetForEncoding(characterEncoding))) {
                throw new EpcException(fieldName + " contains character(s) not encodable in the selected character set");
            }
        }

        private String checkBIC(String value) throws EpcException {
            if (strEmpty(value)) {
                return "";
            }
            if (value.length() > 11) {
                throw new EpcException("BIC exceed allowed length, max. 11");
            }
            if (!BIC_REGEX_PATTERN.matcher(value).matches()) {
                throw new EpcException("BIC contains invalid character(s)");
            }
            return value;
        }

        private String checkIssuer(String value) {
            if (strEmpty(value)) {
                return "";
            }
            if (value.length() > 70) {
                throw new EpcException("issuer exceed allowed length, max. 70");
            }
            checkSepaText(value, "issuer");
            return value;
        }

        private String checkIBAN(String value) {
            if (strEmpty(value)) {
                throw new EpcException("IBAN is mandatory");
            }
            if (value.length() > 34) {
                throw new EpcException("IBAN exceed allowed length, max. 34");
            }
            Matcher matcher = IBAN_PATTERN.matcher(value);
            if (!matcher.matches()) {
                throw new EpcException("IBAN has invalid format");
            }
            if (!validateIBAN(value)) {
                throw new EpcException("IBAN has invalid checksum");
            }
            return value;
        }

        private BigDecimal checkTransferAmount(BigDecimal value) {
            if (exceedAmount(value)) {
                throw new EpcException("transfer amount is out of valid range, (0.01 - 999999999.99)");
            }
            if (value.stripTrailingZeros().scale() > 2) {
                throw new EpcException("transfer amount must not have more than 2 decimal places");
            }
            return bankersRounding(value);
        }

        private String checkSepaPurpose(SepaPurpose value) {
            return value == null ? "" : value.name();
        }

        private String checkSCOR(String value) {
            if (strEmpty(value)) {
                return "";
            }
            String sanitized = value.replace(" ", "");
            if (RF_REFERENCE_PREFIX_PATTERN.matcher(sanitized).lookingAt()) {
                if (!validateSCOR(sanitized)) {
                    throw new EpcException("SCOR has invalid format or checksum");
                }
                return sanitized;
            }
            if (value.length() > 35) {
                throw new EpcException("structured reference exceeds allowed length, max. 35");
            }
            checkSepaText(value, "structured reference");
            return value;
        }

        private String checkIntendedUse(String value) {
            if (strEmpty(value)) {
                return "";
            }
            if (value.length() > 140) {
                throw new EpcException("intended use contains to many character(s), max. 140");
            }
            checkSepaText(value, "intended use");
            return value;
        }

        private String checkMessage(String value) {
            if (strEmpty(value)) {
                return "";
            }
            if (value.length() > 70) {
                throw new EpcException("message contains to many character(s), max. 70");
            }
            checkSepaText(value, "message");
            return value;
        }

    }

}
