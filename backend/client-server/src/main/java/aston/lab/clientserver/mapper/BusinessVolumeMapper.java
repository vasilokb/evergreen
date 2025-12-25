package aston.lab.clientserver.mapper;

import aston.lab.clientserver.data.model.BusinessVolume;
import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BusinessVolumeMapper {

    List<BusinessVolumeResponseDto> toListDto(List<BusinessVolume> businessVolumes);

}
