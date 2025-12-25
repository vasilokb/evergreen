package aston.lab.authorizationserver.service;

public interface UniquePasswordService {

    boolean isRevoked(String newPassword);

}

