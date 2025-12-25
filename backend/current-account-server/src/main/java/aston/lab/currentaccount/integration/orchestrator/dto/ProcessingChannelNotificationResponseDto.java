package aston.lab.currentaccount.integration.orchestrator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProcessingChannelNotificationResponseDto {

    private List<ProcessingClientDataDto> clients;

}