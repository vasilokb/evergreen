package aston.lab.limitserver.service;

public interface SchedulerLimitService {

    void checkDecisionValidDate();

    void checkExpirationOfApprovedDecisions();
}
