package aston.lab.limitserver.service;

import aston.lab.limitserver.dto.LimitResponseDto;
import java.util.List;
import java.util.UUID;

public interface LimitServerAdminService {

    LimitResponseDto getLimitInfoById(UUID id);

    List<LimitResponseDto> getAllLimitInfo();

    LimitResponseDto deleteLimitInfoById(UUID id);
}
