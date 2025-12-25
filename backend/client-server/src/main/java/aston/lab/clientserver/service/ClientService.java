package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.response.ClientFindByIdDto;

public interface ClientService {

    ClientFindByIdDto findClientById(String id);

}
