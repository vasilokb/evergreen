package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.data.model.AuthSource;

import java.util.List;
import java.util.UUID;

public interface AuthSourceService {

    AuthSource findOrCreateAuthSource(String ipAddress, UUID deviceId, String userAgent, UUID jti, UUID employeeId);

    List<AuthSource> findByEmployeeId(UUID jti);

}

