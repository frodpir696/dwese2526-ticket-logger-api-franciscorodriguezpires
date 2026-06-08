package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.UserProfileDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.UserProfilePatchDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services.UserProfileServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

/**
 * Controlador para la funcionalidad de perfil de usuario ("Mi perfil") adaptado a API REST.
 */
@RestController
@RequestMapping("/api/profile")
@Validated
public class UserProfileController {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    @Autowired
    private UserProfileServices userProfileServices;

    /**
     * Paso 2 y 3 (del controlador): Obtener los datos del perfil actual.
     * En lugar de pintar un formulario, mandamos el JSON con los datos actuales.
     */
    @GetMapping
    public ResponseEntity<UserProfileDTO> getMyProfile(Principal principal) {
        String email = principal.getName();
        logger.info("Obteniendo perfil para email={}", email);

        // Buscas el perfil usando el email del usuario autenticado
        UserProfileDTO profileDto = userProfileServices.getFormByEmail(email);

        // Devolvemos el DTO con un estado HTTP 200 OK
        return ResponseEntity.ok(profileDto);
    }

    /**
     * Paso 4: Método de actualización parcial cambiado a PATCH.
     * * - @PatchMapping: Especifica que es una actualización parcial.
     * - consumes = MediaType.MULTIPART_FORM_DATA_VALUE: Obligatorio para poder recibir la imagen binaria junto al texto.
     * - patchMyProfile: Es el nuevo nombre asignado al método.
     */
    @PatchMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserProfileDTO> patchMyProfile(
            Principal principal,
            @Valid @ModelAttribute UserProfilePatchDTO profilePatchDto,
            @RequestPart(value = "profileImageFile", required = false) MultipartFile profileImageFile
    ) {
        String email = principal.getName();
        logger.info("Actualizando parcialmente el perfil para email={}", email);

        userProfileServices.updateProfile(email, profilePatchDto, profileImageFile);
        UserProfileDTO updatedProfile = userProfileServices.getFormByEmail(email);

        return ResponseEntity.ok(updatedProfile);
    }
}
