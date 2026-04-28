package ro.university_ai.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode code, Object... params) {
        super(code.formatMessage(params));
        this.status = code.getStatus();
        this.errorCode = code;
    }

}
