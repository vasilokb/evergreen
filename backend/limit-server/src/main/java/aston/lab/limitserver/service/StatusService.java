package aston.lab.limitserver.service;

import aston.lab.limitserver.data.model.LoanLimit;

public interface StatusService {

    void updateStatus(LoanLimit loanLimit);
}
