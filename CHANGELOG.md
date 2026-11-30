# Changelog

## 0.1.0 (2026-11-30)

Alignment with the guideline EPC069-12 version 3.1.

### Changed behaviour

Check these when upgrading from 0.0.8:

- Empty elements at the end of the text are omitted, together with their line feeds. The text can have
  fewer than 12 lines and no longer ends with a line feed.
- The IBAN checksum is verified. An IBAN with a wrong checksum is rejected.
- The BIC is mandatory for an IBAN from outside the European Economic Area.
- The transfer amount is optional. If your application needs an amount, check this yourself.
- An amount with more than 2 decimal places is rejected instead of rounded. This includes values created
  with `new BigDecimal(double)`, use `BigDecimal.valueOf(double)` instead.
- `withTransferAmount(String)` throws `EpcException` instead of `NumberFormatException` for an invalid
  number. `null` or a blank string removes the amount.
- `withTransferAmount((BigDecimal) null)` removes the amount instead of being ignored.
- `SepaUtils.IBAN_PATTERN` no longer has capturing groups.

### Added

- IBANs from Albania, Andorra, Moldova, Montenegro, North Macedonia, Serbia and the Vatican City State.
- `Iso885910`, the character set 7, which the JDK does not provide.
- Structured references other than ISO 11649 Creditor References, up to 35 characters.

### Fixed

- IBANs with letters in the account number were rejected for several countries, for example France.
- Character set 7 threw `UnsupportedCharsetException`.
- A payload of exactly 331 bytes could be rejected because of superfluous line feeds.
- `validateIBAN()` and `validateSCOR()` rejected valid values in which the first four characters occur again.
- `withBIC(null)` threw `NullPointerException`.
