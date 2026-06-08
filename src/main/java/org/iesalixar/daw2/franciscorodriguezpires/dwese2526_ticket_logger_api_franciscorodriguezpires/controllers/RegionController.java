package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionUpdateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services.RegionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/regions")
public class RegionController {

    private static final Logger logger = LoggerFactory.getLogger(RegionController.class);

    @Autowired
    private RegionService regionService;

    @Autowired
    private MessageSource messageSource;

    /**
     * Lista paginada de regiones en JSON usando el Pageable estándar de Spring Data.
     * * Ejemplos:
     * GET /api/regions?page=0&size=10&sort=name,asc
     * GET /api/regions?sort=name,desc
     */
    @Operation(summary = "Obtener todas las regiones", description = "Devuelve una lista de todas las regiones " +
            "disponibles en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de regiones recuperada exitosamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = RegionDTO.class)))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<Page<RegionDTO>> getRegions(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {

        logger.info("Listando regiones (REST) page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        // Si aquí salta una excepción, la convertirá el @RestControllerAdvice a un HTTP status adecuado
        Page<RegionDTO> page = regionService.list(pageable);

        logger.info("Se han cargado {} regiones en la página {}.",
                page.getNumberOfElements(), page.getNumber());

        return ResponseEntity.ok(page);
    }

    /**
     * Devuelve el detalle de una región por ID (incluyendo provincias asociadas) en JSON.
     * * Ejemplo:
     * GET /api/regions/10
     */
    @Operation(summary = "Obtener una región por ID", description = "Recupera una región " +
            "específica según su identificador único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Región encontrada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RegionDTO.class))),
            @ApiResponse(responseCode = "404", description = "Región no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RegionDetailDTO> getRegionById(@PathVariable Long id) {

        logger.info("Mostrando detalle (REST) de la región con ID {}", id);

        // Si no existe, el service lanzará ResourceNotFoundException -> 404 (vía @RestControllerAdvice)
        RegionDetailDTO regionDTO = regionService.getDetail(id);

        return ResponseEntity.ok(regionDTO);
    }

    /**
     * Crea una nueva región.
     * <p>
     * Entrada: JSON (RegionCreateDTO). Salida: 201 Created + Location + RegionDTO.
     * </p>
     */
    @Operation(summary = "Crear una nueva región", description = "Permite registrar una nueva región en la base de datos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Región creada exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RegionDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos proporcionados"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ResponseEntity<RegionDTO> createRegion(@Valid @RequestBody RegionCreateDTO dto) {

        // 1) Delegamos la creación al servicio (incluye reglas de negocio: código único, etc.)
        RegionDTO created = regionService.create(dto);

        // 2) Construimos la cabecera Location con la URL del recurso recién creado: /api/regions/{id}
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        // 3) Respondemos con 201 Created + Location + body con el DTO creado
        return ResponseEntity.created(location).body(created);
    }


    /**
     * Actualiza una región existente.
     * * Entrada: JSON (RegionUpdateDTO). Salida: 200 OK + RegionDTO (actualizada).
     * * Errores (vía @RestControllerAdvice):
     * - 400 Bad Request: validación DTO
     * - 404 Not Found: región no existe
     * - 409 Conflict: código duplicado
     * - 500 Internal Server Error: error inesperado
     */
    @Operation(summary = "Actualizar una región", description = "Permite actualizar los datos de una región existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Región actualizada exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RegionDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ResponseEntity<RegionDTO> updateRegion(@PathVariable Long id,
                                                  @Valid @RequestBody RegionUpdateDTO dto) {

        logger.info("Actualizando región con ID {} (REST)", id);

        // Buena práctica: asegurar consistencia entre path y body
        dto.setId(id);

        RegionDTO updated = regionService.update(dto);

        logger.info("Región con ID {} actualizada con éxito.", id);

        return ResponseEntity.ok(updated);
    }


    //@PreAuthorize("hasRole('ADMIN')")
    /**
     * Elimina una región por ID.
     * <p>
     * REST: DELETE /api/regions/{id}
     * - 204 No Content si se elimina correctamente
     * - 404 Not Found si no existe (ResourceNotFoundException)
     * - 500 Internal Server Error si ocurre un error inesperado
     * </p>
     */
    @Operation(summary = "Eliminar una región", description = "Permite eliminar una región específica de la base de datos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Región eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Región no encontrada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
// @PreAuthorize("hasRole('ADMIN')") //Comentado hasta que se habilite la seguridad
    public ResponseEntity<Void> deleteRegion(@PathVariable Long id) {

        logger.info("Eliminando región (REST) con ID {}", id);

        // 1) Delegamos en el servicio:
        //      - si existe: elimina
        //      - si no existe: lanza ResourceNotFoundException (se convertirá a 404 en el @RestControllerAdvice)
        regionService.delete(id);

        logger.info("Región con ID {} eliminada con éxito.", id);

        // 2) En REST, lo habitual en un DELETE correcto es 204 No Content (sin body)
        return ResponseEntity.noContent().build();
    }

}
