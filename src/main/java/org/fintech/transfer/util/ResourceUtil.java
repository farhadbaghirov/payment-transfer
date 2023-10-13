package org.fintech.transfer.util;

import java.util.ResourceBundle;

public class ResourceUtil {
    public static String getMessage(String key) {
        return ResourceBundle.getBundle("messages").getString(key);
    }
}
