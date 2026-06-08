package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.UserProfileDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.UserProfilePatchDTO;
import org.springframework.web.multipart.MultipartFile;

public interface UserProfileServices {

    UserProfileDTO getFormByEmail(String email);

    void updateProfile(String email, UserProfilePatchDTO patchDto, MultipartFile profileImageFile);
}
