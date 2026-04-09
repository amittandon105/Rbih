package com.example.dto;
import com.example.domain.model.Applicant;
import com.example.domain.model.Loan;
import jakarta.validation.Valid;
import lombok.Data;

@Data
public class LoanApplicationRequest {

    @Valid
    private Applicant applicant;

    @Valid
    private Loan loan;
}