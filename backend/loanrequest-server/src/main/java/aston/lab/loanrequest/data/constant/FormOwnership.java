package aston.lab.loanrequest.data.constant;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Getter
@Slf4j
public enum FormOwnership {
    OOO("Общество с ограниченной ответственностью"),
    SP("Индивидуальный предприниматель"),
    AO("Акционерное общество"),
    OTHER("прочее");

    private final String name;

    private static final Map<String, FormOwnership> nameToEnumMap = new HashMap<>();

    static {
        for (FormOwnership e : FormOwnership.values()) {
            nameToEnumMap.put(e.name, e);
        }
    }

    public static FormOwnership fromNameToEnum(String name) {
        log.info(name);
        FormOwnership result = nameToEnumMap.get(name);
        if (result == null) {
            throw new IllegalArgumentException("Несуществующая форма собственности " + name);
        }
        return result;
    }
}
