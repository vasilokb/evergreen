package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.request.ActivationStatusRequest;
import aston.lab.clientserver.dto.response.ActivationStatusResponse;

public interface ClientStatusService {

    ActivationStatusResponse updateActivationStatus(ActivationStatusRequest request);

}
