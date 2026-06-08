package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.ProvinceUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProvinceService {

    Page<ProvinceDTO> list(Pageable pageable);
    ProvinceUpdateDTO getForEdit(Long id);
    ProvinceDTO create(ProvinceCreateDTO dto);
    ProvinceDTO update(ProvinceUpdateDTO dto);
    void delete(Long id);
    ProvinceDetailDTO getDetail(Long id);
}
