package org.fintech.transfer.error;

public interface ErrorCode {
    String getPrefix();
    int getNumber();

    default String getStringRepresentation() {
        String formatted = String.format("%04d", getNumber());
        return getPrefix() + "-" + formatted;
    }
}
