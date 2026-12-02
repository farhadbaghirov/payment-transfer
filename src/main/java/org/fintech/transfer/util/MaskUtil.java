package org.fintech.transfer.util;

public class MaskUtil {
    public static String maskAccount(String account) {
        if (account == null || account.length() <= 4) {
            return account;
        }
        return "*".repeat(account.length() - 4) + account.substring(account.length() - 4);
    }
}
