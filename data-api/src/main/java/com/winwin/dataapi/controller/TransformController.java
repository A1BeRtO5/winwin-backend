package com.winwin.dataapi.controller;

import com.winwin.dataapi.dto.TransformRequest;
import com.winwin.dataapi.dto.TransformResponse;
import com.winwin.dataapi.service.TextTransformService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

//POST http://localhost:8081/api/transform HTTP/1.1
//Host: localhost:8081
//Content-Type: application/json
//X-Internal-Token: dev-internal-token
//
//{
//    "text": "hello"
//}

@RestController
public class TransformController {

    private final String expectedToken;
    private final TextTransformService transformService;

    public TransformController(@Value("${internal.token}") String expectedToken, TextTransformService transformService) {
        this.expectedToken = expectedToken;
        this.transformService = transformService;
    }

    @PostMapping("/api/transform")
    public ResponseEntity<TransformResponse> transform (@RequestHeader(value = "X-Internal-Token", required = false) String providedToken,
                                                        @Valid @RequestBody TransformRequest request) {
        if (providedToken == null || !constantTimeEquals(expectedToken, providedToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        String transformed = transformService.transform(request.getText());
        return ResponseEntity.ok(new TransformResponse(transformed));
    }

    private boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }
}
