package aston.lab.limitserver.service;

import aston.lab.limitserver.data.model.LoanLimit;
import java.util.List;

public interface NotificationService {

    void sendNotification(List<LoanLimit> loanLimitList);
}
