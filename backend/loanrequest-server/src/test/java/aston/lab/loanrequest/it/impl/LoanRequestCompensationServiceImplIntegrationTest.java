package aston.lab.loanrequest.it.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.model.SubRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.dto.LoanRequestDto;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.dto.SubRequestDto;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.service.LoanRequestCompensationService;
import aston.lab.loanrequest.service.LoanRequestService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class LoanRequestCompensationServiceImplIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LoanRequestService loanRequestService;

    @Autowired
    private LoanRequestCompensationService loanRequestCompensationService;

    @Autowired
    private LoanRequestRepository loanRequestRepository;

    @Autowired
    private SubRequestRepository subRequestRepository;

    @AfterEach
    void down() {
        subRequestRepository.deleteAll();
        subRequestRepository.flush();
        loanRequestRepository.deleteAll();
        loanRequestRepository.flush();
    }

    @Test
    @DisplayName("Сервис должен удалять SubRequest по его requestId (ID)")
    void shouldDeleteSubRequestByItsId() {
        LoanRequestDto loanRequestDto = createLoanRequestDto();
        LoanRequest createdLoanRequest = loanRequestService.createLoanRequest(loanRequestDto);
        UUID loanRequestId = createdLoanRequest.getRequestId();

        assertNotNull(
                createdLoanRequest.getMainRequestId(),
                "LoanRequest must have a mainRequestId generated");

        SubRequestDto subRequestDto =
                createSubRequestDto(loanRequestId, createdLoanRequest.getMainRequestId());
        loanRequestService.createAndApproveSubRequest(subRequestDto);
        List<SubRequest> foundSubRequest = subRequestRepository.findAll();

        assertEquals(1, foundSubRequest.size());

        UUID subRequestIdToDelete = foundSubRequest.get(0).getRequestId();
        loanRequestCompensationService.cancelSubRequestByOrchestrator(subRequestIdToDelete);

        assertTrue(
                loanRequestRepository.existsById(loanRequestId),
                "LoanRequest должен остаться после удаления SubRequest");
        assertFalse(
                subRequestRepository.existsById(subRequestIdToDelete),
                "SubRequest должен быть удален");
    }

    @Test
    @DisplayName("Метод cancelSubRequestByOrchestrator должен вернуть успешный ответ и "
            + "не выбрасывать исключение при отмене несуществующего SubRequest")
    void shouldReturnOkAndNoExceptionWhenCancellingNonExistentSubRequest() {
        LoanRequestDto existingLoanRequestDto = createLoanRequestDto();
        LoanRequest existingLoanRequest =
                loanRequestService.createLoanRequest(existingLoanRequestDto);
        UUID existingLoanRequestId = existingLoanRequest.getRequestId();
        SubRequestDto existingSubRequestDto =
                createSubRequestDto(existingLoanRequestId, existingLoanRequest.getMainRequestId());
        loanRequestService.createAndApproveSubRequest(existingSubRequestDto);

        UUID existingSubRequestId = subRequestRepository.findAll().get(0).getRequestId();

        UUID nonExistentSubRequestId = UUID.randomUUID();

        MessageResponseDto response = assertDoesNotThrow(
                () -> loanRequestCompensationService.cancelSubRequestByOrchestrator(
                        nonExistentSubRequestId),
                "Метод не должен выбрасывать исключение при попытке отмены несуществующего SubRequest");

        assertNotNull(response, "Ответ не должен быть null");
        assertEquals(
                "Дочерняя заявка успешно отменена",
                response.getMessage(),
                "Сообщение об успешной отмене должно быть возвращено");

        assertEquals(
                1, loanRequestRepository.count(), "Количество LoanRequest не должно измениться");
        assertEquals(1, subRequestRepository.count(), "Количество SubRequest не должно измениться");

        assertTrue(
                loanRequestRepository.existsById(existingLoanRequestId),
                "Существующий LoanRequest не должен быть удален");
        assertTrue(
                subRequestRepository.existsById(existingSubRequestId),
                "Существующий SubRequest не должен быть удален");
    }

    private LoanRequestDto createLoanRequestDto() {
        return LoanRequestDto.builder()
                .clientId(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"))
                .nameClient("ООО ИТехнологии")
                .formOwnership("Общество с ограниченной ответственностью")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .okvedClient("okvedClient")
                .termMonths(12)
                .amount(100000)
                .purpose("Пополнение оборотных средств")
                .pledge("Поручительство учредителей с общей долей 100% УК")
                .comment("Дополнительные условия")
                .managerId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
                .build();
    }

    private SubRequestDto createSubRequestDto(UUID loanRequestId, Long mainRequestId) {
        return SubRequestDto.builder()
                .requestId(loanRequestId)
                .takenAmount(10000000)
                .mainRequestId(mainRequestId.toString())
                .build();
    }
}
