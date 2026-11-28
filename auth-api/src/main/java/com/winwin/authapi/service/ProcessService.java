package com.winwin.authapi.service;

import com.winwin.authapi.dto.ProcessRequest;
import com.winwin.authapi.dto.ProcessResponse;
import com.winwin.authapi.entity.ProcessingLog;
import com.winwin.authapi.entity.User;
import com.winwin.authapi.repository.ProcessingLogRepository;
import com.winwin.authapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ProcessService {

    private final UserRepository userRepository;
    private final ProcessingLogRepository processingLogRepository;

    private final RestClient restClient = RestClient.create();

    @Value("${app.data-api.url:http://data-api:8081}")
    private String dataApiUrl;

    @Value("${app.internal-token}")
    private String internalToken;

    public ProcessResponse process(ProcessRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProcessResponse response = restClient.post()
                .uri(dataApiUrl + "/api/transform")
                .header("X-Internal-Token", internalToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ProcessResponse.class);

        String result = response != null ? response.getResult() : "";

        ProcessingLog log = new ProcessingLog();
        log.setUserId(user.getId());
        log.setInputText(request.getText());
        log.setOutputText(result);
        log.setCreatedAt(Instant.now());

        processingLogRepository.save(log);

        return new ProcessResponse(result);
    }
}