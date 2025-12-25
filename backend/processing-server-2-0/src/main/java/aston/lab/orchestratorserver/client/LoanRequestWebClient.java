package aston.lab.orchestratorserver.client;

import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class LoanRequestWebClient {

    private final WebClient client;

    public LoanRequestWebClient(@LoadBalanced WebClient.Builder webClientBuilder) {
        this.client = webClientBuilder
                .baseUrl("http://loan-request")
                .build();
    }

    public Mono<ApprovedAmountResponseDto> updateStatus(String path, LoanRequestIdDto loanRequestIdDto) {
        return client
                .post()
                .uri(path)
                .bodyValue(loanRequestIdDto)
                .retrieve()
                .bodyToMono(ApprovedAmountResponseDto.class);
    }

}
