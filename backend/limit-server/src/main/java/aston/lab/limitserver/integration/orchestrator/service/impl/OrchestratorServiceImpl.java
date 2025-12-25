package aston.lab.limitserver.integration.orchestrator.service.impl;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.integration.orchestrator.dto.request.LimitExpirationNotificationDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.LimitWithClientInfoResponseDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.integration.orchestrator.service.OrchestratorService;
import aston.lab.limitserver.integration.orchestrator.service.mapper.LimitWithExpirationRequestDtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrchestratorServiceImpl implements OrchestratorService {

    private final OrchestratorFeignClient feignClient;
    private final LimitWithExpirationRequestDtoMapper dtoMapper;

    @Override
    public List<LimitWithClientInfoResponseDto> getClientInfo(List<LoanLimit> expiringDecisions) {
        List<LimitExpirationNotificationDto> listExpirationNotificationDto =
                expiringDecisions.stream().map(dtoMapper::toDto).toList();

        return feignClient.getClientInfo(listExpirationNotificationDto);
    }
}
