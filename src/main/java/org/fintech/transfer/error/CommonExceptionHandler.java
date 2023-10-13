package org.fintech.transfer.error;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fintech.transfer.util.ResourceUtil;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.UnsatisfiedServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.MethodNotAllowedException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class CommonExceptionHandler {


    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    @ExceptionHandler({MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class,
            HttpMediaTypeNotAcceptableException.class,
            UnsatisfiedServletRequestParameterException.class,
            MissingServletRequestParameterException.class,
            MethodNotAllowedException.class
    })
    public ResponseEntity<ErrorResponse> handleInvalidRequests(Exception ex) {
        log.error("Exception occurred ", ex);
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(TransferErrorCodes.VALIDATION_FAILED.getStringRepresentation())
                .description(ResourceUtil.getMessage("error.invalidRequest"))
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.error("Exception occurred ", ex);
        List<ValidationFailedField> validationFailedFields = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> new ValidationFailedField(fieldError.getField(), fieldError.getDefaultMessage()))
                .collect(Collectors.toList());
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(TransferErrorCodes.VALIDATION_FAILED.getStringRepresentation())
                .description(ResourceUtil.getMessage("error.validationFailed"))
                .fields(validationFailedFields)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }


    @ResponseBody
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllOthers(Exception ex) {
        log.error("Exception occurred ", ex);
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(TransferErrorCodes.INTERNAL_ERROR.getStringRepresentation())
                .description(ResourceUtil.getMessage("error.defaultInternalMessage"))
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ResponseBody
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleServiceException(BaseException ex) {
        log.error("Exception occurred ", ex);
        ErrorCode errorCode = ex.getErrorCode();
        HttpStatus httpStatus = getHttpStatus(errorCode);

        String stringRepresentation = errorCode.getStringRepresentation();
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(stringRepresentation)
                .description(ex.getMessage())
                .build();
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }

    private HttpStatus getHttpStatus(ErrorCode errorCode) {
        return Optional.ofNullable(errorCode)
                .map(ErrorCodeMapper::getHttpStatus)
                .orElse(HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
