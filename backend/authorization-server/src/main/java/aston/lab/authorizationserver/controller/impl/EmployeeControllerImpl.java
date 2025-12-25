package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.EmployeeController;
import aston.lab.authorizationserver.dto.request.ChangeDefaultRoleRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeeStatusRequestDto;
import aston.lab.authorizationserver.dto.request.CreateEmployeeRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeDeletionRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.EmployeeUpdateByAdminDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.dto.response.CreateEmployeeResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeByIdResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeDeletionResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeePhotoResponseDto;
import aston.lab.authorizationserver.dto.response.EmployeeResponseDto;
import aston.lab.authorizationserver.dto.response.PagedResponseDto;
import aston.lab.authorizationserver.dto.response.PhotoUpdateResponseDto;
import aston.lab.authorizationserver.dto.response.SuccessResponseDTO;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import aston.lab.authorizationserver.mapper.PaginationMapper;
import aston.lab.authorizationserver.service.EmployeeService;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RequestMapping("/v1.0/employees")
@RestController
@RequiredArgsConstructor
public class EmployeeControllerImpl implements EmployeeController {

    private final long MAX_SIZE = 5 * 1024 * 1024;
    private final String[] ALLOWED_TYPES = {"image/jpeg", "image/png"};

    private final EmployeeService employeeService;
    private final PaginationMapper paginationMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<CreateEmployeeResponseDto> createEmployee(
            @RequestPart(value = "user") @Valid CreateEmployeeRequestDto request,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile,
            AuthenticationFacade auth
    ) {
        EmployeePhotoRequestDto photoDto = null;

        if (photoFile != null && !photoFile.isEmpty()) {
            //TODO подумать на будущее как сделать валидацию с аннотацией
            String contentType = photoFile.getContentType();
            try {
                if (!Arrays.asList(ALLOWED_TYPES).contains(contentType)) {
                    throw new ValidationException("Invalid image format");
                }
                if (photoFile.getSize() > MAX_SIZE) {
                    throw new ValidationException("File size exceeds 5MB");
                }

                photoDto = new EmployeePhotoRequestDto(photoFile);
            } catch (Exception e) {
                System.err.println("Photo upload failed: " + e.getMessage());
                photoDto = new EmployeePhotoRequestDto(null);
            }
        }
        CreateEmployeeResponseDto responseDto = employeeService.createEmployee(request, photoDto, auth.getEmployeeId());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PatchMapping("/{id}/delete")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<EmployeeDeletionResponseDto> updateEmployeeDeletionStatus(
            @PathVariable("id") UUID id,
            @Valid @RequestBody EmployeeDeletionRequestDto employeeDeletionRequestDto
    ) {
        return ResponseEntity.ok(employeeService.updateEmployeeDeletionStatus(id, employeeDeletionRequestDto));
    }

    @GetMapping()
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PagedResponseDto<EmployeeResponseDto>> getFilteredEmployees(
            @RequestParam(name = "role", required = false) List<String> role,
            @RequestParam(name = "status", required = false) List<String> status,
            @PageableDefault(size = 20, sort = "lastName") Pageable pageable
    ) {
        Page<EmployeeResponseDto> employees = employeeService.getFilteredEmployees(role, status, pageable);
        return ResponseEntity.ok(paginationMapper.toPagedResponse(employees));
    }

    @PatchMapping(value = "/edit/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<SuccessResponseDTO> updateEmployeeByAdmin(
            @PathVariable("id") UUID employeeId,
            @RequestPart(value = "user", required = false) @Valid EmployeeUpdateByAdminDto dto,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            AuthenticationFacade auth) {
        if (dto == null) return ResponseEntity.ok(new SuccessResponseDTO("Нет данных для обновления"));
        employeeService.updateEmployee(employeeId, dto, photo,auth.getEmployeeId());
        return ResponseEntity.ok(new SuccessResponseDTO("Данные изменены успешно"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<SuccessResponseDTO> changeAccountStatus(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ChangeEmployeeStatusRequestDto changeEmployeeStatusRequestDto
    ) {
        employeeService.changeEmployeeStatus(id, changeEmployeeStatusRequestDto);
        return ResponseEntity.ok(new SuccessResponseDTO("Статус обновлен"));
    }

    @PatchMapping("/{accountId}/role")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SuccessResponseDTO> changeDefaultRole(
            @PathVariable UUID accountId,
            @Valid @RequestBody ChangeDefaultRoleRequestDto changeDefaultRoleRequestDto,
            @CookieValue(name = "refresh_token", required = false) String refreshToken
    ) {
        employeeService.changeDefaultRole(accountId, changeDefaultRoleRequestDto, refreshToken);

        return ResponseEntity.ok(new SuccessResponseDTO("Роль успешно изменена"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<EmployeeByIdResponseDto> getEmployeeById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/photo")
    public ResponseEntity<EmployeePhotoResponseDto> getEmployeePhoto(
            @PathVariable("id") UUID id) {
        return ResponseEntity.ok(employeeService.getEmployeePhoto(id));
    }

    @Override
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ChangeEmployeePasswordByAdminResponseDto> changeEmployeePasswordByAdmin(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ChangeEmployeePasswordByAdminRequestDto changeEmployeePasswordByAdminRequestDto) {

        return ResponseEntity.ok(employeeService.changeEmployeePasswordByAdmin(id,
                changeEmployeePasswordByAdminRequestDto));
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    @PutMapping(
            value = "/{id}/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<PhotoUpdateResponseDto> updateEmployeePhoto(
            @PathVariable UUID id,
            @Valid @ModelAttribute EmployeePhotoRequestDto dto) {
        return ResponseEntity.ok(employeeService.updateEmployeePhoto(id, dto));
    }

}
