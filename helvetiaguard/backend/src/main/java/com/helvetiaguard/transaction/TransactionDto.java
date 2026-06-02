package com.helvetiaguard.transaction;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDto {

    public record CreateRequest(
        @NotNull @Positive Long accountId,
        @NotNull FinancialTransaction.Type type,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull FinancialTransaction.Currency currency,
        @Size(min = 2, max = 3) String destinationCountry,
        @Size(max = 255) String counterpartyName,
        @NotNull FinancialTransaction.Channel channel,
        @Size(max = 500) String description,
        LocalDateTime occurredAt
    ) {}

    public record Response(
        Long id,
        Long accountId,
        String accountIban,
        FinancialTransaction.Type type,
        BigDecimal amount,
        FinancialTransaction.Currency currency,
        String destinationCountry,
        String counterpartyName,
        FinancialTransaction.Channel channel,
        String description,
        LocalDateTime occurredAt,
        LocalDateTime createdAt
    ) {
        public static Response from(FinancialTransaction t) {
            return new Response(
                t.getId(),
                t.getAccount().getId(),
                t.getAccount().getIbanLikeReference(),
                t.getType(),
                t.getAmount(),
                t.getCurrency(),
                t.getDestinationCountry(),
                t.getCounterpartyName(),
                t.getChannel(),
                t.getDescription(),
                t.getOccurredAt(),
                t.getCreatedAt()
            );
        }
    }
}
