package aston.lab.orchestratorserver.data.dto;

import java.util.UUID;

public record SubRequestDto(String mainRequestId, int takenAmount, UUID requestId) {}
