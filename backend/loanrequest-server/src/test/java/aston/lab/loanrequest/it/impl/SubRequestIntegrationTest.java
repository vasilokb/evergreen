package aston.lab.loanrequest.it.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.dto.SubRequestItemResponseDto;
import aston.lab.loanrequest.dto.SubRequestsResponseDto;
import aston.lab.loanrequest.exception.RequestNotFoundException;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import aston.lab.loanrequest.it.impl.util.UtilForSubRequestIntegrationTest;
import aston.lab.loanrequest.service.LoanRequestService;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SubRequestIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LoanRequestService loanRequestService;

    @Autowired
    private LoanRequestRepository loanRequestRepository;

    @Autowired
    private SubRequestRepository subRequestRepository;

    @Autowired
    UtilForSubRequestIntegrationTest util;

    @Nested
    @DisplayName("Интеграционные тесты для метода getSubRequests")
    class GetSubRequestsIntegrationTest {

        @AfterEach
        void cleanup() {
            subRequestRepository.deleteAll();
            loanRequestRepository.deleteAll();
        }

        @Test
        @DisplayName("Успешное получение списка дочерних заявок при их наличии")
        void getSubRequests_ShouldReturnSubRequests_WhenTheyExist() {
            LoanRequest mainRequest =
                    util.createAndSaveLoanRequest("ООО 'Главная компания'", "1000000000");
            util.createAndSaveSubRequest(
                    mainRequest, "111580011-1", new BigDecimal("5000000.00"), Status.APPROVED);
            util.createAndSaveSubRequest(
                    mainRequest,
                    "111580011-2",
                    new BigDecimal("3000000.00"),
                    Status.UNDER_APPROVAL);

            SubRequestsResponseDto result =
                    loanRequestService.getSubRequests(mainRequest.getRequestId());

            assertNotNull(result);
            assertEquals(mainRequest.getRequestId().toString(), result.getRequestId());

            List<SubRequestItemResponseDto> subRequests = result.getSubRequests();
            assertNotNull(subRequests);
            assertEquals(2, subRequests.size());

            SubRequestItemResponseDto firstSubRequest = subRequests.get(0);
            assertEquals("111580011-1", firstSubRequest.getSubRequestId());
            assertEquals("ООО 'Главная компания'", firstSubRequest.getNameClient());
            assertEquals("1000000000", firstSubRequest.getInnClient());
            assertEquals(
                    0, new BigDecimal("5000000.00").compareTo(firstSubRequest.getTakenAmount()));
            assertEquals("Approved", firstSubRequest.getSubRequestStatus());
            assertNotNull(firstSubRequest.getCreateDate());

            SubRequestItemResponseDto secondSubRequest = subRequests.get(1);
            assertEquals("111580011-2", secondSubRequest.getSubRequestId());
            assertEquals("ООО 'Главная компания'", secondSubRequest.getNameClient());
            assertEquals("1000000000", secondSubRequest.getInnClient());
            assertEquals(
                    0, new BigDecimal("3000000.00").compareTo(secondSubRequest.getTakenAmount()));
            assertEquals("Under approval", secondSubRequest.getSubRequestStatus());
            assertNotNull(secondSubRequest.getCreateDate());
        }

        @Test
        @DisplayName("Должен выбросить RequestNotFoundException при отсутствии дочерних заявок")
        void getSubRequests_ShouldThrowRequestNotFoundException_WhenNoSubRequestsExist() {
            UUID nonExistentRequestId = UUID.fromString("11111111-1111-1111-1111-111111111111");

            RequestNotFoundException exception = assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.getSubRequests(nonExistentRequestId));

            assertEquals("Ошибка. Заявка не найдена", exception.getMessage());
        }

        @Test
        @DisplayName("Должен корректно обрабатывать дочерние заявки с null closeDate")
        void getSubRequests_ShouldHandleNullCloseDate_WhenSubRequestNotClosed() {
            LoanRequest mainRequest =
                    util.createAndSaveLoanRequest("ООО 'Активная компания'", "5544332211");
            util.createAndSaveSubRequestWithNullCloseDate(
                    mainRequest,
                    "111580011-1",
                    new BigDecimal("2000000.00"),
                    Status.UNDER_APPROVAL);

            SubRequestsResponseDto result =
                    loanRequestService.getSubRequests(mainRequest.getRequestId());

            assertNotNull(result);
            assertEquals(mainRequest.getRequestId().toString(), result.getRequestId());

            List<SubRequestItemResponseDto> subRequests = result.getSubRequests();
            assertEquals(1, subRequests.size());

            SubRequestItemResponseDto subRequestDto = subRequests.get(0);
            assertNull(subRequestDto.getCloseDate());
            assertEquals("111580011-1", subRequestDto.getSubRequestId());
            assertEquals("ООО 'Активная компания'", subRequestDto.getNameClient());
            assertEquals("5544332211", subRequestDto.getInnClient());
            assertEquals(0, new BigDecimal("2000000.00").compareTo(subRequestDto.getTakenAmount()));
            assertEquals("Under approval", subRequestDto.getSubRequestStatus());
            assertNotNull(subRequestDto.getCreateDate());
        }

        @Test
        @DisplayName("Должен корректно обрабатывать дочерние заявки с установленным closeDate")
        void getSubRequests_ShouldHandleCloseDate_WhenSubRequestClosed() {
            LoanRequest mainRequest =
                    util.createAndSaveLoanRequest("ООО 'Тестовая компания'", "1122334455");
            util.createAndSaveSubRequest(
                    mainRequest, "111580011-1", new BigDecimal("1000000.00"), Status.APPROVED);

            SubRequestsResponseDto result =
                    loanRequestService.getSubRequests(mainRequest.getRequestId());

            assertNotNull(result);
            assertEquals(mainRequest.getRequestId().toString(), result.getRequestId());

            List<SubRequestItemResponseDto> subRequests = result.getSubRequests();
            assertEquals(1, subRequests.size());

            SubRequestItemResponseDto subRequestDto = subRequests.get(0);
            assertNotNull(subRequestDto.getCloseDate());
            assertEquals("111580011-1", subRequestDto.getSubRequestId());
            assertEquals("ООО 'Тестовая компания'", subRequestDto.getNameClient());
            assertEquals("1122334455", subRequestDto.getInnClient());
            assertEquals(0, new BigDecimal("1000000.00").compareTo(subRequestDto.getTakenAmount()));
            assertEquals("Approved", subRequestDto.getSubRequestStatus());
            assertNotNull(subRequestDto.getCreateDate());

            assertTrue(subRequestDto.getCloseDate().isAfter(subRequestDto.getCreateDate()));
        }

        @Test
        @DisplayName("Должен возвращать дочерние заявки в правильном порядке")
        void getSubRequests_ShouldReturnSubRequestsInCorrectOrder() {
            LoanRequest mainRequest =
                    util.createAndSaveLoanRequest("ООО 'Разные компании'", "9999999999");
            util.createAndSaveSubRequest(
                    mainRequest, "111580011-1", new BigDecimal("1000000.00"), Status.APPROVED);
            util.createAndSaveSubRequest(
                    mainRequest,
                    "111580011-2",
                    new BigDecimal("2000000.00"),
                    Status.UNDER_APPROVAL);
            util.createAndSaveSubRequest(
                    mainRequest,
                    "111580011-3",
                    new BigDecimal("3000000.00"),
                    Status.UNDER_APPROVAL);

            SubRequestsResponseDto result =
                    loanRequestService.getSubRequests(mainRequest.getRequestId());

            assertNotNull(result);
            assertEquals(mainRequest.getRequestId().toString(), result.getRequestId());

            List<SubRequestItemResponseDto> subRequests = result.getSubRequests();
            assertEquals(3, subRequests.size());

            assertEquals("111580011-1", subRequests.get(0).getSubRequestId());
            assertEquals("111580011-2", subRequests.get(1).getSubRequestId());
            assertEquals("111580011-3", subRequests.get(2).getSubRequestId());

            for (SubRequestItemResponseDto subRequest : subRequests) {
                assertEquals("ООО 'Разные компании'", subRequest.getNameClient());
                assertEquals("9999999999", subRequest.getInnClient());
                assertNotNull(subRequest.getCreateDate());
            }

            assertEquals(
                    0, new BigDecimal("1000000.00").compareTo(subRequests.get(0).getTakenAmount()));
            assertEquals(
                    0, new BigDecimal("2000000.00").compareTo(subRequests.get(1).getTakenAmount()));
            assertEquals(
                    0, new BigDecimal("3000000.00").compareTo(subRequests.get(2).getTakenAmount()));

            assertEquals("Approved", subRequests.get(0).getSubRequestStatus());
            assertEquals("Under approval", subRequests.get(1).getSubRequestStatus());
            assertEquals("Under approval", subRequests.get(2).getSubRequestStatus());
        }

        @Test
        @DisplayName("Должен корректно маппить все поля SubRequestItemResponseDto")
        void getSubRequests_ShouldCorrectlyMapAllFields() {
            LoanRequest mainRequest =
                    util.createAndSaveLoanRequest("ООО 'Полная проверка'", "7777777777");
            util.createAndSaveSubRequest(
                    mainRequest, "111580011-1", new BigDecimal("9999999.99"), Status.APPROVED);

            SubRequestsResponseDto result =
                    loanRequestService.getSubRequests(mainRequest.getRequestId());

            assertNotNull(result);
            assertEquals(mainRequest.getRequestId().toString(), result.getRequestId());

            List<SubRequestItemResponseDto> subRequests = result.getSubRequests();
            assertEquals(1, subRequests.size());

            SubRequestItemResponseDto subRequestDto = subRequests.get(0);

            assertEquals("111580011-1", subRequestDto.getSubRequestId());
            assertEquals("ООО 'Полная проверка'", subRequestDto.getNameClient());
            assertEquals("7777777777", subRequestDto.getInnClient());
            assertEquals(0, new BigDecimal("9999999.99").compareTo(subRequestDto.getTakenAmount()));
            assertEquals("Approved", subRequestDto.getSubRequestStatus());
            assertNotNull(subRequestDto.getCreateDate(), "CreateDate должен быть заполнен");
            assertNotNull(subRequestDto.getCloseDate(), "CloseDate должен быть заполнен");

            assertTrue(
                    subRequestDto.getCreateDate().isBefore(OffsetDateTime.now().plusMinutes(1)));
            assertTrue(subRequestDto.getCloseDate().isAfter(subRequestDto.getCreateDate()));
        }

        @Test
        @DisplayName(
                "Должен корректно обрабатывать случай когда есть главная заявка но нет дочерних")
        void getSubRequests_ShouldHandleEmptySubRequests_WhenMainRequestExists() {
            LoanRequest mainRequest =
                    util.createAndSaveLoanRequest("ООО 'Без дочерних'", "0000000000");

            RequestNotFoundException exception = assertThrows(
                    RequestNotFoundException.class,
                    () -> loanRequestService.getSubRequests(mainRequest.getRequestId()));

            assertEquals("Ошибка. Заявка не найдена", exception.getMessage());
        }
    }
}
