package aston.lab.employeeserver.controller.impl;

import aston.lab.employeeserver.controller.EmployeePhotoController;
import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import aston.lab.employeeserver.service.EmployeePhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/employees")
public class EmployeePhotoControllerImpl implements EmployeePhotoController {

    private final EmployeePhotoService employeePhotoService;

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getEmployeePhoto(@PathVariable("id") UUID employeeId) {

        EmployeePhoto photo = employeePhotoService.getPhotoByEmployeeId(employeeId);

        return ResponseEntity
                .ok()
                .contentType(MediaType.parseMediaType(photo.getContentType()))
                .contentLength(photo.getPhotoData().length)
                .body(photo.getPhotoData());
    }

}
