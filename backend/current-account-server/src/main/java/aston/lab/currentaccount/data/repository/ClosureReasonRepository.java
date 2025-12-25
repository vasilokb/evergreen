package aston.lab.currentaccount.data.repository;

import aston.lab.currentaccount.data.model.ClosureReason;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClosureReasonRepository extends JpaRepository<ClosureReason, Integer> {
}
