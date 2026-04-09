package com.example.domain.model;

import com.example.domain.enums.EmploymentType;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class Applicant {

    private String name;

    @Min(21)
    @Max(60)
    private int age;

    @Positive
    private double monthlyIncome;

    private EmploymentType employmentType;

    @Min(300)
    @Max(900)
    private int creditScore;
}