package aston.lab.loanrequest.data.repository;

import aston.lab.loanrequest.data.model.LoanPledge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanPledgeRepository extends JpaRepository<LoanPledge, Integer> {}
