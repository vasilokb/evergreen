package aston.lab.loanrequest.data.repository;

import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanRequestRepository extends JpaRepository<LoanRequest, UUID> {

    List<LoanRequest> findByClientIdAndStatusIn(UUID clientId, List<Status> statuses);

    List<LoanRequest> findByClientId(UUID clientId);

    @Query(
            value =
                    """
                    SELECT lr.client_id FROM loan_request lr
                    INNER JOIN sub_request sr
                    ON lr.request_id = sr.request_id
                    WHERE sr.sub_request_id = :subRequestId
          """,
            nativeQuery = true)
    Optional<UUID> findClientIdBySubRequestId(@Param("subRequestId") String subRequestId);
}
