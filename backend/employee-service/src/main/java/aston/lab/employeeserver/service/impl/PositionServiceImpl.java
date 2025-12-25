package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.data.postgres.model.Position;
import aston.lab.employeeserver.data.postgres.repository.PositionRepository;
import aston.lab.employeeserver.dto.response.PositionsResponseDto;
import aston.lab.employeeserver.mapper.PositionMapper;
import aston.lab.employeeserver.service.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PositionServiceImpl implements PositionService {

    private final PositionRepository positionRepository;
    private final PositionMapper positionMapper;

    @Override
    public PositionsResponseDto getAllPositions() {
        List<Position> positions = positionRepository.findAll();
        return new PositionsResponseDto(positionMapper.toPositionDtoList(positions));
    }

}