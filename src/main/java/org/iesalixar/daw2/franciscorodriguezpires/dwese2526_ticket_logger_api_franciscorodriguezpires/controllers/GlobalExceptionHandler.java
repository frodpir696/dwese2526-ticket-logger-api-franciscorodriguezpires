package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.controllers;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// 1. Cambiamos @ControllerAdvice por @RestControllerAdvice para que devuelva JSON en lugar de buscar vistas HTML
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    // 2. Creamos el manejador específico para tu ResourceNotFoundException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request, Locale locale) {
        logger.warn("Recurso no encontrado: {}", ex.getMessage());

        // Traducimos el mensaje de error usando el messageSource si lo tienes en tus properties
        // O puedes poner ex.getMessage() directamente si prefieres usar el texto por defecto en inglés
        String errorMessage = messageSource.getMessage("error.resource.not_found", null, "Error interno al procesar la solicitud", locale);

        // Construimos el JSON estructurado con el mismo orden exacto que espera tu cliente/Postman
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.NOT_FOUND.value()); // Forzamos el código 404
        body.put("error", "Not Found");
        body.put("message", errorMessage);
        body.put("path", request.getDescription(false).replace("uri=", ""));

        // Mapeamos los campos personalizados que creaste en tu excepción
        body.put("resource", ex.getResource());
        body.put("field", ex.getField());
        body.put("value", ex.getValue());
        body.put("fieldErrors", null);

        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }
}