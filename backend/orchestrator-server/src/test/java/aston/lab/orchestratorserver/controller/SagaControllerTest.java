package aston.lab.orchestratorserver.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import aston.lab.orchestratorserver.it.AbstractIntegrationTest;
import aston.lab.orchestratorserver.service.impl.SagaServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

public class SagaControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SagaServiceImpl sagaService;

    @Nested
    @DisplayName("Тесты для метода startApproval")
    class StartApproval {

        static final String URL = "/api/v1.0/orchestrator/start-approval";
        static final LoanRequestIdDto VALID_LOAN_REQUEST_ID_DTO =
                new LoanRequestIdDto(UUID.randomUUID());
        static final LoanRequestIdDto NULL_LOAN_REQUEST_ID_DTO = new LoanRequestIdDto(null);
        static final PendingSagaResponseDto startApprovalDto = PendingSagaResponseDto.builder()
                .sagaId(UUID.randomUUID())
                .scenarioType("LIMIT_APPROVAL")
                .status("PENDING")
                .initiator("MS LoanRequest")
                .createdAt(OffsetDateTime.now())
                .build();

        @Test
        void startApproval_WithValidRequest_ReturnsOk() throws Exception {
            when(sagaService.startLimitApproval(VALID_LOAN_REQUEST_ID_DTO))
                    .thenReturn(startApprovalDto);

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(VALID_LOAN_REQUEST_ID_DTO)))
                    .andExpect(status().isOk());
        }

        @Test
        void startApproval_WithMissingRequestBody_ReturnsBadRequest() throws Exception {
            mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void startApproval_WithNullLoanRequestId_ReturnsBadRequest() throws Exception {
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(NULL_LOAN_REQUEST_ID_DTO)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void startApproval_WhenServiceThrowsException_ReturnsInternalServerError()
                throws Exception {
            when(sagaService.startLimitApproval(VALID_LOAN_REQUEST_ID_DTO))
                    .thenThrow(new RuntimeException());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(VALID_LOAN_REQUEST_ID_DTO)))
                    .andExpect(status().isInternalServerError());
        }
    }
}
