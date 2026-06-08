package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.UserProfileFormDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions.InvalidFileException;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services.UserProfileServices;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Locale;

/**
 * Controlador para la funcionalidad de perfil de usuario ("Mi perfil").
 *
 * No es un CRUD clásico, sino un único formulario que permite crear o
 * actualizar el perfil del usuario.
 */
@Controller
@RequestMapping("/profile")
public class UserProfileController {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private UserProfileServices userProfileServices;


    /**
     * Muestra el formulario de perfil para el usuario indicado.
     * Si el perfil no existe, se mostrarán los campos vacíos (alta).
     * Si existe, se precargarán los datos (edición).
     *
     * @param model  Modelo para pasar datos a la vista.
     * @param locale Locale actual para mensajes traducidos.
     * @return Plantilla Thymeleaf del formulario de perfil.
     */
    @GetMapping("/edit")
    public String showProfileForm(Model model, Locale locale, Principal principal) {
        String email = principal.getName();
        logger.info("Mostrando formulario de perfil para el usuario fijo {}", email);

        try {
            UserProfileFormDTO formDTO = userProfileServices.getFormByEmail(email);
            model.addAttribute("userProfileForm", formDTO);
            return "views/user-profile/user-profile-form";
        } catch (ResourceNotFoundException ex) {
            logger.warn("no se encontró el usuario para cargar el perfil: {}", ex.getMessage());
            String errorMessage = messageSource.getMessage("msg.user-controller.edit.notfound", null, locale);
            model.addAttribute("errorMessage", errorMessage);
            return "views/user-profile/user-profile-form";
        } catch (Exception ex) {
            logger.error("Error inesperado cargando el formulario de perfil: {}", ex.getMessage(), ex);
            String errorMessage = messageSource.getMessage("msg.userProfile.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
            return "views/user-profile/user-profile-form";
        }
    }

    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("userProfileForm") UserProfileFormDTO profileDto,
                                BindingResult result,
                                @RequestParam(value = "profileImageFile", required = false) MultipartFile profileImageFile,
                                Model model,
                                RedirectAttributes redirectAttributes,
                                Locale locale,
                                Principal principal) {

            String email = principal.getName();
            logger.info("Actualizando perfil para email={}", email);

            // 1) Si hay errores de Bean Validation, volvemos a la vista (sin redirect)
            if (result.hasErrors()) {
                logger.warn("Errores de validación en el formulario de perfil para email={}", email);
                model.addAttribute("userProfileForm", profileDto);
                return "views/user-profile/user-profile-form";
            }

            try {
                // 2) Delegar lógica de negocio en el service
                userProfileServices.updateProfile(email, profileDto, profileImageFile);

                // 3) Mensaje de éxito
                String successMessage = messageSource.getMessage("msg.userProfile.success", null, locale);
                redirectAttributes.addFlashAttribute("successMessage", successMessage);

            } catch (ResourceNotFoundException ex) {
                logger.warn("No se pudo actualizar el perfil porque falta un recurso: {}",
                        ex.getMessage());
                String errorMessage = messageSource.getMessage(
                        "msg.user-controller.edit.notfound", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);

            } catch (InvalidFileException ex) {
                logger.warn("Imagen de perfil inválida: {}", ex.getMessage());
                // Puedes reutilizar tus keys existentes o crear una genérica.
                // Aquí pongo una genérica para no duplicar lógica de tipo/tamaño en el controller.
                String errorMessage = messageSource.getMessage(
                        "msg.userProfile.image.invalid", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);

            } catch (Exception ex) {
                logger.error("Error inesperado actualizando el perfil: {}", ex.getMessage(), ex);
                String errorMessage = messageSource.getMessage(
                        "msg.userProfile.error", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            }

            // 4) Redirect siempre al formulario (patrón PRG)
            return "redirect:/profile/edit";
    }

}
