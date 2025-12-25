package aston.lab.loanrequest.data.repository;

import aston.lab.loanrequest.data.model.LoanPurpose;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanPurposeRepository extends JpaRepository<LoanPurpose, Integer> {}
