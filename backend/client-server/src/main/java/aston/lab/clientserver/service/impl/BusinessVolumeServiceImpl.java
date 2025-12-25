package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.repository.BusinessVolumeRepository;
import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.mapper.BusinessVolumeMapper;
import aston.lab.clientserver.service.BusinessVolumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BusinessVolumeServiceImpl implements BusinessVolumeService {

    private final BusinessVolumeRepository businessVolumeRepository;
    private final BusinessVolumeMapper businessVolumeMapper;

    @Autowired
    public BusinessVolumeServiceImpl(
            BusinessVolumeRepository businessVolumeRepository,
            BusinessVolumeMapper businessVolumeMapper) {
        this.businessVolumeRepository = businessVolumeRepository;
        this.businessVolumeMapper = businessVolumeMapper;
    }

    @Override
    public List<BusinessVolumeResponseDto> getAllBusinessVolumes() {
        List<BusinessVolumeResponseDto> businessVolumeResponseDtoList
                = businessVolumeMapper.toListDto(businessVolumeRepository.findAll());
        if (businessVolumeResponseDtoList.isEmpty()) {
            throw new ResourceNotFoundException("Информация не найдена");
        }
        return businessVolumeResponseDtoList;
    }

}
