package ro.university_ai.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNAUTHENTICATED("UNAUTHENTICATED", "Authentication required.", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS("INVALID_CREDENTIALS", "Invalid email or password.", HttpStatus.UNAUTHORIZED),
    USER_NOT_FOUND("USER_NOT_FOUND", "User with id %s not found.", HttpStatus.NOT_FOUND),
    EMAIL_ALREADY_EXISTS("EMAIL_ALREADY_EXISTS", "User with email %s already exists.", HttpStatus.CONFLICT),
    ACCOUNT_DISABLED("ACCOUNT_DISABLED", "Your account has been disabled. Please contact support.", HttpStatus.FORBIDDEN),
    INVALID_ROLE("INVALID_ROLE", "This role cannot be assigned through this endpoint.", HttpStatus.BAD_REQUEST),
    CANNOT_MODIFY_ADMIN("CANNOT_MODIFY_ADMIN", "Cannot modify admin user.", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED("TOKEN_EXPIRED", "The reset token has expired.", HttpStatus.BAD_REQUEST),
    TOKEN_INVALID("TOKEN_INVALID", "The reset token is invalid.", HttpStatus.BAD_REQUEST),
    ACTIVITY_TYPE_ALREADY_EXISTS("ACTIVITY_TYPE_ALREADY_EXISTS", "Activity type '%s' already exists.", HttpStatus.CONFLICT),
    ACTIVITY_TYPE_NOT_FOUND("ACTIVITY_TYPE_NOT_FOUND", "Activity type with id %s not found.", HttpStatus.NOT_FOUND),
    RESOURCE_POOL_NOT_FOUND("RESOURCE_POOL_NOT_FOUND", "Resource pool of type '%s' not found.", HttpStatus.NOT_FOUND),
    COURSE_NOT_FOUND("COURSE_NOT_FOUND", "Course with id %s not found.", HttpStatus.NOT_FOUND),
    COURSE_NOT_OWNED("COURSE_NOT_OWNED", "You do not own this course.", HttpStatus.FORBIDDEN),
    COURSE_ALREADY_ALLOCATED("COURSE_ALREADY_ALLOCATED", "Resources have already been allocated for this course.", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_POOL_RESOURCES("INSUFFICIENT_POOL_RESOURCES", "Not enough available %s resources in the university pool.", HttpStatus.BAD_REQUEST),
    MATERIAL_NOT_FOUND("MATERIAL_NOT_FOUND", "Material with id %s not found.", HttpStatus.NOT_FOUND),
    FILE_NOT_FOUND("FILE_NOT_FOUND", "The requested file could not be found on the server.", HttpStatus.NOT_FOUND),
    RESOURCE_REQUEST_NOT_FOUND("RESOURCE_REQUEST_NOT_FOUND", "Resource request with id %s not found.", HttpStatus.NOT_FOUND),
    RESOURCE_REQUEST_NOT_PENDING("RESOURCE_REQUEST_NOT_PENDING", "Resource request is not in PENDING status.", HttpStatus.BAD_REQUEST),
    EXCEEDS_PROFESSOR_BUFFER("EXCEEDS_PROFESSOR_BUFFER", "Request exceeds remaining professor buffer. Forward to admin if you wish to approve it.", HttpStatus.BAD_REQUEST),
    FILE_UPLOAD_FAILED("FILE_UPLOAD_FAILED", "Failed to store uploaded file.", HttpStatus.INTERNAL_SERVER_ERROR),
    ALREADY_ENROLLED("ALREADY_ENROLLED", "You are already enrolled in this course.", HttpStatus.CONFLICT),
    COURSE_NOT_ACTIVE("COURSE_NOT_ACTIVE", "This course is not accepting enrollments.", HttpStatus.BAD_REQUEST),
    COURSE_FULL("COURSE_FULL", "This course has no available spots.", HttpStatus.BAD_REQUEST),
    NOT_ENROLLED("NOT_ENROLLED", "You are not enrolled in this course.", HttpStatus.FORBIDDEN),
    INSUFFICIENT_TOKEN_BALANCE("INSUFFICIENT_TOKEN_BALANCE", "Insufficient token balance for this operation.", HttpStatus.BAD_REQUEST),
    ACTIVITY_TYPE_INACTIVE("ACTIVITY_TYPE_INACTIVE", "Activity type '%s' is not active.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public String formatMessage(Object... args) {
        long expectedArgs = message.chars().filter(c -> c == '%').count();
        if (args.length < expectedArgs) {
            throw new IllegalArgumentException(
                    String.format("ErrorCode '%s' expects %d argument(s), but %d were provided.", name(), expectedArgs, args.length)
            );
        }
        return String.format(message, args);
    }
}
