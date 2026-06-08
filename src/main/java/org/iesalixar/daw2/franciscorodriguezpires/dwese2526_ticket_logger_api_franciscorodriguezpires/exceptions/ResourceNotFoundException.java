package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Nombre del recurso/entidad que no se ha encontrado
     * (por ejemplo: "region", "province", "user").
     */
    private final String resource;

    /**
     * Campo utilizado en la búsqueda que ha provocado el "no encontrado"
     * (por ejemplo: "id", "code", "email").
     */
    private final String field;

    /**
     * Valor concreto del campo con el que se intentó localizar el recurso
     * (por ejemplo: 5, "AND", "a@b.com").
     */
    private final Object value;

    /**
     * Construye una excepción indicando el recurso y el criterio de búsqueda
     * que no ha devuelto resultados.
     *
     * @param resource nombre del recurso/entidad (ej. "region")
     * @param field    nombre del campo usado como criterio de búsqueda (ej. "id")
     * @param value    valor del campo usado en la búsqueda (ej. 5)
     */
    public ResourceNotFoundException(String resource, String field, Object value) {
        super(resource + " not found (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }

}

