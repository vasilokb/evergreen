package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.EmployeeCreateController;
import aston.lab.employeeserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.employeeserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.employeeserver.dto.response.CreateEmployeeResponseDto;
import aston.lab.employeeserver.service.EmployeeCreateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/employees")
public class EmployeeCreateControllerImpl implements EmployeeCreateController {

    private final EmployeeCreateService createEmployeeService;

    @Override
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CreateEmployeeResponseDto> createEmployee(
            @RequestPart("user") CreateEmployeeRequestDto request,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile
    ) throws IOException {

        EmployeePhotoRequestDto photoRequestDto = photoFile != null ? new EmployeePhotoRequestDto(photoFile) : null;

        CreateEmployeeResponseDto response = createEmployeeService.createEmployee(request, photoRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
