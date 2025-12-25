package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.request.ClientRequestDto;
import aston.lab.clientserver.dto.response.ClientResponseDto;

public interface ClientCreateService {

    ClientResponseDto saveClient(ClientRequestDto clientRequestDto, String requestEmployeeId);

}
