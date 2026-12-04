package mg.hei.prog3.agrifed.exception;

import mg.hei.prog3.agrifed.dto.ErrorRest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;

/**
 * Toutes les erreurs sortent au meme format JSON (ErrorRest). Les erreurs du client donnent un 4xx
 * explicite ; une erreur inattendue donne un 500 generique, sans detail interne (journalise cote serveur).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorRest> handleUnauthorized(UnauthorizedException e) {
        return build(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRest> handleUnreadable(HttpMessageNotReadableException e) {
        return build(HttpStatus.BAD_REQUEST,
                "Corps de requete illisible : JSON mal forme, type ou valeur d'enumeration invalide.");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorRest> handleMissingParameter(MissingServletRequestParameterException e) {
        return build(HttpStatus.BAD_REQUEST, "Le parametre " + e.getParameterName() + " est obligatoire.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorRest> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String expected = e.getRequiredType() == null ? "" : " (attendu : " + describe(e.getRequiredType()) + ")";
        return build(HttpStatus.BAD_REQUEST, "Valeur invalide pour le parametre " + e.getName() + expected + ".");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorRest> handleNoResource(NoResourceFoundException e) {
        return build(HttpStatus.NOT_FOUND, "Ressource introuvable : /" + e.getResourcePath());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorRest> handleMethod(HttpRequestMethodNotSupportedException e) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Methode " + e.getMethod() + " non supportee sur cette ressource.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorRest> handleMediaType(HttpMediaTypeNotSupportedException e) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Le corps de la requete doit etre en application/json.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorRest> handleIntegrity(DataIntegrityViolationException e) {
        log.warn("Contrainte d'integrite violee : {}", e.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT, "La requete viole une contrainte d'integrite (doublon ou reference invalide).");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRest> handleOther(Exception e) {
        log.error("Erreur inattendue", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur.");
    }

    private static String describe(Class<?> type) {
        if (type.isEnum()) {
            return String.join(", ", java.util.Arrays.stream(type.getEnumConstants()).map(Object::toString).toList());
        }
        return type == java.time.LocalDate.class ? "date AAAA-MM-JJ" : type.getSimpleName();
    }

    private ResponseEntity<ErrorRest> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorRest(status.value(), status.getReasonPhrase(), message, Instant.now()));
    }
}
