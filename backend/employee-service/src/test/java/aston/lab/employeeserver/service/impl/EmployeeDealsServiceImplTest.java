package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.LoanDealClient;
import aston.lab.employeeserver.dto.request.GetLoanDealsByInnClientRequestDto;
import aston.lab.employeeserver.dto.LoanDealsWidgetDto;
import aston.lab.employeeserver.dto.response.EmployeeDealsWidgetResponseDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeDealsServiceImplTest {

    @Mock
    private LoanDealClient loanDealClient;

    @InjectMocks
    private EmployeeDealsServiceImpl employeeDealsService;

    @Test
    @DisplayName("Подсчёт сделок с разными статусами")
    public void testGetDealsWidget_withDifferentStatus() {
        List<LoanDealsWidgetDto> mockDeals = Arrays.asList(
                LoanDealsWidgetDto.builder()
                        .creditNumber("EVG-0202-0002-005")
                        .nameClient("АО Ромашка")
                        .takenAmount(1000000.00)
                        .createdDate("30-12-2024")
                        .status("UNDER_APPROVAL")
                        .build(),
                LoanDealsWidgetDto.builder()
                        .creditNumber("EVG-0101-0001-001")
                        .nameClient("ООО ИТекстиль")
                        .takenAmount(2000000.00)
                        .createdDate("26-12-2024")
                        .status("ERROR")
                        .build()
        );
        when(loanDealClient.getLoanDealsByInnClient(any(GetLoanDealsByInnClientRequestDto.class)))
                .thenReturn(mockDeals);

        EmployeeDealsWidgetResponseDto responseDto = employeeDealsService.getDealsWidget("3664069315");

        assertEquals(1, responseDto.getUnderApprovalCount());
        assertEquals(1, responseDto.getErrorCount());
        assertEquals(2, responseDto.getDeals().size());
    }

    @Test
    @DisplayName("Когда сделок нет")
    public void testGetDealsWidget_whenNoDeals() {
        when(loanDealClient.getLoanDealsByInnClient(any(GetLoanDealsByInnClientRequestDto.class)))
                .thenReturn(List.of());

        EmployeeDealsWidgetResponseDto response = employeeDealsService.getDealsWidget("7701234567");

        assertEquals(0, response.getUnderApprovalCount());
        assertEquals(0, response.getErrorCount());
        assertEquals(0, response.getDeals().size());
    }

    @Test
    @DisplayName("Когда сделки только 'На согласовании'")
    public void testGetDealsWidget_whenOnlyUnderApproval() {
        List<LoanDealsWidgetDto> mockDeals = List.of(
                LoanDealsWidgetDto.builder()
                        .creditNumber("55555")
                        .nameClient("ООО Тест2")
                        .takenAmount(750_000.0)
                        .createdDate("26-12-2024")
                        .status("UNDER_APPROVAL")
                        .build()
        );

        when(loanDealClient.getLoanDealsByInnClient(any(GetLoanDealsByInnClientRequestDto.class)))
                .thenReturn(mockDeals);

        EmployeeDealsWidgetResponseDto response = employeeDealsService.getDealsWidget("7709876543");

        assertEquals(1, response.getUnderApprovalCount());
        assertEquals(0, response.getErrorCount());
        assertEquals(1, response.getDeals().size());
    }

}
