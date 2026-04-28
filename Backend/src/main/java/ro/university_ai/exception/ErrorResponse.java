package ro.university_ai.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ErrorResponse {

    private int status;
    private String error;
    private String errorCode;
    private LocalDateTime timestamp;
    private List<String> errors;
}