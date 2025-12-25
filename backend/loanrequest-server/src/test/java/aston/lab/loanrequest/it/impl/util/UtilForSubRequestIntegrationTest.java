package aston.lab.loanrequest.it.impl.util;

import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.model.SubRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UtilForSubRequestIntegrationTest {

    @Autowired
    LoanRequestRepository loanRequestRepository;

    @Autowired
    SubRequestRepository subRequestRepository;

    public LoanRequest createAndSaveLoanRequest(String nameClient, String innClient) {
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

    public SubRequest createAndSaveSubRequest(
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

    public SubRequest createAndSaveSubRequestWithNullCloseDate(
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
