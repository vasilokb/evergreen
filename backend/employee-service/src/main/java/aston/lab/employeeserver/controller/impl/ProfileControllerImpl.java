package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.ProfileController;
import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.employeeserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.employeeserver.dto.response.SuccessResponseDTO;
import aston.lab.employeeserver.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1.0/profile")
@RequiredArgsConstructor
public class ProfileControllerImpl implements ProfileController {

    private final ProfileService profileService;

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeProfileResponseDto> getEmployeeProfile(@PathVariable("id") UUID id
    ) {
        return ResponseEntity.ok(profileService.getEmployeeProfile(id));
    }

    @PatchMapping(value = "/{id}/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponseDTO> sendRequestForUpdate(
            @PathVariable("id") UUID id,
            @RequestPart("user") UpdateEmployeeDataDto updateEmployeeDataDto,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {

        EmployeePhotoRequestDto photoRequestDto = photo != null ? new EmployeePhotoRequestDto(photo) : null;
        profileService.sendRequestForEmployeeUpdate(id, updateEmployeeDataDto, photoRequestDto);
        return ResponseEntity.ok(new SuccessResponseDTO("Запрос на обновление отправлен"));
    }

}
