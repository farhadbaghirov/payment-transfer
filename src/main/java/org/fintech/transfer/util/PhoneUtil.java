package org.fintech.transfer.util;

public final class PhoneUtil {

    private static final String COUNTRY_CODE = "994";

    private PhoneUtil() {
    }

    public static String normalize(String phone) {
        if (phone == null) {
            throw new IllegalArgumentException("phone must not be null");
        }

        String digits = phone.replaceAll("\\D", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("phone must contain digits");
        }

        String national;
        if (digits.startsWith(COUNTRY_CODE)) {
            national = digits.substring(COUNTRY_CODE.length());
        } else if (digits.startsWith("0")) {
            national = digits.substring(1);
        } else {
            throw new IllegalArgumentException("unrecognizable phone number: " + phone);
        }

        if (national.length() != 9) {
            throw new IllegalArgumentException("unrecognizable phone number: " + phone);
        }

        return "+" + COUNTRY_CODE + national;
    }
}
