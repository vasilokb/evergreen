package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.data.postgres.repository.PositionRepository;
import aston.lab.employeeserver.dto.response.PositionDto;
import aston.lab.employeeserver.dto.response.PositionsResponseDto;
import aston.lab.employeeserver.mapper.PositionMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PositionServiceImplTest {

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private PositionMapper positionMapper;

    @InjectMocks
    private PositionServiceImpl positionService;

    @Test
    @DisplayName("Получение всех записей из таблицы Positions")
    public void getAllPositionsTest() {
        var p1 = new Position(UUID.randomUUID(), "Position 1", false, null);
        var p2 = new Position(UUID.randomUUID(), "Position 2", false, null);
        var positions = List.of(p1, p2);
        var dto1 = new PositionDto(p1.getId().toString(), p1.getName(), p1.isDeleted());
        var dto2 = new PositionDto(p2.getId().toString(), p2.getName(), p2.isDeleted());
        var dtoList = List.of(dto1, dto2);
        var expected = new PositionsResponseDto(dtoList);

        when(positionRepository.findAll()).thenReturn(positions);
        when(positionMapper.toPositionDtoList(positions)).thenReturn(dtoList);

        PositionsResponseDto actual = positionService.getAllPositions();

        verify(positionRepository, times(1)).findAll();
        verify(positionMapper, times(1)).toPositionDtoList(positions);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Получение пустого списка позиций")
    public void getAllPositions_emptyTest() {
        when(positionRepository.findAll()).thenReturn(Collections.emptyList());
        when(positionMapper.toPositionDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        PositionsResponseDto response = positionService.getAllPositions();

        verify(positionRepository, times(1)).findAll();
        verify(positionMapper, times(1)).toPositionDtoList(Collections.emptyList());
        Assertions.assertTrue(response.positions().isEmpty());
    }

}