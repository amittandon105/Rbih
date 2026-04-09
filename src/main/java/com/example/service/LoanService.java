package com.example.service;

import com.example.domain.enums.EmploymentType;
import com.example.domain.enums.RiskBand;
import com.example.domain.model.Applicant;
import com.example.domain.model.Loan;
import com.example.dto.LoanApplicationRequest;
import com.example.util.EmiCalculator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class LoanService {

    public Object processApplication(LoanApplicationRequest request) {
        Applicant applicant = request.getApplicant();
        Loan loan = request.getLoan();

        // Reject immediately if credit score is too low
        if (applicant.getCreditScore() < 600) {
            return reject(List.of("LOW_CREDIT_SCORE"));
        }

        // Reject immediately if age + tenure exceeds limit
        int ageAfter = applicant.getAge() + (loan.getTenureMonths() / 12);
        if (ageAfter > 65) {
            return reject(List.of("AGE_TENURE_LIMIT_EXCEEDED"));
        }

        RiskBand risk = calculateRisk(applicant.getCreditScore());
        BigDecimal rate = calculateInterest(applicant, loan, risk);

        BigDecimal emi = EmiCalculator.calculateEmi(
                BigDecimal.valueOf(loan.getAmount()),
                rate,
                loan.getTenureMonths()
        );

        BigDecimal income = BigDecimal.valueOf(applicant.getMonthlyIncome());

        if (emi.compareTo(income.multiply(BigDecimal.valueOf(0.6))) > 0) {
            return reject(List.of("EMI_EXCEEDS_60_PERCENT"));
        }

        if (emi.compareTo(income.multiply(BigDecimal.valueOf(0.5))) > 0) {
            return reject(List.of("EMI_EXCEEDS_50_PERCENT"));
        }

        return approve(risk, rate, emi, loan);
    }

    private RiskBand calculateRisk(int score) {
        if (score >= 750) return RiskBand.LOW;
        if (score >= 650) return RiskBand.MEDIUM;
        return RiskBand.HIGH;
    }

    private BigDecimal calculateInterest(Applicant a, Loan l, RiskBand r) {
        BigDecimal rate = BigDecimal.valueOf(12);

        if (r == RiskBand.MEDIUM) rate = rate.add(BigDecimal.valueOf(1.5));
        if (r == RiskBand.HIGH) rate = rate.add(BigDecimal.valueOf(3));

        if (a.getEmploymentType() == EmploymentType.SELF_EMPLOYED) {
            rate = rate.add(BigDecimal.valueOf(1));
        }

        if (l.getAmount() > 1000000) {
            rate = rate.add(BigDecimal.valueOf(0.5));
        }

        return rate;
    }

    private Object approve(RiskBand r, BigDecimal rate, BigDecimal emi, Loan loan) {
        return Map.of(
                "applicationId", UUID.randomUUID(),
                "status", "APPROVED",
                "riskBand", r,
                "offer", Map.of(
                        "interestRate", rate,
                        "tenureMonths", loan.getTenureMonths(),
                        "emi", emi,
                        "totalPayable", emi.multiply(BigDecimal.valueOf(loan.getTenureMonths()))
                )
        );
    }

    private Object reject(List<String> reasons) {
        {
            Map<String, Object> response = new HashMap();
            response.put("applicationId", UUID.randomUUID());
            response.put("status", "REJECTED");
            response.put("riskBand", null);
            response.put("rejectionReasons", reasons);
            return response;
        }
    }
}
