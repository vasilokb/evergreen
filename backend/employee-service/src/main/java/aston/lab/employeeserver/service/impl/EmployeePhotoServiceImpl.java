package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.data.postgres.model.EmployeePhoto;
import aston.lab.employeeserver.data.postgres.repository.EmployeePhotoRepository;
import aston.lab.employeeserver.service.EmployeePhotoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeePhotoServiceImpl implements EmployeePhotoService {

    private final EmployeePhotoRepository photoRepository;

    @Override
    public EmployeePhoto getPhotoByEmployeeId(UUID employeeId) {
        return photoRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Фото не найдено"));
    }

}
