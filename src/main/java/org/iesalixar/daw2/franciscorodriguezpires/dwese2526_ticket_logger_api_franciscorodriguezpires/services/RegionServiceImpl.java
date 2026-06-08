package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.services;

import jakarta.transaction.Transactional;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.dtos.RegionUpdateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.entities.Region;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.mappers.RegionMapper;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.repositories.RegionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class RegionServiceImpl implements RegionService{

    @Autowired
    private RegionRepository regionRepository;

    @Override
    public Page<RegionDTO> list(Pageable pageable) {
        return regionRepository.findAll(pageable).map(RegionMapper::toDTO);
    }

    @Override
    public RegionUpdateDTO getForEdit(Long id) {
        Region region = regionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("region", "id", id));

        return RegionMapper.toUpdateDTO(region);
    }

    /**
     * Crea una nueva región.
     * * @param dto datos del formulario de creación
     * @throws DuplicateResourceException si ya existe una región con el mismo código
     */
    @Override
    public RegionDTO create(RegionCreateDTO dto) {
        if (regionRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }

        Region region = RegionMapper.toEntity(dto);

        region = regionRepository.save(region);
        return RegionMapper.toDTO(region);
    }



    @Override
    public RegionDTO update(RegionUpdateDTO dto) {

        if (regionRepository.existsByCodeAndIdNot(dto.getCode(), dto.getId())) {
            throw new DuplicateResourceException("region", "code", dto.getCode());
        }

        Region region = regionRepository.findById(dto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("region", "id", dto.getId()));

        RegionMapper.copyToExistingEntity(dto, region);
        region =regionRepository.save(region);
        return RegionMapper.toDTO(region);
    }

    @Override
    public void delete(Long id) {

        if (!regionRepository.existsById(id)) {
            throw new ResourceNotFoundException("region", "id", id);
        }

        regionRepository.deleteById(id);
    }

    @Override
    public RegionDetailDTO getDetail(Long id) {
        Region region = regionRepository.findByIdWithProvinces(id)
                .orElseThrow(() -> new ResourceNotFoundException("region", "id", id));
        return RegionMapper.toDetailDTO(region);
    }
}
