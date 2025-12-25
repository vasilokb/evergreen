package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.EmployeeDeleteController;
import aston.lab.employeeserver.dto.request.EmployeeDeletionRequestDto;
import aston.lab.employeeserver.service.EmployeeDeleteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/api/employee")
@RequiredArgsConstructor
public class EmployeeDeleteControllerImpl implements EmployeeDeleteController {

    private final EmployeeDeleteService employeeDeleteService;

    @Override
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PatchMapping("/{id}/delete")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable("id") UUID id,
            @Valid @RequestBody EmployeeDeletionRequestDto employeeDeletionRequestDto
    ) {
        employeeDeleteService.deleteEmployee(id, employeeDeletionRequestDto);
        return ResponseEntity.ok().build();
    }

}
