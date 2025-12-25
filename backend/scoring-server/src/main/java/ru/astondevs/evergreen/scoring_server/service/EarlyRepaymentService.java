package ru.astondevs.evergreen.scoring_server.service;

import java.util.UUID;

public interface EarlyRepaymentService {

    void getEarlyRepayment(UUID clientId);

}
