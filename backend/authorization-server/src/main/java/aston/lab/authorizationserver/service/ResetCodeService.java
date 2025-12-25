package aston.lab.authorizationserver.service;

public interface ResetCodeService {

    void saveResetCode(String email, String code);

    boolean existResetCode(String email, String code);

    void deleteResetCode(String email, String code);
    
}
