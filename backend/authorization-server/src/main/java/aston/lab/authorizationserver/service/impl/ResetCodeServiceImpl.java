package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.config.ResetCodeProperties;
import aston.lab.authorizationserver.data.model.ResetCode;
import aston.lab.authorizationserver.data.repository.ResetCodeRepository;
import aston.lab.authorizationserver.service.ResetCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class ResetCodeServiceImpl implements ResetCodeService {

    private final ResetCodeRepository resetCodeRepository;
    private final ResetCodeProperties resetCodeProperties;

    @Override
    public void saveResetCode(String email, String code) {
        ResetCode resetCode = ResetCode.builder()
                .email(email)
                .code(code)
                .expiredAt(LocalDateTime.now().plusSeconds(resetCodeProperties.getExpiration()))
                .build();

        resetCodeRepository.save(resetCode);
    }

    @Override
    public boolean existResetCode(String email, String code) {
        return resetCodeRepository.existsByEmailAndCodeAndExpiredAtAfter(email, code, LocalDateTime.now());
    }

    @Override
    public void deleteResetCode(String email, String code) {
        resetCodeRepository.deleteByEmailAndCode(email, code);
    }

}
