package aston.lab.clientserver.controller.impl;

import aston.lab.clientserver.controller.BusinessVolumeController;
import aston.lab.clientserver.dto.response.BusinessVolumeResponseDto;
import aston.lab.clientserver.service.BusinessVolumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("api/client/v1.0/clients/business-volume")
@RequiredArgsConstructor
public class BusinessVolumeControllerImpl implements BusinessVolumeController {

    private final BusinessVolumeService businessVolumeService;

    @Override
    @GetMapping
    public ResponseEntity<List<BusinessVolumeResponseDto>> getAllBusinessVolumes() {
        List<BusinessVolumeResponseDto> businessVolumeResponseDtoList = businessVolumeService.getAllBusinessVolumes();
        return ResponseEntity.ok().body(businessVolumeResponseDtoList);
    }

}
