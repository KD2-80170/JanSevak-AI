package com.example.demo.tool;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class SchemeEligibilityTools {

    @Tool(description = "Check exact eligibility for Sukanya Samriddhi Yojana based on the daughter's age in years.")
    public String checkSukanyaSamriddhiEligibility(
            @ToolParam(description = "Age of the girl child in years") int girlAgeYears) {
        if (girlAgeYears < 0) {
            return "Invalid age provided.";
        }
        if (girlAgeYears < 10) {
            return "ELIGIBLE: Girl child is " + girlAgeYears + " years old (under 10 years limit). Eligible for Sukanya Samriddhi Yojana (SSY) for up to 2 daughters per family.";
        }
        return "NOT ELIGIBLE for new SSY account: Girl child is " + girlAgeYears + " years old, which exceeds the 10-year entry limit. Recommend checking NSIGSE or CBSE Udaan scholarships instead.";
    }

    @Tool(description = "Classify a business loan amount into the exact Pradhan Mantri Mudra Yojana (PMMY) tier.")
    public String classifyMudraLoanTier(
            @ToolParam(description = "Requested business loan amount in Indian Rupees (INR)") long loanAmountInr) {
        if (loanAmountInr <= 0) {
            return "Invalid loan amount.";
        } else if (loanAmountInr <= 50_000) {
            return "Eligible for Mudra SHISHU tier (loans up to Rs. 50,000) with zero collateral.";
        } else if (loanAmountInr <= 500_000) {
            return "Eligible for Mudra KISHORE tier (loans from Rs. 50,001 to Rs. 5,00,000) with zero collateral.";
        } else if (loanAmountInr <= 1_000_000) {
            return "Eligible for Mudra TARUN tier (loans from Rs. 5,00,001 to Rs. 10,00,000) with zero collateral.";
        } else if (loanAmountInr <= 2_000_000) {
            return "Eligible for Mudra TARUN PLUS tier (loans from Rs. 10,00,001 to Rs. 20,00,000) for entrepreneurs who successfully repaid previous Tarun loans.";
        }
        return "Amount exceeds Mudra's Rs. 20 lakh limit. Recommend checking PMEGP (up to Rs. 50 lakh for manufacturing with 15%-35% subsidy).";
    }

    @Tool(description = "Check senior citizen health insurance and savings scheme eligibility by age.")
    public String checkSeniorCitizenEligibility(
            @ToolParam(description = "Age of the senior citizen in years") int ageYears) {
        if (ageYears >= 70) {
            return "ELIGIBLE for Ayushman Vay Vandana Card (Rs. 5 lakh/year free health cover regardless of income) AND Senior Citizen Savings Scheme (SCSS).";
        } else if (ageYears >= 60) {
            return "ELIGIBLE for Senior Citizen Savings Scheme (SCSS) and IGNOAPS (if BPL). Note: Universal Ayushman Vay Vandana Card starts at age 70.";
        }
        return "Citizen is under 60 years old and does not yet qualify for senior citizen schemes.";
    }
}

