package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions;


import jakarta.servlet.http.HttpServletRequest;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ApiErrorDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.nio.file.AccessDeniedException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para la API.
 * Convierte excepciones de negocio/validación en respuestas HTTP con un ApiErrorDTO homogéneo.
 */
@RestControllerAdvice
public class ApiExceptionHandler {


    /**
     * Recurso no encontrado -> 404 Not Found.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {


        ApiErrorDTO body = ApiErrorDTO.withContext(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                req.getRequestURI(),
                ex.getResource(),
                ex.getField(),
                ex.getValue()
        );


        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }


    /**
     * Duplicidad (campo único) -> 409 Conflict.
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiErrorDTO> handleDuplicate(DuplicateResourceException ex, HttpServletRequest req) {


        ApiErrorDTO body = ApiErrorDTO.withContext(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                req.getRequestURI(),
                ex.getResource(),
                ex.getField(),
                ex.getValue()
        );


        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }


    /**
     * Fichero inválido -> 400 Bad Request.
     */
    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<ApiErrorDTO> handleInvalidFile(InvalidFileException ex, HttpServletRequest req) {


        ApiErrorDTO body = ApiErrorDTO.withContext(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                req.getRequestURI(),
                ex.getResource(),
                ex.getField(),
                ex.getValue()
        );


        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }


    /**
     * Errores de validación de @Valid -> 400 Bad Request con errores por campo.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {


        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fe.getField(), fe.getDefaultMessage());
        }


        // ApiErrorDTO.validation ya fija el 400 y el texto estándar
        ApiErrorDTO body = ApiErrorDTO.validation(req.getRequestURI(), fieldErrors);


        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }


    /**
     * JSON mal formado o tipos incompatibles -> 400 Bad Request.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorDTO> handleBadJson(HttpMessageNotReadableException ex, HttpServletRequest req) {


        ApiErrorDTO body = ApiErrorDTO.basic(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "JSON inválido o mal formado",
                req.getRequestURI()
        );


        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }


    /**
     * Cualquier error no controlado -> 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleGeneric(Exception ex, HttpServletRequest req) {


        ApiErrorDTO body = ApiErrorDTO.basic(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "Error interno al procesar la solicitud",
                req.getRequestURI()
        );


        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    /**
     * Credenciales inválidas / fallo de autenticación -> 401 Unauthorized.
     */
    @ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
    public ResponseEntity<ApiErrorDTO> handleAuth(AuthenticationException ex, HttpServletRequest req) {


        ApiErrorDTO body = ApiErrorDTO.basic(
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                "Credenciales inválidas",
                req.getRequestURI()
        );


        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }


    /**
     * Acceso denegado -> 403 Forbidden.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorDTO> handleAccessDenied(AccessDeniedException ex, HttpServletRequest req) {


        ApiErrorDTO body = ApiErrorDTO.basic(
                HttpStatus.FORBIDDEN.value(),
                HttpStatus.FORBIDDEN.getReasonPhrase(),
                "No tienes permisos para acceder a este recurso",
                req.getRequestURI()
        );


        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

}
