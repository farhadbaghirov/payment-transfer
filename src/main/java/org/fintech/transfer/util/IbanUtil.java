package org.fintech.transfer.util;

import java.util.Map;

public final class IbanUtil {

    private static final Map<String, Integer> COUNTRY_LENGTHS = Map.ofEntries(
            Map.entry("AL", 28), // Albania
            Map.entry("AD", 24), // Andorra
            Map.entry("AT", 20), // Austria
            Map.entry("AZ", 28), // Azerbaijan
            Map.entry("BH", 22), // Bahrain
            Map.entry("BY", 28), // Belarus
            Map.entry("BE", 16), // Belgium
            Map.entry("BA", 20), // Bosnia and Herzegovina
            Map.entry("BR", 29), // Brazil
            Map.entry("BG", 22), // Bulgaria
            Map.entry("CR", 22), // Costa Rica
            Map.entry("HR", 21), // Croatia
            Map.entry("CY", 28), // Cyprus
            Map.entry("CZ", 24), // Czech Republic
            Map.entry("DK", 18), // Denmark
            Map.entry("DO", 28), // Dominican Republic
            Map.entry("EG", 29), // Egypt
            Map.entry("SV", 28), // El Salvador
            Map.entry("EE", 20), // Estonia
            Map.entry("FO", 18), // Faroe Islands
            Map.entry("FI", 18), // Finland
            Map.entry("FR", 27), // France
            Map.entry("GE", 22), // Georgia
            Map.entry("DE", 22), // Germany
            Map.entry("GI", 23), // Gibraltar
            Map.entry("GR", 27), // Greece
            Map.entry("GL", 18), // Greenland
            Map.entry("GT", 28), // Guatemala
            Map.entry("HU", 28), // Hungary
            Map.entry("IS", 26), // Iceland
            Map.entry("IQ", 23), // Iraq
            Map.entry("IE", 22), // Ireland
            Map.entry("IL", 23), // Israel
            Map.entry("IT", 27), // Italy
            Map.entry("JO", 30), // Jordan
            Map.entry("KZ", 20), // Kazakhstan
            Map.entry("XK", 20), // Kosovo
            Map.entry("KW", 30), // Kuwait
            Map.entry("LV", 21), // Latvia
            Map.entry("LB", 28), // Lebanon
            Map.entry("LI", 21), // Liechtenstein
            Map.entry("LT", 20), // Lithuania
            Map.entry("LU", 20), // Luxembourg
            Map.entry("MT", 31), // Malta
            Map.entry("MR", 27), // Mauritania
            Map.entry("MU", 30), // Mauritius
            Map.entry("MD", 24), // Moldova
            Map.entry("MC", 27), // Monaco
            Map.entry("ME", 22), // Montenegro
            Map.entry("NL", 18), // Netherlands
            Map.entry("MK", 19), // North Macedonia
            Map.entry("NO", 15), // Norway
            Map.entry("PK", 24), // Pakistan
            Map.entry("PS", 29), // Palestine
            Map.entry("PL", 28), // Poland
            Map.entry("PT", 25), // Portugal
            Map.entry("QA", 29), // Qatar
            Map.entry("RO", 24), // Romania
            Map.entry("LC", 32), // Saint Lucia
            Map.entry("SM", 27), // San Marino
            Map.entry("ST", 25), // Sao Tome and Principe
            Map.entry("SA", 24), // Saudi Arabia
            Map.entry("RS", 22), // Serbia
            Map.entry("SC", 31), // Seychelles
            Map.entry("SK", 24), // Slovakia
            Map.entry("SI", 19), // Slovenia
            Map.entry("ES", 24), // Spain
            Map.entry("SD", 18), // Sudan
            Map.entry("SE", 24), // Sweden
            Map.entry("CH", 21), // Switzerland
            Map.entry("TL", 23), // Timor-Leste
            Map.entry("TN", 24), // Tunisia
            Map.entry("TR", 26), // Turkey
            Map.entry("UA", 29), // Ukraine
            Map.entry("AE", 23), // United Arab Emirates
            Map.entry("GB", 22), // United Kingdom
            Map.entry("VA", 22), // Vatican City
            Map.entry("VG", 24)); // Virgin Islands (British)

    private IbanUtil() {
    }

    public static boolean isValid(String iban) {
        if (iban == null) {
            return false;
        }

        String normalized = iban.replace(" ", "").toUpperCase();
        if (normalized.isEmpty()) {
            return false;
        }
        if (normalized.length() < 2) {
            return false;
        }

        String country = normalized.substring(0, 2);
        Integer expectedLength = COUNTRY_LENGTHS.get(country);
        if (expectedLength == null) {
            return false;
        }
        if (normalized.length() != expectedLength) {
            return false;
        }
        if (!normalized.chars().allMatch(Character::isLetterOrDigit)) {
            return false;
        }

        return hasValidChecksum(normalized);
    }

    private static boolean hasValidChecksum(String iban) {
        String rearranged = iban.substring(4) + iban.substring(0, 4);
        int remainder = 0;
        for (int i = 0; i < rearranged.length(); i++) {
            char c = rearranged.charAt(i);
            if (Character.isLetter(c)) {
                remainder = (remainder * 100 + (c - 'A' + 10)) % 97;
            } else {
                remainder = (remainder * 10 + (c - '0')) % 97;
            }
        }
        return remainder == 1;
    }
}
