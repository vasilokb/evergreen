package aston.lab.clientserver.service;

import aston.lab.clientserver.dto.response.ClientRepresentativeDto;
import java.util.List;

public interface ClientRepresentativeService {

    List<ClientRepresentativeDto> getAllClientRepresentatives();

}