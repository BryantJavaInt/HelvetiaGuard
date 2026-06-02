package com.helvetiaguard.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountDto {

    public record CreateRequest(
        @NotNull @Positive Long customerId,
        @NotBlank @Size(max = 34) String ibanLikeReference,
        @NotNull Account.Currency currency,
        BigDecimal initialBalance
    ) {}

    public record Response(
        Long id,
        Long customerId,
        String customerName,
        String ibanLikeReference,
        Account.Currency currency,
        BigDecimal balance,
        Account.Status status,
        LocalDateTime createdAt
    ) {
        public static Response from(Account a) {
            return new Response(
                a.getId(),
                a.getCustomer().getId(),
                a.getCustomer().getFullName(),
                a.getIbanLikeReference(),
                a.getCurrency(),
                a.getBalance(),
                a.getStatus(),
                a.getCreatedAt()
            );
        }
    }
}
