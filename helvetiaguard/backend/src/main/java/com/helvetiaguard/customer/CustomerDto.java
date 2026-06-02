package com.helvetiaguard.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class CustomerDto {

    public record CreateRequest(
        @NotBlank @Size(max = 100) String externalReference,
        @NotBlank @Size(max = 255) String fullName,
        @NotBlank @Size(min = 2, max = 3) String country,
        @NotNull Customer.RiskProfile riskProfile
    ) {}

    public record Response(
        Long id,
        String externalReference,
        String fullName,
        String country,
        Customer.RiskProfile riskProfile,
        LocalDateTime createdAt
    ) {
        public static Response from(Customer c) {
            return new Response(c.getId(), c.getExternalReference(), c.getFullName(),
                c.getCountry(), c.getRiskProfile(), c.getCreatedAt());
        }
    }
}
