package org.fintech.transfer.error;

public enum TransferErrorCodes  implements BaseTransferErrorCode {
    INTERNAL_ERROR(100),
    VALIDATION_FAILED(101),
    SENDER_ACCOUNT_NOT_FOUND(120),
    RECIPIENT_ACCOUNT_NOT_FOUND(121),
    INSUFFICIENT_FUNDS(122),
    ACCOUNT_NOT_FOUND(130),
    TRANSACTION_NOT_FOUND(140),
    TRANSACTION_ALREADY_REFUNDED(141);
    private final int number;

    TransferErrorCodes(int number) {
        this.number = number;
    }

    @Override
    public int getNumber() {
        return number;
    }
}
