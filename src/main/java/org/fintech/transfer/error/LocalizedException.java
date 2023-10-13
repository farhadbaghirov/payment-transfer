package org.fintech.transfer.error;

import lombok.Getter;
import org.fintech.transfer.util.ResourceUtil;

@Getter
public class LocalizedException extends BaseException {

    public LocalizedException(ErrorCode errorCode, String messageKey) {
        super(errorCode, ResourceUtil.getMessage(messageKey), null);
    }

}
