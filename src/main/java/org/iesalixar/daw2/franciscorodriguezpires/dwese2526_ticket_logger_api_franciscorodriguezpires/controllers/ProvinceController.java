package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceUpdateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services.ProvinceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/provinces")
public class ProvinceController {

    private static final Logger logger = LoggerFactory.getLogger(ProvinceController.class);

    @Autowired
    private ProvinceService provinceService ;

    // ===========================================================
    // LISTADO
    // ===========================================================
    @GetMapping
    public ResponseEntity<Page<ProvinceDTO>> getProvinces(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {

        logger.info("Listando provincias page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        Page<ProvinceDTO> page = provinceService.list(pageable);

        logger.info("Se han cargado {} provincias en la página {}.",
                page.getNumberOfElements(), page.getNumber());

        return ResponseEntity.ok(page);
    }

    // ===========================================================
    // DETALLE
    // ===========================================================
    @GetMapping("/{id}")
    public ResponseEntity<ProvinceDetailDTO> getProvinceById(@PathVariable Long id) {

        logger.info("Mostrando detalle (REST) de la provincia con ID {}", id);

        ProvinceDetailDTO provinceDTO = provinceService.getDetail(id);

        return ResponseEntity.ok(provinceDTO);
    }

    // ===========================================================
    // CREAR
    // ===========================================================
    @PostMapping
    public ResponseEntity<ProvinceDTO> createProvince(@Valid @RequestBody ProvinceCreateDTO provinceDTO) {
        logger.info("Creando provincia con código {}", provinceDTO.getCode());

        ProvinceDTO created = provinceService.create(provinceDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // ===========================================================
    // ACTUALIZAR
    // ===========================================================
    @PutMapping("/{id}")
    public ResponseEntity<ProvinceDTO> updateProvince(@PathVariable Long id,
                                                      @Valid @RequestBody ProvinceUpdateDTO provinceDTO) {

        logger.info("Actualizando provincia con ID {} (REST)", id);

        provinceDTO.setId(id);

        ProvinceDTO updated = provinceService.update(provinceDTO);

        logger.info("Provincia con ID {} actualizada con éxito.", id);

        return ResponseEntity.ok(updated);
    }

    // ===========================================================
    // ELIMINAR
    // ===========================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProvince(@PathVariable Long id) {

        logger.info("Eliminando provincia (REST) con ID {}", id);

        provinceService.delete(id);

        logger.info("Provincia con ID {} eliminada con éxito.", id);

        return ResponseEntity.noContent().build();
    }
}
