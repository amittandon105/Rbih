package com.example.domain.model;
import com.example.domain.enums.Purpose;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class Loan {

    @Min(10000)
    @Max(5000000)
    private double amount;

    @Min(6)
    @Max(360)
    private int tenureMonths;

    private Purpose purpose;
}