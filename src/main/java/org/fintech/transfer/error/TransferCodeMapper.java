package org.fintech.transfer.error;

import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;

import static org.fintech.transfer.error.TransferErrorCodes.*;

@Component
public class TransferCodeMapper {
    private static final Map<ErrorCode, HttpStatus> statusMapping = Map.of(
            INTERNAL_ERROR,HttpStatus.INTERNAL_SERVER_ERROR,
            VALIDATION_FAILED,HttpStatus.BAD_REQUEST,
            SENDER_ACCOUNT_NOT_FOUND,HttpStatus.NOT_FOUND,
            RECIPIENT_ACCOUNT_NOT_FOUND,HttpStatus.NOT_FOUND,
            INSUFFICIENT_FUNDS,HttpStatus.CONFLICT,
            IDEMPOTENCY_KEY_CONFLICT,HttpStatus.CONFLICT,
            ACCOUNT_NOT_FOUND,HttpStatus.NOT_FOUND
    );

    @PostConstruct
    public void loadCIMHttpMapping() {
        ErrorCodeMapper.addHttpMappings(statusMapping);
    }


}
