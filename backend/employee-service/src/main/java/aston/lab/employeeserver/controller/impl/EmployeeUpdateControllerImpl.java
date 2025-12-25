package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.EmployeeUpdateController;
import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.request.EmployeeUpdateRequestDto;
import aston.lab.employeeserver.dto.response.EmployeeUpdateResponseDto;
import aston.lab.employeeserver.service.EmployeeUpdateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/employees")
public class EmployeeUpdateControllerImpl implements EmployeeUpdateController {

    private final EmployeeUpdateService employeeService;

    @Override
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmployeeUpdateResponseDto> updateEmployee(
            @PathVariable("id") UUID employeeId,
            @RequestPart(value = "user", required = false) @Valid EmployeeUpdateRequestDto request,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) throws IOException {
        EmployeePhotoRequestDto photoRequestDto = photoFile != null ? new EmployeePhotoRequestDto(photoFile) : null;
        if (request == null) return ResponseEntity.ok(EmployeeUpdateResponseDto.builder()
                .message("Отсутствуют данные для обновления").build());
        return ResponseEntity.ok(employeeService.updateEmployee(employeeId, request, photoRequestDto));
    }

}
