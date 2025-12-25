package aston.lab.orchestratorserver.service.impl;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import aston.lab.orchestratorserver.data.dto.LimitDataDto;
import aston.lab.orchestratorserver.data.dto.LimitInfoResponseDto;
import aston.lab.orchestratorserver.data.dto.LoanRequestDataDto;
import aston.lab.orchestratorserver.data.dto.LoanRequestIdsDto;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsDto;
import aston.lab.orchestratorserver.dto.CreateDealDocumentsRequestDto;
import aston.lab.orchestratorserver.dto.CurrentAccountInfoResponseDto;
import aston.lab.orchestratorserver.dto.GetRequestsFilterRequestDto;
import aston.lab.orchestratorserver.dto.GetRequestsResponseDto;
import aston.lab.orchestratorserver.dto.GetRequestsResponseItem;
import aston.lab.orchestratorserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.orchestratorserver.dto.LoanDealInfoResponseDto;
import aston.lab.orchestratorserver.dto.LoanRequestInfoResponseDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestAutofillDto;
import aston.lab.orchestratorserver.dto.SubRequestInfoResponseDto;
import aston.lab.orchestratorserver.dto.UpdateStatusRequestDto;
import aston.lab.orchestratorserver.dto.UpdateStatusesDto;
import aston.lab.orchestratorserver.exception.DataNotFoundException;
import aston.lab.orchestratorserver.exception.FilteredDataNotFoundException;
import aston.lab.orchestratorserver.integration.currentaccount.feign.CurrentAccountFeignClient;
import aston.lab.orchestratorserver.integration.limit.feign.LimitFeignClient;
import aston.lab.orchestratorserver.integration.loandeal.feign.LoanDealFeignClient;
import aston.lab.orchestratorserver.integration.loanrequest.feign.LoanRequestFeignClient;
import aston.lab.orchestratorserver.service.ProcessingService;
import aston.lab.orchestratorserver.service.mapper.LoanRequestInfoMapper;
import feign.FeignException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessingServiceImpl implements ProcessingService {

    private final ConfigFeignClient configFeignClient;
    private final LoanRequestFeignClient loanRequestFeignClient;
    private final LimitFeignClient limitFeignClient;
    private final CurrentAccountFeignClient currentAccountFeignClient;
    private final LoanDealFeignClient loanDealFeignClient;
    private final LoanRequestInfoMapper loanRequestInfoMapper;

    @Override
    public SubRequestAutofillDto getAutofillData(String requestId) {
        UUID uuid = UUID.fromString(requestId);

        Optional<LoanRequestDataDto> loanRequestDataOptional =
                loanRequestFeignClient.getLoanRequestData(uuid);
        LoanRequestDataDto loanRequestData = loanRequestDataOptional.orElseThrow(
                () -> new DataNotFoundException("Сервер не может найти данные согласно запросу"));

        LoanRequestIdsDto requestIds = new LoanRequestIdsDto(Collections.singletonList(uuid));

        List<LimitDataDto> limitDataList = limitFeignClient.getLimitData(requestIds);

        if (limitDataList.isEmpty()) {
            throw new DataNotFoundException("Данные по лимиту не найдены");
        }

        LimitDataDto limitData = limitDataList.get(0);

        return SubRequestAutofillDto.builder()
                .nameClient(loanRequestData.getNameClient())
                .innClient(loanRequestData.getInnClient())
                .ogrnClient(loanRequestData.getOgrnClient())
                .formOwnership(loanRequestData.getFormOwnership())
                .okvedClient(loanRequestData.getOkvedClient())
                .approvedAmount(limitData.getApprovedAmount())
                .remainingAmount(limitData.getRemainingAmount())
                .approvedRate(limitData.getApprovedRate())
                .build();
    }

    @Override
    public ResponseEntity<Void> updateLoanRequestStatuses(UpdateStatusesDto updateStatusesDto) {

        log.info(
                "Начинаем обработку запроса на изменение статуса для {} заявок",
                updateStatusesDto.getLoanRequestId().size());
        log.info("Отправляем запрос в MS LoanRequest для изменения статусов");

        try {
            ResponseEntity<Void> response =
                    loanRequestFeignClient.setRejectedStatuses(updateStatusesDto);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info(
                        "Статус для {} заявок успешно обновлен в MS LoanRequest. HTTP статус: {}",
                        updateStatusesDto.getLoanRequestId().size(),
                        response.getStatusCode());
            }

            return ResponseEntity.ok().build();

        } catch (FeignException feignException) {
            log.error(
                    "Ошибка LoanRequestFeignClient: {} - {}",
                    feignException.status(),
                    feignException.getMessage());
            throw feignException;
        }
    }

    @Override
    public MessageResponseDto updateLoanRequestStatus(
            UpdateStatusRequestDto updateStatusRequestDto) {
        return configFeignClient
                .getLoanRequestFeignClient()
                .updateLoanRequestStatus(updateStatusRequestDto);
    }

    @Override
    public CreateDealDocumentsDto createDealDocuments(
            UUID requestId, CreateDealDocumentsRequestDto createDealDocumentsRequestDto) {

        try {
            UUID dealId = createDealDocumentsRequestDto.getDealId();

            LoanDealInfoResponseDto loanDealInfoResponseDto =
                    loanDealFeignClient.getLoanDealInfo(dealId);

            CurrentAccountInfoResponseDto currentAccountInfoResponseDto =
                    currentAccountFeignClient.getCurrentAccountInfo(
                            requestId, loanDealInfoResponseDto.getCurAccountId());

            LimitSpecificInfoResponseDto limitSpecificInfoResponseDto =
                    limitFeignClient.getLimitDocumentInfo(
                            loanDealInfoResponseDto.getLimitId(), requestId);

            SubRequestInfoResponseDto subRequestInfoResponseDto =
                    loanRequestFeignClient.getSubRequestInfo(
                            loanDealInfoResponseDto.getSubRequestId());

            return CreateDealDocumentsDto.builder()
                    .content(loanDealInfoResponseDto.getContent())
                    .createDate(loanDealInfoResponseDto.getCreateDate())
                    .creditNumber(loanDealInfoResponseDto.getCreditNumber())
                    .termTranche(loanDealInfoResponseDto.getTermTranche())
                    .curAccId(loanDealInfoResponseDto.getCurAccId())
                    .clientId(currentAccountInfoResponseDto.getClientId())
                    .bic(currentAccountInfoResponseDto.getBic())
                    .swiftCode(currentAccountInfoResponseDto.getSwiftCode())
                    .loanRequestId(limitSpecificInfoResponseDto.getLoanRequestId())
                    .approvedAmount(limitSpecificInfoResponseDto.getApprovedAmount())
                    .approvedTermMonths(limitSpecificInfoResponseDto.getApprovedTermMonths())
                    .approvedRate(limitSpecificInfoResponseDto.getApprovedRate())
                    .takenAmount(subRequestInfoResponseDto.getTakenAmount())
                    .description(subRequestInfoResponseDto.getDescription())
                    .build();

        } catch (FeignException feignException) {
            throw feignException;
        }
    }

    @Override
    public GetRequestsResponseDto getRequestsWithFilterAndPagination(
            GetRequestsFilterRequestDto getRequestsFilterRequestDto) {
        LoanRequestInfoResponseDto loanRequestInfo =
                loanRequestFeignClient.getFilteredLoanRequestInfo(getRequestsFilterRequestDto);

        if (loanRequestInfo.getData().isEmpty()) {
            throw new FilteredDataNotFoundException("Нет данных, соответствующих запросу");
        }

        GetRequestsResponseDto response =
                loanRequestInfoMapper.toGetRequestsResponseDto(loanRequestInfo);

        LoanRequestIdsDto loanRequestIds = new LoanRequestIdsDto(loanRequestInfo.getData().stream()
                .map(el -> UUID.fromString(el.getRequestId()))
                .toList());

        List<LimitInfoResponseDto> limitInfo = limitFeignClient.getLimitInfo(loanRequestIds);

        if (!limitInfo.isEmpty()) {
            return mergeRequestsDto(response, limitInfo);
        }

        return response;
    }

    private GetRequestsResponseDto mergeRequestsDto(
            GetRequestsResponseDto response, List<LimitInfoResponseDto> limitInfo) {
        Map<UUID, LimitInfoResponseDto> limitsMap = limitInfo.stream()
                .collect(Collectors.toMap(LimitInfoResponseDto::loanRequestId, limit -> limit));

        for (GetRequestsResponseItem loanRequest : response.getLoanRequestData()) {
            LimitInfoResponseDto limit = limitsMap.get(UUID.fromString(loanRequest.getRequestId()));

            if (limit != null) {
                loanRequest.setLoanRequestId(limit.loanRequestId());
                loanRequest.setApprovedAmount(limit.approvedAmount());
                loanRequest.setApprovedTermMonths(limit.approvedTermMonths());
            }
        }

        return response;
    }
}
