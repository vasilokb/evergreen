package aston.lab.loanrequest.data.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@RequiredArgsConstructor
public enum Status {
    DRAFT("Draft"),
    APPROVED("Approved"),
    PRELIMINARY_APPROVED("Preliminary approved"),
    REJECTED_BY_BANK_INITIATIVE("Rejected by bank initiative"),
    REJECTED_BY_CLIENT_INITIATIVE("Rejected by client initiative"),
    REJECTED_DUE_TO_EXPIRY("Rejected due to expiry"),
    UNDER_REVIEW("Under review"),
    UNDER_APPROVAL("Under approval"),
    DELETED("Deleted"),
    CLOSED("Closed");

    @JsonValue
    private final String value;

    private static final Map<String, Status> valueToEnumMap = new HashMap<>();

    static {
        for (Status status : Status.values()) {
            valueToEnumMap.put(status.getValue(), status);
        }
    }

    @JsonCreator
    public static Status fromValueToEnum(String value) {
        log.info(value);
        Status status = valueToEnumMap.get(value);
        if (status == null) {
            throw new IllegalArgumentException("No enum constant " + value);
        }
        return status;
    }
}
