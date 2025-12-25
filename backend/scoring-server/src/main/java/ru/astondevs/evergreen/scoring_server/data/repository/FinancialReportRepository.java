package ru.astondevs.evergreen.scoring_server.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.dto.LiquidityBundleDto;
import ru.astondevs.evergreen.scoring_server.dto.FinancialDataBundleDto;
import java.util.Optional;
import java.util.UUID;

public interface FinancialReportRepository extends JpaRepository<FinancialReport, UUID> {

    Optional<FinancialReport> findByClientId(UUID clientId);

    @Query(value = """
            SELECT new ru.astondevs.evergreen.scoring_server.dto.FinancialDataBundleDto(fr, frd, s)
            FROM FinancialReport fr
            JOIN fr.financialReportsDate frd
            JOIN Score s ON s.client = fr.client
            WHERE fr.client.id = :clientId
            """)
    Optional<FinancialDataBundleDto> findFullDataForFinancialDataByClientId(UUID clientId);

    @Query(value = """
            SELECT new ru.astondevs.evergreen.scoring_server.dto.LiquidityBundleDto(fr, frd)
            FROM FinancialReport fr
            JOIN fr.financialReportsDate frd
            WHERE fr.client.id = :clientId
            """)
    Optional<LiquidityBundleDto> findFullDataForLiquidityByClientId(UUID clientId);

}
