package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.FormOwnershipController;
import aston.lab.clientserver.dto.response.FormOwnershipDto;
import aston.lab.clientserver.service.FormOwnershipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("api/client/v1.0/")
@RequiredArgsConstructor
public class FormOwnershipControllerImpl implements FormOwnershipController {

    private final FormOwnershipService formOwnershipService;

    @Override
    @GetMapping("clients/formownerships")
    public ResponseEntity<?> findAllFormOwnerships(@RequestHeader("X-User-Id") String userId,
                                                   @RequestHeader("X-User-Role") String userRole) {
            List<FormOwnershipDto> formOwnershipDtos = formOwnershipService.findAllFormOwnerships();
            return ResponseEntity.status(HttpStatus.OK).body(formOwnershipDtos);
    }

}
