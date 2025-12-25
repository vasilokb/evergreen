package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;
import java.util.Optional;
import java.util.UUID;

public interface FinancialReportDateRepository extends JpaRepository<FinancialReportDate, UUID> {

    Optional<FinancialReportDate> findByFinancialReportClientId(UUID Id);

}
