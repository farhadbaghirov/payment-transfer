package org.fintech.transfer.error;

public  interface BaseTransferErrorCode  extends ErrorCode {
    @Override
    default String getPrefix() {
        return "TRNSFR";
    }
}
