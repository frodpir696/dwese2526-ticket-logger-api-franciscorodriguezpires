package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.UserProfileFormDTO;
import org.springframework.web.multipart.MultipartFile;

public interface UserProfileServices {

    UserProfileFormDTO getFormByEmail(String email);

    void updateProfile(String email, UserProfileFormDTO profileDto, MultipartFile profileImageFile);
}
