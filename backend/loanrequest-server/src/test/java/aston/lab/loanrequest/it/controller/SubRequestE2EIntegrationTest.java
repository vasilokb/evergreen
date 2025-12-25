package aston.lab.loanrequest.it.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.model.SubRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

class SubRequestE2EIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanRequestRepository loanRequestRepository;

    @Autowired
    private SubRequestRepository subRequestRepository;

    private static final String GET_SUB_REQUESTS_URL =
            "/api/v1.0/loanrequest-service/data_sub_request/{requestId}";

    @Nested
    @DisplayName("Тесты для метода getSubRequests")
    class GetSubRequests {

        @Test
        @DisplayName("Успешное получение списка дочерних заявок")
        void getSubRequests_ShouldReturnSubRequests_WhenRequestExists() throws Exception {
            LoanRequest mainRequest =
                    createAndSaveLoanRequest("ООО 'Главная компания'", "1000000000");
            createAndSaveSubRequest(
                    mainRequest, "111580011-1", new BigDecimal("5000000.00"), Status.APPROVED);
            createAndSaveSubRequest(
                    mainRequest, "111580011-2", new BigDecimal("3000000.00"), Status.UNDER_REVIEW);

            mockMvc.perform(get(GET_SUB_REQUESTS_URL, mainRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath(
                            "$.requestId", is(mainRequest.getRequestId().toString())))
                    .andExpect(jsonPath("$.subRequests").isArray())
                    .andExpect(jsonPath("$.subRequests.length()").value(2))
                    .andExpect(jsonPath("$.subRequests[0].subRequestId", is("111580011-1")))
                    .andExpect(
                            jsonPath("$.subRequests[0].nameClient", is("ООО 'Главная компания'")))
                    .andExpect(jsonPath("$.subRequests[0].innClient", is("1000000000")))
                    .andExpect(jsonPath("$.subRequests[0].takenAmount", is(5000000.00)))
                    .andExpect(jsonPath("$.subRequests[0].subRequestStatus", is("Approved")))
                    .andExpect(jsonPath("$.subRequests[0].createDate").exists())
                    .andExpect(jsonPath("$.subRequests[0].closeDate").exists())
                    .andExpect(jsonPath("$.subRequests[1].subRequestId", is("111580011-2")))
                    .andExpect(
                            jsonPath("$.subRequests[1].nameClient", is("ООО 'Главная компания'")))
                    .andExpect(jsonPath("$.subRequests[1].innClient", is("1000000000")))
                    .andExpect(jsonPath("$.subRequests[1].takenAmount", is(3000000.00)))
                    .andExpect(jsonPath("$.subRequests[1].subRequestStatus", is("Under review")))
                    .andExpect(jsonPath("$.subRequests[1].createDate").exists())
                    .andExpect(jsonPath("$.subRequests[1].closeDate").exists());
        }

        @Test
        @DisplayName("Возвращает 404 когда главная заявка не найдена")
        void getSubRequests_ShouldReturnNotFound_WhenMainRequestNotFound() throws Exception {
            UUID nonExistentRequestId = UUID.fromString("11111111-1111-1111-1111-111111111111");

            mockMvc.perform(get(GET_SUB_REQUESTS_URL, nonExistentRequestId)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").value("Ошибка. Заявка не найдена"));
        }

        @Test
        @DisplayName("Возвращает 400 при невалидном UUID")
        void getSubRequests_ShouldReturnBadRequest_WhenInvalidUUID() throws Exception {
            mockMvc.perform(get(GET_SUB_REQUESTS_URL, "invalid-uuid")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Проверка что closeDate может быть null")
        void getSubRequests_ShouldHandleNullCloseDate_WhenSubRequestNotClosed() throws Exception {
            LoanRequest mainRequest =
                    createAndSaveLoanRequest("ООО 'Активная компания'", "5544332211");
            createAndSaveSubRequestWithNullCloseDate(
                    mainRequest, "111580011-1", new BigDecimal("2000000.00"), Status.UNDER_REVIEW);

            mockMvc.perform(get(GET_SUB_REQUESTS_URL, mainRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.subRequests[0].closeDate").isEmpty())
                    .andExpect(jsonPath("$.subRequests[0].subRequestId", is("111580011-1")))
                    .andExpect(
                            jsonPath("$.subRequests[0].nameClient", is("ООО 'Активная компания'")))
                    .andExpect(jsonPath("$.subRequests[0].innClient", is("5544332211")))
                    .andExpect(jsonPath("$.subRequests[0].takenAmount", is(2000000.00)))
                    .andExpect(jsonPath("$.subRequests[0].subRequestStatus", is("Under review")))
                    .andExpect(jsonPath("$.subRequests[0].createDate").exists());
        }

        @Test
        @DisplayName("Корректно возвращает данные для разных компаний")
        void getSubRequests_ShouldReturnCorrectData_ForDifferentCompanies() throws Exception {
            LoanRequest mainRequest1 =
                    createAndSaveLoanRequest("ООО 'Первая компания'", "1111111111");
            createAndSaveSubRequest(
                    mainRequest1, "111580011-1", new BigDecimal("1000000.00"), Status.APPROVED);

            LoanRequest mainRequest2 =
                    createAndSaveLoanRequest("ООО 'Вторая компания'", "2222222222");
            createAndSaveSubRequest(
                    mainRequest2, "222580011-1", new BigDecimal("2000000.00"), Status.APPROVED);

            mockMvc.perform(get(GET_SUB_REQUESTS_URL, mainRequest1.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(
                            "$.requestId", is(mainRequest1.getRequestId().toString())))
                    .andExpect(jsonPath("$.subRequests[0].nameClient", is("ООО 'Первая компания'")))
                    .andExpect(jsonPath("$.subRequests[0].innClient", is("1111111111")));

            mockMvc.perform(get(GET_SUB_REQUESTS_URL, mainRequest2.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(
                            "$.requestId", is(mainRequest2.getRequestId().toString())))
                    .andExpect(jsonPath("$.subRequests[0].nameClient", is("ООО 'Вторая компания'")))
                    .andExpect(jsonPath("$.subRequests[0].innClient", is("2222222222")));
        }

        @Test
        @DisplayName("Возвращает дочерние заявки в правильном порядке")
        void getSubRequests_ShouldReturnSubRequestsInCorrectOrder() throws Exception {
            LoanRequest mainRequest =
                    createAndSaveLoanRequest("ООО 'Порядковая компания'", "3333333333");
            createAndSaveSubRequest(
                    mainRequest, "111580011-1", new BigDecimal("1000000.00"), Status.APPROVED);
            createAndSaveSubRequest(
                    mainRequest, "111580011-2", new BigDecimal("2000000.00"), Status.UNDER_REVIEW);
            createAndSaveSubRequest(
                    mainRequest, "111580011-3", new BigDecimal("3000000.00"), Status.UNDER_REVIEW);

            mockMvc.perform(get(GET_SUB_REQUESTS_URL, mainRequest.getRequestId())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.subRequests.length()").value(3))
                    .andExpect(jsonPath("$.subRequests[0].subRequestId", is("111580011-1")))
                    .andExpect(jsonPath("$.subRequests[1].subRequestId", is("111580011-2")))
                    .andExpect(jsonPath("$.subRequests[2].subRequestId", is("111580011-3")));
        }

        @AfterEach
        void afterEach() {
            subRequestRepository.deleteAll();
            loanRequestRepository.deleteAll();
        }
    }

    private LoanRequest createAndSaveLoanRequest(String nameClient, String innClient) {
        LoanRequest loanRequest = LoanRequest.builder()
                .mainRequestId(111000001000L)
                .requestId(UUID.randomUUID())
                .amount(new BigDecimal(10000000))
                .clientId(UUID.randomUUID())
                .innClient(innClient)
                .nameClient(nameClient)
                .ogrnClient("1234567890123")
                .okvedClient("62.01")
                .createDate(OffsetDateTime.now())
                .formOwnership(FormOwnership.OOO)
                .managerId(UUID.randomUUID())
                .pledge("поручители")
                .purpose(Purpose.fromValue("Расширение бизнеса"))
                .status(Status.APPROVED)
                .termMonths((short) 24)
                .build();

        return loanRequestRepository.save(loanRequest);
    }

    private SubRequest createAndSaveSubRequest(
            LoanRequest mainRequest, String subRequestId, BigDecimal takenAmount, Status status) {
        SubRequest subRequest = SubRequest.builder()
                .subRequestId(subRequestId)
                .mainRequest(mainRequest)
                .takenAmount(takenAmount)
                .createDate(OffsetDateTime.now().minusDays(10))
                .closeDate(OffsetDateTime.now().plusMonths(6))
                .subRequestStatus(status.getValue())
                .build();

        return subRequestRepository.save(subRequest);
    }

    private SubRequest createAndSaveSubRequestWithNullCloseDate(
            LoanRequest mainRequest, String subRequestId, BigDecimal takenAmount, Status status) {
        SubRequest subRequest = SubRequest.builder()
                .subRequestId(subRequestId)
                .mainRequest(mainRequest)
                .takenAmount(takenAmount)
                .createDate(OffsetDateTime.now())
                .closeDate(null)
                .subRequestStatus(status.getValue())
                .build();

        return subRequestRepository.save(subRequest);
    }
}
