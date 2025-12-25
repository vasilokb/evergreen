package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.controller.feign.LoanDealClient;
import aston.lab.employeeserver.dto.request.GetLoanDealsByInnClientRequestDto;
import aston.lab.employeeserver.dto.LoanDealsWidgetDto;
import aston.lab.employeeserver.dto.response.EmployeeDealsWidgetResponseDto;
import aston.lab.employeeserver.service.EmployeeDealsService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeDealsServiceImpl implements EmployeeDealsService {

    private final LoanDealClient loanDealClient;

    public EmployeeDealsServiceImpl(LoanDealClient loanDealClient) {
        this.loanDealClient = loanDealClient;
    }

    @Override
    public EmployeeDealsWidgetResponseDto getDealsWidget(String innClient) {

        List<LoanDealsWidgetDto> allDeals = loanDealClient.getLoanDealsByInnClient(
                GetLoanDealsByInnClientRequestDto.builder()
                        .innClient(innClient)
                        .build()
        );

        long underApprovalCount = allDeals.stream()
                .filter(d -> "UNDER_APPROVAL".equalsIgnoreCase(d.getStatus()))
                .count();

        long errorCount = allDeals.stream()
                .filter(d -> "ERROR".equalsIgnoreCase(d.getStatus()))
                .count();

        EmployeeDealsWidgetResponseDto responseDto = new EmployeeDealsWidgetResponseDto();
        responseDto.setUnderApprovalCount(underApprovalCount);
        responseDto.setErrorCount(errorCount);
        responseDto.setDeals(allDeals);

        return responseDto;
    }

}
