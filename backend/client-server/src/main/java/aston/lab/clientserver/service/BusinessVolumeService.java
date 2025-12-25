package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import java.util.List;

public interface BusinessVolumeService {

    List<BusinessVolumeResponseDto> getAllBusinessVolumes();

}
