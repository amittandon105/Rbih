package com.example.controller;
import com.example.dto.LoanApplicationRequest;
import com.example.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class LoanApplicationController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<?> applyLoan(@Valid @RequestBody LoanApplicationRequest request) {
        return ResponseEntity.ok(loanService.processApplication(request));
    }
}