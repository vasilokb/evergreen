package aston.lab.loanrequest.data.repository;

import aston.lab.loanrequest.data.model.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanStatusRepository extends JpaRepository<LoanStatus, Integer> {}
