package aston.lab.limitserver.integration.orchestrator.service;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.integration.orchestrator.dto.response.LimitWithClientInfoResponseDto;
import java.util.List;

public interface OrchestratorService {

    List<LimitWithClientInfoResponseDto> getClientInfo(List<LoanLimit> expiringDecisions);
}
