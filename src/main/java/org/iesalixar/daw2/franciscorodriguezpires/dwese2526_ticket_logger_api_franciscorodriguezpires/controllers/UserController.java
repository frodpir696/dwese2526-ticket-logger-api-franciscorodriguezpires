package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.*;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.entities.User;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.mappers.UserMapper;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.repositories.RoleRepository;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;

@Controller
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserRepository userDAO;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // --------------------------
    // Listado de usuarios (con paginación)
    // --------------------------
    @GetMapping
    public String listUsers(
            @PageableDefault(size = 10, sort = "email", direction = Sort.Direction.ASC) Pageable pageable,
            Model model) {

        logger.info("Listando usuarios page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {
            // Obtener la lista de usuarios paginada
            Page<UserDTO> usersPage = userDAO.findAll(pageable).map(UserMapper::toDTO);

            logger.info("Se han cargado {} usuarios en la página {}.",
                    usersPage.getNumberOfElements(), usersPage.getNumber());

            // Pasar la información de la paginación a la vista
            model.addAttribute("page", usersPage);

            // Para mantener el parámetro de ordenación en los enlaces de la vista (sort=campo,asc|desc)
            String sortParam = "email,asc"; // Por defecto, ordenar por email ascendente
            if (usersPage.getSort().isSorted()) {
                Sort.Order order = usersPage.getSort().iterator().next();
                sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
            }

            model.addAttribute("sortParam", sortParam);

        } catch (Exception e) {
            logger.error("Error al listar usuarios: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Error al listar los usuarios.");
        }

        return "views/user/user-list";
    }

    // --------------------------
    // Formulario de nuevo usuario
    // --------------------------
    @GetMapping("/new")
    public String showNewForm(Model model) {
        logger.info("Mostrando formulario para crear usuario...");
        model.addAttribute("user", new UserCreateDTO());
        model.addAttribute("allRoles", roleRepository.findAll());
        model.addAttribute("formAction", "/users/insert");
        return "views/user/user-form";
    }

    // --------------------------
    // Insertar nuevo usuario
    // --------------------------
    @PostMapping("/insert")
    public String insertUser(@Valid @ModelAttribute("user") UserCreateDTO dto,
                             BindingResult result,
                             RedirectAttributes redirectAttributes,
                             Locale locale,
                             Model model) {
        logger.info("Insertando nuevo usuario: {}", dto.getEmail());

        if (result.hasErrors()) {
            model.addAttribute("allRoles", roleRepository.findAll());
            model.addAttribute("formAction", "/users/insert");
            return "views/user/user-form";
        }

        try {
            if (userDAO.existsByEmail(dto.getEmail())) {
                String errorMessage = messageSource.getMessage(
                        "msg.user-controller.insert.emailExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/users/new";
            }

            var roles = new HashSet<>(roleRepository.findByIdIn(dto.getRoleIds()));

            User user = UserMapper.toEntity(dto, roles);
            user.setPasswordHash(passwordEncoder.encode("ChangeMe123!"));
            userDAO.save(user);
            logger.info("Usuario {} insertado con éxito.", dto.getEmail());
        } catch (Exception e) {
            logger.error("Error al insertar usuario {}: {}", dto.getEmail(), e.getMessage());
            String errorMessage = messageSource.getMessage(
                    "msg.user-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }

        return "redirect:/users";
    }

    // --------------------------
    // Formulario de edición
    // --------------------------
    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model) {
        logger.info("Mostrando formulario de edición para ID {}", id);
        try {
            Optional<User> userOpt = userDAO.findById(id);
            if (userOpt.isEmpty()) {
                model.addAttribute("errorMessage", "Usuario no encontrado");
                return "redirect:/users";
            }
            User user = userOpt.get();
            UserUpdateDTO dto = UserMapper.toUpdateDTO(user);
            model.addAttribute("user", dto);
            model.addAttribute("allRoles", roleRepository.findAll());
            model.addAttribute("formAction", "/users/update");
        } catch (Exception e) {
            logger.error("Error al obtener usuario ID {}: {}", id, e.getMessage());
            model.addAttribute("errorMessage", "Error al obtener usuario");
            return "redirect:/users";
        }
        return "views/user/user-form";
    }

    // --------------------------
    // Actualizar usuario
    // --------------------------
    @PostMapping("/update")
    public String updateUser(@Valid @ModelAttribute("user") UserUpdateDTO dto,
                             BindingResult result,
                             RedirectAttributes redirectAttributes,
                             Locale locale,
                             Model model) {
        logger.info("Actualizando usuario ID {}", dto.getId());

        if (result.hasErrors()) {
            model.addAttribute("allRoles", roleRepository.findAll());
            model.addAttribute("formAction", "/users/update");
            return "views/user/user-form";
        }

        try {
            if (userDAO.existsByEmailAndIdNot(dto.getEmail(), dto.getId())) {
                String errorMessage = messageSource.getMessage(
                        "msg.user-controller.update.emailExist", null, locale);
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/users/edit?id=" + dto.getId();
            }

            Optional<User> existingUserOpt = userDAO.findById(dto.getId());
            if (existingUserOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Usuario no encontrado");
                return "redirect:/users";
            }

            User existingUser = existingUserOpt.get();
            var roles = new HashSet<>(roleRepository.findByIdIn(dto.getRoleIds()));

            UserMapper.copyToExistingEntity(dto, existingUser, roles);
            userDAO.save(existingUser);
            logger.info("Usuario ID {} actualizado con éxito.", dto.getId());
        } catch (Exception e) {
            logger.error("Error al actualizar usuario ID {}: {}", dto.getId(), e.getMessage());
            String errorMessage = messageSource.getMessage(
                    "msg.user-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        }

        return "redirect:/users";
    }

    // --------------------------
    // Eliminar usuario
    // --------------------------
    @PostMapping("/delete")
    public String deleteUser(@RequestParam("id") Long id,
                             RedirectAttributes redirectAttributes) {
        logger.info("Eliminando usuario ID {}", id);
        try {
            userDAO.deleteById(id);
            logger.info("Usuario ID {} eliminado.", id);
        } catch (Exception e) {
            logger.error("Error al eliminar usuario ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage("msg.user-controller.delete.error", null, Locale.getDefault()));
        }
        return "redirect:/users";
    }

    // --------------------------
    // Vista de detalle
    // --------------------------
    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.info("Mostrando detalle del usuario con ID {}", id);

        try {
            Optional<User> userOpt = userDAO.findById(id);

            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Usuario no encontrado");
                return "redirect:/users";
            }

            User user = userOpt.get();
            UserDetailDTO dto = UserMapper.toDetailDTO(user);
            model.addAttribute("user", dto);

        } catch (Exception e) {
            logger.error("Error al obtener detalle del usuario ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Error cargando detalle del usuario");
            return "redirect:/users";
        }

        return "views/user/user-detail";
    }
}
