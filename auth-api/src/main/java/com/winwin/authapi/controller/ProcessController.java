package com.winwin.authapi.controller;

import com.winwin.authapi.dto.ProcessRequest;
import com.winwin.authapi.dto.ProcessResponse;
import com.winwin.authapi.service.ProcessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProcessController {

    private final ProcessService processService;

    @PostMapping("/process")
    public ResponseEntity<ProcessResponse> process(@Valid @RequestBody ProcessRequest request, Authentication authentication) {
        String email = authentication.getName();
        ProcessResponse response = processService.process(request, email);
        return ResponseEntity.ok(response);
    }
}