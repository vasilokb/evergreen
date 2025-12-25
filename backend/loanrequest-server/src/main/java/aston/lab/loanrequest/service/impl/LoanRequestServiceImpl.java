package aston.lab.loanrequest.service.impl;

import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.model.SubRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.dto.ChangeLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.ClientIdDto;
import aston.lab.loanrequest.dto.ClientLimitResponseDto;
import aston.lab.loanrequest.dto.ClientResponseDto;
import aston.lab.loanrequest.dto.EditRequestDto;
import aston.lab.loanrequest.dto.EditResponseDto;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto;
import aston.lab.loanrequest.dto.LoanRequestMessageInfoResponseDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewRequestDto;
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.dto.SubRequestDto;
import aston.lab.loanrequest.dto.SubRequestIdDto;
import aston.lab.loanrequest.dto.SubRequestsResponseDto;
import aston.lab.loanrequest.dto.UpdateLoanRequestStatusRequestDto;
import aston.lab.loanrequest.dto.UpdateStatusesRequestDto;
import aston.lab.loanrequest.exception.DocumentNotFoundException;
import aston.lab.loanrequest.exception.LoanRequestStatusChangeException;
import aston.lab.loanrequest.exception.RequestNotFoundException;
import aston.lab.loanrequest.integration.client.dto.response.ClientFindByIdDto;
import aston.lab.loanrequest.integration.limit.dto.request.LimitRequestLoanRequestIds;
import aston.lab.loanrequest.integration.limit.dto.response.LimitAutofillResponseDto;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import aston.lab.loanrequest.integration.limit.service.LimitService;
import aston.lab.loanrequest.integration.orchestrator.dto.LoanRequestApprovalRequestDto;
import aston.lab.loanrequest.integration.orchestrator.service.OrchestratorService;
import aston.lab.loanrequest.service.LoanRequestService;
import aston.lab.loanrequest.service.mapper.ClientInfoDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestInfoDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestLimitResponseDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestMessageInfoDtoMapper;
import aston.lab.loanrequest.service.mapper.LoanRequestToClientDtoMapper;
import aston.lab.loanrequest.service.mapper.SubLoanAutofillDtoMapper;
import aston.lab.loanrequest.service.mapper.SubRequestDtoMapper;
import aston.lab.loanrequest.service.mapper.UpdatedDataDtoMapper;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import feign.FeignException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanRequestServiceImpl implements LoanRequestService {

    private final LoanRequestRepository loanRequestRepository;
    private final UpdatedDataDtoMapper updatedDataDtoMapper;
    private final LoanRequestInfoDtoMapper loanRequestInfoDTOMapper;
    private final ClientInfoDtoMapper clientInfoDtoMapper;
    private final LimitService limitService;
    private final LoanRequestLimitResponseDtoMapper loanRequestWithLimit;
    private final SubLoanAutofillDtoMapper converter;
    private final LoanRequestDtoMapper loanRequestDtoMapper;
    private final LoanRequestToClientDtoMapper loanRequestToClientDtoMapper;
    private final SubRequestDtoMapper subRequestDtoMapper;
    private final SubRequestRepository subRequestRepository;
    private final OrchestratorService orchestratorService;
    private final LoanRequestMessageInfoDtoMapper loanRequestMessageInfoDtoMapper;

    @Override
    public LoanRequestInfoResponseDto getLoanRequestInfoById(UUID requestId) {
        return loanRequestInfoDTOMapper.toDto(loanRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new NoSuchElementException("LoanRequest not found with ID: " + requestId)));
    }

    @Override
    public EditResponseDto editRequest(UUID requestId, EditRequestDto editRequestDto) {
        LoanRequest loanRequest = loanRequestRepository
                .findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(
                        "Сервер не может найти данные согласно запросу"));
        loanRequest.setAmount(editRequestDto.getAmount());
        loanRequest.setComment(editRequestDto.getComment());
        loanRequest.setPledge(editRequestDto.getPledge());
        loanRequest.setPurpose(Purpose.fromValue(editRequestDto.getPurpose()));
        loanRequest.setTermMonths(editRequestDto.getTermMonths().shortValue());
        loanRequest = loanRequestRepository.save(loanRequest);
        EditResponseDto editResponseDto = new EditResponseDto();
        editResponseDto.setMessage("Loan request updated successfully.");
        editResponseDto.setUpdatedData(updatedDataDtoMapper.toDto(loanRequest));
        return editResponseDto;
    }

    @Override
    public LoanRequest findLoanRequest(UUID requestId) {
        return loanRequestRepository
                .findById(requestId)
                .orElseThrow(() -> new NoSuchElementException("Документ не найден."));
    }

    @Override
    public List<LoanRequestLimitResponseDto> getStatusInfo(UUID clientId, List<String> statuses) {
        List<Status> statusEnums = statuses == null || statuses.isEmpty()
                ? List.of(Status.values())
                : statuses.stream().map(status -> Status.valueOf(status.trim())).toList();
        List<LoanRequest> filteredLoanRequests;

        if (statusEnums.isEmpty() || statusEnums.size() == Status.values().length) {
            filteredLoanRequests = loanRequestRepository.findByClientId(clientId);
        } else {
            filteredLoanRequests =
                    loanRequestRepository.findByClientIdAndStatusIn(clientId, statusEnums);
        }

        if (filteredLoanRequests.isEmpty()) {
            throw new RequestNotFoundException("Сервер не может найти данные согласно запросу");
        }

        List<UUID> requestIds =
                filteredLoanRequests.stream().map(LoanRequest::getRequestId).toList();

        Map<UUID, LimitFilteredResponseDto> limitMap = new HashMap<>();
        try {
            List<LimitFilteredResponseDto> limits =
                    limitService.getLimit(LimitRequestLoanRequestIds.builder()
                            .loanRequestId(requestIds)
                            .build());

            limitMap = limits.stream()
                    .collect(Collectors.toMap(
                            LimitFilteredResponseDto::getLoanRequestId,
                            limitFilteredResponseDTO -> limitFilteredResponseDTO));
        } catch (FeignException e) {
            log.error("Сервис лимитов недоступен: {}", e.getMessage());
        }

        final Map<UUID, LimitFilteredResponseDto> finalLimitMap =
                Collections.unmodifiableMap(limitMap);

        return filteredLoanRequests.stream()
                .map(loanRequest -> loanRequestWithLimit.loanRequestWithLimit(
                        loanRequest, finalLimitMap.get(loanRequest.getRequestId())))
                .toList();
    }

    @Override
    public ClientResponseDto getClientById(UUID clientId) {
        List<LoanRequest> loanRequests = loanRequestRepository.findByClientId(clientId);
        if (loanRequests.isEmpty()) {
            throw new IllegalArgumentException("Client not found");
        }
        LoanRequest loanRequest = loanRequests.get(0);
        ClientFindByIdDto clientDto = loanRequestToClientDtoMapper.toClientFindByIdDto(loanRequest);
        return clientInfoDtoMapper.toDto(clientDto);
    }

    @Override
    public ClientLimitResponseDto getClientAndLimitById(UUID requestId) {
        LoanRequest loanRequest =
                loanRequestRepository.findById(requestId).orElseThrow(NoSuchElementException::new);

        LimitAutofillResponseDto limit = limitService.getLimitById(requestId);
        ClientResponseDto client = getClientById(loanRequest.getClientId());

        return converter.toDto(client, limit);
    }

    @Override
    public LoanRequestUnderReviewResponseDto sendRequestOnReview(
            UUID requestId, LoanRequestUnderReviewRequestDto dto) {
        LoanRequest loanRequest =
                loanRequestRepository.findById(requestId).orElseThrow(NoSuchElementException::new);
        loanRequest.setStatus(Status.valueOf(dto.getStatus()));
        LoanRequest savedLoanRequest = loanRequestRepository.save(loanRequest);
        orchestratorService.startLoanRequestApproval(new LoanRequestApprovalRequestDto(requestId));
        return updatedDataDtoMapper.mapToResponseDto(savedLoanRequest);
    }

    @Override
    public LoanRequest createLoanRequest(LoanRequestDto loanRequestDto) {
        return loanRequestRepository.save(loanRequestDtoMapper.toEntity(loanRequestDto));
    }

    @Override
    public void changeLoanRequestStatuses(UpdateStatusesRequestDto updateStatusesRequestDto) {
        List<LoanRequest> loanRequests =
                loanRequestRepository.findAllById(updateStatusesRequestDto.getLoanRequestId());
        if (loanRequests.size() != updateStatusesRequestDto.getLoanRequestId().size()) {
            throw new RequestNotFoundException("Одна или несколько заявок не найдены");
        }
        for (LoanRequest loanRequest : loanRequests) {
            loanRequest.setStatus(Status.valueOf(updateStatusesRequestDto.getStatus()));
        }
        loanRequestRepository.saveAll(loanRequests);
    }

    @Override
    @Transactional
    public MessageResponseDto changeLoanRequestStatus(ChangeLoanRequestStatusRequestDto dto) {
        Status status = Status.valueOf(dto.getStatus());
        LoanRequest loanRequest = loanRequestRepository
                .findById(dto.getRequestId())
                .orElseThrow(NoSuchElementException::new);
        loanRequest.setStatus(status);
        if (loanRequest.getStatus() == Status.REJECTED_BY_BANK_INITIATIVE
                || loanRequest.getStatus() == Status.REJECTED_BY_CLIENT_INITIATIVE) {
            loanRequest.setCloseDate(OffsetDateTime.now(ZoneOffset.UTC));
        }
        loanRequestRepository.save(loanRequest);
        // todo
        //        if (loanRequest.getStatus().equals(Status.PRELIMINARY_APPROVED)) {
        //            List<ClientIdentityInfoDto> clientIdentityInfoDtoList =
        //                    orchestratorService.getClientIdentityInfo(List.of(new
        // ClientIdDto(loanRequest.getClientId())));
        //            // здесь нужно отправить сообщение в кафку, но это не в рамках текущей задачи.
        //            // к тому же эта отправка есть, но в другом месте, нужно перенести ее сюда.
        // нужен рефакторинг
        //        }

        return new MessageResponseDto("Статус заявки успешно изменен");
    }

    public byte[] getDocument(UUID requestId) throws IOException {
        if (loanRequestRepository.findById(requestId).isEmpty()) {
            throw new DocumentNotFoundException("Сервер не может найти данные согласно запросу");
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();
            document.add(new Paragraph("Очень важный документ из базы для заявки " + requestId));
            document.close();
            return baos.toByteArray();
        }
    }

    @Override
    @Transactional
    public MessageResponseDto changeRequestStatusOnDeleted(UUID requestId) {
        LoanRequest loanRequest = loanRequestRepository
                .findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException("Заявка не найдена"));
        if (loanRequest.getStatus() != Status.DRAFT) {
            throw new LoanRequestStatusChangeException(
                    "Некорректный запрос, заявка не находится в статусе 'Черновик'");
        }

        loanRequest.setStatus(Status.DELETED);
        loanRequestRepository.save(loanRequest);
        return new MessageResponseDto("Статус заявки успешно изменен");
    }

    @Override
    @Transactional
    public void createAndApproveSubRequest(SubRequestDto subRequestDto) {
        LoanRequest loanRequest = loanRequestRepository
                .findById(subRequestDto.getRequestId())
                .orElseThrow(() -> new RequestNotFoundException("Заявка не найдена"));
        SubRequest subRequest = subRequestDtoMapper.toEntity(subRequestDto, loanRequest);
        subRequest.setSubRequestId(loanRequest.getMainRequestId() + "-"
                + (subRequestRepository.countByMainRequest_RequestId(loanRequest.getRequestId())
                        + 1));
        subRequest.setSubRequestStatus(Status.APPROVED.getValue());
        subRequestRepository.save(subRequest);
    }

    @Override
    @Transactional
    public MessageResponseDto updateStatusByOrchestrator(UpdateLoanRequestStatusRequestDto dto) {
        Status status = Status.valueOf(dto.getDecisionStatus().name());
        LoanRequest loanRequest = loanRequestRepository
                .findById(dto.getLoanRequestId())
                .orElseThrow(NoSuchElementException::new);
        loanRequest.setStatus(status);
        if (loanRequest.getStatus() == Status.REJECTED_BY_BANK_INITIATIVE
                || loanRequest.getStatus() == Status.REJECTED_BY_CLIENT_INITIATIVE) {
            loanRequest.setCloseDate(OffsetDateTime.now(ZoneOffset.UTC));
        }
        loanRequestRepository.save(loanRequest);
        return MessageResponseDto.builder()
                .message("Статус заявки успешно изменен")
                .build();
    }

    @Override
    public LoanRequestMessageInfoResponseDto getLoanRequestMessageInfoById(UUID loanRequestId) {
        return loanRequestMessageInfoDtoMapper.toDto(loanRequestRepository
                .findById(loanRequestId)
                .orElseThrow(() -> new RequestNotFoundException("")));
    }

    @Override
    public ClientIdDto getClientIdBySubRequestId(SubRequestIdDto subRequestIdDto) {
        UUID clientId = loanRequestRepository
                .findClientIdBySubRequestId(subRequestIdDto.getSubRequestId())
                .orElseThrow(() -> new NoSuchElementException(String.format(
                        "Дочерняя заявка не найдена " + "subRequestId: %s",
                        subRequestIdDto.getSubRequestId())));
        return ClientIdDto.builder().clientId(clientId).build();
    }

    @Override
    public SubRequestsResponseDto getSubRequests(UUID requestId) {
        List<SubRequest> subRequests = subRequestRepository.findByMainRequestRequestId(requestId);

        if (subRequests.isEmpty()) {
            throw new RequestNotFoundException("Ошибка. Заявка не найдена");
        }

        return new SubRequestsResponseDto(
                requestId.toString(),
                subRequests.stream()
                        .map(subRequestDtoMapper::toSubRequestItemResponseDto)
                        .collect(Collectors.toList()));
    }
}
