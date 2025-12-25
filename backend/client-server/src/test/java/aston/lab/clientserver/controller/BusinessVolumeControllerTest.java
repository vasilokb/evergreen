package aston.lab.clientserver.controller;

import aston.lab.clientserver.controller.impl.BusinessVolumeControllerImpl;
import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import aston.lab.clientserver.exception.ResourceNotFoundException;
import aston.lab.clientserver.exception.handler.GlobalExceptionHandler;
import aston.lab.clientserver.service.impl.BusinessVolumeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BusinessVolumeControllerTest {

    private static final String SMALL_VOLUME_BUSINESS_NAME = "Малый бизнес";
    private static final String MIDDLE_VOLUME_BUSINESS_NAME = "Средний бизнес";
    private static final String LARGE_VOLUME_BUSINESS_NAME = "Крупный бизнес";

    private MockMvc mockMvc;

    @Mock
    private BusinessVolumeServiceImpl businessVolumeServiceImpl;

    List<BusinessVolumeResponseDto> businessVolumeResponseDtoList;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new BusinessVolumeControllerImpl(businessVolumeServiceImpl))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        UUID uuid1 = UUID.randomUUID();
        UUID uuid2 = UUID.randomUUID();
        UUID uuid3 = UUID.randomUUID();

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
    @DisplayName("Проверка получения списка при имеющихся записях в business_volume и HttpStatus - OK")
    void testGetAllBusinessVolume_whenDataExist_success() throws Exception {

        // when
        when(businessVolumeServiceImpl.getAllBusinessVolumes()).thenReturn(businessVolumeResponseDtoList);

        // than
        mockMvc.perform(MockMvcRequestBuilders.get("/api/client/v1.0/clients/business-volume")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(businessVolumeResponseDtoList.get(0).id().toString()))
                .andExpect(jsonPath("$[0].category").value(businessVolumeResponseDtoList.get(0).category()))
                .andExpect(jsonPath("$[1].id").value(businessVolumeResponseDtoList.get(1).id().toString()))
                .andExpect(jsonPath("$[1].category").value(businessVolumeResponseDtoList.get(1).category()))
                .andExpect(jsonPath("$[2].id").value(businessVolumeResponseDtoList.get(2).id().toString()))
                .andExpect(jsonPath("$[2].category").value(businessVolumeResponseDtoList.get(2).category()))
                .andDo(print());

        verify(businessVolumeServiceImpl, Mockito.times(1)).getAllBusinessVolumes();

    }

    @Test
    @DisplayName("Проверка получения списка при отсутствии записей в business_volume и HttpStatus - 404")
    void testGetAllBusinessVolume_whenDataEmpty_return404() throws Exception {

        // when
        when(businessVolumeServiceImpl.getAllBusinessVolumes())
                .thenThrow(new ResourceNotFoundException("Информация не найдена"));

        // than
        mockMvc.perform(MockMvcRequestBuilders.get("/api/client/v1.0/clients/business-volume")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Информация не найдена"))
                .andDo(print());

        verify(businessVolumeServiceImpl, Mockito.times(1)).getAllBusinessVolumes();

    }

}
