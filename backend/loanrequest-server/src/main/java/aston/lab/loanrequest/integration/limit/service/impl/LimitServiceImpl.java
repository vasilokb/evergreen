package aston.lab.loanrequest.integration.limit.service.impl;

import aston.lab.loanrequest.exception.LimitBadRequestException;
import aston.lab.loanrequest.exception.LimitFeignServerException;
import aston.lab.loanrequest.exception.LimitServiceError;
import aston.lab.loanrequest.integration.limit.dto.request.LimitIdRequestDto;
import aston.lab.loanrequest.integration.limit.dto.request.LimitRequestLoanRequestIds;
import aston.lab.loanrequest.integration.limit.dto.response.LimitAutofillResponseDto;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import aston.lab.loanrequest.integration.limit.feign.LimitFeignClient;
import aston.lab.loanrequest.integration.limit.service.LimitService;
import feign.FeignException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LimitServiceImpl implements LimitService {

    private final LimitFeignClient limitFeignClient;

    @Override
    public List<LimitFilteredResponseDto> getLimit(LimitRequestLoanRequestIds loanRequestId) {
        ResponseEntity<List<LimitFilteredResponseDto>> response =
                limitFeignClient.getLimitInfo(loanRequestId);

        if (response.getStatusCode().is5xxServerError()) {
            throw new LimitServiceError("Сервис Limit недоступен.");
        }
        if (response.getStatusCode().is4xxClientError()) {
            throw new LimitBadRequestException("Некорректный запрос сервис Limit");
        }
        return response.getBody();
    }

    @Override
    public LimitAutofillResponseDto getLimitById(UUID requestId) {
        LimitIdRequestDto limitIdRequestDto = new LimitIdRequestDto(List.of(requestId));
        LimitAutofillResponseDto limit;
        try {
            limit = Optional.ofNullable(limitFeignClient.getLimitListById(limitIdRequestDto))
                    .filter(list -> !list.isEmpty())
                    .map(list -> list.get(0))
                    .orElseThrow(() -> new LimitBadRequestException(
                            "Некорректный запрос. Проверьте параметры"));
        } catch (FeignException e) {
            int status = e.status();
            if (status == HttpStatus.BAD_REQUEST.value()) {
                throw new LimitBadRequestException("Некорректный запрос. Проверьте параметры", e);
            } else {
                throw new LimitFeignServerException("Ошибка сервера. Повторите попытку позже", e);
            }
        }
        return limit;
    }
}
