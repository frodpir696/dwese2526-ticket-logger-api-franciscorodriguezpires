package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions;

import lombok.Getter;

@Getter
public class InvalidFileException extends RuntimeException {

    /**
     * Recurso/funcionalidad afectada por el fichero (por ejemplo: "userProfile", "attachment", "ticket").
     * Mantener este dato ayuda a homogeneizar el manejo de errores entre dominios.
     */
    private final String resource;

    /**
     * Nombre del campo del formulario asociado al fichero (por ejemplo: "profileImageFile").
     */
    private final String field;

    /**
     * Valor o detalle relevante asociado al error (por ejemplo: "image/png", "3.2MB", "empty").
     * Puede ser {@code null} si no aplica.
     */
    private final Object value;

    /**
     * Construye la excepción indicando el contexto (recurso/campo/valor) del fichero inválido.
     *
     * @param resource nombre del recurso/funcionalidad (ej. "userProfile").
     * @param field nombre del campo del formulario (ej. "profileImageFile").
     * @param value valor/detalle asociado al error (ej. "image/png" o "application/pdf").
     */
    public InvalidFileException(String resource, String field, Object value) {
        super("Invalid file for " + resource + " (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }

    /**
     * Construye la excepción permitiendo añadir un detalle adicional en el mensaje.
     * Útil para fallos de guardado en disco, permisos, rutas inválidas, etc.
     *
     * @param resource nombre del recurso/funcionalidad (ej. "userProfile").
     * @param field nombre del campo del formulario (ej. "profileImageFile").
     * @param value valor/detalle asociado al error (ej. "image/png").
     * @param detail detalle adicional legible (ej. "File too Large").
     */
    public InvalidFileException(String resource, String field, Object value, String detail) {
        super("Invalid file for " + resource + " (" + field + "=" + value + "): " + detail);
        this.resource = resource;
        this.field = field;
        this.value = value;
    }
}
