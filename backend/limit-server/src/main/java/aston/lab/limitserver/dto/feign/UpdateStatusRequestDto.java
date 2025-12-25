package aston.lab.limitserver.dto.feign;

import java.util.UUID;

public record UpdateStatusRequestDto(String decisionStatus, UUID loanRequestId) {}
