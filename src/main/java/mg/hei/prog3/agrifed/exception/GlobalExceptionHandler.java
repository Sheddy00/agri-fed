package mg.hei.prog3.agrifed.exception;

import mg.hei.prog3.agrifed.dto.ErrorRest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorRest> handleNotFound(NotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorRest> handleBadRequest(BadRequestException e) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorRest> handleConflict(ConflictException e) {
        return build(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRest> handleOther(Exception e) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                e.getClass().getSimpleName() + " : " + e.getMessage());
    }

    private ResponseEntity<ErrorRest> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorRest(status.value(), status.getReasonPhrase(), message, Instant.now()));
    }
}
