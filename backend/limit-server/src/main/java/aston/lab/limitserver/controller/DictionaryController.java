package aston.lab.limitserver.controller;

import aston.lab.limitserver.api.DictionaryApi;
import aston.lab.limitserver.data.constant.DecisionStatus;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DictionaryController implements DictionaryApi {

    @Override
    public ResponseEntity<Map<String, String>> getDecisionStatusesDictionary() {
        Map<String, String> dictionary = Arrays.stream(DecisionStatus.values())
                .collect(Collectors.toMap(DecisionStatus::name, DecisionStatus::getValue));
        return ResponseEntity.ok(dictionary);
    }
}
