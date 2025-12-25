package aston.lab.loanrequest.data.repository;

import aston.lab.loanrequest.data.model.SubRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubRequestRepository extends JpaRepository<SubRequest, UUID> {

    int countByMainRequest_RequestId(UUID requestId);

    List<SubRequest> findByMainRequestRequestId(UUID uuid);
}
