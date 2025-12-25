package aston.lab.employeeserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.UUID;

@Tag(name = "EmployeePhotoController", description = "API для получения данных о фотографиях сотрудника")
public interface EmployeePhotoController {

    @Operation(
            summary = "EP 2.2.14 Получение данных о фотографиях сотрудника"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Фото найдено", content = @Content(mediaType = "image/jpeg")),
            @ApiResponse(responseCode = "404", description = "Фото не найдено")
    })
    ResponseEntity<byte[]> getEmployeePhoto(@PathVariable("id") UUID employeeId);

}
