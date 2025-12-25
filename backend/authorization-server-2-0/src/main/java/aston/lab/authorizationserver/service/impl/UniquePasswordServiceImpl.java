package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.repository.OldPasswordRepository;
import aston.lab.authorizationserver.service.UniquePasswordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UniquePasswordServiceImpl implements UniquePasswordService {

    private final OldPasswordRepository oldPasswordRepository;

    @Override
    public boolean isRevoked(String newPassword) {

        return oldPasswordRepository.findAllByPassword(newPassword).isEmpty();
    }

}
