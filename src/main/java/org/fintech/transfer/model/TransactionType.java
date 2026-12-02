package org.fintech.transfer.model;

/**
 * Direction of a transaction relative to the account whose history is being
 * viewed. Owned and computed by the backend, so the frontend never has to
 * derive it from sender/recipient account ids.
 */
public enum TransactionType {
    INCOMING,
    OUTGOING
}
