package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions;

import lombok.Getter;

@Getter
public class DuplicateResourceException extends RuntimeException {

    /**
     * Nombre del recurso/entidad en el que se ha detectado el duplicado
     * (por ejemplo: "region", "province", "user").
     */
    private final String resource;

    /**
     * Campo que debería ser único y ha provocado el conflicto por duplicidad
     * (por ejemplo: "code", "email").
     */
    private final String field;

    /**
     * Valor concreto que está duplicado (por ejemplo: "AND", "admin@site.com").
     */
    private final Object value;

    /**
     * Construye una excepción indicando el recurso y el campo cuyo valor ya existe.
     *
     * @param resource nombre del recurso/entidad donde se detecta el duplicado (ej. "region").
     * @param field    nombre del campo duplicado (ej. "code").
     * @param value    valor que ya existe para ese campo (ej. "AND").
     */
    public DuplicateResourceException(String resource, String field, Object value) {
        super("Duplicate " + resource + " (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }

}

