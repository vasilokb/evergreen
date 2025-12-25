package aston.lab.orchestratorserver.client;

import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedRateResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class LimitWebClient {

    private final WebClient client;

    public LimitWebClient(@LoadBalanced WebClient.Builder webClientBuilder) {
        this.client = webClientBuilder
                .baseUrl("http://limit-server")
                .build();
    }

    public Mono<ApprovedAmountResponseDto> calculateLimit(String path, LoanRequestIdDto loanRequestIdDto) {
        return client
                .post()
                .uri(path)
                .bodyValue(loanRequestIdDto)
                .retrieve()
                .bodyToMono(ApprovedAmountResponseDto.class);
    }

    public Mono<ApprovedTermMonthsResponseDto> calculateTerm(String path, LoanRequestIdDto loanRequestIdDto) {
        return client
                .post()
                .uri(path)
                .bodyValue(loanRequestIdDto)
                .retrieve()
                .bodyToMono(ApprovedTermMonthsResponseDto.class);
    }

    public Mono<ApprovedRateResponseDto> calculateRate(String path, LoanRequestIdDto loanRequestIdDto) {
        return client
                .post()
                .uri(path)
                .bodyValue(loanRequestIdDto)
                .retrieve()
                .bodyToMono(ApprovedRateResponseDto.class);
    }

}
