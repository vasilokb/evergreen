package aston.lab.currentaccount.controller;

import aston.lab.currentaccount.dto.ClosureReasonDto;
import aston.lab.currentaccount.service.ClosureReasonService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/v1.0/currentaccount-service")
@Tag(name = "dictionary-controller", description = "Контроллер для работы с таблицами, выполняющими роль справочников.")
public class DictionaryController {

    private final ClosureReasonService closureReasonService;

    @Operation(
            summary = "EP 9.13 Передача причин закрытия счета",
            description = "Формирует DTO с полями, содержащими идентификатор, статус и описание причины закрытия счёта."
    )
    @GetMapping(
            path = "/closurereasons",
            produces = "application/json"
    )
    public ResponseEntity<List<ClosureReasonDto>> getAllClosureReasons() {
        return ResponseEntity.ok(closureReasonService.getAllClosureReason());
    }
}