package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Position;
import aston.lab.authorizationserver.data.repository.PositionRepository;
import aston.lab.authorizationserver.dto.response.PositionsResponseDto;
import aston.lab.authorizationserver.mapper.PositionMapper;
import aston.lab.authorizationserver.service.PositionService;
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
