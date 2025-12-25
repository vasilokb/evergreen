package aston.lab.gatewayserver.dto.response.widget.calendar;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CalendarResponseDto {

    private int year;

    private MonthDto month;

    private int status;

    @Builder
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthDto {

        private int id;
        private String name;
        private int workingDays;
        private int notWorkingDays;
        private int shortDays;
        private int workingHours;

    }

}
