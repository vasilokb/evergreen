package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.request.ClientPageRequestDto;
import aston.lab.clientserver.dto.response.ClientPagedResponseDto;

public interface ClientPagedService {

    ClientPagedResponseDto getClients(ClientPageRequestDto requestDto);

}