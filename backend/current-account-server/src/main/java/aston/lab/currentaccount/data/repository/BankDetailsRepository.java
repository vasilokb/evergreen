package aston.lab.currentaccount.data.repository;

import aston.lab.currentaccount.data.model.BankDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface BankDetailsRepository extends JpaRepository<BankDetails, UUID> {
}
