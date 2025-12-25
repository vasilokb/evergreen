package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.ProfileController;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.dto.response.EmployeeProfileResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDTO;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import aston.lab.authorizationserver.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/v1.0/profile")
@RequiredArgsConstructor
public class ProfileControllerImpl implements ProfileController {

    private final EmployeeService employeeService;

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EmployeeProfileResponseDto> getEmployeeProfile(
            @PathVariable("id") UUID id
    ) {
        return ResponseEntity.ok(employeeService.getEmployeeProfile(id));
    }

    @PatchMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SuccessResponseDTO> changePassword(
            AuthenticationFacade authentication,
            @Valid @RequestBody ChangeEmployeePasswordRequestDto changeEmployeePasswordRequestDto
    ) {
        SuccessResponseDTO response = employeeService.changeEmployeePassword(authentication.getEmployeeId(), changeEmployeePasswordRequestDto);
        return ResponseEntity.ok(response);
    }

    @PatchMapping(value = "/{id}/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SuccessResponseDTO> sendRequestForUpdate(
            @PathVariable("id") UUID id,
            @Valid @RequestPart("user") UpdateEmployeeDataDto updateEmployeeDataDto,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        EmployeePhotoRequestDto photoRequestDto = photo != null ? new EmployeePhotoRequestDto(photo) : null;
        employeeService.sendRequestForEmployeeUpdate(id, updateEmployeeDataDto, photoRequestDto);
        return ResponseEntity.ok(new SuccessResponseDTO("Запрос на обновление отправлен"));
    }

}
