package com.helvetiaguard.transaction;

import com.helvetiaguard.account.Account;
import com.helvetiaguard.account.AccountService;
import com.helvetiaguard.audit.AuditService;
import com.helvetiaguard.exception.NotFoundException;
import com.helvetiaguard.risk.RiskEngineService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final RiskEngineService riskEngineService;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<TransactionDto.Response> findAll() {
        return transactionRepository.findAll().stream().map(TransactionDto.Response::from).toList();
    }

    @Transactional(readOnly = true)
    public TransactionDto.Response findById(Long id) {
        return TransactionDto.Response.from(getOrThrow(id));
    }

    @Transactional
    public TransactionDto.Response create(TransactionDto.CreateRequest req) {
        Account account = accountService.getOrThrow(req.accountId());
        FinancialTransaction tx = FinancialTransaction.builder()
            .account(account)
            .type(req.type())
            .amount(req.amount())
            .currency(req.currency())
            .destinationCountry(req.destinationCountry() != null ? req.destinationCountry().toUpperCase() : null)
            .counterpartyName(req.counterpartyName())
            .channel(req.channel())
            .description(req.description())
            .occurredAt(req.occurredAt())
            .build();

        FinancialTransaction saved = transactionRepository.save(tx);

        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        riskEngineService.evaluateAndPersist(saved, actor);

        auditService.log(actor, "CREATE_TRANSACTION", "FinancialTransaction",
            String.valueOf(saved.getId()), null, "amount=" + saved.getAmount() + " channel=" + saved.getChannel());

        return TransactionDto.Response.from(saved);
    }

    public FinancialTransaction getOrThrow(Long id) {
        return transactionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Transaction not found: " + id));
    }
}
