package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.response.ClientSearchResponseDto;

public interface ClientSearchService {

    ClientSearchResponseDto searchClients(String name, String inn, String ogrn);

}
