package aston.lab.clientserver.service.impl;

import aston.lab.clientserver.data.model.BusinessVolume;
import aston.lab.clientserver.data.repository.BusinessVolumeRepository;
import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.mapper.BusinessVolumeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BusinessVolumeServiceImplTest {

    private static final String SMALL_VOLUME_BUSINESS_NAME = "Малый бизнес";
    private static final String MIDDLE_VOLUME_BUSINESS_NAME = "Средний бизнес";
    private static final String LARGE_VOLUME_BUSINESS_NAME = "Крупный бизнес";

    private final BusinessVolumeRepository businessVolumeRepositoryMock = Mockito.mock();
    private final BusinessVolumeMapper businessVolumeMapperMock = Mockito.mock();
    @InjectMocks
    private BusinessVolumeServiceImpl businessVolumeServiceImpl;

    List<BusinessVolume> businessVolumeList;
    List<BusinessVolumeResponseDto> businessVolumeResponseDtoList;

    @BeforeEach
    void setUp() {

        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();
        UUID uuid3 = UUID.randomUUID();

        BusinessVolume businessVolume1 = new BusinessVolume(uuid1, SMALL_VOLUME_BUSINESS_NAME);
        BusinessVolume businessVolume2 = new BusinessVolume(uuid2, MIDDLE_VOLUME_BUSINESS_NAME);
        BusinessVolume businessVolume3 = new BusinessVolume(uuid3, LARGE_VOLUME_BUSINESS_NAME);

        businessVolumeList = Arrays.asList(businessVolume1, businessVolume2, businessVolume3);

        BusinessVolumeResponseDto businessVolumeResponseDto1
                = new BusinessVolumeResponseDto(uuid1, SMALL_VOLUME_BUSINESS_NAME);
        BusinessVolumeResponseDto businessVolumeResponseDto2
                = new BusinessVolumeResponseDto(uuid2, MIDDLE_VOLUME_BUSINESS_NAME);
        BusinessVolumeResponseDto businessVolumeResponseDto3
                = new BusinessVolumeResponseDto(uuid3, LARGE_VOLUME_BUSINESS_NAME);

        businessVolumeResponseDtoList = Arrays.asList(
                businessVolumeResponseDto1,
                businessVolumeResponseDto2,
                businessVolumeResponseDto3
        );

    }

    @Test
    @DisplayName("Проверяет получение списка business_volume из базы данных")
    void testGetAllBusinessVolumeFromDB_whenCorrect_success() {

        // when
        when(businessVolumeRepositoryMock.findAll()).thenReturn(businessVolumeList);
        when(businessVolumeMapperMock.toListDto(businessVolumeList)).thenReturn(businessVolumeResponseDtoList);
        List<BusinessVolumeResponseDto> actual = businessVolumeServiceImpl.getAllBusinessVolumes();

        // than
        assertEquals(businessVolumeResponseDtoList, actual);

        verify(businessVolumeRepositoryMock, times(1)).findAll();
        verify(businessVolumeMapperMock, times(1)).toListDto(businessVolumeList);

    }

    @Test
    @DisplayName("Вызывает BusinessVolumeNotFoundException, если список business_volume пуст")
    void testGetAllBusinessVolumeFromDB_whenDBEmpty_fail() {

        // when
        when(businessVolumeMapperMock.toListDto(businessVolumeList)).thenReturn(List.of());

        // than
        assertThrows(ResourceNotFoundException.class, () -> businessVolumeServiceImpl.getAllBusinessVolumes());

    }

}
